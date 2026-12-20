use serde::{Deserialize, Serialize};

use crate::celestial::CelestialData;

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct AtmosphericOpticsData {
    pub halo_possible: bool,
    pub sundog_possible: bool,
    pub rainbow_possible: bool,
    pub haze_factor: f64,
    pub scattering_index: f64,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct StormglassData {
    pub crystal_state: String,
    pub crystal_level: f64,
    pub forecast: String,
    pub hex_color: String,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct IcsFlagData {
    pub code: String,
    pub name: String,
    pub meaning: String,
    pub stripe_hex: Vec<String>,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct SemaphoreData {
    pub aspect: String,
    pub description: String,
    pub left_arm_deg: f64,
    pub right_arm_deg: f64,
}

pub fn compute_optics(
    celestial: &CelestialData,
    cloud_cover_high: i32,
    cloud_cover_low: i32,
    precip_mm: f64,
    aqi: i32,
) -> AtmosphericOpticsData {
    let (haze_factor, scattering_index) = if aqi > 0 {
        let haze = (1.0 + aqi as f64 / 50.0).clamp(1.0, 5.0);
        let scatter = ((aqi - 35) as f64 / 100.0).clamp(0.0, 1.0);
        (haze, scatter)
    } else {
        (1.0, 0.0)
    };

    let halo_possible = celestial.is_sun_up
        && (10.0..=60.0).contains(&celestial.sun_altitude_deg)
        && cloud_cover_high >= 15
        && cloud_cover_low < 50;
    let sundog_possible = halo_possible && celestial.sun_altitude_deg <= 40.0;
    let rainbow_possible = celestial.is_sun_up
        && (0.1..=42.0).contains(&celestial.sun_altitude_deg)
        && precip_mm > 0.0;

    AtmosphericOpticsData {
        halo_possible,
        sundog_possible,
        rainbow_possible,
        haze_factor: (haze_factor * 10.0).round() / 10.0,
        scattering_index: (scattering_index * 100.0).round() / 100.0,
    }
}

pub fn compute_stormglass(
    temp_f: f64,
    pressure_hpa: f64,
    humidity_pct: f64,
    wind_mph: f64,
) -> StormglassData {
    if pressure_hpa >= 1020.0 && temp_f >= 65.0 {
        StormglassData {
            crystal_state: "Clear Liquid".into(),
            crystal_level: 0.05,
            forecast: "Fair, settled weather and dry atmosphere".into(),
            hex_color: "00F0FF".into(),
        }
    } else if temp_f <= 35.0 {
        StormglassData {
            crystal_state: "Needle Ferning".into(),
            crystal_level: (0.6 + ((35.0 - temp_f) / 30.0) * 0.4).min(1.0),
            forecast: "Frost, snow, and freezing winter gales".into(),
            hex_color: "E0FFFF".into(),
        }
    } else if pressure_hpa <= 1005.0 || wind_mph >= 25.0 {
        StormglassData {
            crystal_state: "Rising Crystals".into(),
            crystal_level: 0.85,
            forecast: "Storm, gale, and heavy precipitation approaching".into(),
            hex_color: "FF3366".into(),
        }
    } else if humidity_pct >= 80.0 {
        StormglassData {
            crystal_state: "Floating Spots".into(),
            crystal_level: 0.45,
            forecast: "Dense marine fog, drizzle, and humid cloud cover".into(),
            hex_color: "B0C4DE".into(),
        }
    } else if pressure_hpa < 1013.25 {
        StormglassData {
            crystal_state: "Bottom Sediment".into(),
            crystal_level: 0.3,
            forecast: "Unsettled atmospheric front developing".into(),
            hex_color: "87CEEB".into(),
        }
    } else {
        StormglassData {
            crystal_state: "Clear Solution".into(),
            crystal_level: 0.1,
            forecast: "Moderate barometric stability".into(),
            hex_color: "00BFFF".into(),
        }
    }
}

pub fn get_ics_flag(wind_mph: f64, condition: &str) -> IcsFlagData {
    let lower = condition.to_ascii_lowercase();
    if wind_mph >= 64.0 {
        IcsFlagData {
            code: "HURRICANE".into(),
            name: "Hurricane Warning".into(),
            meaning: "Tropical cyclone winds 64+ knots".into(),
            stripe_hex: vec!["FF0000".into(), "000000".into()],
        }
    } else if wind_mph >= 48.0 {
        IcsFlagData {
            code: "STORM".into(),
            name: "Storm Warning".into(),
            meaning: "Storm force winds 48-63 knots".into(),
            stripe_hex: vec!["FF0000".into(), "000000".into(), "FF0000".into()],
        }
    } else if wind_mph >= 34.0 {
        IcsFlagData {
            code: "GALE".into(),
            name: "Gale Warning".into(),
            meaning: "Gale force winds 34-47 knots".into(),
            stripe_hex: vec!["FF0000".into(), "FF0000".into()],
        }
    } else if wind_mph >= 18.0 {
        IcsFlagData {
            code: "CRAFT".into(),
            name: "Small Craft Advisory".into(),
            meaning: "Sustained winds 18-33 knots".into(),
            stripe_hex: vec!["FF0000".into()],
        }
    } else if lower.contains("fog") {
        IcsFlagData {
            code: "D".into(),
            name: "Delta".into(),
            meaning: "Keep clear; maneuvering with difficulty".into(),
            stripe_hex: vec!["FFE600".into(), "0055FF".into(), "FFE600".into()],
        }
    } else if lower.contains("thunder") || lower.contains("storm") {
        IcsFlagData {
            code: "U".into(),
            name: "Uniform".into(),
            meaning: "You are running into danger".into(),
            stripe_hex: vec!["FF0000".into(), "FFFFFF".into()],
        }
    } else {
        IcsFlagData {
            code: "UW".into(),
            name: "Uniform-Whiskey".into(),
            meaning: "I wish you a pleasant voyage".into(),
            stripe_hex: vec!["FF0000".into(), "FFFFFF".into(), "0055FF".into()],
        }
    }
}

pub fn get_semaphore_aspect(condition: &str, is_day: bool) -> SemaphoreData {
    let lower = condition.to_ascii_lowercase();
    if lower.contains("thunder") || lower.contains("storm") {
        SemaphoreData {
            aspect: "STORM".into(),
            description: "Storm Warning / Squall Approaching".into(),
            left_arm_deg: 45.0,
            right_arm_deg: 315.0,
        }
    } else if lower.contains("gale") {
        SemaphoreData {
            aspect: "GALE".into(),
            description: "Gale Warning / High Winds".into(),
            left_arm_deg: 90.0,
            right_arm_deg: 270.0,
        }
    } else if lower.contains("rain") || lower.contains("shower") {
        SemaphoreData {
            aspect: "RAIN".into(),
            description: "Precipitation / Low Visibility".into(),
            left_arm_deg: 135.0,
            right_arm_deg: 225.0,
        }
    } else if lower.contains("snow") || lower.contains("blizzard") {
        SemaphoreData {
            aspect: "SNOW".into(),
            description: "Frozen Precipitation / Icing Conditions".into(),
            left_arm_deg: 180.0,
            right_arm_deg: 0.0,
        }
    } else if lower.contains("fog") || lower.contains("haze") {
        SemaphoreData {
            aspect: "FOG".into(),
            description: "Restricted Visibility / Navigation Hazard".into(),
            left_arm_deg: 225.0,
            right_arm_deg: 315.0,
        }
    } else if is_day {
        SemaphoreData {
            aspect: "FAIR-DAY".into(),
            description: "Fair Weather / Clear Visibility".into(),
            left_arm_deg: 225.0,
            right_arm_deg: 180.0,
        }
    } else {
        SemaphoreData {
            aspect: "FAIR-NIGHT".into(),
            description: "Serene Nocturnal Sky / Clear Passage".into(),
            left_arm_deg: 135.0,
            right_arm_deg: 45.0,
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn optics_halo_and_sundog_rules() {
        let cel = CelestialData {
            sun_altitude_deg: 25.0,
            sun_azimuth_deg: 180.0,
            is_sun_up: true,
            twilight_phase: "Day".into(),
            moon_altitude_deg: -10.0,
            moon_azimuth_deg: 0.0,
            is_moon_up: false,
            moon_phase: 0.4,
            moon_illumination_pct: 80.0,
            moon_phase_name: "Waxing Gibbous".into(),
        };
        let o = compute_optics(&cel, 30, 10, 1.5, 85);
        assert!(o.halo_possible);
        assert!(o.sundog_possible);
        assert!(o.rainbow_possible);
        assert_eq!(o.haze_factor, 2.7);
        assert_eq!(o.scattering_index, 0.5);
    }

    #[test]
    fn stormglass_and_flags() {
        assert_eq!(compute_stormglass(28.0, 1015.0, 50.0, 8.0).crystal_state, "Needle Ferning");
        assert_eq!(compute_stormglass(72.0, 1024.0, 40.0, 5.0).crystal_state, "Clear Liquid");
        assert_eq!(get_ics_flag(40.0, "Clear").code, "GALE");
        assert_eq!(get_ics_flag(10.0, "Dense Fog").code, "D");
        assert_eq!(get_semaphore_aspect("Light Rain", true).aspect, "RAIN");
    }
}
