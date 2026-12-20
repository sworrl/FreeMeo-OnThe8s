package com.weatherstartv;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.Editable;
import android.text.TextWatcher;
import android.webkit.WebView;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SettingsDialog.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000%\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\r\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\u0012\u0010\u0002\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u0005H\u0016J*\u0010\u0006\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\t2\u0006\u0010\u000b\u001a\u00020\tH\u0016J*\u0010\f\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\r\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\tH\u0016¨\u0006\u000e"}, d2 = {"com/weatherstartv/SettingsDialog$bindApiKeys$bindSecureField$1", "Landroid/text/TextWatcher;", "afterTextChanged", "", "s", "Landroid/text/Editable;", "beforeTextChanged", "", "start", "", "count", "after", "onTextChanged", "before", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SettingsDialog$bindApiKeys$bindSecureField$1 implements TextWatcher {
    final /* synthetic */ Context $ctx;
    final /* synthetic */ String $key;
    final /* synthetic */ SharedPreferences $prefs;
    final /* synthetic */ SettingsDialog this$0;

    @Override // android.text.TextWatcher
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override // android.text.TextWatcher
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }

    SettingsDialog$bindApiKeys$bindSecureField$1(Context context, String str, SharedPreferences sharedPreferences, SettingsDialog settingsDialog) {
        this.$ctx = context;
        this.$key = str;
        this.$prefs = sharedPreferences;
        this.this$0 = settingsDialog;
    }

    @Override // android.text.TextWatcher
    public void afterTextChanged(Editable s) {
        WebView webView;
        String string;
        String string2 = (s == null || (string = s.toString()) == null) ? null : StringsKt.trim((CharSequence) string).toString();
        if (string2 == null) {
            string2 = "";
        }
        if (string2.length() == 0) {
            SecurePrefs.INSTANCE.remove(this.$ctx, this.$key);
            this.$prefs.edit().remove(this.$key).apply();
        } else {
            SecurePrefs.INSTANCE.putSecure(this.$ctx, this.$key, string2);
            this.$prefs.edit().remove(this.$key).apply();
        }
        if (!Intrinsics.areEqual(this.$key, "google_api_key") || (webView = this.this$0.webView) == null) {
            return;
        }
        final SettingsDialog settingsDialog = this.this$0;
        webView.post(new Runnable() { // from class: com.weatherstartv.SettingsDialog$bindApiKeys$bindSecureField$1$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                SettingsDialog$bindApiKeys$bindSecureField$1.afterTextChanged$lambda$0(settingsDialog);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void afterTextChanged$lambda$0(SettingsDialog this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        WebView webView = this$0.webView;
        if (webView != null) {
            webView.evaluateJavascript("if(window.refreshTrafficMapDisplay)window.refreshTrafficMapDisplay();", null);
        }
    }
}
