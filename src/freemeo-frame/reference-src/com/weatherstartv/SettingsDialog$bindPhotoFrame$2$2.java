package com.weatherstartv;

import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.TextView;
import androidx.fragment.app.FragmentActivity;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;

/* JADX INFO: compiled from: SettingsDialog.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\b\n\u0000\n\u0002\u0010\u0002\n\u0000\u0010\u0000\u001a\u00020\u0001H\n¢\u0006\u0002\b\u0002"}, d2 = {"<anonymous>", "", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
final class SettingsDialog$bindPhotoFrame$2$2 extends Lambda implements Function0<Unit> {
    final /* synthetic */ GooglePhotosAuthService $authService;
    final /* synthetic */ Button $btnAlbumPicker;
    final /* synthetic */ Button $btnAuth;
    final /* synthetic */ TextView $labelAlbumSummary;
    final /* synthetic */ TextView $labelSourceSummary;
    final /* synthetic */ TextView $labelStatus;
    final /* synthetic */ MainActivity $mainActivity;
    final /* synthetic */ SharedPreferences $prefs;
    final /* synthetic */ SettingsDialog this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    SettingsDialog$bindPhotoFrame$2$2(SettingsDialog settingsDialog, MainActivity mainActivity, GooglePhotosAuthService googlePhotosAuthService, Button button, TextView textView, SharedPreferences sharedPreferences, TextView textView2, TextView textView3, Button button2) {
        super(0);
        this.this$0 = settingsDialog;
        this.$mainActivity = mainActivity;
        this.$authService = googlePhotosAuthService;
        this.$btnAuth = button;
        this.$labelStatus = textView;
        this.$prefs = sharedPreferences;
        this.$labelSourceSummary = textView2;
        this.$labelAlbumSummary = textView3;
        this.$btnAlbumPicker = button2;
    }

    @Override // kotlin.jvm.functions.Function0
    public /* bridge */ /* synthetic */ Unit invoke() {
        invoke2();
        return Unit.INSTANCE;
    }

    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
    public final void invoke2() {
        FragmentActivity activity = this.this$0.getActivity();
        if (activity != null) {
            final MainActivity mainActivity = this.$mainActivity;
            final GooglePhotosAuthService googlePhotosAuthService = this.$authService;
            final Button button = this.$btnAuth;
            final SettingsDialog settingsDialog = this.this$0;
            final TextView textView = this.$labelStatus;
            final SharedPreferences sharedPreferences = this.$prefs;
            final TextView textView2 = this.$labelSourceSummary;
            final TextView textView3 = this.$labelAlbumSummary;
            final Button button2 = this.$btnAlbumPicker;
            activity.runOnUiThread(new Runnable() { // from class: com.weatherstartv.SettingsDialog$bindPhotoFrame$2$2$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    SettingsDialog$bindPhotoFrame$2$2.invoke$lambda$0(mainActivity, googlePhotosAuthService, button, settingsDialog, textView, sharedPreferences, textView2, textView3, button2);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void invoke$lambda$0(MainActivity mainActivity, GooglePhotosAuthService googlePhotosAuthService, Button button, SettingsDialog this$0, TextView textView, SharedPreferences prefs, TextView textView2, TextView textView3, Button button2) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(prefs, "$prefs");
        SettingsDialog.bindPhotoFrame$updateAuthUi(googlePhotosAuthService, button, this$0, textView, prefs, textView2, textView3, mainActivity, button2);
        if (mainActivity != null) {
            MainActivity.refreshPhotoConfiguration$default(mainActivity, false, 1, null);
        }
    }
}
