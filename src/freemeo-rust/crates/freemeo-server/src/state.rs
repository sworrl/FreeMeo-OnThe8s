use std::path::PathBuf;
use std::sync::Arc;
use std::time::{Duration, Instant};

use chrono::{Local, Timelike};
use freemeo_core::config::SettingsStore;
use freemeo_core::host::HostManager;
use freemeo_core::music::MusicController;
use freemeo_core::pairing::PairingManager;
use freemeo_core::photos::{DisplayMode, PhotoManager};
use freemeo_core::plugins::PluginManager;
use freemeo_core::space_weather::SpaceWeatherCache;
use freemeo_core::voice::{SpeakTrigger, VoiceEngine};
use freemeo_core::weather::WeatherCache;
use tracing::{info, warn};

#[derive(Debug, Clone)]
pub struct ServerConfig {
    pub assets_dir: PathBuf,
    pub data_dir: PathBuf,
    pub photos_dir: PathBuf,
    pub device_seed: String,
    pub api_port: u16,
    pub display_port: u16,
}

pub struct AppState {
    pub cfg: ServerConfig,
    pub settings: SettingsStore,
    pub weather: WeatherCache,
    pub space_weather: SpaceWeatherCache,
    pub voice: VoiceEngine,
    pub plugins: PluginManager,
    pub photos: PhotoManager,
    pub pairing: PairingManager,
    pub music: MusicController,
    pub host: HostManager,
    pub http: reqwest::Client,
    pub started_at: Instant,
}

impl AppState {
    pub fn init(cfg: ServerConfig) -> freemeo_core::Result<Arc<Self>> {
        let settings = SettingsStore::open(&cfg.data_dir)?;
        if settings.get("voice_muted").is_none() {
            let _ = settings.set("voice_muted", "false");
        }
        if settings.get("tts_enabled").is_none() {
            let _ = settings.set("tts_enabled", "true");
        }
        let plugins = PluginManager::load(&cfg.assets_dir, &cfg.data_dir)?;
        let photos = PhotoManager::open_with_cache(&cfg.photos_dir, cfg.data_dir.join("photo_cache"))?;
        let pairing = PairingManager::open(&cfg.data_dir, &cfg.device_seed)?;
        let music = MusicController::from_settings(&settings);
        let host = HostManager::open(&cfg.data_dir)?;
        let voice = VoiceEngine::new();
        voice.set_muted(settings.is_truthy("voice_muted"));

        let manifest_path = cfg.assets_dir.join("voice_manifest_v4.json");
        if manifest_path.exists() {
            match voice.load_manifest(&manifest_path) {
                Ok(n) => info!("Loaded Allen lexicon: {n} phrases"),
                Err(e) => warn!("Failed to load voice manifest: {e}"),
            }
        }
        let voice_dir = cfg.assets_dir.join("voice");
        if voice_dir.is_dir() {
            let mp3s = voice.set_voice_dir(&voice_dir);
            info!("Loaded Allen voice MP3s: {mp3s}");
        }

        let http = reqwest::Client::builder()
            .pool_max_idle_per_host(2)
            .pool_idle_timeout(Duration::from_secs(30))
            .timeout(Duration::from_secs(12))
            .build()
            .unwrap_or_default();

        Ok(Arc::new(Self {
            cfg,
            settings,
            weather: WeatherCache::default(),
            space_weather: SpaceWeatherCache::default(),
            voice,
            plugins,
            photos,
            pairing,
            music,
            host,
            http,
            started_at: Instant::now(),
        }))
    }

