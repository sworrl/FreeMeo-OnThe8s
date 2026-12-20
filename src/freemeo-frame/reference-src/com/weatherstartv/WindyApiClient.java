package com.weatherstartv;

import android.content.Context;
import android.util.Log;
import com.google.common.net.HttpHeaders;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import java.util.Arrays;
import java.util.Collection;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import kotlin.text.Typography;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: WindyApiClient.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001e\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u000eJ \u0010\u0010\u001a\u00020\n2\u0006\u0010\u0011\u001a\u00020\u00062\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u000eH\u0002J\u001f\u0010\u0012\u001a\u0004\u0018\u00010\u000e2\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0011\u001a\u00020\u0006H\u0002¢\u0006\u0002\u0010\u0015J\u0006\u0010\u0016\u001a\u00020\u0017J\u0010\u0010\u0018\u001a\u00020\u00172\u0006\u0010\u0013\u001a\u00020\u0014H\u0002J\u001a\u0010\u0019\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u001a\u001a\u00020\u00142\u0006\u0010\u0011\u001a\u00020\u0006H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001b"}, d2 = {"Lcom/weatherstartv/WindyApiClient;", "", "()V", "FETCH_TTL_MS", "", "POINT_URL", "", "TAG", "lastPointFetchMs", "fetch", "", "context", "Landroid/content/Context;", LocationBridge.KEY_LAT, "", LocationBridge.KEY_LON, "fetchPointForecast", "key", "firstSample", "json", "Lorg/json/JSONObject;", "(Lorg/json/JSONObject;Ljava/lang/String;)Ljava/lang/Double;", "invalidate", "", "parsePointAndMerge", "post", "body", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WindyApiClient {
    private static final long FETCH_TTL_MS = 1800000;
    public static final WindyApiClient INSTANCE = new WindyApiClient();
    private static final String POINT_URL = "https://api.windy.com/api/point-forecast/v2";
    private static final String TAG = "WindyApi";
    private static volatile long lastPointFetchMs;

    public final void invalidate() {
        lastPointFetchMs = 0L;
    }

    private WindyApiClient() {
    }

    public final boolean fetch(Context context, double lat, double lon) {
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0).getString("windy_api_enabled", "true");
        if (string == null) {
            string = "true";
        }
        if (!Intrinsics.areEqual(string, "true")) {
            return false;
        }
        String secure = SecurePrefs.INSTANCE.getSecure(context, "windy_point_key");
        if (secure == null) {
            secure = "";
        }
        String str = secure;
        if (StringsKt.isBlank(str)) {
            return false;
        }
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (jCurrentTimeMillis - lastPointFetchMs < FETCH_TTL_MS || !fetchPointForecast(str, lat, lon)) {
            return false;
        }
        lastPointFetchMs = jCurrentTimeMillis;
        return true;
    }

    private final boolean fetchPointForecast(String key, double lat, double lon) throws JSONException, IOException {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put(LocationBridge.KEY_LAT, lat);
        jSONObject.put(LocationBridge.KEY_LON, lon);
        jSONObject.put("model", "gfs");
        jSONObject.put("parameters", new JSONArray((Collection) CollectionsKt.listOf((Object[]) new String[]{"temp", "wind", "windGust", "rh", "pressure", "dewpoint", "lclouds", "mclouds", "hclouds", "ptype"})));
        jSONObject.put("levels", new JSONArray((Collection) CollectionsKt.listOf("surface")));
        jSONObject.put("key", key);
        JSONObject jSONObjectPost = post(jSONObject, key);
        if (jSONObjectPost == null) {
            return false;
        }
        parsePointAndMerge(jSONObjectPost);
        return true;
    }

    private final JSONObject post(JSONObject body, String key) throws IOException {
        String text;
        URLConnection uRLConnectionOpenConnection = new URL(POINT_URL).openConnection();
        Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
        HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
        try {
            try {
                httpURLConnection.setRequestMethod("POST");
                httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json");
                httpURLConnection.setRequestProperty("x-windy-api-key", key);
                httpURLConnection.setConnectTimeout(8000);
                httpURLConnection.setReadTimeout(12000);
                httpURLConnection.setDoOutput(true);
                OutputStream outputStream = httpURLConnection.getOutputStream();
                try {
                    String string = body.toString();
                    Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                    byte[] bytes = string.getBytes(Charsets.UTF_8);
                    Intrinsics.checkNotNullExpressionValue(bytes, "getBytes(...)");
                    outputStream.write(bytes);
                    Unit unit = Unit.INSTANCE;
                    CloseableKt.closeFinally(outputStream, null);
                    int responseCode = httpURLConnection.getResponseCode();
                    if (200 > responseCode || responseCode >= 300) {
                        try {
                            InputStream errorStream = httpURLConnection.getErrorStream();
                            if (errorStream == null) {
                                errorStream = httpURLConnection.getInputStream();
                            }
                            Intrinsics.checkNotNull(errorStream);
                            Reader inputStreamReader = new InputStreamReader(errorStream, Charsets.UTF_8);
                            BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
                            try {
                                text = TextStreamsKt.readText(bufferedReader);
                                CloseableKt.closeFinally(bufferedReader, null);
                            } catch (Throwable th) {
                                try {
                                    throw th;
                                } catch (Throwable th2) {
                                    CloseableKt.closeFinally(bufferedReader, th);
                                    throw th2;
                                }
                            }
                        } catch (Exception unused) {
                            text = "";
                        }
                        Log.w(TAG, "HTTP " + responseCode + " (" + body.optString("model") + "): " + StringsKt.take(text, 300));
                        httpURLConnection.disconnect();
                        return null;
                    }
                    InputStream inputStream = httpURLConnection.getInputStream();
                    Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                    Reader inputStreamReader2 = new InputStreamReader(inputStream, Charsets.UTF_8);
                    BufferedReader bufferedReader2 = inputStreamReader2 instanceof BufferedReader ? (BufferedReader) inputStreamReader2 : new BufferedReader(inputStreamReader2, 8192);
                    try {
                        String text2 = TextStreamsKt.readText(bufferedReader2);
                        CloseableKt.closeFinally(bufferedReader2, null);
                        JSONObject jSONObject = new JSONObject(text2);
                        httpURLConnection.disconnect();
                        return jSONObject;
                    } catch (Throwable th3) {
                        try {
                            throw th3;
                        } catch (Throwable th4) {
                            CloseableKt.closeFinally(bufferedReader2, th3);
                            throw th4;
                        }
                    }
                } catch (Throwable th5) {
                    try {
                        throw th5;
                    } catch (Throwable th6) {
                        CloseableKt.closeFinally(outputStream, th5);
                        throw th6;
                    }
                }
            } catch (Exception e) {
                Log.w(TAG, "Fetch error: " + e.getMessage());
                httpURLConnection.disconnect();
                return null;
            }
        } catch (Throwable th7) {
            httpURLConnection.disconnect();
            throw th7;
        }
    }

    private final Double firstSample(JSONObject json, String key) {
        JSONArray jSONArrayOptJSONArray = json.optJSONArray(key);
        if (jSONArrayOptJSONArray == null || jSONArrayOptJSONArray.length() <= 0) {
            return null;
        }
        Double dValueOf = Double.valueOf(jSONArrayOptJSONArray.optDouble(0, Double.NaN));
        if (!Double.isNaN(dValueOf.doubleValue())) {
            return dValueOf;
        }
        return null;
    }

    private final void parsePointAndMerge(JSONObject json) {
        Double dFirstSample = firstSample(json, "gust-surface");
        if (dFirstSample != null) {
            double dDoubleValue = dFirstSample.doubleValue();
            WeatherDataCache.INSTANCE.setWindGust(Math.round(dDoubleValue * 2.237d) + " mph");
        }
        Double dFirstSample2 = firstSample(json, "pressure-surface");
        if (dFirstSample2 != null) {
            double dDoubleValue2 = dFirstSample2.doubleValue();
            WeatherDataCache weatherDataCache = WeatherDataCache.INSTANCE;
            StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
            String str = String.format("%.2f inHg", Arrays.copyOf(new Object[]{Double.valueOf(dDoubleValue2 / 3386.39d)}, 1));
            Intrinsics.checkNotNullExpressionValue(str, "format(...)");
            weatherDataCache.setPressure(str);
        }
        Double dFirstSample3 = firstSample(json, "dewpoint-surface");
        if (dFirstSample3 != null) {
            double dDoubleValue3 = dFirstSample3.doubleValue();
            WeatherDataCache weatherDataCache2 = WeatherDataCache.INSTANCE;
            StringBuilder sb = new StringBuilder();
            sb.append(Math.round((((dDoubleValue3 - 273.15d) * 9.0d) / 5.0d) + 32.0d));
            sb.append(Typography.degree);
            weatherDataCache2.setDewPoint(sb.toString());
        }
        Double dFirstSample4 = firstSample(json, "lclouds-surface");
        double dDoubleValue4 = dFirstSample4 != null ? dFirstSample4.doubleValue() : 0.0d;
        Double dFirstSample5 = firstSample(json, "mclouds-surface");
        double dDoubleValue5 = dFirstSample5 != null ? dFirstSample5.doubleValue() : 0.0d;
        Double dFirstSample6 = firstSample(json, "hclouds-surface");
        double dMax = Math.max(dDoubleValue4, Math.max(dDoubleValue5, dFirstSample6 != null ? dFirstSample6.doubleValue() : 0.0d));
        if (dMax > 0.0d) {
            WeatherDataCache weatherDataCache3 = WeatherDataCache.INSTANCE;
            StringBuilder sb2 = new StringBuilder();
            sb2.append(Math.round(dMax));
            sb2.append('%');
            weatherDataCache3.setCloudCover(sb2.toString());
        }
    }
}
