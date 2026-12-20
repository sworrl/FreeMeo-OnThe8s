package com.weatherstartv;

import android.content.Context;
import android.util.Log;
import com.google.common.net.HttpHeaders;
import fi.iki.elonen.NanoHTTPD;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import kotlin.Metadata;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: WebDisplayServer.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0012\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\u0018\u0000 \u00152\u00020\u0001:\u0001\u0015B5\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\b\b\u0002\u0010\u0004\u001a\u00020\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007\u0012\u0012\b\u0002\u0010\b\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\n\u0018\u00010\t¢\u0006\u0002\u0010\u000bJ\u0010\u0010\f\u001a\u00020\u00052\u0006\u0010\r\u001a\u00020\u0005H\u0002J\u0010\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0016J\u0010\u0010\u0012\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u0011H\u0002J\u0006\u0010\u0013\u001a\u00020\u0014R\u0018\u0010\b\u001a\f\u0012\u0006\u0012\u0004\u0018\u00010\n\u0018\u00010\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0016"}, d2 = {"Lcom/weatherstartv/WebDisplayServer;", "Lfi/iki/elonen/NanoHTTPD;", "context", "Landroid/content/Context;", "bindAddress", "", "port", "", "captureFrame", "Lkotlin/Function0;", "", "(Landroid/content/Context;Ljava/lang/String;ILkotlin/jvm/functions/Function0;)V", "mimeFor", "path", "serve", "Lfi/iki/elonen/NanoHTTPD$Response;", "session", "Lfi/iki/elonen/NanoHTTPD$IHTTPSession;", "serveInner", "startSafely", "", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WebDisplayServer extends NanoHTTPD {
    private static final String ASSET_ROOT = "onthe8s";

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String TAG = "WebDisplayServer";
    private final Function0<byte[]> captureFrame;
    private final Context context;

    public /* synthetic */ WebDisplayServer(Context context, String str, int i, Function0 function0, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? "127.0.0.1" : str, (i2 & 4) != 0 ? 8089 : i, (i2 & 8) != 0 ? null : function0);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public WebDisplayServer(Context context, String bindAddress, int i, Function0<byte[]> function0) {
        super(bindAddress, i);
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(bindAddress, "bindAddress");
        this.context = context;
        this.captureFrame = function0;
    }

    /* JADX INFO: compiled from: WebDisplayServer.kt */
    @Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\n"}, d2 = {"Lcom/weatherstartv/WebDisplayServer$Companion;", "", "()V", "ASSET_ROOT", "", "TAG", "shouldExposeOnLan", "", "context", "Landroid/content/Context;", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final boolean shouldExposeOnLan(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            String string = context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("web_server_lan_expose", "false");
            return Intrinsics.areEqual(string != null ? string : "false", "true");
        }
    }

    @Override // fi.iki.elonen.NanoHTTPD
    public NanoHTTPD.Response serve(NanoHTTPD.IHTTPSession session) {
        Intrinsics.checkNotNullParameter(session, "session");
        NanoHTTPD.Response responseServeInner = serveInner(session);
        responseServeInner.addHeader(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "*");
        return responseServeInner;
    }

    private final NanoHTTPD.Response serveInner(NanoHTTPD.IHTTPSession session) {
        String uri = session.getUri();
        Intrinsics.checkNotNullExpressionValue(uri, "getUri(...)");
        String strRemovePrefix = StringsKt.removePrefix(uri, (CharSequence) "/");
        if (strRemovePrefix.length() == 0) {
            strRemovePrefix = "";
        }
        String str = strRemovePrefix;
        String str2 = str;
        if (StringsKt.contains$default((CharSequence) str2, (CharSequence) "..", false, 2, (Object) null)) {
            NanoHTTPD.Response responseNewFixedLengthResponse = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.BAD_REQUEST, "text/plain", "Bad path");
            Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse, "newFixedLengthResponse(...)");
            return responseNewFixedLengthResponse;
        }
        if (str2.length() == 0 || Intrinsics.areEqual(str, "index.html")) {
            NanoHTTPD.Response responseNewFixedLengthResponse2 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, "text/html; charset=utf-8", "<!DOCTYPE html>\n<html lang=\"en\">\n<head>\n<meta charset=\"utf-8\">\n<title>On the 8's — Live Frame</title>\n<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">\n<style>\nhtml,body{margin:0;padding:0;background:#000;width:100%;height:100%;overflow:hidden;font-family:sans-serif;}\n#stage{position:fixed;inset:0;display:flex;align-items:center;justify-content:center;background:#000;}\n#frame{max-width:100%;max-height:100%;width:auto;height:auto;image-rendering:pixelated;image-rendering:crisp-edges;}\n#status{position:fixed;bottom:6px;right:8px;color:#445;font-size:11px;letter-spacing:1px;opacity:0.5;pointer-events:none;}\n.err #status{color:#ff8;}\n</style>\n</head>\n<body>\n<div id=\"stage\"><img id=\"frame\" alt=\"frame display\"></div>\n<div id=\"status\">CONNECTING…</div>\n<script>\n(function(){\n  var img=document.getElementById('frame');\n  var status=document.getElementById('status');\n  var body=document.body;\n  var inFlight=false, lastOk=0, intervalMs=2000;\n  function tick(){\n    if(inFlight)return;\n    inFlight=true;\n    var probe=new Image();\n    probe.onload=function(){\n      img.src=probe.src;\n      lastOk=Date.now();\n      body.classList.remove('err');\n      status.textContent='LIVE · '+new Date().toLocaleTimeString();\n      inFlight=false;\n    };\n    probe.onerror=function(){\n      body.classList.add('err');\n      var since=lastOk?Math.round((Date.now()-lastOk)/1000)+'s ago':'never';\n      status.textContent='OFFLINE · last seen '+since;\n      inFlight=false;\n    };\n    probe.src='/snapshot.jpg?t='+Date.now();\n  }\n  tick();\n  setInterval(tick,intervalMs);\n  // Kill default right-click so the browser's native menu doesn't steal focus.\n  document.addEventListener('contextmenu',function(e){e.preventDefault();});\n})();\n</script>\n</body>\n</html>\n");
            Intrinsics.checkNotNullExpressionValue(responseNewFixedLengthResponse2, "newFixedLengthResponse(...)");
            return responseNewFixedLengthResponse2;
        }
        if (Intrinsics.areEqual(str, "snapshot.jpg")) {
            Function0<byte[]> function0 = this.captureFrame;
            byte[] bArrInvoke = function0 != null ? function0.invoke() : null;
            if (bArrInvoke != null) {
                NanoHTTPD.Response responseNewFixedLengthResponse3 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.OK, "image/jpeg", new ByteArrayInputStream(bArrInvoke), bArrInvoke.length);
                responseNewFixedLengthResponse3.addHeader(HttpHeaders.CACHE_CONTROL, "no-store, no-cache, must-revalidate");
                responseNewFixedLengthResponse3.addHeader(HttpHeaders.PRAGMA, "no-cache");
                Intrinsics.checkNotNull(responseNewFixedLengthResponse3);
                return responseNewFixedLengthResponse3;
            }
            NanoHTTPD.Response responseNewFixedLengthResponse4 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.SERVICE_UNAVAILABLE, "text/plain", "no frame");
            Intrinsics.checkNotNull(responseNewFixedLengthResponse4);
            return responseNewFixedLengthResponse4;
        }
        String str3 = "onthe8s/" + str;
        try {
            String strMimeFor = mimeFor(str);
            InputStream inputStreamOpen = this.context.getAssets().open(str3);
            Intrinsics.checkNotNullExpressionValue(inputStreamOpen, "open(...)");
            NanoHTTPD.Response responseNewChunkedResponse = NanoHTTPD.newChunkedResponse(NanoHTTPD.Response.Status.OK, strMimeFor, inputStreamOpen);
            Intrinsics.checkNotNull(responseNewChunkedResponse);
            return responseNewChunkedResponse;
        } catch (IOException unused) {
            NanoHTTPD.Response responseNewFixedLengthResponse5 = NanoHTTPD.newFixedLengthResponse(NanoHTTPD.Response.Status.NOT_FOUND, "text/plain", "Not found");
            Intrinsics.checkNotNull(responseNewFixedLengthResponse5);
            return responseNewFixedLengthResponse5;
        }
    }

    private final String mimeFor(String path) {
        if (StringsKt.endsWith$default(path, ".html", false, 2, (Object) null)) {
            return NanoHTTPD.MIME_HTML;
        }
        if (StringsKt.endsWith$default(path, ".css", false, 2, (Object) null)) {
            return "text/css";
        }
        if (StringsKt.endsWith$default(path, ".js", false, 2, (Object) null) || StringsKt.endsWith$default(path, ".mjs", false, 2, (Object) null)) {
            return "application/javascript";
        }
        if (StringsKt.endsWith$default(path, ".json", false, 2, (Object) null)) {
            return "application/json";
        }
        if (StringsKt.endsWith$default(path, ".woff", false, 2, (Object) null)) {
            return "font/woff";
        }
        if (StringsKt.endsWith$default(path, ".woff2", false, 2, (Object) null)) {
            return "font/woff2";
        }
        if (StringsKt.endsWith$default(path, ".png", false, 2, (Object) null)) {
            return "image/png";
        }
        if (StringsKt.endsWith$default(path, ".webp", false, 2, (Object) null)) {
            return "image/webp";
        }
        if (StringsKt.endsWith$default(path, ".jpg", false, 2, (Object) null) || StringsKt.endsWith$default(path, ".jpeg", false, 2, (Object) null)) {
            return "image/jpeg";
        }
        if (StringsKt.endsWith$default(path, ".gif", false, 2, (Object) null)) {
            return "image/gif";
        }
        if (StringsKt.endsWith$default(path, ".svg", false, 2, (Object) null)) {
            return "image/svg+xml";
        }
        return StringsKt.endsWith$default(path, ".ico", false, 2, (Object) null) ? "image/x-icon" : "application/octet-stream";
    }

    public final void startSafely() {
        try {
            start(NanoHTTPD.SOCKET_READ_TIMEOUT, false);
            Log.d(TAG, "Web display server up on " + getHostname() + ':' + getListeningPort());
        } catch (Exception e) {
            Log.e(TAG, "Failed to start web display server: " + e.getMessage());
        }
    }
}
