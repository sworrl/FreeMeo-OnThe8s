use std::fs;
use std::path::{Path, PathBuf};
use std::sync::RwLock;

use chrono::Utc;
use serde::{Deserialize, Serialize};

use crate::clock::AdvancedClockState;
use crate::space_weather::SpaceWeatherData;
use crate::weather::WeatherSnapshot;
use crate::{CoreError, Result};

const ALLOWED_CLIP_EXTS: &[&str] = &["mp4", "webm", "mp3", "wav", "gif"];
pub const MAX_CLIPS: usize = 128;
pub const MAX_CLIP_BYTES: usize = 50 * 1024 * 1024;

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct HostClip {
    pub name: String,
    pub kind: String,
    pub size_bytes: u64,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct HostSkit {
    pub id: String,
    pub title: String,
    pub chyron_name: String,
    pub chyron_title: String,
    pub lines: Vec<String>,
    pub trigger: String,
    pub clip_file: Option<String>,
    pub started_at_ms: i64,
}

pub struct HostManager {
    host_dir: PathBuf,
    active: RwLock<Option<HostSkit>>,
}

impl HostManager {
    pub fn open(data_dir: impl AsRef<Path>) -> Result<Self> {
        let host_dir = data_dir.as_ref().join("host");
        fs::create_dir_all(host_dir.join("bumpers"))?;
        fs::create_dir_all(host_dir.join("clips"))?;
        Ok(Self {
            host_dir,
            active: RwLock::new(None),
        })
    }

    pub fn list_clips(&self) -> Vec<HostClip> {
        let mut out = Vec::new();
        for sub in ["bumpers", "clips"] {
            let dir = self.host_dir.join(sub);
            if let Ok(entries) = fs::read_dir(&dir) {
                for entry in entries.flatten().take(MAX_CLIPS) {
                    if out.len() >= MAX_CLIPS {
                        break;
                    }
                    let path = entry.path();
                    if !path.is_file() {
                        continue;
                    }
                    let ext = path
                        .extension()
                        .and_then(|e| e.to_str())
                        .map(|s| s.to_ascii_lowercase())
                        .unwrap_or_default();
                    if !ALLOWED_CLIP_EXTS.contains(&ext.as_str()) {
                        continue;
                    }
                    if let (Some(name), Ok(meta)) = (
                        path.file_name().and_then(|n| n.to_str()),
                        entry.metadata(),
                    ) {
                        out.push(HostClip {
                            name: format!("{sub}/{name}"),
                            kind: sub.to_string(),
                            size_bytes: meta.len(),
                        });
                    }
                }
            }
        }
        out.sort_by(|a, b| a.name.cmp(&b.name));
        out
    }

    pub fn resolve_clip(&self, rel: &str) -> Result<PathBuf> {
        if rel.contains("..") || rel.contains('\\') {
            return Err(CoreError::InvalidInput("invalid clip path".into()));
        }
        let cleaned = rel.trim_start_matches('/');
        if !cleaned.starts_with("bumpers/") && !cleaned.starts_with("clips/") {
            return Err(CoreError::InvalidInput("clip path must start with bumpers/ or clips/".into()));
        }
        let path = self.host_dir.join(cleaned);
        if !path.is_file() {
            return Err(CoreError::NotFound(format!("clip {cleaned}")));
        }
        Ok(path)
    }

    pub fn save_clip(&self, kind: &str, filename: &str, bytes: &[u8]) -> Result<String> {
        if bytes.is_empty() {
            return Err(CoreError::InvalidInput("empty clip upload".into()));
        }
        if bytes.len() > MAX_CLIP_BYTES {
            return Err(CoreError::InvalidInput("clip exceeds 50 MB limit".into()));
        }
        let bucket = if kind.eq_ignore_ascii_case("bumpers") {
            "bumpers"
        } else {
            "clips"
        };
        let safe: String = Path::new(filename)
            .file_name()
            .and_then(|n| n.to_str())
            .unwrap_or("clip.mp4")
            .chars()
            .filter(|c| c.is_ascii_alphanumeric() || *c == '.' || *c == '_' || *c == '-')
            .collect();
        let target = self.host_dir.join(bucket).join(&safe);
        fs::write(&target, bytes)?;
        Ok(format!("{bucket}/{safe}"))
    }

    pub fn catalog_skits(
        &self,
        weather: &WeatherSnapshot,
        sw: &SpaceWeatherData,
        clock: Option<&AdvancedClockState>,
    ) -> Vec<HostSkit> {
        let city = if weather.city.is_empty() {
            "your area"
        } else {
            &weather.city
        };
        let temp = if weather.temp.is_empty() {
            "--"
        } else {
            &weather.temp
        };
        let cond = if weather.condition.is_empty() {
            "calm skies"
        } else {
            &weather.condition
        };
        let crystal = clock
            .map(|c| c.stormglass.crystal_state.as_str())
            .unwrap_or("Clear Solution");
        let kp = sw.kp_index;
        let clips = self.list_clips();
        let first_bumper = clips
            .iter()
            .find(|c| c.kind == "bumpers" && (c.name.ends_with(".mp4") || c.name.ends_with(".webm")))
            .map(|c| c.name.clone());

        let now_ms = Utc::now().timestamp_millis();
        vec![
            HostSkit {
                id: "local_on_8s".into(),
                title: "Local on the 8s Intro".into(),
                chyron_name: "STUDIO ANCHOR".into(),
                chyron_title: "LOCAL ON THE 8S DESK".into(),
                lines: vec![
                    format!("Good to have you with us on the 8s. Coming to you live from the desk with {city} at {temp} degrees."),
                    format!("Current skies are reporting {cond}, winds {dir} at {spd} mph.", dir = weather.wind_dir, spd = weather.wind_mph),
                    "Settle in with the smooth jazz while we run through your forecast, radar, and regional roundup.".into(),
                ],
                trigger: "weather_cycle".into(),
                clip_file: first_bumper.clone(),
                started_at_ms: now_ms,
            },
            HostSkit {
                id: "conditions_banter".into(),
                title: "Conditions Check-In".into(),
                chyron_name: "STUDIO ANCHOR".into(),
                chyron_title: "CURRENT CONDITIONS".into(),
                lines: vec![
                    format!("Right outside in {city} it sits at {temp} degrees, feels like {fl}.", fl = weather.feels_like_f),
                    format!("Humidity {rh} percent, dewpoint {dp}, barometer holding {p:.2} inches and {tr}.", rh = weather.humidity_pct, dp = weather.dewpoint_f, p = weather.pressure_inhg, tr = weather.pressure_trend),
                ],
                trigger: "manual".into(),
                clip_file: None,
                started_at_ms: now_ms,
            },
            HostSkit {
                id: "storm_watch".into(),
                title: "Weather Alert Bumper".into(),
                chyron_name: "STUDIO ANCHOR".into(),
                chyron_title: "WEATHER DESK UPDATE".into(),
                lines: if !weather.alerts.is_empty() {
                    vec![
                        format!("Keep an eye on the radar around {city}. We have active weather alerts on the board."),
                        format!("Lead advisory: {}", weather.alerts[0].event),
                    ]
                } else {
                    vec![
                        format!("Good news on the advisory board for {city}. No active watches or warnings right now."),
                        "Still checking the Doppler loop and HRRR future radar every five minutes.".into(),
                    ]
                },
                trigger: "alert".into(),
                clip_file: None,
                started_at_ms: now_ms,
            },
            HostSkit {
                id: "space_and_optics".into(),
                title: "Space Weather & Stormglass".into(),
                chyron_name: "STUDIO ANCHOR".into(),
                chyron_title: "SOLAR & BAROMETRIC BRIEF".into(),
                lines: vec![
                    format!("Space weather check: planetary Kp index is {kp:.1} ({}).", sw.storm_level),
                    format!("On the desk, the Stormglass reads {crystal}. Solar wind rolling by at {} km/s.", sw.solar_wind_kms),
                ],
                trigger: "space_weather".into(),
                clip_file: None,
                started_at_ms: now_ms,
            },
            HostSkit {
                id: "fog_bank_shoutout".into(),
                title: "Fog-Bank Channel Shoutout".into(),
                chyron_name: "STUDIO ANCHOR".into(),
                chyron_title: "SPECIAL REPORT".into(),
                lines: vec![
                    "Taking a quick look out west on the Fog-Bank YouTube card next in the cycle.".into(),
                    "Hourly frames, daily timelapses, and live channel telemetry coming right up.".into(),
                ],
                trigger: "plugin".into(),
                clip_file: None,
                started_at_ms: now_ms,
            },
        ]
    }

    pub fn trigger(
        &self,
        skit_id: Option<&str>,
        weather: &WeatherSnapshot,
        sw: &SpaceWeatherData,
        clock: Option<&AdvancedClockState>,
    ) -> HostSkit {
        let skits = self.catalog_skits(weather, sw, clock);
        let picked = match skit_id {
            Some(id) if id != "auto" && !id.is_empty() => skits
                .iter()
                .find(|s| s.id == id)
                .cloned()
                .unwrap_or_else(|| skits[0].clone()),
            _ => {
                if !weather.alerts.is_empty() {
                    skits.iter().find(|s| s.id == "storm_watch").cloned().unwrap_or_else(|| skits[0].clone())
                } else {
                    skits[0].clone()
                }
            }
        };
        if let Ok(mut g) = self.active.write() {
            *g = Some(picked.clone());
        }
        picked
    }

    pub fn active(&self) -> Option<HostSkit> {
        let now = Utc::now().timestamp_millis();
        let g = self.active.read().ok()?;
        let s = g.as_ref()?;
        if now - s.started_at_ms <= 60_000 {
            Some(s.clone())
        } else {
            None
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn host_skits_and_safe_paths() {
        let dir = std::env::temp_dir().join(format!("freemeo_host_{}", rand::random::<u64>()));
        let mgr = HostManager::open(&dir).unwrap();
        let w = WeatherSnapshot {
            city: "Cassville".into(),
            temp: "46".into(),
            condition: "Clear".into(),
            ..Default::default()
        };
        let sw = SpaceWeatherData::default();
        let skit = mgr.trigger(Some("local_on_8s"), &w, &sw, None);
        assert!(skit.lines[0].contains("Cassville"));
        assert!(mgr.resolve_clip("../secret.txt").is_err());
        assert!(mgr.resolve_clip("other/file.mp4").is_err());
        let saved = mgr.save_clip("bumpers", "intro.mp4", b"fake-mp4").unwrap();
        assert_eq!(saved, "bumpers/intro.mp4");
        assert!(mgr.resolve_clip(&saved).is_ok());
        let _ = fs::remove_dir_all(&dir);
    }
}
