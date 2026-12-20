package com.weatherstartv;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.widget.FrameLayout;
import android.widget.ImageView;
import androidx.core.app.NotificationCompat;
import androidx.core.view.ViewCompat;
import com.google.android.gms.common.internal.ImagesContract;
import java.util.LinkedList;
import java.util.Random;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: OnThe8sTransitionView.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000x\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u000e\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u0000 62\u00020\u0001:\u00016B%\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ\u0010\u0010)\u001a\u00020\u001b2\u0006\u0010*\u001a\u00020+H\u0014J(\u0010,\u001a\u00020\u001b2\u0006\u0010-\u001a\u00020\u00072\u0006\u0010.\u001a\u00020\u00072\u0006\u0010/\u001a\u00020\u00072\u0006\u00100\u001a\u00020\u0007H\u0014J\u0014\u00101\u001a\u0004\u0018\u00010\u00182\b\u00102\u001a\u0004\u0018\u000103H\u0002J\u0010\u00104\u001a\u00020\u001b2\b\u00105\u001a\u0004\u0018\u000103R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0016\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\u0018X\u0082\u000e¢\u0006\u0002\n\u0000R\"\u0010\u0019\u001a\n\u0012\u0004\u0012\u00020\u001b\u0018\u00010\u001aX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u001c\u0010\u001d\"\u0004\b\u001e\u0010\u001fR\u000e\u0010 \u001a\u00020!X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\"\u001a\b\u0012\u0004\u0012\u00020$0#X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000¨\u00067"}, d2 = {"Lcom/weatherstartv/OnThe8sTransitionView;", "Landroid/widget/FrameLayout;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "badgePaint", "Landroid/graphics/Paint;", "badgeTextPaint", "bgImage", "Landroid/widget/ImageView;", "bottomGradPaint", "cachedH", "", "cachedW", "fallingLetters", "Lcom/weatherstartv/FallingLettersView;", "handler", "Landroid/os/Handler;", "italicPaint", "logoBitmap", "Landroid/graphics/Bitmap;", "onTransitionComplete", "Lkotlin/Function0;", "", "getOnTransitionComplete", "()Lkotlin/jvm/functions/Function0;", "setOnTransitionComplete", "(Lkotlin/jvm/functions/Function0;)V", "random", "Ljava/util/Random;", "recentPhotoIds", "Ljava/util/LinkedList;", "", "smallTextPaint", "superPaint", "textPaint", "vignettePaint", "dispatchDraw", "canvas", "Landroid/graphics/Canvas;", "onSizeChanged", "w", "h", "oldw", "oldh", "pickLandscapePhoto", NotificationCompat.CATEGORY_SERVICE, "Lcom/weatherstartv/GooglePhotosService;", "showTransition", "photosService", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class OnThe8sTransitionView extends FrameLayout {
    private static final long DISPLAY_DURATION = 5000;
    private static final int MAX_RECENT = 5;
    private static final String TAG = "OT8Transition";
    private final Paint badgePaint;
    private final Paint badgeTextPaint;
    private final ImageView bgImage;
    private final Paint bottomGradPaint;
    private float cachedH;
    private float cachedW;
    private final FallingLettersView fallingLetters;
    private final Handler handler;
    private final Paint italicPaint;
    private Bitmap logoBitmap;
    private Function0<Unit> onTransitionComplete;
    private final Random random;
    private final LinkedList<String> recentPhotoIds;
    private final Paint smallTextPaint;
    private final Paint superPaint;
    private final Paint textPaint;
    private final Paint vignettePaint;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public OnThe8sTransitionView(Context context) {
        this(context, null, 0, 6, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public OnThe8sTransitionView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public final Function0<Unit> getOnTransitionComplete() {
        return this.onTransitionComplete;
    }

    public final void setOnTransitionComplete(Function0<Unit> function0) {
        this.onTransitionComplete = function0;
    }

    public /* synthetic */ OnThe8sTransitionView(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public OnThe8sTransitionView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        Intrinsics.checkNotNullParameter(context, "context");
        this.handler = new Handler(Looper.getMainLooper());
        this.random = new Random();
        this.recentPhotoIds = new LinkedList<>();
        this.vignettePaint = new Paint();
        this.bottomGradPaint = new Paint();
        this.textPaint = new Paint(1);
        this.italicPaint = new Paint(1);
        this.smallTextPaint = new Paint(1);
        this.badgePaint = new Paint(1);
        this.badgeTextPaint = new Paint(1);
        this.superPaint = new Paint(1);
        setWillNotDraw(false);
        setBackgroundColor(ViewCompat.MEASURED_STATE_MASK);
        ImageView imageView = new ImageView(context);
        imageView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setAlpha(0.85f);
        this.bgImage = imageView;
        addView(imageView);
        FallingLettersView fallingLettersView = new FallingLettersView(context, null, 2, null);
        fallingLettersView.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        fallingLettersView.setAlpha(0.65f);
        this.fallingLetters = fallingLettersView;
        addView(fallingLettersView);
        try {
            this.logoBitmap = BitmapFactory.decodeStream(context.getAssets().open("branding/boot_logo_ot8.png"));
        } catch (Exception unused) {
        }
        Paint paint = this.italicPaint;
        paint.setColor(-1);
        paint.setTextSize(72.0f);
        paint.setTypeface(Typeface.create(Typeface.SERIF, 3));
        paint.setShadowLayer(8.0f, 0.0f, 3.0f, Color.parseColor("#88000000"));
        paint.setLetterSpacing(0.04f);
        Paint paint2 = this.textPaint;
        paint2.setColor(-1);
        paint2.setTextSize(52.0f);
        paint2.setTypeface(Typeface.create("sans-serif-condensed", 0));
        paint2.setShadowLayer(6.0f, 0.0f, 2.0f, Color.parseColor("#88000000"));
        Paint paint3 = this.superPaint;
        paint3.setColor(-1);
        paint3.setTextSize(34.0f);
        paint3.setTypeface(Typeface.create("sans-serif-condensed", 0));
        paint3.setShadowLayer(6.0f, 0.0f, 2.0f, Color.parseColor("#88000000"));
        Paint paint4 = this.smallTextPaint;
        paint4.setColor(Color.parseColor("#99FFFFFF"));
        paint4.setTextSize(14.0f);
        paint4.setTypeface(Typeface.create("sans-serif", 0));
        Paint paint5 = this.badgePaint;
        paint5.setColor(Color.parseColor("#1A3A7A"));
        paint5.setStyle(Paint.Style.FILL);
        Paint paint6 = this.badgeTextPaint;
        paint6.setColor(-1);
        paint6.setTextSize(14.0f);
        paint6.setTypeface(Typeface.create("sans-serif-condensed", 1));
        paint6.setTextAlign(Paint.Align.CENTER);
    }

    public final void showTransition(GooglePhotosService photosService) {
        Bitmap bitmapPickLandscapePhoto = pickLandscapePhoto(photosService);
        if (bitmapPickLandscapePhoto != null) {
            this.bgImage.setImageBitmap(bitmapPickLandscapePhoto);
        }
        setVisibility(0);
        setAlpha(0.0f);
        animate().alpha(1.0f).setDuration(600L).start();
        this.fallingLetters.post(new Runnable() { // from class: com.weatherstartv.OnThe8sTransitionView$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                OnThe8sTransitionView.showTransition$lambda$8(this.f$0);
            }
        });
        this.handler.postDelayed(new Runnable() { // from class: com.weatherstartv.OnThe8sTransitionView$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                OnThe8sTransitionView.showTransition$lambda$10(this.f$0);
            }
        }, 5000L);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showTransition$lambda$8(OnThe8sTransitionView this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.fallingLetters.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showTransition$lambda$10(final OnThe8sTransitionView this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.animate().alpha(0.0f).setDuration(600L).withEndAction(new Runnable() { // from class: com.weatherstartv.OnThe8sTransitionView$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                OnThe8sTransitionView.showTransition$lambda$10$lambda$9(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void showTransition$lambda$10$lambda$9(OnThe8sTransitionView this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.fallingLetters.stop();
        this$0.setVisibility(8);
        Function0<Unit> function0 = this$0.onTransitionComplete;
        if (function0 != null) {
            function0.invoke();
        }
    }

    private final Bitmap pickLandscapePhoto(GooglePhotosService service) {
        if (service == null || !service.hasPhotos()) {
            return null;
        }
        for (int i = 0; i < 10; i++) {
            Bitmap bitmapAdvanceToNext = service.advanceToNext();
            if (bitmapAdvanceToNext != null) {
                String strValueOf = String.valueOf(bitmapAdvanceToNext.hashCode());
                if (bitmapAdvanceToNext.getWidth() > bitmapAdvanceToNext.getHeight() && !this.recentPhotoIds.contains(strValueOf)) {
                    this.recentPhotoIds.add(strValueOf);
                    while (this.recentPhotoIds.size() > 5) {
                        this.recentPhotoIds.removeFirst();
                    }
                    return bitmapAdvanceToNext;
                }
            }
        }
        return service.getCurrentBitmap();
    }

    @Override // android.view.View
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        float f = w;
        float f2 = h;
        if (f == 0.0f || f2 == 0.0f) {
            return;
        }
        this.cachedW = f;
        this.cachedH = f2;
        this.vignettePaint.setShader(new RadialGradient(f / 2.0f, f2 / 2.0f, f * 0.7f, new int[]{0, 637534208, -1946157056}, new float[]{0.0f, 0.7f, 1.0f}, Shader.TileMode.CLAMP));
        this.bottomGradPaint.setShader(new LinearGradient(0.0f, f2 * 0.5f, 0.0f, f2, 0, 1929379840, Shader.TileMode.CLAMP));
    }

    @Override // android.view.ViewGroup, android.view.View
    protected void dispatchDraw(Canvas canvas) {
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        super.dispatchDraw(canvas);
        float width = getWidth();
        float height = getHeight();
        if (width == 0.0f || height == 0.0f) {
            return;
        }
        float f = getResources().getDisplayMetrics().density;
        canvas.drawRect(0.0f, 0.0f, width, height, this.vignettePaint);
        canvas.drawRect(0.0f, 0.0f, width, height, this.bottomGradPaint);
        this.italicPaint.setTextSize(62.0f * f);
        float f2 = 0.52f * width;
        float f3 = 0.48f * height;
        canvas.drawText(ImagesContract.LOCAL, f2, f3, this.italicPaint);
        this.textPaint.setTextSize(44.0f * f);
        float f4 = f3 + (56.0f * f);
        canvas.drawText("on the 8", f2, f4, this.textPaint);
        this.superPaint.setTextSize(28.0f * f);
        canvas.drawText("s", f2 + this.textPaint.measureText("on the 8") + (2.0f * f), f4 - (18.0f * f), this.superPaint);
        Bitmap bitmap = this.logoBitmap;
        if (bitmap != null) {
            float f5 = 64.0f * f;
            float width2 = (bitmap.getWidth() * f5) / bitmap.getHeight();
            float f6 = (width - width2) - (20.0f * f);
            float f7 = (height - f5) - (30.0f * f);
            float f8 = f5 + f7;
            canvas.drawBitmap(bitmap, new Rect(0, 0, bitmap.getWidth(), bitmap.getHeight()), new RectF(f6, f7, f6 + width2, f8), (Paint) null);
            this.smallTextPaint.setTextSize(12.0f * f);
            this.smallTextPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("falcontechnix.com", f6 + (width2 / 2), f8 + (f * 16.0f), this.smallTextPaint);
        }
    }
}
