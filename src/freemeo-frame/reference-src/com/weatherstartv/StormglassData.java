package com.weatherstartv;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: AtmosphericOpticsSuite.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u000f\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B%\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0003\u0012\u0006\u0010\u0007\u001a\u00020\u0003¢\u0006\u0002\u0010\bJ\t\u0010\u000f\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0010\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÆ\u0003J1\u0010\u0013\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00032\b\b\u0002\u0010\u0007\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0017\u001a\u00020\u0018HÖ\u0001J\t\u0010\u0019\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0007\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\nR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0006\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\nR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\n¨\u0006\u001a"}, d2 = {"Lcom/weatherstartv/StormglassData;", "", "morphology", "", "crystallinity", "", "forecast", "colorHex", "(Ljava/lang/String;DLjava/lang/String;Ljava/lang/String;)V", "getColorHex", "()Ljava/lang/String;", "getCrystallinity", "()D", "getForecast", "getMorphology", "component1", "component2", "component3", "component4", "copy", "equals", "", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class StormglassData {
    private final String colorHex;
    private final double crystallinity;
    private final String forecast;
    private final String morphology;

    public static /* synthetic */ StormglassData copy$default(StormglassData stormglassData, String str, double d, String str2, String str3, int i, Object obj) {
        if ((i & 1) != 0) {
            str = stormglassData.morphology;
        }
        if ((i & 2) != 0) {
            d = stormglassData.crystallinity;
        }
        double d2 = d;
        if ((i & 4) != 0) {
            str2 = stormglassData.forecast;
        }
        String str4 = str2;
        if ((i & 8) != 0) {
            str3 = stormglassData.colorHex;
        }
        return stormglassData.copy(str, d2, str4, str3);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final String getMorphology() {
        return this.morphology;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final double getCrystallinity() {
        return this.crystallinity;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final String getForecast() {
        return this.forecast;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getColorHex() {
        return this.colorHex;
    }

    public final StormglassData copy(String morphology, double crystallinity, String forecast, String colorHex) {
        Intrinsics.checkNotNullParameter(morphology, "morphology");
        Intrinsics.checkNotNullParameter(forecast, "forecast");
        Intrinsics.checkNotNullParameter(colorHex, "colorHex");
        return new StormglassData(morphology, crystallinity, forecast, colorHex);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof StormglassData)) {
            return false;
        }
        StormglassData stormglassData = (StormglassData) other;
        return Intrinsics.areEqual(this.morphology, stormglassData.morphology) && Double.compare(this.crystallinity, stormglassData.crystallinity) == 0 && Intrinsics.areEqual(this.forecast, stormglassData.forecast) && Intrinsics.areEqual(this.colorHex, stormglassData.colorHex);
    }

    public final String getColorHex() {
        return this.colorHex;
    }

    public final double getCrystallinity() {
        return this.crystallinity;
    }

    public final String getForecast() {
        return this.forecast;
    }

    public final String getMorphology() {
        return this.morphology;
    }

    public int hashCode() {
        return (((((this.morphology.hashCode() * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.crystallinity)) * 31) + this.forecast.hashCode()) * 31) + this.colorHex.hashCode();
    }

    public String toString() {
        return "StormglassData(morphology=" + this.morphology + ", crystallinity=" + this.crystallinity + ", forecast=" + this.forecast + ", colorHex=" + this.colorHex + ')';
    }

    public StormglassData(String morphology, double d, String forecast, String colorHex) {
        Intrinsics.checkNotNullParameter(morphology, "morphology");
        Intrinsics.checkNotNullParameter(forecast, "forecast");
        Intrinsics.checkNotNullParameter(colorHex, "colorHex");
        this.morphology = morphology;
        this.crystallinity = d;
        this.forecast = forecast;
        this.colorHex = colorHex;
    }
}
