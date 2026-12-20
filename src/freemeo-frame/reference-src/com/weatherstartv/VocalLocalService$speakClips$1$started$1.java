package com.weatherstartv;

import android.os.Handler;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;

/* JADX INFO: compiled from: VocalLocalService.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\b\n\u0000\n\u0002\u0010\u0002\n\u0000\u0010\u0000\u001a\u00020\u0001H\n¢\u0006\u0002\b\u0002"}, d2 = {"<anonymous>", "", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
final class VocalLocalService$speakClips$1$started$1 extends Lambda implements Function0<Unit> {
    final /* synthetic */ VocalLocalService this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    VocalLocalService$speakClips$1$started$1(VocalLocalService vocalLocalService) {
        super(0);
        this.this$0 = vocalLocalService;
    }

    @Override // kotlin.jvm.functions.Function0
    public /* bridge */ /* synthetic */ Unit invoke() {
        invoke2();
        return Unit.INSTANCE;
    }

    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
    public final void invoke2() {
        Handler handler = this.this$0.handler;
        final VocalLocalService vocalLocalService = this.this$0;
        handler.post(new Runnable() { // from class: com.weatherstartv.VocalLocalService$speakClips$1$started$1$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                VocalLocalService$speakClips$1$started$1.invoke$lambda$0(vocalLocalService);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void invoke$lambda$0(VocalLocalService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.stitching = false;
        if (this$0.playing) {
            this$0.playing = false;
            this$0.playLock = false;
            this$0.abandonAudioFocus();
            Function0 function0 = this$0.onDoneCallback;
            if (function0 != null) {
                function0.invoke();
            }
        }
    }
}
