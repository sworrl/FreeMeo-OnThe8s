package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.net.Uri;
import android.util.Log;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.car.app.hardware.common.CarUnit;
import androidx.webkit.WebViewAssetLoader;
import com.google.android.gms.common.internal.ImagesContract;
import com.google.common.net.HttpHeaders;
import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import kotlin.Deprecated;
import kotlin.Metadata;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: KioskWebViewClient.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000b\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u001a\u0010\u0016\u001a\u00020\u00072\u0006\u0010\u0017\u001a\u00020\u00072\b\u0010\u0018\u001a\u0004\u0018\u00010\u0007H\u0002J\u0018\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u0007H\u0016J(\u0010\u001e\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\u00072\u0006\u0010\"\u001a\u00020\u0007H\u0017J\u001e\u0010#\u001a\u0004\u0018\u00010$2\u0006\u0010\u0017\u001a\u00020\u00072\n\b\u0002\u0010%\u001a\u0004\u0018\u00010&H\u0002J\u0012\u0010'\u001a\u0004\u0018\u00010$2\u0006\u0010(\u001a\u00020\u0007H\u0002J\u0012\u0010)\u001a\u0004\u0018\u00010$2\u0006\u0010*\u001a\u00020\u0007H\u0002J\u0012\u0010+\u001a\u0004\u0018\u00010$2\u0006\u0010*\u001a\u00020\u0007H\u0002J\u001a\u0010,\u001a\u0004\u0018\u00010$2\u0006\u0010\u001b\u001a\u00020\u001c2\u0006\u0010%\u001a\u00020&H\u0016R\u0014\u0010\u0005\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082D¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006-"}, d2 = {"Lcom/weatherstartv/KioskWebViewClient;", "Landroid/webkit/WebViewClient;", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "assetFiles", "", "", "assetLoader", "Landroidx/webkit/WebViewAssetLoader;", "bootVoiceCooldownMs", "", "bootVoicePlayed", "", "cachedFilesHandler", "Landroidx/webkit/WebViewAssetLoader$PathHandler;", "coreDataHandler", "coreImagesHandler", "coreScriptsHandler", "musicApiService", "Lcom/weatherstartv/MusicApiService;", "musicCacheHandler", "deriveFalconAction", "urlStr", "requestMethod", "onPageFinished", "", "view", "Landroid/webkit/WebView;", ImagesContract.URL, "onReceivedError", "errorCode", "", "description", "failingUrl", "proxyExternalRequest", "Landroid/webkit/WebResourceResponse;", "request", "Landroid/webkit/WebResourceRequest;", "serveAsset", "assetPath", "serveCachedFile", "path", "serveMusicCacheFile", "shouldInterceptRequest", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class KioskWebViewClient extends WebViewClient {
    private final List<String> assetFiles;
    private final WebViewAssetLoader assetLoader;
    private final long bootVoiceCooldownMs;
    private boolean bootVoicePlayed;
    private final WebViewAssetLoader.PathHandler cachedFilesHandler;
    private final Context context;
    private final WebViewAssetLoader.PathHandler coreDataHandler;
    private final WebViewAssetLoader.PathHandler coreImagesHandler;
    private final WebViewAssetLoader.PathHandler coreScriptsHandler;
    private final MusicApiService musicApiService;
    private final WebViewAssetLoader.PathHandler musicCacheHandler;

    @Override // android.webkit.WebViewClient
    @Deprecated(message = "Deprecated in API 23")
    public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(description, "description");
        Intrinsics.checkNotNullParameter(failingUrl, "failingUrl");
    }

    public KioskWebViewClient(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.musicApiService = new MusicApiService(context);
        this.assetFiles = CollectionsKt.listOf((Object[]) new String[]{"location.js", "music.js", "settings.js", "displays.js", "overlay.js", "weather-bridge.js"});
        WebViewAssetLoader.PathHandler pathHandler = new WebViewAssetLoader.PathHandler() { // from class: com.weatherstartv.KioskWebViewClient$$ExternalSyntheticLambda1
            @Override // androidx.webkit.WebViewAssetLoader.PathHandler
            public final WebResourceResponse handle(String str) {
                return KioskWebViewClient.coreDataHandler$lambda$0(this.f$0, str);
            }
        };
        this.coreDataHandler = pathHandler;
        WebViewAssetLoader.PathHandler pathHandler2 = new WebViewAssetLoader.PathHandler() { // from class: com.weatherstartv.KioskWebViewClient$$ExternalSyntheticLambda2
            @Override // androidx.webkit.WebViewAssetLoader.PathHandler
            public final WebResourceResponse handle(String str) {
                return KioskWebViewClient.coreScriptsHandler$lambda$1(this.f$0, str);
            }
        };
        this.coreScriptsHandler = pathHandler2;
        WebViewAssetLoader.PathHandler pathHandler3 = new WebViewAssetLoader.PathHandler() { // from class: com.weatherstartv.KioskWebViewClient$$ExternalSyntheticLambda3
            @Override // androidx.webkit.WebViewAssetLoader.PathHandler
            public final WebResourceResponse handle(String str) {
                return KioskWebViewClient.coreImagesHandler$lambda$2(this.f$0, str);
            }
        };
        this.coreImagesHandler = pathHandler3;
        WebViewAssetLoader.PathHandler pathHandler4 = new WebViewAssetLoader.PathHandler() { // from class: com.weatherstartv.KioskWebViewClient$$ExternalSyntheticLambda4
            @Override // androidx.webkit.WebViewAssetLoader.PathHandler
            public final WebResourceResponse handle(String str) {
                return KioskWebViewClient.cachedFilesHandler$lambda$3(this.f$0, str);
            }
        };
        this.cachedFilesHandler = pathHandler4;
        WebViewAssetLoader.PathHandler pathHandler5 = new WebViewAssetLoader.PathHandler() { // from class: com.weatherstartv.KioskWebViewClient$$ExternalSyntheticLambda5
            @Override // androidx.webkit.WebViewAssetLoader.PathHandler
            public final WebResourceResponse handle(String str) {
                return KioskWebViewClient.musicCacheHandler$lambda$4(this.f$0, str);
            }
        };
        this.musicCacheHandler = pathHandler5;
        WebViewAssetLoader webViewAssetLoaderBuild = new WebViewAssetLoader.Builder().setDomain(WebViewAssetLoader.DEFAULT_DOMAIN).addPathHandler("/assets/", new WebViewAssetLoader.AssetsPathHandler(context)).addPathHandler("/data/", pathHandler).addPathHandler("/scripts/", pathHandler2).addPathHandler("/images/", pathHandler3).addPathHandler("/cache/", pathHandler4).addPathHandler("/music-cache/", pathHandler5).build();
        Intrinsics.checkNotNullExpressionValue(webViewAssetLoaderBuild, "build(...)");
        this.assetLoader = webViewAssetLoaderBuild;
        this.bootVoiceCooldownMs = 43200000L;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final WebResourceResponse coreDataHandler$lambda$0(KioskWebViewClient this$0, String path) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(path, "path");
        return this$0.serveAsset("onthe8s/data/" + path);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final WebResourceResponse coreScriptsHandler$lambda$1(KioskWebViewClient this$0, String path) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(path, "path");
        return this$0.serveAsset("onthe8s/scripts/" + path);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final WebResourceResponse coreImagesHandler$lambda$2(KioskWebViewClient this$0, String path) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(path, "path");
        return this$0.serveAsset("onthe8s/images/" + path);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final WebResourceResponse cachedFilesHandler$lambda$3(KioskWebViewClient this$0, String path) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(path, "path");
        return this$0.serveCachedFile(path);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final WebResourceResponse musicCacheHandler$lambda$4(KioskWebViewClient this$0, String path) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(path, "path");
        return this$0.serveMusicCacheFile(path);
    }

    private final WebResourceResponse serveAsset(String assetPath) {
        try {
            InputStream inputStreamOpen = this.context.getAssets().open(assetPath);
            Intrinsics.checkNotNullExpressionValue(inputStreamOpen, "open(...)");
            String strGuessContentTypeFromName = URLConnection.guessContentTypeFromName(assetPath);
            if (strGuessContentTypeFromName == null) {
                strGuessContentTypeFromName = "application/octet-stream";
            }
            return new WebResourceResponse(strGuessContentTypeFromName, "utf-8", inputStreamOpen);
        } catch (Exception unused) {
            return null;
        }
    }

    private final WebResourceResponse serveCachedFile(String path) {
        try {
            File file = new File(new File(this.context.getCacheDir(), "remote-assets"), path);
            if (file.exists() && file.isFile()) {
                String strGuessContentTypeFromName = URLConnection.guessContentTypeFromName(file.getName());
                if (strGuessContentTypeFromName == null) {
                    strGuessContentTypeFromName = "application/octet-stream";
                }
                return new WebResourceResponse(strGuessContentTypeFromName, (StringsKt.startsWith$default(strGuessContentTypeFromName, "image/", false, 2, (Object) null) || Intrinsics.areEqual(strGuessContentTypeFromName, "application/octet-stream")) ? null : "utf-8", new FileInputStream(file));
            }
            return null;
        } catch (Exception unused) {
            return null;
        }
    }

    private final WebResourceResponse serveMusicCacheFile(String path) {
        try {
            File file = new File(new File(this.context.getFilesDir(), "music-cache"), path);
            if (file.exists() && file.isFile()) {
                String strGuessContentTypeFromName = URLConnection.guessContentTypeFromName(file.getName());
                if (strGuessContentTypeFromName == null) {
                    strGuessContentTypeFromName = "audio/mpeg";
                }
                return new WebResourceResponse(strGuessContentTypeFromName, null, new FileInputStream(file));
            }
            return null;
        } catch (Exception unused) {
            return null;
        }
    }

    static /* synthetic */ WebResourceResponse proxyExternalRequest$default(KioskWebViewClient kioskWebViewClient, String str, WebResourceRequest webResourceRequest, int i, Object obj) {
        if ((i & 2) != 0) {
            webResourceRequest = null;
        }
        return kioskWebViewClient.proxyExternalRequest(str, webResourceRequest);
    }

    /* JADX WARN: Code duplicated, block: B:100:0x021f A[Catch: Exception -> 0x0234, TryCatch #0 {Exception -> 0x0234, blocks: (B:3:0x001b, B:5:0x0022, B:9:0x002c, B:12:0x0048, B:14:0x0052, B:19:0x0065, B:21:0x006e, B:23:0x007d, B:26:0x008b, B:29:0x00a8, B:31:0x00cb, B:33:0x00d1, B:35:0x00d6, B:37:0x00dc, B:39:0x00e4, B:41:0x00e9, B:43:0x00ef, B:45:0x00f7, B:46:0x00fa, B:48:0x0104, B:50:0x0110, B:54:0x0119, B:56:0x011f, B:57:0x0139, B:59:0x013f, B:60:0x0155, B:62:0x015c, B:64:0x0165, B:65:0x016a, B:69:0x0177, B:73:0x01a0, B:78:0x01a9, B:80:0x01b1, B:82:0x01b9, B:87:0x01c7, B:89:0x01fe, B:90:0x0201, B:92:0x0207, B:93:0x020a, B:95:0x0212, B:98:0x0219, B:101:0x0223, B:100:0x021f), top: B:106:0x001b }] */
    /* JADX WARN: Code duplicated, block: B:48:0x0104 A[Catch: Exception -> 0x0234, TryCatch #0 {Exception -> 0x0234, blocks: (B:3:0x001b, B:5:0x0022, B:9:0x002c, B:12:0x0048, B:14:0x0052, B:19:0x0065, B:21:0x006e, B:23:0x007d, B:26:0x008b, B:29:0x00a8, B:31:0x00cb, B:33:0x00d1, B:35:0x00d6, B:37:0x00dc, B:39:0x00e4, B:41:0x00e9, B:43:0x00ef, B:45:0x00f7, B:46:0x00fa, B:48:0x0104, B:50:0x0110, B:54:0x0119, B:56:0x011f, B:57:0x0139, B:59:0x013f, B:60:0x0155, B:62:0x015c, B:64:0x0165, B:65:0x016a, B:69:0x0177, B:73:0x01a0, B:78:0x01a9, B:80:0x01b1, B:82:0x01b9, B:87:0x01c7, B:89:0x01fe, B:90:0x0201, B:92:0x0207, B:93:0x020a, B:95:0x0212, B:98:0x0219, B:101:0x0223, B:100:0x021f), top: B:106:0x001b }] */
    /* JADX WARN: Code duplicated, block: B:54:0x0119 A[Catch: Exception -> 0x0234, TryCatch #0 {Exception -> 0x0234, blocks: (B:3:0x001b, B:5:0x0022, B:9:0x002c, B:12:0x0048, B:14:0x0052, B:19:0x0065, B:21:0x006e, B:23:0x007d, B:26:0x008b, B:29:0x00a8, B:31:0x00cb, B:33:0x00d1, B:35:0x00d6, B:37:0x00dc, B:39:0x00e4, B:41:0x00e9, B:43:0x00ef, B:45:0x00f7, B:46:0x00fa, B:48:0x0104, B:50:0x0110, B:54:0x0119, B:56:0x011f, B:57:0x0139, B:59:0x013f, B:60:0x0155, B:62:0x015c, B:64:0x0165, B:65:0x016a, B:69:0x0177, B:73:0x01a0, B:78:0x01a9, B:80:0x01b1, B:82:0x01b9, B:87:0x01c7, B:89:0x01fe, B:90:0x0201, B:92:0x0207, B:93:0x020a, B:95:0x0212, B:98:0x0219, B:101:0x0223, B:100:0x021f), top: B:106:0x001b }] */
    /* JADX WARN: Code duplicated, block: B:55:0x011e  */
    /* JADX WARN: Code duplicated, block: B:59:0x013f A[Catch: Exception -> 0x0234, LOOP:0: B:57:0x0139->B:59:0x013f, LOOP_END, TryCatch #0 {Exception -> 0x0234, blocks: (B:3:0x001b, B:5:0x0022, B:9:0x002c, B:12:0x0048, B:14:0x0052, B:19:0x0065, B:21:0x006e, B:23:0x007d, B:26:0x008b, B:29:0x00a8, B:31:0x00cb, B:33:0x00d1, B:35:0x00d6, B:37:0x00dc, B:39:0x00e4, B:41:0x00e9, B:43:0x00ef, B:45:0x00f7, B:46:0x00fa, B:48:0x0104, B:50:0x0110, B:54:0x0119, B:56:0x011f, B:57:0x0139, B:59:0x013f, B:60:0x0155, B:62:0x015c, B:64:0x0165, B:65:0x016a, B:69:0x0177, B:73:0x01a0, B:78:0x01a9, B:80:0x01b1, B:82:0x01b9, B:87:0x01c7, B:89:0x01fe, B:90:0x0201, B:92:0x0207, B:93:0x020a, B:95:0x0212, B:98:0x0219, B:101:0x0223, B:100:0x021f), top: B:106:0x001b }] */
    /* JADX WARN: Code duplicated, block: B:67:0x0172  */
    /* JADX WARN: Code duplicated, block: B:68:0x0175  */
    /* JADX WARN: Code duplicated, block: B:72:0x019d  */
    /* JADX WARN: Code duplicated, block: B:75:0x01a6  */
    /* JADX WARN: Code duplicated, block: B:76:0x01a7  */
    /* JADX WARN: Code duplicated, block: B:80:0x01b1 A[Catch: Exception -> 0x0234, TryCatch #0 {Exception -> 0x0234, blocks: (B:3:0x001b, B:5:0x0022, B:9:0x002c, B:12:0x0048, B:14:0x0052, B:19:0x0065, B:21:0x006e, B:23:0x007d, B:26:0x008b, B:29:0x00a8, B:31:0x00cb, B:33:0x00d1, B:35:0x00d6, B:37:0x00dc, B:39:0x00e4, B:41:0x00e9, B:43:0x00ef, B:45:0x00f7, B:46:0x00fa, B:48:0x0104, B:50:0x0110, B:54:0x0119, B:56:0x011f, B:57:0x0139, B:59:0x013f, B:60:0x0155, B:62:0x015c, B:64:0x0165, B:65:0x016a, B:69:0x0177, B:73:0x01a0, B:78:0x01a9, B:80:0x01b1, B:82:0x01b9, B:87:0x01c7, B:89:0x01fe, B:90:0x0201, B:92:0x0207, B:93:0x020a, B:95:0x0212, B:98:0x0219, B:101:0x0223, B:100:0x021f), top: B:106:0x001b }] */
    /* JADX WARN: Code duplicated, block: B:86:0x01c5  */
    /* JADX WARN: Code duplicated, block: B:89:0x01fe A[Catch: Exception -> 0x0234, TryCatch #0 {Exception -> 0x0234, blocks: (B:3:0x001b, B:5:0x0022, B:9:0x002c, B:12:0x0048, B:14:0x0052, B:19:0x0065, B:21:0x006e, B:23:0x007d, B:26:0x008b, B:29:0x00a8, B:31:0x00cb, B:33:0x00d1, B:35:0x00d6, B:37:0x00dc, B:39:0x00e4, B:41:0x00e9, B:43:0x00ef, B:45:0x00f7, B:46:0x00fa, B:48:0x0104, B:50:0x0110, B:54:0x0119, B:56:0x011f, B:57:0x0139, B:59:0x013f, B:60:0x0155, B:62:0x015c, B:64:0x0165, B:65:0x016a, B:69:0x0177, B:73:0x01a0, B:78:0x01a9, B:80:0x01b1, B:82:0x01b9, B:87:0x01c7, B:89:0x01fe, B:90:0x0201, B:92:0x0207, B:93:0x020a, B:95:0x0212, B:98:0x0219, B:101:0x0223, B:100:0x021f), top: B:106:0x001b }] */
    /* JADX WARN: Code duplicated, block: B:92:0x0207 A[Catch: Exception -> 0x0234, TryCatch #0 {Exception -> 0x0234, blocks: (B:3:0x001b, B:5:0x0022, B:9:0x002c, B:12:0x0048, B:14:0x0052, B:19:0x0065, B:21:0x006e, B:23:0x007d, B:26:0x008b, B:29:0x00a8, B:31:0x00cb, B:33:0x00d1, B:35:0x00d6, B:37:0x00dc, B:39:0x00e4, B:41:0x00e9, B:43:0x00ef, B:45:0x00f7, B:46:0x00fa, B:48:0x0104, B:50:0x0110, B:54:0x0119, B:56:0x011f, B:57:0x0139, B:59:0x013f, B:60:0x0155, B:62:0x015c, B:64:0x0165, B:65:0x016a, B:69:0x0177, B:73:0x01a0, B:78:0x01a9, B:80:0x01b1, B:82:0x01b9, B:87:0x01c7, B:89:0x01fe, B:90:0x0201, B:92:0x0207, B:93:0x020a, B:95:0x0212, B:98:0x0219, B:101:0x0223, B:100:0x021f), top: B:106:0x001b }] */
    /* JADX WARN: Code duplicated, block: B:95:0x0212 A[Catch: Exception -> 0x0234, TryCatch #0 {Exception -> 0x0234, blocks: (B:3:0x001b, B:5:0x0022, B:9:0x002c, B:12:0x0048, B:14:0x0052, B:19:0x0065, B:21:0x006e, B:23:0x007d, B:26:0x008b, B:29:0x00a8, B:31:0x00cb, B:33:0x00d1, B:35:0x00d6, B:37:0x00dc, B:39:0x00e4, B:41:0x00e9, B:43:0x00ef, B:45:0x00f7, B:46:0x00fa, B:48:0x0104, B:50:0x0110, B:54:0x0119, B:56:0x011f, B:57:0x0139, B:59:0x013f, B:60:0x0155, B:62:0x015c, B:64:0x0165, B:65:0x016a, B:69:0x0177, B:73:0x01a0, B:78:0x01a9, B:80:0x01b1, B:82:0x01b9, B:87:0x01c7, B:89:0x01fe, B:90:0x0201, B:92:0x0207, B:93:0x020a, B:95:0x0212, B:98:0x0219, B:101:0x0223, B:100:0x021f), top: B:106:0x001b }] */
    /* JADX WARN: Code duplicated, block: B:98:0x0219 A[Catch: Exception -> 0x0234, TryCatch #0 {Exception -> 0x0234, blocks: (B:3:0x001b, B:5:0x0022, B:9:0x002c, B:12:0x0048, B:14:0x0052, B:19:0x0065, B:21:0x006e, B:23:0x007d, B:26:0x008b, B:29:0x00a8, B:31:0x00cb, B:33:0x00d1, B:35:0x00d6, B:37:0x00dc, B:39:0x00e4, B:41:0x00e9, B:43:0x00ef, B:45:0x00f7, B:46:0x00fa, B:48:0x0104, B:50:0x0110, B:54:0x0119, B:56:0x011f, B:57:0x0139, B:59:0x013f, B:60:0x0155, B:62:0x015c, B:64:0x0165, B:65:0x016a, B:69:0x0177, B:73:0x01a0, B:78:0x01a9, B:80:0x01b1, B:82:0x01b9, B:87:0x01c7, B:89:0x01fe, B:90:0x0201, B:92:0x0207, B:93:0x020a, B:95:0x0212, B:98:0x0219, B:101:0x0223, B:100:0x021f), top: B:106:0x001b }] */
    private final WebResourceResponse proxyExternalRequest(String urlStr, WebResourceRequest request) {
        String string;
        String str;
        String str2;
        HttpURLConnection httpURLConnection;
        int responseCode;
        String str3;
        String contentType;
        int i;
        String strSubstringBefore$default;
        String str4;
        Map mapMutableMapOf;
        String headerField;
        String headerField2;
        String str5;
        String headerField3;
        InputStream inputStream;
        String strEnsureApiKeySync$default;
        String str6;
        String method;
        Map<String, String> requestHeaders;
        String str7;
        Map<String, String> requestHeaders2;
        String str8;
        String method2;
        try {
            StringBuilder sb = new StringBuilder("Proxying: ");
            String method3 = request != null ? request.getMethod() : null;
            if (method3 == null) {
                method3 = "GET";
            }
            sb.append(method3);
            sb.append(' ');
            sb.append(urlStr);
            Log.d("KioskProxy", sb.toString());
            if (StringsKt.startsWith$default(urlStr, "https://api.windy.com/", false, 2, (Object) null)) {
                String secure = SecurePrefs.INSTANCE.getSecure(this.context, "windy_webcams_key");
                if (secure == null) {
                    string = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("windy_webcams_key", null);
                    if (string == null) {
                        string = "";
                    }
                } else {
                    string = secure;
                }
            } else {
                string = "";
            }
            if (string.length() > 0) {
                str = HttpHeaders.CONTENT_RANGE;
                if (!StringsKt.contains$default((CharSequence) urlStr, (CharSequence) "key=", false, 2, (Object) null)) {
                    str2 = urlStr + (StringsKt.contains$default((CharSequence) urlStr, (CharSequence) "?", false, 2, (Object) null) ? "&" : "?") + "key=" + Uri.encode(string);
                }
                URLConnection uRLConnectionOpenConnection = new URL(str2).openConnection();
                Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
                httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
                httpURLConnection.setConnectTimeout(10000);
                httpURLConnection.setReadTimeout(30000);
                httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, "WeatherStarKiosk/1.0");
                if (request != null && (method2 = request.getMethod()) != null) {
                    httpURLConnection.setRequestMethod(method2);
                }
                if (request != null && (requestHeaders2 = request.getRequestHeaders()) != null && (str8 = requestHeaders2.get(HttpHeaders.RANGE)) != null) {
                    httpURLConnection.setRequestProperty(HttpHeaders.RANGE, str8);
                }
                if (request != null && (requestHeaders = request.getRequestHeaders()) != null && (str7 = requestHeaders.get(HttpHeaders.CONTENT_TYPE)) != null) {
                    httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, str7);
                }
                if (StringsKt.startsWith$default(urlStr, "https://falcontechnix.com/onthe8s/", false, 2, (Object) null)) {
                    strEnsureApiKeySync$default = MusicApiService.ensureApiKeySync$default(this.musicApiService, false, 1, null);
                    str6 = strEnsureApiKeySync$default;
                    if (str6 != null && !StringsKt.isBlank(str6)) {
                        if (request != null) {
                            method = request.getMethod();
                        } else {
                            method = null;
                        }
                        for (Map.Entry entry : MusicApiService.buildSignedHeaders$default(this.musicApiService, deriveFalconAction(str2, method), strEnsureApiKeySync$default, null, 4, null).entrySet()) {
                            httpURLConnection.setRequestProperty((String) entry.getKey(), (String) entry.getValue());
                        }
                    }
                }
                if (StringsKt.startsWith$default(urlStr, "https://api.windy.com/", false, 2, (Object) null) && string.length() > 0) {
                    httpURLConnection.setRequestProperty("x-windy-api-key", string);
                }
                responseCode = httpURLConnection.getResponseCode();
                if (responseCode == 206) {
                    str3 = "Partial Content";
                } else {
                    str3 = "OK";
                }
                String str9 = str3;
                Log.d("KioskProxy", "Proxy response " + responseCode + " for " + urlStr);
                contentType = httpURLConnection.getContentType();
                if (contentType != null) {
                    i = 2;
                    strSubstringBefore$default = StringsKt.substringBefore$default(contentType, ';', (String) null, 2, (Object) null);
                    if (strSubstringBefore$default == null) {
                    }
                    if (!StringsKt.startsWith$default(strSubstringBefore$default, "audio/", false, i, (Object) null) || StringsKt.startsWith$default(strSubstringBefore$default, "image/", false, i, (Object) null) || Intrinsics.areEqual(strSubstringBefore$default, "application/octet-stream")) {
                        str4 = null;
                    } else {
                        str4 = "utf-8";
                    }
                    mapMutableMapOf = MapsKt.mutableMapOf(TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*"), TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET, POST, OPTIONS"), TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "Content-Type, X-OTE-Key, Range"), TuplesKt.to(HttpHeaders.CROSS_ORIGIN_RESOURCE_POLICY, "cross-origin"));
                    headerField = httpURLConnection.getHeaderField(HttpHeaders.CONTENT_LENGTH);
                    if (headerField != null) {
                        mapMutableMapOf.put(HttpHeaders.CONTENT_LENGTH, headerField);
                    }
                    headerField2 = httpURLConnection.getHeaderField(HttpHeaders.ACCEPT_RANGES);
                    if (headerField2 != null) {
                        mapMutableMapOf.put(HttpHeaders.ACCEPT_RANGES, headerField2);
                    }
                    str5 = str;
                    headerField3 = httpURLConnection.getHeaderField(str5);
                    if (headerField3 != null) {
                        mapMutableMapOf.put(str5, headerField3);
                    }
                    if (responseCode >= 400 || (inputStream = httpURLConnection.getErrorStream()) == null) {
                        inputStream = httpURLConnection.getInputStream();
                    }
                    return new WebResourceResponse(strSubstringBefore$default, str4, responseCode, str9, mapMutableMapOf, inputStream);
                }
                i = 2;
                strSubstringBefore$default = "application/octet-stream";
                if (StringsKt.startsWith$default(strSubstringBefore$default, "audio/", false, i, (Object) null)) {
                    str4 = null;
                } else {
                    str4 = null;
                }
                mapMutableMapOf = MapsKt.mutableMapOf(TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*"), TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET, POST, OPTIONS"), TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "Content-Type, X-OTE-Key, Range"), TuplesKt.to(HttpHeaders.CROSS_ORIGIN_RESOURCE_POLICY, "cross-origin"));
                headerField = httpURLConnection.getHeaderField(HttpHeaders.CONTENT_LENGTH);
                if (headerField != null) {
                    mapMutableMapOf.put(HttpHeaders.CONTENT_LENGTH, headerField);
                }
                headerField2 = httpURLConnection.getHeaderField(HttpHeaders.ACCEPT_RANGES);
                if (headerField2 != null) {
                    mapMutableMapOf.put(HttpHeaders.ACCEPT_RANGES, headerField2);
                }
                str5 = str;
                headerField3 = httpURLConnection.getHeaderField(str5);
                if (headerField3 != null) {
                    mapMutableMapOf.put(str5, headerField3);
                }
                if (responseCode >= 400) {
                    inputStream = httpURLConnection.getInputStream();
                } else {
                    inputStream = httpURLConnection.getInputStream();
                }
                return new WebResourceResponse(strSubstringBefore$default, str4, responseCode, str9, mapMutableMapOf, inputStream);
            }
            str = HttpHeaders.CONTENT_RANGE;
            str2 = urlStr;
            URLConnection uRLConnectionOpenConnection2 = new URL(str2).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection2, "null cannot be cast to non-null type java.net.HttpURLConnection");
            httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection2;
            httpURLConnection.setConnectTimeout(10000);
            httpURLConnection.setReadTimeout(30000);
            httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, "WeatherStarKiosk/1.0");
            if (request != null) {
                httpURLConnection.setRequestMethod(method2);
            }
            if (request != null) {
                httpURLConnection.setRequestProperty(HttpHeaders.RANGE, str8);
            }
            if (request != null) {
                httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, str7);
            }
            if (StringsKt.startsWith$default(urlStr, "https://falcontechnix.com/onthe8s/", false, 2, (Object) null)) {
                strEnsureApiKeySync$default = MusicApiService.ensureApiKeySync$default(this.musicApiService, false, 1, null);
                str6 = strEnsureApiKeySync$default;
                if (str6 != null) {
                    if (request != null) {
                        method = request.getMethod();
                    } else {
                        method = null;
                    }
                    while (r0.hasNext()) {
                        httpURLConnection.setRequestProperty((String) entry.getKey(), (String) entry.getValue());
                    }
                }
            }
            if (StringsKt.startsWith$default(urlStr, "https://api.windy.com/", false, 2, (Object) null)) {
                httpURLConnection.setRequestProperty("x-windy-api-key", string);
            }
            responseCode = httpURLConnection.getResponseCode();
            if (responseCode == 206) {
                str3 = "Partial Content";
            } else {
                str3 = "OK";
            }
            String str10 = str3;
            Log.d("KioskProxy", "Proxy response " + responseCode + " for " + urlStr);
            contentType = httpURLConnection.getContentType();
            if (contentType != null) {
                i = 2;
                strSubstringBefore$default = StringsKt.substringBefore$default(contentType, ';', (String) null, 2, (Object) null);
                if (strSubstringBefore$default == null) {
                }
                if (StringsKt.startsWith$default(strSubstringBefore$default, "audio/", false, i, (Object) null)) {
                    str4 = null;
                } else {
                    str4 = null;
                }
                mapMutableMapOf = MapsKt.mutableMapOf(TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*"), TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET, POST, OPTIONS"), TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "Content-Type, X-OTE-Key, Range"), TuplesKt.to(HttpHeaders.CROSS_ORIGIN_RESOURCE_POLICY, "cross-origin"));
                headerField = httpURLConnection.getHeaderField(HttpHeaders.CONTENT_LENGTH);
                if (headerField != null) {
                    mapMutableMapOf.put(HttpHeaders.CONTENT_LENGTH, headerField);
                }
                headerField2 = httpURLConnection.getHeaderField(HttpHeaders.ACCEPT_RANGES);
                if (headerField2 != null) {
                    mapMutableMapOf.put(HttpHeaders.ACCEPT_RANGES, headerField2);
                }
                str5 = str;
                headerField3 = httpURLConnection.getHeaderField(str5);
                if (headerField3 != null) {
                    mapMutableMapOf.put(str5, headerField3);
                }
                if (responseCode >= 400) {
                    inputStream = httpURLConnection.getInputStream();
                } else {
                    inputStream = httpURLConnection.getInputStream();
                }
                return new WebResourceResponse(strSubstringBefore$default, str4, responseCode, str10, mapMutableMapOf, inputStream);
            }
            i = 2;
            strSubstringBefore$default = "application/octet-stream";
            if (StringsKt.startsWith$default(strSubstringBefore$default, "audio/", false, i, (Object) null)) {
                str4 = null;
            } else {
                str4 = null;
            }
            mapMutableMapOf = MapsKt.mutableMapOf(TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*"), TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET, POST, OPTIONS"), TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "Content-Type, X-OTE-Key, Range"), TuplesKt.to(HttpHeaders.CROSS_ORIGIN_RESOURCE_POLICY, "cross-origin"));
            headerField = httpURLConnection.getHeaderField(HttpHeaders.CONTENT_LENGTH);
            if (headerField != null) {
                mapMutableMapOf.put(HttpHeaders.CONTENT_LENGTH, headerField);
            }
            headerField2 = httpURLConnection.getHeaderField(HttpHeaders.ACCEPT_RANGES);
            if (headerField2 != null) {
                mapMutableMapOf.put(HttpHeaders.ACCEPT_RANGES, headerField2);
            }
            str5 = str;
            headerField3 = httpURLConnection.getHeaderField(str5);
            if (headerField3 != null) {
                mapMutableMapOf.put(str5, headerField3);
            }
            if (responseCode >= 400) {
                inputStream = httpURLConnection.getInputStream();
            } else {
                inputStream = httpURLConnection.getInputStream();
            }
            return new WebResourceResponse(strSubstringBefore$default, str4, responseCode, str10, mapMutableMapOf, inputStream);
        } catch (Exception e) {
            Log.e("KioskProxy", "Proxy failed for " + urlStr + ": " + e.getMessage());
            return null;
        }
    }

    private final String deriveFalconAction(String urlStr, String requestMethod) {
        String queryParameter;
        String upperCase = null;
        try {
            queryParameter = Uri.parse(urlStr).getQueryParameter("action");
        } catch (Exception unused) {
            queryParameter = null;
        }
        String str = queryParameter;
        if (str != null && !StringsKt.isBlank(str)) {
            return queryParameter;
        }
        if (requestMethod != null) {
            upperCase = requestMethod.toUpperCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(upperCase, "toUpperCase(...)");
        }
        return Intrinsics.areEqual(upperCase, "POST") ? "post" : "request";
    }

    @Override // android.webkit.WebViewClient
    public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(request, "request");
        Uri url = request.getUrl();
        String string = url.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        if (StringsKt.startsWith$default(string, "https://pollen.googleapis.com/", false, 2, (Object) null)) {
            Log.w("KioskProxy", "BLOCKED Pollen API (hard-disabled): " + string);
            Map mapMapOf = MapsKt.mapOf(TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*"));
            byte[] bytes = "{\"error\":\"pollen api disabled\"}".getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
            return new WebResourceResponse("application/json", "utf-8", 403, "Disabled", mapMapOf, new ByteArrayInputStream(bytes));
        }
        SharedPreferences sharedPreferences = this.context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        String string2 = sharedPreferences.getString("google_api_enabled", "false");
        if (string2 == null) {
            string2 = "false";
        }
        if (!Intrinsics.areEqual(string2, "true")) {
            String string3 = sharedPreferences.getString("google_aqi_enabled", "false");
            if (string3 == null) {
                string3 = "false";
            }
            boolean z = !Intrinsics.areEqual(string3, "true");
            String string4 = sharedPreferences.getString("google_weather_enabled", "false");
            boolean z2 = !Intrinsics.areEqual(string4 != null ? string4 : "false", "true");
            boolean zStartsWith$default = StringsKt.startsWith$default(string, "https://airquality.googleapis.com/", false, 2, (Object) null);
            boolean zStartsWith$default2 = StringsKt.startsWith$default(string, "https://weather.googleapis.com/", false, 2, (Object) null);
            boolean zStartsWith$default3 = StringsKt.startsWith$default(string, "https://maps.googleapis.com/", false, 2, (Object) null);
            if ((zStartsWith$default && z) || ((zStartsWith$default2 && z2) || zStartsWith$default3)) {
                Log.w("KioskProxy", "BLOCKED billed endpoint (pref-disabled): " + string);
                Map mapMapOf2 = MapsKt.mapOf(TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*"));
                byte[] bytes2 = "{\"error\":\"endpoint disabled by user pref\"}".getBytes(Charsets.UTF_8);
                Intrinsics.checkNotNullExpressionValue(bytes2, "getBytes(...)");
                return new WebResourceResponse("application/json", "utf-8", 403, "Disabled", mapMapOf2, new ByteArrayInputStream(bytes2));
            }
        }
        WebResourceResponse webResourceResponseShouldInterceptRequest = this.assetLoader.shouldInterceptRequest(url);
        if (webResourceResponseShouldInterceptRequest != null) {
            return webResourceResponseShouldInterceptRequest;
        }
        if (Intrinsics.areEqual(url.getHost(), WebViewAssetLoader.DEFAULT_DOMAIN)) {
            return new WebResourceResponse("text/plain", "utf-8", 404, "Not Found", MapsKt.emptyMap(), new ByteArrayInputStream(new byte[0]));
        }
        if ((!StringsKt.startsWith$default(string, "https://archive.org/", false, 2, (Object) null) || !StringsKt.contains$default((CharSequence) string, (CharSequence) ".xml", false, 2, (Object) null)) && !StringsKt.startsWith$default(string, "https://ipinfo.io/", false, 2, (Object) null) && !StringsKt.startsWith$default(string, "https://ipapi.co/", false, 2, (Object) null) && !StringsKt.startsWith$default(string, "https://api.rainviewer.com/", false, 2, (Object) null) && !StringsKt.startsWith$default(string, "https://tilecache.rainviewer.com/", false, 2, (Object) null) && !StringsKt.startsWith$default(string, "https://falcontechnix.com/onthe8s/", false, 2, (Object) null) && !StringsKt.startsWith$default(string, "https://api.weather.gov/", false, 2, (Object) null) && !StringsKt.startsWith$default(string, "https://airquality.googleapis.com/", false, 2, (Object) null) && !StringsKt.startsWith$default(string, "https://pollen.googleapis.com/", false, 2, (Object) null) && !StringsKt.startsWith$default(string, "https://maps.googleapis.com/", false, 2, (Object) null)) {
            String str = string;
            if (!StringsKt.contains$default((CharSequence) str, (CharSequence) "basemaps.cartocdn.com/", false, 2, (Object) null) && !StringsKt.contains$default((CharSequence) str, (CharSequence) "mesonet.agron.iastate.edu/", false, 2, (Object) null) && !StringsKt.startsWith$default(string, "https://map.blitzortung.org/", false, 2, (Object) null) && !StringsKt.startsWith$default(string, "https://api.windy.com/", false, 2, (Object) null) && !StringsKt.startsWith$default(string, "https://images-webcams.windy.com/", false, 2, (Object) null) && !StringsKt.startsWith$default(string, "https://aviationweather.gov/", false, 2, (Object) null)) {
                return null;
            }
        }
        if (StringsKt.equals(request.getMethod(), "OPTIONS", true)) {
            return new WebResourceResponse("text/plain", "utf-8", CarUnit.IMPERIAL_GALLON, "No Content", MapsKt.mapOf(TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*"), TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS, "GET, POST, OPTIONS"), TuplesKt.to(HttpHeaders.ACCESS_CONTROL_ALLOW_HEADERS, "Content-Type, X-OTE-Key, Range"), TuplesKt.to(HttpHeaders.ACCESS_CONTROL_MAX_AGE, "86400")), new ByteArrayInputStream(new byte[0]));
        }
        return proxyExternalRequest(string, request);
    }

    @Override // android.webkit.WebViewClient
    public void onPageFinished(final WebView view, String url) {
        Intrinsics.checkNotNullParameter(view, "view");
        Intrinsics.checkNotNullParameter(url, "url");
        super.onPageFinished(view, url);
        if (!StringsKt.contains$default((CharSequence) url, (CharSequence) "/assets/web/", false, 2, (Object) null)) {
            view.evaluateJavascript("(function(){if(window.__kioskOK||!document.head||!document.body)return;window.__kioskOK=true;\n" + CollectionsKt.joinToString$default(this.assetFiles, "\n;\n", null, null, 0, null, new Function1<String, CharSequence>() { // from class: com.weatherstartv.KioskWebViewClient$onPageFinished$combined$1
                {
                    super(1);
                }

                @Override // kotlin.jvm.functions.Function1
                public final CharSequence invoke(String filename) throws IOException {
                    Intrinsics.checkNotNullParameter(filename, "filename");
                    InputStream inputStreamOpen = this.this$0.context.getAssets().open(filename);
                    Intrinsics.checkNotNullExpressionValue(inputStreamOpen, "open(...)");
                    Reader inputStreamReader = new InputStreamReader(inputStreamOpen, Charsets.UTF_8);
                    return TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192));
                }
            }, 30, null) + "\n})()", null);
        }
        if (this.bootVoicePlayed) {
            return;
        }
        this.bootVoicePlayed = true;
        SharedPreferences sharedPreferences = this.context.getSharedPreferences(LocationBridge.PREFS, 0);
        long j = sharedPreferences.getLong("boot_voice_last_played", 0L);
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - j >= this.bootVoiceCooldownMs) {
            sharedPreferences.edit().putLong("boot_voice_last_played", jCurrentTimeMillis).apply();
            view.postDelayed(new Runnable() { // from class: com.weatherstartv.KioskWebViewClient$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    KioskWebViewClient.onPageFinished$lambda$12(view);
                }
            }, 3000L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onPageFinished$lambda$12(WebView view) {
        Intrinsics.checkNotNullParameter(view, "$view");
        view.evaluateJavascript("(function(){if(window.__bootVoiceDone)return;window.__bootVoiceDone=true;if(window.Android&&window.Android.speak)window.Android.speak('Booting the Weather Star 5000 system, an open source project presented by Falcon Technix')})()", null);
    }
}
