package com.weatherstartv;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import androidx.exifinterface.media.ExifInterface;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.Triple;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SolarArcView.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000<\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u00002\u00020\u0001B%\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010\u0011\u001a\u00020\u00122\u0006\u0010\u0013\u001a\u00020\u0007H\u0002J\u0010\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u0017H\u0014J\u0010\u0010\u0018\u001a\u00020\u00072\u0006\u0010\u0019\u001a\u00020\u0012H\u0002J\u0016\u0010\u001a\u001a\u00020\u00152\u0006\u0010\u001b\u001a\u00020\u00122\u0006\u0010\u001c\u001a\u00020\u0012R\u000e\u0010\t\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001d"}, d2 = {"Lcom/weatherstartv/SolarArcView;", "Landroid/view/View;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "currentMin", "dotPaint", "Landroid/graphics/Paint;", "glowPaint", "labelPaint", "sunriseMin", "sunsetMin", "trackPaint", "formatShort", "", "minutes", "onDraw", "", "canvas", "Landroid/graphics/Canvas;", "parseToMinutes", "t", "update", "sunrise", "sunset", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SolarArcView extends View {
    private int currentMin;
    private final Paint dotPaint;
    private final Paint glowPaint;
    private final Paint labelPaint;
    private int sunriseMin;
    private int sunsetMin;
    private final Paint trackPaint;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public SolarArcView(Context context) {
        this(context, null, 0, 6, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public SolarArcView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ SolarArcView(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SolarArcView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        Intrinsics.checkNotNullParameter(context, "context");
        this.sunriseMin = 360;
        this.sunsetMin = 1200;
        this.currentMin = 720;
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        this.trackPaint = paint;
        Paint paint2 = new Paint(1);
        paint2.setStyle(Paint.Style.FILL);
        this.glowPaint = paint2;
        Paint paint3 = new Paint(1);
        paint3.setStyle(Paint.Style.FILL);
        this.dotPaint = paint3;
        this.labelPaint = new Paint(1);
    }

    public final void update(String sunrise, String sunset) {
        Intrinsics.checkNotNullParameter(sunrise, "sunrise");
        Intrinsics.checkNotNullParameter(sunset, "sunset");
        this.sunriseMin = parseToMinutes(sunrise);
        this.sunsetMin = parseToMinutes(sunset);
        Calendar calendar = Calendar.getInstance();
        this.currentMin = (calendar.get(11) * 60) + calendar.get(12);
        postInvalidate();
    }

    private final int parseToMinutes(String t) {
        if (t.length() == 0) {
            return 360;
        }
        try {
            Date date = new SimpleDateFormat("h:mm a", Locale.US).parse(t);
            if (date == null) {
                return 360;
            }
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);
            return (calendar.get(11) * 60) + calendar.get(12);
        } catch (Exception unused) {
            return 360;
        }
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        int iArgb;
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        float width = getWidth();
        float height = getHeight();
        float f = width * 0.02f;
        float f2 = width - f;
        float f3 = height * 0.42f;
        float f4 = 0.12f * height;
        float fCoerceIn = f + (RangesKt.coerceIn((this.currentMin - this.sunriseMin) / RangesKt.coerceAtLeast(this.sunsetMin - this.sunriseMin, 60), 0.0f, 1.0f) * (f2 - f));
        int i = this.sunriseMin;
        int i2 = this.sunsetMin;
        int i3 = this.currentMin;
        boolean z = i <= i3 && i3 <= i2;
        this.trackPaint.setStrokeWidth(f4);
        if (WeatherDataCache.INSTANCE.getAuroraActive()) {
            this.trackPaint.setColor(Color.argb(60, 0, 255, 128));
        } else {
            this.trackPaint.setColor(Color.argb(40, 100, 130, 200));
        }
        canvas.drawLine(f, f3, f2, f3, this.trackPaint);
        this.trackPaint.setShader(new LinearGradient(f, f3, f2, f3, new int[]{Color.argb(55, 255, 130, 0), Color.argb(90, 255, 220, 60), Color.argb(110, 255, 245, 140), Color.argb(90, 255, 220, 60), Color.argb(55, 255, 100, 0)}, (float[]) null, Shader.TileMode.CLAMP));
        canvas.drawLine(f, f3, f2, f3, this.trackPaint);
        this.trackPaint.setShader(null);
        float f5 = 0.26f * height;
        if (z) {
            iArgb = Color.argb(230, 255, 228, 80);
        } else {
            Double doubleOrNull = StringsKt.toDoubleOrNull(WeatherDataCache.INSTANCE.getMoonIllumination());
            iArgb = Color.argb(RangesKt.coerceIn((int) (((double) 120) + (((doubleOrNull != null ? doubleOrNull.doubleValue() : 50.0d) / 100.0d) * ((double) 135))), 120, 255), 210, 230, 255);
        }
        Triple triple = new Triple(Integer.valueOf(Color.red(iArgb)), Integer.valueOf(Color.green(iArgb)), Integer.valueOf(Color.blue(iArgb)));
        this.glowPaint.setColor(Color.argb(28, ((Number) triple.getFirst()).intValue(), ((Number) triple.getSecond()).intValue(), ((Number) triple.getThird()).intValue()));
        canvas.drawCircle(fCoerceIn, f3, 2.4f * f5, this.glowPaint);
        this.glowPaint.setColor(Color.argb(60, ((Number) triple.getFirst()).intValue(), ((Number) triple.getSecond()).intValue(), ((Number) triple.getThird()).intValue()));
        canvas.drawCircle(fCoerceIn, f3, 1.55f * f5, this.glowPaint);
        this.dotPaint.setColor(iArgb);
        canvas.drawCircle(fCoerceIn, f3, f5, this.dotPaint);
        this.labelPaint.setTextSize(0.33f * height);
        this.labelPaint.setColor(Color.argb(140, 255, 200, 80));
        this.labelPaint.setTextAlign(Paint.Align.LEFT);
        float f6 = height - 1.0f;
        canvas.drawText(formatShort(this.sunriseMin), f + 2.0f, f6, this.labelPaint);
        this.labelPaint.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(formatShort(this.sunsetMin), f2 - 2.0f, f6, this.labelPaint);
    }

    private final String formatShort(int minutes) {
        int i;
        int i2 = minutes / 60;
        int i3 = minutes % 60;
        if (i2 == 0) {
            i = 12;
        } else {
            i = i2 > 12 ? i2 - 12 : i2;
        }
        String str = i2 < 12 ? ExifInterface.GPS_MEASUREMENT_IN_PROGRESS : "P";
        if (i3 == 0) {
            return i + str;
        }
        return i + ':' + StringsKt.padStart(String.valueOf(i3), 2, '0') + str;
    }
}
