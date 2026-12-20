package com.weatherstartv;

import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Environment;
import android.os.FileObserver;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.support.v4.media.session.PlaybackStateCompat;
import android.util.Log;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: FrameoPhotoWatcher.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000@\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010#\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0005\u0018\u0000 \u001a2\u00020\u0001:\u0001\u001aB\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0002\u0010\u0004J\u0010\u0010\u0014\u001a\u00020\u000f2\u0006\u0010\u0015\u001a\u00020\u0016H\u0002J\u0006\u0010\u0017\u001a\u00020\u000fJ\u0006\u0010\u0018\u001a\u00020\u000fJ\u0006\u0010\u0019\u001a\u00020\u000fR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\t0\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\n\u001a\u0004\u0018\u00010\u000bX\u0082\u000e¢\u0006\u0002\n\u0000R(\u0010\f\u001a\u0010\u0012\u0004\u0012\u00020\u000e\u0012\u0004\u0012\u00020\u000f\u0018\u00010\rX\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b\u0010\u0010\u0011\"\u0004\b\u0012\u0010\u0013¨\u0006\u001b"}, d2 = {"Lcom/weatherstartv/FrameoPhotoWatcher;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "handler", "Landroid/os/Handler;", "knownFiles", "", "", "observer", "Landroid/os/FileObserver;", "onPhotoReceived", "Lkotlin/Function1;", "Ljava/io/File;", "", "getOnPhotoReceived", "()Lkotlin/jvm/functions/Function1;", "setOnPhotoReceived", "(Lkotlin/jvm/functions/Function1;)V", "showPhotoReceivedNotification", "receipt", "Lcom/weatherstartv/UploadReceiptStore$Receipt;", "start", "stop", "syncExisting", "Companion", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class FrameoPhotoWatcher {
    private static final File FRAMEO_MEDIA_DIR = new File(Environment.getExternalStorageDirectory(), "frameo_files/media");
    private static final String TAG = "FrameoPhotoWatcher";
    private final Context context;
    private final Handler handler;
    private final Set<String> knownFiles;
    private FileObserver observer;
    private Function1<? super File, Unit> onPhotoReceived;

    public final Function1<File, Unit> getOnPhotoReceived() {
        return this.onPhotoReceived;
    }

    public final void setOnPhotoReceived(Function1<? super File, Unit> function1) {
        this.onPhotoReceived = function1;
    }

    public FrameoPhotoWatcher(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        this.context = context;
        this.handler = new Handler(Looper.getMainLooper());
        this.knownFiles = new LinkedHashSet();
    }

    public final void start() {
        File[] fileArrListFiles = FRAMEO_MEDIA_DIR.listFiles();
        if (fileArrListFiles != null) {
            for (File file : fileArrListFiles) {
                Set<String> set = this.knownFiles;
                String name = file.getName();
                Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
                set.add(name);
            }
        }
        StringBuilder sb = new StringBuilder("Starting watcher on ");
        File file2 = FRAMEO_MEDIA_DIR;
        sb.append(file2.getAbsolutePath());
        sb.append(" (");
        sb.append(this.knownFiles.size());
        sb.append(" existing)");
        Log.d(TAG, sb.toString());
        AnonymousClass2 anonymousClass2 = new AnonymousClass2(file2.getAbsolutePath());
        this.observer = anonymousClass2;
        anonymousClass2.startWatching();
    }

    /* JADX INFO: renamed from: com.weatherstartv.FrameoPhotoWatcher$start$2, reason: invalid class name */
    /* JADX INFO: compiled from: FrameoPhotoWatcher.kt */
    @Metadata(d1 = {"\u0000\u001d\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\u001a\u0010\u0002\u001a\u00020\u00032\u0006\u0010\u0004\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u0007H\u0016¨\u0006\b"}, d2 = {"com/weatherstartv/FrameoPhotoWatcher$start$2", "Landroid/os/FileObserver;", "onEvent", "", NotificationCompat.CATEGORY_EVENT, "", "path", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public static final class AnonymousClass2 extends FileObserver {
        AnonymousClass2(String str) {
            super(str, 136);
        }

        @Override // android.os.FileObserver
        public void onEvent(int event, String path) {
            if (path == null || FrameoPhotoWatcher.this.knownFiles.contains(path)) {
                return;
            }
            if (StringsKt.endsWith$default(path, ".webp", false, 2, (Object) null) || StringsKt.endsWith$default(path, ".jpg", false, 2, (Object) null) || StringsKt.endsWith$default(path, ".png", false, 2, (Object) null)) {
                FrameoPhotoWatcher.this.knownFiles.add(path);
                File file = new File(FrameoPhotoWatcher.FRAMEO_MEDIA_DIR, path);
                if (!file.exists() || file.length() < PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID) {
                    return;
                }
                Log.d(FrameoPhotoWatcher.TAG, "New Frameo photo detected: " + path + " (" + file.length() + " bytes)");
                File file2 = new File(FrameoPhotoWatcher.this.context.getExternalFilesDir(null), "photos");
                file2.mkdirs();
                StringBuilder sb = new StringBuilder("frameo_");
                sb.append(path);
                final File file3 = new File(file2, sb.toString());
                try {
                    FilesKt.copyTo$default(file, file3, true, 0, 4, null);
                    Log.d(FrameoPhotoWatcher.TAG, "Copied to " + file3.getAbsolutePath());
                    Context context = FrameoPhotoWatcher.this.context;
                    Intent intent = new Intent("android.intent.action.MEDIA_SCANNER_SCAN_FILE");
                    intent.setData(Uri.fromFile(file3));
                    context.sendBroadcast(intent);
                    UploadReceiptStore uploadReceiptStore = UploadReceiptStore.INSTANCE;
                    Context context2 = FrameoPhotoWatcher.this.context;
                    String name = file3.getName();
                    Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
                    final UploadReceiptStore.Receipt receiptRecord = uploadReceiptStore.record(context2, "frameo_sandbox", "Frameo sandbox link", CollectionsKt.listOf(new UploadReceiptStore.Item(name, file3.length())), file2);
                    Handler handler = FrameoPhotoWatcher.this.handler;
                    final FrameoPhotoWatcher frameoPhotoWatcher = FrameoPhotoWatcher.this;
                    handler.post(new Runnable() { // from class: com.weatherstartv.FrameoPhotoWatcher$start$2$$ExternalSyntheticLambda0
                        @Override // java.lang.Runnable
                        public final void run() {
                            FrameoPhotoWatcher.AnonymousClass2.onEvent$lambda$1(frameoPhotoWatcher, receiptRecord, file3);
                        }
                    });
                } catch (Exception e) {
                    Log.e(FrameoPhotoWatcher.TAG, "Failed to copy " + path + ": " + e.getMessage());
                }
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static final void onEvent$lambda$1(FrameoPhotoWatcher this$0, UploadReceiptStore.Receipt receipt, File dest) {
            Intrinsics.checkNotNullParameter(this$0, "this$0");
            Intrinsics.checkNotNullParameter(receipt, "$receipt");
            Intrinsics.checkNotNullParameter(dest, "$dest");
            this$0.showPhotoReceivedNotification(receipt);
            Function1<File, Unit> onPhotoReceived = this$0.getOnPhotoReceived();
            if (onPhotoReceived != null) {
                onPhotoReceived.invoke(dest);
            }
        }
    }

    public final void stop() {
        FileObserver fileObserver = this.observer;
        if (fileObserver != null) {
            fileObserver.stopWatching();
        }
        this.observer = null;
        Log.d(TAG, "Watcher stopped");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void showPhotoReceivedNotification(UploadReceiptStore.Receipt receipt) {
        String str;
        if (receipt.getItemCount() == 1) {
            str = "New photo received from " + receipt.getSourceLabel();
        } else {
            str = receipt.getItemCount() + " new photos received from " + receipt.getSourceLabel();
        }
        Toast.makeText(this.context, str, 0).show();
        try {
            MediaPlayer mediaPlayerCreate = MediaPlayer.create(this.context, Settings.System.DEFAULT_NOTIFICATION_URI);
            if (mediaPlayerCreate != null) {
                mediaPlayerCreate.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.weatherstartv.FrameoPhotoWatcher$$ExternalSyntheticLambda1
                    @Override // android.media.MediaPlayer.OnCompletionListener
                    public final void onCompletion(MediaPlayer mediaPlayer) {
                        mediaPlayer.release();
                    }
                });
            }
            if (mediaPlayerCreate != null) {
                mediaPlayerCreate.start();
            }
        } catch (Exception unused) {
        }
    }

    public final void syncExisting() {
        new Thread(new Runnable() { // from class: com.weatherstartv.FrameoPhotoWatcher$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                FrameoPhotoWatcher.syncExisting$lambda$7(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code duplicated, block: B:25:0x00a4  */
    /* JADX WARN: Code duplicated, block: B:27:0x00ba  */
    /* JADX WARN: Code duplicated, block: B:49:0x00bd A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:9:0x0041  */
    /* JADX WARN: Instruction removed from duplicated block: B:25:0x00a4, please report this as an issue */
    public static final void syncExisting$lambda$7(final FrameoPhotoWatcher this$0) {
        Set setEmptySet;
        int i;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        File file = new File(this$0.context.getExternalFilesDir(null), "photos");
        file.mkdirs();
        File[] fileArrListFiles = file.listFiles();
        int i2 = 0;
        if (fileArrListFiles != null) {
            ArrayList arrayList = new ArrayList(fileArrListFiles.length);
            for (File file2 : fileArrListFiles) {
                arrayList.add(file2.getName());
            }
            setEmptySet = CollectionsKt.toSet(arrayList);
            if (setEmptySet == null) {
                setEmptySet = SetsKt.emptySet();
            }
        } else {
            setEmptySet = SetsKt.emptySet();
        }
        ArrayList arrayList2 = new ArrayList();
        File[] fileArrListFiles2 = FRAMEO_MEDIA_DIR.listFiles();
        if (fileArrListFiles2 != null) {
            ArrayList<File> arrayList3 = new ArrayList();
            for (File file3 : fileArrListFiles2) {
                if (file3.isFile() && file3.length() > PlaybackStateCompat.ACTION_PLAY_FROM_MEDIA_ID) {
                    String name = file3.getName();
                    Intrinsics.checkNotNullExpressionValue(name, "getName(...)");
                    if (StringsKt.endsWith$default(name, ".webp", false, 2, (Object) null)) {
                        if (!setEmptySet.contains("frameo_" + file3.getName())) {
                            arrayList3.add(file3);
                        }
                    } else {
                        String name2 = file3.getName();
                        Intrinsics.checkNotNullExpressionValue(name2, "getName(...)");
                        if (StringsKt.endsWith$default(name2, ".jpg", false, 2, (Object) null)) {
                            if (!setEmptySet.contains("frameo_" + file3.getName())) {
                                arrayList3.add(file3);
                            }
                        } else {
                            String name3 = file3.getName();
                            Intrinsics.checkNotNullExpressionValue(name3, "getName(...)");
                            if (StringsKt.endsWith$default(name3, ".png", false, 2, (Object) null)) {
                                if (!setEmptySet.contains("frameo_" + file3.getName())) {
                                    arrayList3.add(file3);
                                }
                            }
                        }
                    }
                }
            }
            for (File file4 : arrayList3) {
                try {
                    File file5 = new File(file, "frameo_" + file4.getName());
                    Intrinsics.checkNotNull(file4);
                    FilesKt.copyTo$default(file4, file5, true, 0, 4, null);
                    Context context = this$0.context;
                    Intent intent = new Intent("android.intent.action.MEDIA_SCANNER_SCAN_FILE");
                    intent.setData(Uri.fromFile(file5));
                    context.sendBroadcast(intent);
                    i2++;
                    String name4 = file5.getName();
                    Intrinsics.checkNotNullExpressionValue(name4, "getName(...)");
                    arrayList2.add(new UploadReceiptStore.Item(name4, file5.length()));
                } catch (Exception unused) {
                }
            }
            i = i2;
        } else {
            i = 0;
        }
        if (i > 0) {
            final UploadReceiptStore.Receipt receiptRecord = UploadReceiptStore.INSTANCE.record(this$0.context, "frameo_sandbox", "Frameo sandbox link", arrayList2, file);
            Log.d(TAG, "Synced " + i + " existing Frameo photos");
            this$0.handler.post(new Runnable() { // from class: com.weatherstartv.FrameoPhotoWatcher$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    FrameoPhotoWatcher.syncExisting$lambda$7$lambda$6(this.f$0, receiptRecord);
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void syncExisting$lambda$7$lambda$6(FrameoPhotoWatcher this$0, UploadReceiptStore.Receipt receipt) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(receipt, "$receipt");
        this$0.showPhotoReceivedNotification(receipt);
    }
}
