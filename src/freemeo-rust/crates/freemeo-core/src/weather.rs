use std::sync::RwLock;
use std::time::{Duration, Instant};

use chrono::{Datelike, Local, Timelike};
use serde::{Deserialize, Serialize};
use serde_json::Value;
use tracing::warn;

use crate::celestial;

const FETCH_TTL: Duration = Duration::from_secs(600);

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct HourlyPoint {
    pub label: String,
    pub temp_f: i32,
    pub condition: String,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct TomorrowForecast {
    pub day: String,
    pub condition: String,
    pub high_f: i32,
    pub low_f: i32,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct WeatherAlert {
    pub event: String,
    pub severity: String,
    pub headline: String,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct WeatherSnapshot {
    pub temp: String,
    pub temp_f: f64,
    pub condition: String,
    pub city: String,
    pub state: String,
    pub humidity_pct: i32,
    pub wind_mph: i32,
    pub wind_dir: String,
    pub pressure_hpa: f64,
    pub precip_mm: f64,
    pub cloud_cover_high: i32,
    pub cloud_cover_low: i32,
    pub hourly: Vec<HourlyPoint>,
    pub tomorrow: Option<TomorrowForecast>,
    pub sunrise_min: i32,
    pub sunset_min: i32,
    pub alerts: Vec<WeatherAlert>,
    pub fetched_at_ms: i64,
}

impl Default for WeatherSnapshot {
    fn default() -> Self {
        let now = Local::now();
        let offset = now.offset().local_minus_utc() / 60;
        let (sr, ss) = celestial::solar_times_local_minutes(39.7033, -80.0682, now.date_naive(), offset);
        Self {
            temp: String::new(),
            temp_f: 0.0,
            condition: String::new(),
            city: String::new(),
            state: String::new(),
            humidity_pct: 0,
            wind_mph: 0,
            wind_dir: String::new(),
            pressure_hpa: 1013.25,
            precip_mm: 0.0,
            cloud_cover_high: 0,
            cloud_cover_low: 0,
            hourly: Vec::new(),
            tomorrow: None,
            sunrise_min: sr,
            sunset_min: ss,
            alerts: Vec::new(),
            fetched_at_ms: 0,
        }
    }
}

pub struct WeatherCache {
    inner: RwLock<(Option<Instant>, f64, f64, WeatherSnapshot)>,
}

impl Default for WeatherCache {
    fn default() -> Self {
        Self {
            inner: RwLock::new((None, 0.0, 0.0, WeatherSnapshot::default())),
        }
    }
}

impl WeatherCache {
    pub fn current(&self) -> WeatherSnapshot {
        self.inner
            .read()
            .map(|g| g.3.clone())
            .unwrap_or_default()
    }

    pub async fn refresh_if_needed(
        &self,
        client: &reqwest::Client,
        lat: f64,
        lon: f64,
        force: bool,
    ) -> WeatherSnapshot {
        if !force {
            if let Ok(guard) = self.inner.read() {
                if let Some(ts) = guard.0 {
                    let same_loc = (guard.1 - lat).abs() < 0.02 && (guard.2 - lon).abs() < 0.02;
                    if same_loc && ts.elapsed() < FETCH_TTL {
                        return guard.3.clone();
                    }
                }
            }
        }

        let mut snap = self.current();
        let now = Local::now();
        let offset_min = now.offset().local_minus_utc() / 60;
        let (sr_calc, ss_calc) =
            celestial::solar_times_local_minutes(lat, lon, now.date_naive(), offset_min);
        snap.sunrise_min = sr_calc;
        snap.sunset_min = ss_calc;

        let meteo_url = format!(
            "https://api.open-meteo.com/v1/forecast?latitude={lat:.4}&longitude={lon:.4}&current=temperature_2m,relative_humidity_2m,precipitation,weather_code,pressure_msl,wind_speed_10m,wind_direction_10m,cloud_cover_high,cloud_cover_low&hourly=temperature_2m,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset&temperature_unit=fahrenheit&wind_speed_unit=mph&timezone=auto&forecast_days=2"
        );

        match client
            .get(&meteo_url)
            .timeout(Duration::from_secs(12))
            .send()
            .await
        {
            Ok(resp) if resp.status().is_success() => {
                if let Ok(json) = resp.json::<Value>().await {
                    apply_open_meteo(&mut snap, &json, now.hour() as usize);
                }
            }
            Ok(resp) => warn!("Open-Meteo HTTP {}", resp.status()),
            Err(e) => warn!("Open-Meteo fetch failed: {e}"),
        }

        if snap.city.is_empty() || force {
            if let Some((city, state)) = fetch_nws_location(client, lat, lon).await {
                snap.city = city;
                snap.state = state;
            }
        }

        if let Some(alerts) = fetch_nws_alerts(client, lat, lon).await {
            snap.alerts = alerts;
        }

        snap.fetched_at_ms = chrono::Utc::now().timestamp_millis();
        if let Ok(mut guard) = self.inner.write() {
            *guard = (Some(Instant::now()), lat, lon, snap.clone());
        }
        snap
    }
}

fn apply_open_meteo(snap: &mut WeatherSnapshot, json: &Value, current_hour: usize) {
    if let Some(cur) = json.get("current") {
        if let Some(t) = cur.get("temperature_2m").and_then(|v| v.as_f64()) {
            snap.temp_f = t;
            snap.temp = format!("{}", t.round() as i32);
        }
        if let Some(rh) = cur.get("relative_humidity_2m").and_then(|v| v.as_f64()) {
            snap.humidity_pct = rh.round() as i32;
        }
        if let Some(p) = cur.get("pressure_msl").and_then(|v| v.as_f64()) {
            snap.pressure_hpa = p;
        }
        if let Some(pr) = cur.get("precipitation").and_then(|v| v.as_f64()) {
            snap.precip_mm = pr;
        }
        if let Some(ws) = cur.get("wind_speed_10m").and_then(|v| v.as_f64()) {
            snap.wind_mph = ws.round() as i32;
        }
        if let Some(wd) = cur.get("wind_direction_10m").and_then(|v| v.as_f64()) {
            snap.wind_dir = degrees_to_cardinal(wd).to_string();
        }
        if let Some(ch) = cur.get("cloud_cover_high").and_then(|v| v.as_f64()) {
            snap.cloud_cover_high = ch.round() as i32;
        }
        if let Some(cl) = cur.get("cloud_cover_low").and_then(|v| v.as_f64()) {
            snap.cloud_cover_low = cl.round() as i32;
        }
        if let Some(code) = cur.get("weather_code").and_then(|v| v.as_i64()) {
            snap.condition = wmo_condition(code as i32).to_string();
        }
    }

    if let (Some(times), Some(temps), Some(codes)) = (
        json.pointer("/hourly/time").and_then(|v| v.as_array()),
        json.pointer("/hourly/temperature_2m")
            .and_then(|v| v.as_array()),
        json.pointer("/hourly/weather_code")
            .and_then(|v| v.as_array()),
    ) {
        let mut points = Vec::new();
        for offset in 0..8 {
            let idx = current_hour + offset;
            if idx >= times.len() || idx >= temps.len() {
                break;
            }
            let h = idx % 24;
            let label = format_hour_label(h as u32);
            let temp_f = temps[idx].as_f64().unwrap_or(0.0).round() as i32;
            let code = codes.get(idx).and_then(|v| v.as_i64()).unwrap_or(0) as i32;
            points.push(HourlyPoint {
                label,
                temp_f,
                condition: wmo_condition(code).to_string(),
            });
        }
        if !points.is_empty() {
            snap.hourly = points;
        }
    }

    if let Some(daily) = json.get("daily") {
        if let Some(sr_str) = daily
            .pointer("/sunrise/0")
            .and_then(|v| v.as_str())
        {
            if let Some(min) = parse_iso_hhmm_to_min(sr_str) {
                snap.sunrise_min = min;
            }
        }
        if let Some(ss_str) = daily
            .pointer("/sunset/0")
            .and_then(|v| v.as_str())
        {
            if let Some(min) = parse_iso_hhmm_to_min(ss_str) {
                snap.sunset_min = min;
            }
        }
        if let (Some(hi), Some(lo), Some(code)) = (
            daily.pointer("/temperature_2m_max/1").and_then(|v| v.as_f64()),
            daily.pointer("/temperature_2m_min/1").and_then(|v| v.as_f64()),
            daily.pointer("/weather_code/1").and_then(|v| v.as_i64()),
        ) {
            let tomorrow_wd = (Local::now().weekday().num_days_from_sunday() + 1) % 7;
            let day_names = ["SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"];
            snap.tomorrow = Some(TomorrowForecast {
                day: day_names[tomorrow_wd as usize].to_string(),
                condition: wmo_condition(code as i32).to_uppercase(),
                high_f: hi.round() as i32,
                low_f: lo.round() as i32,
            });
        }
    }
}

async fn fetch_nws_location(client: &reqwest::Client, lat: f64, lon: f64) -> Option<(String, String)> {
    let url = format!("https://api.weather.gov/points/{lat:.4},{lon:.4}");
    let resp = client
        .get(&url)
        .header("User-Agent", "FreeMeoOnThe8s/9.6 (FalconTechnix)")
        .timeout(Duration::from_secs(8))
        .send()
        .await
        .ok()?;
    if !resp.status().is_success() {
        return None;
    }
    let val = resp.json::<Value>().await.ok()?;
    let city = val
        .pointer("/properties/relativeLocation/properties/city")
        .and_then(|v| v.as_str())?
        .to_string();
    let state = val
        .pointer("/properties/relativeLocation/properties/state")
        .and_then(|v| v.as_str())?
        .to_string();
    Some((city, state))
}

async fn fetch_nws_alerts(
    client: &reqwest::Client,
    lat: f64,
    lon: f64,
) -> Option<Vec<WeatherAlert>> {
    let url = format!("https://api.weather.gov/alerts/active?point={lat:.4},{lon:.4}");
    let resp = client
        .get(&url)
        .header("User-Agent", "FreeMeoOnThe8s/9.6 (FalconTechnix)")
        .timeout(Duration::from_secs(8))
        .send()
        .await
        .ok()?;
    if !resp.status().is_success() {
        return None;
    }
    let val = resp.json::<Value>().await.ok()?;
    let features = val.get("features")?.as_array()?;
    let alerts = features
        .iter()
        .filter_map(|f| {
            let p = f.get("properties")?;
            Some(WeatherAlert {
                event: p.get("event")?.as_str()?.to_string(),
                severity: p
                    .get("severity")
                    .and_then(|v| v.as_str())
                    .unwrap_or("Unknown")
                    .to_string(),
                headline: p
                    .get("headline")
                    .and_then(|v| v.as_str())
                    .unwrap_or("")
                    .to_string(),
            })
        })
        .collect();
    Some(alerts)
}

fn parse_iso_hhmm_to_min(s: &str) -> Option<i32> {
    let time_part = s.split('T').nth(1)?;
    let mut parts = time_part.split(':');
    let h: i32 = parts.next()?.parse().ok()?;
    let m: i32 = parts.next()?.parse().ok()?;
    Some((h * 60 + m).clamp(0, 1439))
}

fn format_hour_label(h: u32) -> String {
    match h {
        0 => "12A".into(),
        1..=11 => format!("{h}A"),
        12 => "12P".into(),
        _ => format!("{}P", h - 12),
    }
}

pub fn degrees_to_cardinal(deg: f64) -> &'static str {
    const DIRS: [&str; 16] = [
        "N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW",
        "NW", "NNW",
    ];
    let idx = (((deg % 360.0) + 360.0) % 360.0 / 22.5).round() as usize % 16;
    DIRS[idx]
}

pub fn wmo_condition(code: i32) -> &'static str {
    match code {
        0 => "Clear",
        1 => "Mostly Clear",
        2 => "Partly Cloudy",
        3 => "Overcast",
        45 | 48 => "Fog",
        51 | 53 | 55 => "Drizzle",
        56 | 57 => "Freezing Drizzle",
        61 | 63 | 65 => "Rain",
        66 | 67 => "Freezing Rain",
        71 | 73 | 75 | 77 => "Snow",
        80 | 81 | 82 => "Rain Showers",
        85 | 86 => "Snow Showers",
        95 => "Thunderstorm",
        96 | 99 => "Severe Thunderstorm",
        _ => "Cloudy",
    }
}
