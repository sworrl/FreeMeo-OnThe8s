package com.weatherstartv;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.core.view.ViewCompat;
import androidx.fragment.app.DialogFragment;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.StringCompanionObject;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.json.JSONException;

/* JADX INFO: compiled from: FreemeoLinkModeDialog.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000V\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0010\u000b\n\u0002\b\b\u0018\u0000 (2\u00020\u0001:\u0001(B\u0005¢\u0006\u0002\u0010\u0002J\b\u0010\u000b\u001a\u00020\fH\u0002J\b\u0010\r\u001a\u00020\u0004H\u0002J\u0012\u0010\u000e\u001a\u0004\u0018\u00010\u000f2\u0006\u0010\u0010\u001a\u00020\u0004H\u0002J\u0012\u0010\u0011\u001a\u00020\f2\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0016J$\u0010\u0014\u001a\u00020\u00152\u0006\u0010\u0016\u001a\u00020\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u00192\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0016J\b\u0010\u001a\u001a\u00020\fH\u0016J\b\u0010\u001b\u001a\u00020\fH\u0016J\b\u0010\u001c\u001a\u00020\fH\u0016J\u001a\u0010\u001d\u001a\u00020\f2\u0006\u0010\u001e\u001a\u00020\u00152\b\u0010\u0012\u001a\u0004\u0018\u00010\u0013H\u0016J\u0018\u0010\u001f\u001a\u00020\f2\u0006\u0010\u001e\u001a\u00020\u00152\u0006\u0010 \u001a\u00020!H\u0002J\u0010\u0010\"\u001a\u00020\f2\u0006\u0010\u001e\u001a\u00020\u0015H\u0002J2\u0010#\u001a\u00020\f2\u0006\u0010\u001e\u001a\u00020\u00152\u0006\u0010$\u001a\u00020\u00042\u0006\u0010%\u001a\u00020\u00042\u0006\u0010&\u001a\u00020\u00042\b\u0010'\u001a\u0004\u0018\u00010\u0004H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006)"}, d2 = {"Lcom/weatherstartv/FreemeoLinkModeDialog;", "Landroidx/fragment/app/DialogFragment;", "()V", "frameIp", "", "handler", "Landroid/os/Handler;", "pairingManager", "Lcom/weatherstartv/PairingManager;", "statusRunnable", "Ljava/lang/Runnable;", "applyFullscreen", "", "currentFrameIp", "generateQrCode", "Landroid/graphics/Bitmap;", "content", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onCreateView", "Landroid/view/View;", "inflater", "Landroid/view/LayoutInflater;", "container", "Landroid/view/ViewGroup;", "onDestroyView", "onResume", "onStart", "onViewCreated", "view", "populateLinkMode", "forceRefresh", "", "startStatusLoop", "updateStatus", "code", "host", "detail", "qrPayload", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FreemeoLinkModeDialog extends DialogFragment {
    private static final int QR_SIZE = 280;
    public static final String TAG = "FreemeoLinkModeDialog";
    private PairingManager pairingManager;
    private Runnable statusRunnable;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String frameIp = "0.0.0.0";

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$15(View view) {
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
        window.setBackgroundDrawable(new ColorDrawable(Color.parseColor("#EE091427")));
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
        frameLayout.setBackgroundColor(Color.parseColor("#EE091427"));
        LinearLayout linearLayout = new LinearLayout(contextRequireContext);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        linearLayout.setLayoutParams(new FrameLayout.LayoutParams(-2, -2, 17));
        int i = (int) (28 * f);
        int i2 = (int) (20 * f);
        linearLayout.setPadding(i, i2, i, i2);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(f * 24.0f);
        gradientDrawable.setColor(Color.parseColor("#13213A"));
        gradientDrawable.setStroke((int) (1 * f), Color.parseColor("#2D486A"));
        linearLayout.setBackground(gradientDrawable);
        TextView textView = new TextView(contextRequireContext);
        textView.setText("Freemeo Link Mode");
        textView.setTextColor(Color.parseColor("#EFF6FF"));
        textView.setTextSize(24.0f);
        textView.setGravity(17);
        textView.setTypeface(textView.getTypeface(), 1);
        linearLayout.addView(textView);
        TextView textView2 = new TextView(contextRequireContext);
        textView2.setText("Open Freemeo Link on your phone, then scan this QR or use Pair Selected Frame on the same Wi-Fi.");
        textView2.setTextColor(Color.parseColor("#9CB6D4"));
        textView2.setTextSize(13.0f);
        textView2.setGravity(17);
        int i3 = (int) (10 * f);
        int i4 = (int) (18 * f);
        textView2.setPadding(0, i3, 0, i4);
        linearLayout.addView(textView2);
        ImageView imageView = new ImageView(contextRequireContext);
        imageView.setTag("qr_image");
        int i5 = (int) (QR_SIZE * f);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(i5, i5);
        layoutParams.gravity = 1;
        imageView.setLayoutParams(layoutParams);
        imageView.setBackgroundColor(-1);
        int i6 = (int) (8 * f);
        imageView.setPadding(i6, i6, i6, i6);
        linearLayout.addView(imageView);
        TextView textView3 = new TextView(contextRequireContext);
        textView3.setTag("pair_code");
        textView3.setTextColor(Color.parseColor("#FFF5CC"));
        textView3.setTextSize(34.0f);
        textView3.setGravity(17);
        textView3.setTypeface(Typeface.MONOSPACE);
        textView3.setTypeface(textView3.getTypeface(), 1);
        textView3.setPadding(0, (int) (16 * f), 0, i6);
        linearLayout.addView(textView3);
        TextView textView4 = new TextView(contextRequireContext);
        textView4.setTag("host_text");
        textView4.setTextColor(Color.parseColor("#63C9FF"));
        textView4.setTextSize(14.0f);
        textView4.setGravity(17);
        linearLayout.addView(textView4);
        TextView textView5 = new TextView(contextRequireContext);
        textView5.setTag("status_text");
        textView5.setTextColor(Color.parseColor("#9CB6D4"));
        textView5.setTextSize(13.0f);
        textView5.setGravity(17);
        textView5.setPadding(0, i3, 0, 0);
        linearLayout.addView(textView5);
        LinearLayout linearLayout2 = new LinearLayout(contextRequireContext);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(17);
        linearLayout2.setPadding(0, i2, 0, 0);
        Button button = new Button(contextRequireContext);
        button.setTag("refresh_button");
        button.setText("Refresh Code");
        button.setAllCaps(false);
        int i7 = (int) (44 * f);
        button.setMinHeight(i7);
        button.setPadding(i4, 0, i4, 0);
        linearLayout2.addView(button);
        Button button2 = new Button(contextRequireContext);
        button2.setTag("close_button");
        button2.setText("Done");
        button2.setAllCaps(false);
        button2.setMinHeight(i7);
        button2.setPadding(i4, 0, i4, 0);
        ViewGroup.LayoutParams layoutParams2 = button2.getLayoutParams();
        LinearLayout.LayoutParams layoutParams3 = layoutParams2 instanceof LinearLayout.LayoutParams ? (LinearLayout.LayoutParams) layoutParams2 : null;
        if (layoutParams3 != null) {
            layoutParams3.setMarginStart(i3);
        }
        linearLayout2.addView(button2);
        ViewGroup.LayoutParams layoutParams4 = linearLayout2.getChildAt(1).getLayoutParams();
        Intrinsics.checkNotNull(layoutParams4, "null cannot be cast to non-null type android.widget.LinearLayout.LayoutParams");
        ((LinearLayout.LayoutParams) layoutParams4).setMarginStart(i3);
        linearLayout.addView(linearLayout2);
        frameLayout.addView(linearLayout);
        frameLayout.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.FreemeoLinkModeDialog$$ExternalSyntheticLambda2
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FreemeoLinkModeDialog.onCreateView$lambda$14(this.f$0, view);
            }
        });
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.FreemeoLinkModeDialog$$ExternalSyntheticLambda3
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                FreemeoLinkModeDialog.onCreateView$lambda$15(view);
            }
        });
        return frameLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreateView$lambda$14(FreemeoLinkModeDialog this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.dismissAllowingStateLoss();
    }

    @Override // androidx.fragment.app.Fragment
    public void onViewCreated(final View view, Bundle savedInstanceState) throws JSONException {
        Intrinsics.checkNotNullParameter(view, "view");
        super.onViewCreated(view, savedInstanceState);
        Context contextRequireContext = requireContext();
        Intrinsics.checkNotNullExpressionValue(contextRequireContext, "requireContext(...)");
        this.pairingManager = new PairingManager(contextRequireContext);
        Button button = (Button) view.findViewWithTag("refresh_button");
        if (button != null) {
            button.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.FreemeoLinkModeDialog$$ExternalSyntheticLambda0
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) throws JSONException {
                    FreemeoLinkModeDialog.onViewCreated$lambda$16(this.f$0, view, view2);
                }
            });
        }
        Button button2 = (Button) view.findViewWithTag("close_button");
        if (button2 != null) {
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.weatherstartv.FreemeoLinkModeDialog$$ExternalSyntheticLambda1
                @Override // android.view.View.OnClickListener
                public final void onClick(View view2) {
                    FreemeoLinkModeDialog.onViewCreated$lambda$17(this.f$0, view2);
                }
            });
        }
        populateLinkMode(view, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onViewCreated$lambda$16(FreemeoLinkModeDialog this$0, View view, View view2) throws JSONException {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(view, "$view");
        this$0.populateLinkMode(view, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onViewCreated$lambda$17(FreemeoLinkModeDialog this$0, View view) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.dismissAllowingStateLoss();
    }

    @Override // androidx.fragment.app.DialogFragment, androidx.fragment.app.Fragment
    public void onDestroyView() {
        Runnable runnable = this.statusRunnable;
        if (runnable != null) {
            this.handler.removeCallbacks(runnable);
        }
        this.statusRunnable = null;
        super.onDestroyView();
    }

    private final void populateLinkMode(View view, boolean forceRefresh) throws JSONException {
        PairingManager.PairingSession activePairing;
        PairingManager pairingManager = this.pairingManager;
        if (pairingManager == null) {
            return;
        }
        String strCurrentFrameIp = currentFrameIp();
        this.frameIp = strCurrentFrameIp;
        if (Intrinsics.areEqual(strCurrentFrameIp, "0.0.0.0")) {
            updateStatus(view, "------", "Connect the frame to Wi-Fi before entering link mode.", "No usable LAN address was detected.", null);
            return;
        }
        if (forceRefresh || (activePairing = pairingManager.getActivePairing()) == null) {
            activePairing = pairingManager.startPairing();
        }
        String qrPayload = pairingManager.getQrPayload(this.frameIp);
        updateStatus(view, activePairing.getCode(), "Frame address: " + this.frameIp + ":8088", "Waiting for a phone to claim this link session...", qrPayload);
        startStatusLoop(view);
    }

    private final void startStatusLoop(final View view) {
        Runnable runnable = this.statusRunnable;
        if (runnable != null) {
            this.handler.removeCallbacks(runnable);
        }
        Runnable runnable2 = new Runnable() { // from class: com.weatherstartv.FreemeoLinkModeDialog.startStatusLoop.2
            @Override // java.lang.Runnable
            public void run() throws JSONException {
                int i;
                String str;
                PairingManager pairingManager = FreemeoLinkModeDialog.this.pairingManager;
                if (pairingManager == null) {
                    return;
                }
                PairingManager.PairingSession activePairing = pairingManager.getActivePairing();
                List<PairingManager.PairedDevice> pairedDevices = pairingManager.getPairedDevices();
                if ((pairedDevices instanceof Collection) && pairedDevices.isEmpty()) {
                    i = 0;
                } else {
                    Iterator<T> it = pairedDevices.iterator();
                    i = 0;
                    while (it.hasNext()) {
                        if ((!((PairingManager.PairedDevice) it.next()).getRevoked()) && (i = i + 1) < 0) {
                            CollectionsKt.throwCountOverflow();
                        }
                    }
                }
                TextView textView = (TextView) view.findViewWithTag("status_text");
                Button button = (Button) view.findViewWithTag("refresh_button");
                if (activePairing == null) {
                    if (textView != null) {
                        if (i > 0) {
                            str = "Link session closed. " + i + " device(s) are paired to this frame.";
                        }
                        textView.setText(str);
                    }
                    if (button == null) {
                        return;
                    }
                    button.setText("New Code");
                    return;
                }
                long jCoerceAtLeast = RangesKt.coerceAtLeast(activePairing.getExpiresAt() - System.currentTimeMillis(), 0L) / 1000;
                long j = jCoerceAtLeast / 60;
                long j2 = jCoerceAtLeast % 60;
                if (textView != null) {
                    StringCompanionObject stringCompanionObject = StringCompanionObject.INSTANCE;
                    String str2 = String.format(Locale.US, "Link mode live for %d:%02d. %d device(s) already paired.", Arrays.copyOf(new Object[]{Long.valueOf(j), Long.valueOf(j2), Integer.valueOf(i)}, 3));
                    Intrinsics.checkNotNullExpressionValue(str2, "format(...)");
                    textView.setText(str2);
                }
                if (button != null) {
                    button.setText("Refresh Code");
                }
                FreemeoLinkModeDialog.this.handler.postDelayed(this, 1000L);
            }
        };
        this.statusRunnable = runnable2;
        this.handler.post(runnable2);
    }

    private final void updateStatus(View view, String code, String host, String detail, String qrPayload) {
        TextView textView = (TextView) view.findViewWithTag("pair_code");
        if (textView != null) {
            textView.setText(CollectionsKt.joinToString$default(StringsKt.chunked(code, 3), " ", null, null, 0, null, null, 62, null));
        }
        TextView textView2 = (TextView) view.findViewWithTag("host_text");
        if (textView2 != null) {
            textView2.setText(host);
        }
        TextView textView3 = (TextView) view.findViewWithTag("status_text");
        if (textView3 != null) {
            textView3.setText(detail);
        }
        ImageView imageView = (ImageView) view.findViewWithTag("qr_image");
        Bitmap bitmapGenerateQrCode = qrPayload != null ? generateQrCode(qrPayload) : null;
        if (imageView != null) {
            imageView.setImageBitmap(bitmapGenerateQrCode);
        }
        if (imageView == null) {
            return;
        }
        imageView.setAlpha(bitmapGenerateQrCode != null ? 1.0f : 0.35f);
    }

    private final String currentFrameIp() {
        try {
            Object systemService = requireContext().getApplicationContext().getSystemService(LocationWatcher.SRC_WIFI);
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.net.wifi.WifiManager");
            WifiInfo connectionInfo = ((WifiManager) systemService).getConnectionInfo();
            int ipAddress = connectionInfo != null ? connectionInfo.getIpAddress() : 0;
            if (ipAddress == 0) {
                return "0.0.0.0";
            }
            StringBuilder sb = new StringBuilder();
            sb.append(ipAddress & 255);
            sb.append('.');
            sb.append((ipAddress >> 8) & 255);
            sb.append('.');
            sb.append((ipAddress >> 16) & 255);
            sb.append('.');
            sb.append((ipAddress >> 24) & 255);
            return sb.toString();
        } catch (Exception unused) {
            return "0.0.0.0";
        }
    }

    private final Bitmap generateQrCode(String content) {
        try {
            BitMatrix bitMatrixEncode = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, QR_SIZE, QR_SIZE, MapsKt.hashMapOf(TuplesKt.to(EncodeHintType.MARGIN, 1)));
            int[] iArr = new int[bitMatrixEncode.getWidth() * bitMatrixEncode.getHeight()];
            int height = bitMatrixEncode.getHeight();
            for (int i = 0; i < height; i++) {
                int width = bitMatrixEncode.getWidth();
                for (int i2 = 0; i2 < width; i2++) {
                    iArr[(bitMatrixEncode.getWidth() * i) + i2] = bitMatrixEncode.get(i2, i) ? ViewCompat.MEASURED_STATE_MASK : -1;
                }
            }
            return Bitmap.createBitmap(iArr, bitMatrixEncode.getWidth(), bitMatrixEncode.getHeight(), Bitmap.Config.RGB_565);
        } catch (Exception e) {
            Log.e(TAG, "Failed to generate pairing QR: " + e.getMessage());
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
