use chrono::{Datelike, Local, Timelike, Utc};
use serde::{Deserialize, Serialize};

use crate::celestial::{self, CelestialData};
use crate::config::SettingsStore;
use crate::optics::{self, AtmosphericOpticsData, StormglassData};
use crate::space_weather::SpaceWeatherData;
use crate::weather::WeatherSnapshot;

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct AdvancedClockState {
    pub time_24h: String,
    pub weekday: String,
    pub day_of_week: u32, // 0=Sun..6=Sat (matches ClockOverlayDrawable pattern index)
    pub date_label: String,
    pub current_min: i32,
    pub sunrise_min: i32,
    pub sunset_min: i32,
    pub accent_color: String,
    pub overlay_opacity: u32,
    pub weather: WeatherSnapshot,
    pub celestial: CelestialData,
    pub optics: AtmosphericOpticsData,
    pub stormglass: StormglassData,
    pub space_weather: SpaceWeatherData,
}

pub fn build_clock_state(
    settings: &SettingsStore,
    weather: WeatherSnapshot,
    space_weather: SpaceWeatherData,
) -> AdvancedClockState {
    let local = Local::now();
    let utc = Utc::now();
    let lat = settings.get_f64("lat", 40.7128);
    let lon = settings.get_f64("lon", -74.0060);
    let cel = celestial::calculate(lat, lon, utc);
    let aqi = 0;
    let optics_data = optics::compute_optics(
        &cel,
        weather.cloud_cover_high,
        weather.cloud_cover_low,
        weather.precip_mm,
        aqi,
    );
    let storm = optics::compute_stormglass(
        weather.temp_f,
        weather.pressure_hpa,
        weather.humidity_pct as f64,
        weather.wind_mph as f64,
    );
    let dow = local.weekday().num_days_from_sunday();
    let current_min = (local.hour() * 60 + local.minute()) as i32;

    AdvancedClockState {
        time_24h: local.format("%H:%M:%S").to_string(),
        weekday: local.format("%A").to_string().to_uppercase(),
        day_of_week: dow,
        date_label: local.format("%B %-d, %Y").to_string(),
        current_min,
        sunrise_min: weather.sunrise_min,
        sunset_min: weather.sunset_min,
        accent_color: settings.get_or("clock_accent", "#FFD54F"),
        overlay_opacity: settings.get_u32("clock_opacity", 220).clamp(128, 255),
        weather,
        celestial: cel,
        optics: optics_data,
        stormglass: storm,
        space_weather,
    }
}
