package com.weatherstartv;

import android.util.Log;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: PhotoRelayPoller.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\u0011\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H\u0016¨\u0006\u0004"}, d2 = {"com/weatherstartv/PhotoRelayPoller$tick$1", "Ljava/lang/Runnable;", "run", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class PhotoRelayPoller$tick$1 implements Runnable {
    final /* synthetic */ PhotoRelayPoller this$0;

    PhotoRelayPoller$tick$1(PhotoRelayPoller photoRelayPoller) {
        this.this$0 = photoRelayPoller;
    }

    @Override // java.lang.Runnable
    public void run() {
        if (this.this$0.running) {
            final PhotoRelayPoller photoRelayPoller = this.this$0;
            new Thread(new Runnable() { // from class: com.weatherstartv.PhotoRelayPoller$tick$1$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() {
                    PhotoRelayPoller$tick$1.run$lambda$2(this.f$0, photoRelayPoller);
                }
            }).start();
            this.this$0.handler.postDelayed(this, 60000L);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void run$lambda$2(PhotoRelayPoller$tick$1 this$0, PhotoRelayPoller this$1) {
        Object objM408constructorimpl;
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(this$1, "this$1");
        try {
            Result.Companion companion = Result.INSTANCE;
            this$1.pollOnce();
            objM408constructorimpl = Result.m408constructorimpl(Unit.INSTANCE);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        Throwable thM411exceptionOrNullimpl = Result.m411exceptionOrNullimpl(objM408constructorimpl);
        if (thM411exceptionOrNullimpl != null) {
            Log.w("PhotoRelayPoller", "poll: " + thM411exceptionOrNullimpl.getMessage());
        }
    }
}
