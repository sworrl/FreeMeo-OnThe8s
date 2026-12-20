package com.weatherstartv;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.util.Log;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Metadata;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LauncherHelper.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u00006\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\"\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0011\n\u0002\b\u0003\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fJ!\u0010\r\u001a\u00020\u000e2\u0012\u0010\u000f\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00040\u0010\"\u00020\u0004H\u0002¢\u0006\u0002\u0010\u0011J\u000e\u0010\u0012\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00040\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/weatherstartv/LauncherHelper;", "", "()V", "KEY_ASSERTED", "", "PREFS", "STOCK_LAUNCHERS", "", "TAG", "assertAsDefaultLauncher", "", "context", "Landroid/content/Context;", "execRoot", "", "args", "", "([Ljava/lang/String;)Z", "releaseDefaultLauncher", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LauncherHelper {
    private static final String KEY_ASSERTED = "launcher_asserted";
    private static final String PREFS = "launcher_helper";
    private static final String TAG = "LauncherHelper";
    public static final LauncherHelper INSTANCE = new LauncherHelper();
    private static final Set<String> STOCK_LAUNCHERS = SetsKt.setOf((Object[]) new String[]{"com.android.launcher3", "net.frameo.frame"});

    private LauncherHelper() {
    }

    public final void assertAsDefaultLauncher(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        execRoot("pm set-home-activity " + context.getPackageName() + "/com.weatherstartv.MainActivity");
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        if (sharedPreferences.getBoolean(KEY_ASSERTED, false)) {
            return;
        }
        try {
            PackageManager packageManager = context.getPackageManager();
            Intent intent = new Intent("android.intent.action.MAIN");
            intent.addCategory("android.intent.category.HOME");
            List<ResolveInfo> listQueryIntentActivities = packageManager.queryIntentActivities(intent, 65536);
            Intrinsics.checkNotNullExpressionValue(listQueryIntentActivities, "queryIntentActivities(...)");
            List<ResolveInfo> list = listQueryIntentActivities;
            ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(list, 10));
            Iterator<T> it = list.iterator();
            while (it.hasNext()) {
                arrayList.add(((ResolveInfo) it.next()).activityInfo.packageName);
            }
            Set set = CollectionsKt.toSet(arrayList);
            Log.d(TAG, "Found launchers: " + set);
            Set<String> set2 = STOCK_LAUNCHERS;
            Set setMinus = SetsKt.minus(SetsKt.minus(set, (Iterable) set2), (Iterable) SetsKt.setOf(context.getPackageName()));
            if (!setMinus.isEmpty()) {
                Log.d(TAG, "Third-party launcher(s) found: " + setMinus + " — not asserting");
                return;
            }
            int i = 0;
            for (String str : set2) {
                if (set.contains(str) && execRoot("pm", "disable", str)) {
                    Log.i(TAG, "Disabled stock launcher: " + str);
                    i++;
                }
            }
            if (i > 0) {
                Log.i(TAG, "Asserted as default launcher (disabled " + i + " stock launchers)");
                sharedPreferences.edit().putBoolean(KEY_ASSERTED, true).apply();
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to assert as launcher: " + e.getMessage());
        }
    }

    public final void releaseDefaultLauncher(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        Iterator<String> it = STOCK_LAUNCHERS.iterator();
        while (it.hasNext()) {
            execRoot("pm", "enable", it.next());
        }
        context.getSharedPreferences(PREFS, 0).edit().remove(KEY_ASSERTED).apply();
        Log.i(TAG, "Released launcher assertion — stock launchers re-enabled");
    }

    private final boolean execRoot(String... args) {
        try {
            return Runtime.getRuntime().exec(new String[]{"su", "-c", ArraysKt.joinToString$default(args, " ", (CharSequence) null, (CharSequence) null, 0, (CharSequence) null, (Function1) null, 62, (Object) null)}).waitFor() == 0;
        } catch (Exception e) {
            Log.w(TAG, "Root exec failed: " + e.getMessage());
            return false;
        }
    }
}
