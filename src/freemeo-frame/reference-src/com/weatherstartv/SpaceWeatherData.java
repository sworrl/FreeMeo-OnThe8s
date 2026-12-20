package com.weatherstartv;

import kotlin.Metadata;
import kotlin.jvm.internal.Intrinsics;

/* JADX INFO: compiled from: SpaceWeatherClient.kt */
/* JADX INFO: loaded from: classes2.dex */
@Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0014\n\u0002\u0010\b\n\u0002\b\u0002\b\u0086\b\u0018\u00002\u00020\u0001B-\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\u0003\u0012\u0006\u0010\t\u001a\u00020\u0005¢\u0006\u0002\u0010\nJ\t\u0010\u0013\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0014\u001a\u00020\u0005HÆ\u0003J\t\u0010\u0015\u001a\u00020\u0007HÆ\u0003J\t\u0010\u0016\u001a\u00020\u0003HÆ\u0003J\t\u0010\u0017\u001a\u00020\u0005HÆ\u0003J;\u0010\u0018\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u00052\b\b\u0002\u0010\u0006\u001a\u00020\u00072\b\b\u0002\u0010\b\u001a\u00020\u00032\b\b\u0002\u0010\t\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u0019\u001a\u00020\u00072\b\u0010\u001a\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u001b\u001a\u00020\u001cHÖ\u0001J\t\u0010\u001d\u001a\u00020\u0005HÖ\u0001R\u0011\u0010\u0006\u001a\u00020\u0007¢\u0006\b\n\u0000\u001a\u0004\b\u000b\u0010\fR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000eR\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u0010R\u0011\u0010\t\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u000eR\u0011\u0010\b\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0012\u0010\u0010¨\u0006\u001e"}, d2 = {"Lcom/weatherstartv/SpaceWeatherData;", "", "kpIndex", "", "geomagneticScale", "", "auroraActive", "", "solarWindSpeedKms", "solarFlareClass", "(DLjava/lang/String;ZDLjava/lang/String;)V", "getAuroraActive", "()Z", "getGeomagneticScale", "()Ljava/lang/String;", "getKpIndex", "()D", "getSolarFlareClass", "getSolarWindSpeedKms", "component1", "component2", "component3", "component4", "component5", "copy", "equals", "other", "hashCode", "", "toString", "app_release"}, k = 1, mv = {1, 9, 0}, xi = 48)
public final /* data */ class SpaceWeatherData {
    private final boolean auroraActive;
    private final String geomagneticScale;
    private final double kpIndex;
    private final String solarFlareClass;
    private final double solarWindSpeedKms;

    /* JADX INFO: renamed from: component1, reason: from getter */
    public final double getKpIndex() {
        return this.kpIndex;
    }

    /* JADX INFO: renamed from: component2, reason: from getter */
    public final String getGeomagneticScale() {
        return this.geomagneticScale;
    }

    /* JADX INFO: renamed from: component3, reason: from getter */
    public final boolean getAuroraActive() {
        return this.auroraActive;
    }

    /* JADX INFO: renamed from: component4, reason: from getter */
    public final double getSolarWindSpeedKms() {
        return this.solarWindSpeedKms;
    }

    /* JADX INFO: renamed from: component5, reason: from getter */
    public final String getSolarFlareClass() {
        return this.solarFlareClass;
    }

    public final SpaceWeatherData copy(double kpIndex, String geomagneticScale, boolean auroraActive, double solarWindSpeedKms, String solarFlareClass) {
        Intrinsics.checkNotNullParameter(geomagneticScale, "geomagneticScale");
        Intrinsics.checkNotNullParameter(solarFlareClass, "solarFlareClass");
        return new SpaceWeatherData(kpIndex, geomagneticScale, auroraActive, solarWindSpeedKms, solarFlareClass);
    }

    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof SpaceWeatherData)) {
            return false;
        }
        SpaceWeatherData spaceWeatherData = (SpaceWeatherData) other;
        return Double.compare(this.kpIndex, spaceWeatherData.kpIndex) == 0 && Intrinsics.areEqual(this.geomagneticScale, spaceWeatherData.geomagneticScale) && this.auroraActive == spaceWeatherData.auroraActive && Double.compare(this.solarWindSpeedKms, spaceWeatherData.solarWindSpeedKms) == 0 && Intrinsics.areEqual(this.solarFlareClass, spaceWeatherData.solarFlareClass);
    }

    public final boolean getAuroraActive() {
        return this.auroraActive;
    }

    public final String getGeomagneticScale() {
        return this.geomagneticScale;
    }

    public final double getKpIndex() {
        return this.kpIndex;
    }

    public final String getSolarFlareClass() {
        return this.solarFlareClass;
    }

    public final double getSolarWindSpeedKms() {
        return this.solarWindSpeedKms;
    }

    public int hashCode() {
        return (((((((AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.kpIndex) * 31) + this.geomagneticScale.hashCode()) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.auroraActive)) * 31) + AtmosphericOpticsData$$ExternalSyntheticBackport0.m(this.solarWindSpeedKms)) * 31) + this.solarFlareClass.hashCode();
    }

    public String toString() {
        return "SpaceWeatherData(kpIndex=" + this.kpIndex + ", geomagneticScale=" + this.geomagneticScale + ", auroraActive=" + this.auroraActive + ", solarWindSpeedKms=" + this.solarWindSpeedKms + ", solarFlareClass=" + this.solarFlareClass + ')';
    }

    public SpaceWeatherData(double d, String geomagneticScale, boolean z, double d2, String solarFlareClass) {
        Intrinsics.checkNotNullParameter(geomagneticScale, "geomagneticScale");
        Intrinsics.checkNotNullParameter(solarFlareClass, "solarFlareClass");
        this.kpIndex = d;
        this.geomagneticScale = geomagneticScale;
        this.auroraActive = z;
        this.solarWindSpeedKms = d2;
        this.solarFlareClass = solarFlareClass;
    }
}
