package com.weatherstartv;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.support.v4.media.session.MediaSessionCompat;
import com.google.android.gms.actions.SearchIntents;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: OnThe8sAutoMediaService.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000)\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\t\n\u0002\b\u0004*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H\u0016J\b\u0010\u0004\u001a\u00020\u0003H\u0016J\u001c\u0010\u0005\u001a\u00020\u00032\b\u0010\u0006\u001a\u0004\u0018\u00010\u00072\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0016J\u001c\u0010\n\u001a\u00020\u00032\b\u0010\u000b\u001a\u0004\u0018\u00010\u00072\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0016J\u0010\u0010\f\u001a\u00020\u00032\u0006\u0010\r\u001a\u00020\u000eH\u0016J\b\u0010\u000f\u001a\u00020\u0003H\u0016J\b\u0010\u0010\u001a\u00020\u0003H\u0016J\b\u0010\u0011\u001a\u00020\u0003H\u0016¨\u0006\u0012"}, d2 = {"com/weatherstartv/OnThe8sAutoMediaService$sessionCallback$1", "Landroid/support/v4/media/session/MediaSessionCompat$Callback;", "onPause", "", "onPlay", "onPlayFromMediaId", "mediaId", "", "extras", "Landroid/os/Bundle;", "onPlayFromSearch", SearchIntents.EXTRA_QUERY, "onSeekTo", "pos", "", "onSkipToNext", "onSkipToPrevious", "onStop", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class OnThe8sAutoMediaService$sessionCallback$1 extends MediaSessionCompat.Callback {
    final /* synthetic */ OnThe8sAutoMediaService this$0;

    OnThe8sAutoMediaService$sessionCallback$1(OnThe8sAutoMediaService onThe8sAutoMediaService) {
        this.this$0 = onThe8sAutoMediaService;
    }

    @Override // android.support.v4.media.session.MediaSessionCompat.Callback
    public void onPlay() {
        final OnThe8sAutoMediaService onThe8sAutoMediaService = this.this$0;
        new Thread(new Runnable() { // from class: com.weatherstartv.OnThe8sAutoMediaService$sessionCallback$1$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                OnThe8sAutoMediaService$sessionCallback$1.onPlay$lambda$0(onThe8sAutoMediaService);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onPlay$lambda$0(OnThe8sAutoMediaService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        List listEnsureCatalogLoaded$default = OnThe8sAutoMediaService.ensureCatalogLoaded$default(this$0, false, 1, null);
        if (listEnsureCatalogLoaded$default.isEmpty()) {
            this$0.updatePlaybackError("Falcon catalog unavailable");
            return;
        }
        int size = listEnsureCatalogLoaded$default.size();
        int i = this$0.currentIndex;
        if (i < 0 || i >= size) {
            this$0.currentIndex = 0;
        }
        this$0.playSongAt(this$0.currentIndex);
    }

    @Override // android.support.v4.media.session.MediaSessionCompat.Callback
    public void onPlayFromMediaId(String mediaId, Bundle extras) {
        final String string = mediaId != null ? StringsKt.trim((CharSequence) mediaId).toString() : null;
        if (string == null) {
            string = "";
        }
        if (string.length() == 0) {
            return;
        }
        final OnThe8sAutoMediaService onThe8sAutoMediaService = this.this$0;
        new Thread(new Runnable() { // from class: com.weatherstartv.OnThe8sAutoMediaService$sessionCallback$1$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                OnThe8sAutoMediaService$sessionCallback$1.onPlayFromMediaId$lambda$2(onThe8sAutoMediaService, string);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onPlayFromMediaId$lambda$2(OnThe8sAutoMediaService this$0, String songId) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(songId, "$songId");
        int i = 0;
        Iterator it = OnThe8sAutoMediaService.ensureCatalogLoaded$default(this$0, false, 1, null).iterator();
        while (true) {
            if (!it.hasNext()) {
                i = -1;
                break;
            } else if (Intrinsics.areEqual(((OnThe8sAutoMediaService.Song) it.next()).getId(), songId)) {
                break;
            } else {
                i++;
            }
        }
        if (i < 0) {
            this$0.updatePlaybackError("Requested track is unavailable");
        } else {
            this$0.playSongAt(i);
        }
    }

    @Override // android.support.v4.media.session.MediaSessionCompat.Callback
    public void onPlayFromSearch(String query, Bundle extras) {
        if (query == null) {
            query = "";
        }
        final String lowerCase = StringsKt.trim((CharSequence) query).toString().toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        final OnThe8sAutoMediaService onThe8sAutoMediaService = this.this$0;
        new Thread(new Runnable() { // from class: com.weatherstartv.OnThe8sAutoMediaService$sessionCallback$1$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                OnThe8sAutoMediaService$sessionCallback$1.onPlayFromSearch$lambda$4(onThe8sAutoMediaService, lowerCase);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onPlayFromSearch$lambda$4(OnThe8sAutoMediaService this$0, String normalizedQuery) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(normalizedQuery, "$normalizedQuery");
        List listEnsureCatalogLoaded$default = OnThe8sAutoMediaService.ensureCatalogLoaded$default(this$0, false, 1, null);
        if (listEnsureCatalogLoaded$default.isEmpty()) {
            this$0.updatePlaybackError("Falcon catalog unavailable");
            return;
        }
        Iterator it = listEnsureCatalogLoaded$default.iterator();
        int i = 0;
        while (true) {
            if (!it.hasNext()) {
                i = -1;
                break;
            }
            OnThe8sAutoMediaService.Song song = (OnThe8sAutoMediaService.Song) it.next();
            String lowerCase = (song.getTitle() + ' ' + song.getArtist()).toLowerCase(Locale.ROOT);
            Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
            String str = normalizedQuery;
            if ((!StringsKt.isBlank(str)) && StringsKt.contains$default((CharSequence) lowerCase, (CharSequence) str, false, 2, (Object) null)) {
                break;
            } else {
                i++;
            }
        }
        this$0.playSongAt(i >= 0 ? i : 0);
    }

    @Override // android.support.v4.media.session.MediaSessionCompat.Callback
    public void onPause() {
        this.this$0.pausePlayback();
    }

    @Override // android.support.v4.media.session.MediaSessionCompat.Callback
    public void onStop() {
        OnThe8sAutoMediaService.stopPlayback$default(this.this$0, false, 1, null);
        this.this$0.stopSelf();
    }

    @Override // android.support.v4.media.session.MediaSessionCompat.Callback
    public void onSkipToNext() {
        final OnThe8sAutoMediaService onThe8sAutoMediaService = this.this$0;
        new Thread(new Runnable() { // from class: com.weatherstartv.OnThe8sAutoMediaService$sessionCallback$1$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                OnThe8sAutoMediaService$sessionCallback$1.onSkipToNext$lambda$5(onThe8sAutoMediaService);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onSkipToNext$lambda$5(OnThe8sAutoMediaService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        int size = 0;
        List listEnsureCatalogLoaded$default = OnThe8sAutoMediaService.ensureCatalogLoaded$default(this$0, false, 1, null);
        if (listEnsureCatalogLoaded$default.isEmpty()) {
            this$0.updatePlaybackError("Falcon catalog unavailable");
            return;
        }
        int size2 = listEnsureCatalogLoaded$default.size();
        int i = this$0.currentIndex;
        if (i >= 0 && i < size2) {
            size = (this$0.currentIndex + 1) % listEnsureCatalogLoaded$default.size();
        }
        this$0.playSongAt(size);
    }

    @Override // android.support.v4.media.session.MediaSessionCompat.Callback
    public void onSkipToPrevious() {
        final OnThe8sAutoMediaService onThe8sAutoMediaService = this.this$0;
        new Thread(new Runnable() { // from class: com.weatherstartv.OnThe8sAutoMediaService$sessionCallback$1$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                OnThe8sAutoMediaService$sessionCallback$1.onSkipToPrevious$lambda$6(onThe8sAutoMediaService);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onSkipToPrevious$lambda$6(OnThe8sAutoMediaService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        int size = 0;
        List listEnsureCatalogLoaded$default = OnThe8sAutoMediaService.ensureCatalogLoaded$default(this$0, false, 1, null);
        if (listEnsureCatalogLoaded$default.isEmpty()) {
            this$0.updatePlaybackError("Falcon catalog unavailable");
            return;
        }
        int size2 = listEnsureCatalogLoaded$default.size();
        int i = this$0.currentIndex;
        if (i >= 0 && i < size2) {
            size = ((this$0.currentIndex - 1) + listEnsureCatalogLoaded$default.size()) % listEnsureCatalogLoaded$default.size();
        }
        this$0.playSongAt(size);
    }

    @Override // android.support.v4.media.session.MediaSessionCompat.Callback
    public void onSeekTo(long pos) {
        MediaPlayer mediaPlayer = this.this$0.mediaPlayer;
        if (mediaPlayer == null) {
            return;
        }
        try {
            mediaPlayer.seekTo((int) pos);
            OnThe8sAutoMediaService.Song songCurrentSong = this.this$0.currentSong();
            if (songCurrentSong == null) {
                return;
            }
            OnThe8sAutoMediaService.updatePlaybackState$default(this.this$0, 3, songCurrentSong, pos, null, 8, null);
            this.this$0.refreshNotification(songCurrentSong, true);
        } catch (Exception unused) {
        }
    }
}
