package com.weatherstartv;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.util.Log;
import android.webkit.ConsoleMessage;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import androidx.core.app.NotificationCompat;
import androidx.webkit.ProxyConfig;
import fi.iki.elonen.NanoHTTPD;
import java.io.File;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import org.json.JSONObject;

/* JADX INFO: compiled from: PluginCardOverlay.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\t\n\u0002\b\u0003\u0018\u0000 %2\u00020\u0001:\u0002%&B%\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0006\u0010\u001c\u001a\u00020\u0011J\u0006\u0010\u001d\u001a\u00020\u0011J(\u0010\u001e\u001a\u00020\u00112\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\n2\u0006\u0010\"\u001a\u00020\n2\b\b\u0002\u0010#\u001a\u00020$R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010\u000f\u001a\n\u0012\u0004\u0012\u00020\u0011\u0018\u00010\u0010X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0012\u0010\u0013\"\u0004\b\u0014\u0010\u0015R\"\u0010\u0017\u001a\u0004\u0018\u00010\n2\b\u0010\u0016\u001a\u0004\u0018\u00010\n@BX\u0086\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0019R\u000e\u0010\u001a\u001a\u00020\u001bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006'"}, d2 = {"Lcom/weatherstartv/PluginCardOverlay;", "Landroid/widget/FrameLayout;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "currentConfig", "", "currentData", "currentMeta", "handler", "Landroid/os/Handler;", "onDismissed", "Lkotlin/Function0;", "", "getOnDismissed", "()Lkotlin/jvm/functions/Function0;", "setOnDismissed", "(Lkotlin/jvm/functions/Function0;)V", "<set-?>", "showing", "getShowing", "()Ljava/lang/String;", "webView", "Landroid/webkit/WebView;", "cleanup", "dismiss", "showPlugin", "plugin", "Lcom/weatherstartv/PluginManager$PluginInfo;", "data", "config", "duration", "", "Companion", "PluginBridge", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PluginCardOverlay extends FrameLayout {
    private static final String TAG = "PluginCard";
    private volatile String currentConfig;
    private volatile String currentData;
    private volatile String currentMeta;
    private final Handler handler;
    private Function0<Unit> onDismissed;
    private volatile String showing;
    private final WebView webView;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public PluginCardOverlay(Context context) {
        this(context, null, 0, 6, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public PluginCardOverlay(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public final Function0<Unit> getOnDismissed() {
        return this.onDismissed;
    }

    public final String getShowing() {
        return this.showing;
    }

    public final void setOnDismissed(Function0<Unit> function0) {
        this.onDismissed = function0;
    }

    public /* synthetic */ PluginCardOverlay(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public PluginCardOverlay(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        Intrinsics.checkNotNullParameter(context, "context");
        this.handler = new Handler(Looper.getMainLooper());
        this.currentData = "{}";
        this.currentConfig = "{}";
        this.currentMeta = "{}";
        setBackgroundColor(0);
        setVisibility(8);
        WebView webView = new WebView(context);
        webView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        webView.setBackgroundColor(0);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setCacheMode(-1);
        webView.getSettings().setAllowFileAccess(true);
        webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
        webView.getSettings().setMixedContentMode(2);
        webView.setWebChromeClient(new WebChromeClient() { // from class: com.weatherstartv.PluginCardOverlay$1$1
            @Override // android.webkit.WebChromeClient
            public boolean onConsoleMessage(ConsoleMessage m) {
                Intrinsics.checkNotNullParameter(m, "m");
                Log.d("PluginCard", "console[" + m.messageLevel() + "] " + m.message() + " (" + m.sourceId() + ':' + m.lineNumber() + ')');
                return true;
            }
        });
        webView.addJavascriptInterface(new PluginBridge(), "Android");
        this.webView = webView;
        addView(webView);
    }

    public static /* synthetic */ void showPlugin$default(PluginCardOverlay pluginCardOverlay, PluginManager.PluginInfo pluginInfo, String str, String str2, long j, int i, Object obj) {
        if ((i & 8) != 0) {
            j = pluginInfo.getDuration();
        }
        pluginCardOverlay.showPlugin(pluginInfo, str, str2, j);
    }

    /* JADX WARN: Code duplicated, block: B:14:0x00fe  */
    /* JADX WARN: Code duplicated, block: B:16:0x0104  */
    /* JADX WARN: Code duplicated, block: B:17:0x0139  */
    /* JADX WARN: Instruction removed from duplicated block: B:17:0x0139, please report this as an issue */
    public final void showPlugin(PluginManager.PluginInfo plugin, String data, String config, long duration) {
        MatchResult matchResultFind$default;
        String string;
        String str;
        Intrinsics.checkNotNullParameter(plugin, "plugin");
        Intrinsics.checkNotNullParameter(data, "data");
        Intrinsics.checkNotNullParameter(config, "config");
        Log.d(TAG, "Showing plugin: " + plugin.getName() + " for " + duration + "ms");
        File file = new File(plugin.getDir(), plugin.getCardFile());
        if (!file.exists()) {
            Log.e(TAG, "Card file not found: " + file.getAbsolutePath());
            this.handler.post(new Runnable() { // from class: com.weatherstartv.PluginCardOverlay$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    PluginCardOverlay.showPlugin$lambda$1(this.f$0);
                }
            });
            return;
        }
        this.currentData = data;
        this.currentConfig = config;
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("id", plugin.getId());
        jSONObject.put("name", plugin.getName());
        jSONObject.put("version", plugin.getVersion());
        jSONObject.put("duration", duration);
        String string2 = jSONObject.toString();
        Intrinsics.checkNotNullExpressionValue(string2, "toString(...)");
        this.currentMeta = string2;
        try {
            String text$default = FilesKt.readText$default(file, null, 1, null);
            Regex regex = new Regex("(?i)<head[^>]*>");
            Regex regex2 = new Regex("(?i)<html[^>]*>");
            String str2 = text$default;
            MatchResult matchResultFind$default2 = Regex.find$default(regex, str2, 0, 2, null);
            if (matchResultFind$default2 != null) {
                StringBuilder sb = new StringBuilder();
                String strSubstring = text$default.substring(0, matchResultFind$default2.getRange().getLast() + 1);
                Intrinsics.checkNotNullExpressionValue(strSubstring, "substring(...)");
                sb.append(strSubstring);
                sb.append("<script>window.pluginData=JSON.parse(Android.getPluginData());window.pluginConfig=JSON.parse(Android.getPluginConfig());window.pluginMeta=JSON.parse(Android.getPluginMeta());</script>");
                String strSubstring2 = text$default.substring(matchResultFind$default2.getRange().getLast() + 1);
                Intrinsics.checkNotNullExpressionValue(strSubstring2, "substring(...)");
                sb.append(strSubstring2);
                string = sb.toString();
                if (string == null) {
                    matchResultFind$default = Regex.find$default(regex2, str2, 0, 2, null);
                    if (matchResultFind$default != null) {
                        StringBuilder sb2 = new StringBuilder();
                        String strSubstring3 = text$default.substring(0, matchResultFind$default.getRange().getLast() + 1);
                        Intrinsics.checkNotNullExpressionValue(strSubstring3, "substring(...)");
                        sb2.append(strSubstring3);
                        sb2.append("<head><script>window.pluginData=JSON.parse(Android.getPluginData());window.pluginConfig=JSON.parse(Android.getPluginConfig());window.pluginMeta=JSON.parse(Android.getPluginMeta());</script></head>");
                        String strSubstring4 = text$default.substring(matchResultFind$default.getRange().getLast() + 1);
                        Intrinsics.checkNotNullExpressionValue(strSubstring4, "substring(...)");
                        sb2.append(strSubstring4);
                        string = sb2.toString();
                    } else {
                        string = "<script>window.pluginData=JSON.parse(Android.getPluginData());window.pluginConfig=JSON.parse(Android.getPluginConfig());window.pluginMeta=JSON.parse(Android.getPluginMeta());</script>" + text$default;
                    }
                }
            } else {
                matchResultFind$default = Regex.find$default(regex2, str2, 0, 2, null);
                if (matchResultFind$default != null) {
                    StringBuilder sb3 = new StringBuilder();
                    String strSubstring5 = text$default.substring(0, matchResultFind$default.getRange().getLast() + 1);
                    Intrinsics.checkNotNullExpressionValue(strSubstring5, "substring(...)");
                    sb3.append(strSubstring5);
                    sb3.append("<head><script>window.pluginData=JSON.parse(Android.getPluginData());window.pluginConfig=JSON.parse(Android.getPluginConfig());window.pluginMeta=JSON.parse(Android.getPluginMeta());</script></head>");
                    String strSubstring6 = text$default.substring(matchResultFind$default.getRange().getLast() + 1);
                    Intrinsics.checkNotNullExpressionValue(strSubstring6, "substring(...)");
                    sb3.append(strSubstring6);
                    string = sb3.toString();
                } else {
                    string = "<script>window.pluginData=JSON.parse(Android.getPluginData());window.pluginConfig=JSON.parse(Android.getPluginConfig());window.pluginMeta=JSON.parse(Android.getPluginMeta());</script>" + text$default;
                }
            }
            String str3 = string;
            this.webView.setWebViewClient(new WebViewClient() { // from class: com.weatherstartv.PluginCardOverlay.showPlugin.3
                @Override // android.webkit.WebViewClient
                public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                    Log.e(PluginCardOverlay.TAG, "WebView error " + errorCode + ": " + description + " (" + failingUrl + ')');
                }
            });
            if (Intrinsics.areEqual(plugin.getOrigin(), ProxyConfig.MATCH_HTTP)) {
                str = "http://127.0.0.1:8088/plugins/" + plugin.getId() + '/';
            } else {
                str = "file://" + plugin.getDir().getAbsolutePath() + '/';
            }
            this.showing = plugin.getId();
            setAlpha(0.0f);
            setVisibility(0);
            this.webView.onResume();
            this.webView.resumeTimers();
            this.webView.loadDataWithBaseURL(str, str3, NanoHTTPD.MIME_HTML, "UTF-8", null);
            animate().alpha(1.0f).setDuration(500L).start();
            this.handler.removeCallbacksAndMessages(null);
            this.handler.postDelayed(new Runnable() { // from class: com.weatherstartv.PluginCardOverlay$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    PluginCardOverlay.showPlugin$lambda$6(this.f$0);
                }
            }, duration);
        } catch (Exception e) {
            Log.e(TAG, "Failed to read card: " + e.getMessage());
            this.handler.post(new Runnable() { // from class: com.weatherstartv.PluginCardOverlay$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    PluginCardOverlay.showPlugin$lambda$3(this.f$0);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showPlugin$lambda$1(PluginCardOverlay this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Function0<Unit> function0 = this$0.onDismissed;
        if (function0 != null) {
            function0.invoke();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showPlugin$lambda$3(PluginCardOverlay this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Function0<Unit> function0 = this$0.onDismissed;
        if (function0 != null) {
            function0.invoke();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showPlugin$lambda$6(PluginCardOverlay this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.dismiss();
    }

    public final void dismiss() {
        this.handler.removeCallbacksAndMessages(null);
        if (this.showing == null) {
            return;
        }
        this.showing = null;
        animate().alpha(0.0f).setDuration(400L).withEndAction(new Runnable() { // from class: com.weatherstartv.PluginCardOverlay$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                PluginCardOverlay.dismiss$lambda$7(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void dismiss$lambda$7(PluginCardOverlay this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.setVisibility(8);
        this$0.webView.loadUrl("about:blank");
        this$0.webView.onPause();
        Function0<Unit> function0 = this$0.onDismissed;
        if (function0 != null) {
            function0.invoke();
        }
    }

    public final void cleanup() {
        this.handler.removeCallbacksAndMessages(null);
        this.webView.destroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: PluginCardOverlay.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0004\b\u0082\u0004\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0007J\b\u0010\u0005\u001a\u00020\u0004H\u0007J\b\u0010\u0006\u001a\u00020\u0004H\u0007J\b\u0010\u0007\u001a\u00020\bH\u0007J\u0010\u0010\t\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\u000bH\u0007J\u0010\u0010\f\u001a\u00020\b2\u0006\u0010\r\u001a\u00020\u0004H\u0007J\b\u0010\u000e\u001a\u00020\bH\u0007¨\u0006\u000f"}, d2 = {"Lcom/weatherstartv/PluginCardOverlay$PluginBridge;", "", "(Lcom/weatherstartv/PluginCardOverlay;)V", "getPluginConfig", "", "getPluginData", "getPluginMeta", "pluginDismiss", "", "pluginExtend", "ms", "", "pluginLog", NotificationCompat.CATEGORY_MESSAGE, "pluginReady", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    final class PluginBridge {
        public PluginBridge() {
        }

        @JavascriptInterface
        public final void pluginReady() {
            Log.d(PluginCardOverlay.TAG, "Plugin signaled ready");
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void pluginDismiss$lambda$0(PluginCardOverlay this$0) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            this$0.dismiss();
        }

        @JavascriptInterface
        public final void pluginDismiss() {
            Handler handler = PluginCardOverlay.this.handler;
            final PluginCardOverlay pluginCardOverlay = PluginCardOverlay.this;
            handler.post(new Runnable() { // from class: com.weatherstartv.PluginCardOverlay$PluginBridge$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    PluginCardOverlay.PluginBridge.pluginDismiss$lambda$0(pluginCardOverlay);
                }
            });
        }

        @JavascriptInterface
        public final void pluginExtend(final long ms) {
            Handler handler = PluginCardOverlay.this.handler;
            final PluginCardOverlay pluginCardOverlay = PluginCardOverlay.this;
            handler.post(new Runnable() { // from class: com.weatherstartv.PluginCardOverlay$PluginBridge$$ExternalSyntheticLambda1
                @Override // java.lang.Runnable
                public final void run() {
                    PluginCardOverlay.PluginBridge.pluginExtend$lambda$2(pluginCardOverlay, ms);
                }
            });
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void pluginExtend$lambda$2(final PluginCardOverlay this$0, long j) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            if (this$0.getShowing() == null) {
                return;
            }
            this$0.handler.removeCallbacksAndMessages(null);
            this$0.handler.postDelayed(new Runnable() { // from class: com.weatherstartv.PluginCardOverlay$PluginBridge$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    PluginCardOverlay.PluginBridge.pluginExtend$lambda$2$lambda$1(this$0);
                }
            }, RangesKt.coerceIn(j, 1000L, 600000L));
            Log.d(PluginCardOverlay.TAG, "Plugin extended for " + j + "ms");
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void pluginExtend$lambda$2$lambda$1(PluginCardOverlay this$0) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            this$0.dismiss();
        }

        @JavascriptInterface
        public final void pluginLog(String msg) {
            Intrinsics.checkNotNullParameter(msg, "msg");
            Log.d(PluginCardOverlay.TAG, "Plugin: " + msg);
        }

        @JavascriptInterface
        public final String getPluginData() {
            return PluginCardOverlay.this.currentData;
        }

        @JavascriptInterface
        public final String getPluginConfig() {
            return PluginCardOverlay.this.currentConfig;
        }

        @JavascriptInterface
        public final String getPluginMeta() {
            return PluginCardOverlay.this.currentMeta;
        }
    }
}
