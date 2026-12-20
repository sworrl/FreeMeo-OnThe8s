package com.weatherstartv;

import android.content.Context;
import android.graphics.Color;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.view.GravityCompat;
import java.util.Arrays;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;

/* JADX INFO: compiled from: FrameoSandboxOverlay.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000[\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\r*\u0001\b\u0018\u0000 /2\u00020\u0001:\u0001/B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J(\u0010\u001f\u001a\u00020\u000e2\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020#2\u0006\u0010%\u001a\u00020#H\u0002J\b\u0010&\u001a\u00020\u000eH\u0002J\u0006\u0010'\u001a\u00020\u000eJ\u0006\u0010(\u001a\u00020\u0019J\u0006\u0010)\u001a\u00020\u0019J\u0006\u0010*\u001a\u00020\u000eJ\u0010\u0010+\u001a\u00020\u00172\u0006\u0010,\u001a\u00020#H\u0002J\u0010\u0010-\u001a\u00020\u000e2\b\b\u0002\u0010.\u001a\u00020#R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0004\n\u0002\u0010\tR\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004¢\u0006\u0002\n\u0000R\"\u0010\f\u001a\n\u0012\u0004\u0012\u00020\u000e\u0018\u00010\rX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u000f\u0010\u0010\"\u0004\b\u0011\u0010\u0012R\"\u0010\u0013\u001a\n\u0012\u0004\u0012\u00020\u000e\u0018\u00010\rX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0014\u0010\u0010\"\u0004\b\u0015\u0010\u0012R\u0010\u0010\u0016\u001a\u0004\u0018\u00010\u0017X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0019X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001c\u001a\u00020\u001bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u00060"}, d2 = {"Lcom/weatherstartv/FrameoSandboxOverlay;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "countdownLabel", "Landroid/widget/TextView;", "countdownRunnable", "com/weatherstartv/FrameoSandboxOverlay$countdownRunnable$1", "Lcom/weatherstartv/FrameoSandboxOverlay$countdownRunnable$1;", "handler", "Landroid/os/Handler;", "onExit", "Lkotlin/Function0;", "", "getOnExit", "()Lkotlin/jvm/functions/Function0;", "setOnExit", "(Lkotlin/jvm/functions/Function0;)V", "onMinimize", "getOnMinimize", "setOnMinimize", "overlayView", "Landroid/view/View;", "sessionActive", "", "startTime", "", "timeoutMs", "windowManager", "Landroid/view/WindowManager;", "addFrameGuides", "root", "Landroid/widget/FrameLayout;", "sideGuard", "", "topGuard", "bottomGuard", "dismissOverlayChrome", "exit", "isActive", "isShowing", "minimize", "shieldView", "color", "show", "timeoutMinutes", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FrameoSandboxOverlay {
    private static final long DEFAULT_TIMEOUT_MS = 300000;
    private static final String FRAMEO_PKG = "net.frameo.frame";
    private static final String TAG = "FrameoSandbox";
    private final Context context;
    private TextView countdownLabel;
    private final FrameoSandboxOverlay$countdownRunnable$1 countdownRunnable;
    private final Handler handler;
    private Function0<Unit> onExit;
    private Function0<Unit> onMinimize;
    private View overlayView;
    private boolean sessionActive;
    private long startTime;
    private long timeoutMs;
    private final WindowManager windowManager;

    public final Function0<Unit> getOnExit() {
        return this.onExit;
    }

    public final Function0<Unit> getOnMinimize() {
        return this.onMinimize;
    }

    /* JADX INFO: renamed from: isActive, reason: from getter */
    public final boolean getSessionActive() {
        return this.sessionActive;
    }

    public final boolean isShowing() {
        return this.overlayView != null;
    }

    public final void setOnExit(Function0<Unit> function0) {
        this.onExit = function0;
    }

    public final void setOnMinimize(Function0<Unit> function0) {
        this.onMinimize = function0;
    }

    /* JADX WARN: Type inference failed for: r3v4, types: [com.weatherstartv.FrameoSandboxOverlay$countdownRunnable$1] */
    public FrameoSandboxOverlay(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        Object systemService = context.getSystemService("window");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.view.WindowManager");
        this.windowManager = (WindowManager) systemService;
        this.handler = new Handler(Looper.getMainLooper());
        this.timeoutMs = DEFAULT_TIMEOUT_MS;
        this.countdownRunnable = new Runnable() { // from class: com.weatherstartv.FrameoSandboxOverlay$countdownRunnable$1
            @Override // java.lang.Runnable
            public void run() {
                if (this.this$0.sessionActive) {
                    long jCoerceAtLeast = RangesKt.coerceAtLeast(this.this$0.timeoutMs - (System.currentTimeMillis() - this.this$0.startTime), 0L);
                    int i = (int) (jCoerceAtLeast / 60000);
                    int i2 = (int) ((jCoerceAtLeast % 60000) / 1000);
                    TextView textView = this.this$0.countdownLabel;
                    if (textView != null) {
                        String str = String.format("%d:%02d", Arrays.copyOf(new Object[]{Integer.valueOf(i), Integer.valueOf(i2)}, 2));
                        Intrinsics.checkNotNullExpressionValue(str, "format(...)");
                        textView.setText(str);
                    }
                    if (jCoerceAtLeast > 0) {
                        this.this$0.handler.postDelayed(this, 1000L);
                    }
                }
            }
        };
    }

    public static /* synthetic */ void show$default(FrameoSandboxOverlay frameoSandboxOverlay, int i, int i2, Object obj) {
        if ((i2 & 1) != 0) {
            i = 5;
        }
        frameoSandboxOverlay.show(i);
    }

    public final void show(int timeoutMinutes) {
        if (!this.sessionActive || this.overlayView == null) {
            this.timeoutMs = ((long) timeoutMinutes) * 60000;
            this.startTime = System.currentTimeMillis();
            this.sessionActive = true;
            dismissOverlayChrome();
            DisplayMetrics displayMetrics = new DisplayMetrics();
            this.windowManager.getDefaultDisplay().getMetrics(displayMetrics);
            int iCoerceAtLeast = RangesKt.coerceAtLeast((int) (displayMetrics.widthPixels * 0.08f), 36);
            int iCoerceAtLeast2 = RangesKt.coerceAtLeast((int) (displayMetrics.heightPixels * 0.11f), 56);
            int iCoerceAtLeast3 = RangesKt.coerceAtLeast((int) (displayMetrics.heightPixels * 0.14f), 72);
            FrameLayout frameLayout = new FrameLayout(this.context);
            frameLayout.setBackgroundColor(0);
            LinearLayout linearLayout = new LinearLayout(this.context);
            linearLayout.setOrientation(0);
            linearLayout.setBackgroundColor(Color.parseColor("#E3121C27"));
            linearLayout.setPadding(18, 12, 18, 12);
            linearLayout.setGravity(16);
            linearLayout.setClickable(true);
            TextView textView = new TextView(this.context);
            textView.setText("FRAMEO INTAKE");
            textView.setTextColor(Color.parseColor("#FFD54F"));
            textView.setTextSize(15.0f);
            textView.setTypeface(null, 1);
            linearLayout.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
            TextView textView2 = new TextView(this.context);
            textView2.setText("Framed session");
            textView2.setTextColor(Color.parseColor("#8CCBE9"));
            textView2.setTextSize(12.0f);
            textView2.setPadding(0, 0, 18, 0);
            linearLayout.addView(textView2);
            TextView textView3 = new TextView(this.context);
            textView3.setText(timeoutMinutes + ":00");
            textView3.setTextColor(Color.parseColor("#B3C9D9"));
            textView3.setTextSize(12.0f);
            textView3.setPadding(0, 0, 18, 0);
            this.countdownLabel = textView3;
            linearLayout.addView(textView3);
            TextView textView4 = new TextView(this.context);
            textView4.setText(" MINIMIZE ");
            textView4.setTextColor(Color.parseColor("#76D5FF"));
            textView4.setTextSize(13.0f);
            textView4.setTypeface(null, 1);
            textView4.setBackgroundColor(Color.parseColor("#203850"));
            textView4.setPadding(20, 10, 20, 10);
            textView4.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.FrameoSandboxOverlay$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    FrameoSandboxOverlay.show$lambda$6$lambda$5(this.f$0, view);
                }
            });
            linearLayout.addView(textView4);
            TextView textView5 = new TextView(this.context);
            textView5.setText("  EXIT  ");
            textView5.setTextColor(Color.parseColor("#FF5252"));
            textView5.setTextSize(14.0f);
            textView5.setTypeface(null, 1);
            textView5.setBackgroundColor(Color.parseColor("#33FF0000"));
            textView5.setPadding(24, 10, 24, 10);
            textView5.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.FrameoSandboxOverlay$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view) {
                    FrameoSandboxOverlay.show$lambda$8$lambda$7(this.f$0, view);
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.setMarginStart(12);
            Unit unit = Unit.INSTANCE;
            linearLayout.addView(textView5, layoutParams);
            FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-1, iCoerceAtLeast2);
            layoutParams2.gravity = 48;
            Unit unit2 = Unit.INSTANCE;
            frameLayout.addView(linearLayout, layoutParams2);
            int color = Color.parseColor("#9A081018");
            View viewShieldView = shieldView(color);
            FrameLayout.LayoutParams layoutParams3 = new FrameLayout.LayoutParams(iCoerceAtLeast, -1);
            layoutParams3.topMargin = iCoerceAtLeast2;
            layoutParams3.bottomMargin = iCoerceAtLeast3;
            layoutParams3.gravity = GravityCompat.START;
            Unit unit3 = Unit.INSTANCE;
            frameLayout.addView(viewShieldView, layoutParams3);
            View viewShieldView2 = shieldView(color);
            FrameLayout.LayoutParams layoutParams4 = new FrameLayout.LayoutParams(iCoerceAtLeast, -1);
            layoutParams4.topMargin = iCoerceAtLeast2;
            layoutParams4.bottomMargin = iCoerceAtLeast3;
            layoutParams4.gravity = GravityCompat.END;
            Unit unit4 = Unit.INSTANCE;
            frameLayout.addView(viewShieldView2, layoutParams4);
            LinearLayout linearLayout2 = new LinearLayout(this.context);
            linearLayout2.setOrientation(1);
            linearLayout2.setBackgroundColor(Color.parseColor("#E3121C27"));
            linearLayout2.setPadding(18, 10, 18, 12);
            linearLayout2.setGravity(16);
            linearLayout2.setClickable(true);
            TextView textView6 = new TextView(this.context);
            textView6.setText("Photo intake only. Use minimize or exit if Frameo drifts into setup or power menus.");
            textView6.setTextColor(Color.parseColor("#EFF6FF"));
            textView6.setTextSize(12.0f);
            linearLayout2.addView(textView6);
            TextView textView7 = new TextView(this.context);
            textView7.setText("Frameo is force-stopped and disabled again when the session ends.");
            textView7.setTextColor(Color.parseColor("#8FA9C8"));
            textView7.setTextSize(11.0f);
            textView7.setPadding(0, 4, 0, 0);
            linearLayout2.addView(textView7);
            FrameLayout.LayoutParams layoutParams5 = new FrameLayout.LayoutParams(-1, iCoerceAtLeast3);
            layoutParams5.gravity = 80;
            Unit unit5 = Unit.INSTANCE;
            frameLayout.addView(linearLayout2, layoutParams5);
            addFrameGuides(frameLayout, iCoerceAtLeast, iCoerceAtLeast2, iCoerceAtLeast3);
            try {
                this.windowManager.addView(frameLayout, new WindowManager.LayoutParams(-1, -1, 2003, 296, -3));
                this.overlayView = frameLayout;
                Log.d(TAG, "Sandbox shell shown (timeout=" + timeoutMinutes + "m)");
            } catch (Exception e) {
                Log.e(TAG, "Failed to show sandbox shell: " + e.getMessage());
            }
            this.handler.removeCallbacksAndMessages(null);
            this.handler.post(this.countdownRunnable);
            this.handler.postDelayed(new Runnable() { // from class: com.weatherstartv.FrameoSandboxOverlay$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    FrameoSandboxOverlay.show$lambda$17(this.f$0);
                }
            }, this.timeoutMs);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void show$lambda$6$lambda$5(FrameoSandboxOverlay this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.minimize();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void show$lambda$8$lambda$7(FrameoSandboxOverlay this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.exit();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void show$lambda$17(FrameoSandboxOverlay this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.exit();
    }

    public final void minimize() {
        if (this.sessionActive) {
            Log.d(TAG, "Minimizing sandbox shell");
            dismissOverlayChrome();
            Function0<Unit> function0 = this.onMinimize;
            if (function0 != null) {
                function0.invoke();
            }
        }
    }

    public final void exit() {
        if (this.sessionActive || this.overlayView != null) {
            Log.d(TAG, "Exiting sandbox shell");
            this.handler.removeCallbacksAndMessages(null);
            dismissOverlayChrome();
            this.sessionActive = false;
            try {
                Runtime.getRuntime().exec(new String[]{"su", "-c", "am force-stop net.frameo.frame"}).waitFor();
            } catch (Exception unused) {
            }
            try {
                Runtime.getRuntime().exec(new String[]{"su", "-c", "pm disable net.frameo.frame"}).waitFor();
            } catch (Exception unused2) {
            }
            Function0<Unit> function0 = this.onExit;
            if (function0 != null) {
                function0.invoke();
            }
        }
    }

    private final void dismissOverlayChrome() {
        try {
            View view = this.overlayView;
            if (view != null) {
                this.windowManager.removeView(view);
            }
        } catch (Exception unused) {
        }
        this.overlayView = null;
    }

    private final View shieldView(int color) {
        View view = new View(this.context);
        view.setBackgroundColor(color);
        view.setClickable(true);
        return view;
    }

    private final void addFrameGuides(FrameLayout root, int sideGuard, int topGuard, int bottomGuard) {
        int color = Color.parseColor("#FFD54F");
        int i = topGuard + 4;
        int i2 = bottomGuard + 4;
        View view = new View(this.context);
        view.setBackgroundColor(color);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-1, 4);
        layoutParams.leftMargin = sideGuard;
        layoutParams.rightMargin = sideGuard;
        layoutParams.topMargin = i;
        layoutParams.gravity = 48;
        Unit unit = Unit.INSTANCE;
        root.addView(view, layoutParams);
        View view2 = new View(this.context);
        view2.setBackgroundColor(color);
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-1, 4);
        layoutParams2.leftMargin = sideGuard;
        layoutParams2.rightMargin = sideGuard;
        layoutParams2.bottomMargin = i2;
        layoutParams2.gravity = 80;
        Unit unit2 = Unit.INSTANCE;
        root.addView(view2, layoutParams2);
        View view3 = new View(this.context);
        view3.setBackgroundColor(color);
        FrameLayout.LayoutParams layoutParams3 = new FrameLayout.LayoutParams(4, -1);
        layoutParams3.leftMargin = sideGuard;
        layoutParams3.topMargin = i;
        layoutParams3.bottomMargin = i2;
        layoutParams3.gravity = GravityCompat.START;
        Unit unit3 = Unit.INSTANCE;
        root.addView(view3, layoutParams3);
        View view4 = new View(this.context);
        view4.setBackgroundColor(color);
        FrameLayout.LayoutParams layoutParams4 = new FrameLayout.LayoutParams(4, -1);
        layoutParams4.rightMargin = sideGuard;
        layoutParams4.topMargin = i;
        layoutParams4.bottomMargin = i2;
        layoutParams4.gravity = GravityCompat.END;
        Unit unit4 = Unit.INSTANCE;
        root.addView(view4, layoutParams4);
        TextView textView = new TextView(this.context);
        textView.setText("FRAMEO WINDOW");
        textView.setTextColor(color);
        textView.setTextSize(11.0f);
        textView.setTypeface(null, 1);
        textView.setBackgroundColor(Color.parseColor("#AA121C27"));
        textView.setPadding(14, 6, 14, 6);
        FrameLayout.LayoutParams layoutParams5 = new FrameLayout.LayoutParams(-2, -2);
        layoutParams5.gravity = 49;
        layoutParams5.topMargin = topGuard + 12;
        Unit unit5 = Unit.INSTANCE;
        root.addView(textView, layoutParams5);
    }
}
