use chrono::{DateTime, Datelike, NaiveDate, Timelike, Utc};
use serde::{Deserialize, Serialize};

const DEG2RAD: f64 = 0.017453292519943295;
const RAD2DEG: f64 = 57.29577951308232;

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct MoonPhaseDate {
    pub name: String,
    pub date_label: String,
    pub icon_key: String,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct CelestialData {
    pub sun_altitude_deg: f64,
    pub sun_azimuth_deg: f64,
    pub is_sun_up: bool,
    pub twilight_phase: String,
    pub moon_altitude_deg: f64,
    pub moon_azimuth_deg: f64,
    pub is_moon_up: bool,
    pub moon_phase: f64,
    pub moon_illumination_pct: f64,
    pub moon_phase_name: String,
}

pub fn calculate(lat: f64, lon: f64, date: DateTime<Utc>) -> CelestialData {
    let mut year = date.year();
    let mut month = date.month() as i32;
    let day = date.day() as f64;
    let hour = date.hour() as f64;
    let minute = date.minute() as f64;
    let second = date.second() as f64;

    if month <= 2 {
        year -= 1;
        month += 12;
    }

    let a = (year as f64 / 100.0).floor();
    let jd_minus_j2000 = (((((year + 4716) as f64 * 365.25).floor()
        + ((month + 1) as f64 * 30.6001).floor())
        + day)
        + ((hour + (minute + second / 60.0) / 60.0) / 24.0)
        + (2.0 - a + (a / 4.0).floor())
        - 1524.5)
        - 2451545.0;

    let t = jd_minus_j2000 / 36525.0;
    let m_rad = norm_deg(357.52911 + t * (35999.05029 - 1.537e-4 * t)) * DEG2RAD;
    let l0 = norm_deg(280.46646 + t * (36000.76983 + 3.032e-4 * t));
    let c = (1.914602 - t * (0.004817 + 1.4e-5 * t)) * m_rad.sin()
        + (0.019993 - 1.01e-4 * t) * (2.0 * m_rad).sin()
        + 2.89e-4 * (3.0 * m_rad).sin();
    let omega = (125.04 - 1934.136 * t) * DEG2RAD;
    let lambda = (l0 + c - 0.00569 - 0.00478 * omega.sin()) * DEG2RAD;
    let eps = ((23.0 + (26.0 + (21.448 - t * (46.815 + t * (5.9e-4 - 0.001813 * t))) / 60.0) / 60.0)
        + 0.00256 * omega.cos())
        * DEG2RAD;

    let sun_dec = (eps.sin() * lambda.sin()).asin();
    let sun_ra = (eps.cos() * lambda.sin()).atan2(lambda.cos());

    let gmst = norm_deg(
        280.46061837 + 360.98564736629 * jd_minus_j2000 + t * t * (3.87933e-4 - t / 3.871e7),
    );
    let lst_rad = norm_deg(gmst + lon) * DEG2RAD;
    let sun_ha = lst_rad - sun_ra;
    let lat_rad = lat * DEG2RAD;

    let sun_alt = (lat_rad.sin() * sun_dec.sin() + lat_rad.cos() * sun_dec.cos() * sun_ha.cos())
        .clamp(-1.0, 1.0)
        .asin()
        * RAD2DEG;
    let sun_az = norm_deg(
        (sun_ha.sin().atan2(sun_ha.cos() * lat_rad.sin() - sun_dec.tan() * lat_rad.cos())
            + std::f64::consts::PI)
            * RAD2DEG,
    );
    let is_sun_up = sun_alt > -0.833;
    let twilight_phase = if sun_alt > 6.0 {
        "Day"
    } else if sun_alt > -0.833 {
        "Golden Hour / Sunrise / Sunset"
    } else if sun_alt > -6.0 {
        "Civil Twilight"
    } else if sun_alt > -12.0 {
        "Nautical Twilight"
    } else if sun_alt > -18.0 {
        "Astronomical Twilight"
    } else {
        "Night"
    };

    let moon_l = norm_deg(218.3164477 + 481267.88123421 * t);
    let moon_d_deg = norm_deg(297.8501921 + 445267.1114034 * t);
    let moon_d = moon_d_deg * DEG2RAD;
    let moon_m = norm_deg(134.9633964 + 477198.8675055 * t) * DEG2RAD;
    let moon_f = norm_deg(93.272095 + 483202.0175233 * t) * DEG2RAD;

    let moon_lon = (moon_l
        + 6.289 * moon_m.sin()
        - 1.274 * (2.0 * moon_d - moon_m).sin()
        + 0.658 * (2.0 * moon_d).sin()
        - 0.186 * m_rad.sin()
        - 0.059 * (2.0 * moon_m).sin())
        * DEG2RAD;
    let moon_lat = (5.128 * moon_f.sin()
        + 0.281 * (moon_m + moon_f).sin()
        - 0.278 * (moon_f - moon_m).sin())
        * DEG2RAD;

    let moon_dec = (moon_lat.sin() * eps.cos() + moon_lat.cos() * eps.sin() * moon_lon.sin())
        .clamp(-1.0, 1.0)
        .asin();
    let moon_ra =
        (moon_lon.sin() * eps.cos() - moon_lat.tan() * eps.sin()).atan2(moon_lon.cos());
    let moon_ha = lst_rad - moon_ra;
    let moon_alt =
        (lat_rad.sin() * moon_dec.sin() + lat_rad.cos() * moon_dec.cos() * moon_ha.cos())
            .clamp(-1.0, 1.0)
            .asin()
            * RAD2DEG;
    let moon_az = norm_deg(
        (moon_ha.sin().atan2(moon_ha.cos() * lat_rad.sin() - moon_dec.tan() * lat_rad.cos())
            + std::f64::consts::PI)
            * RAD2DEG,
    );

    let moon_phase = moon_d_deg / 360.0;
    let moon_illumination_pct = ((1.0 - moon_d.cos()) / 2.0) * 100.0;
    let moon_phase_name = if !(0.03..=0.97).contains(&moon_phase) {
        "New Moon"
    } else if moon_phase < 0.22 {
        "Waxing Crescent"
    } else if moon_phase < 0.28 {
        "First Quarter"
    } else if moon_phase < 0.47 {
        "Waxing Gibbous"
    } else if moon_phase < 0.53 {
        "Full Moon"
    } else if moon_phase < 0.72 {
        "Waning Gibbous"
    } else if moon_phase < 0.78 {
        "Last Quarter"
    } else {
        "Waning Crescent"
    };

    CelestialData {
        sun_altitude_deg: round1(sun_alt),
        sun_azimuth_deg: round1(sun_az),
        is_sun_up,
        twilight_phase: twilight_phase.to_string(),
        moon_altitude_deg: round1(moon_alt),
        moon_azimuth_deg: round1(moon_az),
        is_moon_up: moon_alt > 0.0,
        moon_phase: round3(moon_phase),
        moon_illumination_pct: round1(moon_illumination_pct),
        moon_phase_name: moon_phase_name.to_string(),
    }
}

/// Returns approximate local `(sunrise_min, sunset_min)` in `0..=1439` using NOAA solar equations.
pub fn solar_times_local_minutes(
    lat: f64,
    lon: f64,
    date: NaiveDate,
    utc_offset_min: i32,
) -> (i32, i32) {
    let doy = date.ordinal() as f64;
    let gamma = (2.0 * std::f64::consts::PI / 365.0) * (doy - 1.0);
    let eqtime = 229.18
        * (0.000075 + 0.001868 * gamma.cos()
            - 0.032077 * gamma.sin()
            - 0.014615 * (2.0 * gamma).cos()
            - 0.040849 * (2.0 * gamma).sin());
    let decl = 0.006918 - 0.399912 * gamma.cos() + 0.070257 * gamma.sin()
        - 0.006758 * (2.0 * gamma).cos()
        + 0.000907 * (2.0 * gamma).sin()
        - 0.002697 * (3.0 * gamma).cos()
        + 0.00148 * (3.0 * gamma).sin();
    let lat_rad = lat * DEG2RAD;
    let zenith = 90.833 * DEG2RAD;
    let cos_ha = (zenith.cos() / (lat_rad.cos() * decl.cos())) - lat_rad.tan() * decl.tan();
    if cos_ha <= -1.0 {
        return (0, 1439);
    }
    if cos_ha >= 1.0 {
        return (720, 720);
    }
    let ha_deg = cos_ha.acos() * RAD2DEG;
    let sunrise_utc = 720.0 - 4.0 * (lon + ha_deg) - eqtime;
    let sunset_utc = 720.0 - 4.0 * (lon - ha_deg) - eqtime;
    let sr = (sunrise_utc + utc_offset_min as f64).round() as i32;
    let ss = (sunset_utc + utc_offset_min as f64).round() as i32;
    (sr.clamp(0, 1439), ss.clamp(0, 1439))
}

/// Returns the next occurrence date for each major lunar phase (`Full`, `Last`, `New`, `First`).
pub fn upcoming_moon_phases(utc: DateTime<Utc>) -> Vec<MoonPhaseDate> {
    let targets: [(&str, f64, &str); 4] = [
        ("Full", 0.50, "Full-Moon.gif"),
        ("Last", 0.75, "Last-Quarter.gif"),
        ("New", 0.00, "New-Moon.gif"),
        ("First", 0.25, "First-Quarter.gif"),
    ];
    let current_phase = calculate(0.0, 0.0, utc).moon_phase;
    let synodic_days = 29.530588853;
    targets
        .iter()
        .map(|(name, target_phase, icon_key)| {
            let mut delta = target_phase - current_phase;
            if delta < 0.0 {
                delta += 1.0;
            }
            let days_ahead = (delta * synodic_days).round() as i64;
            let dt = utc + chrono::Duration::days(days_ahead);
            MoonPhaseDate {
                name: (*name).to_string(),
                date_label: dt.format("%b %-d").to_string(),
                icon_key: (*icon_key).to_string(),
            }
        })
        .collect()
}

fn norm_deg(d: f64) -> f64 {
    ((d % 360.0) + 360.0) % 360.0
}

fn round1(v: f64) -> f64 {
    (v * 10.0).round() / 10.0
}

fn round3(v: f64) -> f64 {
    (v * 1000.0).round() / 1000.0
}

#[cfg(test)]
mod tests {
    use super::*;
    use chrono::TimeZone;

    #[test]
    fn cassville_wv_winter_noon_sun_is_up() {
        let dt = Utc.with_ymd_and_hms(2026, 12, 20, 17, 0, 0).unwrap();
        let data = calculate(39.7033, -80.0682, dt);
        assert!(data.is_sun_up);
        assert!(data.sun_altitude_deg > 20.0 && data.sun_altitude_deg < 35.0);
        assert_eq!(data.twilight_phase, "Day");
    }

    #[test]
    fn cassville_wv_midnight_is_night() {
        let dt = Utc.with_ymd_and_hms(2026, 12, 20, 6, 0, 0).unwrap();
        let data = calculate(39.7033, -80.0682, dt);
        assert!(!data.is_sun_up);
        assert_eq!(data.twilight_phase, "Night");
    }

    #[test]
    fn solar_times_winter_reasonable() {
        let date = NaiveDate::from_ymd_opt(2026, 12, 20).unwrap();
        let (sr, ss) = solar_times_local_minutes(39.7033, -80.0682, date, -300);
        assert!((420..=500).contains(&sr), "sunrise min {sr}");
        assert!((990..=1050).contains(&ss), "sunset min {ss}");
    }

    #[test]
    fn upcoming_moon_phases_returns_four_major_phases() {
        let dt = Utc.with_ymd_and_hms(2026, 12, 20, 17, 0, 0).unwrap();
        let phases = upcoming_moon_phases(dt);
        assert_eq!(phases.len(), 4);
        assert_eq!(phases[0].name, "Full");
        assert_eq!(phases[0].icon_key, "Full-Moon.gif");
        assert_eq!(phases[1].name, "Last");
        assert_eq!(phases[2].name, "New");
        assert_eq!(phases[3].name, "First");
        for p in &phases {
            assert!(!p.date_label.is_empty());
        }
    }
}
