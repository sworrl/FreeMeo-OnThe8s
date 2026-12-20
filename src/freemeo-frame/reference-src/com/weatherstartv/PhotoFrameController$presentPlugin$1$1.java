package com.weatherstartv;

import android.graphics.Bitmap;
import java.util.concurrent.TimeUnit;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Lambda;

/* JADX INFO: compiled from: PhotoFrameController.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\b\n\u0000\n\u0002\u0010\u0002\n\u0000\u0010\u0000\u001a\u00020\u0001H\n¢\u0006\u0002\b\u0002"}, d2 = {"<anonymous>", "", "invoke"}, k = 3, mv = {1, 9, 0}, xi = 48)
final class PhotoFrameController$presentPlugin$1$1 extends Lambda implements Function0<Unit> {
    final /* synthetic */ PhotoFrameController this$0;

    /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
    PhotoFrameController$presentPlugin$1$1(PhotoFrameController photoFrameController) {
        super(0);
        this.this$0 = photoFrameController;
    }

    @Override // kotlin.jvm.functions.Function0
    public /* bridge */ /* synthetic */ Unit invoke() {
        invoke2();
        return Unit.INSTANCE;
    }

    /* JADX INFO: renamed from: invoke, reason: avoid collision after fix types in other method */
    public final void invoke2() {
        this.this$0.setPluginCardShowing(false);
        final PhotoFrameController photoFrameController = this.this$0;
        new Thread(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$presentPlugin$1$1$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                PhotoFrameController$presentPlugin$1$1.invoke$lambda$1(photoFrameController);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void invoke$lambda$1(final PhotoFrameController this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        final Bitmap bitmapAdvanceToNext = (Bitmap) this$0.prefetchQueue.poll(2L, TimeUnit.SECONDS);
        if (bitmapAdvanceToNext == null) {
            bitmapAdvanceToNext = this$0.photosService.advanceToNext();
        }
        this$0.handler.post(new Runnable() { // from class: com.weatherstartv.PhotoFrameController$presentPlugin$1$1$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() throws InterruptedException {
                PhotoFrameController$presentPlugin$1$1.invoke$lambda$1$lambda$0(this$0, bitmapAdvanceToNext);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void invoke$lambda$1$lambda$0(PhotoFrameController this$0, Bitmap bitmap) throws InterruptedException {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (!this$0.running || this$0.getCurrentMode() != PhotoFrameController.Mode.PHOTO || bitmap == null) {
            if (this$0.running && this$0.getCurrentMode() == PhotoFrameController.Mode.PHOTO) {
                this$0.startPhotoSlideshow();
                return;
            }
            return;
        }
        this$0.currentDisplayedBitmap = bitmap;
        this$0.slideshowView.startSlideshow(bitmap);
    }
}
