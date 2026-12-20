package com.weatherstartv;

import java.util.Locale;
import kotlin.Metadata;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;

/* JADX INFO: compiled from: AtmosphericOpticsSuite.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000H\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J.\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\b2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\bJ&\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u000b2\u0006\u0010\u0010\u001a\u00020\u000b2\u0006\u0010\u0011\u001a\u00020\u000b2\u0006\u0010\u0012\u001a\u00020\u000bJ\u0016\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0012\u001a\u00020\u000b2\u0006\u0010\u0015\u001a\u00020\u0016J\u0016\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0019\u001a\u00020\u001a¨\u0006\u001b"}, d2 = {"Lcom/weatherstartv/AtmosphericOpticsSuite;", "", "()V", "computeOptics", "Lcom/weatherstartv/AtmosphericOpticsData;", "celestial", "Lcom/weatherstartv/CelestialData;", "cloudCoverHigh", "", "cloudCoverLow", "precipMm", "", "aqi", "computeStormglass", "Lcom/weatherstartv/StormglassData;", "tempF", "pressureHpa", "humidityPct", "windMph", "getICSFlag", "Lcom/weatherstartv/ICSFlagData;", "condition", "", "getSemaphoreAspect", "Lcom/weatherstartv/SemaphoreData;", "isDay", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class AtmosphericOpticsSuite {
    public static final AtmosphericOpticsSuite INSTANCE = new AtmosphericOpticsSuite();

    private AtmosphericOpticsSuite() {
    }

    /* JADX WARN: Code duplicated, block: B:19:0x0061  */
    /* JADX WARN: Code duplicated, block: B:30:0x0084  */
    public final AtmosphericOpticsData computeOptics(CelestialData celestial, int cloudCoverHigh, int cloudCoverLow, double precipMm, int aqi) {
        double dMax;
        boolean z;
        boolean z2;
        boolean z3;
        Intrinsics.checkNotNullParameter(celestial, "celestial");
        double d = 1.0d;
        if (aqi > 0) {
            double dMax2 = Math.max(1.0d, Math.min(5.0d, (((double) aqi) / 50.0d) + 1.0d));
            dMax = Math.max(0.0d, Math.min(1.0d, ((double) (aqi - 35)) / 100.0d));
            d = dMax2;
        } else {
            dMax = 0.0d;
        }
        if (celestial.isSunUp()) {
            double sunAltitudeDeg = celestial.getSunAltitudeDeg();
            if (10.0d > sunAltitudeDeg || sunAltitudeDeg > 60.0d || cloudCoverHigh < 15 || cloudCoverLow >= 50) {
                z = false;
            } else {
                z = true;
                z2 = celestial.getSunAltitudeDeg() <= 40.0d;
            }
        } else {
            z = false;
        }
        if (celestial.isSunUp()) {
            double sunAltitudeDeg2 = celestial.getSunAltitudeDeg();
            if (0.1d > sunAltitudeDeg2 || sunAltitudeDeg2 > 42.0d || precipMm <= 0.0d) {
                z3 = false;
            } else {
                z3 = true;
            }
        } else {
            z3 = false;
        }
        return new AtmosphericOpticsData(z, z2, z3, Math.round(d * 10.0d) / 10.0d, Math.round(dMax * 100.0d) / 100.0d);
    }

    public final StormglassData computeStormglass(double tempF, double pressureHpa, double humidityPct, double windMph) {
        if (pressureHpa >= 1020.0d && tempF >= 65.0d) {
            return new StormglassData("Clear Liquid", 0.05d, "Fair, settled weather and dry atmosphere", "00F0FF");
        }
        if (tempF <= 35.0d) {
            return new StormglassData("Needle Ferning", Math.min(1.0d, (((35.0d - tempF) / 30.0d) * 0.4d) + 0.6d), "Frost, snow, and freezing winter gales", "E0FFFF");
        }
        if (pressureHpa <= 1005.0d || windMph >= 25.0d) {
            return new StormglassData("Rising Crystals", 0.85d, "Storm, gale, and heavy precipitation approaching", "FF3366");
        }
        if (humidityPct >= 80.0d) {
            return new StormglassData("Floating Spots", 0.45d, "Dense marine fog, drizzle, and humid cloud cover", "B0C4DE");
        }
        if (pressureHpa < 1013.25d) {
            return new StormglassData("Bottom Sediment", 0.3d, "Unsettled atmospheric front developing", "87CEEB");
        }
        return new StormglassData("Clear Solution", 0.1d, "Moderate barometric stability", "00BFFF");
    }

    public final ICSFlagData getICSFlag(double windMph, String condition) {
        Intrinsics.checkNotNullParameter(condition, "condition");
        String lowerCase = condition.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        if (windMph >= 64.0d) {
            return new ICSFlagData("HURRICANE", "Hurricane Warning", "Tropical cyclone winds 64+ knots", CollectionsKt.listOf((Object[]) new String[]{"FF0000", "000000"}));
        }
        if (windMph >= 48.0d) {
            return new ICSFlagData("STORM", "Storm Warning", "Storm force winds 48-63 knots", CollectionsKt.listOf((Object[]) new String[]{"FF0000", "000000", "FF0000"}));
        }
        if (windMph >= 34.0d) {
            return new ICSFlagData("GALE", "Gale Warning", "Gale force winds 34-47 knots", CollectionsKt.listOf((Object[]) new String[]{"FF0000", "FF0000"}));
        }
        if (windMph >= 18.0d) {
            return new ICSFlagData("CRAFT", "Small Craft Advisory", "Sustained winds 18-33 knots", CollectionsKt.listOf("FF0000"));
        }
        String str = lowerCase;
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "fog", false, 2, (Object) null)) {
            return new ICSFlagData("D", "Delta", "Keep clear; maneuvering with difficulty", CollectionsKt.listOf((Object[]) new String[]{"FFE600", "0055FF", "FFE600"}));
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "storm", false, 2, (Object) null)) {
            return new ICSFlagData("U", "Uniform", "You are running into danger", CollectionsKt.listOf((Object[]) new String[]{"FF0000", "FFFFFF"}));
        }
        return new ICSFlagData("UW", "Uniform-Whiskey", "I wish you a pleasant voyage", CollectionsKt.listOf((Object[]) new String[]{"FF0000", "FFFFFF", "0055FF"}));
    }

    public final SemaphoreData getSemaphoreAspect(String condition, boolean isDay) {
        Intrinsics.checkNotNullParameter(condition, "condition");
        String lowerCase = condition.toLowerCase(Locale.ROOT);
        Intrinsics.checkNotNullExpressionValue(lowerCase, "toLowerCase(...)");
        String str = lowerCase;
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "thunder", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "storm", false, 2, (Object) null)) {
            return new SemaphoreData("STORM", "Storm Warning / Squall Approaching", 45.0d, 315.0d);
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "gale", false, 2, (Object) null)) {
            return new SemaphoreData("GALE", "Gale Warning / High Winds", 90.0d, 270.0d);
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "rain", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "shower", false, 2, (Object) null)) {
            return new SemaphoreData("RAIN", "Precipitation / Low Visibility", 135.0d, 225.0d);
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "snow", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "blizzard", false, 2, (Object) null)) {
            return new SemaphoreData("SNOW", "Frozen Precipitation / Icing Conditions", 180.0d, 0.0d);
        }
        if (StringsKt.contains$default((CharSequence) str, (CharSequence) "fog", false, 2, (Object) null) || StringsKt.contains$default((CharSequence) str, (CharSequence) "haze", false, 2, (Object) null)) {
            return new SemaphoreData("FOG", "Restricted Visibility / Navigation Hazard", 225.0d, 315.0d);
        }
        if (isDay) {
            return new SemaphoreData("FAIR-DAY", "Fair Weather / Clear Visibility", 225.0d, 180.0d);
        }
        return new SemaphoreData("FAIR-NIGHT", "Serene Nocturnal Sky / Clear Passage", 135.0d, 45.0d);
    }
}
