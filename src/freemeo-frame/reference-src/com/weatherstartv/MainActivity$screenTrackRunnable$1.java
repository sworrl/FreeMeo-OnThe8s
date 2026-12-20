package com.weatherstartv;

import android.webkit.ValueCallback;
import android.webkit.WebView;
import com.google.android.gms.location.DeviceOrientationRequest;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import kotlin.text.Typography;

/* JADX INFO: compiled from: MainActivity.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\u0011\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H\u0016¨\u0006\u0004"}, d2 = {"com/weatherstartv/MainActivity$screenTrackRunnable$1", "Ljava/lang/Runnable;", "run", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class MainActivity$screenTrackRunnable$1 implements Runnable {
    final /* synthetic */ MainActivity this$0;

    MainActivity$screenTrackRunnable$1(MainActivity mainActivity) {
        this.this$0 = mainActivity;
    }

    @Override // java.lang.Runnable
    public void run() {
        PhotoFrameController photoFrameController = this.this$0.photoFrameController;
        PhotoSlideshowView photoSlideshowView = null;
        if ((photoFrameController != null ? photoFrameController.getCurrentMode() : null) == PhotoFrameController.Mode.PHOTO) {
            HomeAssistantApi homeAssistantApi = this.this$0.homeAssistantApi;
            if (homeAssistantApi != null) {
                homeAssistantApi.setCurrentScreen("Photo Mode");
            }
            HomeAssistantApi homeAssistantApi2 = this.this$0.homeAssistantApi;
            if (homeAssistantApi2 != null) {
                PhotoSlideshowView photoSlideshowView2 = this.this$0.slideshowView;
                if (photoSlideshowView2 == null) {
                    Intrinsics.throwUninitializedPropertyAccessException("slideshowView");
                } else {
                    photoSlideshowView = photoSlideshowView2;
                }
                String currentPhotoName = photoSlideshowView.getCurrentPhotoName();
                homeAssistantApi2.setCurrentPhoto(currentPhotoName != null ? currentPhotoName : "");
            }
        } else {
            HomeAssistantApi homeAssistantApi3 = this.this$0.homeAssistantApi;
            if (homeAssistantApi3 != null) {
                homeAssistantApi3.setCurrentPhoto("");
            }
            WebView webView$app_release = this.this$0.getWebView$app_release();
            final MainActivity mainActivity = this.this$0;
            webView$app_release.evaluateJavascript("window.__currentScreenName || 'Weather'", new ValueCallback() { // from class: com.weatherstartv.MainActivity$screenTrackRunnable$1$$ExternalSyntheticLambda0
                @Override // android.webkit.ValueCallback
                public final void onReceiveValue(Object obj) {
                    MainActivity$screenTrackRunnable$1.run$lambda$0(mainActivity, (String) obj);
                }
            });
        }
        this.this$0.clockHandler.postDelayed(this, DeviceOrientationRequest.OUTPUT_PERIOD_FAST);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void run$lambda$0(MainActivity this$0, String str) {
        String strTrim;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (str == null || (strTrim = StringsKt.trim(str, Typography.quote)) == null) {
            strTrim = "Weather";
        }
        HomeAssistantApi homeAssistantApi = this$0.homeAssistantApi;
        if (homeAssistantApi == null) {
            return;
        }
        homeAssistantApi.setCurrentScreen(strTrim);
    }
}
