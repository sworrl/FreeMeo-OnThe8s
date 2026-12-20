package com.weatherstartv;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CelestialEphemeris.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\bÆ\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002¢\u0006\u0002\u0010\u0002J \u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\u00042\u0006\u0010\t\u001a\u00020\u00042\b\b\u0002\u0010\n\u001a\u00020\u000bR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0004X\u0082T¢\u0006\u0002\n\u0000¨\u0006\f"}, d2 = {"Lcom/weatherstartv/CelestialEphemeris;", "", "()V", "DEG2RAD", "", "RAD2DEG", "calculate", "Lcom/weatherstartv/CelestialData;", LocationBridge.KEY_LAT, LocationBridge.KEY_LON, "date", "Ljava/util/Date;", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final class CelestialEphemeris {
    private static final double DEG2RAD = 0.017453292519943295d;
    public static final CelestialEphemeris INSTANCE = new CelestialEphemeris();
    private static final double RAD2DEG = 57.29577951308232d;

    private CelestialEphemeris() {
    }

    public static /* synthetic */ CelestialData calculate$default(CelestialEphemeris celestialEphemeris, double d, double d2, Date date, int i, Object obj) {
        if ((i & 4) != 0) {
            date = new Date();
        }
        return celestialEphemeris.calculate(d, d2, date);
    }

    public final CelestialData calculate(double lat, double lon, Date date) {
        String str;
        String str2;
        Intrinsics.checkNotNullParameter(date, "date");
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTime(date);
        int i = calendar.get(1);
        int i2 = calendar.get(2);
        int i3 = i2 + 1;
        int i4 = calendar.get(5);
        int i5 = calendar.get(11);
        int i6 = calendar.get(12);
        int i7 = calendar.get(13);
        if (i3 <= 2) {
            i--;
            i3 = i2 + 13;
        }
        double dFloor = Math.floor(((double) i) / 100.0d);
        double dFloor2 = (((((Math.floor(((double) (i + 4716)) * 365.25d) + Math.floor(((double) (i3 + 1)) * 30.6001d)) + ((double) i4)) + ((((double) i5) + ((((double) i6) + (((double) i7) / 60.0d)) / 60.0d)) / 24.0d)) + ((((double) 2) - dFloor) + Math.floor(dFloor / 4.0d))) - 1524.5d) - 2451545.0d;
        double d = dFloor2 / 36525.0d;
        double d2 = ((((((35999.05029d - (1.537E-4d * d)) * d) + 357.52911d) % 360.0d) + 360.0d) % 360.0d) * DEG2RAD;
        double dSin = ((((((((3.032E-4d * d) + 36000.76983d) * d) + 280.46646d) % 360.0d) + 360.0d) % 360.0d) + ((((1.914602d - (((1.4E-5d * d) + 0.004817d) * d)) * Math.sin(d2)) + ((0.019993d - (1.01E-4d * d)) * Math.sin(d2 * 2.0d))) + (Math.sin(3.0d * d2) * 2.89E-4d))) - 0.00569d;
        double d3 = (125.04d - (1934.136d * d)) * DEG2RAD;
        double dSin2 = dSin - (Math.sin(d3) * 0.00478d);
        double dCos = (((((21.448d - ((((5.9E-4d - (0.001813d * d)) * d) + 46.815d) * d)) / 60.0d) + 26.0d) / 60.0d) + 23.0d + (Math.cos(d3) * 0.00256d)) * DEG2RAD;
        double d4 = dSin2 * DEG2RAD;
        double dAsin = Math.asin(Math.sin(dCos) * Math.sin(d4));
        double dAtan2 = Math.atan2(Math.cos(dCos) * Math.sin(d4), Math.cos(d4));
        double d5 = (((((((((dFloor2 * 360.98564736629d) + 280.46061837d) + ((d * d) * (3.87933E-4d - (d / 3.871E7d)))) % 360.0d) + 360.0d) % 360.0d) + (lon % 360.0d)) + 360.0d) % 360.0d) * DEG2RAD;
        double d6 = d5 - dAtan2;
        double d7 = lat * DEG2RAD;
        double dAsin2 = Math.asin((Math.sin(d7) * Math.sin(dAsin)) + (Math.cos(d7) * Math.cos(dAsin) * Math.cos(d6)));
        double dAtan3 = Math.atan2(Math.sin(d6), (Math.cos(d6) * Math.sin(d7)) - (Math.tan(dAsin) * Math.cos(d7))) + 3.141592653589793d;
        double d8 = dAsin2 * RAD2DEG;
        double d9 = (((dAtan3 * RAD2DEG) % 360.0d) + 360.0d) % 360.0d;
        boolean z = d8 > -0.833d;
        if (d8 > 6.0d) {
            str = "Day";
        } else if (d8 > -0.833d) {
            str = "Golden Hour / Sunrise / Sunset";
        } else if (d8 > -6.0d) {
            str = "Civil Twilight";
        } else if (d8 > -12.0d) {
            str = "Nautical Twilight";
        } else {
            str = d8 > -18.0d ? "Astronomical Twilight" : "Night";
        }
        String str3 = str;
        double d10 = ((((481267.88123421d * d) + 218.3164477d) % 360.0d) + 360.0d) % 360.0d;
        double d11 = ((((445267.1114034d * d) + 297.8501921d) % 360.0d) + 360.0d) % 360.0d;
        double d12 = d11 * DEG2RAD;
        double d13 = (((((477198.8675055d * d) + 134.9633964d) % 360.0d) + 360.0d) % 360.0d) * DEG2RAD;
        double d14 = (((((d * 483202.0175233d) + 93.272095d) % 360.0d) + 360.0d) % 360.0d) * DEG2RAD;
        double d15 = d12 * 2.0d;
        double dSin3 = ((((d10 + (Math.sin(d13) * 6.289d)) - (Math.sin(d15 - d13) * 1.274d)) + (Math.sin(d15) * 0.658d)) - (Math.sin(d2) * 0.186d)) - (Math.sin(d13 * 2.0d) * 0.059d);
        double dSin4 = ((Math.sin(d14) * 5.128d) + (Math.sin(d13 + d14) * 0.281d)) - (Math.sin(d14 - d13) * 0.278d);
        double d16 = dSin3 * DEG2RAD;
        double d17 = dSin4 * DEG2RAD;
        double dAsin3 = Math.asin((Math.sin(d17) * Math.cos(dCos)) + (Math.cos(d17) * Math.sin(dCos) * Math.sin(d16)));
        double dAtan4 = d5 - Math.atan2((Math.sin(d16) * Math.cos(dCos)) - (Math.tan(d17) * Math.sin(dCos)), Math.cos(d16));
        double dAsin4 = Math.asin((Math.sin(d7) * Math.sin(dAsin3)) + (Math.cos(d7) * Math.cos(dAsin3) * Math.cos(dAtan4)));
        double dAtan5 = Math.atan2(Math.sin(dAtan4), (Math.cos(dAtan4) * Math.sin(d7)) - (Math.tan(dAsin3) * Math.cos(d7))) + 3.141592653589793d;
        double d18 = dAsin4 * RAD2DEG;
        double d19 = (((dAtan5 * RAD2DEG) % 360.0d) + 360.0d) % 360.0d;
        boolean z2 = d18 > 0.0d;
        double d20 = (((d11 % 360.0d) + 360.0d) % 360.0d) / 360.0d;
        double dCos2 = ((1.0d - Math.cos(d12)) / 2.0d) * 100.0d;
        if (d20 < 0.03d || d20 > 0.97d) {
            str2 = "New Moon 🌑";
        } else if (d20 < 0.22d) {
            str2 = "Waxing Crescent 🌒";
        } else if (d20 < 0.28d) {
            str2 = "First Quarter 🌓";
        } else if (d20 < 0.47d) {
            str2 = "Waxing Gibbous 🌔";
        } else if (d20 < 0.53d) {
            str2 = "Full Moon 🌕";
        } else if (d20 < 0.72d) {
            str2 = "Waning Gibbous 🌖";
        } else {
            str2 = d20 < 0.78d ? "Last Quarter 🌗" : "Waning Crescent 🌘";
        }
        return new CelestialData(Math.rint(d8 * 10.0d) / 10.0d, Math.rint(d9 * 10.0d) / 10.0d, z, str3, Math.rint(d18 * 10.0d) / 10.0d, Math.rint(d19 * 10.0d) / 10.0d, z2, Math.rint(d20 * 1000.0d) / 1000.0d, Math.rint(dCos2 * 10.0d) / 10.0d, str2);
    }
}
