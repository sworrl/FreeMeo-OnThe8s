package com.weatherstartv;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SolarEventOverlay.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\u0018\u00002\u00020\u0001:\u0001\u001eB%\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0019H\u0014J$\u0010\u001a\u001a\u00020\u00172\u0006\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u001b\u001a\u00020\u000e2\f\u0010\u001c\u001a\b\u0012\u0004\u0012\u00020\u00170\u001dR\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000b\u001a\u0004\u0018\u00010\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0013\u001a\u00020\u0014X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0015\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u001f"}, d2 = {"Lcom/weatherstartv/SolarEventOverlay;", "Landroid/view/View;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "animator", "Landroid/animation/ValueAnimator;", "handwriting", "Landroid/graphics/Typeface;", "headlineText", "", "kind", "Lcom/weatherstartv/SolarEventOverlay$Kind;", "paint", "Landroid/graphics/Paint;", "phase", "", "timeText", "onDraw", "", "canvas", "Landroid/graphics/Canvas;", "show", "time", "onDone", "Lkotlin/Function0;", "Kind", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SolarEventOverlay extends View {
    private ValueAnimator animator;
    private final Typeface handwriting;
    private String headlineText;
    private Kind kind;
    private final Paint paint;
    private float phase;
    private String timeText;

    /* JADX INFO: compiled from: SolarEventOverlay.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0004\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004¨\u0006\u0005"}, d2 = {"Lcom/weatherstartv/SolarEventOverlay$Kind;", "", "(Ljava/lang/String;I)V", "SUNRISE", "SUNSET", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum Kind {
        SUNRISE,
        SUNSET;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<Kind> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX INFO: compiled from: SolarEventOverlay.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[Kind.values().length];
            try {
                iArr[Kind.SUNRISE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[Kind.SUNSET.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public SolarEventOverlay(Context context) {
        this(context, null, 0, 6, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public SolarEventOverlay(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public /* synthetic */ SolarEventOverlay(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public SolarEventOverlay(Context context, AttributeSet attributeSet, int i) {
        Typeface typefaceCreateFromAsset;
        super(context, attributeSet, i);
        Intrinsics.checkNotNullParameter(context, "context");
        this.kind = Kind.SUNRISE;
        this.timeText = "";
        this.headlineText = "";
        try {
            typefaceCreateFromAsset = Typeface.createFromAsset(context.getAssets(), "fonts/Caveat.ttf");
        } catch (Exception unused) {
            typefaceCreateFromAsset = null;
        }
        this.handwriting = typefaceCreateFromAsset;
        this.paint = new Paint(3);
    }

    public final void show(Kind kind, String time, Function0<Unit> onDone) {
        String str;
        Intrinsics.checkNotNullParameter(kind, "kind");
        Intrinsics.checkNotNullParameter(time, "time");
        Intrinsics.checkNotNullParameter(onDone, "onDone");
        this.kind = kind;
        this.timeText = time;
        int i = WhenMappings.$EnumSwitchMapping$0[kind.ordinal()];
        if (i == 1) {
            str = "Good morning";
        } else {
            if (i != 2) {
                throw new NoWhenBranchMatchedException();
            }
            str = "Good evening";
        }
        this.headlineText = str;
        setAlpha(0.0f);
        setVisibility(0);
        bringToFront();
        animate().alpha(1.0f).setDuration(550L).start();
        ValueAnimator valueAnimator = this.animator;
        if (valueAnimator != null) {
            valueAnimator.cancel();
        }
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat.setDuration(9000L);
        valueAnimatorOfFloat.setInterpolator(new AccelerateDecelerateInterpolator());
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.weatherstartv.SolarEventOverlay$$ExternalSyntheticLambda0
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public final void onAnimationUpdate(ValueAnimator valueAnimator2) {
                SolarEventOverlay.show$lambda$1$lambda$0(this.f$0, valueAnimator2);
            }
        });
        valueAnimatorOfFloat.addListener(new SolarEventOverlay$show$1$2(this, onDone));
        valueAnimatorOfFloat.start();
        this.animator = valueAnimatorOfFloat;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void show$lambda$1$lambda$0(SolarEventOverlay this$0, ValueAnimator it) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(it, "it");
        Object animatedValue = it.getAnimatedValue();
        Intrinsics.checkNotNull(animatedValue, "null cannot be cast to non-null type kotlin.Float");
        this$0.phase = ((Float) animatedValue).floatValue();
        this$0.invalidate();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        LinearGradient linearGradient;
        float f;
        int i;
        String str;
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        float width = getWidth();
        float height = getHeight();
        if (width <= 0.0f || height <= 0.0f) {
            return;
        }
        int i2 = WhenMappings.$EnumSwitchMapping$0[this.kind.ordinal()];
        if (i2 == 1) {
            linearGradient = new LinearGradient(0.0f, 0.0f, 0.0f, height, new int[]{-14800558, -2065862, -339829, -2336}, new float[]{0.0f, 0.5f, 0.78f, 1.0f}, Shader.TileMode.CLAMP);
        } else {
            if (i2 != 2) {
                throw new NoWhenBranchMatchedException();
            }
            linearGradient = new LinearGradient(0.0f, 0.0f, 0.0f, height, new int[]{-14017718, -5158258, -1548729, -11894}, new float[]{0.0f, 0.42f, 0.72f, 1.0f}, Shader.TileMode.CLAMP);
        }
        this.paint.setShader(linearGradient);
        canvas.drawRect(0.0f, 0.0f, width, height, this.paint);
        this.paint.setShader(null);
        float f2 = height * 0.62f;
        float f3 = height * 0.14f;
        float f4 = height * 0.4f;
        int i3 = WhenMappings.$EnumSwitchMapping$0[this.kind.ordinal()];
        if (i3 == 1) {
            f = (f2 + f4) - (this.phase * f4);
        } else {
            if (i3 != 2) {
                throw new NoWhenBranchMatchedException();
            }
            f = (f2 - f4) + (this.phase * f4);
        }
        float f5 = f;
        float f6 = width * 0.5f;
        float f7 = 4.2f * f3;
        this.paint.setShader(new RadialGradient(f6, f5, f7, new int[]{-8054, 1728030768, 0}, new float[]{0.0f, 0.55f, 1.0f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(f6, f5, f7, this.paint);
        this.paint.setShader(null);
        Paint paint = this.paint;
        int i4 = WhenMappings.$EnumSwitchMapping$0[this.kind.ordinal()];
        if (i4 == 1) {
            i = -10160;
        } else {
            if (i4 != 2) {
                throw new NoWhenBranchMatchedException();
            }
            i = -36544;
        }
        paint.setColor(i);
        canvas.drawCircle(f6, f5, f3, this.paint);
        Paint paint2 = new Paint(1);
        paint2.setColor(1442840575);
        paint2.setStrokeWidth(0.006f * height);
        int i5 = 0;
        while (i5 < 12) {
            float f8 = this.phase;
            float f9 = 1.25f * f3;
            double d = ((((i5 * 360.0f) / 12) + (60.0f * f8)) * 3.1415927f) / 180.0f;
            float fSin = ((((float) Math.sin((3.0d * d) + (((double) f8) * 6.0d))) * 0.4f) + 1.8f) * f3;
            Paint paint3 = paint2;
            canvas.drawLine((((float) Math.cos(d)) * f9) + f6, (f9 * ((float) Math.sin(d))) + f5, (((float) Math.cos(d)) * fSin) + f6, f5 + (fSin * ((float) Math.sin(d))), paint3);
            i5++;
            paint2 = paint3;
        }
        Paint paint4 = new Paint();
        float f10 = height * 0.78f;
        paint4.setShader(new LinearGradient(0.0f, f10, 0.0f, height, new int[]{0, -1442840576}, (float[]) null, Shader.TileMode.CLAMP));
        canvas.drawRect(0.0f, f10, width, height, paint4);
        Paint paint5 = new Paint(1);
        paint5.setColor(-1);
        paint5.setTextSize(height * 0.11f);
        Typeface typefaceCreate = this.handwriting;
        if (typefaceCreate == null) {
            typefaceCreate = Typeface.create("cursive", 1);
        }
        paint5.setTypeface(typefaceCreate);
        paint5.setTextAlign(Paint.Align.CENTER);
        paint5.setShadowLayer(10.0f, 0.0f, 3.0f, -1728053248);
        canvas.drawText(this.headlineText, f6, height * 0.86f, paint5);
        Paint paint6 = new Paint(1);
        paint6.setColor(-4148);
        paint6.setTextSize(height * 0.06f);
        Typeface typefaceCreate2 = this.handwriting;
        if (typefaceCreate2 == null) {
            typefaceCreate2 = Typeface.create("sans-serif-light", 0);
        }
        paint6.setTypeface(typefaceCreate2);
        paint6.setTextAlign(Paint.Align.CENTER);
        paint6.setLetterSpacing(0.1f);
        paint6.setShadowLayer(6.0f, 0.0f, 2.0f, -2013265920);
        int i6 = WhenMappings.$EnumSwitchMapping$0[this.kind.ordinal()];
        if (i6 == 1) {
            str = "Sunrise · " + this.timeText;
        } else {
            if (i6 != 2) {
                throw new NoWhenBranchMatchedException();
            }
            str = "Sunset · " + this.timeText;
        }
        canvas.drawText(str, f6, height * 0.95f, paint6);
    }
}
