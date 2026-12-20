package com.weatherstartv;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import androidx.core.text.util.LocalePreferences;
import java.util.Calendar;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: ClockOverlayDrawable.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000f\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0010\u0014\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0011\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0012\n\u0002\u0018\u0002\n\u0002\b\b\u0018\u00002\u00020\u0001B\u0005¢\u0006\u0002\u0010\u0002J \u00102\u001a\u0002032\u0006\u00104\u001a\u00020\u00102\u0006\u00105\u001a\u00020\t2\u0006\u00106\u001a\u00020\tH\u0002J \u00107\u001a\u0002032\u0006\u00104\u001a\u00020\u00102\u0006\u00105\u001a\u00020\t2\u0006\u00106\u001a\u00020\tH\u0002J\u0010\u00108\u001a\u0002032\u0006\u00109\u001a\u00020:H\u0016J \u0010;\u001a\u0002032\u0006\u00109\u001a\u00020:2\u0006\u00105\u001a\u00020\t2\u0006\u00106\u001a\u00020\tH\u0002J \u0010<\u001a\u0002032\u0006\u00109\u001a\u00020:2\u0006\u00105\u001a\u00020\t2\u0006\u00106\u001a\u00020\tH\u0002J \u0010=\u001a\u0002032\u0006\u00109\u001a\u00020:2\u0006\u00105\u001a\u00020\t2\u0006\u00106\u001a\u00020\tH\u0002J \u0010>\u001a\u0002032\u0006\u00109\u001a\u00020:2\u0006\u00105\u001a\u00020\t2\u0006\u00106\u001a\u00020\tH\u0002J \u0010?\u001a\u0002032\u0006\u00109\u001a\u00020:2\u0006\u00105\u001a\u00020\t2\u0006\u00106\u001a\u00020\tH\u0002J \u0010@\u001a\u0002032\u0006\u00109\u001a\u00020:2\u0006\u00105\u001a\u00020\t2\u0006\u00106\u001a\u00020\tH\u0002J \u0010A\u001a\u0002032\u0006\u00109\u001a\u00020:2\u0006\u00105\u001a\u00020\t2\u0006\u00106\u001a\u00020\tH\u0002J\u0018\u0010B\u001a\u0002032\u0006\u00105\u001a\u00020\t2\u0006\u00106\u001a\u00020\tH\u0002J\b\u0010C\u001a\u00020\u0004H\u0016J\u000e\u0010D\u001a\u0002032\u0006\u0010E\u001a\u00020\u0004J\u0010\u0010F\u001a\u0002032\u0006\u0010G\u001a\u00020\u0004H\u0016J\u0016\u0010H\u001a\u0002032\u0006\u0010I\u001a\u00020!2\u0006\u0010J\u001a\u00020!J\u0012\u0010K\u001a\u0002032\b\u0010L\u001a\u0004\u0018\u00010MH\u0016J\u001e\u0010N\u001a\u0002032\u0006\u0010O\u001a\u00020\u00042\u0006\u0010P\u001a\u00020\u00042\u0006\u0010Q\u001a\u00020\u0004J\u000e\u0010R\u001a\u0002032\u0006\u0010G\u001a\u00020\u0004J\u0006\u0010S\u001a\u000203J\u0006\u0010T\u001a\u000203R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0017\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u0004\u0018\u00010!X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010&\u001a\u0004\u0018\u00010!X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010'\u001a\u0004\u0018\u00010!X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010)\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010*\u001a\u00020\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010+\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010,\u001a\u0004\u0018\u00010!X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010-\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010.\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010/\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u00100\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u00101\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006U"}, d2 = {"Lcom/weatherstartv/ClockOverlayDrawable;", "Landroid/graphics/drawable/Drawable;", "()V", "accentColor", "", "bgRingPaint", "Landroid/graphics/Paint;", "borderPaint", "cachedCountdownH", "", "cachedCountdownPm", "Landroid/graphics/PathMeasure;", "cachedCountdownW", "cachedPatternDay", "cachedPatternH", "cachedPatternPath", "Landroid/graphics/Path;", "cachedPatternW", "currentMin", "dayOfWeek", "dayTrailPaint", "fillPaint", "frameCount", "headGlowPaint", "headPos", "", "huePhase", "", "iconPaint", "lastFrameTime", "", "lastIconSize", "moonBitmap", "Landroid/graphics/Bitmap;", "nightTrailPaint", "opacity", "patternPaint", "pulsePhase", "scaledMoonBitmap", "scaledSunBitmap", "shimmerPaint", "shimmerPath", "shimmerPhase", "shimmerWrapPath", "sunBitmap", "sunriseMin", "sunsetMin", "trailGlowPaint", "trailPath", "trailWrap", "buildDiamondPath", "", "path", "w", "h", "buildHoundstoothPath", "draw", "canvas", "Landroid/graphics/Canvas;", "drawBasketweave", "drawCrosshatch", "drawDiagonalPinstripe", "drawDiamonds", "drawHerringbone", "drawHoneycomb", "drawHoundstooth", "ensurePatternCached", "getOpacity", "setAccentColor", "color", "setAlpha", "alpha", "setBitmaps", LocalePreferences.FirstDayOfWeek.SUNDAY, "moon", "setColorFilter", "colorFilter", "Landroid/graphics/ColorFilter;", "setDayProgress", "current", "sunrise", "sunset", "setOverlayOpacity", "tick", "updateDay", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class ClockOverlayDrawable extends Drawable {
    private int accentColor;
    private final Paint bgRingPaint;
    private final Paint borderPaint;
    private float cachedCountdownH;
    private PathMeasure cachedCountdownPm;
    private float cachedCountdownW;
    private int cachedPatternDay;
    private float cachedPatternH;
    private Path cachedPatternPath;
    private float cachedPatternW;
    private int dayOfWeek;
    private final Paint dayTrailPaint;
    private final Paint fillPaint;
    private int frameCount;
    private final Paint headGlowPaint;
    private double huePhase;
    private final Paint iconPaint;
    private long lastFrameTime;
    private int lastIconSize;
    private Bitmap moonBitmap;
    private final Paint nightTrailPaint;
    private int opacity;
    private final Paint patternPaint;
    private double pulsePhase;
    private Bitmap scaledMoonBitmap;
    private Bitmap scaledSunBitmap;
    private final Paint shimmerPaint;
    private final Path shimmerPath;
    private double shimmerPhase;
    private final Path shimmerWrapPath;
    private Bitmap sunBitmap;
    private final Paint trailGlowPaint;
    private int currentMin = 720;
    private int sunriseMin = 360;
    private int sunsetMin = 1080;
    private final Path trailPath = new Path();
    private final Path trailWrap = new Path();
    private final float[] headPos = new float[2];

    private static final float draw$minToLen(float f, float f2, int i) {
        return f + ((i / 1440.0f) * f2);
    }

    @Override // android.graphics.drawable.Drawable
    public int getOpacity() {
        return -3;
    }

    public ClockOverlayDrawable() {
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(7.0f);
        this.dayTrailPaint = paint;
        Paint paint2 = new Paint(1);
        paint2.setStyle(Paint.Style.STROKE);
        paint2.setStrokeCap(Paint.Cap.ROUND);
        paint2.setStrokeWidth(7.0f);
        this.nightTrailPaint = paint2;
        Paint paint3 = new Paint(1);
        paint3.setStyle(Paint.Style.STROKE);
        paint3.setStrokeCap(Paint.Cap.ROUND);
        paint3.setStrokeWidth(16.0f);
        this.trailGlowPaint = paint3;
        Paint paint4 = new Paint(1);
        paint4.setStyle(Paint.Style.STROKE);
        paint4.setStrokeWidth(3.0f);
        this.bgRingPaint = paint4;
        Paint paint5 = new Paint(1);
        paint5.setStyle(Paint.Style.FILL);
        this.headGlowPaint = paint5;
        this.iconPaint = new Paint(1);
        Paint paint6 = new Paint(1);
        paint6.setStyle(Paint.Style.FILL);
        this.fillPaint = paint6;
        Paint paint7 = new Paint(1);
        paint7.setStyle(Paint.Style.STROKE);
        paint7.setStrokeCap(Paint.Cap.ROUND);
        this.borderPaint = paint7;
        Paint paint8 = new Paint(1);
        paint8.setStyle(Paint.Style.STROKE);
        paint8.setStrokeCap(Paint.Cap.ROUND);
        paint8.setStrokeWidth(9.0f);
        this.shimmerPaint = paint8;
        this.shimmerPath = new Path();
        this.shimmerWrapPath = new Path();
        Paint paint9 = new Paint(1);
        paint9.setStyle(Paint.Style.STROKE);
        paint9.setStrokeWidth(1.0f);
        this.patternPaint = paint9;
        this.accentColor = Color.parseColor("#FFD54F");
        this.opacity = 220;
        this.dayOfWeek = Calendar.getInstance().get(7) - 1;
        this.lastFrameTime = System.currentTimeMillis();
        this.cachedPatternDay = -1;
    }

    public final void setDayProgress(int current, int sunrise, int sunset) {
        this.currentMin = RangesKt.coerceIn(current, 0, 1439);
        this.sunriseMin = RangesKt.coerceIn(sunrise, 0, 1439);
        this.sunsetMin = RangesKt.coerceIn(sunset, 0, 1439);
    }

    public final void setBitmaps(Bitmap sun, Bitmap moon) {
        Intrinsics.checkNotNullParameter(sun, "sun");
        Intrinsics.checkNotNullParameter(moon, "moon");
        this.sunBitmap = sun;
        this.moonBitmap = moon;
        this.scaledSunBitmap = null;
        this.scaledMoonBitmap = null;
        this.lastIconSize = 0;
        invalidateSelf();
    }

    public final void tick() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        double d = (jCurrentTimeMillis - this.lastFrameTime) / 1000.0d;
        this.lastFrameTime = jCurrentTimeMillis;
        double d2 = this.pulsePhase + (0.8d * d);
        this.pulsePhase = d2;
        double d3 = this.huePhase + (0.105d * d);
        this.huePhase = d3;
        double d4 = this.shimmerPhase + (d * 0.524d);
        this.shimmerPhase = d4;
        if (d2 > 6.283185307179586d) {
            this.pulsePhase = d2 - 6.283185307179586d;
        }
        if (d3 > 6.283185307179586d) {
            this.huePhase = d3 - 6.283185307179586d;
        }
        if (d4 > 6.283185307179586d) {
            this.shimmerPhase = d4 - 6.283185307179586d;
        }
        int i = this.frameCount + 1;
        this.frameCount = i;
        if (i % 3 == 0) {
            invalidateSelf();
        }
    }

    public final void setAccentColor(int color) {
        this.accentColor = color;
        invalidateSelf();
    }

    public final void setOverlayOpacity(int alpha) {
        this.opacity = RangesKt.coerceIn(alpha, 128, 255);
        invalidateSelf();
    }

    public final void updateDay() {
        this.dayOfWeek = Calendar.getInstance().get(7) - 1;
    }

    @Override // android.graphics.drawable.Drawable
    public void draw(Canvas canvas) {
        int i;
        int i2;
        int i3;
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        Rect bounds = getBounds();
        Intrinsics.checkNotNullExpressionValue(bounds, "getBounds(...)");
        float fWidth = bounds.width();
        float fHeight = bounds.height();
        float fSin = (((float) Math.sin(this.pulsePhase)) * 0.15f) + 1.0f;
        float fSin2 = (float) Math.sin(this.huePhase);
        this.fillPaint.setColor(Color.argb(this.opacity, RangesKt.coerceIn((int) (RangesKt.coerceIn(8 + (4 * fSin2), 2.0f, 16.0f) * fSin), 0, 255), RangesKt.coerceIn((int) (RangesKt.coerceIn(16 + ((-6) * fSin2), 6.0f, 28.0f) * fSin), 0, 255), RangesKt.coerceIn((int) (RangesKt.coerceIn(64 + (fSin2 * 12), 40.0f, 80.0f) * fSin), 0, 255)));
        RectF rectF = new RectF(bounds.left, bounds.top, bounds.right, bounds.bottom);
        canvas.drawRoundRect(rectF, 14.0f, 14.0f, this.fillPaint);
        int iCoerceIn = RangesKt.coerceIn((int) (20 * fSin), 10, 35);
        Paint paint = this.patternPaint;
        int i4 = this.accentColor;
        paint.setColor(Color.argb(iCoerceIn, (i4 >> 16) & 255, (i4 >> 8) & 255, i4 & 255));
        this.patternPaint.setStrokeWidth(1.2f);
        canvas.save();
        canvas.clipRect(rectF);
        switch (this.dayOfWeek) {
            case 0:
                drawDiamonds(canvas, fWidth, fHeight);
                break;
            case 1:
                drawHerringbone(canvas, fWidth, fHeight);
                break;
            case 2:
                drawCrosshatch(canvas, fWidth, fHeight);
                break;
            case 3:
                drawHoneycomb(canvas, fWidth, fHeight);
                break;
            case 4:
                drawHoundstooth(canvas, fWidth, fHeight);
                break;
            case 5:
                drawBasketweave(canvas, fWidth, fHeight);
                break;
            case 6:
                drawDiagonalPinstripe(canvas, fWidth, fHeight);
                break;
        }
        canvas.restore();
        int i5 = this.accentColor;
        int i6 = (i5 >> 16) & 255;
        int i7 = (i5 >> 8) & 255;
        int i8 = i5 & 255;
        float fSin3 = (float) Math.sin(this.pulsePhase);
        RectF rectF2 = new RectF(bounds.left + 2.5f, bounds.top + 2.5f, bounds.right - 2.5f, bounds.bottom - 2.5f);
        float fCoerceAtLeast = RangesKt.coerceAtLeast(11.5f, 2.0f);
        if (this.cachedCountdownPm == null || this.cachedCountdownW != fWidth || this.cachedCountdownH != fHeight) {
            Path path = new Path();
            path.addRoundRect(rectF2, fCoerceAtLeast, fCoerceAtLeast, Path.Direction.CW);
            this.cachedCountdownPm = new PathMeasure(path, false);
            this.cachedCountdownW = fWidth;
            this.cachedCountdownH = fHeight;
        }
        PathMeasure pathMeasure = this.cachedCountdownPm;
        Intrinsics.checkNotNull(pathMeasure);
        float length = pathMeasure.getLength();
        RectF rectF3 = new RectF(bounds.left + 7.0f, bounds.top + 7.0f, bounds.right - 7.0f, bounds.bottom - 7.0f);
        float fCoerceAtLeast2 = RangesKt.coerceAtLeast(7.0f, 2.0f);
        int iCoerceIn2 = RangesKt.coerceIn((int) (55 + (25 * fSin3)), 28, 80);
        this.borderPaint.setStrokeWidth(14.0f);
        this.borderPaint.setColor(Color.argb(iCoerceIn2, i6, i7, i8));
        canvas.drawRoundRect(rectF3, fCoerceAtLeast2, fCoerceAtLeast2, this.borderPaint);
        int iCoerceIn3 = RangesKt.coerceIn((int) (195 + (50 * fSin3)), 130, 245);
        this.borderPaint.setStrokeWidth(5.0f);
        this.borderPaint.setColor(Color.argb(iCoerceIn3, RangesKt.coerceIn((int) ((i6 * 0.7f) + 40.800003f), 0, 255), RangesKt.coerceIn((int) ((i7 * 0.5f) + 51.0f), 0, 255), RangesKt.coerceIn((int) (i8 * 0.3f), 0, 255)));
        canvas.drawRoundRect(rectF2, fCoerceAtLeast, fCoerceAtLeast, this.borderPaint);
        if (length > 0.0f) {
            float f = (float) ((this.shimmerPhase / 6.283185307179586d) * ((double) length));
            float f2 = (0.1f * length) + f;
            this.shimmerPath.reset();
            pathMeasure.getSegment(f, RangesKt.coerceAtMost(f2, length), this.shimmerPath, true);
            if (f2 > length) {
                this.shimmerWrapPath.reset();
                pathMeasure.getSegment(0.0f, f2 - length, this.shimmerWrapPath, true);
                this.shimmerPath.addPath(this.shimmerWrapPath);
            }
            this.shimmerPaint.setStrokeWidth(14.0f);
            this.shimmerPaint.setColor(Color.argb(50, i6, i7, i8));
            canvas.drawPath(this.shimmerPath, this.shimmerPaint);
            this.shimmerPaint.setStrokeWidth(7.0f);
            this.shimmerPaint.setColor(Color.argb(RangesKt.coerceIn((int) (170 + (40 * fSin3)), 120, 210), RangesKt.coerceAtMost(i6 + 70, 255), RangesKt.coerceAtMost(i7 + 40, 255), RangesKt.coerceAtMost(i8 + 10, 255)));
            canvas.drawPath(this.shimmerPath, this.shimmerPaint);
        }
        if (length > 0.0f) {
            float fCoerceAtLeast3 = RangesKt.coerceAtLeast((fWidth / 2.0f) - fCoerceAtLeast, 0.0f);
            int i9 = this.sunriseMin;
            int i10 = this.sunsetMin;
            int i11 = this.currentMin;
            boolean z = i9 <= i11 && i11 <= i10;
            this.bgRingPaint.setColor(Color.argb(28, 180, 180, 180));
            canvas.drawRoundRect(rectF2, fCoerceAtLeast, fCoerceAtLeast, this.bgRingPaint);
            float fDraw$minToLen = draw$minToLen(fCoerceAtLeast3, length, this.currentMin);
            if (this.currentMin > 0) {
                float fMin = Math.min(draw$minToLen(fCoerceAtLeast3, length, this.sunriseMin), fDraw$minToLen);
                this.nightTrailPaint.setColor(Color.argb(180, 90, 120, 220));
                this.trailGlowPaint.setColor(Color.argb(40, 90, 120, 220));
                i3 = 220;
                i2 = 180;
                i = 90;
                draw$drawSegment(length, this, pathMeasure, canvas, fCoerceAtLeast3, fMin, this.trailGlowPaint);
                draw$drawSegment(length, this, pathMeasure, canvas, fCoerceAtLeast3, fMin, this.nightTrailPaint);
            } else {
                i = 90;
                i2 = 180;
                i3 = 220;
            }
            int i12 = this.currentMin;
            int i13 = this.sunriseMin;
            if (i12 > i13) {
                float fDraw$minToLen2 = draw$minToLen(fCoerceAtLeast3, length, i13);
                float fMin2 = Math.min(draw$minToLen(fCoerceAtLeast3, length, this.sunsetMin), fDraw$minToLen);
                this.dayTrailPaint.setColor(Color.argb(200, 255, 195, 50));
                this.trailGlowPaint.setColor(Color.argb(50, 255, 195, 50));
                draw$drawSegment(length, this, pathMeasure, canvas, fDraw$minToLen2, fMin2, this.trailGlowPaint);
                draw$drawSegment(length, this, pathMeasure, canvas, fDraw$minToLen2, fMin2, this.dayTrailPaint);
            }
            int i14 = this.currentMin;
            int i15 = this.sunsetMin;
            if (i14 > i15) {
                float fDraw$minToLen3 = draw$minToLen(fCoerceAtLeast3, length, i15);
                this.nightTrailPaint.setColor(Color.argb(i2, i, 120, i3));
                this.trailGlowPaint.setColor(Color.argb(40, i, 120, i3));
                draw$drawSegment(length, this, pathMeasure, canvas, fDraw$minToLen3, fDraw$minToLen, this.trailGlowPaint);
                draw$drawSegment(length, this, pathMeasure, canvas, fDraw$minToLen3, fDraw$minToLen, this.nightTrailPaint);
            }
            pathMeasure.getPosTan(fDraw$minToLen % length, this.headPos, null);
            float[] fArr = this.headPos;
            float f3 = fArr[0];
            float f4 = fArr[1];
            int i16 = z ? 255 : 90;
            int i17 = z ? 195 : 120;
            int i18 = z ? 50 : 220;
            this.headGlowPaint.setColor(Color.argb(60, i16, i17, i18));
            canvas.drawCircle(f3, f4, 22.0f, this.headGlowPaint);
            this.headGlowPaint.setColor(Color.argb(30, i16, i17, i18));
            canvas.drawCircle(f3, f4, 30.0f, this.headGlowPaint);
            if ((z ? this.sunBitmap : this.moonBitmap) != null) {
                if (this.scaledSunBitmap == null || this.lastIconSize != 32) {
                    Bitmap bitmap = this.sunBitmap;
                    Intrinsics.checkNotNull(bitmap);
                    this.scaledSunBitmap = Bitmap.createScaledBitmap(bitmap, 32, 32, true);
                    Bitmap bitmap2 = this.moonBitmap;
                    Intrinsics.checkNotNull(bitmap2);
                    this.scaledMoonBitmap = Bitmap.createScaledBitmap(bitmap2, 32, 32, true);
                    this.lastIconSize = 32;
                }
                Bitmap bitmap3 = z ? this.scaledSunBitmap : this.scaledMoonBitmap;
                if (bitmap3 != null) {
                    float f5 = 32 / 2.0f;
                    canvas.drawBitmap(bitmap3, f3 - f5, f4 - f5, this.iconPaint);
                }
            }
        }
    }

    private static final void draw$drawSegment(float f, ClockOverlayDrawable clockOverlayDrawable, PathMeasure pathMeasure, Canvas canvas, float f2, float f3, Paint paint) {
        if (f3 <= f2) {
            return;
        }
        float f4 = f2 % f;
        float f5 = f3 % f;
        clockOverlayDrawable.trailPath.reset();
        if (f4 <= f5) {
            pathMeasure.getSegment(f4, f5, clockOverlayDrawable.trailPath, true);
        } else {
            pathMeasure.getSegment(f4, f, clockOverlayDrawable.trailPath, true);
            clockOverlayDrawable.trailWrap.reset();
            pathMeasure.getSegment(0.0f, f5, clockOverlayDrawable.trailWrap, true);
            clockOverlayDrawable.trailPath.addPath(clockOverlayDrawable.trailWrap);
        }
        canvas.drawPath(clockOverlayDrawable.trailPath, paint);
    }

    private final void ensurePatternCached(float w, float h) {
        if (this.cachedPatternDay == this.dayOfWeek && this.cachedPatternW == w && this.cachedPatternH == h && this.cachedPatternPath != null) {
            return;
        }
        Path path = new Path();
        int i = this.dayOfWeek;
        if (i == 0) {
            buildDiamondPath(path, w, h);
        } else if (i == 4) {
            buildHoundstoothPath(path, w, h);
        }
        this.cachedPatternPath = path;
        this.cachedPatternDay = this.dayOfWeek;
        this.cachedPatternW = w;
        this.cachedPatternH = h;
    }

    private final void buildDiamondPath(Path path, float w, float h) {
        for (float f = 0.0f; f < h + 24.0f; f += 24.0f) {
            float f2 = ((int) (f / 24.0f)) % 2 == 0 ? 0.0f : 12.0f;
            for (float f3 = 0.0f; f3 < w + 24.0f; f3 += 24.0f) {
                float f4 = f3 + f2;
                path.moveTo(f4, f - 12.0f);
                path.lineTo(f4 + 12.0f, f);
                path.lineTo(f4, f + 12.0f);
                path.lineTo(f4 - 12.0f, f);
                path.close();
            }
        }
    }

    private final void drawDiamonds(Canvas canvas, float w, float h) {
        ensurePatternCached(w, h);
        Path path = this.cachedPatternPath;
        if (path != null) {
            canvas.drawPath(path, this.patternPaint);
        }
    }

    private final void drawHerringbone(Canvas canvas, float w, float h) {
        float f = 0.0f;
        while (true) {
            float f2 = 16.0f * 2;
            if (f >= h + f2) {
                return;
            }
            int i = (int) (f / 16.0f);
            for (float f3 = 0.0f; f3 < w + f2; f3 += f2) {
                if (i % 2 == 0) {
                    float f4 = f3 + 16.0f;
                    float f5 = f3;
                    float f6 = f;
                    canvas.drawLine(f5, f6, f4, f - 8.0f, this.patternPaint);
                    canvas.drawLine(f5, f6, f4, f + 8.0f, this.patternPaint);
                } else {
                    float f7 = f3 + 16.0f;
                    float f8 = f3;
                    float f9 = f;
                    canvas.drawLine(f8, f9, f7, f + 8.0f, this.patternPaint);
                    canvas.drawLine(f8, f9, f7, f - 8.0f, this.patternPaint);
                }
            }
            f += 16.0f;
        }
    }

    private final void drawCrosshatch(Canvas canvas, float w, float h) {
        for (float f = 0.0f; f < w + h; f += 18.0f) {
            float f2 = f;
            canvas.drawLine(f, 0.0f, 0.0f, f2, this.patternPaint);
            canvas.drawLine(w - f, 0.0f, w, f2, this.patternPaint);
        }
    }

    private final void drawHoneycomb(Canvas canvas, float w, float h) {
        int i = 0;
        float f = 0.0f;
        while (f < h + 10.0f) {
            for (float f2 = i % 2 == 0 ? 0.0f : 9.0f; f2 < w + 10.0f; f2 += 18.0f) {
                canvas.drawCircle(f2, f, 6.0f, this.patternPaint);
            }
            f += 16.0f;
            i++;
        }
    }

    private final void buildHoundstoothPath(Path path, float w, float h) {
        for (float f = 0.0f; f < h + 14.0f; f += 14.0f) {
            for (float f2 = 0.0f; f2 < w + 14.0f; f2 += 14.0f) {
                int i = (((int) (f2 / 14.0f)) + ((int) (f / 14.0f))) % 3;
                if (i == 0) {
                    path.addRect(f2, f, f2 + 7.0f, f + 7.0f, Path.Direction.CW);
                }
                if (i == 1) {
                    float f3 = f2 + 7.0f;
                    path.moveTo(f3, f);
                    float f4 = 7.0f + f;
                    path.lineTo(f2 + 14.0f, f4);
                    path.lineTo(f3, f4);
                    path.close();
                }
            }
        }
    }

    private final void drawHoundstooth(Canvas canvas, float w, float h) {
        ensurePatternCached(w, h);
        this.patternPaint.setStyle(Paint.Style.FILL);
        Path path = this.cachedPatternPath;
        if (path != null) {
            canvas.drawPath(path, this.patternPaint);
        }
        this.patternPaint.setStyle(Paint.Style.STROKE);
    }

    private final void drawBasketweave(Canvas canvas, float w, float h) {
        for (float f = 0.0f; f < h + 20.0f; f += 20.0f) {
            int i = (int) (f / 20.0f);
            for (float f2 = 0.0f; f2 < w + 20.0f; f2 += 20.0f) {
                if (i % 2 == 0) {
                    float f3 = f + 5.0f;
                    float f4 = f2 + 20.0f;
                    float f5 = f2;
                    canvas.drawLine(f5, f3, f4, f3, this.patternPaint);
                    float f6 = f + 15.0f;
                    canvas.drawLine(f5, f6, f4, f6, this.patternPaint);
                } else {
                    float f7 = f2 + 5.0f;
                    float f8 = f + 20.0f;
                    float f9 = f;
                    canvas.drawLine(f7, f9, f7, f8, this.patternPaint);
                    float f10 = f2 + 15.0f;
                    canvas.drawLine(f10, f9, f10, f8, this.patternPaint);
                }
            }
        }
    }

    private final void drawDiagonalPinstripe(Canvas canvas, float w, float h) {
        for (float f = -h; f < w + h; f += 12.0f) {
            canvas.drawLine(f, 0.0f, f + h, h, this.patternPaint);
        }
    }

    @Override // android.graphics.drawable.Drawable
    public void setAlpha(int alpha) {
        this.fillPaint.setAlpha(alpha);
    }

    @Override // android.graphics.drawable.Drawable
    public void setColorFilter(ColorFilter colorFilter) {
        this.fillPaint.setColorFilter(colorFilter);
    }
}
