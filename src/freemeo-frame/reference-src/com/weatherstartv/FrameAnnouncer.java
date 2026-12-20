package com.weatherstartv;

import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.util.Log;
import com.google.android.gms.common.internal.ServiceSpecificExtraArgs;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: FrameAnnouncer.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0005\u0018\u0000 \u00122\u00020\u0001:\u0001\u0012B\u0015\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0002\u0010\u0006J\u001e\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u000e2\u0006\u0010\u0010\u001a\u00020\u000eJ\u0006\u0010\u0011\u001a\u00020\fR\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\t\u001a\u0004\u0018\u00010\nX\u0082\u000e¢\u0006\u0002\n\u0000¨\u0006\u0013"}, d2 = {"Lcom/weatherstartv/FrameAnnouncer;", "", "context", "Landroid/content/Context;", "apiPort", "", "(Landroid/content/Context;I)V", ServiceSpecificExtraArgs.CastExtraArgs.LISTENER, "Landroid/net/nsd/NsdManager$RegistrationListener;", "nsd", "Landroid/net/nsd/NsdManager;", "start", "", "name", "", "frameId", "version", "stop", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FrameAnnouncer {
    public static final String SERVICE_TYPE = "_onthe8s._tcp.";
    private static final String TAG = "FrameAnnouncer";
    private final int apiPort;
    private final Context context;
    private NsdManager.RegistrationListener listener;
    private NsdManager nsd;

    public FrameAnnouncer(Context context, int i) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.apiPort = i;
    }

    public final void start(String name, String frameId, String version) {
        Intrinsics.checkNotNullParameter(name, "name");
        Intrinsics.checkNotNullParameter(frameId, "frameId");
        Intrinsics.checkNotNullParameter(version, "version");
        if (this.listener != null) {
            return;
        }
        NsdServiceInfo nsdServiceInfo = new NsdServiceInfo();
        nsdServiceInfo.setServiceName(name);
        nsdServiceInfo.setServiceType(SERVICE_TYPE);
        nsdServiceInfo.setPort(this.apiPort);
        nsdServiceInfo.setAttribute("frame_id", StringsKt.take(frameId, 32));
        nsdServiceInfo.setAttribute("version", version);
        NsdManager.RegistrationListener registrationListener = new NsdManager.RegistrationListener() { // from class: com.weatherstartv.FrameAnnouncer$start$l$1
            @Override // android.net.nsd.NsdManager.RegistrationListener
            public void onServiceRegistered(NsdServiceInfo info) {
                Intrinsics.checkNotNullParameter(info, "info");
                Log.d("FrameAnnouncer", "Registered " + info.getServiceName());
            }

            @Override // android.net.nsd.NsdManager.RegistrationListener
            public void onRegistrationFailed(NsdServiceInfo info, int code) {
                Intrinsics.checkNotNullParameter(info, "info");
                Log.w("FrameAnnouncer", "Registration failed: " + code);
                this.this$0.listener = null;
            }

            @Override // android.net.nsd.NsdManager.RegistrationListener
            public void onServiceUnregistered(NsdServiceInfo info) {
                Intrinsics.checkNotNullParameter(info, "info");
                Log.d("FrameAnnouncer", "Unregistered");
            }

            @Override // android.net.nsd.NsdManager.RegistrationListener
            public void onUnregistrationFailed(NsdServiceInfo info, int code) {
                Intrinsics.checkNotNullParameter(info, "info");
                Log.w("FrameAnnouncer", "Unregistration failed: " + code);
            }
        };
        try {
            Object systemService = this.context.getSystemService("servicediscovery");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.net.nsd.NsdManager");
            NsdManager nsdManager = (NsdManager) systemService;
            nsdManager.registerService(nsdServiceInfo, 1, registrationListener);
            this.nsd = nsdManager;
            this.listener = registrationListener;
        } catch (Exception e) {
            Log.w(TAG, "mDNS unavailable: " + e.getMessage());
        }
    }

    public final void stop() {
        NsdManager.RegistrationListener registrationListener = this.listener;
        if (registrationListener == null) {
            return;
        }
        Unit unit = null;
        this.listener = null;
        try {
            Result.Companion companion = Result.INSTANCE;
            FrameAnnouncer frameAnnouncer = this;
            NsdManager nsdManager = this.nsd;
            if (nsdManager != null) {
                nsdManager.unregisterService(registrationListener);
                unit = Unit.INSTANCE;
            }
            Result.m408constructorimpl(unit);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th));
        }
    }
}
