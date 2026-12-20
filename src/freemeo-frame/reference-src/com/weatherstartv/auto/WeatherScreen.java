package com.weatherstartv.auto;

import android.util.Log;
import androidx.car.app.CarContext;
import androidx.car.app.Screen;
import androidx.car.app.model.Action;
import androidx.car.app.model.OnClickListener;
import androidx.car.app.model.Pane;
import androidx.car.app.model.PaneTemplate;
import androidx.car.app.model.Row;
import androidx.car.app.model.Template;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import com.google.common.net.HttpHeaders;
import fi.iki.elonen.NanoHTTPD;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLConnection;
import kotlin.Metadata;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import kotlin.text.Typography;
import org.json.JSONObject;

/* JADX INFO: compiled from: WeatherScreen.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000:\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\t\n\u0002\b\u0005\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 \u001a2\u00020\u0001:\u0001\u001aB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\b\u0010\u0010\u001a\u00020\u0011H\u0002J\b\u0010\u0012\u001a\u00020\u0011H\u0002J\u0012\u0010\u0013\u001a\u0004\u0018\u00010\u00142\u0006\u0010\u0015\u001a\u00020\u0006H\u0002J\b\u0010\u0016\u001a\u00020\u0017H\u0016J\u0010\u0010\u0018\u001a\u00020\u00112\u0006\u0010\u0019\u001a\u00020\u0014H\u0002R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001b"}, d2 = {"Lcom/weatherstartv/auto/WeatherScreen;", "Landroidx/car/app/Screen;", "carContext", "Landroidx/car/app/CarContext;", "(Landroidx/car/app/CarContext;)V", "alert", "", "city", "condition", "humidity", "lastFetch", "", "temp", "todayHi", "todayLo", "wind", "fetchFromNws", "", "fetchWeather", "httpGet", "Lorg/json/JSONObject;", "urlStr", "onGetTemplate", "Landroidx/car/app/model/Template;", "parseFrameWeather", "json", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class WeatherScreen extends Screen {
    private static final String FRAME_API = "http://192.0.2.10:8088/api/weather";
    private static final long REFRESH_MS = 300000;
    private static final String TAG = "WeatherScreen";
    private String alert;
    private String city;
    private String condition;
    private String humidity;
    private long lastFetch;
    private String temp;
    private String todayHi;
    private String todayLo;
    private String wind;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public WeatherScreen(CarContext carContext) {
        super(carContext);
        Intrinsics.checkNotNullParameter(carContext, "carContext");
        this.temp = "--";
        this.condition = "Loading...";
        this.city = "";
        this.humidity = "--";
        this.wind = "--";
        this.todayHi = "--";
        this.todayLo = "--";
        this.alert = "";
        getLifecycle().addObserver(new DefaultLifecycleObserver() { // from class: com.weatherstartv.auto.WeatherScreen.1
            @Override // androidx.lifecycle.DefaultLifecycleObserver, androidx.lifecycle.FullLifecycleObserver
            public /* synthetic */ void onCreate(LifecycleOwner lifecycleOwner) {
                DefaultLifecycleObserver.CC.$default$onCreate(this, lifecycleOwner);
            }

            @Override // androidx.lifecycle.DefaultLifecycleObserver, androidx.lifecycle.FullLifecycleObserver
            public /* synthetic */ void onDestroy(LifecycleOwner lifecycleOwner) {
                DefaultLifecycleObserver.CC.$default$onDestroy(this, lifecycleOwner);
            }

            @Override // androidx.lifecycle.DefaultLifecycleObserver, androidx.lifecycle.FullLifecycleObserver
            public /* synthetic */ void onPause(LifecycleOwner lifecycleOwner) {
                DefaultLifecycleObserver.CC.$default$onPause(this, lifecycleOwner);
            }

            @Override // androidx.lifecycle.DefaultLifecycleObserver, androidx.lifecycle.FullLifecycleObserver
            public /* synthetic */ void onResume(LifecycleOwner lifecycleOwner) {
                DefaultLifecycleObserver.CC.$default$onResume(this, lifecycleOwner);
            }

            @Override // androidx.lifecycle.DefaultLifecycleObserver, androidx.lifecycle.FullLifecycleObserver
            public /* synthetic */ void onStop(LifecycleOwner lifecycleOwner) {
                DefaultLifecycleObserver.CC.$default$onStop(this, lifecycleOwner);
            }

            @Override // androidx.lifecycle.DefaultLifecycleObserver, androidx.lifecycle.FullLifecycleObserver
            public void onStart(LifecycleOwner owner) {
                Intrinsics.checkNotNullParameter(owner, "owner");
                WeatherScreen.this.fetchWeather();
            }
        });
    }

    @Override // androidx.car.app.Screen
    public Template onGetTemplate() {
        Pane.Builder builder = new Pane.Builder();
        builder.addRow(new Row.Builder().setTitle(this.temp + "°F — " + this.condition).addText(this.city.length() > 0 ? this.city : "Albuquerque, NM").build());
        builder.addRow(new Row.Builder().setTitle("Humidity: " + this.humidity).addText("Wind: " + this.wind).build());
        builder.addRow(new Row.Builder().setTitle("Today: Hi " + this.todayHi + "° / Lo " + this.todayLo + Typography.degree).build());
        if (this.alert.length() > 0) {
            builder.addRow(new Row.Builder().setTitle("⚠️ " + this.alert).build());
        }
        builder.addAction(new Action.Builder().setTitle(HttpHeaders.REFRESH).setOnClickListener(new OnClickListener() { // from class: com.weatherstartv.auto.WeatherScreen$$ExternalSyntheticLambda0
            @Override // androidx.car.app.model.OnClickListener
            public final void onClick() {
                WeatherScreen.onGetTemplate$lambda$0(this.f$0);
            }
        }).build());
        PaneTemplate paneTemplateBuild = new PaneTemplate.Builder(builder.build()).setTitle("Weather On The 8's").setHeaderAction(Action.APP_ICON).build();
        Intrinsics.checkNotNullExpressionValue(paneTemplateBuild, "build(...)");
        return paneTemplateBuild;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onGetTemplate$lambda$0(WeatherScreen this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.fetchWeather();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void fetchWeather() {
        if (System.currentTimeMillis() - this.lastFetch < 30000) {
            return;
        }
        new Thread(new Runnable() { // from class: com.weatherstartv.auto.WeatherScreen$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() throws Throwable {
                WeatherScreen.fetchWeather$lambda$1(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void fetchWeather$lambda$1(WeatherScreen this$0) throws Throwable {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        try {
            JSONObject jSONObjectHttpGet = this$0.httpGet(FRAME_API);
            if (jSONObjectHttpGet != null) {
                this$0.parseFrameWeather(jSONObjectHttpGet);
            } else {
                this$0.fetchFromNws();
            }
            this$0.lastFetch = System.currentTimeMillis();
            this$0.invalidate();
        } catch (Exception e) {
            Log.e(TAG, "Weather fetch failed: " + e.getMessage());
        }
    }

    private final void parseFrameWeather(JSONObject json) {
        String strOptString = json.optString("temp", "--");
        Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
        this.temp = strOptString;
        String strOptString2 = json.optString("condition", "Unknown");
        Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
        this.condition = strOptString2;
        this.city = json.optString("city", "") + ' ' + json.optString("state", "");
        String strOptString3 = json.optString("humidity", "--");
        Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
        this.humidity = strOptString3;
        String strOptString4 = json.optString("wind", "--");
        Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
        this.wind = strOptString4;
        String strOptString5 = json.optString("todayHi", "--");
        Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
        this.todayHi = strOptString5;
        String strOptString6 = json.optString("todayLo", "--");
        Intrinsics.checkNotNullExpressionValue(strOptString6, "optString(...)");
        this.todayLo = strOptString6;
    }

    private final void fetchFromNws() throws Throwable {
        try {
            JSONObject jSONObjectHttpGet = httpGet("https://api.weather.gov/points/35.0844,-106.6504");
            if (jSONObjectHttpGet == null) {
                return;
            }
            String string = jSONObjectHttpGet.getJSONObject("properties").getString("observationStations");
            Intrinsics.checkNotNull(string);
            JSONObject jSONObjectHttpGet2 = httpGet(string);
            if (jSONObjectHttpGet2 == null) {
                return;
            }
            JSONObject jSONObjectHttpGet3 = httpGet("https://api.weather.gov/stations/" + jSONObjectHttpGet2.getJSONArray("features").getJSONObject(0).getJSONObject("properties").getString("stationIdentifier") + "/observations/latest");
            if (jSONObjectHttpGet3 == null) {
                return;
            }
            JSONObject jSONObject = jSONObjectHttpGet3.getJSONObject("properties");
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("temperature");
            double dOptDouble = jSONObjectOptJSONObject != null ? jSONObjectOptJSONObject.optDouble("value", Double.NaN) : Double.NaN;
            if (!Double.isNaN(dOptDouble)) {
                this.temp = String.valueOf(Math.round(((dOptDouble * 9.0d) / 5.0d) + ((double) 32)));
            }
            String strOptString = jSONObject.optString("textDescription", "Unknown");
            Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
            this.condition = strOptString;
            this.city = "Albuquerque, NM";
            JSONObject jSONObjectOptJSONObject2 = jSONObject.optJSONObject("relativeHumidity");
            double dOptDouble2 = jSONObjectOptJSONObject2 != null ? jSONObjectOptJSONObject2.optDouble("value", Double.NaN) : Double.NaN;
            if (!Double.isNaN(dOptDouble2)) {
                StringBuilder sb = new StringBuilder();
                sb.append(Math.round(dOptDouble2));
                sb.append('%');
                this.humidity = sb.toString();
            }
            JSONObject jSONObjectOptJSONObject3 = jSONObject.optJSONObject("windSpeed");
            double dOptDouble3 = jSONObjectOptJSONObject3 != null ? jSONObjectOptJSONObject3.optDouble("value", Double.NaN) : Double.NaN;
            if (Double.isNaN(dOptDouble3)) {
                return;
            }
            this.wind = Math.round(dOptDouble3 * 0.621371d) + " mph";
        } catch (Exception e) {
            Log.e(TAG, "NWS fetch failed: " + e.getMessage());
        }
    }

    private final JSONObject httpGet(String urlStr) throws Throwable {
        Throwable th;
        HttpURLConnection httpURLConnection;
        JSONObject jSONObject = null;
        try {
            URLConnection uRLConnectionOpenConnection = new URL(urlStr).openConnection();
            Intrinsics.checkNotNull(uRLConnectionOpenConnection, "null cannot be cast to non-null type java.net.HttpURLConnection");
            httpURLConnection = (HttpURLConnection) uRLConnectionOpenConnection;
            try {
                httpURLConnection.setRequestMethod("GET");
                httpURLConnection.setRequestProperty(HttpHeaders.USER_AGENT, "OnThe8s/Auto");
                httpURLConnection.setRequestProperty(HttpHeaders.ACCEPT, "application/geo+json,application/json");
                httpURLConnection.setConnectTimeout(NanoHTTPD.SOCKET_READ_TIMEOUT);
                httpURLConnection.setReadTimeout(10000);
                if (httpURLConnection.getResponseCode() == 200) {
                    InputStream inputStream = httpURLConnection.getInputStream();
                    Intrinsics.checkNotNullExpressionValue(inputStream, "getInputStream(...)");
                    Reader inputStreamReader = new InputStreamReader(inputStream, Charsets.UTF_8);
                    jSONObject = new JSONObject(TextStreamsKt.readText(inputStreamReader instanceof BufferedReader ? (BufferedReader) inputStreamReader : new BufferedReader(inputStreamReader, 8192)));
                }
            } catch (Exception unused) {
                if (httpURLConnection != null) {
                }
                return jSONObject;
            } catch (Throwable th2) {
                th = th2;
                if (httpURLConnection != null) {
                    httpURLConnection.disconnect();
                }
                throw th;
            }
        } catch (Exception unused2) {
            httpURLConnection = null;
        } catch (Throwable th3) {
            th = th3;
            httpURLConnection = null;
        }
        httpURLConnection.disconnect();
        return jSONObject;
    }
}
