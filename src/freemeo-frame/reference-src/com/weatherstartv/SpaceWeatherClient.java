package com.weatherstartv;

import android.util.Log;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import kotlin.Metadata;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import org.json.JSONArray;

/* JADX INFO: compiled from: SpaceWeatherClient.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0006\n\u0002\b\u0002\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u0010\u0010\u000b\u001a\u00020\t2\u0006\u0010\f\u001a\u00020\rH\u0002J\u0006\u0010\u000e\u001a\u00020\tR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u000f"}, d2 = {"Lcom/weatherstartv/SpaceWeatherClient;", "", "()V", "FETCH_TTL_MS", "", "NOAA_SWPC_URL", "", "TAG", "cachedData", "Lcom/weatherstartv/SpaceWeatherData;", "lastFetchMs", "classifyKp", "kp", "", "fetch", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SpaceWeatherClient {
    private static final long FETCH_TTL_MS = 1800000;
    private static final String NOAA_SWPC_URL = "https://services.swpc.noaa.gov/products/noaa-planetary-k-index.json";
    private static final String TAG = "SpaceWeather";
    private static volatile long lastFetchMs;
    public static final SpaceWeatherClient INSTANCE = new SpaceWeatherClient();
    private static volatile SpaceWeatherData cachedData = new SpaceWeatherData(2.0d, "G0 (Quiet)", false, 350.0d, "Normal");

    private SpaceWeatherClient() {
    }

    public final SpaceWeatherData fetch() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - lastFetchMs < FETCH_TTL_MS) {
            return cachedData;
        }
        try {
            URLConnection uRLConnectionOpenConnection = new URL(NOAA_SWPC_URL).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setConnectTimeout(8000);
            httpURLConnection.setReadTimeout(10000);
            int responseCode = httpURLConnection.getResponseCode();
            if (200 <= responseCode && responseCode < 300) {
                InputStream inputStream = httpURLConnection.getInputStream();
                Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
                BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
                try {
                    String text = TextStreamsKt.readText(bufferedReader);
                    CloseableKt.closeFinally(bufferedReader, null);
                    httpURLConnection.disconnect();
                    JSONArray jSONArray = new JSONArray(text);
                    if (jSONArray.length() > 0) {
                        cachedData = classifyKp(jSONArray.getJSONObject(jSONArray.length() - 1).optDouble("Kp", 2.0d));
                        lastFetchMs = jCurrentTimeMillis;
                    }
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(bufferedReader, th);
                        throw th2;
                    }
                }
            } else {
                httpURLConnection.disconnect();
            }
        } catch (Exception e) {
            Log.w(TAG, "Failed to fetch NOAA SWPC Kp-index: " + e.getMessage());
        }
        return cachedData;
    }

    private final SpaceWeatherData classifyKp(double kp) {
        String str;
        String str2;
        if (kp >= 9.0d) {
            str = "G5 (Extreme)";
        } else if (kp >= 8.0d) {
            str = "G4 (Severe)";
        } else if (kp >= 7.0d) {
            str = "G3 (Strong)";
        } else if (kp >= 6.0d) {
            str = "G2 (Moderate)";
        } else if (kp >= 5.0d) {
            str = "G1 (Minor)";
        } else {
            str = kp >= 4.0d ? "G0 (Unsettled)" : "G0 (Quiet)";
        }
        String str3 = str;
        if (kp >= 9.0d) {
            str2 = "X-Class";
        } else {
            str2 = kp >= 8.0d ? "M-Class" : "Normal";
        }
        return new SpaceWeatherData(Math.round(kp * 10.0d) / 10.0d, str3, kp >= 4.5d, Math.round(((kp * 45.0d) + 350.0d) * 10.0d) / 10.0d, str2);
    }
}
