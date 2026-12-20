package com.weatherstartv;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: CelestialEphemeris.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0002\b \n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001BU\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0006\u0010\t\u001a\u00020\u0003\u0012\u0006\u0010\n\u001a\u00020\u0003\u0012\u0006\u0010\u000b\u001a\u00020\u0006\u0012\u0006\u0010\f\u001a\u00020\u0003\u0012\u0006\u0010\r\u001a\u00020\u0003\u0012\u0006\u0010\u000e\u001a\u00020\b¢\u0006\u0002\u0010\u000fJ\t\u0010\u001b\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001c\u001a\u00020\bHÆ\u0003J\t\u0010\u001d\u001a\u00020\u0003HÆ\u0003J\t\u0010\u001e\u001a\u00020\u0006HÆ\u0003J\t\u0010\u001f\u001a\u00020\bHÆ\u0003J\t\u0010 \u001a\u00020\u0003HÆ\u0003J\t\u0010!\u001a\u00020\u0003HÆ\u0003J\t\u0010\"\u001a\u00020\u0006HÆ\u0003J\t\u0010#\u001a\u00020\u0003HÆ\u0003J\t\u0010$\u001a\u00020\u0003HÆ\u0003Jm\u0010%\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00032\b\b\u0002\u0010\u0005\u001a\u00020\u00062\b\b\u0002\u0010\u0007\u001a\u00020\b2\b\b\u0002\u0010\t\u001a\u00020\u00032\b\b\u0002\u0010\n\u001a\u00020\u00032\b\b\u0002\u0010\u000b\u001a\u00020\u00062\b\b\u0002\u0010\f\u001a\u00020\u00032\b\b\u0002\u0010\r\u001a\u00020\u00032\b\b\u0002\u0010\u000e\u001a\u00020\bHÆ\u0001J\u0013\u0010&\u001a\u00020\u00062\b\u0010'\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010(\u001a\u00020)HÖ\u0001J\t\u0010*\u001a\u00020\bHÖ\u0001R\u0011\u0010\u000b\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\u0010R\u0011\u0010\u0005\u001a\u00020\u0006¢\u0006\b\n\u0000\u001a\u0004\b\u0005\u0010\u0010R\u0011\u0010\t\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u0012R\u0011\u0010\n\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0012R\u0011\u0010\r\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0012R\u0011\u0010\f\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u0012R\u0011\u0010\u000e\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0017R\u0011\u0010\u0007\u001a\u00020\b¢\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0017R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0019\u0010\u0012R\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0012¨\u0006+"}, d2 = {"Lcom/weatherstartv/CelestialData;", "", "sunAltitudeDeg", "", "sunAzimuthDeg", "isSunUp", "", "solarPhase", "", "moonAltitudeDeg", "moonAzimuthDeg", "isMoonUp", "moonPhaseFraction", "moonIllumination", "moonPhaseName", "(DDZLjava/lang/String;DDZDDLjava/lang/String;)V", "()Z", "getMoonAltitudeDeg", "()D", "getMoonAzimuthDeg", "getMoonIllumination", "getMoonPhaseFraction", "getMoonPhaseName", "()Ljava/lang/String;", "getSolarPhase", "getSunAltitudeDeg", "getSunAzimuthDeg", "component1", "component10", "component2", "component3", "component4", "component5", "component6", "component7", "component8", "component9", "copy", "equals", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class CelestialData {
    private final boolean isMoonUp;
    private final boolean isSunUp;
    private final double moonAltitudeDeg;
    private final double moonAzimuthDeg;
    private final double moonIllumination;
    private final double moonPhaseFraction;
    private final String moonPhaseName;
    private final String solarPhase;
    private final double sunAltitudeDeg;
    private final double sunAzimuthDeg;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final double getSunAltitudeDeg() {
        return this.sunAltitudeDeg;
    }

    /* JADX INFO: renamed from: component10, reason: from getter */
    public final String getMoonPhaseName() {
        return this.moonPhaseName;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final double getSunAzimuthDeg() {
        return this.sunAzimuthDeg;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final boolean getIsSunUp() {
        return this.isSunUp;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final String getSolarPhase() {
        return this.solarPhase;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final double getMoonAltitudeDeg() {
        return this.moonAltitudeDeg;
    }

    /* JADX INFO: renamed from: component6, reason: from getter */
    public final double getMoonAzimuthDeg() {
        return this.moonAzimuthDeg;
    }

    /* JADX INFO: renamed from: component7, reason: from getter */
    public final boolean getIsMoonUp() {
        return this.isMoonUp;
    }

    /* JADX INFO: renamed from: component8, reason: from getter */
    public final double getMoonPhaseFraction() {
        return this.moonPhaseFraction;
    }

    /* JADX INFO: renamed from: component9, reason: from getter */
    public final double getMoonIllumination() {
        return this.moonIllumination;
    }

    public final CelestialData copy(double sunAltitudeDeg, double sunAzimuthDeg, boolean isSunUp, String solarPhase, double moonAltitudeDeg, double moonAzimuthDeg, boolean isMoonUp, double moonPhaseFraction, double moonIllumination, String moonPhaseName) {
        Intrinsics.checkNotNullParameter(solarPhase, "solarPhase");
        Intrinsics.checkNotNullParameter(moonPhaseName, "moonPhaseName");
        return new CelestialData(sunAltitudeDeg, sunAzimuthDeg, isSunUp, solarPhase, moonAltitudeDeg, moonAzimuthDeg, isMoonUp, moonPhaseFraction, moonIllumination, moonPhaseName);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof CelestialData)) {
            return false;
        }
        CelestialData celestialData = (CelestialData) other;
        return Double.compare(this.sunAltitudeDeg, celestialData.sunAltitudeDeg) == 0 && Double.compare(this.sunAzimuthDeg, celestialData.sunAzimuthDeg) == 0 && this.isSunUp == celestialData.isSunUp && Intrinsics.areEqual(this.solarPhase, celestialData.solarPhase) && Double.compare(this.moonAltitudeDeg, celestialData.moonAltitudeDeg) == 0 && Double.compare(this.moonAzimuthDeg, celestialData.moonAzimuthDeg) == 0 && this.isMoonUp == celestialData.isMoonUp && Double.compare(this.moonPhaseFraction, celestialData.moonPhaseFraction) == 0 && Double.compare(this.moonIllumination, celestialData.moonIllumination) == 0 && Intrinsics.areEqual(this.moonPhaseName, celestialData.moonPhaseName);
    }

    public final double getMoonAltitudeDeg() {
        return this.moonAltitudeDeg;
    }

    public final double getMoonAzimuthDeg() {
        return this.moonAzimuthDeg;
    }

    public final double getMoonIllumination() {
        return this.moonIllumination;
    }

    public final double getMoonPhaseFraction() {
        return this.moonPhaseFraction;
    }

    public final String getMoonPhaseName() {
        return this.moonPhaseName;
    }

    public final String getSolarPhase() {
        return this.solarPhase;
    }

    public final double getSunAltitudeDeg() {
        return this.sunAltitudeDeg;
    }

    public final double getSunAzimuthDeg() {
        return this.sunAzimuthDeg;
    }

    public int hashCode() {
        return (((((((((((((((((AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.sunAltitudeDeg) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.sunAzimuthDeg)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.isSunUp)) * 31) + this.solarPhase.hashCode()) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.moonAltitudeDeg)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.moonAzimuthDeg)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.isMoonUp)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.moonPhaseFraction)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.moonIllumination)) * 31) + this.moonPhaseName.hashCode();
    }

    public final boolean isMoonUp() {
        return this.isMoonUp;
    }

    public final boolean isSunUp() {
        return this.isSunUp;
    }

    public String toString() {
        return "CelestialData(sunAltitudeDeg=" + this.sunAltitudeDeg + ", sunAzimuthDeg=" + this.sunAzimuthDeg + ", isSunUp=" + this.isSunUp + ", solarPhase=" + this.solarPhase + ", moonAltitudeDeg=" + this.moonAltitudeDeg + ", moonAzimuthDeg=" + this.moonAzimuthDeg + ", isMoonUp=" + this.isMoonUp + ", moonPhaseFraction=" + this.moonPhaseFraction + ", moonIllumination=" + this.moonIllumination + ", moonPhaseName=" + this.moonPhaseName + ')';
    }

    public CelestialData(double d, double d2, boolean z, String solarPhase, double d3, double d4, boolean z2, double d5, double d6, String moonPhaseName) {
        Intrinsics.checkNotNullParameter(solarPhase, "solarPhase");
        Intrinsics.checkNotNullParameter(moonPhaseName, "moonPhaseName");
        this.sunAltitudeDeg = d;
        this.sunAzimuthDeg = d2;
        this.isSunUp = z;
        this.solarPhase = solarPhase;
        this.moonAltitudeDeg = d3;
        this.moonAzimuthDeg = d4;
        this.isMoonUp = z2;
        this.moonPhaseFraction = d5;
        this.moonIllumination = d6;
        this.moonPhaseName = moonPhaseName;
    }
}
