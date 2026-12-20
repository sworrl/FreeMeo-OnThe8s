package com.weatherstartv;

import android.content.Context;
import android.util.Log;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import org.json.JSONObject;

/* JADX INFO: compiled from: OpenMeteoAirApiClient.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000B\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\t\u001a\u00020\u00042\u0006\u0010\n\u001a\u00020\u000bH\u0002J\u001e\u0010\f\u001a\u00020\r2\u0006\u0010\u000e\u001a\u00020\u000f2\u0006\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0011J\u0006\u0010\u0013\u001a\u00020\u0014J\u0010\u0010\u0015\u001a\u00020\u00142\u0006\u0010\u0016\u001a\u00020\u0017H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0018"}, d2 = {"Lcom/weatherstartv/OpenMeteoAirApiClient;", "", "()V", "BASE_URL", "", "FETCH_TTL_MS", "", "TAG", "lastFetchMs", "categoryFor", "aqi", "", "fetch", "", "context", "Landroid/content/Context;", LocationBridge.KEY_LAT, "", LocationBridge.KEY_LON, "invalidate", "", "parse", "json", "Lorg/json/JSONObject;", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class OpenMeteoAirApiClient {
    private static final String BASE_URL = "https://air-quality-api.open-meteo.com/v1/air-quality";
    private static final long FETCH_TTL_MS = 1800000;
    public static final OpenMeteoAirApiClient INSTANCE = new OpenMeteoAirApiClient();
    private static final String TAG = "OpenMeteoAir";
    private static volatile long lastFetchMs;

    private final String categoryFor(int aqi) {
        if (aqi <= 50) {
            return "Good";
        }
        if (aqi <= 100) {
            return "Moderate";
        }
        if (aqi <= 150) {
            return "Unhealthy for Sensitive Groups";
        }
        if (aqi <= 200) {
            return "Unhealthy";
        }
        return aqi <= 300 ? "Very Unhealthy" : "Hazardous";
    }

    public final void invalidate() {
        lastFetchMs = 0L;
    }

    private OpenMeteoAirApiClient() {
    }

    public final boolean fetch(Context context, double lat, double lon) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("openmeteo_air_enabled", "true");
        if (string == null) {
            string = "true";
        }
        if (!Intrinsics.areEqual(string, "true")) {
            return false;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - lastFetchMs < FETCH_TTL_MS) {
            return false;
        }
        StringBuilder sb = new StringBuilder("https://air-quality-api.open-meteo.com/v1/air-quality?latitude=");
        String str = String.format("%.4f", Arrays.copyOf(new Object[]{Double.valueOf(lat)}, 1));
        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        sb.append(str);
        sb.append("&longitude=");
        String str2 = String.format("%.4f", Arrays.copyOf(new Object[]{Double.valueOf(lon)}, 1));
        Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
        sb.append(str2);
        sb.append("&current=us_aqi,pm2_5,pm10,ozone,nitrogen_dioxide,sulphur_dioxide,uv_index");
        try {
            URLConnection uRLConnectionOpenConnection = new URL(sb.toString()).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setConnectTimeout(8000);
            httpURLConnection.setReadTimeout(12000);
            int responseCode = httpURLConnection.getResponseCode();
            if (200 > responseCode || responseCode >= 300) {
                Log.w(TAG, "HTTP " + responseCode);
                httpURLConnection.disconnect();
                return false;
            }
            InputStream inputStream = httpURLConnection.getInputStream();
            Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
            Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
            BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
            try {
                String text = TextStreamsKt.readText(bufferedReader);
                CloseableKt.closeFinally(bufferedReader, null);
                httpURLConnection.disconnect();
                lastFetchMs = jCurrentTimeMillis;
                parse(new JSONObject(text));
                return true;
            } catch (Throwable th) {
                try {
                    throw th;
                } catch (Throwable th2) {
                    CloseableKt.closeFinally(bufferedReader, th);
                    throw th2;
                }
            }
        } catch (Exception e) {
            Log.w(TAG, "Fetch error: " + e.getMessage());
            return false;
        }
    }

    private final void parse(JSONObject json) {
        JSONObject jSONObjectOptJSONObject = json.optJSONObject("current");
        if (jSONObjectOptJSONObject == null) {
            return;
        }
        double dOptDouble = jSONObjectOptJSONObject.optDouble("us_aqi", Double.NaN);
        if (!Double.isNaN(dOptDouble)) {
            int iRound = (int) Math.round(dOptDouble);
            WeatherDataCache.INSTANCE.setAqi(String.valueOf(iRound));
            WeatherDataCache.INSTANCE.setAqiCategory(categoryFor(iRound));
        }
        double dOptDouble2 = jSONObjectOptJSONObject.optDouble("uv_index", Double.NaN);
        if (Double.isNaN(dOptDouble2)) {
            return;
        }
        WeatherDataCache.INSTANCE.setUvIndex(String.valueOf(Math.round(dOptDouble2)));
    }
}
