package com.weatherstartv;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import com.google.android.gms.location.DeviceOrientationRequest;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SolarEventOverlay.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000E\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006*\u0001\u0010\u0018\u00002\u00020\u0001B5\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u000e\u0010\u0006\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\b0\u0007\u0012\u000e\u0010\t\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\b0\u0007¢\u0006\u0002\u0010\nJ\b\u0010\u0012\u001a\u00020\u0013H\u0002J\u0018\u0010\u0014\u001a\u00020\u00132\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u000eH\u0002J\u0010\u0010\u0018\u001a\u00020\u000e2\u0006\u0010\u0019\u001a\u00020\bH\u0002J\u0006\u0010\u001a\u001a\u00020\u0013J\u0006\u0010\u001b\u001a\u00020\u0013R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0006\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\b0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\t\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\b0\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0011¨\u0006\u001c"}, d2 = {"Lcom/weatherstartv/SolarEventScheduler;", "", "context", "Landroid/content/Context;", "overlay", "Lcom/weatherstartv/SolarEventOverlay;", "sunriseMins", "Lkotlin/Function0;", "", "sunsetMins", "(Landroid/content/Context;Lcom/weatherstartv/SolarEventOverlay;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;)V", "handler", "Landroid/os/Handler;", "lastFiredKey", "", "ticker", "com/weatherstartv/SolarEventScheduler$ticker$1", "Lcom/weatherstartv/SolarEventScheduler$ticker$1;", "check", "", "fire", "kind", "Lcom/weatherstartv/SolarEventOverlay$Kind;", "time", "formatTime", "mins", "start", "stop", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SolarEventScheduler {
    private final Context context;
    private final Handler handler;
    private volatile String lastFiredKey;
    private final SolarEventOverlay overlay;
    private final Function0<Integer> sunriseMins;
    private final Function0<Integer> sunsetMins;
    private final SolarEventScheduler$ticker$1 ticker;

    /* JADX WARN: Type inference failed for: r2v2, types: [com.weatherstartv.SolarEventScheduler$ticker$1] */
    public SolarEventScheduler(Context context, SolarEventOverlay overlay, Function0<Integer> sunriseMins, Function0<Integer> sunsetMins) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(overlay, "overlay");
        Intrinsics.checkNotNullParameter(sunriseMins, "sunriseMins");
        Intrinsics.checkNotNullParameter(sunsetMins, "sunsetMins");
        this.context = context;
        this.overlay = overlay;
        this.sunriseMins = sunriseMins;
        this.sunsetMins = sunsetMins;
        this.handler = new Handler(Looper.getMainLooper());
        this.ticker = new Runnable() { // from class: com.weatherstartv.SolarEventScheduler$ticker$1
            @Override // java.lang.Runnable
            public void run() {
                this.this$0.check();
                this.this$0.handler.postDelayed(this, 30000L);
            }
        };
        this.lastFiredKey = "";
    }

    public final void start() {
        this.handler.removeCallbacks(this.ticker);
        this.handler.postDelayed(this.ticker, DeviceOrientationRequest.OUTPUT_PERIOD_FAST);
    }

    public final void stop() {
        this.handler.removeCallbacks(this.ticker);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void check() {
        Calendar calendar = Calendar.getInstance();
        int i = (calendar.get(11) * 60) + calendar.get(12);
        String str = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
        Integer numInvoke = this.sunriseMins.invoke();
        if (numInvoke != null) {
            int iIntValue = numInvoke.intValue();
            Integer numInvoke2 = this.sunsetMins.invoke();
            if (numInvoke2 != null) {
                int iIntValue2 = numInvoke2.intValue();
                if (Math.abs(i - iIntValue) <= 2) {
                    String str2 = str + "-RISE";
                    if (Intrinsics.areEqual(str2, this.lastFiredKey)) {
                        return;
                    }
                    this.lastFiredKey = str2;
                    fire(SolarEventOverlay.Kind.SUNRISE, formatTime(iIntValue));
                    return;
                }
                if (Math.abs(i - iIntValue2) <= 2) {
                    String str3 = str + "-SET";
                    if (Intrinsics.areEqual(str3, this.lastFiredKey)) {
                        return;
                    }
                    this.lastFiredKey = str3;
                    fire(SolarEventOverlay.Kind.SUNSET, formatTime(iIntValue2));
                }
            }
        }
    }

    private final void fire(SolarEventOverlay.Kind kind, String time) {
        this.overlay.show(kind, time, new Function0<Unit>() { // from class: com.weatherstartv.SolarEventScheduler.fire.1
            /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
            public final void invoke2() {
            }

            @Override // kotlin.jvm.functions.Function0
            public /* bridge */ /* synthetic */ Unit invoke() {
                invoke2();
                return Unit.INSTANCE;
            }
        });
    }

    private final String formatTime(int mins) {
        int i = mins / 60;
        int i2 = mins % 60;
        String str = i >= 12 ? "PM" : "AM";
        if (i == 0) {
            i = 12;
        } else if (i > 12) {
            i -= 12;
        }
        return i + ':' + StringsKt.padStart(String.valueOf(i2), 2, '0') + ' ' + str;
    }
}
