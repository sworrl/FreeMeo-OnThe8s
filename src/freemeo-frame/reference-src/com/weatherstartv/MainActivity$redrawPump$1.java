package com.weatherstartv;

import kotlin.Metadata;

/* JADX INFO: compiled from: MainActivity.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\u0011\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H\u0016¨\u0006\u0004"}, d2 = {"com/weatherstartv/MainActivity$redrawPump$1", "Ljava/lang/Runnable;", "run", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class MainActivity$redrawPump$1 implements Runnable {
    final /* synthetic */ MainActivity this$0;

    MainActivity$redrawPump$1(MainActivity mainActivity) {
        this.this$0 = mainActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.this$0.webView != null && this.this$0.getWebView$app_release().getVisibility() == 0 && this.this$0.getWebView$app_release().isAttachedToWindow()) {
            this.this$0.getWebView$app_release().postInvalidateOnAnimation();
        }
        this.this$0.clockHandler.postDelayed(this, 16L);
    }
}
