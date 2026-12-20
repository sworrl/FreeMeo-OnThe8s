package com.weatherstartv;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.Metadata;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.FilesKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: SoundEffectManager.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000{\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0002\b\b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0005\n\u0002\u0010\t\n\u0002\b\u000b\n\u0002\u0010\u000b\n\u0002\b\u0002*\u0001\u0013\bÆ\u0002\u0018\u00002\u00020\u0001:\u0001<B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J\u001a\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\b\u0010\u0019\u001a\u0004\u0018\u00010\u001aH\u0002J\u0014\u0010\u001b\u001a\b\u0012\u0004\u0012\u00020\u00040\u001c2\u0006\u0010\u001d\u001a\u00020\rJ*\u0010\u001e\u001a\u0004\u0018\u00010\u001f2\u0006\u0010\u001d\u001a\u00020\r2\u0006\u0010 \u001a\u00020\u00042\u0006\u0010!\u001a\u00020\"2\u0006\u0010#\u001a\u00020$H\u0002J(\u0010%\u001a\u00020\u00162\u0006\u0010\u001d\u001a\u00020\r2\u0006\u0010&\u001a\u00020'2\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020$H\u0002J\u000e\u0010+\u001a\u00020'2\u0006\u0010,\u001a\u00020\rJ\u000e\u0010-\u001a\u00020\u00162\u0006\u0010,\u001a\u00020\rJ\b\u0010.\u001a\u00020/H\u0002J\b\u00100\u001a\u00020\u0016H\u0002J\u0018\u00101\u001a\u00020\u00162\u0006\u0010 \u001a\u00020\u00042\b\b\u0002\u0010#\u001a\u00020$J \u00102\u001a\u00020\u00162\u0006\u0010\u001d\u001a\u00020\r2\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020$H\u0002J \u00103\u001a\u00020\u00162\u0006\u0010\u001d\u001a\u00020\r2\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020$H\u0002J \u00104\u001a\u00020\u00162\u0006\u0010\u001d\u001a\u00020\r2\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020$H\u0002J \u00105\u001a\u00020\u00162\u0006\u0010\u001d\u001a\u00020\r2\u0006\u0010 \u001a\u00020\u00042\u0006\u0010#\u001a\u00020$H\u0002J\u0018\u00106\u001a\u00020\u00162\u0006\u0010\u001d\u001a\u00020\r2\u0006\u0010*\u001a\u00020$H\u0002J\b\u00107\u001a\u00020\u0016H\u0002J\u0016\u00108\u001a\u00020\u00162\u0006\u0010,\u001a\u00020\r2\u0006\u0010&\u001a\u00020'J\u0006\u00109\u001a\u00020\u0016J\u0018\u0010:\u001a\u00020;2\u0006\u0010\u001d\u001a\u00020\r2\u0006\u0010 \u001a\u00020\u0004H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0004X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u0010\u0010\f\u001a\u0004\u0018\u00010\rX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0012\u001a\u00020\u0013X\u0082\u0004¢\u0006\u0004\n\u0002\u0010\u0014¨\u0006="}, d2 = {"Lcom/weatherstartv/SoundEffectManager;", "", "()V", "KEY_CHIMES_ENABLED", "", "KEY_CHIMES_END_H", "KEY_CHIMES_MODE", "KEY_CHIMES_RANDOMIZE", "KEY_CHIMES_START_H", "KEY_CHIMES_VOLUME", "PREFS", "TAG", "appContext", "Landroid/content/Context;", "chimeRunnable", "Ljava/lang/Runnable;", "handler", "Landroid/os/Handler;", "timeChangeReceiver", "com/weatherstartv/SoundEffectManager$timeChangeReceiver$1", "Lcom/weatherstartv/SoundEffectManager$timeChangeReceiver$1;", "abandonFocus", "", "am", "Landroid/media/AudioManager;", "req", "Landroid/media/AudioFocusRequest;", "availableSounds", "", "ctx", "buildPlayer", "Landroid/media/MediaPlayer;", "name", "attrs", "Landroid/media/AudioAttributes;", "volume", "", "dispatchChime", "mode", "Lcom/weatherstartv/SoundEffectManager$ChimeMode;", "hour", "", "vol", "getMode", "context", "init", "nextTopOfHourMillis", "", "onChimeAlarm", "play", "playCuckoo", "playGrandfather", "playShipBell", "playSync", "playWatch", "scheduleNextChime", "setMode", "shutdown", "soundExists", "", "ChimeMode", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class SoundEffectManager {
    public static final String KEY_CHIMES_ENABLED = "chimes_enabled";
    public static final String KEY_CHIMES_END_H = "chimes_end_hour";
    public static final String KEY_CHIMES_MODE = "chimes_mode";
    public static final String KEY_CHIMES_RANDOMIZE = "chimes_randomize";
    public static final String KEY_CHIMES_START_H = "chimes_start_hour";
    public static final String KEY_CHIMES_VOLUME = "chimes_volume";
    public static final String PREFS = "onthe8s_settings";
    private static final String TAG = "SoundEffectManager";
    private static Context appContext;
    public static final SoundEffectManager INSTANCE = new SoundEffectManager();
    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static final Runnable chimeRunnable = new Runnable() { // from class: com.weatherstartv.SoundEffectManager$$ExternalSyntheticLambda4
        @Override // java.lang.Runnable
        public final void run() {
            SoundEffectManager.chimeRunnable$lambda$0();
        }
    };
    private static final SoundEffectManager$timeChangeReceiver$1 timeChangeReceiver = new BroadcastReceiver() { // from class: com.weatherstartv.SoundEffectManager$timeChangeReceiver$1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(intent, "intent");
            Log.d("SoundEffectManager", "Clock changed (" + intent.getAction() + ") — rescheduling chimes");
            SoundEffectManager.INSTANCE.scheduleNextChime();
        }
    };

    /* JADX INFO: compiled from: SoundEffectManager.kt */
    @Metadata(d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\t\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005j\u0002\b\u0006j\u0002\b\u0007j\u0002\b\bj\u0002\b\t¨\u0006\n"}, d2 = {"Lcom/weatherstartv/SoundEffectManager$ChimeMode;", "", "(Ljava/lang/String;I)V", "GRANDFATHER", "WATCH", "CUCKOO", "WESTMINSTER", "SHIP_BELL", "CUSTOM", "OFF", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
    public enum ChimeMode {
        GRANDFATHER,
        WATCH,
        CUCKOO,
        WESTMINSTER,
        SHIP_BELL,
        CUSTOM,
        OFF;

        private static final /* synthetic */ EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

        public static EnumEntries<ChimeMode> getEntries() {
            return $ENTRIES;
        }
    }

    /* JADX INFO: compiled from: SoundEffectManager.kt */
    @Metadata(k = 3, mv = {1, 9, 0}, xi = 48)
    public /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[ChimeMode.values().length];
            try {
                iArr[ChimeMode.GRANDFATHER.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[ChimeMode.WATCH.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[ChimeMode.CUCKOO.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                iArr[ChimeMode.WESTMINSTER.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                iArr[ChimeMode.SHIP_BELL.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                iArr[ChimeMode.CUSTOM.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                iArr[ChimeMode.OFF.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    private SoundEffectManager() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void chimeRunnable$lambda$0() {
        INSTANCE.onChimeAlarm();
    }

    public final void init(Context context) {
        Intrinsics.checkNotNullParameter(context, "context");
        appContext = context.getApplicationContext();
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.TIME_SET");
        intentFilter.addAction("android.intent.action.TIMEZONE_CHANGED");
        context.getApplicationContext().registerReceiver(timeChangeReceiver, intentFilter);
        scheduleNextChime();
    }

    public final void shutdown() {
        Unit unit;
        handler.removeCallbacks(chimeRunnable);
        try {
            Result.Companion companion = Result.INSTANCE;
            SoundEffectManager soundEffectManager = this;
            Context context = appContext;
            if (context != null) {
                context.unregisterReceiver(timeChangeReceiver);
                unit = Unit.INSTANCE;
            } else {
                unit = null;
            }
            Result.m408constructorimpl(unit);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        appContext = null;
    }

    public static /* synthetic */ void play$default(SoundEffectManager soundEffectManager, String str, float f, int i, Object obj) {
        if ((i & 2) != 0) {
            f = 1.0f;
        }
        soundEffectManager.play(str, f);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void play$lambda$3(Context ctx, String name, float f) {
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intrinsics.checkNotNullParameter(name, "$name");
        INSTANCE.playSync(ctx, name, f);
    }

    public final void play(final String name, final float volume) {
        Intrinsics.checkNotNullParameter(name, "name");
        final Context context = appContext;
        if (context == null) {
            return;
        }
        new Thread(new Runnable() { // from class: com.weatherstartv.SoundEffectManager$$ExternalSyntheticLambda2
            @Override // java.lang.Runnable
            public final void run() {
                SoundEffectManager.play$lambda$3(context, name, volume);
            }
        }).start();
    }

    public final ChimeMode getMode(Context context) {
        Object objM408constructorimpl;
        Intrinsics.checkNotNullParameter(context, "context");
        String string = context.getSharedPreferences(PREFS, 0).getString(KEY_CHIMES_MODE, "GRANDFATHER");
        try {
            Result.Companion companion = Result.INSTANCE;
            SoundEffectManager soundEffectManager = this;
            Intrinsics.checkNotNull(string);
            objM408constructorimpl = Result.m408constructorimpl(ChimeMode.valueOf(string));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.INSTANCE;
            objM408constructorimpl = Result.m408constructorimpl(ResultKt.createFailure(th));
        }
        ChimeMode chimeMode = ChimeMode.GRANDFATHER;
        if (Result.m414isFailureimpl(objM408constructorimpl)) {
            objM408constructorimpl = chimeMode;
        }
        return (ChimeMode) objM408constructorimpl;
    }

    public final void setMode(Context context, ChimeMode mode) {
        Intrinsics.checkNotNullParameter(context, "context");
        Intrinsics.checkNotNullParameter(mode, "mode");
        context.getSharedPreferences(PREFS, 0).edit().putString(KEY_CHIMES_MODE, mode.name()).apply();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public final void scheduleNextChime() {
        Handler handler2 = handler;
        Runnable runnable = chimeRunnable;
        handler2.removeCallbacks(runnable);
        long jNextTopOfHourMillis = nextTopOfHourMillis() - System.currentTimeMillis();
        handler2.postDelayed(runnable, jNextTopOfHourMillis);
        Log.d(TAG, "Next chime in " + (jNextTopOfHourMillis / ((long) 1000)) + 's');
    }

    private final void onChimeAlarm() {
        final Context context = appContext;
        if (context == null) {
            return;
        }
        SharedPreferences sharedPreferences = context.getSharedPreferences(PREFS, 0);
        int i = sharedPreferences.getInt(KEY_CHIMES_START_H, 8);
        int i2 = sharedPreferences.getInt(KEY_CHIMES_END_H, 22);
        final float f = sharedPreferences.getFloat(KEY_CHIMES_VOLUME, 0.85f);
        final int i3 = Calendar.getInstance().get(11);
        final ChimeMode mode = getMode(context);
        if (sharedPreferences.getBoolean(KEY_CHIMES_ENABLED, true) && mode != ChimeMode.OFF && i <= i3 && i3 < i2) {
            new Thread(new Runnable() { // from class: com.weatherstartv.SoundEffectManager$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() throws InterruptedException {
                    SoundEffectManager.onChimeAlarm$lambda$5(context, mode, i3, f);
                }
            }).start();
        }
        scheduleNextChime();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static final void onChimeAlarm$lambda$5(Context ctx, ChimeMode mode, int i, float f) throws InterruptedException {
        Intrinsics.checkNotNullParameter(ctx, "$ctx");
        Intrinsics.checkNotNullParameter(mode, "$mode");
        INSTANCE.dispatchChime(ctx, mode, i, f);
    }

    private final void dispatchChime(Context ctx, ChimeMode mode, int hour, float vol) throws InterruptedException {
        if (ctx.getSharedPreferences(PREFS, 0).getBoolean(KEY_CHIMES_RANDOMIZE, false)) {
            String str = (String) CollectionsKt.randomOrNull(availableSounds(ctx), Random.INSTANCE);
            if (str == null) {
                Log.w(TAG, "Randomizer on but no sounds found");
            }
            Log.d(TAG, "Randomizer picked: " + str);
            playSync(ctx, str, vol);
            return;
        }
        switch (WhenMappings.$EnumSwitchMapping$0[mode.ordinal()]) {
            case 1:
                playGrandfather(ctx, hour, vol);
                break;
            case 2:
                playWatch(ctx, vol);
                break;
            case 3:
                playCuckoo(ctx, hour, vol);
                break;
            case 4:
                playSync(ctx, "chime_westminster", vol);
                break;
            case 5:
                playShipBell(ctx, hour, vol);
                break;
            case 6:
                playSync(ctx, "chime_custom", vol);
                break;
        }
    }

    public final List<String> availableSounds(Context ctx) {
        File[] fileArrListFiles;
        Intrinsics.checkNotNullParameter(ctx, "ctx");
        Set of = SetsKt.setOf((Object[]) new String[]{"mp3", "wav", "ogg", "m4a"});
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        File file = new File(ctx.getExternalFilesDir(null), "sounds");
        if (file.exists() && (fileArrListFiles = file.listFiles()) != null) {
            ArrayList<File> arrayList = new ArrayList();
            for (File file2 : fileArrListFiles) {
                Intrinsics.checkNotNull(file2);
                String lowerCase = FilesKt.getExtension(file2).toLowerCase(Locale.ROOT);
                Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
                if (of.contains(lowerCase)) {
                    arrayList.add(file2);
                }
            }
            for (File file3 : arrayList) {
                Intrinsics.checkNotNull(file3);
                linkedHashSet.add(FilesKt.getNameWithoutExtension(file3));
            }
        }
        try {
            String[] list = ctx.getAssets().list("sounds");
            if (list != null) {
                ArrayList<String> arrayList2 = new ArrayList();
                for (String str : list) {
                    Intrinsics.checkNotNull(str);
                    String lowerCase2 = StringsKt.substringAfterLast$default(str, '.', (String) null, 2, (Object) null).toLowerCase(Locale.ROOT);
                    Intrinsics.checkNotNullExpressionValue(lowerCase2, "toLowerCase(...)");
                    if (of.contains(lowerCase2)) {
                        arrayList2.add(str);
                    }
                }
                for (String str2 : arrayList2) {
                    Intrinsics.checkNotNull(str2);
                    linkedHashSet.add(StringsKt.substringBeforeLast$default(str2, '.', (String) null, 2, (Object) null));
                }
            }
        } catch (Exception unused) {
        }
        return CollectionsKt.toList(linkedHashSet);
    }

    private final void playGrandfather(Context ctx, int hour, float vol) throws InterruptedException {
        int i = hour % 12;
        int i2 = i != 0 ? i : 12;
        String str = "chime_" + i2;
        if (soundExists(ctx, str)) {
            playSync(ctx, str, vol);
            return;
        }
        for (int i3 = 0; i3 < i2; i3++) {
            if (i3 > 0) {
                Thread.sleep(900L);
            }
            INSTANCE.playSync(ctx, "chime_single", vol);
        }
    }

    private final void playWatch(Context ctx, float vol) throws InterruptedException {
        playSync(ctx, "chime_beep", vol);
        Thread.sleep(180L);
        playSync(ctx, "chime_beep", vol);
    }

    private final void playCuckoo(Context ctx, int hour, float vol) throws InterruptedException {
        int i = hour % 12;
        int i2 = i != 0 ? i : 12;
        for (int i3 = 0; i3 < i2; i3++) {
            if (i3 > 0) {
                Thread.sleep(600L);
            }
            INSTANCE.playSync(ctx, "chime_cuckoo", vol);
        }
    }

    private final void playShipBell(Context ctx, int hour, float vol) throws InterruptedException {
        int i = 4;
        int i2 = hour % 4;
        if (i2 == 0) {
            i = 8;
        } else if (i2 == 1) {
            i = 2;
        } else if (i2 != 2) {
            i = 6;
        }
        int i3 = i / 2;
        boolean z = i % 2 == 1;
        for (int i4 = 0; i4 < i3; i4++) {
            if (i4 > 0) {
                Thread.sleep(700L);
            }
            SoundEffectManager soundEffectManager = INSTANCE;
            soundEffectManager.playSync(ctx, "chime_bell", vol);
            Thread.sleep(180L);
            soundEffectManager.playSync(ctx, "chime_bell", vol);
        }
        if (z) {
            Thread.sleep(700L);
            playSync(ctx, "chime_bell", vol);
        }
    }

    private final void playSync(Context ctx, String name, float volume) {
        AudioFocusRequest audioFocusRequestBuild;
        Object systemService = ctx.getSystemService("audio");
        Intrinsics.checkNotNull(systemService, "null cannot be cast to non-null type android.media.AudioManager");
        AudioManager audioManager = (AudioManager) systemService;
        AudioAttributes audioAttributesBuild = new AudioAttributes.Builder().setUsage(5).setContentType(4).build();
        if (Build.VERSION.SDK_INT >= 26) {
            audioFocusRequestBuild = SecurePrefs$$ExternalSyntheticApiModelOutline0.m(3).setAudioAttributes(audioAttributesBuild).setWillPauseWhenDucked(false).build();
            audioManager.requestAudioFocus(audioFocusRequestBuild);
        } else {
            audioManager.requestAudioFocus(null, 5, 3);
            audioFocusRequestBuild = null;
        }
        try {
            try {
                Intrinsics.checkNotNull(audioAttributesBuild);
                MediaPlayer mediaPlayerBuildPlayer = buildPlayer(ctx, name, audioAttributesBuild, volume);
                if (mediaPlayerBuildPlayer == null) {
                    SoundEffectManager soundEffectManager = this;
                    Log.w(TAG, "Sound not found: " + name);
                    abandonFocus(audioManager, audioFocusRequestBuild);
                    abandonFocus(audioManager, audioFocusRequestBuild);
                    return;
                }
                mediaPlayerBuildPlayer.start();
                while (mediaPlayerBuildPlayer.isPlaying()) {
                    Thread.sleep(50L);
                }
                mediaPlayerBuildPlayer.release();
                abandonFocus(audioManager, audioFocusRequestBuild);
            } catch (Exception e) {
                Log.e(TAG, "Playback error [" + name + "]: " + e);
                abandonFocus(audioManager, SecurePrefs$$ExternalSyntheticApiModelOutline0.m(audioFocusRequestBuild));
            }
        } catch (Throwable th) {
            abandonFocus(audioManager, SecurePrefs$$ExternalSyntheticApiModelOutline0.m(audioFocusRequestBuild));
            throw th;
        }
    }

    private final void abandonFocus(AudioManager am, AudioFocusRequest req) {
        if (Build.VERSION.SDK_INT < 26) {
            am.abandonAudioFocus(null);
        } else if (req != null) {
            am.abandonAudioFocusRequest(req);
        }
    }

    private final MediaPlayer buildPlayer(Context ctx, String name, AudioAttributes attrs, float volume) throws IOException {
        float fCoerceIn = RangesKt.coerceIn(volume, 0.0f, 1.0f);
        File file = new File(ctx.getExternalFilesDir(null), "sounds");
        Iterator it = CollectionsKt.listOf((Object[]) new String[]{"mp3", "wav", "ogg", "m4a"}).iterator();
        while (it.hasNext()) {
            File file2 = new File(file, name + '.' + ((String) it.next()));
            if (file2.exists()) {
                MediaPlayer mediaPlayer = new MediaPlayer();
                mediaPlayer.setAudioAttributes(attrs);
                mediaPlayer.setDataSource(file2.getAbsolutePath());
                mediaPlayer.setVolume(fCoerceIn, fCoerceIn);
                mediaPlayer.prepare();
                return mediaPlayer;
            }
        }
        for (String str : CollectionsKt.listOf((Object[]) new String[]{"mp3", "wav", "ogg", "m4a"})) {
            try {
                AssetFileDescriptor assetFileDescriptorOpenFd = ctx.getAssets().openFd("sounds/" + name + '.' + str);
                Intrinsics.checkNotNullExpressionValue(assetFileDescriptorOpenFd, "openFd(...)");
                MediaPlayer mediaPlayer2 = new MediaPlayer();
                mediaPlayer2.setAudioAttributes(attrs);
                mediaPlayer2.setDataSource(assetFileDescriptorOpenFd.getFileDescriptor(), assetFileDescriptorOpenFd.getStartOffset(), assetFileDescriptorOpenFd.getLength());
                mediaPlayer2.setVolume(fCoerceIn, fCoerceIn);
                mediaPlayer2.prepare();
                assetFileDescriptorOpenFd.close();
                return mediaPlayer2;
            } catch (Exception unused) {
            }
        }
        return null;
    }

    private final boolean soundExists(Context ctx, String name) {
        File file = new File(ctx.getExternalFilesDir(null), "sounds");
        for (String str : CollectionsKt.listOf((Object[]) new String[]{"mp3", "wav", "ogg", "m4a"})) {
            if (new File(file, name + '.' + str).exists()) {
                return true;
            }
            try {
                ctx.getAssets().openFd("sounds/" + name + '.' + str).close();
                return true;
            } catch (Exception unused) {
            }
        }
        return false;
    }

    private final long nextTopOfHourMillis() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(11, 1);
        calendar.set(12, 0);
        calendar.set(13, 0);
        calendar.set(14, 0);
        return calendar.getTimeInMillis();
    }
}