    pub fn spawn_background_tasks(self: &Arc<Self>) {
        // Initial + periodic weather refresh (every 10 min)
        let s = self.clone();
        tokio::spawn(async move {
            loop {
                if s.settings.get_or("location_mode", "auto") == "auto"
                    && !s.settings.is_truthy("location_detected")
                {
                    if let Some((det_lat, det_lon)) = detect_ip_location(&s.http).await {
                        let _ = s.settings.set("lat", &format!("{det_lat:.4}"));
                        let _ = s.settings.set("lon", &format!("{det_lon:.4}"));
                        let _ = s.settings.set("location_detected", "true");
                        info!("Auto-detected frame location via IP: {det_lat:.4}, {det_lon:.4}");
                    }
                }
                let lat = s.settings.get_f64("lat", 40.7128);
                let lon = s.settings.get_f64("lon", -74.0060);
                let _ = s.weather.refresh_if_needed(&s.http, lat, lon, false).await;
                let _ = s.space_weather.fetch(&s.http).await;
                tokio::time::sleep(Duration::from_secs(600)).await;
            }
        });

        // Initial + periodic plugin refresh (every 5 min check)
        let s = self.clone();
        tokio::spawn(async move {
            tokio::time::sleep(Duration::from_millis(250)).await;
            loop {
                for id in s.plugins.list_ids() {
                    let _ = s.plugins.refresh_plugin(&id, &s.http, &s.settings).await;
                }
                tokio::time::sleep(Duration::from_secs(300)).await;
            }
        });

        // 1-second v9.5.3 PhotoFrameController scheduler:
        // - Advances slideshow every photo_duration sec while in PHOTO mode
        // - Switches PHOTO -> WEATHER at :x8 (seconds 0..4) and speaks Allen intro
        // - Enforces WEATHER -> PHOTO fallback (>120s when min%10 in 1..=6, or >=300s)
        let s = self.clone();
        tokio::spawn(async move {
            let mut last_ot8_min = 99u32;
            loop {
                tokio::time::sleep(Duration::from_secs(1)).await;
                let photos_enabled = s.settings.is_truthy("photos_enabled");
                let photo_count = s.photos.count();
                if !photos_enabled || photo_count == 0 {
                    continue;
                }
                let raw_dur = s.settings.get_f64("photo_duration", 15.0);
                let dur_sec = if raw_dur.is_finite() {
                    raw_dur.round().clamp(5.0, 3600.0) as u64
                } else {
                    15
                };
                let now = Local::now();
                let m = now.minute();
                let sec = now.second();
                match s.photos.mode() {
                    DisplayMode::Photo => {
                        let _ = s.photos.advance_if_due(Duration::from_secs(dur_sec));
                        if m % 10 == 8 && sec < 5 && m != last_ot8_min {
                            last_ot8_min = m;
                            s.photos.set_mode(DisplayMode::Weather);
                            let night = s.photos.is_night_mode();
                            let muted = s.settings.is_truthy("voice_muted");
                            let quiet = freemeo_core::voice::is_quiet_hours_now(&s.settings);
                            if !night && !muted && !quiet {
                                s.voice.set_muted(false);
                                let outcome = s.voice.speak(
                                    "Now it's time for your Local on the 8's",
                                    SpeakTrigger::WeatherCycle,
                                    &s.settings,
                                );
                                if outcome.accepted {
                                    crate::api::spawn_voice_timeout(
                                        s.clone(),
                                        outcome.generation,
                                        outcome.clip_urls.len(),
                                    );
                                }
                            }
                        }
                    }
                    DisplayMode::Weather => {
                        let elapsed = s.photos.mode_elapsed().as_secs();
                        let min_digit = m % 10;
                        if (elapsed > 120 && (1..=6).contains(&min_digit)) || elapsed >= 300 {
                            info!(
                                "On-the-8s fallback returning to PHOTO mode (elapsed={elapsed}s min_digit={min_digit})"
                            );
                            s.photos.set_mode(DisplayMode::Photo);
                            let _ = s.voice.stop();
                        }
                    }
                }
            }
        });
    }

    pub fn app_uptime_sec(&self) -> u64 {
        self.started_at.elapsed().as_secs()
    }
}

async fn detect_ip_location(client: &reqwest::Client) -> Option<(f64, f64)> {
    // Primary: ipinfo.io ("loc": "lat,lon")
    if let Ok(resp) = client
        .get("https://ipinfo.io/json")
        .header("User-Agent", "FreeMeo-OnThe8s/1.0")
        .send()
        .await
    {
        if resp.status().is_success() {
            if let Ok(val) = resp.json::<serde_json::Value>().await {
                if let Some(loc) = val.get("loc").and_then(|v| v.as_str()) {
                    let mut parts = loc.split(',');
                    if let (Some(lat_s), Some(lon_s)) = (parts.next(), parts.next()) {
                        if let (Ok(lat), Ok(lon)) =
                            (lat_s.trim().parse::<f64>(), lon_s.trim().parse::<f64>())
                        {
                            if valid_geo_pair(lat, lon) {
                                return Some((lat, lon));
                            }
                        }
                    }
                }
            }
        }
    }

    // Fallback: ipapi.co ("latitude": f64, "longitude": f64)
    if let Ok(resp) = client
        .get("https://ipapi.co/json/")
        .header("User-Agent", "FreeMeo-OnThe8s/1.0")
        .send()
        .await
    {
        if resp.status().is_success() {
            if let Ok(val) = resp.json::<serde_json::Value>().await {
                if let (Some(lat), Some(lon)) = (
                    val.get("latitude").and_then(|v| v.as_f64()),
                    val.get("longitude").and_then(|v| v.as_f64()),
                ) {
                    if valid_geo_pair(lat, lon) {
                        return Some((lat, lon));
                    }
                }
            }
        }
    }

    None
}

fn valid_geo_pair(lat: f64, lon: f64) -> bool {
    lat.is_finite()
        && lon.is_finite()
        && (-90.0..=90.0).contains(&lat)
        && (-180.0..=180.0).contains(&lon)
        && (lat.abs() > 0.001 || lon.abs() > 0.001)
}
