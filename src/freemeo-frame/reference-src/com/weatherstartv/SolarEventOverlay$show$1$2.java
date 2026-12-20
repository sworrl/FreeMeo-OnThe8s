package com.weatherstartv;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.view.ViewPropertyAnimator;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SolarEventOverlay.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\u0017\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\u0010\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u0005H\u0016¨\u0006\u0006"}, d2 = {"com/weatherstartv/SolarEventOverlay$show$1$2", "Landroid/animation/AnimatorListenerAdapter;", "onAnimationEnd", "", "a", "Landroid/animation/Animator;", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SolarEventOverlay$show$1$2 extends AnimatorListenerAdapter {
    final /* synthetic */ Function0<Unit> $onDone;
    final /* synthetic */ SolarEventOverlay this$0;

    SolarEventOverlay$show$1$2(SolarEventOverlay solarEventOverlay, Function0<Unit> function0) {
        this.this$0 = solarEventOverlay;
        this.$onDone = function0;
    }

    @Override // android.animation.AnimatorListenerAdapter, android.animation.Animator.AnimatorListener
    public void onAnimationEnd(Animator a) {
        Intrinsics.checkNotNullParameter(a, "a");
        ViewPropertyAnimator duration = this.this$0.animate().alpha(0.0f).setDuration(900L);
        final SolarEventOverlay solarEventOverlay = this.this$0;
        final Function0<Unit> function0 = this.$onDone;
        duration.withEndAction(new Runnable() { // from class: com.weatherstartv.SolarEventOverlay$show$1$2$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SolarEventOverlay$show$1$2.onAnimationEnd$lambda$0(solarEventOverlay, function0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onAnimationEnd$lambda$0(SolarEventOverlay this$0, Function0 onDone) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(onDone, "$onDone");
        this$0.setVisibility(8);
        onDone.invoke();
    }
}
