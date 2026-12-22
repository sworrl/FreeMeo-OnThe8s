use std::sync::RwLock;
use std::time::{Duration, Instant};

use chrono::{Datelike, Local, Timelike};
use serde::{Deserialize, Serialize};
use serde_json::Value;
use tracing::warn;

use crate::celestial;

const FETCH_TTL: Duration = Duration::from_secs(600);
const RADAR_TTL: Duration = Duration::from_secs(300);
const QUAKE_TTL: Duration = Duration::from_secs(600);
const MAX_HOURLY: usize = 12;
const MAX_EXTENDED: usize = 5;
const MAX_FORECAST_PERIODS: usize = 6;
const MAX_ALERTS: usize = 8;
const MAX_QUAKES: usize = 8;
const MAX_RADAR_FRAMES: usize = 8;

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct HourlyPoint {
    pub label: String,
    pub temp_f: i32,
    pub condition: String,
    pub precip_prob: i32,
    pub icon_key: String,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct DailyForecast {
    pub day: String,
    pub condition: String,
    pub icon_key: String,
    pub high_f: i32,
    pub low_f: i32,
    pub precip_prob: i32,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct TomorrowForecast {
    pub day: String,
    pub condition: String,
    pub high_f: i32,
    pub low_f: i32,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct ForecastPeriod {
    pub name: String,
    pub short_forecast: String,
    pub detailed_forecast: String,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct RegionalObs {
    pub city: String,
    pub lat: f64,
    pub lon: f64,
    pub temp_f: i32,
    pub condition: String,
    pub icon_key: String,
    pub wind_dir: String,
    pub wind_mph: i32,
}

#[derive(Debug, Clone, Default, Serialize, Deserialize)]
pub struct AirQualityData {
    pub us_aqi: i32,
    pub category: String,
    pub pm2_5: f64,
    pub pm10: f64,
    pub ozone: f64,
    pub alder_pollen: f64,
    pub birch_pollen: f64,
    pub grass_pollen: f64,
    pub ragweed_pollen: f64,
}

#[derive(Debug, Clone, Default, Serialize, Deserialize)]
pub struct RadarData {
    pub host: String,
    pub past_paths: Vec<String>,
    pub nowcast_paths: Vec<String>,
    pub updated_at: i64,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct EarthquakeItem {
    pub magnitude: f64,
    pub place: String,
    pub depth_km: f64,
    pub time_ms: i64,
    pub lat: f64,
    pub lon: f64,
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
    pub feels_like_f: i32,
    pub dewpoint_f: i32,
    pub condition: String,
    pub icon_key: String,
    pub city: String,
    pub state: String,
    pub humidity_pct: i32,
    pub wind_mph: i32,
    pub wind_gust_mph: i32,
    pub wind_dir: String,
    pub pressure_hpa: f64,
    pub pressure_inhg: f64,
    pub pressure_trend: String,
    pub visibility_mi: f64,
    pub ceiling: String,
    pub uv_index: f64,
    pub precip_mm: f64,
    pub cloud_cover_high: i32,
    pub cloud_cover_low: i32,
    pub hourly: Vec<HourlyPoint>,
    pub extended: Vec<DailyForecast>,
    pub tomorrow: Option<TomorrowForecast>,
    pub forecast_periods: Vec<ForecastPeriod>,
    pub regional: Vec<RegionalObs>,
    pub regional_avg_temp_f: i32,
    pub air_quality: AirQualityData,
    pub radar: RadarData,
    pub earthquakes: Vec<EarthquakeItem>,
    pub sunrise_min: i32,
    pub sunset_min: i32,
    pub alerts: Vec<WeatherAlert>,
    pub fetched_at_ms: i64,
}

impl Default for WeatherSnapshot {
    fn default() -> Self {
        let now = Local::now();
        let offset = now.offset().local_minus_utc() / 60;
        let (sr, ss) = celestial::solar_times_local_minutes(40.7128, -74.0060, now.date_naive(), offset);
        Self {
            temp: String::new(),
            temp_f: 0.0,
            feels_like_f: 0,
            dewpoint_f: 0,
            condition: String::new(),
            icon_key: "No-Data.gif".into(),
            city: String::new(),
            state: String::new(),
            humidity_pct: 0,
            wind_mph: 0,
            wind_gust_mph: 0,
            wind_dir: String::new(),
            pressure_hpa: 1013.25,
            pressure_inhg: 29.92,
            pressure_trend: "steady".into(),
            visibility_mi: 10.0,
            ceiling: "Unlimited".into(),
            uv_index: 0.0,
            precip_mm: 0.0,
            cloud_cover_high: 0,
            cloud_cover_low: 0,
            hourly: Vec::new(),
            extended: Vec::new(),
            tomorrow: None,
            forecast_periods: Vec::new(),
            regional: Vec::new(),
            regional_avg_temp_f: 0,
            air_quality: AirQualityData::default(),
            radar: RadarData::default(),
            earthquakes: Vec::new(),
            sunrise_min: sr,
            sunset_min: ss,
            alerts: Vec::new(),
            fetched_at_ms: 0,
        }
    }
}

struct CacheEntry {
    fetched: Option<Instant>,
    radar_fetched: Option<Instant>,
    quakes_fetched: Option<Instant>,
    lat: f64,
    lon: f64,
    snap: WeatherSnapshot,
}

pub struct WeatherCache {
    inner: RwLock<CacheEntry>,
}

impl Default for WeatherCache {
    fn default() -> Self {
        Self {
            inner: RwLock::new(CacheEntry {
                fetched: None,
                radar_fetched: None,
                quakes_fetched: None,
                lat: 0.0,
                lon: 0.0,
                snap: WeatherSnapshot::default(),
            }),
        }
    }
}

impl WeatherCache {
    pub fn current(&self) -> WeatherSnapshot {
        self.inner
            .read()
            .map(|g| g.snap.clone())
            .unwrap_or_default()
    }

    pub async fn refresh_if_needed(
        &self,
        client: &reqwest::Client,
        lat: f64,
        lon: f64,
        force: bool,
    ) -> WeatherSnapshot {
        let lat = if lat.is_finite() { lat.clamp(-90.0, 90.0) } else { 40.7128 };
        let lon = if lon.is_finite() { lon.clamp(-180.0, 180.0) } else { -74.0060 };
        let (need_weather, need_radar, need_quakes, prev_pressure, mut snap) = {
            let guard = self.inner.read().ok();
            match guard {
                Some(g) => {
                    let same_loc = (g.lat - lat).abs() < 0.02 && (g.lon - lon).abs() < 0.02;
                    let nw = force
                        || !same_loc
                        || g.fetched.map(|t| t.elapsed() >= FETCH_TTL).unwrap_or(true);
                    let nr = force
                        || g.radar_fetched
                            .map(|t| t.elapsed() >= RADAR_TTL)
                            .unwrap_or(true);
                    let nq = force
                        || g.quakes_fetched
                            .map(|t| t.elapsed() >= QUAKE_TTL)
                            .unwrap_or(true);
                    (nw, nr, nq, g.snap.pressure_hpa, g.snap.clone())
                }
                None => (true, true, true, 1013.25, WeatherSnapshot::default()),
            }
        };

        if !need_weather && !need_radar && !need_quakes {
            return snap;
        }

        if need_weather {
            let now = Local::now();
            let offset_min = now.offset().local_minus_utc() / 60;
            let (sr_calc, ss_calc) =
                celestial::solar_times_local_minutes(lat, lon, now.date_naive(), offset_min);
            snap.sunrise_min = sr_calc;
            snap.sunset_min = ss_calc;

            let meteo_url = format!(
                "https://api.open-meteo.com/v1/forecast?latitude={lat:.4}&longitude={lon:.4}&current=temperature_2m,apparent_temperature,relative_humidity_2m,dew_point_2m,precipitation,weather_code,pressure_msl,wind_speed_10m,wind_gusts_10m,wind_direction_10m,cloud_cover_high,cloud_cover_low,is_day,uv_index&hourly=temperature_2m,weather_code,precipitation_probability,is_day&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,sunrise,sunset&temperature_unit=fahrenheit&wind_speed_unit=mph&timezone=auto&forecast_days=6"
            );

            match client
                .get(&meteo_url)
                .timeout(Duration::from_secs(12))
                .send()
                .await
            {
                Ok(resp) if resp.status().is_success() => {
                    if let Ok(json) = resp.json::<Value>().await {
                        apply_open_meteo(&mut snap, &json, now.hour() as usize, prev_pressure);
                    }
                }
                Ok(resp) => warn!("Open-Meteo HTTP {}", resp.status()),
                Err(e) => warn!("Open-Meteo fetch failed: {e}"),
            }

            if let Some((city, state, forecast_url)) = fetch_nws_points(client, lat, lon).await {
                snap.city = city;
                snap.state = state;
                if let Some(url) = forecast_url {
                    if let Some(periods) = fetch_nws_forecast(client, &url).await {
                        snap.forecast_periods = periods;
                    }
                }
            }

            if let Some(alerts) = fetch_nws_alerts(client, lat, lon).await {
                snap.alerts = alerts;
            }

            if let Some(reg) = fetch_regional_obs(client, lat, lon).await {
                if !reg.is_empty() {
                    let sum: i32 = reg.iter().map(|r| r.temp_f).sum();
                    snap.regional_avg_temp_f =
                        (sum as f64 / reg.len() as f64).round() as i32;
                    snap.regional = reg;
                }
            }

            if let Some(aq) = fetch_air_quality(client, lat, lon).await {
                snap.air_quality = aq;
            }
            snap.fetched_at_ms = chrono::Utc::now().timestamp_millis();
        }

        if need_radar {
            if let Some(radar) = fetch_rainviewer(client).await {
                snap.radar = radar;
            }
        }

        if need_quakes {
            if let Some(quakes) = fetch_earthquakes(client).await {
                snap.earthquakes = quakes;
            }
        }

        if let Ok(mut guard) = self.inner.write() {
            if need_weather {
                guard.fetched = Some(Instant::now());
                guard.lat = lat;
                guard.lon = lon;
            }
            if need_radar {
                guard.radar_fetched = Some(Instant::now());
            }
            if need_quakes {
                guard.quakes_fetched = Some(Instant::now());
            }
            guard.snap = snap.clone();
        }
        snap
    }
}

fn apply_open_meteo(snap: &mut WeatherSnapshot, json: &Value, current_hour: usize, prev_pressure: f64) {
    if let Some(cur) = json.get("current") {
        let is_day = cur.get("is_day").and_then(|v| v.as_i64()).unwrap_or(1) != 0;
        if let Some(t) = cur.get("temperature_2m").and_then(|v| v.as_f64()) {
            snap.temp_f = t;
            snap.temp = format!("{}", t.round() as i32);
        }
        if let Some(at) = cur.get("apparent_temperature").and_then(|v| v.as_f64()) {
            snap.feels_like_f = at.round() as i32;
        } else {
            snap.feels_like_f = snap.temp_f.round() as i32;
        }
        if let Some(rh) = cur.get("relative_humidity_2m").and_then(|v| v.as_f64()) {
            snap.humidity_pct = rh.round() as i32;
        }
        if let Some(dp) = cur.get("dew_point_2m").and_then(|v| v.as_f64()) {
            snap.dewpoint_f = dp.round() as i32;
        } else {
            snap.dewpoint_f = estimate_dewpoint_f(snap.temp_f, snap.humidity_pct as f64);
        }
        if let Some(p) = cur.get("pressure_msl").and_then(|v| v.as_f64()) {
            snap.pressure_trend = compute_pressure_trend(prev_pressure, p).to_string();
            snap.pressure_hpa = p;
            snap.pressure_inhg = ((p * 0.029529983) * 100.0).round() / 100.0;
        }
        if let Some(pr) = cur.get("precipitation").and_then(|v| v.as_f64()) {
            snap.precip_mm = pr;
        }
        if let Some(ws) = cur.get("wind_speed_10m").and_then(|v| v.as_f64()) {
            snap.wind_mph = ws.round() as i32;
        }
        if let Some(wg) = cur.get("wind_gusts_10m").and_then(|v| v.as_f64()) {
            snap.wind_gust_mph = wg.round() as i32;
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
        if let Some(uv) = cur.get("uv_index").and_then(|v| v.as_f64()) {
            snap.uv_index = (uv * 10.0).round() / 10.0;
        }
        if let Some(code) = cur.get("weather_code").and_then(|v| v.as_i64()) {
            snap.condition = wmo_condition(code as i32).to_string();
            snap.icon_key = condition_to_icon_gif(code as i32, is_day).to_string();
            snap.visibility_mi = match code {
                45 | 48 => 1.5,
                65 | 75 | 95 | 96 | 99 => 3.0,
                51..=63 | 71..=73 | 80..=86 => 6.0,
                _ => 10.0,
            };
            snap.ceiling = if snap.cloud_cover_low >= 75 {
                "2500 ft".into()
            } else if snap.cloud_cover_low >= 45 {
                "5500 ft".into()
            } else {
                "Unlimited".into()
            };
        }
    }

    if let (Some(times), Some(temps), Some(codes)) = (
        json.pointer("/hourly/time").and_then(|v| v.as_array()),
        json.pointer("/hourly/temperature_2m").and_then(|v| v.as_array()),
        json.pointer("/hourly/weather_code").and_then(|v| v.as_array()),
    ) {
        let pops = json
            .pointer("/hourly/precipitation_probability")
            .and_then(|v| v.as_array());
        let days = json.pointer("/hourly/is_day").and_then(|v| v.as_array());
        let mut points = Vec::with_capacity(MAX_HOURLY);
        for offset in 0..MAX_HOURLY {
            let idx = current_hour + offset;
            if idx >= times.len() || idx >= temps.len() {
                break;
            }
            let h = idx % 24;
            let temp_f = temps[idx].as_f64().unwrap_or(0.0).round() as i32;
            let code = codes.get(idx).and_then(|v| v.as_i64()).unwrap_or(0) as i32;
            let pop = pops
                .and_then(|a| a.get(idx))
                .and_then(|v| v.as_i64())
                .unwrap_or(0) as i32;
            let is_day = days
                .and_then(|a| a.get(idx))
                .and_then(|v| v.as_i64())
                .unwrap_or(if (7..=17).contains(&h) { 1 } else { 0 })
                != 0;
            points.push(HourlyPoint {
                label: format_hour_label(h as u32),
                temp_f,
                condition: wmo_condition(code).to_string(),
                precip_prob: pop,
                icon_key: condition_to_icon_gif(code, is_day).to_string(),
            });
        }
        if !points.is_empty() {
            snap.hourly = points;
        }
    }

    if let Some(daily) = json.get("daily") {
        if let Some(sr_str) = daily.pointer("/sunrise/0").and_then(|v| v.as_str()) {
            if let Some(min) = parse_iso_hhmm_to_min(sr_str) {
                snap.sunrise_min = min;
            }
        }
        if let Some(ss_str) = daily.pointer("/sunset/0").and_then(|v| v.as_str()) {
            if let Some(min) = parse_iso_hhmm_to_min(ss_str) {
                snap.sunset_min = min;
            }
        }
        let day_names = ["SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT"];
        let base_wd = Local::now().weekday().num_days_from_sunday() as usize;
        let mut ext = Vec::with_capacity(MAX_EXTENDED);
        for i in 1..=MAX_EXTENDED {
            if let (Some(hi), Some(lo), Some(code)) = (
                daily
                    .pointer(&format!("/temperature_2m_max/{i}"))
                    .and_then(|v| v.as_f64()),
                daily
                    .pointer(&format!("/temperature_2m_min/{i}"))
                    .and_then(|v| v.as_f64()),
                daily
                    .pointer(&format!("/weather_code/{i}"))
                    .and_then(|v| v.as_i64()),
            ) {
                let pop = daily
                    .pointer(&format!("/precipitation_probability_max/{i}"))
                    .and_then(|v| v.as_i64())
                    .unwrap_or(0) as i32;
                let day_lbl = day_names[(base_wd + i) % 7].to_string();
                ext.push(DailyForecast {
                    day: day_lbl.clone(),
                    condition: wmo_condition(code as i32).to_uppercase(),
                    icon_key: condition_to_icon_gif(code as i32, true).to_string(),
                    high_f: hi.round() as i32,
                    low_f: lo.round() as i32,
                    precip_prob: pop,
                });
                if i == 1 {
                    snap.tomorrow = Some(TomorrowForecast {
                        day: day_lbl,
                        condition: wmo_condition(code as i32).to_uppercase(),
                        high_f: hi.round() as i32,
                        low_f: lo.round() as i32,
                    });
                }
            }
        }
        if !ext.is_empty() {
            snap.extended = ext;
        }
    }
}

async fn fetch_nws_points(
    client: &reqwest::Client,
    lat: f64,
    lon: f64,
) -> Option<(String, String, Option<String>)> {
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
    let forecast_url = val
        .pointer("/properties/forecast")
        .and_then(|v| v.as_str())
        .map(String::from);
    Some((city, state, forecast_url))
}

async fn fetch_nws_forecast(client: &reqwest::Client, url: &str) -> Option<Vec<ForecastPeriod>> {
    let resp = client
        .get(url)
        .header("User-Agent", "FreeMeoOnThe8s/9.6 (FalconTechnix)")
        .timeout(Duration::from_secs(8))
        .send()
        .await
        .ok()?;
    if !resp.status().is_success() {
        return None;
    }
    let val = resp.json::<Value>().await.ok()?;
    let arr = val.pointer("/properties/periods")?.as_array()?;
    let periods = arr
        .iter()
        .take(MAX_FORECAST_PERIODS)
        .filter_map(|p| {
            Some(ForecastPeriod {
                name: p.get("name")?.as_str()?.to_string(),
                short_forecast: p
                    .get("shortForecast")
                    .and_then(|v| v.as_str())
                    .unwrap_or("")
                    .to_string(),
                detailed_forecast: p
                    .get("detailedForecast")
                    .and_then(|v| v.as_str())
                    .unwrap_or("")
                    .to_string(),
            })
        })
        .collect();
    Some(periods)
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
        .take(MAX_ALERTS)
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

async fn fetch_regional_obs(
    client: &reqwest::Client,
    lat: f64,
    lon: f64,
) -> Option<Vec<RegionalObs>> {
    // Use curated mid-Atlantic / Appalachian / Ohio Valley hubs near Cassville WV,
    // or offset radial sample cities if configured elsewhere.
    let hubs: Vec<(&str, f64, f64)> = if (lat - 39.7).abs() < 3.0 && (lon + 80.1).abs() < 3.5 {
        vec![
            ("Morgantown", 39.6295, -79.9559),
            ("Pittsburgh", 40.4406, -79.9959),
            ("Charleston", 38.3498, -81.6326),
            ("Clarksburg", 39.2806, -80.3445),
            ("Wheeling", 40.0640, -80.7209),
            ("Columbus", 39.9612, -82.9988),
            ("Cleveland", 41.4993, -81.6944),
            ("Washington", 38.9072, -77.0369),
        ]
    } else {
        vec![
            ("North", lat + 1.0, lon),
            ("Northeast", lat + 0.8, lon + 0.9),
            ("East", lat, lon + 1.2),
            ("Southeast", lat - 0.8, lon + 0.9),
            ("South", lat - 1.0, lon),
            ("Southwest", lat - 0.8, lon - 0.9),
            ("West", lat, lon - 1.2),
            ("Northwest", lat + 0.8, lon - 0.9),
        ]
    };

    let lats = hubs
        .iter()
        .map(|h| format!("{:.4}", h.1))
        .collect::<Vec<_>>()
        .join(",");
    let lons = hubs
        .iter()
        .map(|h| format!("{:.4}", h.2))
        .collect::<Vec<_>>()
        .join(",");
    let url = format!(
        "https://api.open-meteo.com/v1/forecast?latitude={lats}&longitude={lons}&current=temperature_2m,weather_code,wind_speed_10m,wind_direction_10m,is_day&temperature_unit=fahrenheit&wind_speed_unit=mph"
    );
    let resp = client
        .get(&url)
        .timeout(Duration::from_secs(10))
        .send()
        .await
        .ok()?;
    if !resp.status().is_success() {
        return None;
    }
    let val = resp.json::<Value>().await.ok()?;
    let arr = val.as_array()?;
    let mut out = Vec::new();
    for (i, item) in arr.iter().enumerate() {
        let Some((name, hlat, hlon)) = hubs.get(i) else {
            break;
        };
        let Some(cur) = item.get("current") else {
            continue;
        };
        let temp_f = cur
            .get("temperature_2m")
            .and_then(|v| v.as_f64())
            .unwrap_or(0.0)
            .round() as i32;
        let code = cur.get("weather_code").and_then(|v| v.as_i64()).unwrap_or(0) as i32;
        let is_day = cur.get("is_day").and_then(|v| v.as_i64()).unwrap_or(1) != 0;
        let ws = cur
            .get("wind_speed_10m")
            .and_then(|v| v.as_f64())
            .unwrap_or(0.0)
            .round() as i32;
        let wd = cur
            .get("wind_direction_10m")
            .and_then(|v| v.as_f64())
            .unwrap_or(0.0);
        out.push(RegionalObs {
            city: (*name).to_string(),
            lat: *hlat,
            lon: *hlon,
            temp_f,
            condition: wmo_condition(code).to_string(),
            icon_key: condition_to_icon_gif(code, is_day).to_string(),
            wind_dir: degrees_to_cardinal(wd).to_string(),
            wind_mph: ws,
        });
    }
    Some(out)
}

async fn fetch_air_quality(
    client: &reqwest::Client,
    lat: f64,
    lon: f64,
) -> Option<AirQualityData> {
    let url = format!(
        "https://air-quality-api.open-meteo.com/v1/air-quality?latitude={lat:.4}&longitude={lon:.4}&current=us_aqi,pm2_5,pm10,ozone,alder_pollen,birch_pollen,grass_pollen,ragweed_pollen"
    );
    let resp = client
        .get(&url)
        .timeout(Duration::from_secs(10))
        .send()
        .await
        .ok()?;
    if !resp.status().is_success() {
        return None;
    }
    let val = resp.json::<Value>().await.ok()?;
    let cur = val.get("current")?;
    let aqi = cur.get("us_aqi").and_then(|v| v.as_i64()).unwrap_or(0) as i32;
    let cat = if aqi <= 50 {
        "Good"
    } else if aqi <= 100 {
        "Moderate"
    } else if aqi <= 150 {
        "Sensitive"
    } else if aqi <= 200 {
        "Unhealthy"
    } else if aqi <= 300 {
        "Very Unhealthy"
    } else {
        "Hazardous"
    };
    Some(AirQualityData {
        us_aqi: aqi,
        category: cat.to_string(),
        pm2_5: round1(cur.get("pm2_5").and_then(|v| v.as_f64()).unwrap_or(0.0)),
        pm10: round1(cur.get("pm10").and_then(|v| v.as_f64()).unwrap_or(0.0)),
        ozone: round1(cur.get("ozone").and_then(|v| v.as_f64()).unwrap_or(0.0)),
        alder_pollen: round1(cur.get("alder_pollen").and_then(|v| v.as_f64()).unwrap_or(0.0)),
        birch_pollen: round1(cur.get("birch_pollen").and_then(|v| v.as_f64()).unwrap_or(0.0)),
        grass_pollen: round1(cur.get("grass_pollen").and_then(|v| v.as_f64()).unwrap_or(0.0)),
        ragweed_pollen: round1(cur.get("ragweed_pollen").and_then(|v| v.as_f64()).unwrap_or(0.0)),
    })
}

async fn fetch_rainviewer(client: &reqwest::Client) -> Option<RadarData> {
    let resp = client
        .get("https://api.rainviewer.com/public/weather-maps.json")
        .timeout(Duration::from_secs(10))
        .send()
        .await
        .ok()?;
    if !resp.status().is_success() {
        return None;
    }
    let val = resp.json::<Value>().await.ok()?;
    let host = val.get("host").and_then(|v| v.as_str())?.to_string();
    let past_paths = val
        .pointer("/radar/past")
        .and_then(|v| v.as_array())
        .map(|a| {
            a.iter()
                .rev()
                .take(MAX_RADAR_FRAMES)
                .filter_map(|x| x.get("path").and_then(|p| p.as_str()).map(String::from))
                .collect::<Vec<_>>()
                .into_iter()
                .rev()
                .collect::<Vec<_>>()
        })
        .unwrap_or_default();
    let nowcast_paths = val
        .pointer("/radar/nowcast")
        .and_then(|v| v.as_array())
        .map(|a| {
            a.iter()
                .take(MAX_RADAR_FRAMES)
                .filter_map(|x| x.get("path").and_then(|p| p.as_str()).map(String::from))
                .collect::<Vec<_>>()
        })
        .unwrap_or_default();
    let updated_at = val
        .get("generated")
        .and_then(|v| v.as_i64())
        .unwrap_or(0);
    Some(RadarData {
        host,
        past_paths,
        nowcast_paths,
        updated_at,
    })
}

async fn fetch_earthquakes(client: &reqwest::Client) -> Option<Vec<EarthquakeItem>> {
    let resp = client
        .get("https://earthquake.usgs.gov/earthquakes/feed/v1.0/summary/2.5_day.geojson")
        .timeout(Duration::from_secs(10))
        .send()
        .await
        .ok()?;
    if !resp.status().is_success() {
        return None;
    }
    let val = resp.json::<Value>().await.ok()?;
    let features = val.get("features")?.as_array()?;
    let quakes = features
        .iter()
        .take(MAX_QUAKES)
        .filter_map(|f| {
            let p = f.get("properties")?;
            let coords = f.pointer("/geometry/coordinates")?.as_array()?;
            Some(EarthquakeItem {
                magnitude: round1(p.get("mag").and_then(|v| v.as_f64()).unwrap_or(0.0)),
                place: p
                    .get("place")
                    .and_then(|v| v.as_str())
                    .unwrap_or("Unknown")
                    .to_string(),
                depth_km: round1(coords.get(2).and_then(|v| v.as_f64()).unwrap_or(0.0)),
                time_ms: p.get("time").and_then(|v| v.as_i64()).unwrap_or(0),
                lon: coords.first().and_then(|v| v.as_f64()).unwrap_or(0.0),
                lat: coords.get(1).and_then(|v| v.as_f64()).unwrap_or(0.0),
            })
        })
        .collect();
    Some(quakes)
}

pub fn compute_pressure_trend(prev_hpa: f64, current_hpa: f64) -> &'static str {
    let diff = current_hpa - prev_hpa;
    if diff > 0.35 {
        "rising"
    } else if diff < -0.35 {
        "falling"
    } else {
        "steady"
    }
}

pub fn estimate_dewpoint_f(temp_f: f64, rh_pct: f64) -> i32 {
    let temp_c = (temp_f - 32.0) * 5.0 / 9.0;
    let rh = rh_pct.clamp(1.0, 100.0);
    let dp_c = temp_c - (100.0 - rh) / 5.0;
    (dp_c * 9.0 / 5.0 + 32.0).round() as i32
}

/// Maps WMO weather code + day flag to an exact bundled GIF in
/// `assets/onthe8s/images/icons/current-conditions/`.
pub fn condition_to_icon_gif(code: i32, is_day: bool) -> &'static str {
    match code {
        0 => {
            if is_day {
                "Sunny.gif"
            } else {
                "Clear.gif"
            }
        }
        1 => {
            if is_day {
                "Partly-Clear.gif"
            } else {
                "Mostly-Clear.gif"
            }
        }
        2 => "Partly-Cloudy.gif",
        3 => "Cloudy.gif",
        45 | 48 => "Fog.gif",
        51 | 53 | 55 => "Shower.gif",
        56 | 57 | 66 | 67 => "Freezing-Rain.gif",
        61 | 63 | 65 => "Rain.gif",
        71 | 73 | 77 => "Light-Snow.gif",
        75 => "Heavy-Snow.gif",
        80..=82 => "Shower.gif",
        85 | 86 => "Blowing-Snow.gif",
        95 => {
            if is_day {
                "Scattered-Thunderstorms-Day.gif"
            } else {
                "Scattered-Thunderstorms-Night.gif"
            }
        }
        96 | 99 => "Thunderstorm.gif",
        _ => "Mostly-Cloudy.gif",
    }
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

fn round1(v: f64) -> f64 {
    (v * 10.0).round() / 10.0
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
        80..=82 => "Rain Showers",
        85 | 86 => "Snow Showers",
        95 => "Thunderstorm",
        96 | 99 => "Severe Thunderstorm",
        _ => "Cloudy",
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn dewpoint_and_pressure_trend_helpers() {
        assert_eq!(estimate_dewpoint_f(50.0, 100.0), 50);
        assert!(estimate_dewpoint_f(70.0, 40.0) < 55);
        assert_eq!(compute_pressure_trend(1013.0, 1014.2), "rising");
        assert_eq!(compute_pressure_trend(1013.0, 1012.1), "falling");
        assert_eq!(compute_pressure_trend(1013.0, 1013.1), "steady");
    }

    #[test]
    fn icon_gif_mapping_uses_bundled_names() {
        assert_eq!(condition_to_icon_gif(0, true), "Sunny.gif");
        assert_eq!(condition_to_icon_gif(0, false), "Clear.gif");
        assert_eq!(condition_to_icon_gif(45, true), "Fog.gif");
        assert_eq!(condition_to_icon_gif(63, true), "Rain.gif");
        assert_eq!(condition_to_icon_gif(75, false), "Heavy-Snow.gif");
        assert_eq!(condition_to_icon_gif(96, true), "Thunderstorm.gif");
    }
}
