package com.weatherstartv;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import androidx.core.internal.view.SupportMenu;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.DialogFragment;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.util.HashMap;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: GooglePhotosAuthDialog.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000N\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\r\n\u0002\u0010\b\n\u0002\b\u0002\u0018\u0000 $2\u00020\u0001:\u0001$B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\b\u001a\u00020\u0007H\u0002J\u0012\u0010\t\u001a\u0004\u0018\u00010\n2\u0006\u0010\u000b\u001a\u00020\fH\u0002J\u0012\u0010\r\u001a\u00020\u00072\b\u0010\u000e\u001a\u0004\u0018\u00010\u000fH\u0016J$\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u00132\b\u0010\u0014\u001a\u0004\u0018\u00010\u00152\b\u0010\u000e\u001a\u0004\u0018\u00010\u000fH\u0016J\b\u0010\u0016\u001a\u00020\u0007H\u0016J\b\u0010\u0017\u001a\u00020\u0007H\u0016J\b\u0010\u0018\u001a\u00020\u0007H\u0016J\u001a\u0010\u0019\u001a\u00020\u00072\u0006\u0010\u001a\u001a\u00020\u00112\b\u0010\u000e\u001a\u0004\u0018\u00010\u000fH\u0016J\u000e\u0010\u001b\u001a\u00020\u00072\u0006\u0010\u001c\u001a\u00020\u0004J\u0014\u0010\u001d\u001a\u00020\u00072\f\u0010\u001e\u001a\b\u0012\u0004\u0012\u00020\u00070\u0006J\u0010\u0010\u001f\u001a\u00020\u00072\u0006\u0010\u001a\u001a\u00020\u0011H\u0002J \u0010 \u001a\u00020\u00072\u0006\u0010\u001a\u001a\u00020\u00112\u0006\u0010!\u001a\u00020\f2\u0006\u0010\"\u001a\u00020#H\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u0005\u001a\n\u0012\u0004\u0012\u00020\u0007\u0018\u00010\u0006X\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006%"}, d2 = {"Lcom/weatherstartv/GooglePhotosAuthDialog;", "Landroidx/fragment/app/DialogFragment;", "()V", "authService", "Lcom/weatherstartv/GooglePhotosAuthService;", "onAuthorized", "Lkotlin/Function0;", "", "applyFullscreen", "generateQrCode", "Landroid/graphics/Bitmap;", "content", "", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onCreateView", "Landroid/view/View;", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "onDestroyView", "onResume", "onStart", "onViewCreated", "view", "setAuthService", NotificationCompat.CATEGORY_SERVICE, "setOnAuthorized", "callback", "startAuthFlow", "updateStatus", "text", "color", "", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class GooglePhotosAuthDialog extends DialogFragment {
    private static final int QR_SIZE = 280;
    public static final String TAG = "GooglePhotosAuthDialog";
    private GooglePhotosAuthService authService;
    private Function0<Unit> onAuthorized;

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$13(View view) {
    }

    public final void setAuthService(GooglePhotosAuthService service) {
        Intrinsics.checkNotNullParameter(service, "service");
        this.authService = service;
    }

    public final void setOnAuthorized(Function0<Unit> callback) {
        Intrinsics.checkNotNullParameter(callback, "callback");
        this.onAuthorized = callback;
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setStyle(1, 0);
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onStart() {
        Window window;
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog == null || (window = dialog.getWindow()) == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#EE1A1A1A")));
        window.setLayout(-1, -1);
        applyFullscreen();
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Intrinsics.checkNotNullParameter(inflater, "inflater");
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        float f = contextRequireContext.getResources().getDisplayMetrics().density;
        FrameLayout frameLayout = new FrameLayout(contextRequireContext);
        frameLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -1));
        frameLayout.setBackgroundColor(Color.parseColor("#EE1A1A1A"));
        LinearLayout linearLayout = new LinearLayout(contextRequireContext);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        linearLayout.setLayoutParams(new FrameLayout.LayoutParams(-2, -2, 17));
        int i = (int) (24 * f);
        int i2 = (int) (16 * f);
        linearLayout.setPadding(i, i2, i, i2);
        TextView textView = new TextView(contextRequireContext);
        textView.setText("Sign in to Google Photos");
        textView.setTextColor(-1);
        textView.setTextSize(20.0f);
        textView.setGravity(17);
        int i3 = (int) (12 * f);
        textView.setPadding(0, 0, 0, i3);
        linearLayout.addView(textView);
        TextView textView2 = new TextView(contextRequireContext);
        textView2.setText("Scan the QR code or visit the URL below\nand enter the code shown");
        textView2.setTextColor(Color.parseColor("#AAAAAA"));
        textView2.setTextSize(13.0f);
        textView2.setGravity(17);
        textView2.setPadding(0, 0, 0, i2);
        linearLayout.addView(textView2);
        ImageView imageView = new ImageView(contextRequireContext);
        imageView.setTag("qr_image");
        int i4 = (int) (QR_SIZE * f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(i4, i4);
        layoutParams.gravity = 17;
        layoutParams.bottomMargin = i3;
        imageView.setLayoutParams(layoutParams);
        imageView.setBackgroundColor(-1);
        int i5 = (int) (8 * f);
        imageView.setPadding(i5, i5, i5, i5);
        imageView.setVisibility(8);
        linearLayout.addView(imageView);
        TextView textView3 = new TextView(contextRequireContext);
        textView3.setTag("url_text");
        textView3.setTextColor(Color.parseColor("#448AFF"));
        textView3.setTextSize(14.0f);
        textView3.setGravity(17);
        textView3.setPadding(0, 0, 0, i3);
        textView3.setVisibility(8);
        linearLayout.addView(textView3);
        TextView textView4 = new TextView(contextRequireContext);
        textView4.setTag("code_text");
        textView4.setTextColor(-1);
        textView4.setTextSize(32.0f);
        textView4.setGravity(17);
        textView4.setTypeface(null, 1);
        textView4.setPadding(0, 0, 0, i2);
        textView4.setVisibility(8);
        textView4.setTypeface(Typeface.MONOSPACE);
        linearLayout.addView(textView4);
        TextView textView5 = new TextView(contextRequireContext);
        textView5.setTag("status_text");
        textView5.setText("Initializing...");
        textView5.setTextColor(Color.parseColor("#888888"));
        textView5.setTextSize(14.0f);
        textView5.setGravity(17);
        textView5.setPadding(0, 0, 0, i5);
        linearLayout.addView(textView5);
        ProgressBar progressBar = new ProgressBar(contextRequireContext);
        progressBar.setTag(NotificationCompat.CATEGORY_PROGRESS);
        int i6 = (int) (32 * f);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(i6, i6);
        layoutParams2.gravity = 17;
        layoutParams2.topMargin = i5;
        progressBar.setLayoutParams(layoutParams2);
        linearLayout.addView(progressBar);
        frameLayout.addView(linearLayout);
        frameLayout.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.GooglePhotosAuthDialog$$ExternalSyntheticLambda0
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GooglePhotosAuthDialog.onCreateView$lambda$12(this.f$0, view);
            }
        });
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.GooglePhotosAuthDialog$$ExternalSyntheticLambda1
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                GooglePhotosAuthDialog.onCreateView$lambda$13(view);
            }
        });
        return frameLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$12(GooglePhotosAuthDialog this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.dismissAllowingStateLoss();
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        Intrinsics.checkNotNullParameter(view, "view");
        super.onViewCreated(view, savedInstanceState);
        startAuthFlow(view);
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onDestroyView() {
        GooglePhotosAuthService googlePhotosAuthService = this.authService;
        if (googlePhotosAuthService != null) {
            googlePhotosAuthService.stopPolling();
        }
        super.onDestroyView();
    }

    private final void startAuthFlow(View view) {
        GooglePhotosAuthService googlePhotosAuthService = this.authService;
        if (googlePhotosAuthService == null) {
            updateStatus(view, "Error: Auth service not available", SupportMenu.CATEGORY_MASK);
            return;
        }
        if (googlePhotosAuthService.needsClientId()) {
            updateStatus(view, "Error: No Google OAuth Client ID configured.\nSet it in Settings > API Keys.", Color.parseColor("#FF6B6B"));
            View viewFindViewWithTag = view.findViewWithTag(NotificationCompat.CATEGORY_PROGRESS);
            if (viewFindViewWithTag == null) {
                return;
            }
            viewFindViewWithTag.setVisibility(8);
            return;
        }
        googlePhotosAuthService.startDeviceCodeFlow(new AnonymousClass1(view));
    }

    /* JADX INFO: renamed from: com.weatherstartv.GooglePhotosAuthDialog$startAuthFlow$1, reason: invalid class name */
    /* JADX INFO: compiled from: GooglePhotosAuthDialog.kt */
    @Metadata(d1 = {"\u0000!\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H\u0016J\u0010\u0010\u0004\u001a\u00020\u00032\u0006\u0010\u0005\u001a\u00020\u0006H\u0016J\u0010\u0010\u0007\u001a\u00020\u00032\u0006\u0010\b\u001a\u00020\tH\u0016¨\u0006\n"}, d2 = {"com/weatherstartv/GooglePhotosAuthDialog$startAuthFlow$1", "Lcom/weatherstartv/GooglePhotosAuthService$DeviceCodeCallback;", "onAuthorized", "", "onDeviceCode", "response", "Lcom/weatherstartv/GooglePhotosAuthService$DeviceCodeResponse;", "onError", "message", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AnonymousClass1 implements GooglePhotosAuthService.DeviceCodeCallback {
        final /* synthetic */ View $view;

        AnonymousClass1(View view) {
            this.$view = view;
        }

        @Override // com.weatherstartv.GooglePhotosAuthService.DeviceCodeCallback
        public void onDeviceCode(GooglePhotosAuthService.DeviceCodeResponse response) {
            Intrinsics.checkNotNullParameter(response, "response");
            if (GooglePhotosAuthDialog.this.isAdded()) {
                ImageView imageView = (ImageView) this.$view.findViewWithTag("qr_image");
                TextView textView = (TextView) this.$view.findViewWithTag("url_text");
                TextView textView2 = (TextView) this.$view.findViewWithTag("code_text");
                TextView textView3 = (TextView) this.$view.findViewWithTag("status_text");
                View viewFindViewWithTag = this.$view.findViewWithTag(NotificationCompat.CATEGORY_PROGRESS);
                String verificationUrlComplete = response.getVerificationUrlComplete();
                if (verificationUrlComplete == null) {
                    verificationUrlComplete = response.getVerificationUrl();
                }
                Bitmap bitmapGenerateQrCode = GooglePhotosAuthDialog.this.generateQrCode(verificationUrlComplete);
                if (bitmapGenerateQrCode != null) {
                    if (imageView != null) {
                        imageView.setImageBitmap(bitmapGenerateQrCode);
                    }
                    if (imageView != null) {
                        imageView.setVisibility(0);
                    }
                }
                if (textView != null) {
                    textView.setText(response.getVerificationUrl());
                }
                if (textView != null) {
                    textView.setVisibility(0);
                }
                if (textView2 != null) {
                    textView2.setText(response.getUserCode());
                }
                if (textView2 != null) {
                    textView2.setVisibility(0);
                }
                if (textView3 != null) {
                    textView3.setText("Waiting for authorization...");
                }
                if (textView3 != null) {
                    textView3.setTextColor(Color.parseColor("#FF9800"));
                }
                if (viewFindViewWithTag == null) {
                    return;
                }
                viewFindViewWithTag.setVisibility(0);
            }
        }

        @Override // com.weatherstartv.GooglePhotosAuthService.DeviceCodeCallback
        public void onAuthorized() {
            if (GooglePhotosAuthDialog.this.isAdded()) {
                TextView textView = (TextView) this.$view.findViewWithTag("status_text");
                View viewFindViewWithTag = this.$view.findViewWithTag(NotificationCompat.CATEGORY_PROGRESS);
                if (textView != null) {
                    textView.setText("Authorized!");
                }
                if (textView != null) {
                    textView.setTextColor(Color.parseColor("#4CAF50"));
                }
                if (viewFindViewWithTag != null) {
                    viewFindViewWithTag.setVisibility(8);
                }
                Function0 function0 = GooglePhotosAuthDialog.this.onAuthorized;
                if (function0 != null) {
                    function0.invoke();
                }
                View view = this.$view;
                final GooglePhotosAuthDialog googlePhotosAuthDialog = GooglePhotosAuthDialog.this;
                view.postDelayed(new Runnable() { // from class: com.weatherstartv.GooglePhotosAuthDialog$startAuthFlow$1$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        GooglePhotosAuthDialog.AnonymousClass1.onAuthorized$lambda$0(googlePhotosAuthDialog);
                    }
                }, 1500L);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onAuthorized$lambda$0(GooglePhotosAuthDialog this$0) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            if (this$0.isAdded()) {
                this$0.dismissAllowingStateLoss();
            }
        }

        @Override // com.weatherstartv.GooglePhotosAuthService.DeviceCodeCallback
        public void onError(String message) {
            Intrinsics.checkNotNullParameter(message, "message");
            if (GooglePhotosAuthDialog.this.isAdded()) {
                TextView textView = (TextView) this.$view.findViewWithTag("status_text");
                View viewFindViewWithTag = this.$view.findViewWithTag(NotificationCompat.CATEGORY_PROGRESS);
                if (textView != null) {
                    textView.setText(message);
                }
                if (textView != null) {
                    textView.setTextColor(Color.parseColor("#FF6B6B"));
                }
                if (viewFindViewWithTag == null) {
                    return;
                }
                viewFindViewWithTag.setVisibility(8);
            }
        }
    }

    private final void updateStatus(View view, String text, int color) {
        TextView textView = (TextView) view.findViewWithTag("status_text");
        if (textView != null) {
            textView.setText(text);
        }
        if (textView != null) {
            textView.setTextColor(color);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Bitmap generateQrCode(String content) {
        try {
            HashMap map = new HashMap();
            map.put(EncodeHintType.MARGIN, 1);
            BitMatrix bitMatrixEncode = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, QR_SIZE, QR_SIZE, map);
            int width = bitMatrixEncode.getWidth();
            int height = bitMatrixEncode.getHeight();
            int[] iArr = new int[width * height];
            for (int i = 0; i < height; i++) {
                for (int i2 = 0; i2 < width; i2++) {
                    iArr[(i * width) + i2] = bitMatrixEncode.get(i2, i) ? ViewCompat.MEASURED_STATE_MASK : -1;
                }
            }
            return Bitmap.createBitmap(iArr, width, height, Bitmap.Config.RGB_565);
        } catch (Exception e) {
            Log.e(TAG, "QR code generation failed: " + e.getMessage());
            return null;
        }
    }

    private final void applyFullscreen() {
        Window window;
        Dialog dialog = getDialog();
        if (dialog == null || (window = dialog.getWindow()) == null) {
            return;
        }
        window.getDecorView().setSystemUiVisibility(5894);
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        applyFullscreen();
    }
}
