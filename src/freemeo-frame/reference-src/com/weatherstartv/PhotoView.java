package com.weatherstartv;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Movie;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.util.Log;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.VelocityTracker;
import android.view.ViewConfiguration;
import android.view.ViewParent;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.OverScroller;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.core.app.NotificationCompat;
import java.io.InputStream;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.io.CloseableKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: PhotoView.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000¸\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0007\n\u0002\b\t\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0014\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\u0018\u0000 p2\u00020\u0001:\u0003opqB%\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\n\b\u0002\u0010\u0004\u001a\u0004\u0018\u00010\u0005\u0012\b\b\u0002\u0010\u0006\u001a\u00020\u0007¢\u0006\u0002\u0010\bJ(\u0010D\u001a\u00020*2\u0006\u0010E\u001a\u00020\u000e2\u0006\u0010F\u001a\u00020\u000e2\u0006\u0010G\u001a\u00020\u000e2\u0006\u0010H\u001a\u00020\u000eH\u0002J\b\u0010I\u001a\u00020*H\u0002J\b\u0010J\u001a\u00020*H\u0002J\u0006\u0010K\u001a\u00020*J\b\u0010L\u001a\u00020\u000eH\u0002J\u0018\u0010M\u001a\u00020*2\u0006\u0010N\u001a\u00020\u000e2\u0006\u0010O\u001a\u00020\u000eH\u0002J\n\u0010P\u001a\u0004\u0018\u00010QH\u0002J\u0010\u0010R\u001a\u00020*2\u0006\u0010S\u001a\u00020TH\u0014J0\u0010U\u001a\u00020*2\u0006\u0010V\u001a\u00020\"2\u0006\u0010W\u001a\u00020\u00072\u0006\u0010X\u001a\u00020\u00072\u0006\u0010Y\u001a\u00020\u00072\u0006\u0010Z\u001a\u00020\u0007H\u0014J \u0010[\u001a\u00020*2\u0006\u0010\\\u001a\u00020\u000e2\u0006\u0010G\u001a\u00020\u000e2\u0006\u0010H\u001a\u00020\u000eH\u0002J\u0010\u0010]\u001a\u00020\"2\u0006\u0010^\u001a\u00020_H\u0016J\b\u0010`\u001a\u00020\"H\u0016J\u0006\u0010a\u001a\u00020*J \u0010b\u001a\u00020*2\u0006\u0010c\u001a\u00020d2\u0006\u0010e\u001a\u00020\u00032\b\u0010f\u001a\u0004\u0018\u00010gJ\u0012\u0010h\u001a\u00020*2\b\u0010i\u001a\u0004\u0018\u00010jH\u0016J\u0018\u0010k\u001a\u00020*2\u0006\u0010l\u001a\u00020\u00072\u0006\u0010m\u001a\u00020\u0007H\u0002J\u0012\u0010n\u001a\u00020*2\b\u0010i\u001a\u0004\u0018\u00010jH\u0002R\u000e\u0010\t\u001a\u00020\u0007X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\r\u001a\u0004\u0018\u00010\u000eX\u0086\u000e¢\u0006\u0010\n\u0002\u0010\u0013\u001a\u0004\b\u000f\u0010\u0010\"\u0004\b\u0011\u0010\u0012R\u001e\u0010\u0014\u001a\u0004\u0018\u00010\u000eX\u0086\u000e¢\u0006\u0010\n\u0002\u0010\u0013\u001a\u0004\b\u0015\u0010\u0010\"\u0004\b\u0016\u0010\u0012R\u0014\u0010\u0017\u001a\b\u0018\u00010\u0018R\u00020\u0000X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001b\u001a\u0004\u0018\u00010\u001cX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020 X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010!\u001a\u00020\"X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010%\u001a\u00020&X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010'\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R(\u0010(\u001a\u0010\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020*\u0018\u00010)X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b+\u0010,\"\u0004\b-\u0010.R\"\u0010/\u001a\n\u0012\u0004\u0012\u00020*\u0018\u000100X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b1\u00102\"\u0004\b3\u00104R.\u00105\u001a\u0016\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020*\u0018\u000106X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b7\u00108\"\u0004\b9\u0010:R.\u0010;\u001a\u0016\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020*\u0018\u000106X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b<\u00108\"\u0004\b=\u0010:R\u000e\u0010>\u001a\u00020?X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010@\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010A\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010B\u001a\u0004\u0018\u00010CX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006r"}, d2 = {"Lcom/weatherstartv/PhotoView;", "Landroidx/appcompat/widget/AppCompatImageView;", "context", "Landroid/content/Context;", "attrs", "Landroid/util/AttributeSet;", "defStyleAttr", "", "(Landroid/content/Context;Landroid/util/AttributeSet;I)V", "activePointerId", "baseMatrix", "Landroid/graphics/Matrix;", "drawMatrix", "faceCenterX", "", "getFaceCenterX", "()Ljava/lang/Float;", "setFaceCenterX", "(Ljava/lang/Float;)V", "Ljava/lang/Float;", "faceCenterY", "getFaceCenterY", "setFaceCenterY", "flingRunner", "Lcom/weatherstartv/PhotoView$FlingRunnable;", "gestureDetector", "Landroid/view/GestureDetector;", "gifMovie", "Landroid/graphics/Movie;", "gifPaint", "Landroid/graphics/Paint;", "gifStartMs", "", "isDragging", "", "lastTouchX", "lastTouchY", "matrixValues", "", "minFlingVelocity", "onHorizontalFling", "Lkotlin/Function1;", "", "getOnHorizontalFling", "()Lkotlin/jvm/functions/Function1;", "setOnHorizontalFling", "(Lkotlin/jvm/functions/Function1;)V", "onPhotoLongPress", "Lkotlin/Function0;", "getOnPhotoLongPress", "()Lkotlin/jvm/functions/Function0;", "setOnPhotoLongPress", "(Lkotlin/jvm/functions/Function0;)V", "onPhotoTap", "Lkotlin/Function2;", "getOnPhotoTap", "()Lkotlin/jvm/functions/Function2;", "setOnPhotoTap", "(Lkotlin/jvm/functions/Function2;)V", "onViewDrag", "getOnViewDrag", "setOnViewDrag", "scaleDetector", "Landroid/view/ScaleGestureDetector;", "supplementaryMatrix", "touchSlop", "velocityTracker", "Landroid/view/VelocityTracker;", "animateZoom", "from", "to", "focusX", "focusY", "applyMatrix", "checkBoundsAndApply", "clearAnimatedGif", "currentScale", "cycleZoom", "x", "y", "getDisplayRect", "Landroid/graphics/RectF;", "onDraw", "canvas", "Landroid/graphics/Canvas;", "onLayout", "changed", "left", "top", "right", "bottom", "onScale", "scaleFactor", "onTouchEvent", NotificationCompat.CATEGORY_EVENT, "Landroid/view/MotionEvent;", "performClick", "resetZoom", "setAnimatedGif", "uri", "Landroid/net/Uri;", "ctx", "fallbackFirstFrame", "Landroid/graphics/Bitmap;", "setImageDrawable", "drawable", "Landroid/graphics/drawable/Drawable;", "startFling", "velocityX", "velocityY", "updateBaseMatrix", "AnimatedZoomRunnable", "Companion", "FlingRunnable", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PhotoView extends AppCompatImageView {
    private static final float MAX_SCALE = 3.5f;
    private static final float MID_SCALE = 2.0f;
    private static final float MIN_SCALE = 1.0f;
    private static final long ZOOM_DURATION_MS = 300;
    private int activePointerId;
    private final Matrix baseMatrix;
    private final Matrix drawMatrix;
    private Float faceCenterX;
    private Float faceCenterY;
    private FlingRunnable flingRunner;
    private final GestureDetector gestureDetector;
    private Movie gifMovie;
    private final Paint gifPaint;
    private long gifStartMs;
    private boolean isDragging;
    private float lastTouchX;
    private float lastTouchY;
    private final float[] matrixValues;
    private final float minFlingVelocity;
    private Function1<? super Float, Unit> onHorizontalFling;
    private Function0<Unit> onPhotoLongPress;
    private Function2<? super Float, ? super Float, Unit> onPhotoTap;
    private Function2<? super Float, ? super Float, Unit> onViewDrag;
    private final ScaleGestureDetector scaleDetector;
    private final Matrix supplementaryMatrix;
    private final float touchSlop;
    private VelocityTracker velocityTracker;

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public PhotoView(Context context) {
        this(context, null, 0, 6, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    /* JADX WARN: 'this' call moved to the top of the method (can break code semantics) */
    public PhotoView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0, 4, null);
        Intrinsics.checkNotNullParameter(context, "context");
    }

    public final Float getFaceCenterX() {
        return this.faceCenterX;
    }

    public final Float getFaceCenterY() {
        return this.faceCenterY;
    }

    public final Function1<Float, Unit> getOnHorizontalFling() {
        return this.onHorizontalFling;
    }

    public final Function0<Unit> getOnPhotoLongPress() {
        return this.onPhotoLongPress;
    }

    public final Function2<Float, Float, Unit> getOnPhotoTap() {
        return this.onPhotoTap;
    }

    public final Function2<Float, Float, Unit> getOnViewDrag() {
        return this.onViewDrag;
    }

    public final void setFaceCenterX(Float f) {
        this.faceCenterX = f;
    }

    public final void setFaceCenterY(Float f) {
        this.faceCenterY = f;
    }

    public final void setOnHorizontalFling(Function1<? super Float, Unit> function1) {
        this.onHorizontalFling = function1;
    }

    public final void setOnPhotoLongPress(Function0<Unit> function0) {
        this.onPhotoLongPress = function0;
    }

    public final void setOnPhotoTap(Function2<? super Float, ? super Float, Unit> function2) {
        this.onPhotoTap = function2;
    }

    public final void setOnViewDrag(Function2<? super Float, ? super Float, Unit> function2) {
        this.onViewDrag = function2;
    }

    public /* synthetic */ PhotoView(Context context, AttributeSet attributeSet, int i, int i2, DefaultConstructorMarker defaultConstructorMarker) {
        this(context, (i2 & 2) != 0 ? null : attributeSet, (i2 & 4) != 0 ? 0 : i);
    }

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    public PhotoView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        Intrinsics.checkNotNullParameter(context, "context");
        this.gifPaint = new Paint(3);
        this.baseMatrix = new Matrix();
        this.supplementaryMatrix = new Matrix();
        this.drawMatrix = new Matrix();
        this.matrixValues = new float[9];
        this.activePointerId = -1;
        setScaleType(ImageView.ScaleType.MATRIX);
        ViewConfiguration viewConfiguration = ViewConfiguration.get(context);
        this.touchSlop = viewConfiguration.getScaledTouchSlop();
        this.minFlingVelocity = viewConfiguration.getScaledMinimumFlingVelocity();
        this.scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() { // from class: com.weatherstartv.PhotoView.1
            @Override // android.view.ScaleGestureDetector.SimpleOnScaleGestureListener, android.view.ScaleGestureDetector.OnScaleGestureListener
            public boolean onScale(ScaleGestureDetector detector) {
                Intrinsics.checkNotNullParameter(detector, "detector");
                float scaleFactor = detector.getScaleFactor();
                if (Float.isNaN(scaleFactor) || Float.isInfinite(scaleFactor) || scaleFactor < 0.0f) {
                    return false;
                }
                PhotoView.this.onScale(scaleFactor, detector.getFocusX(), detector.getFocusY());
                return true;
            }
        });
        this.gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() { // from class: com.weatherstartv.PhotoView.2
            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
            public boolean onDoubleTap(MotionEvent e) {
                Intrinsics.checkNotNullParameter(e, "e");
                PhotoView.this.cycleZoom(e.getX(), e.getY());
                return true;
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnDoubleTapListener
            public boolean onSingleTapConfirmed(MotionEvent e) {
                Intrinsics.checkNotNullParameter(e, "e");
                PhotoView.this.performClick();
                Function2<Float, Float, Unit> onPhotoTap = PhotoView.this.getOnPhotoTap();
                if (onPhotoTap == null) {
                    return true;
                }
                onPhotoTap.invoke(Float.valueOf(e.getX() / PhotoView.this.getWidth()), Float.valueOf(e.getY() / PhotoView.this.getHeight()));
                return true;
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public void onLongPress(MotionEvent e) {
                Intrinsics.checkNotNullParameter(e, "e");
                Function0<Unit> onPhotoLongPress = PhotoView.this.getOnPhotoLongPress();
                if (onPhotoLongPress != null) {
                    onPhotoLongPress.invoke();
                }
            }

            @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
            public boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
                Intrinsics.checkNotNullParameter(e2, "e2");
                if (e1 == null) {
                    return false;
                }
                float x = e2.getX() - e1.getX();
                if (PhotoView.this.currentScale() > 1.01f || Math.abs(x) <= 80.0f || Math.max(Math.abs(velocityX), Math.abs(velocityY)) < PhotoView.this.minFlingVelocity) {
                    return false;
                }
                Function1<Float, Unit> onHorizontalFling = PhotoView.this.getOnHorizontalFling();
                if (onHorizontalFling == null) {
                    return true;
                }
                onHorizontalFling.invoke(Float.valueOf(x));
                return true;
            }
        });
    }

    public final void setAnimatedGif(Uri uri, Context ctx, Bitmap fallbackFirstFrame) {
        Movie movieDecodeStream;
        Intrinsics.checkNotNullParameter(uri, "uri");
        Intrinsics.checkNotNullParameter(ctx, "ctx");
        try {
            InputStream inputStreamOpenInputStream = ctx.getContentResolver().openInputStream(uri);
            if (inputStreamOpenInputStream != null) {
                InputStream inputStream = inputStreamOpenInputStream;
                try {
                    movieDecodeStream = Movie.decodeStream(inputStream);
                    CloseableKt.closeFinally(inputStream, null);
                } catch (Throwable th) {
                    try {
                        throw th;
                    } catch (Throwable th2) {
                        CloseableKt.closeFinally(inputStream, th);
                        throw th2;
                    }
                }
            } else {
                movieDecodeStream = null;
            }
            if (movieDecodeStream != null && movieDecodeStream.width() > 0 && movieDecodeStream.height() > 0) {
                this.gifMovie = movieDecodeStream;
                this.gifStartMs = SystemClock.uptimeMillis();
                setImageDrawable(null);
                setLayerType(1, null);
                invalidate();
                return;
            }
        } catch (Exception e) {
            Log.w("PhotoView", "GIF decode failed for " + uri + ": " + e.getMessage());
        }
        this.gifMovie = null;
        setLayerType(2, null);
        if (fallbackFirstFrame != null) {
            setImageBitmap(fallbackFirstFrame);
        }
    }

    public final void clearAnimatedGif() {
        if (this.gifMovie != null) {
            this.gifMovie = null;
            setLayerType(2, null);
            invalidate();
        }
    }

    @Override // android.widget.ImageView, android.view.View
    protected void onDraw(Canvas canvas) {
        Intrinsics.checkNotNullParameter(canvas, "canvas");
        Movie movie = this.gifMovie;
        if (movie == null) {
            super.onDraw(canvas);
            return;
        }
        movie.setTime((int) ((SystemClock.uptimeMillis() - this.gifStartMs) % ((long) (movie.duration() <= 0 ? 1000 : movie.duration()))));
        float fWidth = movie.width();
        float fHeight = movie.height();
        if (fWidth <= 0.0f || fHeight <= 0.0f) {
            return;
        }
        float fMin = Math.min(getWidth() / fWidth, getHeight() / fHeight);
        float width = (getWidth() - (fWidth * fMin)) / MID_SCALE;
        float height = (getHeight() - (fHeight * fMin)) / MID_SCALE;
        canvas.save();
        canvas.translate(width, height);
        canvas.scale(fMin, fMin);
        movie.draw(canvas, 0.0f, 0.0f, this.gifPaint);
        canvas.restore();
        postInvalidateDelayed(33L);
    }

    @Override // android.view.View
    public boolean performClick() {
        return super.performClick();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final float currentScale() {
        this.supplementaryMatrix.getValues(this.matrixValues);
        return this.matrixValues[0];
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void onScale(float scaleFactor, float focusX, float focusY) {
        float fCurrentScale = currentScale() * scaleFactor;
        if (fCurrentScale > MAX_SCALE || fCurrentScale < 0.9f) {
            return;
        }
        this.supplementaryMatrix.postScale(scaleFactor, scaleFactor, focusX, focusY);
        checkBoundsAndApply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void cycleZoom(float x, float y) {
        float f;
        float fCurrentScale = currentScale();
        if (fCurrentScale < 1.9f) {
            f = MID_SCALE;
        } else {
            f = fCurrentScale < 3.4f ? MAX_SCALE : MIN_SCALE;
        }
        animateZoom(fCurrentScale, f, x, y);
    }

    private final void animateZoom(float from, float to, float focusX, float focusY) {
        post(new AnimatedZoomRunnable(from, to, focusX, focusY));
    }

    private final void updateBaseMatrix(Drawable drawable) {
        if (drawable == null) {
            return;
        }
        float intrinsicWidth = drawable.getIntrinsicWidth();
        float intrinsicHeight = drawable.getIntrinsicHeight();
        if (intrinsicWidth <= 0.0f || intrinsicHeight <= 0.0f) {
            return;
        }
        this.baseMatrix.reset();
        float fMin = Math.min(getWidth() / intrinsicWidth, getHeight() / intrinsicHeight);
        float f = intrinsicWidth * fMin;
        float width = (getWidth() - f) / MID_SCALE;
        float f2 = intrinsicHeight * fMin;
        float height = (getHeight() - f2) / MID_SCALE;
        Float f3 = this.faceCenterX;
        Float f4 = this.faceCenterY;
        if (f4 != null && f2 > getHeight()) {
            height = RangesKt.coerceIn((getHeight() / MID_SCALE) - (f4.floatValue() * f2), getHeight() - f2, 0.0f);
        }
        if (f3 != null && f > getWidth()) {
            width = RangesKt.coerceIn((getWidth() / MID_SCALE) - (f3.floatValue() * f), getWidth() - f, 0.0f);
        }
        this.baseMatrix.postScale(fMin, fMin);
        this.baseMatrix.postTranslate(width, height);
    }

    private final RectF getDisplayRect() {
        Drawable drawable = getDrawable();
        if (drawable == null) {
            return null;
        }
        this.drawMatrix.set(this.baseMatrix);
        this.drawMatrix.postConcat(this.supplementaryMatrix);
        RectF rectF = new RectF(0.0f, 0.0f, drawable.getIntrinsicWidth(), drawable.getIntrinsicHeight());
        this.drawMatrix.mapRect(rectF);
        return rectF;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:18:0x0042  */
    /* JADX WARN: Code duplicated, block: B:20:0x004d  */
    /* JADX WARN: Code duplicated, block: B:22:0x0053  */
    /* JADX WARN: Code duplicated, block: B:23:0x0057  */
    /* JADX WARN: Code duplicated, block: B:25:0x005d  */
    public final void checkBoundsAndApply() {
        float f;
        float f2;
        float f3;
        RectF displayRect = getDisplayRect();
        if (displayRect == null) {
            return;
        }
        float width = getWidth();
        float height = getHeight();
        float f4 = 0.0f;
        if (displayRect.height() <= height) {
            height = (height - displayRect.height()) / MID_SCALE;
            f2 = displayRect.top;
        } else {
            if (displayRect.top > 0.0f) {
                f = -displayRect.top;
            } else if (displayRect.bottom < height) {
                f2 = displayRect.bottom;
            } else {
                f = 0.0f;
            }
            if (displayRect.width() <= width) {
                width = (width - displayRect.width()) / MID_SCALE;
                f3 = displayRect.left;
            } else {
                if (displayRect.left > 0.0f) {
                    f4 = -displayRect.left;
                } else if (displayRect.right < width) {
                    f3 = displayRect.right;
                }
                this.supplementaryMatrix.postTranslate(f4, f);
                applyMatrix();
            }
            f4 = width - f3;
            this.supplementaryMatrix.postTranslate(f4, f);
            applyMatrix();
        }
        f = height - f2;
        if (displayRect.width() <= width) {
            width = (width - displayRect.width()) / MID_SCALE;
            f3 = displayRect.left;
        } else {
            if (displayRect.left > 0.0f) {
                f4 = -displayRect.left;
            } else if (displayRect.right < width) {
                f3 = displayRect.right;
            }
            this.supplementaryMatrix.postTranslate(f4, f);
            applyMatrix();
        }
        f4 = width - f3;
        this.supplementaryMatrix.postTranslate(f4, f);
        applyMatrix();
    }

    private final void applyMatrix() {
        this.drawMatrix.set(this.baseMatrix);
        this.drawMatrix.postConcat(this.supplementaryMatrix);
        setImageMatrix(this.drawMatrix);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        VelocityTracker velocityTracker;
        ViewParent parent;
        Intrinsics.checkNotNullParameter(event, "event");
        this.scaleDetector.onTouchEvent(event);
        this.gestureDetector.onTouchEvent(event);
        int actionMasked = event.getActionMasked();
        if (actionMasked == 0) {
            this.activePointerId = event.getPointerId(0);
            VelocityTracker velocityTrackerObtain = VelocityTracker.obtain();
            this.velocityTracker = velocityTrackerObtain;
            if (velocityTrackerObtain != null) {
                velocityTrackerObtain.addMovement(event);
            }
            this.lastTouchX = event.getX();
            this.lastTouchY = event.getY();
            this.isDragging = false;
            FlingRunnable flingRunnable = this.flingRunner;
            if (flingRunnable != null) {
                removeCallbacks(flingRunnable);
            }
            ViewParent parent2 = getParent();
            if (parent2 != null) {
                parent2.requestDisallowInterceptTouchEvent(true);
            }
        } else if (actionMasked == 1) {
            if (this.isDragging && (velocityTracker = this.velocityTracker) != null) {
                velocityTracker.addMovement(event);
                velocityTracker.computeCurrentVelocity(1000);
                float xVelocity = velocityTracker.getXVelocity();
                float yVelocity = velocityTracker.getYVelocity();
                if (Math.max(Math.abs(xVelocity), Math.abs(yVelocity)) >= this.minFlingVelocity) {
                    startFling(-((int) xVelocity), -((int) yVelocity));
                }
            }
            VelocityTracker velocityTracker2 = this.velocityTracker;
            if (velocityTracker2 != null) {
                velocityTracker2.recycle();
            }
            this.velocityTracker = null;
            this.activePointerId = -1;
        } else if (actionMasked == 2) {
            int iFindPointerIndex = event.findPointerIndex(this.activePointerId);
            if (iFindPointerIndex < 0) {
                return true;
            }
            float x = event.getX(iFindPointerIndex);
            float y = event.getY(iFindPointerIndex);
            float f = x - this.lastTouchX;
            float f2 = y - this.lastTouchY;
            if (!this.isDragging) {
                this.isDragging = Math.sqrt((double) ((f * f) + (f2 * f2))) >= ((double) this.touchSlop);
            }
            if (this.isDragging && !this.scaleDetector.isInProgress()) {
                this.supplementaryMatrix.postTranslate(f, f2);
                checkBoundsAndApply();
                Function2<? super Float, ? super Float, Unit> function2 = this.onViewDrag;
                if (function2 != null) {
                    function2.invoke(Float.valueOf(f), Float.valueOf(f2));
                }
                if (currentScale() <= 1.01f && (parent = getParent()) != null) {
                    parent.requestDisallowInterceptTouchEvent(false);
                }
            }
            this.lastTouchX = x;
            this.lastTouchY = y;
            VelocityTracker velocityTracker3 = this.velocityTracker;
            if (velocityTracker3 != null) {
                velocityTracker3.addMovement(event);
            }
        } else if (actionMasked == 3) {
            VelocityTracker velocityTracker4 = this.velocityTracker;
            if (velocityTracker4 != null) {
                velocityTracker4.recycle();
            }
            this.velocityTracker = null;
            this.activePointerId = -1;
        } else if (actionMasked == 6) {
            int actionIndex = event.getActionIndex();
            if (event.getPointerId(actionIndex) == this.activePointerId) {
                int i = actionIndex == 0 ? 1 : 0;
                this.activePointerId = event.getPointerId(i);
                this.lastTouchX = event.getX(i);
                this.lastTouchY = event.getY(i);
            }
        }
        return true;
    }

    private final void startFling(int velocityX, int velocityY) {
        int i;
        int iRound;
        int i2;
        int iRound2;
        RectF displayRect = getDisplayRect();
        if (displayRect == null) {
            return;
        }
        Context context = getContext();
        Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
        FlingRunnable flingRunnable = new FlingRunnable(this, context);
        this.flingRunner = flingRunnable;
        int iRound3 = Math.round(-displayRect.left);
        int iRound4 = Math.round(-displayRect.top);
        float width = getWidth();
        float height = getHeight();
        if (width < displayRect.width()) {
            iRound = Math.round(displayRect.width() - width);
            i = 0;
        } else {
            i = iRound3;
            iRound = i;
        }
        if (height < displayRect.height()) {
            iRound2 = Math.round(displayRect.height() - height);
            i2 = 0;
        } else {
            i2 = iRound4;
            iRound2 = i2;
        }
        if (iRound3 != iRound || iRound4 != iRound2) {
            flingRunnable.fling(iRound3, iRound4, velocityX, velocityY, i, iRound, i2, iRound2);
        }
        post(flingRunnable);
    }

    @Override // androidx.appcompat.widget.AppCompatImageView, android.widget.ImageView
    public void setImageDrawable(Drawable drawable) {
        super.setImageDrawable(drawable);
        this.supplementaryMatrix.reset();
        updateBaseMatrix(drawable);
        applyMatrix();
    }

    @Override // android.view.View
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (getDrawable() == null || getWidth() <= 0 || getHeight() <= 0) {
            return;
        }
        updateBaseMatrix(getDrawable());
        applyMatrix();
    }

    public final void resetZoom() {
        this.supplementaryMatrix.reset();
        applyMatrix();
    }

    /* JADX INFO: compiled from: PhotoView.kt */
    @Metadata(d1 = {"\u0000$\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0002\n\u0000\b\u0082\u0004\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003¢\u0006\u0002\u0010\u0007J\b\u0010\f\u001a\u00020\rH\u0016R\u000e\u0010\u0005\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u000e"}, d2 = {"Lcom/weatherstartv/PhotoView$AnimatedZoomRunnable;", "Ljava/lang/Runnable;", "startScale", "", "targetScale", "focalX", "focalY", "(Lcom/weatherstartv/PhotoView;FFFF)V", "interpolator", "Landroid/view/animation/AccelerateDecelerateInterpolator;", "startTime", "", "run", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class AnimatedZoomRunnable implements Runnable {
        private final float focalX;
        private final float focalY;
        private final float startScale;
        private final float targetScale;
        private final long startTime = System.currentTimeMillis();
        private final AccelerateDecelerateInterpolator interpolator = new AccelerateDecelerateInterpolator();

        public AnimatedZoomRunnable(float f, float f2, float f3, float f4) {
            this.startScale = f;
            this.targetScale = f2;
            this.focalX = f3;
            this.focalY = f4;
        }

        @Override // java.lang.Runnable
        public void run() {
            float fMin = Math.min(PhotoView.MIN_SCALE, (System.currentTimeMillis() - this.startTime) / 300.0f);
            float interpolation = this.interpolator.getInterpolation(fMin);
            float fCurrentScale = PhotoView.this.currentScale();
            float f = this.startScale;
            PhotoView.this.onScale((f + ((this.targetScale - f) * interpolation)) / fCurrentScale, this.focalX, this.focalY);
            if (fMin < PhotoView.MIN_SCALE) {
                PhotoView.this.postOnAnimation(this);
            }
        }
    }

    /* JADX INFO: compiled from: PhotoView.kt */
    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\n\b\u0082\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004JF\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\u00062\u0006\u0010\r\u001a\u00020\u00062\u0006\u0010\u000e\u001a\u00020\u00062\u0006\u0010\u000f\u001a\u00020\u00062\u0006\u0010\u0010\u001a\u00020\u00062\u0006\u0010\u0011\u001a\u00020\u00062\u0006\u0010\u0012\u001a\u00020\u00062\u0006\u0010\u0013\u001a\u00020\u0006J\b\u0010\u0014\u001a\u00020\u000bH\u0016R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/weatherstartv/PhotoView$FlingRunnable;", "Ljava/lang/Runnable;", "context", "Landroid/content/Context;", "(Lcom/weatherstartv/PhotoView;Landroid/content/Context;)V", "currentX", "", "currentY", "scroller", "Landroid/widget/OverScroller;", "fling", "", "startX", "startY", "velocityX", "velocityY", "minX", "maxX", "minY", "maxY", "run", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    private final class FlingRunnable implements Runnable {
        private int currentX;
        private int currentY;
        private final OverScroller scroller;
        final /* synthetic */ PhotoView this$0;

        public FlingRunnable(PhotoView photoView, Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            this.this$0 = photoView;
            this.scroller = new OverScroller(context);
        }

        public final void fling(int startX, int startY, int velocityX, int velocityY, int minX, int maxX, int minY, int maxY) {
            this.currentX = startX;
            this.currentY = startY;
            this.scroller.fling(startX, startY, velocityX, velocityY, minX, maxX, minY, maxY, 0, 0);
        }

        @Override // java.lang.Runnable
        public void run() {
            if (this.scroller.isFinished() || !this.scroller.computeScrollOffset()) {
                return;
            }
            int currX = this.scroller.getCurrX();
            int currY = this.scroller.getCurrY();
            this.this$0.supplementaryMatrix.postTranslate(this.currentX - currX, this.currentY - currY);
            this.this$0.checkBoundsAndApply();
            this.currentX = currX;
            this.currentY = currY;
            this.this$0.postOnAnimation(this);
        }
    }
}
