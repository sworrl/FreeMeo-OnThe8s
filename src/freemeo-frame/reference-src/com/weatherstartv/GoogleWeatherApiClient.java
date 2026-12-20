package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.google.android.gms.common.internal.ImagesContract;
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
import java.net.URLEncoder;
import java.util.Collection;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import kotlin.text.Typography;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: GoogleWeatherApiClient.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\t\n\u0002\b\t\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001e\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0014J \u0010\u0016\u001a\u00020\u00102\u0006\u0010\u0017\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0014H\u0002J \u0010\u0018\u001a\u00020\u00102\u0006\u0010\u0017\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0014H\u0002J \u0010\u0019\u001a\u00020\u00102\u0006\u0010\u0017\u001a\u00020\u00042\u0006\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u0014H\u0002J\u0012\u0010\u001a\u001a\u0004\u0018\u00010\u001b2\u0006\u0010\u001c\u001a\u00020\u0004H\u0002J\u0006\u0010\u001d\u001a\u00020\u001eJ\u001a\u0010\u001f\u001a\u0004\u0018\u00010\u001b2\u0006\u0010\u001c\u001a\u00020\u00042\u0006\u0010 \u001a\u00020\u001bH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0006X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006!"}, d2 = {"Lcom/weatherstartv/GoogleWeatherApiClient;", "", "()V", "AIR_QUALITY_URL", "", "AQI_TTL_MS", "", "POLLEN_TTL_MS", "POLLEN_URL", "TAG", "WEATHER_TTL_MS", "WEATHER_URL", "lastAqiFetchMs", "lastPollenFetchMs", "lastWeatherFetchMs", "fetch", "", "context", "Landroid/content/Context;", LocationBridge.KEY_LAT, "", LocationBridge.KEY_LON, "fetchAirQuality", "key", "fetchCurrentWeather", "fetchPollen", "get", "Lorg/json/JSONObject;", ImagesContract.URL, "invalidate", "", "post", "body", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GoogleWeatherApiClient {
    private static final String AIR_QUALITY_URL = "https://airquality.googleapis.com/v1/currentConditions:lookup";
    private static final long AQI_TTL_MS = 3600000;
    public static final GoogleWeatherApiClient INSTANCE = new GoogleWeatherApiClient();
    private static final long POLLEN_TTL_MS = 43200000;
    private static final String POLLEN_URL = "https://pollen.googleapis.com/v1/forecast:lookup";
    private static final String TAG = "GoogleWeather";
    private static final long WEATHER_TTL_MS = 900000;
    private static final String WEATHER_URL = "https://weather.googleapis.com/v1/currentConditions:lookup";
    private static long lastAqiFetchMs;
    private static long lastPollenFetchMs;
    private static long lastWeatherFetchMs;

    public final void invalidate() {
        lastWeatherFetchMs = 0L;
        lastAqiFetchMs = 0L;
        lastPollenFetchMs = 0L;
    }

    private GoogleWeatherApiClient() {
    }

    public final boolean fetch(Context context, double lat, double lon) {
        Intrinsics.checkNotNullParameter(context, "context");
        boolean z = false;
        SharedPreferences sharedPreferences = context.getSharedPreferences(LocationBridge.PREFS_CUSTOM, 0);
        String string = sharedPreferences.getString("google_api_enabled", "false");
        if (string == null) {
            string = "false";
        }
        if (!Intrinsics.areEqual(string, "true")) {
            return false;
        }
        String secure = SecurePrefs.INSTANCE.getSecure(context, "google_api_key");
        if (secure == null) {
            secure = "";
        }
        String string2 = StringsKt.trim((CharSequence) secure).toString();
        if (StringsKt.isBlank(string2)) {
            return false;
        }
        String string3 = sharedPreferences.getString("google_aqi_enabled", "false");
        if (string3 == null) {
            string3 = "false";
        }
        boolean zAreEqual = Intrinsics.areEqual(string3, "true");
        String string4 = sharedPreferences.getString("google_pollen_enabled", "false");
        if (string4 == null) {
            string4 = "false";
        }
        Intrinsics.areEqual(string4, "true");
        String string5 = sharedPreferences.getString("google_weather_enabled", "false");
        boolean zAreEqual2 = Intrinsics.areEqual(string5 != null ? string5 : "false", "true");
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (zAreEqual && jCurrentTimeMillis - lastAqiFetchMs >= AQI_TTL_MS) {
            try {
                if (fetchAirQuality(string2, lat, lon)) {
                    lastAqiFetchMs = jCurrentTimeMillis;
                    z = true;
                }
            } catch (Exception e) {
                Log.w(TAG, "AQ: " + e.getMessage());
            }
        }
        if (zAreEqual2 && jCurrentTimeMillis - lastWeatherFetchMs >= WEATHER_TTL_MS) {
            try {
                if (fetchCurrentWeather(string2, lat, lon)) {
                    lastWeatherFetchMs = jCurrentTimeMillis;
                    return true;
                }
            } catch (Exception unused) {
            }
        }
        return z;
    }

    private final boolean fetchAirQuality(String key, double lat, double lon) throws JSONException, IOException {
        JSONArray jSONArrayOptJSONArray;
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("location", new JSONObject().put("latitude", lat).put("longitude", lon));
        jSONObject.put("extraComputations", new JSONArray((Collection) CollectionsKt.listOf((Object[]) new String[]{"LOCAL_AQI", "DOMINANT_POLLUTANT_CONCENTRATION", "POLLUTANT_CONCENTRATION"})));
        JSONObject jSONObjectPost = post("https://airquality.googleapis.com/v1/currentConditions:lookup?key=" + URLEncoder.encode(key, "UTF-8"), jSONObject);
        if (jSONObjectPost == null || (jSONArrayOptJSONArray = jSONObjectPost.optJSONArray("indexes")) == null) {
            return false;
        }
        int length = jSONArrayOptJSONArray.length();
        for (int i = 0; i < length; i++) {
            JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i);
            String strOptString = jSONObject2.optString("code");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            if (!StringsKt.contains((CharSequence) strOptString, (CharSequence) "usa", true)) {
                String strOptString2 = jSONObject2.optString("displayName", "");
                Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
                if (!StringsKt.contains((CharSequence) strOptString2, (CharSequence) "US", true)) {
                }
            }
            WeatherDataCache.INSTANCE.setAqi(String.valueOf(jSONObject2.optInt("aqi")));
            WeatherDataCache weatherDataCache = WeatherDataCache.INSTANCE;
            String strOptString3 = jSONObject2.optString("category", "");
            Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
            weatherDataCache.setAqiCategory(strOptString3);
            return true;
        }
        if (jSONArrayOptJSONArray.length() <= 0) {
            return false;
        }
        JSONObject jSONObject3 = jSONArrayOptJSONArray.getJSONObject(0);
        WeatherDataCache.INSTANCE.setAqi(String.valueOf(jSONObject3.optInt("aqi")));
        WeatherDataCache weatherDataCache2 = WeatherDataCache.INSTANCE;
        String strOptString4 = jSONObject3.optString("category", "");
        Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
        weatherDataCache2.setAqiCategory(strOptString4);
        return true;
    }

    private final boolean fetchPollen(String key, double lat, double lon) throws JSONException, IOException {
        JSONArray jSONArrayOptJSONArray;
        JSONArray jSONArrayOptJSONArray2;
        JSONObject jSONObject = get("https://pollen.googleapis.com/v1/forecast:lookup?key=" + URLEncoder.encode(key, "UTF-8") + "&location.longitude=" + lon + "&location.latitude=" + lat + "&days=1");
        if (jSONObject == null || (jSONArrayOptJSONArray = jSONObject.optJSONArray("dailyInfo")) == null || jSONArrayOptJSONArray.length() == 0 || (jSONArrayOptJSONArray2 = jSONArrayOptJSONArray.getJSONObject(0).optJSONArray("pollenTypeInfo")) == null) {
            return false;
        }
        int length = jSONArrayOptJSONArray2.length();
        for (int i = 0; i < length; i++) {
            JSONObject jSONObject2 = jSONArrayOptJSONArray2.getJSONObject(i);
            String strOptString = jSONObject2.optString("code");
            JSONObject jSONObjectOptJSONObject = jSONObject2.optJSONObject("indexInfo");
            String strOptString2 = jSONObjectOptJSONObject != null ? jSONObjectOptJSONObject.optString("category", "") : null;
            String str = strOptString2 != null ? strOptString2 : "";
            if (strOptString != null) {
                int iHashCode = strOptString.hashCode();
                if (iHashCode != 2583454) {
                    if (iHashCode != 2660333) {
                        if (iHashCode == 68077974 && strOptString.equals("GRASS")) {
                            WeatherDataCache.INSTANCE.setPollenGrass(str);
                        }
                    } else if (strOptString.equals("WEED")) {
                        WeatherDataCache.INSTANCE.setPollenWeed(str);
                    }
                } else if (strOptString.equals("TREE")) {
                    WeatherDataCache.INSTANCE.setPollenTree(str);
                }
            }
        }
        return true;
    }

    private final boolean fetchCurrentWeather(String key, double lat, double lon) throws IOException {
        JSONObject jSONObject = get("https://weather.googleapis.com/v1/currentConditions:lookup?key=" + URLEncoder.encode(key, "UTF-8") + "&location.latitude=" + lat + "&location.longitude=" + lon);
        if (jSONObject == null) {
            return false;
        }
        JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("currentConditions");
        if (jSONObjectOptJSONObject == null) {
            return true;
        }
        JSONObject jSONObjectOptJSONObject2 = jSONObjectOptJSONObject.optJSONObject("uvIndex");
        if (jSONObjectOptJSONObject2 != null) {
            WeatherDataCache.INSTANCE.setUvIndex(String.valueOf(jSONObjectOptJSONObject2.optInt("value")));
        }
        JSONObject jSONObjectOptJSONObject3 = jSONObjectOptJSONObject.optJSONObject("feelsLikeTemperature");
        if (jSONObjectOptJSONObject3 != null) {
            double dOptDouble = jSONObjectOptJSONObject3.optDouble("degrees");
            if (!Double.isNaN(dOptDouble)) {
                WeatherDataCache weatherDataCache = WeatherDataCache.INSTANCE;
                StringBuilder sb = new StringBuilder();
                sb.append(Math.round(dOptDouble));
                sb.append(Typography.degree);
                weatherDataCache.setFeelsLike(sb.toString());
            }
        }
        JSONObject jSONObjectOptJSONObject4 = jSONObjectOptJSONObject.optJSONObject("precipitationProbability");
        if (jSONObjectOptJSONObject4 == null) {
            return true;
        }
        int iOptInt = jSONObjectOptJSONObject4.optInt("percent");
        WeatherDataCache weatherDataCache2 = WeatherDataCache.INSTANCE;
        StringBuilder sb2 = new StringBuilder();
        sb2.append(iOptInt);
        sb2.append('%');
        weatherDataCache2.setPrecipProb(sb2.toString());
        return true;
    }

    private final JSONObject post(String url, JSONObject body) throws IOException {
        URLConnection uRLConnectionOpenConnection = new URL(url).openConnection();
        Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
        HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
        try {
            try {
                httpURLConnection.setRequestMethod("POST");
                httpURLConnection.setRequestProperty(HttpHeaders.CONTENT_TYPE, "application/json");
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
                        Log.w(TAG, "POST " + url + " -> " + responseCode);
                        httpURLConnection.disconnect();
                        return null;
                    }
                    InputStream inputStream = httpURLConnection.getInputStream();
                    Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                    Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
                    BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
                    try {
                        String text = TextStreamsKt.readText(bufferedReader);
                        CloseableKt.closeFinally(bufferedReader, null);
                        JSONObject jSONObject = new JSONObject(text);
                        httpURLConnection.disconnect();
                        return jSONObject;
                    } catch (Throwable th) {
                        try {
                            throw th;
                        } catch (Throwable th2) {
                            CloseableKt.closeFinally(bufferedReader, th);
                            throw th2;
                        }
                    }
                } catch (Throwable th3) {
                    try {
                        throw th3;
                    } catch (Throwable th4) {
                        CloseableKt.closeFinally(outputStream, th3);
                        throw th4;
                    }
                }
            } catch (Throwable th5) {
                httpURLConnection.disconnect();
                throw th5;
            }
        } catch (Exception e) {
            Log.w(TAG, "POST " + url + ": " + e.getMessage());
            httpURLConnection.disconnect();
            return null;
        }
    }

    private final JSONObject get(String url) throws IOException {
        URLConnection uRLConnectionOpenConnection = new URL(url).openConnection();
        Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
        HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
        try {
            try {
                httpURLConnection.setConnectTimeout(8000);
                httpURLConnection.setReadTimeout(12000);
                int responseCode = httpURLConnection.getResponseCode();
                if (200 > responseCode || responseCode >= 300) {
                    Log.w(TAG, "GET " + ((String) StringsKt.split$default((CharSequence) url, new String[]{"?"}, false, 0, 6, (Object) null).get(0)) + " -> " + responseCode);
                    httpURLConnection.disconnect();
                    return null;
                }
                InputStream inputStream = httpURLConnection.getInputStream();
                Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
                BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192);
                try {
                    String text = TextStreamsKt.readText(bufferedReader);
                    CloseableKt.closeFinally(bufferedReader, null);
                    JSONObject jSONObject = new JSONObject(text);
                    httpURLConnection.disconnect();
                    return jSONObject;
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(bufferedReader, th);
                        throw th2;
                    }
                }
            } catch (Throwable th3) {
                httpURLConnection.disconnect();
                throw th3;
            }
        } catch (Exception e) {
            Log.w(TAG, "GET: " + e.getMessage());
            httpURLConnection.disconnect();
            return null;
        }
    }
}
