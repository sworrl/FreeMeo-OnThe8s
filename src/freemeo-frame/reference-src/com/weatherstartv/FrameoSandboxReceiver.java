package com.weatherstartv;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import kotlin.Metadata;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: FrameoSandboxService.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\u0018\u0000 \u000b2\u00020\u0001:\u0001\u000bB\u0005¢\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0002J\u0018\u0010\u0007\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\b\u001a\u00020\tH\u0016J\u0010\u0010\n\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\u0002¨\u0006\f"}, d2 = {"Lcom/weatherstartv/FrameoSandboxReceiver;", "Landroid/content/BroadcastReceiver;", "()V", "finishCheck", "", "context", "Landroid/content/Context;", "onReceive", "intent", "Landroid/content/Intent;", "startCheck", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FrameoSandboxReceiver extends BroadcastReceiver {
    public static final String ACTION_CHECK = "com.onthe8s.FRAMEO_SANDBOX_CHECK";
    public static final String ACTION_KILL = "com.onthe8s.FRAMEO_SANDBOX_KILL";
    private static final long CHECK_DURATION_MS = 120000;

    /* JADX INFO: renamed from: Companion, reason: from kotlin metadata */
    public static final Companion INSTANCE = new Companion(null);
    private static final String FRAMEO_PKG = "net.frameo.frame";
    private static final String TAG = "FrameoSandbox";

    /* JADX INFO: compiled from: FrameoSandboxService.kt */
    @Metadata(d1 = {"\u00000\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\b\u0086\u0003\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u000e\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rJ\u0016\u0010\u000e\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\r2\u0006\u0010\u000f\u001a\u00020\u0010R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0011"}, d2 = {"Lcom/weatherstartv/FrameoSandboxReceiver$Companion;", "", "()V", "ACTION_CHECK", "", "ACTION_KILL", "CHECK_DURATION_MS", "", "FRAMEO_PKG", "TAG", "cancelChecks", "", "context", "Landroid/content/Context;", "scheduleChecks", "intervalHours", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public final void scheduleChecks(Context context, int intervalHours) {
            Intrinsics.checkNotNullParameter(context, "context");
            Object systemService = context.getSystemService(NotificationCompat.CATEGORY_ALARM);
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.AlarmManager");
            AlarmManager alarmManager = (AlarmManager) systemService;
            Intent intent = new Intent(FrameoSandboxReceiver.ACTION_CHECK).setPackage(context.getPackageName());
            Intrinsics.checkNotNullExpressionValue(intent, "setPackage(...)");
            PendingIntent broadcast = PendingIntent.getBroadcast(context, 0, intent, 201326592);
            if (intervalHours <= 0) {
                alarmManager.cancel(broadcast);
                Log.d(FrameoSandboxReceiver.TAG, "Sandbox checks disabled");
                return;
            }
            long j = ((long) intervalHours) * 3600000;
            alarmManager.setRepeating(2, SystemClock.elapsedRealtime() + j, j, broadcast);
            Log.d(FrameoSandboxReceiver.TAG, "Sandbox checks scheduled every " + intervalHours + 'h');
        }

        public final void cancelChecks(Context context) {
            Intrinsics.checkNotNullParameter(context, "context");
            scheduleChecks(context, 0);
        }
    }

    @Override // android.content.BroadcastReceiver
    public void onReceive(Context context, Intent intent) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(intent, "intent");
        String action = intent.getAction();
        if (action != null) {
            int iHashCode = action.hashCode();
            if (iHashCode == -1034739679) {
                if (action.equals(ACTION_CHECK)) {
                    startCheck(context);
                }
            } else if (iHashCode == -310233851 && action.equals(ACTION_KILL)) {
                finishCheck(context);
            }
        }
    }

    private final void startCheck(Context context) {
        Log.d(TAG, "Starting sandbox check — enabling Frameo");
        try {
            Runtime.getRuntime().exec(new String[]{"su", "-c", "pm enable net.frameo.frame"}).waitFor();
            Intent launchIntentForPackage = context.getPackageManager().getLaunchIntentForPackage(FRAMEO_PKG);
            if (launchIntentForPackage != null) {
                launchIntentForPackage.addFlags(268435456);
                context.startActivity(launchIntentForPackage);
            }
            Intent intent = new Intent(ACTION_KILL).setPackage(context.getPackageName());
            Intrinsics.checkNotNullExpressionValue(intent, "setPackage(...)");
            PendingIntent broadcast = PendingIntent.getBroadcast(context, 1, intent, 201326592);
            Object systemService = context.getSystemService(NotificationCompat.CATEGORY_ALARM);
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.AlarmManager");
            ((AlarmManager) systemService).set(2, SystemClock.elapsedRealtime() + CHECK_DURATION_MS, broadcast);
            Log.d(TAG, "Frameo launched — will kill in 120s");
        } catch (Exception e) {
            Log.e(TAG, "Failed to start check: " + e.getMessage());
        }
    }

    private final void finishCheck(Context context) {
        Log.d(TAG, "Finishing sandbox check — syncing photos and killing Frameo");
        try {
            new FrameoPhotoWatcher(context).syncExisting();
            Runtime.getRuntime().exec(new String[]{"su", "-c", "am force-stop net.frameo.frame"}).waitFor();
            Runtime.getRuntime().exec(new String[]{"su", "-c", "pm disable net.frameo.frame"}).waitFor();
            Intent intent = new Intent(context, (Class<?>) MainActivity.class);
            intent.addFlags(335544320);
            context.startActivity(intent);
            Log.d(TAG, "Sandbox check complete");
        } catch (Exception e) {
            Log.e(TAG, "Failed to finish check: " + e.getMessage());
        }
    }
}
