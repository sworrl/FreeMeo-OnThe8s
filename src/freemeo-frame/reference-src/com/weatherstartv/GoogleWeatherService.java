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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import javax.net.ssl.HttpsURLConnection;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: compiled from: GoogleWeatherService.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000X\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u000b\u0018\u0000 &2\u00020\u0001:\u0004&'()B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0006\u0010\u0010\u001a\u00020\u0011J\u001c\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00140\u00132\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0016J\u0018\u0010\u0018\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0016J\u001e\u0010\u001a\u001a\n\u0012\u0004\u0012\u00020\u001b\u0018\u00010\u00132\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u0016J\n\u0010\u001c\u001a\u0004\u0018\u00010\u001dH\u0002J\u0006\u0010\u001e\u001a\u00020\u001fJ\u0016\u0010 \u001a\b\u0012\u0004\u0012\u00020\u00140\u00132\u0006\u0010!\u001a\u00020\u0006H\u0002J\u0012\u0010\"\u001a\u0004\u0018\u00010\u00192\u0006\u0010#\u001a\u00020\nH\u0002J\u0016\u0010$\u001a\b\u0012\u0004\u0012\u00020\u001b0\u00132\u0006\u0010%\u001a\u00020\u0006H\u0002R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000e\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006*"}, d2 = {"Lcom/weatherstartv/GoogleWeatherService;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "alertsData", "Lorg/json/JSONArray;", "alertsTimestamp", "", "currentData", "Lorg/json/JSONObject;", "currentTimestamp", "dailyData", "dailyTimestamp", "hourlyData", "hourlyTimestamp", "clearCache", "", "fetchAlerts", "", "Lcom/weatherstartv/GoogleWeatherService$WeatherAlert;", LocationBridge.KEY_LAT, "", LocationBridge.KEY_LON, "fetchCurrentConditions", "Lcom/weatherstartv/GoogleWeatherService$CurrentConditions;", "fetchDailyForecast", "Lcom/weatherstartv/GoogleWeatherService$DailyForecast;", "getApiKey", "", "isAvailable", "", "parseAlerts", "alerts", "parseCurrentConditions", "json", "parseDailyForecast", "days", "Companion", "CurrentConditions", "DailyForecast", "WeatherAlert", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GoogleWeatherService {
    private static final long ALERTS_CACHE_MS = 300000;
    private static final String BASE_URL = "https://weather.googleapis.com/v1";
    private static final long CURRENT_CACHE_MS = 600000;
    private static final long FORECAST_CACHE_MS = 1800000;
    private static final String PREFS = "custom_settings";
    private static final String TAG = "GoogleWeather";
    private JSONArray alertsData;
    private long alertsTimestamp;
    private final Context context;
    private JSONObject currentData;
    private long currentTimestamp;
    private JSONArray dailyData;
    private long dailyTimestamp;
    private JSONArray hourlyData;
    private long hourlyTimestamp;

    public final void clearCache() {
        this.currentData = null;
        this.hourlyData = null;
        this.dailyData = null;
        this.alertsData = null;
    }

    public GoogleWeatherService(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
    }

    private final String getApiKey() {
        String secure = SecurePrefs.INSTANCE.getSecure(this.context, "google_api_key");
        return secure == null ? this.context.getSharedPreferences("custom_settings", 0).getString("google_api_key", null) : secure;
    }

    public final boolean isAvailable() {
        return getApiKey() != null;
    }

    /* JADX INFO: compiled from: GoogleWeatherService.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0007\n\u0002\u0010\u0006\n\u0002\b,\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001B\u007f\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\u0006\u0010\t\u001a\u00020\u0003\u0012\u0006\u0010\n\u001a\u00020\u0003\u0012\u0006\u0010\u000b\u001a\u00020\u0006\u0012\b\u0010\f\u001a\u0004\u0018\u00010\u0003\u0012\u0006\u0010\r\u001a\u00020\u000e\u0012\u0006\u0010\u000f\u001a\u00020\u000e\u0012\u0006\u0010\u0010\u001a\u00020\u0003\u0012\u0006\u0010\u0011\u001a\u00020\u0003\u0012\u0006\u0010\u0012\u001a\u00020\u0006\u0012\u0006\u0010\u0013\u001a\u00020\u0006¢\u0006\u0002\u0010\u0014J\t\u0010)\u001a\u00020\u0003HÆ\u0003J\t\u0010*\u001a\u00020\u000eHÆ\u0003J\t\u0010+\u001a\u00020\u000eHÆ\u0003J\t\u0010,\u001a\u00020\u0003HÆ\u0003J\t\u0010-\u001a\u00020\u0003HÆ\u0003J\t\u0010.\u001a\u00020\u0006HÆ\u0003J\t\u0010/\u001a\u00020\u0006HÆ\u0003J\t\u00100\u001a\u00020\u0003HÆ\u0003J\t\u00101\u001a\u00020\u0006HÆ\u0003J\t\u00102\u001a\u00020\u0006HÆ\u0003J\t\u00103\u001a\u00020\u0003HÆ\u0003J\t\u00104\u001a\u00020\u0003HÆ\u0003J\t\u00105\u001a\u00020\u0003HÆ\u0003J\t\u00106\u001a\u00020\u0006HÆ\u0003J\u0010\u00107\u001a\u0004\u0018\u00010\u0003HÆ\u0003¢\u0006\u0002\u0010&J¦\u0001\u00108\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u00062\b\b\u0002\u0010\b\u001a\u00020\u00032\b\b\u0002\u0010\t\u001a\u00020\u00032\b\b\u0002\u0010\n\u001a\u00020\u00032\b\b\u0002\u0010\u000b\u001a\u00020\u00062\n\b\u0002\u0010\f\u001a\u0004\u0018\u00010\u00032\b\b\u0002\u0010\r\u001a\u00020\u000e2\b\b\u0002\u0010\u000f\u001a\u00020\u000e2\b\b\u0002\u0010\u0010\u001a\u00020\u00032\b\b\u0002\u0010\u0011\u001a\u00020\u00032\b\b\u0002\u0010\u0012\u001a\u00020\u00062\b\b\u0002\u0010\u0013\u001a\u00020\u0006HÆ\u0001¢\u0006\u0002\u00109J\u0013\u0010:\u001a\u00020;2\b\u0010<\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010=\u001a\u00020\u0003HÖ\u0001J\t\u0010>\u001a\u00020\u0006HÖ\u0001R\u0011\u0010\u0013\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0016R\u0011\u0010\u0011\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u0018R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0016R\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0016R\u0011\u0010\t\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0018R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001c\u0010\u0018R\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001d\u0010\u0018R\u0011\u0010\u0012\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u0016R\u0011\u0010\r\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\b\u001f\u0010 R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b!\u0010\u0018R\u0011\u0010\u0010\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\"\u0010\u0018R\u0011\u0010\u000f\u001a\u00020\u000e¢\u0006\b\n\u0000\u001a\u0004\b#\u0010 R\u0011\u0010\u000b\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b$\u0010\u0016R\u0015\u0010\f\u001a\u0004\u0018\u00010\u0003¢\u0006\n\n\u0002\u0010'\u001a\u0004\b%\u0010&R\u0011\u0010\n\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b(\u0010\u0018¨\u0006?"}, d2 = {"Lcom/weatherstartv/GoogleWeatherService$CurrentConditions;", "", "temperature", "", "feelsLike", "condition", "", "conditionCode", "humidity", "dewpoint", "windSpeed", "windDirection", "windGust", "pressure", "", "visibility", "uvIndex", "cloudCover", "iconUri", "city", "(IILjava/lang/String;Ljava/lang/String;IIILjava/lang/String;Ljava/lang/Integer;DDIILjava/lang/String;Ljava/lang/String;)V", "getCity", "()Ljava/lang/String;", "getCloudCover", "()I", "getCondition", "getConditionCode", "getDewpoint", "getFeelsLike", "getHumidity", "getIconUri", "getPressure", "()D", "getTemperature", "getUvIndex", "getVisibility", "getWindDirection", "getWindGust", "()Ljava/lang/Integer;", "Ljava/lang/Integer;", "getWindSpeed", "component1", "component10", "component11", "component12", "component13", "component14", "component15", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "(IILjava/lang/String;Ljava/lang/String;IIILjava/lang/String;Ljava/lang/Integer;DDIILjava/lang/String;Ljava/lang/String;)Lcom/weatherstartv/GoogleWeatherService$CurrentConditions;", "equals", "", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class CurrentConditions {
        private final String city;
        private final int cloudCover;
        private final String condition;
        private final String conditionCode;
        private final int dewpoint;
        private final int feelsLike;
        private final int humidity;
        private final String iconUri;
        private final double pressure;
        private final int temperature;
        private final int uvIndex;
        private final double visibility;
        private final String windDirection;
        private final Integer windGust;
        private final int windSpeed;

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final int getTemperature() {
            return this.temperature;
        }

        /* JADX INFO: renamed from: component10, reason: from getter */
        public final double getPressure() {
            return this.pressure;
        }

        /* JADX INFO: renamed from: component11, reason: from getter */
        public final double getVisibility() {
            return this.visibility;
        }

        /* JADX INFO: renamed from: component12, reason: from getter */
        public final int getUvIndex() {
            return this.uvIndex;
        }

        /* JADX INFO: renamed from: component13, reason: from getter */
        public final int getCloudCover() {
            return this.cloudCover;
        }

        /* JADX INFO: renamed from: component14, reason: from getter */
        public final String getIconUri() {
            return this.iconUri;
        }

        /* JADX INFO: renamed from: component15, reason: from getter */
        public final String getCity() {
            return this.city;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final int getFeelsLike() {
            return this.feelsLike;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getCondition() {
            return this.condition;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final String getConditionCode() {
            return this.conditionCode;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final int getHumidity() {
            return this.humidity;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final int getDewpoint() {
            return this.dewpoint;
        }

        /* JADX INFO: renamed from: component7, reason: from getter */
        public final int getWindSpeed() {
            return this.windSpeed;
        }

        /* JADX INFO: renamed from: component8, reason: from getter */
        public final String getWindDirection() {
            return this.windDirection;
        }

        /* JADX INFO: renamed from: component9, reason: from getter */
        public final Integer getWindGust() {
            return this.windGust;
        }

        public final CurrentConditions copy(int temperature, int feelsLike, String condition, String conditionCode, int humidity, int dewpoint, int windSpeed, String windDirection, Integer windGust, double pressure, double visibility, int uvIndex, int cloudCover, String iconUri, String city) {
            Intrinsics.checkNotNullParameter(condition, "condition");
            Intrinsics.checkNotNullParameter(conditionCode, "conditionCode");
            Intrinsics.checkNotNullParameter(windDirection, "windDirection");
            Intrinsics.checkNotNullParameter(iconUri, "iconUri");
            Intrinsics.checkNotNullParameter(city, "city");
            return new CurrentConditions(temperature, feelsLike, condition, conditionCode, humidity, dewpoint, windSpeed, windDirection, windGust, pressure, visibility, uvIndex, cloudCover, iconUri, city);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof CurrentConditions)) {
                return false;
            }
            CurrentConditions currentConditions = (CurrentConditions) other;
            return this.temperature == currentConditions.temperature && this.feelsLike == currentConditions.feelsLike && Intrinsics.areEqual(this.condition, currentConditions.condition) && Intrinsics.areEqual(this.conditionCode, currentConditions.conditionCode) && this.humidity == currentConditions.humidity && this.dewpoint == currentConditions.dewpoint && this.windSpeed == currentConditions.windSpeed && Intrinsics.areEqual(this.windDirection, currentConditions.windDirection) && Intrinsics.areEqual(this.windGust, currentConditions.windGust) && Double.compare(this.pressure, currentConditions.pressure) == 0 && Double.compare(this.visibility, currentConditions.visibility) == 0 && this.uvIndex == currentConditions.uvIndex && this.cloudCover == currentConditions.cloudCover && Intrinsics.areEqual(this.iconUri, currentConditions.iconUri) && Intrinsics.areEqual(this.city, currentConditions.city);
        }

        public final String getCity() {
            return this.city;
        }

        public final int getCloudCover() {
            return this.cloudCover;
        }

        public final String getCondition() {
            return this.condition;
        }

        public final String getConditionCode() {
            return this.conditionCode;
        }

        public final int getDewpoint() {
            return this.dewpoint;
        }

        public final int getFeelsLike() {
            return this.feelsLike;
        }

        public final int getHumidity() {
            return this.humidity;
        }

        public final String getIconUri() {
            return this.iconUri;
        }

        public final double getPressure() {
            return this.pressure;
        }

        public final int getTemperature() {
            return this.temperature;
        }

        public final int getUvIndex() {
            return this.uvIndex;
        }

        public final double getVisibility() {
            return this.visibility;
        }

        public final String getWindDirection() {
            return this.windDirection;
        }

        public final Integer getWindGust() {
            return this.windGust;
        }

        public final int getWindSpeed() {
            return this.windSpeed;
        }

        public int hashCode() {
            int iHashCode = ((((((((((((((this.temperature * 31) + this.feelsLike) * 31) + this.condition.hashCode()) * 31) + this.conditionCode.hashCode()) * 31) + this.humidity) * 31) + this.dewpoint) * 31) + this.windSpeed) * 31) + this.windDirection.hashCode()) * 31;
            Integer num = this.windGust;
            return ((((((((((((iHashCode + (num == null ? 0 : num.hashCode())) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.pressure)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.visibility)) * 31) + this.uvIndex) * 31) + this.cloudCover) * 31) + this.iconUri.hashCode()) * 31) + this.city.hashCode();
        }

        public String toString() {
            return "CurrentConditions(temperature=" + this.temperature + ", feelsLike=" + this.feelsLike + ", condition=" + this.condition + ", conditionCode=" + this.conditionCode + ", humidity=" + this.humidity + ", dewpoint=" + this.dewpoint + ", windSpeed=" + this.windSpeed + ", windDirection=" + this.windDirection + ", windGust=" + this.windGust + ", pressure=" + this.pressure + ", visibility=" + this.visibility + ", uvIndex=" + this.uvIndex + ", cloudCover=" + this.cloudCover + ", iconUri=" + this.iconUri + ", city=" + this.city + ')';
        }

        public CurrentConditions(int i, int i2, String condition, String conditionCode, int i3, int i4, int i5, String windDirection, Integer num, double d, double d2, int i6, int i7, String iconUri, String city) {
            Intrinsics.checkNotNullParameter(condition, "condition");
            Intrinsics.checkNotNullParameter(conditionCode, "conditionCode");
            Intrinsics.checkNotNullParameter(windDirection, "windDirection");
            Intrinsics.checkNotNullParameter(iconUri, "iconUri");
            Intrinsics.checkNotNullParameter(city, "city");
            this.temperature = i;
            this.feelsLike = i2;
            this.condition = condition;
            this.conditionCode = conditionCode;
            this.humidity = i3;
            this.dewpoint = i4;
            this.windSpeed = i5;
            this.windDirection = windDirection;
            this.windGust = num;
            this.pressure = d;
            this.visibility = d2;
            this.uvIndex = i6;
            this.cloudCover = i7;
            this.iconUri = iconUri;
            this.city = city;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public final CurrentConditions fetchCurrentConditions(double lat, double lon) throws Throwable {
        HttpURLConnection httpURLConnection;
        long jCurrentTimeMillis = System.currentTimeMillis();
        JSONObject jSONObject = this.currentData;
        if (jSONObject != null && jCurrentTimeMillis - this.currentTimestamp < CURRENT_CACHE_MS) {
            Intrinsics.checkNotNull(jSONObject);
            return parseCurrentConditions(jSONObject);
        }
        String apiKey = getApiKey();
        HttpsURLConnection httpsURLConnection = 0;
        try {
            if (apiKey == null) {
                return null;
            }
            try {
                URLConnection uRLConnectionOpenConnection = new URL("https://weather.googleapis.com/v1/currentConditions:lookup?key=" + apiKey + "&location.latitude=" + lat + "&location.longitude=" + lon + "&unitsSystem=IMPERIAL").openConnection();
                Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
                httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
                try {
                    httpURLConnection.setConnectTimeout(10000);
                    httpURLConnection.setReadTimeout(10000);
                    if (httpURLConnection.getResponseCode() == 200) {
                        InputStream inputStream = httpURLConnection.getInputStream();
                        Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                        Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
                        this.currentData = new JSONObject(TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192)));
                        this.currentTimestamp = jCurrentTimeMillis;
                        Log.d(TAG, "Current conditions fetched for " + lat + ',' + lon);
                        JSONObject jSONObject2 = this.currentData;
                        Intrinsics.checkNotNull(jSONObject2);
                        CurrentConditions currentConditions = parseCurrentConditions(jSONObject2);
                        httpURLConnection.disconnect();
                        return currentConditions;
                    }
                    Log.w(TAG, "Current conditions failed: " + httpURLConnection.getResponseCode());
                    httpURLConnection.disconnect();
                    return null;
                } catch (Exception e) {
                    e = e;
                    Log.e(TAG, "Current conditions error: " + e.getMessage());
                    if (httpURLConnection != null) {
                    }
                    return null;
                }
            } catch (Exception e2) {
                e = e2;
                httpURLConnection = null;
            } catch (Throwable th) {
                th = th;
                if (httpsURLConnection != 0) {
                    httpsURLConnection.disconnect();
                }
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
            httpsURLConnection = "https://weather.googleapis.com/v1/currentConditions:lookup?key=";
        }
    }

    private final CurrentConditions parseCurrentConditions(JSONObject json) {
        int iOptDouble;
        int iOptDouble2;
        String strOptString;
        int i;
        int iOptInt;
        int iOptDouble3;
        int iOptDouble4;
        JSONObject jSONObjectOptJSONObject;
        double dOptDouble;
        double dOptDouble2;
        JSONObject jSONObjectOptJSONObject2;
        JSONObject jSONObjectOptJSONObject3;
        JSONObject jSONObjectOptJSONObject4;
        JSONObject jSONObjectOptJSONObject5;
        JSONObject jSONObjectOptJSONObject6;
        JSONObject jSONObjectOptJSONObject7;
        JSONObject jSONObjectOptJSONObject8;
        String strOptString2;
        JSONObject jSONObjectOptJSONObject9;
        JSONObject jSONObjectOptJSONObject10;
        try {
            JSONObject jSONObjectOptJSONObject11 = json.optJSONObject("temperature");
            JSONObject jSONObjectOptJSONObject12 = json.optJSONObject("feelsLikeTemperature");
            JSONObject jSONObjectOptJSONObject13 = json.optJSONObject("wind");
            JSONObject jSONObjectOptJSONObject14 = jSONObjectOptJSONObject13 != null ? jSONObjectOptJSONObject13.optJSONObject("direction") : null;
            JSONObject jSONObjectOptJSONObject15 = json.optJSONObject("weatherCondition");
            if (jSONObjectOptJSONObject11 == null || (jSONObjectOptJSONObject10 = jSONObjectOptJSONObject11.optJSONObject("degrees")) == null) {
                iOptDouble = jSONObjectOptJSONObject11 != null ? (int) jSONObjectOptJSONObject11.optDouble("degrees", 0.0d) : 0;
            } else {
                iOptDouble = jSONObjectOptJSONObject10.optInt("value", 0);
            }
            if (jSONObjectOptJSONObject12 == null || (jSONObjectOptJSONObject9 = jSONObjectOptJSONObject12.optJSONObject("degrees")) == null) {
                iOptDouble2 = jSONObjectOptJSONObject12 != null ? (int) jSONObjectOptJSONObject12.optDouble("degrees", 0.0d) : 0;
            } else {
                iOptDouble2 = jSONObjectOptJSONObject9.optInt("value", 0);
            }
            if (jSONObjectOptJSONObject15 == null || (jSONObjectOptJSONObject8 = jSONObjectOptJSONObject15.optJSONObject("description")) == null || (strOptString2 = jSONObjectOptJSONObject8.optString("text", "Unknown")) == null) {
                strOptString = jSONObjectOptJSONObject15 != null ? jSONObjectOptJSONObject15.optString("description", "Unknown") : null;
                if (strOptString == null) {
                    strOptString = "Unknown";
                }
            } else {
                strOptString = strOptString2;
            }
            String strOptString3 = jSONObjectOptJSONObject15 != null ? jSONObjectOptJSONObject15.optString("type", "") : null;
            if (strOptString3 == null) {
                strOptString3 = "";
            }
            JSONObject jSONObjectOptJSONObject16 = json.optJSONObject("relativeHumidity");
            if (jSONObjectOptJSONObject16 != null) {
                i = 0;
                iOptInt = jSONObjectOptJSONObject16.optInt("value", 0);
            } else {
                i = 0;
                iOptInt = json.optInt("relativeHumidity", 0);
            }
            JSONObject jSONObjectOptJSONObject17 = json.optJSONObject("dewPoint");
            if (jSONObjectOptJSONObject17 == null || (jSONObjectOptJSONObject7 = jSONObjectOptJSONObject17.optJSONObject("degrees")) == null) {
                JSONObject jSONObjectOptJSONObject18 = json.optJSONObject("dewPoint");
                iOptDouble3 = jSONObjectOptJSONObject18 != null ? (int) jSONObjectOptJSONObject18.optDouble("degrees", 0.0d) : 0;
            } else {
                iOptDouble3 = jSONObjectOptJSONObject7.optInt("value", i);
            }
            if (jSONObjectOptJSONObject13 == null || (jSONObjectOptJSONObject5 = jSONObjectOptJSONObject13.optJSONObject("speed")) == null || (jSONObjectOptJSONObject6 = jSONObjectOptJSONObject5.optJSONObject("value")) == null) {
                iOptDouble4 = (jSONObjectOptJSONObject13 == null || (jSONObjectOptJSONObject = jSONObjectOptJSONObject13.optJSONObject("speed")) == null) ? 0 : (int) jSONObjectOptJSONObject.optDouble("value", 0.0d);
            } else {
                iOptDouble4 = jSONObjectOptJSONObject6.optInt("value", 0);
            }
            String strOptString4 = jSONObjectOptJSONObject14 != null ? jSONObjectOptJSONObject14.optString("cardinal", "") : null;
            if (strOptString4 == null) {
                strOptString4 = "";
            }
            Integer numValueOf = (jSONObjectOptJSONObject13 == null || (jSONObjectOptJSONObject3 = jSONObjectOptJSONObject13.optJSONObject("gust")) == null || (jSONObjectOptJSONObject4 = jSONObjectOptJSONObject3.optJSONObject("value")) == null) ? null : Integer.valueOf(jSONObjectOptJSONObject4.optInt("value"));
            JSONObject jSONObjectOptJSONObject19 = json.optJSONObject("barometricPressure");
            if (jSONObjectOptJSONObject19 != null) {
                dOptDouble = 0.0d;
                dOptDouble2 = jSONObjectOptJSONObject19.optDouble("value", 0.0d);
            } else {
                dOptDouble = 0.0d;
                dOptDouble2 = 0.0d;
            }
            JSONObject jSONObjectOptJSONObject20 = json.optJSONObject("visibility");
            if (jSONObjectOptJSONObject20 != null) {
                dOptDouble = jSONObjectOptJSONObject20.optDouble("value", dOptDouble);
            }
            double d = dOptDouble;
            JSONObject jSONObjectOptJSONObject21 = json.optJSONObject("uvIndex");
            int iOptInt2 = jSONObjectOptJSONObject21 != null ? jSONObjectOptJSONObject21.optInt("value", 0) : json.optInt("uvIndex", 0);
            JSONObject jSONObjectOptJSONObject22 = json.optJSONObject("cloudCover");
            int iOptInt3 = jSONObjectOptJSONObject22 != null ? jSONObjectOptJSONObject22.optInt("value", 0) : json.optInt("cloudCover", 0);
            JSONObject jSONObjectOptJSONObject23 = json.optJSONObject("weatherCondition");
            String strOptString5 = (jSONObjectOptJSONObject23 == null || (jSONObjectOptJSONObject2 = jSONObjectOptJSONObject23.optJSONObject("iconBaseUri")) == null) ? null : jSONObjectOptJSONObject2.optString("value", "");
            return new CurrentConditions(iOptDouble, iOptDouble2, strOptString, strOptString3, iOptInt, iOptDouble3, iOptDouble4, strOptString4, numValueOf, dOptDouble2, d, iOptInt2, iOptInt3, strOptString5 == null ? "" : strOptString5, "");
        } catch (Exception e) {
            Log.e(TAG, "Parse current error: " + e.getMessage());
            return null;
        }
    }

    /* JADX INFO: compiled from: GoogleWeatherService.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u001d\n\u0002\u0010\u000b\n\u0002\b\u0004\b\u0086\b\u0018\u00002\u00020\u0001BM\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\u0006\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\u0006\u0010\t\u001a\u00020\u0003\u0012\u0006\u0010\n\u001a\u00020\u0006\u0012\u0006\u0010\u000b\u001a\u00020\u0003\u0012\u0006\u0010\f\u001a\u00020\u0003¢\u0006\u0002\u0010\rJ\t\u0010\u0019\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001a\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001b\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001c\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001d\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001f\u001a\u00020\u0006HÆ\u0003J\t\u0010 \u001a\u00020\u0003HÆ\u0003J\t\u0010!\u001a\u00020\u0003HÆ\u0003Jc\u0010\"\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\u00062\b\b\u0002\u0010\b\u001a\u00020\u00032\b\b\u0002\u0010\t\u001a\u00020\u00032\b\b\u0002\u0010\n\u001a\u00020\u00062\b\b\u0002\u0010\u000b\u001a\u00020\u00032\b\b\u0002\u0010\f\u001a\u00020\u0003HÆ\u0001J\u0013\u0010#\u001a\u00020$2\b\u0010%\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010&\u001a\u00020\u0006HÖ\u0001J\t\u0010'\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\t\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000fR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u000fR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u000fR\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0014R\u0011\u0010\u0007\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0014R\u0011\u0010\n\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0014R\u0011\u0010\u000b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u000fR\u0011\u0010\f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u000f¨\u0006("}, d2 = {"Lcom/weatherstartv/GoogleWeatherService$DailyForecast;", "", "date", "", "dateShort", "high", "", "low", "condition", "conditionNight", "precipChance", "sunrise", "sunset", "(Ljava/lang/String;Ljava/lang/String;IILjava/lang/String;Ljava/lang/String;ILjava/lang/String;Ljava/lang/String;)V", "getCondition", "()Ljava/lang/String;", "getConditionNight", "getDate", "getDateShort", "getHigh", "()I", "getLow", "getPrecipChance", "getSunrise", "getSunset", "component1", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "equals", "", "other", "hashCode", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class DailyForecast {
        private final String condition;
        private final String conditionNight;
        private final String date;
        private final String dateShort;
        private final int high;
        private final int low;
        private final int precipChance;
        private final String sunrise;
        private final String sunset;

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getDate() {
            return this.date;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getDateShort() {
            return this.dateShort;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final int getHigh() {
            return this.high;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final int getLow() {
            return this.low;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final String getCondition() {
            return this.condition;
        }

        /* JADX INFO: renamed from: component6, reason: from getter */
        public final String getConditionNight() {
            return this.conditionNight;
        }

        /* JADX INFO: renamed from: component7, reason: from getter */
        public final int getPrecipChance() {
            return this.precipChance;
        }

        /* JADX INFO: renamed from: component8, reason: from getter */
        public final String getSunrise() {
            return this.sunrise;
        }

        /* JADX INFO: renamed from: component9, reason: from getter */
        public final String getSunset() {
            return this.sunset;
        }

        public final DailyForecast copy(String date, String dateShort, int high, int low, String condition, String conditionNight, int precipChance, String sunrise, String sunset) {
            Intrinsics.checkNotNullParameter(date, "date");
            Intrinsics.checkNotNullParameter(dateShort, "dateShort");
            Intrinsics.checkNotNullParameter(condition, "condition");
            Intrinsics.checkNotNullParameter(conditionNight, "conditionNight");
            Intrinsics.checkNotNullParameter(sunrise, "sunrise");
            Intrinsics.checkNotNullParameter(sunset, "sunset");
            return new DailyForecast(date, dateShort, high, low, condition, conditionNight, precipChance, sunrise, sunset);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof DailyForecast)) {
                return false;
            }
            DailyForecast dailyForecast = (DailyForecast) other;
            return Intrinsics.areEqual(this.date, dailyForecast.date) && Intrinsics.areEqual(this.dateShort, dailyForecast.dateShort) && this.high == dailyForecast.high && this.low == dailyForecast.low && Intrinsics.areEqual(this.condition, dailyForecast.condition) && Intrinsics.areEqual(this.conditionNight, dailyForecast.conditionNight) && this.precipChance == dailyForecast.precipChance && Intrinsics.areEqual(this.sunrise, dailyForecast.sunrise) && Intrinsics.areEqual(this.sunset, dailyForecast.sunset);
        }

        public final String getCondition() {
            return this.condition;
        }

        public final String getConditionNight() {
            return this.conditionNight;
        }

        public final String getDate() {
            return this.date;
        }

        public final String getDateShort() {
            return this.dateShort;
        }

        public final int getHigh() {
            return this.high;
        }

        public final int getLow() {
            return this.low;
        }

        public final int getPrecipChance() {
            return this.precipChance;
        }

        public final String getSunrise() {
            return this.sunrise;
        }

        public final String getSunset() {
            return this.sunset;
        }

        public int hashCode() {
            return (((((((((((((((this.date.hashCode() * 31) + this.dateShort.hashCode()) * 31) + this.high) * 31) + this.low) * 31) + this.condition.hashCode()) * 31) + this.conditionNight.hashCode()) * 31) + this.precipChance) * 31) + this.sunrise.hashCode()) * 31) + this.sunset.hashCode();
        }

        public String toString() {
            return "DailyForecast(date=" + this.date + ", dateShort=" + this.dateShort + ", high=" + this.high + ", low=" + this.low + ", condition=" + this.condition + ", conditionNight=" + this.conditionNight + ", precipChance=" + this.precipChance + ", sunrise=" + this.sunrise + ", sunset=" + this.sunset + ')';
        }

        public DailyForecast(String date, String dateShort, int i, int i2, String condition, String conditionNight, int i3, String sunrise, String sunset) {
            Intrinsics.checkNotNullParameter(date, "date");
            Intrinsics.checkNotNullParameter(dateShort, "dateShort");
            Intrinsics.checkNotNullParameter(condition, "condition");
            Intrinsics.checkNotNullParameter(conditionNight, "conditionNight");
            Intrinsics.checkNotNullParameter(sunrise, "sunrise");
            Intrinsics.checkNotNullParameter(sunset, "sunset");
            this.date = date;
            this.dateShort = dateShort;
            this.high = i;
            this.low = i2;
            this.condition = condition;
            this.conditionNight = conditionNight;
            this.precipChance = i3;
            this.sunrise = sunrise;
            this.sunset = sunset;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public final List<DailyForecast> fetchDailyForecast(double lat, double lon) throws Throwable {
        HttpURLConnection httpURLConnection;
        long jCurrentTimeMillis = System.currentTimeMillis();
        JSONArray jSONArray = this.dailyData;
        if (jSONArray != null && jCurrentTimeMillis - this.dailyTimestamp < FORECAST_CACHE_MS) {
            Intrinsics.checkNotNull(jSONArray);
            return parseDailyForecast(jSONArray);
        }
        String apiKey = getApiKey();
        HttpsURLConnection httpsURLConnection = 0;
        try {
            if (apiKey == null) {
                return null;
            }
            try {
                URLConnection uRLConnectionOpenConnection = new URL("https://weather.googleapis.com/v1/forecast/days:lookup?key=" + apiKey + "&location.latitude=" + lat + "&location.longitude=" + lon + "&days=10&unitsSystem=IMPERIAL").openConnection();
                Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
                httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
                try {
                    httpURLConnection.setConnectTimeout(10000);
                    httpURLConnection.setReadTimeout(10000);
                    if (httpURLConnection.getResponseCode() == 200) {
                        InputStream inputStream = httpURLConnection.getInputStream();
                        Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                        InputStreamReader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
                        this.dailyData = new JSONObject(TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192))).optJSONArray("forecastDays");
                        this.dailyTimestamp = jCurrentTimeMillis;
                        StringBuilder sb = new StringBuilder("Daily forecast fetched: ");
                        JSONArray jSONArray2 = this.dailyData;
                        sb.append(jSONArray2 != null ? Integer.valueOf(jSONArray2.length()) : null);
                        sb.append(" days");
                        Log.d(TAG, sb.toString());
                        JSONArray jSONArray3 = this.dailyData;
                        List<DailyForecast> dailyForecast = jSONArray3 != null ? parseDailyForecast(jSONArray3) : null;
                        httpURLConnection.disconnect();
                        return dailyForecast;
                    }
                } catch (Exception e) {
                    e = e;
                    Log.e(TAG, "Daily forecast error: " + e.getMessage());
                    if (httpURLConnection != null) {
                    }
                    return null;
                }
            } catch (Exception e2) {
                e = e2;
                httpURLConnection = null;
            } catch (Throwable th) {
                th = th;
                if (httpsURLConnection != 0) {
                    httpsURLConnection.disconnect();
                }
                throw th;
            }
            httpURLConnection.disconnect();
            return null;
        } catch (Throwable th2) {
            th = th2;
            httpsURLConnection = "https://weather.googleapis.com/v1/forecast/days:lookup?key=";
        }
    }

    /* JADX WARN: Code duplicated, block: B:51:0x0125  */
    /* JADX WARN: Code duplicated, block: B:61:0x0142 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:62:0x0144 A[Catch: Exception -> 0x0122, TryCatch #2 {Exception -> 0x0122, blocks: (B:37:0x00fa, B:43:0x010c, B:45:0x0114, B:47:0x011a, B:54:0x012f, B:56:0x0135, B:58:0x013b, B:70:0x0159, B:72:0x015f, B:74:0x0165, B:86:0x0188, B:88:0x0190, B:78:0x0170, B:80:0x0176, B:62:0x0144, B:64:0x014a), top: B:114:0x00fa }] */
    /* JADX WARN: Code duplicated, block: B:65:0x014f  */
    /* JADX WARN: Code duplicated, block: B:67:0x0152  */
    /* JADX WARN: Code duplicated, block: B:68:0x0155 A[PHI: r13
  0x0155: PHI (r13v10 java.lang.String) = (r13v5 java.lang.String), (r13v13 java.lang.String) binds: [B:66:0x0150, B:60:0x0141] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:70:0x0159 A[Catch: Exception -> 0x0122, TryCatch #2 {Exception -> 0x0122, blocks: (B:37:0x00fa, B:43:0x010c, B:45:0x0114, B:47:0x011a, B:54:0x012f, B:56:0x0135, B:58:0x013b, B:70:0x0159, B:72:0x015f, B:74:0x0165, B:86:0x0188, B:88:0x0190, B:78:0x0170, B:80:0x0176, B:62:0x0144, B:64:0x014a), top: B:114:0x00fa }] */
    /* JADX WARN: Code duplicated, block: B:77:0x016e A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:78:0x0170 A[Catch: Exception -> 0x0122, TryCatch #2 {Exception -> 0x0122, blocks: (B:37:0x00fa, B:43:0x010c, B:45:0x0114, B:47:0x011a, B:54:0x012f, B:56:0x0135, B:58:0x013b, B:70:0x0159, B:72:0x015f, B:74:0x0165, B:86:0x0188, B:88:0x0190, B:78:0x0170, B:80:0x0176, B:62:0x0144, B:64:0x014a), top: B:114:0x00fa }] */
    /* JADX WARN: Code duplicated, block: B:81:0x017d  */
    /* JADX WARN: Code duplicated, block: B:83:0x0181  */
    /* JADX WARN: Code duplicated, block: B:84:0x0184  */
    /* JADX WARN: Code duplicated, block: B:86:0x0188 A[Catch: Exception -> 0x0122, TryCatch #2 {Exception -> 0x0122, blocks: (B:37:0x00fa, B:43:0x010c, B:45:0x0114, B:47:0x011a, B:54:0x012f, B:56:0x0135, B:58:0x013b, B:70:0x0159, B:72:0x015f, B:74:0x0165, B:86:0x0188, B:88:0x0190, B:78:0x0170, B:80:0x0176, B:62:0x0144, B:64:0x014a), top: B:114:0x00fa }] */
    /* JADX WARN: Code duplicated, block: B:92:0x01a0  */
    /* JADX WARN: Code duplicated, block: B:94:0x01a5  */
    /* JADX WARN: Code duplicated, block: B:95:0x01a8  */
    /* JADX WARN: Code duplicated, block: B:97:0x01ac  */
    /* JADX WARN: Code duplicated, block: B:98:0x01af  */
    private final List<DailyForecast> parseDailyForecast(JSONArray days) {
        SimpleDateFormat simpleDateFormat;
        SimpleDateFormat simpleDateFormat2;
        int iOptInt;
        int iOptInt2;
        String strOptString;
        String str;
        JSONObject jSONObjectOptJSONObject;
        String strOptString2;
        String str2;
        JSONObject jSONObjectOptJSONObject2;
        int iOptInt3;
        String str3;
        String str4;
        JSONObject jSONObjectOptJSONObject3;
        JSONObject jSONObjectOptJSONObject4;
        JSONObject jSONObjectOptJSONObject5;
        JSONObject jSONObjectOptJSONObject6;
        String strOptString3;
        JSONObject jSONObjectOptJSONObject7;
        JSONObject jSONObjectOptJSONObject8;
        JSONObject jSONObjectOptJSONObject9;
        JSONObject jSONObjectOptJSONObject10;
        JSONObject jSONObjectOptJSONObject11;
        ArrayList arrayList = new ArrayList();
        SimpleDateFormat simpleDateFormat3 = new SimpleDateFormat("EEEE", Locale.US);
        SimpleDateFormat simpleDateFormat4 = new SimpleDateFormat("EEE", Locale.US);
        new SimpleDateFormat("h:mm a", Locale.US);
        int length = days.length();
        int i = 0;
        int i2 = 0;
        while (i2 < length) {
            try {
                JSONObject jSONObject = days.getJSONObject(i2);
                JSONObject jSONObjectOptJSONObject12 = jSONObject.optJSONObject("daytimeForecast");
                JSONObject jSONObjectOptJSONObject13 = jSONObject.optJSONObject("nighttimeForecast");
                JSONObject jSONObjectOptJSONObject14 = jSONObject.optJSONObject("temperature");
                String strOptString4 = jSONObject.optString("date", "");
                Calendar calendar = Calendar.getInstance();
                Intrinsics.checkNotNull(strOptString4);
                if (strOptString4.length() > 0) {
                    String[] strArr = new String[1];
                    strArr[i] = "-";
                    List listSplit$default = StringsKt.split$default((CharSequence) strOptString4, strArr, false, 0, 6, (Object) null);
                    if (listSplit$default.size() == 3) {
                        calendar.set(Integer.parseInt((String) listSplit$default.get(i)), Integer.parseInt((String) listSplit$default.get(1)) - 1, Integer.parseInt((String) listSplit$default.get(2)));
                    }
                }
                JSONObject jSONObjectOptJSONObject15 = jSONObject.optJSONObject("sunriseTime");
                String strOptString5 = jSONObjectOptJSONObject15 != null ? jSONObjectOptJSONObject15.optString("value", "") : null;
                JSONObject jSONObjectOptJSONObject16 = jSONObject.optJSONObject("sunsetTime");
                String strOptString6 = jSONObjectOptJSONObject16 != null ? jSONObjectOptJSONObject16.optString("value", "") : null;
                String str5 = i2 == 0 ? "Today" : simpleDateFormat3.format(calendar.getTime());
                Intrinsics.checkNotNull(str5);
                String str6 = i2 == 0 ? "Today" : simpleDateFormat4.format(calendar.getTime());
                Intrinsics.checkNotNull(str6);
                if (jSONObjectOptJSONObject14 != null) {
                    simpleDateFormat = simpleDateFormat3;
                    try {
                        JSONObject jSONObjectOptJSONObject17 = jSONObjectOptJSONObject14.optJSONObject("maxTemperature");
                        if (jSONObjectOptJSONObject17 != null && (jSONObjectOptJSONObject11 = jSONObjectOptJSONObject17.optJSONObject("degrees")) != null) {
                            simpleDateFormat2 = simpleDateFormat4;
                            try {
                                iOptInt = jSONObjectOptJSONObject11.optInt("value", 0);
                            } catch (Exception e) {
                                e = e;
                                Log.w(TAG, "Parse day " + i2 + " error: " + e.getMessage());
                                i2++;
                                simpleDateFormat3 = simpleDateFormat;
                                simpleDateFormat4 = simpleDateFormat2;
                                i = 0;
                            }
                        }
                        if (jSONObjectOptJSONObject14 != null || (jSONObjectOptJSONObject9 = jSONObjectOptJSONObject14.optJSONObject("minTemperature")) == null || (jSONObjectOptJSONObject10 = jSONObjectOptJSONObject9.optJSONObject("degrees")) == null) {
                            iOptInt2 = 0;
                        } else {
                            iOptInt2 = jSONObjectOptJSONObject10.optInt("value", 0);
                        }
                        if (jSONObjectOptJSONObject12 != null || (jSONObjectOptJSONObject7 = jSONObjectOptJSONObject12.optJSONObject("weatherCondition")) == null || (jSONObjectOptJSONObject8 = jSONObjectOptJSONObject7.optJSONObject("description")) == null || (strOptString = jSONObjectOptJSONObject8.optString("text", "")) == null) {
                            if (jSONObjectOptJSONObject12 != null || (jSONObjectOptJSONObject = jSONObjectOptJSONObject12.optJSONObject("weatherCondition")) == null) {
                                strOptString = null;
                            } else {
                                strOptString = jSONObjectOptJSONObject.optString("description", "");
                            }
                            if (strOptString == null) {
                                str = "";
                            }
                            if (jSONObjectOptJSONObject13 != null || (jSONObjectOptJSONObject5 = jSONObjectOptJSONObject13.optJSONObject("weatherCondition")) == null || (jSONObjectOptJSONObject6 = jSONObjectOptJSONObject5.optJSONObject("description")) == null || (strOptString3 = jSONObjectOptJSONObject6.optString("text", "")) == null) {
                                if (jSONObjectOptJSONObject13 != null || (jSONObjectOptJSONObject2 = jSONObjectOptJSONObject13.optJSONObject("weatherCondition")) == null) {
                                    strOptString2 = null;
                                } else {
                                    strOptString2 = jSONObjectOptJSONObject2.optString("description", "");
                                }
                                if (strOptString2 == null) {
                                    str2 = "";
                                } else {
                                    str2 = strOptString2;
                                }
                            } else {
                                str2 = strOptString3;
                            }
                            if (jSONObjectOptJSONObject12 != null || (jSONObjectOptJSONObject3 = jSONObjectOptJSONObject12.optJSONObject("precipitation")) == null || (jSONObjectOptJSONObject4 = jSONObjectOptJSONObject3.optJSONObject("probability")) == null) {
                                iOptInt3 = 0;
                            } else {
                                try {
                                    iOptInt3 = jSONObjectOptJSONObject4.optInt("value", 0);
                                } catch (Exception e2) {
                                    e = e2;
                                    Log.w(TAG, "Parse day " + i2 + " error: " + e.getMessage());
                                }
                            }
                            if (strOptString5 == null) {
                                str3 = "";
                            } else {
                                str3 = strOptString5;
                            }
                            if (strOptString6 == null) {
                                str4 = "";
                            } else {
                                str4 = strOptString6;
                            }
                            arrayList.add(new DailyForecast(str5, str6, iOptInt, iOptInt2, str, str2, iOptInt3, str3, str4));
                            i2++;
                            simpleDateFormat3 = simpleDateFormat;
                            simpleDateFormat4 = simpleDateFormat2;
                            i = 0;
                        }
                        str = strOptString;
                        if (jSONObjectOptJSONObject13 != null) {
                            if (jSONObjectOptJSONObject13 != null) {
                                strOptString2 = null;
                            } else {
                                strOptString2 = null;
                            }
                            if (strOptString2 == null) {
                                str2 = "";
                            } else {
                                str2 = strOptString2;
                            }
                        } else {
                            if (jSONObjectOptJSONObject13 != null) {
                                strOptString2 = null;
                            } else {
                                strOptString2 = null;
                            }
                            if (strOptString2 == null) {
                                str2 = "";
                            } else {
                                str2 = strOptString2;
                            }
                        }
                        if (jSONObjectOptJSONObject12 != null) {
                            iOptInt3 = 0;
                        } else {
                            iOptInt3 = 0;
                        }
                        if (strOptString5 == null) {
                            str3 = "";
                        } else {
                            str3 = strOptString5;
                        }
                        if (strOptString6 == null) {
                            str4 = "";
                        } else {
                            str4 = strOptString6;
                        }
                        arrayList.add(new DailyForecast(str5, str6, iOptInt, iOptInt2, str, str2, iOptInt3, str3, str4));
                    } catch (Exception e3) {
                        e = e3;
                        simpleDateFormat2 = simpleDateFormat4;
                        Log.w(TAG, "Parse day " + i2 + " error: " + e.getMessage());
                        i2++;
                        simpleDateFormat3 = simpleDateFormat;
                        simpleDateFormat4 = simpleDateFormat2;
                        i = 0;
                    }
                    i2++;
                    simpleDateFormat3 = simpleDateFormat;
                    simpleDateFormat4 = simpleDateFormat2;
                    i = 0;
                } else {
                    simpleDateFormat = simpleDateFormat3;
                }
                simpleDateFormat2 = simpleDateFormat4;
                iOptInt = 0;
                if (jSONObjectOptJSONObject14 != null) {
                    iOptInt2 = 0;
                } else {
                    iOptInt2 = 0;
                }
                if (jSONObjectOptJSONObject12 != null) {
                    if (jSONObjectOptJSONObject12 != null) {
                        strOptString = null;
                    } else {
                        strOptString = null;
                    }
                    if (strOptString == null) {
                        str = "";
                    } else {
                        str = strOptString;
                    }
                } else {
                    if (jSONObjectOptJSONObject12 != null) {
                        strOptString = null;
                    } else {
                        strOptString = null;
                    }
                    if (strOptString == null) {
                        str = "";
                    } else {
                        str = strOptString;
                    }
                }
                if (jSONObjectOptJSONObject13 != null) {
                    if (jSONObjectOptJSONObject13 != null) {
                        strOptString2 = null;
                    } else {
                        strOptString2 = null;
                    }
                    if (strOptString2 == null) {
                        str2 = "";
                    } else {
                        str2 = strOptString2;
                    }
                } else {
                    if (jSONObjectOptJSONObject13 != null) {
                        strOptString2 = null;
                    } else {
                        strOptString2 = null;
                    }
                    if (strOptString2 == null) {
                        str2 = "";
                    } else {
                        str2 = strOptString2;
                    }
                }
                if (jSONObjectOptJSONObject12 != null) {
                    iOptInt3 = 0;
                } else {
                    iOptInt3 = 0;
                }
                if (strOptString5 == null) {
                    str3 = "";
                } else {
                    str3 = strOptString5;
                }
                if (strOptString6 == null) {
                    str4 = "";
                } else {
                    str4 = strOptString6;
                }
                arrayList.add(new DailyForecast(str5, str6, iOptInt, iOptInt2, str, str2, iOptInt3, str3, str4));
            } catch (Exception e4) {
                e = e4;
                simpleDateFormat = simpleDateFormat3;
            }
            i2++;
            simpleDateFormat3 = simpleDateFormat;
            simpleDateFormat4 = simpleDateFormat2;
            i = 0;
        }
        return arrayList;
    }

    /* JADX INFO: compiled from: GoogleWeatherService.kt */
    @Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u000f\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003¢\u0006\u0002\u0010\u0007J\t\u0010\r\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000e\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0003HÆ\u0003J1\u0010\u0011\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0015\u001a\u00020\u0016HÖ\u0001J\t\u0010\u0017\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\tR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\t¨\u0006\u0018"}, d2 = {"Lcom/weatherstartv/GoogleWeatherService$WeatherAlert;", "", "headline", "", "severity", "description", "instruction", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V", "getDescription", "()Ljava/lang/String;", "getHeadline", "getInstruction", "getSeverity", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final /* data */ class WeatherAlert {
        private final String description;
        private final String headline;
        private final String instruction;
        private final String severity;

        public static /* synthetic */ WeatherAlert copy$default(WeatherAlert weatherAlert, String str, String str2, String str3, String str4, int i, Object obj) {
            if ((i & 1) != 0) {
                str = weatherAlert.headline;
            }
            if ((i & 2) != 0) {
                str2 = weatherAlert.severity;
            }
            if ((i & 4) != 0) {
                str3 = weatherAlert.description;
            }
            if ((i & 8) != 0) {
                str4 = weatherAlert.instruction;
            }
            return weatherAlert.copy(str, str2, str3, str4);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getHeadline() {
            return this.headline;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getSeverity() {
            return this.severity;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getDescription() {
            return this.description;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final String getInstruction() {
            return this.instruction;
        }

        public final WeatherAlert copy(String headline, String severity, String description, String instruction) {
            Intrinsics.checkNotNullParameter(headline, "headline");
            Intrinsics.checkNotNullParameter(severity, "severity");
            Intrinsics.checkNotNullParameter(description, "description");
            Intrinsics.checkNotNullParameter(instruction, "instruction");
            return new WeatherAlert(headline, severity, description, instruction);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof WeatherAlert)) {
                return false;
            }
            WeatherAlert weatherAlert = (WeatherAlert) other;
            return Intrinsics.areEqual(this.headline, weatherAlert.headline) && Intrinsics.areEqual(this.severity, weatherAlert.severity) && Intrinsics.areEqual(this.description, weatherAlert.description) && Intrinsics.areEqual(this.instruction, weatherAlert.instruction);
        }

        public final String getDescription() {
            return this.description;
        }

        public final String getHeadline() {
            return this.headline;
        }

        public final String getInstruction() {
            return this.instruction;
        }

        public final String getSeverity() {
            return this.severity;
        }

        public int hashCode() {
            return (((((this.headline.hashCode() * 31) + this.severity.hashCode()) * 31) + this.description.hashCode()) * 31) + this.instruction.hashCode();
        }

        public String toString() {
            return "WeatherAlert(headline=" + this.headline + ", severity=" + this.severity + ", description=" + this.description + ", instruction=" + this.instruction + ')';
        }

        public WeatherAlert(String headline, String severity, String description, String instruction) {
            Intrinsics.checkNotNullParameter(headline, "headline");
            Intrinsics.checkNotNullParameter(severity, "severity");
            Intrinsics.checkNotNullParameter(description, "description");
            Intrinsics.checkNotNullParameter(instruction, "instruction");
            this.headline = headline;
            this.severity = severity;
            this.description = description;
            this.instruction = instruction;
        }
    }

    public final List<WeatherAlert> fetchAlerts(double lat, double lon) {
        List<WeatherAlert> alerts;
        long jCurrentTimeMillis = System.currentTimeMillis();
        JSONArray jSONArray = this.alertsData;
        if (jSONArray != null && jCurrentTimeMillis - this.alertsTimestamp < ALERTS_CACHE_MS) {
            Intrinsics.checkNotNull(jSONArray);
            return parseAlerts(jSONArray);
        }
        String apiKey = getApiKey();
        if (apiKey == null) {
            return CollectionsKt.emptyList();
        }
        try {
            URLConnection uRLConnectionOpenConnection = new URL("https://weather.googleapis.com/v1/publicAlerts:lookup?key=" + apiKey + "&location.latitude=" + lat + "&location.longitude=" + lon).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            HttpURLConnection httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            httpURLConnection.setConnectTimeout(10000);
            httpURLConnection.setReadTimeout(10000);
            if (httpURLConnection.getResponseCode() == 200) {
                InputStream inputStream = httpURLConnection.getInputStream();
                Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
                JSONArray jSONArrayOptJSONArray = new JSONObject(TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192))).optJSONArray("alerts");
                this.alertsData = jSONArrayOptJSONArray;
                this.alertsTimestamp = jCurrentTimeMillis;
                return (jSONArrayOptJSONArray == null || (alerts = parseAlerts(jSONArrayOptJSONArray)) == null) ? CollectionsKt.emptyList() : alerts;
            }
            httpURLConnection.disconnect();
            return CollectionsKt.emptyList();
        } catch (Exception e) {
            Log.e(TAG, "Alerts error: " + e.getMessage());
        }
    }

    private final List<WeatherAlert> parseAlerts(JSONArray alerts) throws JSONException {
        ArrayList arrayList = new ArrayList();
        int length = alerts.length();
        for (int i = 0; i < length; i++) {
            JSONObject jSONObject = alerts.getJSONObject(i);
            String strOptString = jSONObject.optString("headline", "Weather Alert");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            String strOptString2 = jSONObject.optString("severity", "UNKNOWN");
            Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
            String strOptString3 = jSONObject.optString("description", "");
            Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
            String strOptString4 = jSONObject.optString("instruction", "");
            Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
            arrayList.add(new WeatherAlert(strOptString, strOptString2, strOptString3, strOptString4));
        }
        return arrayList;
    }
}
