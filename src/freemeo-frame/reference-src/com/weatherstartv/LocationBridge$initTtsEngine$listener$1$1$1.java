package com.weatherstartv;

import android.app.Activity;
import android.speech.tts.UtteranceProgressListener;
import kotlin.Deprecated;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: LocationBridge.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\u0019\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\u0012\u0010\u0002\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H\u0016J\u0012\u0010\u0006\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H\u0017J\u0012\u0010\u0007\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H\u0016¨\u0006\b"}, d2 = {"com/weatherstartv/LocationBridge$initTtsEngine$listener$1$1$1", "Landroid/speech/tts/UtteranceProgressListener;", "onDone", "", "utteranceId", "", "onError", "onStart", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class LocationBridge$initTtsEngine$listener$1$1$1 extends UtteranceProgressListener {
    final /* synthetic */ LocationBridge this$0;

    LocationBridge$initTtsEngine$listener$1$1$1(LocationBridge locationBridge) {
        this.this$0 = locationBridge;
    }

    @Override // android.speech.tts.UtteranceProgressListener
    public void onStart(String utteranceId) {
        this.this$0.duckMusicVolume();
        Activity activity = this.this$0.activity;
        final LocationBridge locationBridge = this.this$0;
        activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$initTtsEngine$listener$1$1$1$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge$initTtsEngine$listener$1$1$1.onStart$lambda$0(locationBridge);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onStart$lambda$0(LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.webView.evaluateJavascript("if(window._ot8TtsStart)window._ot8TtsStart()", null);
    }

    @Override // android.speech.tts.UtteranceProgressListener
    public void onDone(String utteranceId) {
        this.this$0.restoreMusicVolume();
        this.this$0.speakingNow = false;
        Activity activity = this.this$0.activity;
        final LocationBridge locationBridge = this.this$0;
        activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$initTtsEngine$listener$1$1$1$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge$initTtsEngine$listener$1$1$1.onDone$lambda$1(locationBridge);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onDone$lambda$1(LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.webView.evaluateJavascript("if(window._ot8TtsDone)window._ot8TtsDone()", null);
        this$0.playPendingSpeechIfAny();
    }

    @Override // android.speech.tts.UtteranceProgressListener
    @Deprecated(message = "Deprecated in API 21")
    public void onError(String utteranceId) {
        this.this$0.restoreMusicVolume();
        this.this$0.speakingNow = false;
        Activity activity = this.this$0.activity;
        final LocationBridge locationBridge = this.this$0;
        activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.LocationBridge$initTtsEngine$listener$1$1$1$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                LocationBridge$initTtsEngine$listener$1$1$1.onError$lambda$2(locationBridge);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onError$lambda$2(LocationBridge this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.webView.evaluateJavascript("if(window._ot8TtsDone)window._ot8TtsDone()", null);
        this$0.playPendingSpeechIfAny();
    }
}
