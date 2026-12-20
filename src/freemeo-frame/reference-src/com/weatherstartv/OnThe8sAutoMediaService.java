package com.weatherstartv;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.support.v4.media.MediaBrowserCompat;
import android.support.v4.media.MediaDescriptionCompat;
import android.support.v4.media.MediaMetadataCompat;
import android.support.v4.media.session.MediaSessionCompat;
import android.support.v4.media.session.PlaybackStateCompat;
import androidx.core.app.NotificationCompat;
import androidx.media.MediaBrowserServiceCompat;
import androidx.media.session.MediaButtonReceiver;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Metadata;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: compiled from: OnThe8sAutoMediaService.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\u009d\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0019*\u0001!\u0018\u0000 X2\u00020\u0001:\u0002XYB\u0005¢\u0006\u0002\u0010\u0002J\b\u0010#\u001a\u00020$H\u0002J\u0010\u0010%\u001a\u00020&2\u0006\u0010'\u001a\u00020\u001fH\u0002J\u0018\u0010(\u001a\u00020)2\u0006\u0010'\u001a\u00020\u001f2\u0006\u0010*\u001a\u00020+H\u0002J\b\u0010,\u001a\u00020$H\u0002J\n\u0010-\u001a\u0004\u0018\u00010\u001fH\u0002J\u0018\u0010.\u001a\b\u0012\u0004\u0012\u00020\u001f0\u001e2\b\b\u0002\u0010/\u001a\u00020+H\u0002J\b\u00100\u001a\u00020$H\u0016J\b\u00101\u001a\u00020$H\u0016J\"\u00102\u001a\u0002032\u0006\u00104\u001a\u0002052\u0006\u00106\u001a\u00020\f2\b\u00107\u001a\u0004\u0018\u000108H\u0016J$\u00109\u001a\u00020$2\u0006\u0010:\u001a\u0002052\u0012\u0010;\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020>0=0<H\u0016J\"\u0010?\u001a\u00020\f2\b\u0010@\u001a\u0004\u0018\u00010A2\u0006\u0010B\u001a\u00020\f2\u0006\u0010C\u001a\u00020\fH\u0016J\u0016\u0010D\u001a\b\u0012\u0004\u0012\u00020\u001f0\u001e2\u0006\u0010E\u001a\u000205H\u0002J\b\u0010F\u001a\u00020$H\u0002J\b\u0010G\u001a\u00020\fH\u0002J\u0010\u0010H\u001a\u00020$2\u0006\u0010I\u001a\u00020\fH\u0002J\b\u0010J\u001a\u00020\u000eH\u0002J\u0018\u0010K\u001a\u00020$2\u0006\u0010'\u001a\u00020\u001f2\u0006\u0010*\u001a\u00020+H\u0002J\b\u0010L\u001a\u00020$H\u0002J\b\u0010M\u001a\u00020+H\u0002J\u0012\u0010N\u001a\u00020$2\b\b\u0002\u0010O\u001a\u00020+H\u0002J\u0018\u0010P\u001a\u00020$2\u0006\u0010'\u001a\u00020\u001f2\u0006\u0010Q\u001a\u00020\u000eH\u0002J\u0010\u0010R\u001a\u00020$2\u0006\u0010S\u001a\u000205H\u0002J2\u0010T\u001a\u00020$2\u0006\u0010U\u001a\u00020\f2\n\b\u0002\u0010'\u001a\u0004\u0018\u00010\u001f2\b\b\u0002\u0010V\u001a\u00020\u000e2\n\b\u0002\u0010W\u001a\u0004\u0018\u000105H\u0002R\u0010\u0010\u0003\u001a\u0004\u0018\u00010\u0004X\u0082\u000e¢\u0006\u0002\n\u0000R\u001b\u0010\u0005\u001a\u00020\u00068BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\t\u0010\n\u001a\u0004\b\u0007\u0010\bR\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u000f\u001a\u0004\u0018\u00010\u0010X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082.¢\u0006\u0002\n\u0000R\u001b\u0010\u0013\u001a\u00020\u00148BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\u0017\u0010\n\u001a\u0004\b\u0015\u0010\u0016R\u001b\u0010\u0018\u001a\u00020\u00198BX\u0082\u0084\u0002¢\u0006\f\n\u0004\b\u001c\u0010\n\u001a\u0004\b\u001a\u0010\u001bR\u0014\u0010\u001d\u001a\b\u0012\u0004\u0012\u00020\u001f0\u001eX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u00020!X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\"¨\u0006Z"}, d2 = {"Lcom/weatherstartv/OnThe8sAutoMediaService;", "Landroidx/media/MediaBrowserServiceCompat;", "()V", "audioFocusRequest", "Landroid/media/AudioFocusRequest;", "audioManager", "Landroid/media/AudioManager;", "getAudioManager", "()Landroid/media/AudioManager;", "audioManager$delegate", "Lkotlin/Lazy;", "currentIndex", "", "lastCatalogRefreshMs", "", "mediaPlayer", "Landroid/media/MediaPlayer;", "mediaSession", "Landroid/support/v4/media/session/MediaSessionCompat;", "musicApiService", "Lcom/weatherstartv/MusicApiService;", "getMusicApiService", "()Lcom/weatherstartv/MusicApiService;", "musicApiService$delegate", "notificationManager", "Landroid/app/NotificationManager;", "getNotificationManager", "()Landroid/app/NotificationManager;", "notificationManager$delegate", "playlist", "", "Lcom/weatherstartv/OnThe8sAutoMediaService$Song;", "sessionCallback", "com/weatherstartv/OnThe8sAutoMediaService$sessionCallback$1", "Lcom/weatherstartv/OnThe8sAutoMediaService$sessionCallback$1;", "abandonAudioFocus", "", "buildDescription", "Landroid/support/v4/media/MediaDescriptionCompat;", "song", "buildNotification", "Landroid/app/Notification;", "isPlaying", "", "createNotificationChannel", "currentSong", "ensureCatalogLoaded", "forceRefresh", "onCreate", "onDestroy", "onGetRoot", "Landroidx/media/MediaBrowserServiceCompat$BrowserRoot;", "clientPackageName", "", "clientUid", "rootHints", "Landroid/os/Bundle;", "onLoadChildren", "parentId", "result", "Landroidx/media/MediaBrowserServiceCompat$Result;", "", "Landroid/support/v4/media/MediaBrowserCompat$MediaItem;", "onStartCommand", "intent", "Landroid/content/Intent;", "flags", "startId", "parseSongs", "catalogJson", "pausePlayback", "pendingIntentFlags", "playSongAt", "index", "playbackPosition", "refreshNotification", "releasePlayer", "requestAudioFocus", "stopPlayback", "releaseSession", "updateMetadata", "playbackDurationMs", "updatePlaybackError", "message", "updatePlaybackState", "state", "positionMs", "errorMessage", "Companion", "Song", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class OnThe8sAutoMediaService extends MediaBrowserServiceCompat {
    private static final long CATALOG_REFRESH_MS = 60000;
    private static final String CHANNEL_ID = "onthe8s_media_playback";
    private static final String DEFAULT_ARTIST = "FalconTechnix";
    private static final int NOTIFICATION_ID = 8120;
    private static final String ROOT_ID = "onthe8s_root";
    private AudioFocusRequest audioFocusRequest;
    private long lastCatalogRefreshMs;
    private MediaPlayer mediaPlayer;
    private MediaSessionCompat mediaSession;

    /* JADX INFO: renamed from: musicApiService$delegate, reason: from kotlin metadata */
    private final Lazy musicApiService = LazyKt.lazy(new Function0<MusicApiService>() { // from class: com.weatherstartv.OnThe8sAutoMediaService$musicApiService$2
        {
            super(0);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // kotlin.jvm.functions.Function0
        public final MusicApiService invoke() {
            return new MusicApiService(this.this$0);
        }
    });

    /* JADX INFO: renamed from: audioManager$delegate, reason: from kotlin metadata */
    private final Lazy audioManager = LazyKt.lazy(new Function0<AudioManager>() { // from class: com.weatherstartv.OnThe8sAutoMediaService$audioManager$2
        {
            super(0);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // kotlin.jvm.functions.Function0
        public final AudioManager invoke() {
            Object systemService = this.this$0.getSystemService("audio");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.media.AudioManager");
            return (AudioManager) systemService;
        }
    });

    /* JADX INFO: renamed from: notificationManager$delegate, reason: from kotlin metadata */
    private final Lazy notificationManager = LazyKt.lazy(new Function0<NotificationManager>() { // from class: com.weatherstartv.OnThe8sAutoMediaService$notificationManager$2
        {
            super(0);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // kotlin.jvm.functions.Function0
        public final NotificationManager invoke() {
            Object systemService = this.this$0.getSystemService("notification");
            Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.app.NotificationManager");
            return (NotificationManager) systemService;
        }
    });
    private List<Song> playlist = CollectionsKt.emptyList();
    private int currentIndex = -1;
    private final OnThe8sAutoMediaService$sessionCallback$1 sessionCallback = new OnThe8sAutoMediaService$sessionCallback$1(this);

    private final int pendingIntentFlags() {
        return Build.VERSION.SDK_INT >= 23 ? 201326592 : 134217728;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX INFO: compiled from: OnThe8sAutoMediaService.kt */
    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\t\n\u0002\b\u000f\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0082\b\u0018\u00002\u00020\u0001B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\b¢\u0006\u0002\u0010\tJ\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0015\u001a\u00020\bHÆ\u0003J;\u0010\u0016\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\bHÆ\u0001J\u0013\u0010\u0017\u001a\u00020\u00182\b\u0010\u0019\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001a\u001a\u00020\u001bHÖ\u0001J\t\u0010\u001c\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000bR\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000b¨\u0006\u001d"}, d2 = {"Lcom/weatherstartv/OnThe8sAutoMediaService$Song;", "", "id", "", "title", "artist", "album", "durationMs", "", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;J)V", "getAlbum", "()Ljava/lang/String;", "getArtist", "getDurationMs", "()J", "getId", "getTitle", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    static final /* data */ class Song {
        private final String album;
        private final String artist;
        private final long durationMs;
        private final String id;
        private final String title;

        public static /* synthetic */ Song copy$default(Song song, String str, String str2, String str3, String str4, long j, int i, Object obj) {
            if ((i & 1) != 0) {
                str = song.id;
            }
            if ((i & 2) != 0) {
                str2 = song.title;
            }
            String str5 = str2;
            if ((i & 4) != 0) {
                str3 = song.artist;
            }
            String str6 = str3;
            if ((i & 8) != 0) {
                str4 = song.album;
            }
            String str7 = str4;
            if ((i & 16) != 0) {
                j = song.durationMs;
            }
            return song.copy(str, str5, str6, str7, j);
        }

        /* JADX INFO: renamed from: component1, reason: from getter */
        public final String getId() {
            return this.id;
        }

        /* JADX INFO: renamed from: component2, reason: from getter */
        public final String getTitle() {
            return this.title;
        }

        /* JADX INFO: renamed from: component3, reason: from getter */
        public final String getArtist() {
            return this.artist;
        }

        /* JADX INFO: renamed from: component4, reason: from getter */
        public final String getAlbum() {
            return this.album;
        }

        /* JADX INFO: renamed from: component5, reason: from getter */
        public final long getDurationMs() {
            return this.durationMs;
        }

        public final Song copy(String id, String title, String artist, String album, long durationMs) {
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(title, "title");
            Intrinsics.checkNotNullParameter(artist, "artist");
            Intrinsics.checkNotNullParameter(album, "album");
            return new Song(id, title, artist, album, durationMs);
        }

        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof Song)) {
                return false;
            }
            Song song = (Song) other;
            return Intrinsics.areEqual(this.id, song.id) && Intrinsics.areEqual(this.title, song.title) && Intrinsics.areEqual(this.artist, song.artist) && Intrinsics.areEqual(this.album, song.album) && this.durationMs == song.durationMs;
        }

        public final String getAlbum() {
            return this.album;
        }

        public final String getArtist() {
            return this.artist;
        }

        public final long getDurationMs() {
            return this.durationMs;
        }

        public final String getId() {
            return this.id;
        }

        public final String getTitle() {
            return this.title;
        }

        public int hashCode() {
            return (((((((this.id.hashCode() * 31) + this.title.hashCode()) * 31) + this.artist.hashCode()) * 31) + this.album.hashCode()) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.durationMs);
        }

        public String toString() {
            return "Song(id=" + this.id + ", title=" + this.title + ", artist=" + this.artist + ", album=" + this.album + ", durationMs=" + this.durationMs + ')';
        }

        public Song(String id, String title, String artist, String album, long j) {
            Intrinsics.checkNotNullParameter(id, "id");
            Intrinsics.checkNotNullParameter(title, "title");
            Intrinsics.checkNotNullParameter(artist, "artist");
            Intrinsics.checkNotNullParameter(album, "album");
            this.id = id;
            this.title = title;
            this.artist = artist;
            this.album = album;
            this.durationMs = j;
        }
    }

    private final MusicApiService getMusicApiService() {
        return (MusicApiService) this.musicApiService.getValue();
    }

    private final AudioManager getAudioManager() {
        return (AudioManager) this.audioManager.getValue();
    }

    private final NotificationManager getNotificationManager() {
        return (NotificationManager) this.notificationManager.getValue();
    }

    @Override // androidx.media.MediaBrowserServiceCompat, android.app.Service
    public void onCreate() {
        super.onCreate();
        createNotificationChannel();
        OnThe8sAutoMediaService onThe8sAutoMediaService = this;
        MediaSessionCompat mediaSessionCompat = new MediaSessionCompat(onThe8sAutoMediaService, "OnThe8sAuto");
        mediaSessionCompat.setCallback(this.sessionCallback);
        mediaSessionCompat.setFlags(3);
        Intent intent = new Intent(onThe8sAutoMediaService, (Class<?>) MainActivity.class);
        intent.setFlags(603979776);
        Unit unit = Unit.INSTANCE;
        mediaSessionCompat.setSessionActivity(PendingIntent.getActivity(onThe8sAutoMediaService, 1, intent, pendingIntentFlags()));
        mediaSessionCompat.setActive(true);
        this.mediaSession = mediaSessionCompat;
        setSessionToken(mediaSessionCompat.getSessionToken());
        updatePlaybackState$default(this, 0, null, 0L, null, 14, null);
        new Thread(new Runnable() { // from class: com.weatherstartv.OnThe8sAutoMediaService$$ExternalSyntheticLambda13
            @Override // java.lang.Runnable
            public final void run() {
                OnThe8sAutoMediaService.onCreate$lambda$2(this.f$0);
            }
        }).start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onCreate$lambda$2(OnThe8sAutoMediaService this$0) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.ensureCatalogLoaded(true);
        this$0.notifyChildrenChanged(ROOT_ID);
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int flags, int startId) {
        MediaSessionCompat mediaSessionCompat = this.mediaSession;
        if (mediaSessionCompat == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaSession");
            mediaSessionCompat = null;
        }
        MediaButtonReceiver.handleIntent(mediaSessionCompat, intent);
        return 1;
    }

    @Override // androidx.media.MediaBrowserServiceCompat
    public MediaBrowserServiceCompat.BrowserRoot onGetRoot(String clientPackageName, int clientUid, Bundle rootHints) {
        Intrinsics.checkNotNullParameter(clientPackageName, "clientPackageName");
        return new MediaBrowserServiceCompat.BrowserRoot(ROOT_ID, null);
    }

    @Override // androidx.media.MediaBrowserServiceCompat
    public void onLoadChildren(String parentId, final MediaBrowserServiceCompat.Result<List<MediaBrowserCompat.MediaItem>> result) {
        Intrinsics.checkNotNullParameter(parentId, "parentId");
        Intrinsics.checkNotNullParameter(result, "result");
        if (!Intrinsics.areEqual(parentId, ROOT_ID)) {
            result.sendResult(new ArrayList());
        } else {
            result.detach();
            new Thread(new Runnable() { // from class: com.weatherstartv.OnThe8sAutoMediaService$$ExternalSyntheticLambda10
                @Override // java.lang.Runnable
                public final void run() {
                    OnThe8sAutoMediaService.onLoadChildren$lambda$4(this.f$0, result);
                }
            }).start();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onLoadChildren$lambda$4(OnThe8sAutoMediaService this$0, MediaBrowserServiceCompat.Result result) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(result, "$result");
        List<Song> listEnsureCatalogLoaded = this$0.ensureCatalogLoaded(true);
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listEnsureCatalogLoaded, 10));
        Iterator<T> it = listEnsureCatalogLoaded.iterator();
        while (it.hasNext()) {
            arrayList.add(new MediaBrowserCompat.MediaItem(this$0.buildDescription((Song) it.next()), 2));
        }
        result.sendResult(CollectionsKt.toMutableList((Collection) arrayList));
    }

    @Override // androidx.media.MediaBrowserServiceCompat, android.app.Service
    public void onDestroy() {
        stopPlayback(false);
        MediaSessionCompat mediaSessionCompat = this.mediaSession;
        if (mediaSessionCompat == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaSession");
            mediaSessionCompat = null;
        }
        mediaSessionCompat.release();
        super.onDestroy();
    }

    static /* synthetic */ List ensureCatalogLoaded$default(OnThe8sAutoMediaService onThe8sAutoMediaService, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        return onThe8sAutoMediaService.ensureCatalogLoaded(z);
    }

    private final synchronized List<Song> ensureCatalogLoaded(boolean forceRefresh) {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (!forceRefresh && (!this.playlist.isEmpty()) && jCurrentTimeMillis - this.lastCatalogRefreshMs < CATALOG_REFRESH_MS) {
            return this.playlist;
        }
        String strFetchCatalogSync = getMusicApiService().fetchCatalogSync();
        String str = strFetchCatalogSync;
        if (str != null && !StringsKt.isBlank(str)) {
            List<Song> songs = parseSongs(strFetchCatalogSync);
            this.playlist = songs;
            this.lastCatalogRefreshMs = jCurrentTimeMillis;
            if (this.currentIndex >= songs.size()) {
                this.currentIndex = this.playlist.isEmpty() ? -1 : 0;
            }
            return this.playlist;
        }
        return this.playlist;
    }

    private final List<Song> parseSongs(String catalogJson) {
        ArrayList arrayList = new ArrayList();
        JSONArray jSONArray = new JSONArray(catalogJson);
        int length = jSONArray.length();
        for (int i = 0; i < length; i++) {
            JSONObject jSONObjectOptJSONObject = jSONArray.optJSONObject(i);
            if (jSONObjectOptJSONObject != null) {
                String strOptString = jSONObjectOptJSONObject.optString("id");
                Intrinsics.checkNotNullExpressionValue(strOptString, "optString(...)");
                String string = StringsKt.trim((CharSequence) strOptString).toString();
                if (string.length() != 0) {
                    String strOptString2 = jSONObjectOptJSONObject.optString("title");
                    Intrinsics.checkNotNullExpressionValue(strOptString2, "optString(...)");
                    String string2 = StringsKt.trim((CharSequence) strOptString2).toString();
                    if (string2.length() == 0) {
                        String strOptString3 = jSONObjectOptJSONObject.optString("filename");
                        Intrinsics.checkNotNullExpressionValue(strOptString3, "optString(...)");
                        String strSubstringBeforeLast$default = StringsKt.substringBeforeLast$default(strOptString3, '.', (String) null, 2, (Object) null);
                        if (StringsKt.isBlank(strSubstringBeforeLast$default)) {
                            strSubstringBeforeLast$default = "Track " + (i + 1);
                        }
                        string2 = strSubstringBeforeLast$default;
                    }
                    String str = string2;
                    String strOptString4 = jSONObjectOptJSONObject.optString("artist");
                    Intrinsics.checkNotNullExpressionValue(strOptString4, "optString(...)");
                    String string3 = StringsKt.trim((CharSequence) strOptString4).toString();
                    if (string3.length() == 0) {
                        string3 = DEFAULT_ARTIST;
                    }
                    String str2 = string3;
                    String strOptString5 = jSONObjectOptJSONObject.optString("album");
                    Intrinsics.checkNotNullExpressionValue(strOptString5, "optString(...)");
                    String string4 = StringsKt.trim((CharSequence) strOptString5).toString();
                    if (string4.length() == 0) {
                        string4 = "On the 8's";
                    }
                    arrayList.add(new Song(string, str, str2, string4, jSONObjectOptJSONObject.optLong("duration_ms", -1L)));
                }
            }
        }
        return arrayList;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void playSongAt(int index) {
        List listEnsureCatalogLoaded$default = ensureCatalogLoaded$default(this, false, 1, null);
        if (index < 0 || index >= listEnsureCatalogLoaded$default.size()) {
            updatePlaybackError("Requested track is unavailable");
            return;
        }
        final Song song = (Song) listEnsureCatalogLoaded$default.get(index);
        if (!requestAudioFocus()) {
            updatePlaybackError("Audio focus unavailable");
            return;
        }
        File cachedSongFile = getMusicApiService().getCachedSongFile(song.getId());
        if (cachedSongFile == null || !cachedSongFile.exists()) {
            updatePlaybackError("Track cache download failed");
            return;
        }
        this.currentIndex = index;
        releasePlayer();
        MediaPlayer mediaPlayer = new MediaPlayer();
        this.mediaPlayer = mediaPlayer;
        try {
            mediaPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(2).build());
            mediaPlayer.setDataSource(cachedSongFile.getAbsolutePath());
            mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() { // from class: com.weatherstartv.OnThe8sAutoMediaService$$ExternalSyntheticLambda14
                @Override // android.media.MediaPlayer.OnPreparedListener
                public final void onPrepared(MediaPlayer mediaPlayer2) {
                    OnThe8sAutoMediaService.playSongAt$lambda$9(this.f$0, song, mediaPlayer2);
                }
            });
            mediaPlayer.setOnCompletionListener(new MediaPlayer.OnCompletionListener() { // from class: com.weatherstartv.OnThe8sAutoMediaService$$ExternalSyntheticLambda15
                @Override // android.media.MediaPlayer.OnCompletionListener
                public final void onCompletion(MediaPlayer mediaPlayer2) {
                    OnThe8sAutoMediaService.playSongAt$lambda$10(this.f$0, mediaPlayer2);
                }
            });
            mediaPlayer.setOnErrorListener(new MediaPlayer.OnErrorListener() { // from class: com.weatherstartv.OnThe8sAutoMediaService$$ExternalSyntheticLambda16
                @Override // android.media.MediaPlayer.OnErrorListener
                public final boolean onError(MediaPlayer mediaPlayer2, int i, int i2) {
                    return OnThe8sAutoMediaService.playSongAt$lambda$11(this.f$0, mediaPlayer2, i, i2);
                }
            });
            updatePlaybackState$default(this, 6, song, 0L, null, 8, null);
            refreshNotification(song, false);
            mediaPlayer.prepare();
        } catch (Exception e) {
            updatePlaybackError("Playback failed: " + e.getMessage());
            releasePlayer();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void playSongAt$lambda$9(OnThe8sAutoMediaService this$0, Song song, MediaPlayer mediaPlayer) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        Intrinsics.checkNotNullParameter(song, "$song");
        MediaSessionCompat mediaSessionCompat = this$0.mediaSession;
        if (mediaSessionCompat == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaSession");
            mediaSessionCompat = null;
        }
        mediaSessionCompat.setActive(true);
        this$0.updateMetadata(song, mediaPlayer.getDuration());
        mediaPlayer.start();
        updatePlaybackState$default(this$0, 3, song, 0L, null, 8, null);
        this$0.refreshNotification(song, true);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void playSongAt$lambda$10(OnThe8sAutoMediaService this$0, MediaPlayer mediaPlayer) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.sessionCallback.onSkipToNext();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final boolean playSongAt$lambda$11(OnThe8sAutoMediaService this$0, MediaPlayer mediaPlayer, int i, int i2) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        this$0.updatePlaybackError("Playback failed");
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final synchronized void pausePlayback() {
        MediaPlayer mediaPlayer = this.mediaPlayer;
        if (mediaPlayer == null) {
            return;
        }
        if (mediaPlayer.isPlaying()) {
            try {
                mediaPlayer.pause();
            } catch (Exception unused) {
            }
            Song songCurrentSong = currentSong();
            if (songCurrentSong == null) {
                return;
            }
            updatePlaybackState$default(this, 2, songCurrentSong, mediaPlayer.getCurrentPosition(), null, 8, null);
            refreshNotification(songCurrentSong, false);
        }
    }

    static /* synthetic */ void stopPlayback$default(OnThe8sAutoMediaService onThe8sAutoMediaService, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = true;
        }
        onThe8sAutoMediaService.stopPlayback(z);
    }

    private final synchronized void stopPlayback(boolean releaseSession) {
        releasePlayer();
        abandonAudioFocus();
        getNotificationManager().cancel(NOTIFICATION_ID);
        stopForeground(true);
        updatePlaybackState$default(this, 1, null, 0L, null, 14, null);
        if (releaseSession) {
            MediaSessionCompat mediaSessionCompat = this.mediaSession;
            if (mediaSessionCompat == null) {
                Intrinsics.throwUninitializedPropertyAccessException("mediaSession");
                mediaSessionCompat = null;
            }
            mediaSessionCompat.setActive(false);
        }
    }

    private final synchronized void releasePlayer() {
        try {
            MediaPlayer mediaPlayer = this.mediaPlayer;
            if (mediaPlayer != null) {
                mediaPlayer.setOnCompletionListener(null);
            }
            MediaPlayer mediaPlayer2 = this.mediaPlayer;
            if (mediaPlayer2 != null) {
                mediaPlayer2.setOnPreparedListener(null);
            }
            MediaPlayer mediaPlayer3 = this.mediaPlayer;
            if (mediaPlayer3 != null) {
                mediaPlayer3.setOnErrorListener(null);
            }
            MediaPlayer mediaPlayer4 = this.mediaPlayer;
            if (mediaPlayer4 != null) {
                mediaPlayer4.stop();
            }
        } catch (Exception unused) {
        }
        try {
            MediaPlayer mediaPlayer5 = this.mediaPlayer;
            if (mediaPlayer5 != null) {
                mediaPlayer5.release();
            }
        } catch (Exception unused2) {
        }
        this.mediaPlayer = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final Song currentSong() {
        return (Song) CollectionsKt.getOrNull(this.playlist, this.currentIndex);
    }

    private final MediaDescriptionCompat buildDescription(Song song) {
        MediaDescriptionCompat mediaDescriptionCompatBuild = new MediaDescriptionCompat.Builder().setMediaId(song.getId()).setTitle(song.getTitle()).setSubtitle(song.getArtist()).setDescription(song.getAlbum()).build();
        Intrinsics.checkNotNullExpressionValue(mediaDescriptionCompatBuild, "build(...)");
        return mediaDescriptionCompatBuild;
    }

    private final void updateMetadata(Song song, long playbackDurationMs) {
        MediaMetadataCompat.Builder builderPutString = new MediaMetadataCompat.Builder().putString(MediaMetadataCompat.METADATA_KEY_MEDIA_ID, song.getId()).putString(MediaMetadataCompat.METADATA_KEY_TITLE, song.getTitle()).putString(MediaMetadataCompat.METADATA_KEY_ARTIST, song.getArtist()).putString(MediaMetadataCompat.METADATA_KEY_ALBUM, song.getAlbum());
        if (playbackDurationMs <= 0) {
            playbackDurationMs = song.getDurationMs();
        }
        MediaMetadataCompat mediaMetadataCompatBuild = builderPutString.putLong(MediaMetadataCompat.METADATA_KEY_DURATION, playbackDurationMs).build();
        MediaSessionCompat mediaSessionCompat = this.mediaSession;
        if (mediaSessionCompat == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaSession");
            mediaSessionCompat = null;
        }
        mediaSessionCompat.setMetadata(mediaMetadataCompatBuild);
    }

    static /* synthetic */ void updatePlaybackState$default(OnThe8sAutoMediaService onThe8sAutoMediaService, int i, Song song, long j, String str, int i2, Object obj) {
        if ((i2 & 2) != 0) {
            song = onThe8sAutoMediaService.currentSong();
        }
        Song song2 = song;
        if ((i2 & 4) != 0) {
            j = onThe8sAutoMediaService.playbackPosition();
        }
        long j2 = j;
        if ((i2 & 8) != 0) {
            str = null;
        }
        onThe8sAutoMediaService.updatePlaybackState(i, song2, j2, str);
    }

    private final void updatePlaybackState(int state, Song song, long positionMs, String errorMessage) {
        PlaybackStateCompat.Builder state2 = new PlaybackStateCompat.Builder().setActions(3383L).setState(state, RangesKt.coerceAtLeast(positionMs, 0L), state == 3 ? 1.0f : 0.0f);
        String str = errorMessage;
        if (str != null && !StringsKt.isBlank(str)) {
            state2.setErrorMessage(str);
        }
        if (song != null) {
            state2.setActiveQueueItemId(this.currentIndex);
        }
        MediaSessionCompat mediaSessionCompat = this.mediaSession;
        if (mediaSessionCompat == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaSession");
            mediaSessionCompat = null;
        }
        mediaSessionCompat.setPlaybackState(state2.build());
    }

    private final long playbackPosition() {
        try {
            MediaPlayer mediaPlayer = this.mediaPlayer;
            if (mediaPlayer != null) {
                return mediaPlayer.getCurrentPosition();
            }
            return 0L;
        } catch (Exception unused) {
            return 0L;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void updatePlaybackError(String message) {
        stopForeground(false);
        updatePlaybackState$default(this, 7, null, 0L, message, 6, null);
        Song songCurrentSong = currentSong();
        if (songCurrentSong != null) {
            refreshNotification(songCurrentSong, false);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void refreshNotification(Song song, boolean isPlaying) {
        Notification notificationBuildNotification = buildNotification(song, isPlaying);
        if (isPlaying) {
            startForeground(NOTIFICATION_ID, notificationBuildNotification);
        } else {
            stopForeground(false);
            getNotificationManager().notify(NOTIFICATION_ID, notificationBuildNotification);
        }
    }

    private final Notification buildNotification(Song song, boolean isPlaying) {
        OnThe8sAutoMediaService onThe8sAutoMediaService = this;
        Intent intent = new Intent(onThe8sAutoMediaService, (Class<?>) MainActivity.class);
        intent.setFlags(603979776);
        Unit unit = Unit.INSTANCE;
        NotificationCompat.Builder builderAddAction = new NotificationCompat.Builder(onThe8sAutoMediaService, CHANNEL_ID).setSmallIcon(R.mipmap.ic_launcher).setContentTitle(song.getTitle()).setContentText(song.getArtist()).setSubText(song.getAlbum()).setContentIntent(PendingIntent.getActivity(onThe8sAutoMediaService, 1, intent, pendingIntentFlags())).setDeleteIntent(MediaButtonReceiver.buildMediaButtonPendingIntent(onThe8sAutoMediaService, 1L)).setOnlyAlertOnce(true).setVisibility(1).setShowWhen(false).setOngoing(isPlaying).addAction(new NotificationCompat.Action(android.R.drawable.ic_media_previous, "Previous", MediaButtonReceiver.buildMediaButtonPendingIntent(onThe8sAutoMediaService, 16L))).addAction(new NotificationCompat.Action(isPlaying ? android.R.drawable.ic_media_pause : android.R.drawable.ic_media_play, isPlaying ? "Pause" : "Play", MediaButtonReceiver.buildMediaButtonPendingIntent(onThe8sAutoMediaService, isPlaying ? 2L : 4L))).addAction(new NotificationCompat.Action(android.R.drawable.ic_media_next, "Next", MediaButtonReceiver.buildMediaButtonPendingIntent(onThe8sAutoMediaService, 32L)));
        androidx.media.app.NotificationCompat.MediaStyle mediaStyle = new androidx.media.app.NotificationCompat.MediaStyle();
        MediaSessionCompat mediaSessionCompat = this.mediaSession;
        if (mediaSessionCompat == null) {
            Intrinsics.throwUninitializedPropertyAccessException("mediaSession");
            mediaSessionCompat = null;
        }
        Notification notificationBuild = builderAddAction.setStyle(mediaStyle.setMediaSession(mediaSessionCompat.getSessionToken()).setShowActionsInCompactView(0, 1, 2)).build();
        Intrinsics.checkNotNullExpressionValue(notificationBuild, "build(...)");
        return notificationBuild;
    }

    private final void createNotificationChannel() {
        if (Build.VERSION.SDK_INT < 26) {
            return;
        }
        SecurePrefs$$ExternalSyntheticApiModelOutline0.m();
        NotificationChannel notificationChannelM = SecurePrefs$$ExternalSyntheticApiModelOutline0.m(CHANNEL_ID, "On the 8's Playback", 2);
        notificationChannelM.setDescription("Android Auto and media playback controls");
        getNotificationManager().createNotificationChannel(notificationChannelM);
    }

    private final boolean requestAudioFocus() {
        if (Build.VERSION.SDK_INT >= 26) {
            AudioFocusRequest audioFocusRequestBuild = SecurePrefs$$ExternalSyntheticApiModelOutline0.m(1).setAudioAttributes(new AudioAttributes.Builder().setUsage(1).setContentType(2).build()).setOnAudioFocusChangeListener(new AudioManager.OnAudioFocusChangeListener() { // from class: com.weatherstartv.OnThe8sAutoMediaService$$ExternalSyntheticLambda11
                @Override // android.media.AudioManager.OnAudioFocusChangeListener
                public final void onAudioFocusChange(int i) {
                    OnThe8sAutoMediaService.requestAudioFocus$lambda$16(this.f$0, i);
                }
            }).build();
            this.audioFocusRequest = audioFocusRequestBuild;
            if (getAudioManager().requestAudioFocus(audioFocusRequestBuild) != 1) {
                return false;
            }
        } else if (getAudioManager().requestAudioFocus(new AudioManager.OnAudioFocusChangeListener() { // from class: com.weatherstartv.OnThe8sAutoMediaService$$ExternalSyntheticLambda12
            @Override // android.media.AudioManager.OnAudioFocusChangeListener
            public final void onAudioFocusChange(int i) {
                OnThe8sAutoMediaService.requestAudioFocus$lambda$17(this.f$0, i);
            }
        }, 3, 1) != 1) {
            return false;
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void requestAudioFocus$lambda$16(OnThe8sAutoMediaService this$0, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (i == -2) {
            this$0.pausePlayback();
        } else {
            if (i != -1) {
                return;
            }
            stopPlayback$default(this$0, false, 1, null);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void requestAudioFocus$lambda$17(OnThe8sAutoMediaService this$0, int i) {
        Intrinsics.checkNotNullParameter(this$0, "this$0");
        if (i == -2) {
            this$0.pausePlayback();
        } else {
            if (i != -1) {
                return;
            }
            stopPlayback$default(this$0, false, 1, null);
        }
    }

    private final void abandonAudioFocus() {
        if (Build.VERSION.SDK_INT < 26) {
            getAudioManager().abandonAudioFocus(null);
            return;
        }
        AudioFocusRequest audioFocusRequest = this.audioFocusRequest;
        if (audioFocusRequest != null) {
            getAudioManager().abandonAudioFocusRequest(audioFocusRequest);
        }
        this.audioFocusRequest = null;
    }
}
