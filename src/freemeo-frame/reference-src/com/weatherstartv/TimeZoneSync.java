package com.weatherstartv;

import android.content.Context;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import kotlin.Metadata;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: TimeZoneSync.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u0004J\u000e\u0010\t\u001a\u00020\u00072\u0006\u0010\n\u001a\u00020\u000bJ\u0016\u0010\f\u001a\u00020\u00072\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\b\u001a\u00020\u0004J\u000e\u0010\r\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u0004J\u0010\u0010\u000e\u001a\u00020\u00042\u0006\u0010\u000f\u001a\u00020\u0004H\u0002J\u000e\u0010\u0010\u001a\u00020\u00112\u0006\u0010\n\u001a\u00020\u000bJ\u0006\u0010\u0012\u001a\u00020\u0004R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/weatherstartv/TimeZoneSync;", "", "()V", "KEY_FOLLOW", "", "TAG", "apply", "", "zone", "followEnabled", "context", "Landroid/content/Context;", "followIfEnabled", "isValidZone", "root", "cmd", NotificationCompat.CATEGORY_STATUS, "Lorg/json/JSONObject;", "systemZone", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class TimeZoneSync {
    public static final TimeZoneSync INSTANCE = new TimeZoneSync();
    public static final String KEY_FOLLOW = "tz_follow";
    private static final String TAG = "TimeZoneSync";

    private TimeZoneSync() {
    }

    public final boolean followEnabled(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        return !Intrinsics.areEqual(context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString(KEY_FOLLOW, "1"), "0");
    }

    public final String systemZone() {
        String id = TimeZone.getDefault().getID();
        Intrinsics.checkNotNullExpressionValue(id, "getID(...)");
        return id;
    }

    public final boolean isValidZone(String zone) {
        Intrinsics.checkNotNullParameter(zone, "zone");
        String str = zone;
        return (StringsKt.isBlank(str) ^ true) && StringsKt.contains$default((CharSequence) str, '/', false, 2, (Object) null) && Intrinsics.areEqual(TimeZone.getTimeZone(zone).getID(), zone);
    }

    public final boolean followIfEnabled(Context context, String zone) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(zone, "zone");
        if (followEnabled(context) && isValidZone(zone) && !Intrinsics.areEqual(zone, systemZone())) {
            return apply(zone);
        }
        return false;
    }

    public final boolean apply(String zone) {
        Intrinsics.checkNotNullParameter(zone, "zone");
        if (!isValidZone(zone)) {
            Log.w(TAG, "Rejecting unknown zone '" + zone + '\'');
            return false;
        }
        String strSystemZone = systemZone();
        root("service call alarm 3 s16 " + zone);
        String string = StringsKt.trim((CharSequence) root("getprop persist.sys.timezone")).toString();
        if (!Intrinsics.areEqual(string, zone)) {
            root("setprop persist.sys.timezone " + zone + " && am broadcast -a android.intent.action.TIMEZONE_CHANGED --es time-zone " + zone);
            string = StringsKt.trim((CharSequence) root("getprop persist.sys.timezone")).toString();
        }
        boolean zAreEqual = Intrinsics.areEqual(string, zone);
        if (zAreEqual) {
            TimeZone.setDefault(null);
            Log.i(TAG, "Time zone " + strSystemZone + " → " + zone);
        } else {
            Log.w(TAG, "Failed to set time zone " + zone + " (system reports '" + string + "')");
        }
        return zAreEqual;
    }

    public final JSONObject status(Context context) throws JSONException {
        Intrinsics.checkNotNullParameter(context, "context");
        String strSystemZone = systemZone();
        String timeZone = WeatherDataCache.INSTANCE.getTimeZone();
        JSONObject jSONObjectPut = new JSONObject().put("systemZone", strSystemZone).put("locationZone", timeZone).put("inSync", StringsKt.isBlank(timeZone) || Intrinsics.areEqual(timeZone, strSystemZone)).put("follow", followEnabled(context)).put("offsetMinutes", TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 60000).put("now", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss zzz", Locale.US).format(new Date()));
        Intrinsics.checkNotNullExpressionValue(jSONObjectPut, "put(...)");
        return jSONObjectPut;
    }

    private final String root(String cmd) {
        try {
            Process processExec = Runtime.getRuntime().exec(new String[]{"su", "-c", cmd});
            InputStream inputStream = processExec.getInputStream();
            Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
            Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
            String text = TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192));
            processExec.waitFor();
            return text;
        } catch (Exception e) {
            Log.w(TAG, "root '" + cmd + "': " + e.getMessage());
            return "";
        }
    }
}
