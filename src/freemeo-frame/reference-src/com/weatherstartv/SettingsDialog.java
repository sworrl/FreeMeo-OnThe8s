package com.weatherstartv;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Process;
import android.provider.Settings;
import android.support.v4.media.session.PlaybackStateCompat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.webkit.ValueCallback;
import android.webkit.WebView;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.exifinterface.media.ExifInterface;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentActivity;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;
import kotlin.jvm.internal.Ref;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.ranges.RangesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import kotlin.text.Typography;
import kotlinx.coroutines.DebugKt;
import org.json.JSONException;

/* JADX INFO: compiled from: SettingsDialog.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000º\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u0011\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0013\n\u0002\u0010\u000b\n\u0002\b\f\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 o2\u00020\u0001:\u0001oB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0007\u001a\u00020\bH\u0002J\u0010\u0010\t\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\u000bH\u0002J\u0010\u0010\f\u001a\u00020\b2\u0006\u0010\r\u001a\u00020\u000eH\u0002J \u0010\u000f\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J \u0010\u0015\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0016\u001a\u00020\u0017H\u0002Jg\u0010\u0018\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u001b\u001a\u00020\u000b2\u0006\u0010\u001c\u001a\u00020\u000b2\u0018\u0010\u001d\u001a\u0014\u0012\u0010\u0012\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\u000b0\u001f0\u001e2\u0016\b\u0002\u0010 \u001a\u0010\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\b\u0018\u00010!H\u0002¢\u0006\u0002\u0010\"J \u0010#\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J \u0010$\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J\u0018\u0010%\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J\u0018\u0010&\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u0012H\u0002J \u0010'\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J\u0018\u0010(\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u0012H\u0002J\u0010\u0010)\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000eH\u0002Jd\u0010*\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010+\u001a\u00020\u001a2\u0006\u0010,\u001a\u00020\u001a2\u0006\u0010-\u001a\u00020\u001a2\u0006\u0010.\u001a\u00020\u001a2\u0006\u0010/\u001a\u00020\u000b2\u0016\b\u0002\u00100\u001a\u0010\u0012\u0004\u0012\u00020\u001a\u0012\u0004\u0012\u00020\u000b\u0018\u00010!2\u0012\u0010 \u001a\u000e\u0012\u0004\u0012\u00020\u001a\u0012\u0004\u0012\u00020\b0!H\u0002J\\\u00101\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u00102\u001a\u00020\u001a2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u001b\u001a\u00020\u000b2\u0006\u0010\u001c\u001a\u00020\u000b2\b\b\u0002\u00103\u001a\u00020\u000b2\b\b\u0002\u00104\u001a\u00020\u000b2\u0016\b\u0002\u0010 \u001a\u0010\u0012\u0004\u0012\u000205\u0012\u0004\u0012\u00020\b\u0018\u00010!H\u0002J \u00106\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J\u0018\u00107\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J\u0018\u00108\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\u0006\u0010\u0011\u001a\u00020\u0012H\u0002J\u0010\u00109\u001a\u00020\u001a2\u0006\u0010:\u001a\u00020\u001aH\u0002J\u0010\u0010;\u001a\u00020\b2\u0006\u0010<\u001a\u00020\u000bH\u0002J\u0010\u0010=\u001a\u00020\u000b2\u0006\u0010>\u001a\u00020\u001aH\u0002J\u0010\u0010?\u001a\u00020\u000b2\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J\u0010\u0010@\u001a\u00020\b2\u0006\u0010A\u001a\u00020BH\u0002J\u0012\u0010C\u001a\u00020\b2\b\u0010D\u001a\u0004\u0018\u00010EH\u0016J&\u0010F\u001a\u0004\u0018\u00010\u000e2\u0006\u0010G\u001a\u00020H2\b\u0010I\u001a\u0004\u0018\u00010J2\b\u0010D\u001a\u0004\u0018\u00010EH\u0016J\b\u0010K\u001a\u00020\bH\u0016J\b\u0010L\u001a\u00020\bH\u0016J\u001a\u0010M\u001a\u00020\b2\u0006\u0010\u0010\u001a\u00020\u000e2\b\u0010D\u001a\u0004\u0018\u00010EH\u0016J\u0010\u0010N\u001a\u00020\u000b2\u0006\u0010O\u001a\u00020\u000bH\u0002J\u0018\u0010P\u001a\u00020\u001a2\u0006\u0010O\u001a\u00020\u000b2\u0006\u0010Q\u001a\u00020\u001aH\u0002J\b\u0010R\u001a\u00020\bH\u0002J\"\u0010S\u001a\u00020T2\u0006\u0010U\u001a\u00020\u001a2\u0006\u0010V\u001a\u00020\u001a2\b\b\u0002\u0010W\u001a\u00020XH\u0002J\u000e\u0010Y\u001a\u00020\b2\u0006\u0010Z\u001a\u00020\u0004J\u000e\u0010[\u001a\u00020\b2\u0006\u0010\\\u001a\u00020\u0006J*\u0010]\u001a\u00020\b2\b\u0010^\u001a\u0004\u0018\u00010_2\b\u0010`\u001a\u0004\u0018\u00010a2\f\u0010b\u001a\b\u0012\u0004\u0012\u00020\b0cH\u0002J*\u0010d\u001a\u00020\b2\b\u0010e\u001a\u0004\u0018\u00010f2\u0006\u0010U\u001a\u00020\u001a2\u0006\u0010V\u001a\u00020\u001a2\u0006\u0010g\u001a\u00020\u001aH\u0002J\u001a\u0010h\u001a\u00020\b2\b\u0010e\u001a\u0004\u0018\u00010f2\u0006\u0010i\u001a\u000205H\u0002J\"\u0010j\u001a\u00020\b2\b\u0010k\u001a\u0004\u0018\u00010l2\u0006\u0010m\u001a\u00020\u001a2\u0006\u0010.\u001a\u00020\u001aH\u0002J\u0018\u0010n\u001a\u00020\b2\u0006\u0010O\u001a\u00020\u000b2\u0006\u0010:\u001a\u00020\u001aH\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006p"}, d2 = {"Lcom/weatherstartv/SettingsDialog;", "Landroidx/fragment/app/DialogFragment;", "()V", "locationBridge", "Lcom/weatherstartv/LocationBridge;", "webView", "Landroid/webkit/WebView;", "applyFullscreen", "", "applyLiveScript", "script", "", "applyModernStyling", "root", "Landroid/view/View;", "bindApiKeys", "view", "prefs", "Landroid/content/SharedPreferences;", "ctx", "Landroid/content/Context;", "bindAudio", "audioManager", "Landroid/media/AudioManager;", "bindCycleButton", "buttonId", "", "key", "default", "options", "", "Lkotlin/Pair;", "onChange", "Lkotlin/Function1;", "(Landroid/view/View;ILandroid/content/SharedPreferences;Ljava/lang/String;Ljava/lang/String;[Lkotlin/Pair;Lkotlin/jvm/functions/Function1;)V", "bindDeviceControls", "bindDisplayEffects", "bindFrameoSandbox", "bindNightMode", "bindPhotoFrame", "bindRadar", "bindSectionNavigation", "bindSeekBar", "seekId", "labelId", "initial", "max", "suffix", "displayTransform", "bindSwitch", "switchId", "trueVal", "falseVal", "", "bindSystem", "bindUploadReceiptBanner", "bindWeatherDisplay", "dp", "value", "execRootCommand", "command", "formatTimeout", "timeoutMs", "lanIp", "launchIntentSafely", "intent", "Landroid/content/Intent;", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onCreateView", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "onResume", "onStart", "onViewCreated", "readSystemProperty", "name", "readSystemSettingInt", "defaultValue", "restartApp", "roundedDrawable", "Landroid/graphics/drawable/GradientDrawable;", "fillColor", "strokeColor", "radiusDp", "", "setLocationBridge", "lb", "setWebView", "wv", "showGoogleAlbumPicker", "mainActivity", "Lcom/weatherstartv/MainActivity;", "summaryView", "Landroid/widget/TextView;", "refresh", "Lkotlin/Function0;", "styleButton", "button", "Landroid/widget/Button;", "textColor", "styleNavButton", "active", "tintSeekBar", "sb", "Landroid/widget/SeekBar;", NotificationCompat.CATEGORY_PROGRESS, "writeSystemSettingInt", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SettingsDialog extends DialogFragment {
    public static final String TAG = "SettingsDialog";
    private LocationBridge locationBridge;
    private WebView webView;
    private static final int COLOR_BG_TOP = Color.parseColor("#091427");
    private static final int COLOR_BG_BOTTOM = Color.parseColor("#13213A");
    private static final int COLOR_SURFACE_ROW = Color.parseColor("#1A2B44");
    private static final int COLOR_SURFACE_CARD = Color.parseColor("#1A2940");
    private static final int COLOR_INPUT_BG = Color.parseColor("#0F1A2C");
    private static final int COLOR_BORDER = Color.parseColor("#2D486A");
    private static final int COLOR_ACCENT = Color.parseColor("#63C9FF");
    private static final int COLOR_ACCENT_STROKE = Color.parseColor("#8CD9FF");
    private static final int COLOR_PRIMARY_BUTTON = Color.parseColor("#2B7FD6");
    private static final int COLOR_DANGER_BUTTON = Color.parseColor("#8A3B3B");
    private static final int COLOR_TEXT_PRIMARY = Color.parseColor("#EFF6FF");
    private static final int COLOR_TEXT_SECONDARY = Color.parseColor("#9CB6D4");

    public final void setLocationBridge(LocationBridge lb) {
        Intrinsics.checkNotNullParameter(lb, "lb");
        this.locationBridge = lb;
    }

    public final void setWebView(WebView wv) {
        Intrinsics.checkNotNullParameter(wv, "wv");
        this.webView = wv;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void applyLiveScript(final String script) {
        WebView webView = this.webView;
        if (webView != null) {
            webView.post(new Runnable() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda22
                @Override // java.lang.Runnable
                public final void run() {
                    SettingsDialog.applyLiveScript$lambda$0(this.f$0, script);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void applyLiveScript$lambda$0(SettingsDialog this$0, String script) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(script, "$script");
        WebView webView = this$0.webView;
        if (webView != null) {
            webView.evaluateJavascript("(function(){try{" + script + ";return true;}catch(e){return false;}})()", null);
        }
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(1, 0);
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onStart() {
        Window window;
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog == null || (window = dialog.getWindow()) == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#C00A1324")));
        window.setLayout(-1, -1);
        applyFullscreen();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Intrinsics.checkNotNullParameter(inflater, "inflater");
        return inflater.inflate(R.layout.dialog_settings, container, false);
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) throws JSONException {
        Intrinsics.checkNotNullParameter(view, "view");
        super.onViewCreated(view, savedInstanceState);
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        SharedPreferences sharedPreferences = contextRequireContext.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        Object systemService = contextRequireContext.getSystemService("audio");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.media.AudioManager");
        AudioManager audioManager = (AudioManager) systemService;
        TextView textView = (TextView) view.findViewById(R.id.label_settings_build);
        if (textView != null) {
            textView.setText("v9.5.2 · Freemeo launcher shell");
        }
        applyModernStyling(view);
        bindSectionNavigation(view);
        Intrinsics.checkNotNull(sharedPreferences);
        bindWeatherDisplay(view, sharedPreferences);
        bindAudio(view, sharedPreferences, audioManager);
        bindDisplayEffects(view, sharedPreferences, contextRequireContext);
        bindRadar(view, sharedPreferences);
        bindPhotoFrame(view, sharedPreferences, contextRequireContext);
        bindNightMode(view, sharedPreferences);
        bindApiKeys(view, sharedPreferences, contextRequireContext);
        bindDeviceControls(view, sharedPreferences, contextRequireContext);
        bindFrameoSandbox(view, contextRequireContext);
        bindUploadReceiptBanner(view, contextRequireContext);
        bindSystem(view, sharedPreferences, contextRequireContext);
        TextView textView2 = (TextView) view.findViewById(R.id.label_footer_version);
        if (textView2 == null) {
            return;
        }
        textView2.setText("falcontechnix.com  ·  v9.5.2");
    }

    /* JADX INFO: compiled from: SettingsDialog.kt */
    @Metadata(d1 = {"\u0000#\n\u0000\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u000f\n\u0002\u0010\u000b\n\u0002\b\u0004*\u0001\u0000\b\u008a\b\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006¢\u0006\u0002\u0010\bJ\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0006HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0006HÆ\u0003J6\u0010\u0013\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u0006HÆ\u0001¢\u0006\u0002\u0010\u0014J\u0013\u0010\u0015\u001a\u00020\u00162\b\u0010\u0017\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0018\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0019\u001a\u00020\u0006HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\nR\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\rR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\r¨\u0006\u001a"}, d2 = {"com/weatherstartv/SettingsDialog$bindSectionNavigation$PageSpec", "", "buttonId", "", "panelId", "title", "", "subtitle", "(IILjava/lang/String;Ljava/lang/String;)V", "getButtonId", "()I", "getPanelId", "getSubtitle", "()Ljava/lang/String;", "getTitle", "component1", "component2", "component3", "component4", "copy", "(IILjava/lang/String;Ljava/lang/String;)Lcom/weatherstartv/SettingsDialog$bindSectionNavigation$PageSpec;", "equals", "", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class PageSpec {
        private final int buttonId;
        private final int panelId;
        private final String subtitle;
        private final String title;

        public static /* synthetic */ PageSpec copy$default(PageSpec pageSpec, int i, int i2, String str, String str2, int i3, Object obj) {
            if ((i3 & 1) != 0) {
                i = pageSpec.buttonId;
            }
            if ((i3 & 2) != 0) {
                i2 = pageSpec.panelId;
            }
            if ((i3 & 4) != 0) {
                str = pageSpec.title;
            }
            if ((i3 & 8) != 0) {
                str2 = pageSpec.subtitle;
            }
            return pageSpec.copy(i, i2, str, str2);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final int getButtonId() {
            return this.buttonId;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final int getPanelId() {
            return this.panelId;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getTitle() {
            return this.title;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final String getSubtitle() {
            return this.subtitle;
        }

        public final PageSpec copy(int buttonId, int panelId, String title, String subtitle) {
            Intrinsics.checkNotNullParameter(title, "title");
            Intrinsics.checkNotNullParameter(subtitle, "subtitle");
            return new PageSpec(buttonId, panelId, title, subtitle);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof PageSpec)) {
                return false;
            }
            PageSpec pageSpec = (PageSpec) other;
            return this.buttonId == pageSpec.buttonId && this.panelId == pageSpec.panelId && Intrinsics.areEqual(this.title, pageSpec.title) && Intrinsics.areEqual(this.subtitle, pageSpec.subtitle);
        }

        public final int getButtonId() {
            return this.buttonId;
        }

        public final int getPanelId() {
            return this.panelId;
        }

        public final String getSubtitle() {
            return this.subtitle;
        }

        public final String getTitle() {
            return this.title;
        }

        public int hashCode() {
            return (((((this.buttonId * 31) + this.panelId) * 31) + this.title.hashCode()) * 31) + this.subtitle.hashCode();
        }

        public String toString() {
            return "PageSpec(buttonId=" + this.buttonId + ", panelId=" + this.panelId + ", title=" + this.title + ", subtitle=" + this.subtitle + ')';
        }

        public PageSpec(int i, int i2, String title, String subtitle) {
            Intrinsics.checkNotNullParameter(title, "title");
            Intrinsics.checkNotNullParameter(subtitle, "subtitle");
            this.buttonId = i;
            this.panelId = i2;
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    private final void bindSectionNavigation(final View view) {
        final List listListOf = CollectionsKt.listOf((Object[]) new PageSpec[]{new PageSpec(R.id.btn_nav_weather, R.id.panel_weather, "Weather", "Display pacing, map style, screen effects, and the overnight schedule."), new PageSpec(R.id.btn_nav_audio, R.id.panel_audio, "Audio", "Music bed, voice levels, and playback status for the room."), new PageSpec(R.id.btn_nav_radar, R.id.panel_radar, "Radar", "Map zoom, palette, and weather radar presentation rules."), new PageSpec(R.id.btn_nav_photos, R.id.panel_photos, "Photos", "Source selection, Google album targeting, slideshow timing, and overlays."), new PageSpec(R.id.btn_nav_device, R.id.panel_device, "Device", "System controls, launcher ownership, Wi-Fi ADB, and recovery shortcuts."), new PageSpec(R.id.btn_nav_api, R.id.panel_api, "Integrations", "Manage external API keys and service credentials used by the launcher."), new PageSpec(R.id.btn_nav_frameo, R.id.panel_frameo, "Frameo", "Run Frameo in sandbox mode to receive photos from the Frameo phone app.")});
        List<PageSpec> list = listListOf;
        ArrayList arrayList = new ArrayList();
        Iterator it = list.iterator();
        while (it.hasNext()) {
            Button button = (Button) view.findViewById(((PageSpec) it.next()).getButtonId());
            if (button != null) {
                arrayList.add(button);
            }
        }
        ArrayList arrayList2 = arrayList;
        final TextView textView = (TextView) view.findViewById(R.id.label_active_section);
        final TextView textView2 = (TextView) view.findViewById(R.id.label_active_description);
        for (final PageSpec pageSpec : list) {
            Button button2 = (Button) view.findViewById(pageSpec.getButtonId());
            if (button2 != null) {
                button2.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda3
                    @Override // android.view.View.OnClickListener
                    public final void onClick(View view2) {
                        SettingsDialog.bindSectionNavigation$lambda$4$lambda$3(pageSpec, listListOf, view, this, textView, textView2, view2);
                    }
                });
            }
        }
        Iterator it2 = arrayList2.iterator();
        while (it2.hasNext()) {
            styleNavButton((Button) it2.next(), false);
        }
        bindSectionNavigation$showPage(listListOf, view, this, textView, textView2, (PageSpec) CollectionsKt.first(listListOf));
    }

    private static final void bindSectionNavigation$showPage(List<PageSpec> list, View view, SettingsDialog settingsDialog, TextView textView, TextView textView2, PageSpec pageSpec) {
        for (PageSpec pageSpec2 : list) {
            View viewFindViewById = view.findViewById(pageSpec2.getPanelId());
            Button button = (Button) view.findViewById(pageSpec2.getButtonId());
            boolean zAreEqual = Intrinsics.areEqual(pageSpec2, pageSpec);
            if (viewFindViewById != null) {
                viewFindViewById.setVisibility(zAreEqual ? 0 : 8);
            }
            settingsDialog.styleNavButton(button, zAreEqual);
        }
        if (textView != null) {
            textView.setText(pageSpec.getTitle());
        }
        if (textView2 == null) {
            return;
        }
        textView2.setText(pageSpec.getSubtitle());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindSectionNavigation$lambda$4$lambda$3(PageSpec page, List pages, View view, SettingsDialog this$0, TextView textView, TextView textView2, View view2) {
        Intrinsics.checkNotNullParameter(page, "$page");
        Intrinsics.checkNotNullParameter(pages, "$pages");
        Intrinsics.checkNotNullParameter(view, "$view");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        bindSectionNavigation$showPage(pages, view, this$0, textView, textView2, page);
    }

    private final void bindWeatherDisplay(View view, final SharedPreferences prefs) {
        bindCycleButton(view, R.id.btn_display_speed, prefs, "display_speed", "1.25", new Pair[]{TuplesKt.to("1.00", "Normal"), TuplesKt.to("1.25", "Extended"), TuplesKt.to("1.50", "Leisurely")}, new Function1<String, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindWeatherDisplay.1
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(String str) {
                invoke2(str);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(String value) {
                Intrinsics.checkNotNullParameter(value, "value");
                SettingsDialog.this.applyLiveScript("if(window.applyOt8DisplaySpeed)window.applyOt8DisplaySpeed('" + value + "');");
            }
        });
        bindCycleButton(view, R.id.btn_background_format, prefs, "background_format", "png", new Pair[]{TuplesKt.to("png", "PNG Classic"), TuplesKt.to("svg", "SVG Sharp")}, new Function1<String, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindWeatherDisplay.2
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(String str) {
                invoke2(str);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(String value) {
                Intrinsics.checkNotNullParameter(value, "value");
                SettingsDialog.this.applyLiveScript("if(window.applyOt8BackgroundFormat)window.applyOt8BackgroundFormat('" + value + "');");
            }
        });
        bindCycleButton(view, R.id.btn_map_asset_mode, prefs, "map_asset_mode", "bundled", new Pair[]{TuplesKt.to("bundled", "Bundled TWC"), TuplesKt.to(LocationWatcher.SRC_API, "Google Static API")}, new Function1<String, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindWeatherDisplay.3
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
                SettingsDialog.this.applyLiveScript("if(window.refreshTrafficMapDisplay)window.refreshTrafficMapDisplay();");
            }
        });
        final Button button = (Button) view.findViewById(R.id.btn_mode_standard);
        final Button button2 = (Button) view.findViewById(R.id.btn_mode_enhanced);
        String string = prefs.getString("mode", "enhanced");
        bindWeatherDisplay$updateModeButtons(button, button2, this, string != null ? string : "enhanced");
        if (button != null) {
            button.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda27
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindWeatherDisplay$lambda$6(prefs, this, button, button2, view2);
                }
            });
        }
        if (button2 != null) {
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda28
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindWeatherDisplay$lambda$7(prefs, this, button, button2, view2);
                }
            });
        }
    }

    private static final void bindWeatherDisplay$updateModeButtons(Button button, Button button2, SettingsDialog settingsDialog, String str) {
        Button button3 = Intrinsics.areEqual(str, "standard") ? button : button2;
        if (Intrinsics.areEqual(str, "standard")) {
            button = button2;
        }
        settingsDialog.styleButton(button3, COLOR_PRIMARY_BUTTON, COLOR_ACCENT_STROKE, COLOR_TEXT_PRIMARY);
        settingsDialog.styleButton(button, COLOR_SURFACE_CARD, COLOR_BORDER, COLOR_TEXT_SECONDARY);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindWeatherDisplay$lambda$6(SharedPreferences prefs, SettingsDialog this$0, Button button, Button button2, View view) {
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        prefs.edit().putString("mode", "standard").apply();
        bindWeatherDisplay$updateModeButtons(button, button2, this$0, "standard");
        this$0.applyLiveScript("if(window.applyOt8DisplayMode)window.applyOt8DisplayMode('standard');");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindWeatherDisplay$lambda$7(SharedPreferences prefs, SettingsDialog this$0, Button button, Button button2, View view) {
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        prefs.edit().putString("mode", "enhanced").apply();
        bindWeatherDisplay$updateModeButtons(button, button2, this$0, "enhanced");
        this$0.applyLiveScript("if(window.applyOt8DisplayMode)window.applyOt8DisplayMode('enhanced');");
    }

    /* JADX WARN: Unsupported multi-entry loop pattern (BACK_EDGE: B:29:0x0106 -> B:30:0x0107). Please report as a decompilation issue!!! */
    private final void bindAudio(View view, final SharedPreferences prefs, final AudioManager audioManager) {
        boolean zBooleanValue;
        Integer intOrNull;
        Integer intOrNull2;
        final int streamMaxVolume = audioManager.getStreamMaxVolume(3);
        bindSeekBar$default(this, view, R.id.seek_system_volume, R.id.label_system_volume, streamMaxVolume > 0 ? (audioManager.getStreamVolume(3) * 100) / streamMaxVolume : 50, 100, "%", null, new Function1<Integer, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindAudio.1
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Integer num) {
                invoke(num.intValue());
                return Unit.INSTANCE;
            }

            public final void invoke(int i) {
                int i2 = streamMaxVolume;
                audioManager.setStreamVolume(3, RangesKt.coerceIn((i * i2) / 100, 0, i2), 0);
                prefs.edit().putString("system_volume", String.valueOf(i)).apply();
            }
        }, 64, null);
        String string = prefs.getString("music_volume", "50");
        bindSeekBar$default(this, view, R.id.seek_music_volume, R.id.label_music_volume, (string == null || (intOrNull2 = StringsKt.toIntOrNull(string)) == null) ? 50 : intOrNull2.intValue(), 100, "%", null, new AnonymousClass2(prefs, this), 64, null);
        String string2 = prefs.getString("tts_volume", "80");
        bindSeekBar$default(this, view, R.id.seek_tts_volume, R.id.label_tts_volume, (string2 == null || (intOrNull = StringsKt.toIntOrNull(string2)) == null) ? 80 : intOrNull.intValue(), 100, "%", null, new Function1<Integer, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindAudio.3
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Integer num) {
                invoke(num.intValue());
                return Unit.INSTANCE;
            }

            public final void invoke(int i) {
                prefs.edit().putString("tts_volume", String.valueOf(i)).apply();
                LocationBridge locationBridge = this.locationBridge;
                if (locationBridge != null) {
                    locationBridge.setTtsVolume(i / 100.0f);
                }
            }
        }, 64, null);
        bindSwitch(view, R.id.switch_music, prefs, "music_enabled", "1", "1", "0", new AnonymousClass4());
        bindSwitch$default(this, view, R.id.switch_now_playing_modal, prefs, "now_playing_modal", "true", null, null, new Function1<Boolean, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindAudio.5
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Boolean bool) {
                invoke(bool.booleanValue());
                return Unit.INSTANCE;
            }

            public final void invoke(boolean z) {
                SettingsDialog.this.applyLiveScript("if(window.musicSetNowPlayingModalEnabled)window.musicSetNowPlayingModalEnabled(" + z + ");");
            }
        }, 96, null);
        SwitchCompat switchCompat = (SwitchCompat) view.findViewById(R.id.switch_tts);
        try {
            Object obj = prefs.getAll().get("tts_enabled");
            if (obj instanceof Boolean) {
                zBooleanValue = ((Boolean) obj).booleanValue();
            } else {
                zBooleanValue = ((obj instanceof String) && Intrinsics.areEqual(obj, "false")) ? false : true;
            }
        } catch (Exception unused) {
        }
        if (switchCompat != null) {
            switchCompat.setChecked(zBooleanValue);
        }
        if (switchCompat != null) {
            switchCompat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda4
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                    SettingsDialog.bindAudio$lambda$8(prefs, this, compoundButton, z);
                }
            });
        }
        final TextView textView = (TextView) view.findViewById(R.id.label_now_playing);
        if (textView != null) {
            textView.setSelected(true);
        }
        WebView webView = this.webView;
        if (webView != null) {
            webView.post(new Runnable() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda5
                @Override // java.lang.Runnable
                public final void run() {
                    SettingsDialog.bindAudio$lambda$11(this.f$0, textView);
                }
            });
        }
        TextView textView2 = (TextView) view.findViewById(R.id.label_api_status);
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        String apiKey = new MusicApiService(contextRequireContext).getApiKey();
        if (!(apiKey == null || StringsKt.isBlank(apiKey))) {
            if (textView2 != null) {
                textView2.setText("● FalconTechnix: Connected");
            }
            if (textView2 != null) {
                textView2.setTextColor(Color.parseColor("#4CAF50"));
                return;
            }
            return;
        }
        if (textView2 != null) {
            textView2.setText("● FalconTechnix: Auto-registers on playback");
        }
        if (textView2 != null) {
            textView2.setTextColor(Color.parseColor("#FF9800"));
        }
    }

    /* JADX INFO: renamed from: com.weatherstartv.SettingsDialog$bindAudio$2, reason: invalid class name */
    /* JADX INFO: compiled from: SettingsDialog.kt */
    @Metadata(d1 = {"\u0000\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0000\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0003H\n¢\u0006\u0002\b\u0004"}, d2 = {"<anonymous>", "", NotificationCompat.CATEGORY_PROGRESS, "", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
    static final class AnonymousClass2 extends Lambda implements Function1<Integer, Unit> {
        final /* synthetic */ SharedPreferences $prefs;
        final /* synthetic */ SettingsDialog this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        AnonymousClass2(SharedPreferences sharedPreferences, SettingsDialog settingsDialog) {
            super(1);
            this.$prefs = sharedPreferences;
            this.this$0 = settingsDialog;
        }

        @Override // kotlin.jvm.functions.Function1
        public /* bridge */ /* synthetic */ Unit invoke(Integer num) {
            invoke(num.intValue());
            return Unit.INSTANCE;
        }

        public final void invoke(int i) {
            this.$prefs.edit().putString("music_volume", String.valueOf(i)).apply();
            final double d = ((double) i) / 100.0d;
            WebView webView = this.this$0.webView;
            if (webView != null) {
                final SettingsDialog settingsDialog = this.this$0;
                webView.post(new Runnable() { // from class: com.weatherstartv.SettingsDialog$bindAudio$2$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        SettingsDialog.AnonymousClass2.invoke$lambda$0(settingsDialog, d);
                    }
                });
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$0(SettingsDialog this$0, double d) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            WebView webView = this$0.webView;
            if (webView != null) {
                webView.evaluateJavascript("if(window.musicSetVolume)window.musicSetVolume(" + d + ");", null);
            }
        }
    }

    /* JADX INFO: renamed from: com.weatherstartv.SettingsDialog$bindAudio$4, reason: invalid class name */
    /* JADX INFO: compiled from: SettingsDialog.kt */
    @Metadata(d1 = {"\u0000\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0003H\n¢\u0006\u0002\b\u0004"}, d2 = {"<anonymous>", "", "isChecked", "", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
    static final class AnonymousClass4 extends Lambda implements Function1<Boolean, Unit> {
        AnonymousClass4() {
            super(1);
        }

        @Override // kotlin.jvm.functions.Function1
        public /* bridge */ /* synthetic */ Unit invoke(Boolean bool) {
            invoke(bool.booleanValue());
            return Unit.INSTANCE;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$0(SettingsDialog this$0, boolean z) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            WebView webView = this$0.webView;
            if (webView != null) {
                webView.evaluateJavascript("if(window.musicSetEnabled)window.musicSetEnabled(" + z + ");", null);
            }
        }

        public final void invoke(final boolean z) {
            WebView webView = SettingsDialog.this.webView;
            if (webView != null) {
                final SettingsDialog settingsDialog = SettingsDialog.this;
                webView.post(new Runnable() { // from class: com.weatherstartv.SettingsDialog$bindAudio$4$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        SettingsDialog.AnonymousClass4.invoke$lambda$0(settingsDialog, z);
                    }
                });
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindAudio$lambda$8(SharedPreferences prefs, SettingsDialog this$0, CompoundButton compoundButton, boolean z) {
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        prefs.edit().putString("tts_enabled", z ? "true" : "false").apply();
        LocationBridge locationBridge = this$0.locationBridge;
        if (locationBridge != null) {
            locationBridge.setTtsEnabled(z);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindAudio$lambda$11(final SettingsDialog this$0, final TextView textView) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        WebView webView = this$0.webView;
        if (webView != null) {
            webView.evaluateJavascript("window.musicGetCurrentTitle?window.musicGetCurrentTitle():''", new ValueCallback() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda30
                @Override // android.webkit.ValueCallback
                public final void onReceiveValue(Object obj) {
                    SettingsDialog.bindAudio$lambda$11$lambda$10(this.f$0, textView, (String) obj);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindAudio$lambda$11$lambda$10(SettingsDialog this$0, final TextView textView, String str) {
        final String strTrim;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (str == null || (strTrim = StringsKt.trim(str, Typography.quote)) == null) {
            strTrim = "";
        }
        FragmentActivity activity = this$0.getActivity();
        if (activity != null) {
            activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda31
                @Override // java.lang.Runnable
                public final void run() {
                    SettingsDialog.bindAudio$lambda$11$lambda$10$lambda$9(textView, strTrim);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindAudio$lambda$11$lambda$10$lambda$9(TextView textView, String track) {
        Intrinsics.checkNotNullParameter(track, "$track");
        if (textView == null) {
            return;
        }
        CharSequence charSequence = track;
        if (charSequence.length() <= 0) {
        }
        textView.setText(charSequence);
    }

    private final void bindNightMode(View view, final SharedPreferences prefs) {
        Integer intOrNull;
        Integer intOrNull2;
        bindSwitch$default(this, view, R.id.switch_night_mode, prefs, "night_mode_enabled", "true", null, null, null, 224, null);
        final Button button = (Button) view.findViewById(R.id.btn_night_start);
        final Button button2 = (Button) view.findViewById(R.id.btn_night_end);
        final TextView textView = (TextView) view.findViewById(R.id.label_night_status);
        String string = prefs.getString("night_mode_start", "23");
        int iIntValue = (string == null || (intOrNull2 = StringsKt.toIntOrNull(string)) == null) ? 23 : intOrNull2.intValue();
        String string2 = prefs.getString("night_mode_end", "6");
        int iIntValue2 = (string2 == null || (intOrNull = StringsKt.toIntOrNull(string2)) == null) ? 6 : intOrNull.intValue();
        if (button != null) {
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("%02d:00", Arrays.copyOf(new Object[]{Integer.valueOf(iIntValue)}, 1));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            button.setText(str);
        }
        if (button2 != null) {
            StringCompanionObject stringCompanionObject2 = StringCompanionObject.INSTANCE;
            String str2 = String.format("%02d:30", Arrays.copyOf(new Object[]{Integer.valueOf(iIntValue2)}, 1));
            Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
            button2.setText(str2);
        }
        bindNightMode$updateStatus(this, textView);
        final int[] iArr = {20, 21, 22, 23, 0, 1, 2};
        final Ref.IntRef intRef = new Ref.IntRef();
        intRef.element = RangesKt.coerceAtLeast(ArraysKt.indexOf(iArr, iIntValue), 0);
        if (button != null) {
            button.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindNightMode$lambda$12(intRef, iArr, button, prefs, this, textView, view2);
                }
            });
        }
        final int[] iArr2 = {4, 5, 6, 7, 8, 9};
        final Ref.IntRef intRef2 = new Ref.IntRef();
        intRef2.element = RangesKt.coerceAtLeast(ArraysKt.indexOf(iArr2, iIntValue2), 0);
        if (button2 != null) {
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindNightMode$lambda$13(intRef2, iArr2, button2, prefs, this, textView, view2);
                }
            });
        }
    }

    private static final void bindNightMode$updateStatus(SettingsDialog settingsDialog, TextView textView) {
        int color;
        LocationBridge locationBridge = settingsDialog.locationBridge;
        boolean z = false;
        if (locationBridge != null && locationBridge.isNightMode()) {
            z = true;
        }
        if (textView != null) {
            textView.setText(z ? "Active" : "");
        }
        if (textView != null) {
            if (z) {
                color = Color.parseColor("#4CAF50");
            } else {
                color = Color.parseColor("#888888");
            }
            textView.setTextColor(color);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindNightMode$lambda$12(Ref.IntRef startIdx, int[] startHours, Button button, SharedPreferences prefs, SettingsDialog this$0, TextView textView, View view) {
        Intrinsics.checkNotNullParameter(startIdx, "$startIdx");
        Intrinsics.checkNotNullParameter(startHours, "$startHours");
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        startIdx.element = (startIdx.element + 1) % startHours.length;
        int i = startHours[startIdx.element];
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("%02d:00", Arrays.copyOf(new Object[]{Integer.valueOf(i)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        button.setText(str);
        prefs.edit().putString("night_mode_start", String.valueOf(i)).apply();
        bindNightMode$updateStatus(this$0, textView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindNightMode$lambda$13(Ref.IntRef endIdx, int[] endHours, Button button, SharedPreferences prefs, SettingsDialog this$0, TextView textView, View view) {
        Intrinsics.checkNotNullParameter(endIdx, "$endIdx");
        Intrinsics.checkNotNullParameter(endHours, "$endHours");
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        endIdx.element = (endIdx.element + 1) % endHours.length;
        int i = endHours[endIdx.element];
        StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
        String str = String.format("%02d:30", Arrays.copyOf(new Object[]{Integer.valueOf(i)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        button.setText(str);
        prefs.edit().putString("night_mode_end", String.valueOf(i)).apply();
        bindNightMode$updateStatus(this$0, textView);
    }

    private final void bindDisplayEffects(View view, SharedPreferences prefs, final Context ctx) {
        int i = 128;
        try {
            i = Settings.System.getInt(ctx.getContentResolver(), "screen_brightness", 128);
        } catch (Exception unused) {
        }
        final int i2 = 10;
        bindSeekBar(view, R.id.seek_brightness, R.id.label_brightness, RangesKt.coerceIn(i - 10, 0, 245), 245, "%", new Function1<Integer, String>() { // from class: com.weatherstartv.SettingsDialog.bindDisplayEffects.1
            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ String invoke(Integer num) {
                return invoke(num.intValue());
            }

            public final String invoke(int i3) {
                return String.valueOf(Math.round((i3 / 245.0f) * 100));
            }
        }, new Function1<Integer, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindDisplayEffects.2
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Integer num) {
                invoke(num.intValue());
                return Unit.INSTANCE;
            }

            public final void invoke(int i3) {
                Window window;
                int i4 = i3 + i2;
                try {
                    Settings.System.putInt(ctx.getContentResolver(), "screen_brightness_mode", 0);
                    Settings.System.putInt(ctx.getContentResolver(), "screen_brightness", i4);
                    FragmentActivity activity = this.getActivity();
                    if (activity == null || (window = activity.getWindow()) == null) {
                        return;
                    }
                    WindowManager.LayoutParams attributes = window.getAttributes();
                    attributes.screenBrightness = i4 / 255.0f;
                    window.setAttributes(attributes);
                } catch (Exception unused2) {
                }
            }
        });
        bindSwitch$default(this, view, R.id.switch_crt, prefs, "crt_enabled", "false", null, null, new C00633(), 96, null);
        bindSwitch$default(this, view, R.id.switch_vcr, prefs, "vcr_enabled", "false", null, null, new C00644(), 96, null);
    }

    /* JADX INFO: renamed from: com.weatherstartv.SettingsDialog$bindDisplayEffects$3, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: SettingsDialog.kt */
    @Metadata(d1 = {"\u0000\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0003H\n¢\u0006\u0002\b\u0004"}, d2 = {"<anonymous>", "", "isChecked", "", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
    static final class C00633 extends Lambda implements Function1<Boolean, Unit> {
        C00633() {
            super(1);
        }

        @Override // kotlin.jvm.functions.Function1
        public /* bridge */ /* synthetic */ Unit invoke(Boolean bool) {
            invoke(bool.booleanValue());
            return Unit.INSTANCE;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$0(SettingsDialog this$0, boolean z) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            WebView webView = this$0.webView;
            if (webView != null) {
                webView.evaluateJavascript("if(window.applyCrtEffect)window.applyCrtEffect(" + z + ");", null);
            }
        }

        public final void invoke(final boolean z) {
            WebView webView = SettingsDialog.this.webView;
            if (webView != null) {
                final SettingsDialog settingsDialog = SettingsDialog.this;
                webView.post(new Runnable() { // from class: com.weatherstartv.SettingsDialog$bindDisplayEffects$3$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        SettingsDialog.C00633.invoke$lambda$0(settingsDialog, z);
                    }
                });
            }
        }
    }

    /* JADX INFO: renamed from: com.weatherstartv.SettingsDialog$bindDisplayEffects$4, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: SettingsDialog.kt */
    @Metadata(d1 = {"\u0000\u000e\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u0003H\n¢\u0006\u0002\b\u0004"}, d2 = {"<anonymous>", "", "isChecked", "", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
    static final class C00644 extends Lambda implements Function1<Boolean, Unit> {
        C00644() {
            super(1);
        }

        @Override // kotlin.jvm.functions.Function1
        public /* bridge */ /* synthetic */ Unit invoke(Boolean bool) {
            invoke(bool.booleanValue());
            return Unit.INSTANCE;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$0(SettingsDialog this$0, boolean z) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            WebView webView = this$0.webView;
            if (webView != null) {
                webView.evaluateJavascript("if(window.applyVcrEffect)window.applyVcrEffect(" + z + ");", null);
            }
        }

        public final void invoke(final boolean z) {
            WebView webView = SettingsDialog.this.webView;
            if (webView != null) {
                final SettingsDialog settingsDialog = SettingsDialog.this;
                webView.post(new Runnable() { // from class: com.weatherstartv.SettingsDialog$bindDisplayEffects$4$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        SettingsDialog.C00644.invoke$lambda$0(settingsDialog, z);
                    }
                });
            }
        }
    }

    private final void bindRadar(View view, final SharedPreferences prefs) {
        Integer intOrNull;
        Integer intOrNull2;
        String string = prefs.getString("radar_zoom", "5");
        bindSeekBar(view, R.id.seek_radar_zoom, R.id.label_radar_zoom, RangesKt.coerceIn(((string == null || (intOrNull2 = StringsKt.toIntOrNull(string)) == null) ? 5 : intOrNull2.intValue()) - 1, 0, 9), 9, "", new Function1<Integer, String>() { // from class: com.weatherstartv.SettingsDialog.bindRadar.1
            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ String invoke(Integer num) {
                return invoke(num.intValue());
            }

            public final String invoke(int i) {
                return String.valueOf(i + 1);
            }
        }, new Function1<Integer, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindRadar.2
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Integer num) {
                invoke(num.intValue());
                return Unit.INSTANCE;
            }

            public final void invoke(int i) {
                prefs.edit().putString("radar_zoom", String.valueOf(i + 1)).apply();
            }
        });
        String string2 = prefs.getString("radar_opacity", "80");
        bindSeekBar$default(this, view, R.id.seek_radar_opacity, R.id.label_radar_opacity, (string2 == null || (intOrNull = StringsKt.toIntOrNull(string2)) == null) ? 80 : intOrNull.intValue(), 100, "%", null, new Function1<Integer, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindRadar.3
            /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Integer num) {
                invoke(num.intValue());
                return Unit.INSTANCE;
            }

            public final void invoke(int i) {
                prefs.edit().putString("radar_opacity", String.valueOf(i)).apply();
            }
        }, 64, null);
        bindCycleButton$default(this, view, R.id.btn_radar_color, prefs, "radar_color", "4", new Pair[]{TuplesKt.to("4", "TWC Classic"), TuplesKt.to("6", "NEXRAD Level 3"), TuplesKt.to("1", "Original"), TuplesKt.to("7", "Rainbow"), TuplesKt.to("8", "Dark Sky"), TuplesKt.to(ExifInterface.GPS_MEASUREMENT_3D, "TITAN"), TuplesKt.to(ExifInterface.GPS_MEASUREMENT_2D, "Universal Blue"), TuplesKt.to("0", "Black & White")}, null, 64, null);
        bindSwitch$default(this, view, R.id.switch_radar_smooth, prefs, "radar_smooth", "true", null, null, null, 224, null);
        bindSwitch$default(this, view, R.id.switch_radar_snow, prefs, "radar_snow", "true", null, null, null, 224, null);
    }

    private final void bindPhotoFrame(View view, final SharedPreferences prefs, final Context ctx) throws JSONException {
        final PairingManager pairingManager;
        final TextView textView;
        int i;
        int progress;
        Integer intOrNull;
        Integer intOrNull2;
        FragmentActivity activity = getActivity();
        final MainActivity mainActivity = activity instanceof MainActivity ? (MainActivity) activity : null;
        GooglePhotosAuthService photosAuthService = mainActivity != null ? mainActivity.getPhotosAuthService() : null;
        final TextView textView2 = (TextView) view.findViewById(R.id.label_photo_source_summary);
        final TextView textView3 = (TextView) view.findViewById(R.id.label_photo_google_album_summary);
        final Button button = (Button) view.findViewById(R.id.btn_photo_google_album_picker);
        TextView textView4 = (TextView) view.findViewById(R.id.label_freemeo_link_summary);
        Button button2 = (Button) view.findViewById(R.id.btn_freemeo_link_mode);
        PairingManager pairingManager2 = new PairingManager(ctx);
        SwitchCompat switchCompat = (SwitchCompat) view.findViewById(R.id.switch_photos);
        if (switchCompat != null) {
            String string = prefs.getString("photos_enabled", "true");
            if (string == null) {
                string = "true";
            }
            switchCompat.setChecked(Intrinsics.areEqual(string, "true"));
        }
        if (switchCompat != null) {
            switchCompat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda10
                @Override // android.widget.CompoundButton.OnCheckedChangeListener
                public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                    SettingsDialog.bindPhotoFrame$lambda$16(prefs, mainActivity, compoundButton, z);
                }
            });
        }
        MainActivity mainActivity2 = mainActivity;
        final GooglePhotosAuthService googlePhotosAuthService = photosAuthService;
        bindPhotoFrame$bindSourceSwitch$default(view, prefs, mainActivity2, textView2, textView3, button, photosAuthService, R.id.switch_photo_source_frameo, "photo_source_frameo", null, 512, null);
        bindPhotoFrame$bindSourceSwitch$default(view, prefs, mainActivity2, textView2, textView3, button, googlePhotosAuthService, R.id.switch_photo_source_local, "photo_source_local", null, 512, null);
        bindPhotoFrame$bindSourceSwitch$default(view, prefs, mainActivity2, textView2, textView3, button, googlePhotosAuthService, R.id.switch_photo_source_google, "photo_source_google", null, 512, null);
        final Button button3 = (Button) view.findViewById(R.id.btn_photos_auth);
        final TextView textView5 = (TextView) view.findViewById(R.id.label_photos_status);
        bindPhotoFrame$updateAuthUi(googlePhotosAuthService, button3, this, textView5, prefs, textView2, textView3, mainActivity, button);
        if (button3 != null) {
            final MainActivity mainActivity3 = mainActivity;
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda21
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindPhotoFrame$lambda$19(googlePhotosAuthService, ctx, this, mainActivity3, button3, textView5, prefs, textView2, textView3, button, view2);
                }
            });
        }
        if (button != null) {
            final MainActivity mainActivity4 = mainActivity;
            button.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda32
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindPhotoFrame$lambda$20(googlePhotosAuthService, ctx, this, mainActivity4, textView3, prefs, textView2, button, view2);
                }
            });
        }
        if (button2 != null) {
            pairingManager = pairingManager2;
            textView = textView4;
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda37
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) throws JSONException {
                    SettingsDialog.bindPhotoFrame$lambda$21(this.f$0, pairingManager, textView, view2);
                }
            });
        } else {
            pairingManager = pairingManager2;
            textView = textView4;
        }
        final EditText editText = (EditText) view.findViewById(R.id.edit_google_oauth_client_id);
        bindPhotoFrame$updateClientIdDisplay(googlePhotosAuthService, editText);
        bindPhotoFrame$refreshFreemeoLinkSummary(pairingManager, textView);
        if (editText != null) {
            editText.setFocusable(false);
        }
        if (editText != null) {
            final MainActivity mainActivity5 = mainActivity;
            editText.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda38
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindPhotoFrame$lambda$26(googlePhotosAuthService, ctx, editText, button3, this, textView5, prefs, textView2, textView3, mainActivity5, button, view2);
                }
            });
        }
        bindCycleButton(view, R.id.btn_clock_position, prefs, "clock_position", "Top-Right", new Pair[]{TuplesKt.to("Top-Right", "Top-Right"), TuplesKt.to("Top-Left", "Top-Left"), TuplesKt.to("Bottom-Right", "Bottom-Right"), TuplesKt.to("Bottom-Left", "Bottom-Left")}, new Function1<String, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindPhotoFrame.6
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(String str) {
                invoke2(str);
                return Unit.INSTANCE;
            }

            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2(String value) {
                Intrinsics.checkNotNullParameter(value, "value");
                MainActivity mainActivity6 = mainActivity;
                if (mainActivity6 != null) {
                    mainActivity6.updateClockPosition(value);
                }
            }
        });
        bindSwitch$default(this, view, R.id.switch_photo_collage, prefs, "photo_collage_enabled", "true", null, null, new Function1<Boolean, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindPhotoFrame.7
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Boolean bool) {
                invoke(bool.booleanValue());
                return Unit.INSTANCE;
            }

            public final void invoke(boolean z) {
                MainActivity mainActivity6 = mainActivity;
                if (mainActivity6 != null) {
                    MainActivity.refreshPhotoConfiguration$default(mainActivity6, false, 1, null);
                }
            }
        }, 96, null);
        bindCycleButton(view, R.id.btn_photo_collage_frequency, prefs, "photo_collage_frequency", "5", new Pair[]{TuplesKt.to(ExifInterface.GPS_MEASUREMENT_3D, "Every 3 slides"), TuplesKt.to("5", "Every 5 slides"), TuplesKt.to("7", "Every 7 slides"), TuplesKt.to("10", "Every 10 slides")}, new Function1<String, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindPhotoFrame.8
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
                MainActivity mainActivity6 = mainActivity;
                if (mainActivity6 != null) {
                    MainActivity.refreshPhotoConfiguration$default(mainActivity6, false, 1, null);
                }
            }
        });
        String string2 = prefs.getString("photo_duration", "7");
        int iIntValue = (string2 == null || (intOrNull2 = StringsKt.toIntOrNull(string2)) == null) ? 7 : intOrNull2.intValue();
        SeekBar seekBar = (SeekBar) view.findViewById(R.id.seek_photo_duration);
        final TextView textView6 = (TextView) view.findViewById(R.id.label_photo_duration);
        if (seekBar != null) {
            seekBar.setMax(15);
        }
        if (seekBar != null) {
            seekBar.setProgress(RangesKt.coerceIn(iIntValue - 5, 0, 15));
        }
        if (textView6 != null) {
            StringBuilder sb = new StringBuilder();
            sb.append(iIntValue);
            sb.append('s');
            textView6.setText(sb.toString());
        }
        if (seekBar != null) {
            progress = seekBar.getProgress();
            i = 0;
        } else {
            i = 0;
            progress = 0;
        }
        tintSeekBar(seekBar, progress, 15);
        if (seekBar != null) {
            seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.weatherstartv.SettingsDialog.bindPhotoFrame.9
                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStartTrackingTouch(SeekBar sb2) {
                    Intrinsics.checkNotNullParameter(sb2, "sb");
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStopTrackingTouch(SeekBar sb2) {
                    Intrinsics.checkNotNullParameter(sb2, "sb");
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onProgressChanged(SeekBar sb2, int progress2, boolean fromUser) {
                    Intrinsics.checkNotNullParameter(sb2, "sb");
                    int i2 = progress2 + 5;
                    TextView textView7 = textView6;
                    if (textView7 != null) {
                        StringBuilder sb3 = new StringBuilder();
                        sb3.append(i2);
                        sb3.append('s');
                        textView7.setText(sb3.toString());
                    }
                    this.tintSeekBar(sb2, progress2, 15);
                    if (fromUser) {
                        prefs.edit().putString("photo_duration", String.valueOf(i2)).apply();
                        MainActivity mainActivity6 = mainActivity;
                        if (mainActivity6 != null) {
                            mainActivity6.updatePhotoDuration(i2);
                        }
                    }
                }
            });
        }
        String string3 = prefs.getString("clock_opacity", "85");
        int iIntValue2 = (string3 == null || (intOrNull = StringsKt.toIntOrNull(string3)) == null) ? 85 : intOrNull.intValue();
        SeekBar seekBar2 = (SeekBar) view.findViewById(R.id.seek_clock_opacity);
        final TextView textView7 = (TextView) view.findViewById(R.id.label_clock_opacity);
        if (seekBar2 != null) {
            seekBar2.setMax(50);
        }
        if (seekBar2 != null) {
            seekBar2.setProgress(RangesKt.coerceIn(iIntValue2 - 50, i, 50));
        }
        if (textView7 != null) {
            StringBuilder sb2 = new StringBuilder();
            sb2.append(iIntValue2);
            sb2.append('%');
            textView7.setText(sb2.toString());
        }
        tintSeekBar(seekBar2, seekBar2 != null ? seekBar2.getProgress() : 0, 50);
        if (seekBar2 != null) {
            seekBar2.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.weatherstartv.SettingsDialog.bindPhotoFrame.10
                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStartTrackingTouch(SeekBar sb3) {
                    Intrinsics.checkNotNullParameter(sb3, "sb");
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onStopTrackingTouch(SeekBar sb3) {
                    Intrinsics.checkNotNullParameter(sb3, "sb");
                }

                @Override // android.widget.SeekBar.OnSeekBarChangeListener
                public void onProgressChanged(SeekBar sb3, int progress2, boolean fromUser) {
                    Intrinsics.checkNotNullParameter(sb3, "sb");
                    int i2 = progress2 + 50;
                    TextView textView8 = textView7;
                    if (textView8 != null) {
                        StringBuilder sb4 = new StringBuilder();
                        sb4.append(i2);
                        sb4.append('%');
                        textView8.setText(sb4.toString());
                    }
                    this.tintSeekBar(sb3, progress2, 50);
                    if (fromUser) {
                        prefs.edit().putString("clock_opacity", String.valueOf(i2)).apply();
                        MainActivity mainActivity6 = mainActivity;
                        if (mainActivity6 != null) {
                            mainActivity6.updateOverlayOpacity(i2);
                        }
                    }
                }
            });
        }
        bindSwitch$default(this, view, R.id.switch_exif_location, prefs, "photo_show_exif_location", "true", null, null, new Function1<Boolean, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindPhotoFrame.11
            {
                super(1);
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Boolean bool) {
                invoke(bool.booleanValue());
                return Unit.INSTANCE;
            }

            public final void invoke(boolean z) {
                MainActivity mainActivity6 = mainActivity;
                if (mainActivity6 != null) {
                    MainActivity.refreshPhotoConfiguration$default(mainActivity6, false, 1, null);
                }
            }
        }, 96, null);
        bindSwitch$default(this, view, R.id.switch_clock_ducking, prefs, "clock_ducking_enabled", "true", null, null, new Function1<Boolean, Unit>() { // from class: com.weatherstartv.SettingsDialog.bindPhotoFrame.12
            public final void invoke(boolean z) {
            }

            @Override // kotlin.jvm.functions.Function1
            public /* bridge */ /* synthetic */ Unit invoke(Boolean bool) {
                invoke(bool.booleanValue());
                return Unit.INSTANCE;
            }
        }, 96, null);
        bindPhotoFrame$refreshPhotoModeSources(prefs, textView2, textView3, mainActivity, button, googlePhotosAuthService);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindPhotoFrame$refreshPhotoModeSources(SharedPreferences sharedPreferences, TextView textView, TextView textView2, MainActivity mainActivity, Button button, GooglePhotosAuthService googlePhotosAuthService) {
        String strSelectedGoogleAlbumSummary;
        String str;
        ArrayList arrayList = new ArrayList();
        String string = sharedPreferences.getString("photo_source_frameo", "true");
        if (string == null) {
            string = "true";
        }
        if (Intrinsics.areEqual(string, "true")) {
            arrayList.add("Frameo");
        }
        String string2 = sharedPreferences.getString("photo_source_local", "true");
        if (string2 == null) {
            string2 = "true";
        }
        if (Intrinsics.areEqual(string2, "true")) {
            arrayList.add("Storage");
        }
        String string3 = sharedPreferences.getString("photo_source_google", "true");
        if (string3 == null) {
            string3 = "true";
        }
        if (Intrinsics.areEqual(string3, "true")) {
            arrayList.add("Google");
        }
        if (textView != null) {
            if (!arrayList.isEmpty()) {
                str = "Sources: " + CollectionsKt.joinToString$default(arrayList, " + ", null, null, 0, null, null, 62, null);
            }
            textView.setText(str);
        }
        if (textView2 != null) {
            StringBuilder sb = new StringBuilder("Google album target: ");
            if (mainActivity == null || (strSelectedGoogleAlbumSummary = mainActivity.selectedGoogleAlbumSummary()) == null) {
                strSelectedGoogleAlbumSummary = "All photos";
            }
            sb.append(strSelectedGoogleAlbumSummary);
            textView2.setText(sb.toString());
        }
        String string4 = sharedPreferences.getString("photo_source_google", "true");
        if (string4 == null) {
            string4 = "true";
        }
        boolean zAreEqual = Intrinsics.areEqual(string4, "true");
        if (button != null) {
            button.setEnabled(zAreEqual && googlePhotosAuthService != null && googlePhotosAuthService.isAuthenticated());
        }
        if (button == null) {
            return;
        }
        button.setAlpha(button.isEnabled() ? 1.0f : 0.55f);
    }

    private static final void bindPhotoFrame$refreshFreemeoLinkSummary(PairingManager pairingManager, TextView textView) throws JSONException {
        PairingManager.PairingSession activePairing = pairingManager.getActivePairing();
        List<PairingManager.PairedDevice> pairedDevices = pairingManager.getPairedDevices();
        int i = 0;
        if (!(pairedDevices instanceof Collection) || !pairedDevices.isEmpty()) {
            Iterator<T> it = pairedDevices.iterator();
            while (it.hasNext()) {
                if ((!((PairingManager.PairedDevice) it.next()).getRevoked()) && (i = i + 1) < 0) {
                    CollectionsKt.throwCountOverflow();
                }
            }
        }
        if (textView == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        if (activePairing != null) {
            sb.append("Link mode is live for another ");
            sb.append(RangesKt.coerceAtLeast(activePairing.getExpiresAt() - System.currentTimeMillis(), 0L) / 1000);
            sb.append("s");
        } else {
            sb.append("No active link session");
        }
        sb.append(" · ");
        sb.append(i);
        sb.append(" paired phone(s)");
        String string = sb.toString();
        Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
        textView.setText(string);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindPhotoFrame$lambda$16(SharedPreferences prefs, MainActivity mainActivity, CompoundButton compoundButton, boolean z) {
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        prefs.edit().putString("photos_enabled", z ? "true" : "false").apply();
        if (z) {
            if (mainActivity != null) {
                MainActivity.startPhotoFrame$default(mainActivity, false, 1, null);
            }
        } else if (mainActivity != null) {
            mainActivity.stopPhotoFrame();
        }
    }

    static /* synthetic */ void bindPhotoFrame$bindSourceSwitch$default(View view, SharedPreferences sharedPreferences, MainActivity mainActivity, TextView textView, TextView textView2, Button button, GooglePhotosAuthService googlePhotosAuthService, int i, String str, String str2, int i2, Object obj) {
        bindPhotoFrame$bindSourceSwitch(view, sharedPreferences, mainActivity, textView, textView2, button, googlePhotosAuthService, i, str, (i2 & 512) != 0 ? "true" : str2);
    }

    private static final void bindPhotoFrame$bindSourceSwitch(View view, final SharedPreferences sharedPreferences, final MainActivity mainActivity, final TextView textView, final TextView textView2, final Button button, final GooglePhotosAuthService googlePhotosAuthService, int i, final String str, String str2) {
        SwitchCompat switchCompat = (SwitchCompat) view.findViewById(i);
        if (switchCompat == null) {
            return;
        }
        String str3 = str2;
        String string = sharedPreferences.getString(str, str3);
        if (string != null) {
            str3 = string;
        }
        switchCompat.setChecked(Intrinsics.areEqual(str3, "true"));
        switchCompat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda19
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                SettingsDialog.bindPhotoFrame$bindSourceSwitch$lambda$17(sharedPreferences, str, mainActivity, textView, textView2, button, googlePhotosAuthService, compoundButton, z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindPhotoFrame$bindSourceSwitch$lambda$17(SharedPreferences prefs, String key, MainActivity mainActivity, TextView textView, TextView textView2, Button button, GooglePhotosAuthService googlePhotosAuthService, CompoundButton compoundButton, boolean z) {
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        Intrinsics.checkNotNullParameter(key, "$key");
        prefs.edit().putString(key, z ? "true" : "false").apply();
        bindPhotoFrame$refreshPhotoModeSources(prefs, textView, textView2, mainActivity, button, googlePhotosAuthService);
        if (mainActivity != null) {
            MainActivity.refreshPhotoConfiguration$default(mainActivity, false, 1, null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindPhotoFrame$updateAuthUi(GooglePhotosAuthService googlePhotosAuthService, Button button, SettingsDialog settingsDialog, TextView textView, SharedPreferences sharedPreferences, TextView textView2, TextView textView3, MainActivity mainActivity, Button button2) {
        if (googlePhotosAuthService != null && googlePhotosAuthService.isAuthenticated()) {
            if (button != null) {
                button.setText("Sign Out of Google Photos");
            }
            settingsDialog.styleButton(button, COLOR_DANGER_BUTTON, Color.parseColor("#C97878"), COLOR_TEXT_PRIMARY);
            if (textView != null) {
                textView.setText("● Google Photos: Connected");
            }
            if (textView != null) {
                textView.setTextColor(Color.parseColor("#4CAF50"));
            }
        } else {
            if (button != null) {
                button.setText("Sign In to Google Photos");
            }
            settingsDialog.styleButton(button, COLOR_SURFACE_CARD, COLOR_BORDER, COLOR_TEXT_PRIMARY);
            if (textView != null) {
                textView.setText("● Google Photos: Not signed in");
            }
            if (textView != null) {
                textView.setTextColor(Color.parseColor("#FF9800"));
            }
        }
        bindPhotoFrame$refreshPhotoModeSources(sharedPreferences, textView2, textView3, mainActivity, button2, googlePhotosAuthService);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindPhotoFrame$lambda$19(final GooglePhotosAuthService googlePhotosAuthService, Context ctx, final SettingsDialog this$0, final MainActivity mainActivity, final Button button, final TextView textView, final SharedPreferences prefs, final TextView textView2, final TextView textView3, final Button button2, View view) {
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        if (googlePhotosAuthService != null && googlePhotosAuthService.isAuthenticated()) {
            new AlertDialog.Builder(ctx).setTitle("Sign Out").setMessage("Sign out of Google Photos?").setPositiveButton("Sign Out", new DialogInterface.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda29
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    SettingsDialog.bindPhotoFrame$lambda$19$lambda$18(googlePhotosAuthService, mainActivity, button, this$0, textView, prefs, textView2, textView3, button2, dialogInterface, i);
                }
            }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
        } else {
            if (googlePhotosAuthService == null) {
                return;
            }
            GooglePhotosAuthDialog googlePhotosAuthDialog = new GooglePhotosAuthDialog();
            googlePhotosAuthDialog.setAuthService(googlePhotosAuthService);
            googlePhotosAuthDialog.setOnAuthorized(new SettingsDialog$bindPhotoFrame$2$2(this$0, mainActivity, googlePhotosAuthService, button, textView, prefs, textView2, textView3, button2));
            googlePhotosAuthDialog.show(this$0.getParentFragmentManager(), GooglePhotosAuthDialog.TAG);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindPhotoFrame$lambda$19$lambda$18(GooglePhotosAuthService googlePhotosAuthService, MainActivity mainActivity, Button button, SettingsDialog this$0, TextView textView, SharedPreferences prefs, TextView textView2, TextView textView3, Button button2, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        googlePhotosAuthService.signOut();
        if (mainActivity != null) {
            mainActivity.clearSelectedGoogleAlbums();
        }
        if (mainActivity != null) {
            mainActivity.stopPhotoFrame();
        }
        if (mainActivity != null) {
            mainActivity.refreshPhotoConfiguration(false);
        }
        bindPhotoFrame$updateAuthUi(googlePhotosAuthService, button, this$0, textView, prefs, textView2, textView3, mainActivity, button2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindPhotoFrame$lambda$20(final GooglePhotosAuthService googlePhotosAuthService, Context ctx, SettingsDialog this$0, final MainActivity mainActivity, final TextView textView, final SharedPreferences prefs, final TextView textView2, final Button button, View view) {
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        if (googlePhotosAuthService == null || !googlePhotosAuthService.isAuthenticated()) {
            Toast.makeText(ctx, "Sign in to Google Photos first", 0).show();
        } else {
            this$0.showGoogleAlbumPicker(mainActivity, textView, new Function0<Unit>() { // from class: com.weatherstartv.SettingsDialog$bindPhotoFrame$3$1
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
                    SettingsDialog.bindPhotoFrame$refreshPhotoModeSources(prefs, textView2, textView, mainActivity, button, googlePhotosAuthService);
                    MainActivity mainActivity2 = mainActivity;
                    if (mainActivity2 != null) {
                        MainActivity.refreshPhotoConfiguration$default(mainActivity2, false, 1, null);
                    }
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindPhotoFrame$lambda$21(SettingsDialog this$0, PairingManager pairingManager, TextView textView, View view) throws JSONException {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(pairingManager, "$pairingManager");
        bindPhotoFrame$refreshFreemeoLinkSummary(pairingManager, textView);
        new FreemeoLinkModeDialog().show(this$0.getParentFragmentManager(), FreemeoLinkModeDialog.TAG);
    }

    private static final String bindPhotoFrame$maskKey(String str) {
        if (str.length() <= 8) {
            return str.length() == 0 ? "Not set" : "****";
        }
        return StringsKt.take(str, 4) + "****" + StringsKt.takeLast(str, 4);
    }

    private static final void bindPhotoFrame$updateClientIdDisplay(GooglePhotosAuthService googlePhotosAuthService, EditText editText) {
        String clientId;
        if (googlePhotosAuthService != null && googlePhotosAuthService.useProxy()) {
            if (editText != null) {
                editText.setText("Using Falcon Technix OAuth Proxy");
            }
            if (editText == null) {
                return;
            }
            editText.setAlpha(0.8f);
            return;
        }
        if (googlePhotosAuthService == null || (clientId = googlePhotosAuthService.getClientId()) == null) {
            clientId = "";
        }
        if (editText != null) {
            editText.setText(clientId.length() > 0 ? bindPhotoFrame$maskKey(clientId) : "Tap to set");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindPhotoFrame$lambda$26(final GooglePhotosAuthService googlePhotosAuthService, Context ctx, final EditText editText, final Button button, final SettingsDialog this$0, final TextView textView, final SharedPreferences prefs, final TextView textView2, final TextView textView3, final MainActivity mainActivity, final Button button2, View view) {
        String clientId;
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        if (googlePhotosAuthService != null && googlePhotosAuthService.useProxy()) {
            new AlertDialog.Builder(ctx).setTitle("OAuth Mode").setMessage("Currently using proxy.\n\nSwitch to direct OAuth?").setPositiveButton("Switch", new DialogInterface.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda34
                @Override // android.content.DialogInterface.OnClickListener
                public final void onClick(DialogInterface dialogInterface, int i) {
                    SettingsDialog.bindPhotoFrame$lambda$26$lambda$22(googlePhotosAuthService, editText, button, this$0, textView, prefs, textView2, textView3, mainActivity, button2, dialogInterface, i);
                }
            }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
            return;
        }
        final EditText editText2 = new EditText(ctx);
        if (googlePhotosAuthService == null || (clientId = googlePhotosAuthService.getClientId()) == null) {
            clientId = "";
        }
        editText2.setText(clientId);
        editText2.setHint("Paste Client ID");
        editText2.setPadding(40, 20, 40, 20);
        editText2.setSingleLine(true);
        new AlertDialog.Builder(ctx).setTitle("Google OAuth Client ID").setView(editText2).setPositiveButton("Save", new DialogInterface.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda35
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsDialog.bindPhotoFrame$lambda$26$lambda$24(googlePhotosAuthService, editText2, editText, button, this$0, textView, prefs, textView2, textView3, mainActivity, button2, dialogInterface, i);
            }
        }).setNeutralButton("Use Proxy", new DialogInterface.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda36
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsDialog.bindPhotoFrame$lambda$26$lambda$25(googlePhotosAuthService, editText, button, this$0, textView, prefs, textView2, textView3, mainActivity, button2, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindPhotoFrame$lambda$26$lambda$22(GooglePhotosAuthService googlePhotosAuthService, EditText editText, Button button, SettingsDialog this$0, TextView textView, SharedPreferences prefs, TextView textView2, TextView textView3, MainActivity mainActivity, Button button2, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        googlePhotosAuthService.setUseProxy(false);
        bindPhotoFrame$updateClientIdDisplay(googlePhotosAuthService, editText);
        bindPhotoFrame$updateAuthUi(googlePhotosAuthService, button, this$0, textView, prefs, textView2, textView3, mainActivity, button2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindPhotoFrame$lambda$26$lambda$24(GooglePhotosAuthService googlePhotosAuthService, EditText input, EditText editText, Button button, SettingsDialog this$0, TextView textView, SharedPreferences prefs, TextView textView2, TextView textView3, MainActivity mainActivity, Button button2, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(input, "$input");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        if (googlePhotosAuthService != null) {
            googlePhotosAuthService.setClientId(StringsKt.trim((CharSequence) input.getText().toString()).toString());
        }
        bindPhotoFrame$updateClientIdDisplay(googlePhotosAuthService, editText);
        bindPhotoFrame$updateAuthUi(googlePhotosAuthService, button, this$0, textView, prefs, textView2, textView3, mainActivity, button2);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindPhotoFrame$lambda$26$lambda$25(GooglePhotosAuthService googlePhotosAuthService, EditText editText, Button button, SettingsDialog this$0, TextView textView, SharedPreferences prefs, TextView textView2, TextView textView3, MainActivity mainActivity, Button button2, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        if (googlePhotosAuthService != null) {
            googlePhotosAuthService.setUseProxy(true);
        }
        bindPhotoFrame$updateClientIdDisplay(googlePhotosAuthService, editText);
        bindPhotoFrame$updateAuthUi(googlePhotosAuthService, button, this$0, textView, prefs, textView2, textView3, mainActivity, button2);
    }

    private static final void bindApiKeys$bindSecureField(View view, Context context, SharedPreferences sharedPreferences, SettingsDialog settingsDialog, int i, String str) {
        EditText editText = (EditText) view.findViewById(i);
        if (editText == null) {
            return;
        }
        String secure = SecurePrefs.INSTANCE.getSecure(context, str);
        if (secure == null && (secure = sharedPreferences.getString(str, null)) == null) {
            secure = "";
        }
        editText.setText(secure);
        editText.addTextChangedListener(new SettingsDialog$bindApiKeys$bindSecureField$1(context, str, sharedPreferences, settingsDialog));
    }

    private final void bindApiKeys(View view, SharedPreferences prefs, Context ctx) {
        bindApiKeys$bindSecureField(view, ctx, prefs, this, R.id.edit_google_api_key, "google_api_key");
        bindApiKeys$bindSecureField(view, ctx, prefs, this, R.id.edit_windy_point_key, "windy_point_key");
        bindApiKeys$bindSecureField(view, ctx, prefs, this, R.id.edit_windy_map_key, "windy_map_key");
        bindApiKeys$bindSecureField(view, ctx, prefs, this, R.id.edit_windy_webcams_key, "windy_webcams_key");
    }

    /*  JADX ERROR: JadxRuntimeException in pass: ModVisitor
        jadx.core.utils.exceptions.JadxRuntimeException: Code variable not set in r16v0 ??
        	at jadx.core.dex.instructions.args.SSAVar.getCodeVar(SSAVar.java:236)
        	at jadx.core.dex.visitors.ModVisitor.anonymousCallArgMod(ModVisitor.java:535)
        	at java.base/java.util.ArrayList.forEach(ArrayList.java:1511)
        	at jadx.core.dex.visitors.ModVisitor.processAnonymousConstructor(ModVisitor.java:528)
        	at jadx.core.dex.visitors.ModVisitor.replaceStep(ModVisitor.java:111)
        	at jadx.core.dex.visitors.ModVisitor.visit(ModVisitor.java:96)
        */
    private final void bindDeviceControls(android.view.View r22, final android.content.SharedPreferences r23, final android.content.Context r24) {
        /*
            Method dump skipped, instruction units count: 490
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.weatherstartv.SettingsDialog.bindDeviceControls(android.view.View, android.content.SharedPreferences, android.content.Context):void");
    }

    private static final void bindDeviceControls$updateWebLanLabel(TextView textView, SettingsDialog settingsDialog, Context context, boolean z) {
        CharSequence charSequence;
        if (textView == null) {
            return;
        }
        if (z) {
            charSequence = "http://" + settingsDialog.lanIp(context) + ":8089/   ·   reachable on your network";
        }
        textView.setText(charSequence);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindDeviceControls$lambda$27(SharedPreferences prefs, MainActivity mainActivity, TextView textView, SettingsDialog this$0, Context ctx, CompoundButton compoundButton, boolean z) {
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        prefs.edit().putString("web_server_lan_expose", z ? "true" : "false").apply();
        bindDeviceControls$updateWebLanLabel(textView, this$0, ctx, z);
        if (mainActivity != null) {
            mainActivity.restartWebDisplayServer();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindDeviceControls$lambda$30(Ref.IntRef timeoutIndex, Pair[] timeoutOptions, Button button, SettingsDialog this$0, View view) {
        Intrinsics.checkNotNullParameter(timeoutIndex, "$timeoutIndex");
        Intrinsics.checkNotNullParameter(timeoutOptions, "$timeoutOptions");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        timeoutIndex.element = (timeoutIndex.element + 1) % timeoutOptions.length;
        Pair pair = timeoutOptions[timeoutIndex.element];
        int iIntValue = ((Number) pair.component1()).intValue();
        button.setText((String) pair.component2());
        this$0.writeSystemSettingInt("screen_off_timeout", iIntValue);
    }

    private static final void bindDeviceControls$updateDeviceLabels(Context context, SettingsDialog settingsDialog, TextView textView, TextView textView2, Button button) {
        boolean z = Build.VERSION.SDK_INT < 23 || Settings.System.canWrite(context);
        boolean z2 = ContextCompat.checkSelfPermission(context, GooglePhotosService.INSTANCE.requiredPhotoPermission()) == 0;
        boolean zAreEqual = Intrinsics.areEqual(settingsDialog.readSystemProperty("service.adb.tcp.port"), "5555");
        int systemSettingInt = settingsDialog.readSystemSettingInt("screen_brightness", 128);
        int systemSettingInt2 = settingsDialog.readSystemSettingInt("screen_off_timeout", 0);
        if (textView != null) {
            StringBuilder sb = new StringBuilder("Brightness ");
            sb.append(systemSettingInt);
            sb.append(" · Timeout ");
            sb.append(settingsDialog.formatTimeout(systemSettingInt2));
            sb.append(" · Wi-Fi ADB ");
            sb.append(zAreEqual ? DebugKt.DEBUG_PROPERTY_VALUE_ON : DebugKt.DEBUG_PROPERTY_VALUE_OFF);
            textView.setText(sb.toString());
        }
        if (textView2 != null) {
            StringBuilder sb2 = new StringBuilder("Write settings ");
            sb2.append(z ? "granted" : "needs approval");
            sb2.append(" · Photo access ");
            sb2.append(z2 ? "granted" : "missing");
            textView2.setText(sb2.toString());
        }
        if (button == null) {
            return;
        }
        button.setText(zAreEqual ? "Disable Wi-Fi ADB" : "Enable Wi-Fi ADB");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindDeviceControls$lambda$31(SettingsDialog this$0, Context ctx, TextView textView, TextView textView2, Button button, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        this$0.execRootCommand(Intrinsics.areEqual(this$0.readSystemProperty("service.adb.tcp.port"), "5555") ^ true ? "setprop service.adb.tcp.port 5555 && stop adbd && start adbd" : "setprop service.adb.tcp.port -1 && stop adbd && start adbd");
        bindDeviceControls$updateDeviceLabels(ctx, this$0, textView, textView2, button);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindDeviceControls$lambda$32(SettingsDialog this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.launchIntentSafely(new Intent("android.settings.WIFI_SETTINGS"));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindDeviceControls$lambda$33(SettingsDialog this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.launchIntentSafely(new Intent("android.settings.SETTINGS"));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindDeviceControls$lambda$35(SettingsDialog this$0, Context ctx, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intent intent = new Intent("android.settings.action.MANAGE_WRITE_SETTINGS");
        intent.setData(Uri.parse("package:" + ctx.getPackageName()));
        this$0.launchIntentSafely(intent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindDeviceControls$lambda$36(Context ctx, SettingsDialog this$0, TextView textView, TextView textView2, Button button, View view) {
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        LauncherHelper.INSTANCE.assertAsDefaultLauncher(ctx);
        bindDeviceControls$updateDeviceLabels(ctx, this$0, textView, textView2, button);
        Toast.makeText(ctx, "Launcher assertion attempted", 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindDeviceControls$lambda$38(final Context ctx, View view) {
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        new AlertDialog.Builder(ctx).setTitle("Restore Stock Launchers").setMessage("Re-enable the stock launchers so Android can fall back to Frameo or Launcher3.").setPositiveButton("Restore", new DialogInterface.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda20
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsDialog.bindDeviceControls$lambda$38$lambda$37(ctx, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindDeviceControls$lambda$38$lambda$37(Context ctx, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        LauncherHelper.INSTANCE.releaseDefaultLauncher(ctx);
        Toast.makeText(ctx, "Stock launchers re-enabled", 0).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindDeviceControls$lambda$39(SettingsDialog this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.restartApp();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindDeviceControls$lambda$41(Context ctx, final SettingsDialog this$0, View view) {
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        new AlertDialog.Builder(ctx).setTitle("Reboot Device").setMessage("Reboot the frame now?").setPositiveButton("Reboot", new DialogInterface.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsDialog.bindDeviceControls$lambda$41$lambda$40(this.f$0, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindDeviceControls$lambda$41$lambda$40(SettingsDialog this$0, DialogInterface dialogInterface, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.execRootCommand("reboot");
    }

    private final void bindSystem(View view, SharedPreferences prefs, final Context ctx) {
        Button button = (Button) view.findViewById(R.id.btn_close);
        int i = COLOR_PRIMARY_BUTTON;
        int i2 = COLOR_ACCENT_STROKE;
        int i3 = COLOR_TEXT_PRIMARY;
        styleButton(button, i, i2, i3);
        if (button != null) {
            button.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda6
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindSystem$lambda$42(this.f$0, view2);
                }
            });
        }
        styleButton((Button) view.findViewById(R.id.btn_exit_app), COLOR_DANGER_BUTTON, Color.parseColor("#C97878"), i3);
        Button button2 = (Button) view.findViewById(R.id.btn_exit_app);
        if (button2 != null) {
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda7
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindSystem$lambda$44(ctx, this, view2);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindSystem$lambda$42(SettingsDialog this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.dismissAllowingStateLoss();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindSystem$lambda$44(Context ctx, final SettingsDialog this$0, View view) {
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        new AlertDialog.Builder(ctx).setTitle("Exit App").setMessage("Are you sure you want to exit On the 8's?").setPositiveButton("Exit", new DialogInterface.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda42
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                SettingsDialog.bindSystem$lambda$44$lambda$43(this.f$0, dialogInterface, i);
            }
        }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindSystem$lambda$44$lambda$43(SettingsDialog this$0, DialogInterface dialogInterface, int i) {
        PackageManager packageManager;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            FragmentActivity activity = this$0.getActivity();
            Intent launchIntentForPackage = (activity == null || (packageManager = activity.getPackageManager()) == null) ? null : packageManager.getLaunchIntentForPackage("fr.neamar.kiss");
            if (launchIntentForPackage != null) {
                this$0.startActivity(launchIntentForPackage);
            }
        } catch (Exception unused) {
        }
        FragmentActivity activity2 = this$0.getActivity();
        if (activity2 != null) {
            activity2.finishAffinity();
        }
    }

    private final void showGoogleAlbumPicker(MainActivity mainActivity, TextView summaryView, Function0<Unit> refresh) {
        FragmentActivity activity = getActivity();
        if (activity == null || mainActivity == null) {
            return;
        }
        Toast.makeText(activity, "Loading Google albums...", 0).show();
        mainActivity.fetchGooglePhotoAlbums(new C00731(activity, mainActivity, summaryView, refresh));
    }

    /* JADX INFO: renamed from: com.weatherstartv.SettingsDialog$showGoogleAlbumPicker$1, reason: invalid class name and case insensitive filesystem */
    /* JADX INFO: compiled from: SettingsDialog.kt */
    @Metadata(d1 = {"\u0000\u0018\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\u0010\u0000\u001a\u00020\u00012\f\u0010\u0002\u001a\b\u0012\u0004\u0012\u00020\u00040\u00032\b\u0010\u0005\u001a\u0004\u0018\u00010\u0006H\n¢\u0006\u0002\b\u0007"}, d2 = {"<anonymous>", "", "albums", "", "Lcom/weatherstartv/GooglePhotosService$GoogleAlbum;", "error", "", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
    static final class C00731 extends Lambda implements Function2<List<? extends GooglePhotosService.GoogleAlbum>, String, Unit> {
        final /* synthetic */ FragmentActivity $ctx;
        final /* synthetic */ MainActivity $mainActivity;
        final /* synthetic */ Function0<Unit> $refresh;
        final /* synthetic */ TextView $summaryView;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        C00731(FragmentActivity fragmentActivity, MainActivity mainActivity, TextView textView, Function0<Unit> function0) {
            super(2);
            this.$ctx = fragmentActivity;
            this.$mainActivity = mainActivity;
            this.$summaryView = textView;
            this.$refresh = function0;
        }

        @Override // kotlin.jvm.functions.Function2
        public /* bridge */ /* synthetic */ Unit invoke(List<? extends GooglePhotosService.GoogleAlbum> list, String str) {
            invoke2((List<GooglePhotosService.GoogleAlbum>) list, str);
            return Unit.INSTANCE;
        }

        /* JADX WARN: Code duplicated, block: B:20:0x00b4  */
        /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
        public final void invoke2(final List<GooglePhotosService.GoogleAlbum> albums, String str) {
            String str2;
            Intrinsics.checkNotNullParameter(albums, "albums");
            if (SettingsDialog.this.isAdded()) {
                if (str != null) {
                    new AlertDialog.Builder(this.$ctx).setTitle("Google Photos").setMessage(str).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
                    return;
                }
                if (albums.isEmpty()) {
                    new AlertDialog.Builder(this.$ctx).setTitle("Google Photos").setMessage("No albums were returned for this account.").setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
                    return;
                }
                Set set = CollectionsKt.toSet(this.$mainActivity.selectedGoogleAlbumIds());
                List<GooglePhotosService.GoogleAlbum> list = albums;
                ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
                for (GooglePhotosService.GoogleAlbum googleAlbum : list) {
                    StringBuilder sb = new StringBuilder();
                    sb.append(googleAlbum.getTitle());
                    Integer mediaItemsCount = googleAlbum.getMediaItemsCount();
                    if (mediaItemsCount != null) {
                        str2 = " (" + mediaItemsCount.intValue() + ')';
                        if (str2 == null) {
                            str2 = "";
                        }
                    } else {
                        str2 = "";
                    }
                    sb.append(str2);
                    arrayList.add(sb.toString());
                }
                String[] strArr = (String[]) arrayList.toArray(new String[0]);
                int size = albums.size();
                final boolean[] zArr = new boolean[size];
                for (int i = 0; i < size; i++) {
                    zArr[i] = set.contains(albums.get(i).getId());
                }
                final MainActivity mainActivity = this.$mainActivity;
                final TextView textView = this.$summaryView;
                final Function0<Unit> function0 = this.$refresh;
                final MainActivity mainActivity2 = this.$mainActivity;
                final TextView textView2 = this.$summaryView;
                final Function0<Unit> function1 = this.$refresh;
                new AlertDialog.Builder(this.$ctx).setTitle("Choose Google Albums").setMultiChoiceItems(strArr, zArr, new DialogInterface.OnMultiChoiceClickListener() { // from class: com.weatherstartv.SettingsDialog$showGoogleAlbumPicker$1$$ExternalSyntheticLambda0
                    @Override // android.content.DialogInterface.OnMultiChoiceClickListener
                    public final void onClick(DialogInterface dialogInterface, int i2, boolean z) {
                        SettingsDialog.C00731.invoke$lambda$2(zArr, dialogInterface, i2, z);
                    }
                }).setPositiveButton("Save", new DialogInterface.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$showGoogleAlbumPicker$1$$ExternalSyntheticLambda1
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i2) {
                        SettingsDialog.C00731.invoke$lambda$4(albums, mainActivity, textView, function0, zArr, dialogInterface, i2);
                    }
                }).setNeutralButton("All Photos", new DialogInterface.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$showGoogleAlbumPicker$1$$ExternalSyntheticLambda2
                    @Override // android.content.DialogInterface.OnClickListener
                    public final void onClick(DialogInterface dialogInterface, int i2) {
                        SettingsDialog.C00731.invoke$lambda$5(mainActivity2, textView2, function1, dialogInterface, i2);
                    }
                }).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$2(boolean[] checked, DialogInterface dialogInterface, int i, boolean z) {
            Intrinsics.checkNotNullParameter(checked, "$checked");
            checked[i] = z;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$4(List albums, MainActivity mainActivity, TextView textView, Function0 refresh, boolean[] checked, DialogInterface dialogInterface, int i) {
            Intrinsics.checkNotNullParameter(albums, "$albums");
            Intrinsics.checkNotNullParameter(refresh, "$refresh");
            Intrinsics.checkNotNullParameter(checked, "$checked");
            ArrayList arrayList = new ArrayList();
            int i2 = 0;
            for (Object obj : albums) {
                int i3 = i2 + 1;
                if (i2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                if (checked[i2]) {
                    arrayList.add(obj);
                }
                i2 = i3;
            }
            ArrayList arrayList2 = arrayList;
            if (arrayList2.isEmpty()) {
                mainActivity.clearSelectedGoogleAlbums();
            } else {
                mainActivity.setSelectedGoogleAlbums(arrayList2);
            }
            if (textView != null) {
                textView.setText("Google album target: " + mainActivity.selectedGoogleAlbumSummary());
            }
            refresh.invoke();
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void invoke$lambda$5(MainActivity mainActivity, TextView textView, Function0 refresh, DialogInterface dialogInterface, int i) {
            Intrinsics.checkNotNullParameter(refresh, "$refresh");
            mainActivity.clearSelectedGoogleAlbums();
            if (textView != null) {
                textView.setText("Google album target: All photos");
            }
            refresh.invoke();
        }
    }

    private final void restartApp() {
        FragmentActivity activity = getActivity();
        if (activity == null) {
            return;
        }
        Intent launchIntentForPackage = activity.getPackageManager().getLaunchIntentForPackage(activity.getPackageName());
        if (launchIntentForPackage != null) {
            launchIntentForPackage.addFlags(335544320);
        }
        activity.startActivity(launchIntentForPackage);
        Process.killProcess(Process.myPid());
    }

    private final void writeSystemSettingInt(String name, int value) {
        try {
            if (Settings.System.putInt(requireContext().getContentResolver(), name, value)) {
                return;
            }
            execRootCommand("settings put system " + name + ' ' + value);
        } catch (Exception unused) {
            execRootCommand("settings put system " + name + ' ' + value);
        }
    }

    private final int readSystemSettingInt(String name, int defaultValue) {
        try {
            return Settings.System.getInt(requireContext().getContentResolver(), name, defaultValue);
        } catch (Exception unused) {
            return defaultValue;
        }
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

    private final void execRootCommand(String command) {
        try {
            Runtime.getRuntime().exec(new String[]{"su", "-c", command});
        } catch (Exception unused) {
        }
    }

    private final String lanIp(Context ctx) {
        try {
            Object systemService = ctx.getApplicationContext().getSystemService(LocationWatcher.SRC_WIFI);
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
        } catch (Exception unused) {
            return "0.0.0.0";
        }
    }

    private final String formatTimeout(int timeoutMs) {
        if (timeoutMs <= 0) {
            return "never";
        }
        if (timeoutMs < 60000) {
            StringBuilder sb = new StringBuilder();
            sb.append(timeoutMs / 1000);
            sb.append('s');
            return sb.toString();
        }
        if (timeoutMs % 60000 == 0) {
            StringBuilder sb2 = new StringBuilder();
            sb2.append(timeoutMs / 60000);
            sb2.append('m');
            return sb2.toString();
        }
        StringBuilder sb3 = new StringBuilder();
        sb3.append(timeoutMs / 1000);
        sb3.append('s');
        return sb3.toString();
    }

    private final void launchIntentSafely(Intent intent) {
        try {
            startActivity(intent);
        } catch (Exception unused) {
            Toast.makeText(requireContext(), "Unable to open that settings screen", 0).show();
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    static /* synthetic */ void bindSeekBar$default(SettingsDialog settingsDialog, View view, int i, int i2, int i3, int i4, String str, Function1 function1, Function1 function2, int i5, Object obj) {
        settingsDialog.bindSeekBar(view, i, i2, i3, i4, str, (i5 & 64) != 0 ? null : function1, function2);
    }

    private final void bindSeekBar(View view, int seekId, int labelId, int initial, final int max, final String suffix, final Function1<? super Integer, String> displayTransform, final Function1<? super Integer, Unit> onChange) {
        final TextView textView;
        String strValueOf;
        SeekBar seekBar = (SeekBar) view.findViewById(seekId);
        if (seekBar == null || (textView = (TextView) view.findViewById(labelId)) == null) {
            return;
        }
        seekBar.setMax(max);
        seekBar.setProgress(initial);
        StringBuilder sb = new StringBuilder();
        if (displayTransform == null || (strValueOf = displayTransform.invoke(Integer.valueOf(initial))) == null) {
            strValueOf = String.valueOf(initial);
        }
        sb.append(strValueOf);
        sb.append(suffix);
        textView.setText(sb.toString());
        tintSeekBar(seekBar, initial, max);
        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.weatherstartv.SettingsDialog.bindSeekBar.1
            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStartTrackingTouch(SeekBar sb2) {
                Intrinsics.checkNotNullParameter(sb2, "sb");
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onStopTrackingTouch(SeekBar sb2) {
                Intrinsics.checkNotNullParameter(sb2, "sb");
            }

            @Override // android.widget.SeekBar.OnSeekBarChangeListener
            public void onProgressChanged(SeekBar sb2, int progress, boolean fromUser) {
                String strValueOf2;
                Intrinsics.checkNotNullParameter(sb2, "sb");
                TextView textView2 = textView;
                StringBuilder sb3 = new StringBuilder();
                Function1<Integer, String> function1 = displayTransform;
                if (function1 == null || (strValueOf2 = function1.invoke(Integer.valueOf(progress))) == null) {
                    strValueOf2 = String.valueOf(progress);
                }
                sb3.append(strValueOf2);
                sb3.append(suffix);
                textView2.setText(sb3.toString());
                this.tintSeekBar(sb2, progress, max);
                if (fromUser) {
                    onChange.invoke(Integer.valueOf(progress));
                }
            }
        });
    }

    /* JADX WARN: Multi-variable type inference failed */
    static /* synthetic */ void bindSwitch$default(SettingsDialog settingsDialog, View view, int i, SharedPreferences sharedPreferences, String str, String str2, String str3, String str4, Function1 function1, int i2, Object obj) {
        settingsDialog.bindSwitch(view, i, sharedPreferences, str, str2, (i2 & 32) != 0 ? "true" : str3, (i2 & 64) != 0 ? "false" : str4, (i2 & 128) != 0 ? null : function1);
    }

    private final void bindSwitch(View view, int switchId, final SharedPreferences prefs, final String key, String str, final String trueVal, final String falseVal, final Function1<? super Boolean, Unit> onChange) {
        SwitchCompat switchCompat = (SwitchCompat) view.findViewById(switchId);
        if (switchCompat == null) {
            return;
        }
        String string = prefs.getString(key, str);
        if (string != null) {
            str = string;
        }
        switchCompat.setChecked(Intrinsics.areEqual(str, trueVal));
        switchCompat.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda33
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                SettingsDialog.bindSwitch$lambda$46(prefs, key, trueVal, falseVal, onChange, compoundButton, z);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindSwitch$lambda$46(SharedPreferences prefs, String key, String trueVal, String falseVal, Function1 function1, CompoundButton compoundButton, boolean z) {
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        Intrinsics.checkNotNullParameter(key, "$key");
        Intrinsics.checkNotNullParameter(trueVal, "$trueVal");
        Intrinsics.checkNotNullParameter(falseVal, "$falseVal");
        SharedPreferences.Editor editorEdit = prefs.edit();
        if (!z) {
            trueVal = falseVal;
        }
        editorEdit.putString(key, trueVal).apply();
        if (function1 != null) {
            function1.invoke(Boolean.valueOf(z));
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    static /* synthetic */ void bindCycleButton$default(SettingsDialog settingsDialog, View view, int i, SharedPreferences sharedPreferences, String str, String str2, Pair[] pairArr, Function1 function1, int i2, Object obj) {
        settingsDialog.bindCycleButton(view, i, sharedPreferences, str, str2, pairArr, (i2 & 64) != 0 ? null : function1);
    }

    private final void bindCycleButton(View view, int buttonId, final SharedPreferences prefs, final String key, String str, final Pair<String, String>[] options, final Function1<? super String, Unit> onChange) {
        final Button button = (Button) view.findViewById(buttonId);
        if (button == null) {
            return;
        }
        final Ref.IntRef intRef = new Ref.IntRef();
        String string = prefs.getString(key, str);
        if (string != null) {
            str = string;
        }
        Intrinsics.checkNotNull(str);
        int length = options.length;
        for (int i = 0; i < length; i++) {
            if (Intrinsics.areEqual(options[i].getFirst(), str)) {
                intRef.element = i;
                break;
            }
        }
        button.setText(options[intRef.element].getSecond());
        button.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda41
            @Override // android.view.View.OnClickListener
            public final void onClick(View view2) {
                SettingsDialog.bindCycleButton$lambda$47(intRef, options, button, prefs, key, onChange, view2);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindCycleButton$lambda$47(Ref.IntRef currentIdx, Pair[] options, Button btn, SharedPreferences prefs, String key, Function1 function1, View view) {
        Intrinsics.checkNotNullParameter(currentIdx, "$currentIdx");
        Intrinsics.checkNotNullParameter(options, "$options");
        Intrinsics.checkNotNullParameter(btn, "$btn");
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        Intrinsics.checkNotNullParameter(key, "$key");
        currentIdx.element = (currentIdx.element + 1) % options.length;
        Pair pair = options[currentIdx.element];
        String str = (String) pair.component1();
        btn.setText((String) pair.component2());
        prefs.edit().putString(key, str).apply();
        if (function1 != null) {
            function1.invoke(str);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void tintSeekBar(SeekBar sb, int progress, int max) {
        int iRgb;
        if (sb == null) {
            return;
        }
        float f = max > 0 ? progress / max : 0.0f;
        if (f < 0.5f) {
            float f2 = f * 2.0f;
            iRgb = Color.rgb((int) (255 * (1.0f - (0.3f * f2))), (int) (68 + (187 * f2)), 68);
        } else {
            float f3 = (f - 0.5f) * 2.0f;
            iRgb = Color.rgb(RangesKt.coerceIn((int) (255 * (1.0f - (0.5f * f3)) * 0.7f), 50, 255), RangesKt.coerceIn((int) (180 + (75 * f3)), 0, 255), (int) (68 + (12 * f3)));
        }
        sb.setProgressTintList(ColorStateList.valueOf(iRgb));
        sb.setThumbTintList(ColorStateList.valueOf(iRgb));
    }

    private final void applyModernStyling(View root) {
        root.setBackgroundColor(COLOR_BG_TOP);
        applyModernStyling$visit(this, root);
    }

    private static final void applyModernStyling$visit(SettingsDialog settingsDialog, View view) {
        if (view instanceof LinearLayout) {
            LinearLayout linearLayout = (LinearLayout) view;
            Object tag = linearLayout.getTag();
            if (Intrinsics.areEqual(tag, "shell_card")) {
                linearLayout.setBackground(settingsDialog.roundedDrawable(COLOR_SURFACE_CARD, COLOR_BORDER, 20.0f));
            } else if (Intrinsics.areEqual(tag, "panel_card")) {
                linearLayout.setBackground(settingsDialog.roundedDrawable(COLOR_SURFACE_ROW, COLOR_BORDER, 18.0f));
            } else if (Intrinsics.areEqual(tag, "control_row")) {
                linearLayout.setBackground(settingsDialog.roundedDrawable(COLOR_INPUT_BG, COLOR_BORDER, 14.0f));
                view.setPadding(settingsDialog.dp(12), settingsDialog.dp(10), settingsDialog.dp(12), settingsDialog.dp(10));
            }
            if (linearLayout.getOrientation() == 0 && linearLayout.getMinimumHeight() >= settingsDialog.dp(44)) {
                linearLayout.setBackground(settingsDialog.roundedDrawable(COLOR_SURFACE_ROW, COLOR_BORDER, 14.0f));
                view.setPadding(settingsDialog.dp(10), settingsDialog.dp(8), settingsDialog.dp(10), settingsDialog.dp(8));
            }
        } else if (view instanceof Button) {
            settingsDialog.styleButton((Button) view, COLOR_SURFACE_CARD, COLOR_BORDER, COLOR_TEXT_PRIMARY);
        } else if (view instanceof EditText) {
            EditText editText = (EditText) view;
            editText.setTextColor(COLOR_TEXT_PRIMARY);
            editText.setHintTextColor(COLOR_TEXT_SECONDARY);
            editText.setBackground(settingsDialog.roundedDrawable(COLOR_INPUT_BG, COLOR_BORDER, 12.0f));
            view.setPadding(settingsDialog.dp(14), settingsDialog.dp(12), settingsDialog.dp(14), settingsDialog.dp(12));
        } else if (view instanceof SwitchCompat) {
            SwitchCompat switchCompat = (SwitchCompat) view;
            switchCompat.setTextColor(COLOR_TEXT_PRIMARY);
            switchCompat.setThumbTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[0]}, new int[]{COLOR_ACCENT, Color.parseColor("#888888")}));
            switchCompat.setTrackTintList(new ColorStateList(new int[][]{new int[]{android.R.attr.state_checked}, new int[0]}, new int[]{Color.parseColor("#44639CFF"), Color.parseColor("#44888888")}));
        } else if (view instanceof SeekBar) {
            SeekBar seekBar = (SeekBar) view;
            int i = COLOR_ACCENT;
            seekBar.setProgressTintList(ColorStateList.valueOf(i));
            seekBar.setThumbTintList(ColorStateList.valueOf(i));
        }
        if (view instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) view;
            int childCount = viewGroup.getChildCount();
            for (int i2 = 0; i2 < childCount; i2++) {
                View childAt = viewGroup.getChildAt(i2);
                Intrinsics.checkNotNullExpressionValue(childAt, "getChildAt(...)");
                applyModernStyling$visit(settingsDialog, childAt);
            }
        }
    }

    private final void styleNavButton(Button button, boolean active) {
        if (active) {
            styleButton(button, COLOR_PRIMARY_BUTTON, COLOR_ACCENT_STROKE, COLOR_TEXT_PRIMARY);
        } else {
            styleButton(button, COLOR_INPUT_BG, COLOR_BORDER, COLOR_TEXT_SECONDARY);
        }
    }

    private final void styleButton(Button button, int fillColor, int strokeColor, int textColor) {
        if (button == null) {
            return;
        }
        button.setBackground(roundedDrawable(fillColor, strokeColor, 12.0f));
        button.setTextColor(textColor);
        button.setTypeface(Typeface.create("sans-serif-medium", 0));
        button.setPadding(dp(14), dp(10), dp(14), dp(10));
        button.setStateListAnimator(null);
    }

    static /* synthetic */ GradientDrawable roundedDrawable$default(SettingsDialog settingsDialog, int i, int i2, float f, int i3, Object obj) {
        if ((i3 & 4) != 0) {
            f = 12.0f;
        }
        return settingsDialog.roundedDrawable(i, i2, f);
    }

    private final GradientDrawable roundedDrawable(int fillColor, int strokeColor, float radiusDp) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setCornerRadius(dp((int) radiusDp));
        gradientDrawable.setColor(fillColor);
        gradientDrawable.setStroke(dp(1), strokeColor);
        return gradientDrawable;
    }

    private final int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private final void applyFullscreen() {
        Window window;
        Dialog dialog = getDialog();
        if (dialog == null || (window = dialog.getWindow()) == null) {
            return;
        }
        window.getDecorView().setSystemUiVisibility(5894);
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        applyFullscreen();
    }

    private final void bindFrameoSandbox(View view, final Context ctx) {
        final TextView textView = (TextView) view.findViewById(R.id.label_frameo_status);
        if (textView == null) {
            return;
        }
        final TextView textView2 = (TextView) view.findViewById(R.id.label_frameo_photos);
        Button button = (Button) view.findViewById(R.id.btn_frameo_enable);
        Button button2 = (Button) view.findViewById(R.id.btn_frameo_disable);
        Button button3 = (Button) view.findViewById(R.id.btn_frameo_open);
        Button button4 = (Button) view.findViewById(R.id.btn_frameo_sync);
        Spinner spinner = (Spinner) view.findViewById(R.id.spinner_frameo_schedule);
        bindFrameoSandbox$updateStatus$51(this, ctx, textView, textView2);
        if (button != null) {
            button.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda23
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindFrameoSandbox$lambda$52(ctx, this, textView, textView2, view2);
                }
            });
        }
        if (button2 != null) {
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda24
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindFrameoSandbox$lambda$53(this.f$0, ctx, textView, textView2, view2);
                }
            });
        }
        if (button3 != null) {
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda25
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindFrameoSandbox$lambda$54(this.f$0, ctx, textView, textView2, view2);
                }
            });
        }
        if (button4 != null) {
            button4.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda26
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindFrameoSandbox$lambda$55(this.f$0, ctx, view2);
                }
            });
        }
        String[] strArr = {"Disabled", "Every 1 hour", "Every 3 hours", "Every 6 hours", "Every 12 hours"};
        final int[] iArr = {0, 1, 3, 6, 12};
        if (spinner != null) {
            spinner.setAdapter((SpinnerAdapter) new ArrayAdapter(ctx, android.R.layout.simple_spinner_dropdown_item, strArr));
        }
        int iCoerceAtLeast = RangesKt.coerceAtLeast(ArraysKt.indexOf(iArr, ctx.getSharedPreferences("frameo_sandbox", 0).getInt("schedule_hours", 0)), 0);
        if (spinner != null) {
            spinner.setSelection(iCoerceAtLeast);
        }
        if (spinner == null) {
            return;
        }
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.weatherstartv.SettingsDialog.bindFrameoSandbox.5
            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onNothingSelected(AdapterView<?> parent) {
            }

            @Override // android.widget.AdapterView.OnItemSelectedListener
            public void onItemSelected(AdapterView<?> parent, View v, int pos, long id) {
                int i = iArr[pos];
                ctx.getSharedPreferences("frameo_sandbox", 0).edit().putInt("schedule_hours", i).apply();
                FrameoSandboxReceiver.INSTANCE.scheduleChecks(ctx, i);
            }
        });
    }

    /* JADX WARN: Code duplicated, block: B:14:0x0031  */
    private static final void bindFrameoSandbox$updateStatus$51(SettingsDialog settingsDialog, Context context, TextView textView, TextView textView2) {
        boolean z;
        String str;
        int color;
        FragmentActivity activity = settingsDialog.getActivity();
        MainActivity mainActivity = activity instanceof MainActivity ? (MainActivity) activity : null;
        try {
            int i = 0;
            PackageInfo packageInfo = context.getPackageManager().getPackageInfo("net.frameo.frame", 0);
            ApplicationInfo applicationInfo = packageInfo.applicationInfo;
            boolean z2 = applicationInfo != null ? applicationInfo.enabled : false;
            if (mainActivity != null) {
                z = true;
                if (!mainActivity.isFrameoSandboxActive()) {
                    z = false;
                }
            } else {
                z = false;
            }
            if (z) {
                str = "Status: Active framed session — v" + packageInfo.versionName;
            } else if (z2) {
                str = "Status: Enabled for intake — v" + packageInfo.versionName;
            } else {
                str = "Status: Disabled — v" + packageInfo.versionName;
            }
            textView.setText(str);
            if (z || z2) {
                color = Color.parseColor("#66BB6A");
            } else {
                color = Color.parseColor("#FF5252");
            }
            textView.setTextColor(color);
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
            if (textView2 == null) {
                return;
            }
            textView2.setText("Frameo photos: " + i);
        } catch (Exception unused) {
            textView.setText("Status: Not installed");
            textView.setTextColor(Color.parseColor("#FF5252"));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindFrameoSandbox$lambda$52(Context ctx, SettingsDialog this$0, TextView statusLabel, TextView textView, View view) {
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(statusLabel, "$statusLabel");
        try {
            Runtime.getRuntime().exec(new String[]{"su", "-c", "pm enable net.frameo.frame"}).waitFor();
            bindFrameoSandbox$updateStatus$51(this$0, ctx, statusLabel, textView);
            Toast.makeText(ctx, "Frameo enabled in sandbox", 0).show();
        } catch (Exception unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindFrameoSandbox$lambda$53(SettingsDialog this$0, Context ctx, TextView statusLabel, TextView textView, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intrinsics.checkNotNullParameter(statusLabel, "$statusLabel");
        try {
            FragmentActivity activity = this$0.getActivity();
            MainActivity mainActivity = activity instanceof MainActivity ? (MainActivity) activity : null;
            if (mainActivity != null) {
                mainActivity.endFrameoSandboxSession(true);
            }
            Runtime.getRuntime().exec(new String[]{"su", "-c", "pm disable net.frameo.frame"}).waitFor();
            bindFrameoSandbox$updateStatus$51(this$0, ctx, statusLabel, textView);
            Toast.makeText(ctx, "Frameo disabled", 0).show();
        } catch (Exception unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindFrameoSandbox$lambda$54(SettingsDialog this$0, Context ctx, TextView statusLabel, TextView textView, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intrinsics.checkNotNullParameter(statusLabel, "$statusLabel");
        FragmentActivity activity = this$0.getActivity();
        MainActivity mainActivity = activity instanceof MainActivity ? (MainActivity) activity : null;
        String strLaunchFrameoSandbox = mainActivity != null ? mainActivity.launchFrameoSandbox(5) : null;
        if (strLaunchFrameoSandbox != null) {
            Toast.makeText(ctx, "Failed: " + strLaunchFrameoSandbox, 0).show();
        } else {
            bindFrameoSandbox$updateStatus$51(this$0, ctx, statusLabel, textView);
            this$0.dismiss();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindFrameoSandbox$lambda$55(SettingsDialog this$0, Context ctx, View view) {
        FrameoPhotoWatcher frameoWatcher;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        FragmentActivity fragmentActivityRequireActivity = this$0.requireActivity();
        MainActivity mainActivity = fragmentActivityRequireActivity instanceof MainActivity ? (MainActivity) fragmentActivityRequireActivity : null;
        if (mainActivity != null && (frameoWatcher = mainActivity.getFrameoWatcher()) != null) {
            frameoWatcher.syncExisting();
        }
        Toast.makeText(ctx, "Syncing Frameo photos...", 0).show();
    }

    private final void bindUploadReceiptBanner(View view, final Context ctx) {
        final View viewFindViewById = view.findViewById(R.id.settings_upload_alert);
        if (viewFindViewById == null) {
            return;
        }
        final TextView textView = (TextView) view.findViewById(R.id.settings_upload_alert_title);
        final TextView textView2 = (TextView) view.findViewById(R.id.settings_upload_alert_summary);
        final TextView textView3 = (TextView) view.findViewById(R.id.settings_upload_alert_details);
        Button button = (Button) view.findViewById(R.id.settings_upload_alert_open_photos);
        Button button2 = (Button) view.findViewById(R.id.settings_upload_alert_dismiss);
        final Button button3 = (Button) view.findViewById(R.id.btn_nav_photos);
        if (button != null) {
            button.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda39
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindUploadReceiptBanner$lambda$56(button3, view2);
                }
            });
        }
        if (button2 != null) {
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.SettingsDialog$$ExternalSyntheticLambda40
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    SettingsDialog.bindUploadReceiptBanner$lambda$57(ctx, viewFindViewById, textView, textView2, textView3, view2);
                }
            });
        }
        bindUploadReceiptBanner$refresh(ctx, viewFindViewById, textView, textView2, textView3);
    }

    private static final void bindUploadReceiptBanner$refresh(Context context, View view, TextView textView, TextView textView2, TextView textView3) {
        UploadReceiptStore.Receipt settingsAlertReceipt = UploadReceiptStore.INSTANCE.getSettingsAlertReceipt(context);
        if (settingsAlertReceipt == null) {
            view.setVisibility(8);
            return;
        }
        view.setVisibility(0);
        if (textView != null) {
            textView.setText(settingsAlertReceipt.getItemCount() == 1 ? "Recent photo delivery" : "Recent photo deliveries");
        }
        if (textView2 != null) {
            textView2.setText(UploadReceiptStore.INSTANCE.summaryLine(settingsAlertReceipt));
        }
        if (textView3 == null) {
            return;
        }
        textView3.setText(UploadReceiptStore.INSTANCE.detailLine(settingsAlertReceipt) + '\n' + UploadReceiptStore.INSTANCE.capacityLine(settingsAlertReceipt));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindUploadReceiptBanner$lambda$56(Button button, View view) {
        if (button != null) {
            button.performClick();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void bindUploadReceiptBanner$lambda$57(Context ctx, View banner, TextView textView, TextView textView2, TextView textView3, View view) {
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intrinsics.checkNotNullParameter(banner, "$banner");
        UploadReceiptStore.INSTANCE.dismiss(ctx);
        bindUploadReceiptBanner$refresh(ctx, banner, textView, textView2, textView3);
    }
}
