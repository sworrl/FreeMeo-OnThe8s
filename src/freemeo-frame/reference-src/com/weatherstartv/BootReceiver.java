package com.weatherstartv;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.MatchResult;
import kotlin.text.Regex;

/* JADX INFO: compiled from: BootReceiver.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\u0018\u0000 \r2\u00020\u0001:\u0001\rB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u0003\u001a\u00020\u0004H\u0002J\u0018\u0010\u0005\u001a\u00020\u00042\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0016J\u0012\u0010\n\u001a\u0004\u0018\u00010\u000b2\u0006\u0010\f\u001a\u00020\u000bH\u0002¨\u0006\u000e"}, d2 = {"Lcom/weatherstartv/BootReceiver;", "Landroid/content/BroadcastReceiver;", "()V", "claimHomeSlot", "", "onReceive", "context", "Landroid/content/Context;", "intent", "Landroid/content/Intent;", "resolveActivity", "", "pkg", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class BootReceiver extends BroadcastReceiver {
    private static final String EMERGENCY_LAUNCHER = "com.frameomod.launcher/com.frameomod.launcher.LauncherActivity";
    private static final String FRAMEO_PKG = "net.frameo.frame";
    private static final String OT8_ACTIVITY = "com.onthe8s/com.weatherstartv.MainActivity";
    private static final String TAG = "BootReceiver";

    @Override // android.content.BroadcastReceiver
    public void onReceive(final Context context, Intent intent) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(intent, "intent");
        if (Intrinsics.areEqual(intent.getAction(), "android.intent.action.BOOT_COMPLETED")) {
            new Thread(new Runnable() { // from class: com.weatherstartv.BootReceiver$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    BootReceiver.onReceive$lambda$1(this.f$0, context);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onReceive$lambda$1(BootReceiver this$0, Context context) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(context, "$context");
        this$0.claimHomeSlot();
        Intent intent = new Intent(context, (Class<?>) MainActivity.class);
        intent.addFlags(268435456);
        context.startActivity(intent);
    }

    private final void claimHomeSlot() {
        String strResolveActivity = resolveActivity(FRAMEO_PKG);
        if (strResolveActivity == null) {
            Log.d(TAG, "Frameo not installed or no activity found — skipping");
            return;
        }
        Log.d(TAG, "Disabling Frameo launcher: " + strResolveActivity);
        for (String str : CollectionsKt.listOf((Object[]) new String[]{"pm disable " + strResolveActivity, "pm disable com.frameomod.launcher/com.frameomod.launcher.LauncherActivity", "pm set-home-activity com.onthe8s/com.weatherstartv.MainActivity"})) {
            try {
                Runtime.getRuntime().exec(new String[]{"su", "-c", str}).waitFor();
            } catch (Exception e) {
                Log.w(TAG, "cmd failed [" + str + "]: " + e.getMessage());
            }
        }
    }

    private final String resolveActivity(String pkg) {
        String value;
        try {
            Process processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", "pm dump " + pkg});
            InputStream inputStream = processExec.getInputStream();
            Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
            Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
            String text = TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192));
            processExec.waitFor();
            MatchResult matchResultFind$default = Regex.find$default(new Regex(pkg + "\\.[A-Za-z0-9_.]+Activity"), text, 0, 2, null);
            if (matchResultFind$default != null && (value = matchResultFind$default.getValue()) != null) {
                return pkg + '/' + value;
            }
            return null;
        } catch (Exception e) {
            Log.w(TAG, "resolveActivity(" + pkg + ") failed: " + e.getMessage());
            return null;
        }
    }
}
