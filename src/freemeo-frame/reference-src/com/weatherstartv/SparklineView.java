package com.weatherstartv;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import java.util.List;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.Typography;

/* JADX INFO: compiled from: SparklineView.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u00002\u00020\u0001B%\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010\u0019\u001a\u00020\u001a2\u0006\u0010\u001b\u001a\u00020\u001cH\u0014J\u001c\u0010\u001d\u001a\u00020\u001a2\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u00070\u00122\u0006\u0010\u001f\u001a\u00020\u0007J8\u0010\u001d\u001a\u00020\u001a2\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u00070\u00122\f\u0010 \u001a\b\u0012\u0004\u0012\u00020\u00070\u00122\f\u0010!\u001a\b\u0012\u0004\u0012\u00020\u00130\u00122\u0006\u0010\u001f\u001a\u00020\u0007R\u000e\u0010\t\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00130\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0017\u001a\b\u0012\u0004\u0012\u00020\u00070\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0018\u001a\b\u0012\u0004\u0012\u00020\u00070\u0012X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\""}, d2 = {"Lcom/weatherstartv/SparklineView;", "Landroid/view/View;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "accentColor", "barPaint", "Landroid/graphics/Paint;", "barRect", "Landroid/graphics/RectF;", "dotPaint", "hourPaint", "labelPaint", "labels", "", "", "linePaint", "linePath", "Landroid/graphics/Path;", "precip", "temps", "onDraw", "", "canvas", "Landroid/graphics/Canvas;", "update", "newTemps", "accent", "newPrecip", "newLabels", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SparklineView extends View {
    private int accentColor;
    private final Paint barPaint;
    private final RectF barRect;
    private final Paint dotPaint;
    private final Paint hourPaint;
    private final Paint labelPaint;
    private List<String> labels;
    private final Paint linePaint;
    private final Path linePath;
    private List<Integer> precip;
    private List<Integer> temps;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public SparklineView(Context context) {
        this(context, null, 0, 6, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public SparklineView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    private static final float onDraw$ix(float f, float f2, int i) {
        return f + (i * f2);
    }

    private static final float onDraw$iy(float f, int i, int i2, float f2, int i3) {
        return f + ((1.0f - ((i3 - i) / i2)) * f2);
    }

    public /* synthetic */ SparklineView(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SparklineView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        Intrinsics.checkNotNullParameter(context, "context");
        this.temps = CollectionsKt.emptyList();
        this.precip = CollectionsKt.emptyList();
        this.labels = CollectionsKt.emptyList();
        this.accentColor = Color.parseColor("#FFD54F");
        Paint paint = new Paint(1);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeCap(Paint.Cap.ROUND);
        this.linePaint = paint;
        Paint paint2 = new Paint(1);
        paint2.setStyle(Paint.Style.FILL);
        this.dotPaint = paint2;
        Paint paint3 = new Paint(1);
        paint3.setStyle(Paint.Style.FILL);
        this.barPaint = paint3;
        Paint paint4 = new Paint(1);
        paint4.setTextAlign(Paint.Align.CENTER);
        this.labelPaint = paint4;
        Paint paint5 = new Paint(1);
        paint5.setTextAlign(Paint.Align.CENTER);
        this.hourPaint = paint5;
        this.linePath = new Path();
        this.barRect = new RectF();
    }

    public final void update(List<Integer> newTemps, int accent) {
        Intrinsics.checkNotNullParameter(newTemps, "newTemps");
        update(newTemps, CollectionsKt.emptyList(), CollectionsKt.emptyList(), accent);
    }

    public final void update(List<Integer> newTemps, List<Integer> newPrecip, List<String> newLabels, int accent) {
        Intrinsics.checkNotNullParameter(newTemps, "newTemps");
        Intrinsics.checkNotNullParameter(newPrecip, "newPrecip");
        Intrinsics.checkNotNullParameter(newLabels, "newLabels");
        this.temps = newTemps;
        this.precip = newPrecip;
        this.labels = newLabels;
        this.accentColor = accent;
        postInvalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        if (this.temps.size() < 2) {
            return;
        }
        float width = getWidth();
        float height = getHeight();
        int size = this.temps.size();
        boolean z = this.labels.size() == size;
        int iIntValue = ((Number) CollectionsKt.minOrThrow((Iterable<Double>) this.temps)).intValue();
        int iCoerceAtLeast = RangesKt.coerceAtLeast(((Number) CollectionsKt.maxOrThrow((Iterable<Double>) this.temps)).intValue() - iIntValue, 1);
        float f = 0.03f * width;
        float f2 = z ? height * 0.24f : 0.0f;
        float f3 = f2 + (0.08f * height);
        float f4 = (height - f3) - (height * 0.3f);
        float f5 = (width - (2 * f)) / (size - 1);
        int iRed = Color.red(this.accentColor);
        int iGreen = Color.green(this.accentColor);
        int iBlue = Color.blue(this.accentColor);
        boolean z2 = z;
        if (this.precip.size() == size) {
            float f6 = 0.42f * f5;
            float f7 = f4 + (0.06f * height);
            int i = 0;
            while (i < size) {
                int i2 = size;
                int i3 = iIntValue;
                int i4 = iCoerceAtLeast;
                int iCoerceIn = RangesKt.coerceIn(this.precip.get(i).intValue(), 0, 100);
                if (iCoerceIn >= 10) {
                    float f8 = f6 / 2.0f;
                    float f9 = f3 + f4;
                    this.barRect.set(onDraw$ix(f, f5, i) - f8, f9 - ((iCoerceIn * f7) / 100.0f), onDraw$ix(f, f5, i) + f8, f9 + (0.02f * height));
                    this.barPaint.setColor(Color.argb(iCoerceIn + 40, 118, 213, 255));
                    float f10 = f6 * 0.3f;
                    canvas.drawRoundRect(this.barRect, f10, f10, this.barPaint);
                }
                i++;
                size = i2;
                iIntValue = i3;
                iCoerceAtLeast = i4;
                iGreen = iGreen;
                f3 = f3;
                f4 = f4;
            }
        }
        int i5 = size;
        int i6 = iGreen;
        int i7 = iIntValue;
        int i8 = iCoerceAtLeast;
        float f11 = f4;
        float f12 = f3;
        this.linePaint.setShader(new LinearGradient(f, 0.0f, width - f, 0.0f, new int[]{Color.argb(70, iRed, i6, iBlue), Color.argb(200, iRed, i6, iBlue), Color.argb(70, iRed, i6, iBlue)}, (float[]) null, Shader.TileMode.CLAMP));
        this.linePaint.setStrokeWidth(0.07f * height);
        this.linePath.reset();
        this.linePath.moveTo(onDraw$ix(f, f5, 0), onDraw$iy(f12, i7, i8, f11, this.temps.get(0).intValue()));
        int i9 = 1;
        while (i9 < i5) {
            this.linePath.lineTo(onDraw$ix(f, f5, i9), onDraw$iy(f12, i7, i8, f11, this.temps.get(i9).intValue()));
            i9++;
            f5 = f5;
        }
        float f13 = f5;
        canvas.drawPath(this.linePath, this.linePaint);
        this.linePaint.setShader(null);
        this.dotPaint.setColor(Color.argb(200, iRed, i6, iBlue));
        this.labelPaint.setTextSize(height * 0.24f);
        this.labelPaint.setColor(Color.argb(155, 255, 255, 255));
        for (int i10 = 0; i10 < i5; i10++) {
            canvas.drawCircle(onDraw$ix(f, f13, i10), onDraw$iy(f12, i7, i8, f11, this.temps.get(i10).intValue()), 0.065f * height, this.dotPaint);
            StringBuilder sb = new StringBuilder();
            sb.append(this.temps.get(i10).intValue());
            sb.append(Typography.degree);
            canvas.drawText(sb.toString(), onDraw$ix(f, f13, i10), height - (0.04f * height), this.labelPaint);
        }
        if (z2) {
            this.hourPaint.setTextSize(height * 0.19f);
            this.hourPaint.setColor(Color.argb(120, 255, 255, 255));
            for (int i11 = 0; i11 < i5; i11++) {
                Integer num = (Integer) CollectionsKt.getOrNull(this.precip, i11);
                int iIntValue2 = num != null ? num.intValue() : 0;
                String str = iIntValue2 >= 30 ? this.labels.get(i11) + ' ' + iIntValue2 + '%' : this.labels.get(i11);
                this.hourPaint.setColor(iIntValue2 >= 30 ? Color.argb(200, 118, 213, 255) : Color.argb(120, 255, 255, 255));
                canvas.drawText(str, onDraw$ix(f, f13, i11), 0.85f * f2, this.hourPaint);
            }
        }
    }
}
