package com.weatherstartv;

import kotlin.Metadata;

/* JADX INFO: compiled from: AtmosphericOpticsSuite.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u0006\n\u0002\b\u0012\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u0086\b\u0018\u00002\u00020\u0001B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0003\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0007¢\u0006\u0002\u0010\tJ\t\u0010\u0011\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0007HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0007HÆ\u0003J;\u0010\u0016\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00032\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\u0007HÆ\u0001J\u0013\u0010\u0017\u001a\u00020\u00032\b\u0010\u0018\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0019\u001a\u00020\u001aHÖ\u0001J\t\u0010\u001b\u001a\u00020\u001cHÖ\u0001R\u0011\u0010\u0005\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\f\u0010\u000bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000bR\u0011\u0010\b\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000e\u0010\u000fR\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u000f¨\u0006\u001d"}, d2 = {"Lcom/weatherstartv/AtmosphericOpticsData;", "", "hasSolarHalo22Deg", "", "hasSunDogsParhelia", "hasRainbow42Deg", "turbidityIndex", "", "skyReddeningFactor", "(ZZZDD)V", "getHasRainbow42Deg", "()Z", "getHasSolarHalo22Deg", "getHasSunDogsParhelia", "getSkyReddeningFactor", "()D", "getTurbidityIndex", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "other", "hashCode", "", "toString", "", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class AtmosphericOpticsData {
    private final boolean hasRainbow42Deg;
    private final boolean hasSolarHalo22Deg;
    private final boolean hasSunDogsParhelia;
    private final double skyReddeningFactor;
    private final double turbidityIndex;

    public static /* synthetic */ AtmosphericOpticsData copy$default(AtmosphericOpticsData atmosphericOpticsData, boolean z, boolean z2, boolean z3, double d, double d2, int i, Object obj) {
        if ((i & 1) != 0) {
            z = atmosphericOpticsData.hasSolarHalo22Deg;
        }
        if ((i & 2) != 0) {
            z2 = atmosphericOpticsData.hasSunDogsParhelia;
        }
        boolean z4 = z2;
        if ((i & 4) != 0) {
            z3 = atmosphericOpticsData.hasRainbow42Deg;
        }
        boolean z5 = z3;
        if ((i & 8) != 0) {
            d = atmosphericOpticsData.turbidityIndex;
        }
        double d3 = d;
        if ((i & 16) != 0) {
            d2 = atmosphericOpticsData.skyReddeningFactor;
        }
        return atmosphericOpticsData.copy(z, z4, z5, d3, d2);
    }

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final boolean getHasSolarHalo22Deg() {
        return this.hasSolarHalo22Deg;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final boolean getHasSunDogsParhelia() {
        return this.hasSunDogsParhelia;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final boolean getHasRainbow42Deg() {
        return this.hasRainbow42Deg;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final double getTurbidityIndex() {
        return this.turbidityIndex;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final double getSkyReddeningFactor() {
        return this.skyReddeningFactor;
    }

    public final AtmosphericOpticsData copy(boolean hasSolarHalo22Deg, boolean hasSunDogsParhelia, boolean hasRainbow42Deg, double turbidityIndex, double skyReddeningFactor) {
        return new AtmosphericOpticsData(hasSolarHalo22Deg, hasSunDogsParhelia, hasRainbow42Deg, turbidityIndex, skyReddeningFactor);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AtmosphericOpticsData)) {
            return false;
        }
        AtmosphericOpticsData atmosphericOpticsData = (AtmosphericOpticsData) other;
        return this.hasSolarHalo22Deg == atmosphericOpticsData.hasSolarHalo22Deg && this.hasSunDogsParhelia == atmosphericOpticsData.hasSunDogsParhelia && this.hasRainbow42Deg == atmosphericOpticsData.hasRainbow42Deg && Double.compare(this.turbidityIndex, atmosphericOpticsData.turbidityIndex) == 0 && Double.compare(this.skyReddeningFactor, atmosphericOpticsData.skyReddeningFactor) == 0;
    }

    public final boolean getHasRainbow42Deg() {
        return this.hasRainbow42Deg;
    }

    public final boolean getHasSolarHalo22Deg() {
        return this.hasSolarHalo22Deg;
    }

    public final boolean getHasSunDogsParhelia() {
        return this.hasSunDogsParhelia;
    }

    public final double getSkyReddeningFactor() {
        return this.skyReddeningFactor;
    }

    public final double getTurbidityIndex() {
        return this.turbidityIndex;
    }

    public int hashCode() {
        return (((((((AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.hasSolarHalo22Deg) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.hasSunDogsParhelia)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.hasRainbow42Deg)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.turbidityIndex)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.skyReddeningFactor);
    }

    public String toString() {
        return "AtmosphericOpticsData(hasSolarHalo22Deg=" + this.hasSolarHalo22Deg + ", hasSunDogsParhelia=" + this.hasSunDogsParhelia + ", hasRainbow42Deg=" + this.hasRainbow42Deg + ", turbidityIndex=" + this.turbidityIndex + ", skyReddeningFactor=" + this.skyReddeningFactor + ')';
    }

    public AtmosphericOpticsData(boolean z, boolean z2, boolean z3, double d, double d2) {
        this.hasSolarHalo22Deg = z;
        this.hasSunDogsParhelia = z2;
        this.hasRainbow42Deg = z3;
        this.turbidityIndex = d;
        this.skyReddeningFactor = d2;
    }
}
