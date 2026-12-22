use std::collections::{HashMap, VecDeque};
use std::fs;
use std::path::{Path, PathBuf};
use std::sync::atomic::{AtomicBool, AtomicU64, AtomicUsize, Ordering};
use std::sync::{OnceLock, RwLock};

use chrono::{Local, Timelike, Utc};
use regex::Regex;
use serde::{Deserialize, Serialize};

use crate::config::SettingsStore;
use crate::weather::WeatherSnapshot;
use crate::{CoreError, Result};

const MAX_PHRASES: usize = 4096;
const MAX_UTTERANCE_WORDS: usize = 96;
const MAX_CLIPS_PER_UTTERANCE: usize = 48;
const MAX_SCAN_DIRS: usize = 128;

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "snake_case")]
pub enum SpeakTrigger {
    Manual,
    WeatherCycle,
    Boot,
    LocationMove,
    Alarm,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct ActivePlayback {
    pub generation: u64,
    pub text: String,
    pub clip_urls: Vec<String>,
    pub started_at_ms: i64,
}

#[derive(Debug, Clone)]
struct PendingSpeech {
    text: String,
    clip_urls: Vec<String>,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct SpeakOutcome {
    pub accepted: bool,
    pub reason: String,
    pub generation: u64,
    pub clips: Vec<String>,
    pub clip_urls: Vec<String>,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct VoiceStatus {
    pub speaking: bool,
    pub muted: bool,
    pub generation: u64,
    pub phrase_count: usize,
    pub mp3_count: usize,
    pub last_text: String,
    pub boot_enabled: bool,
    pub announce_move_enabled: bool,
    pub active_playback: Option<ActivePlayback>,
    pub has_pending: bool,
}

pub struct VoiceEngine {
    phrases: RwLock<HashMap<String, String>>,
    reverse: RwLock<HashMap<String, String>>,
    voice_dir: RwLock<Option<PathBuf>>,
    mp3_count: AtomicUsize,
    variant_cursor: AtomicUsize,
    speaking: AtomicBool,
    muted: AtomicBool,
    generation: AtomicU64,
    last_text: RwLock<String>,
    active_playback: RwLock<Option<ActivePlayback>>,
    pending: RwLock<Option<PendingSpeech>>,
}

impl Default for VoiceEngine {
    fn default() -> Self {
        Self::new()
    }
}

struct VoiceRegexes {
    current_in: Regex,
    current_full: Regex,
    ext_day: Regex,
    obs_count: Regex,
    obs_including: Regex,
    obs_avg: Regex,
    adv_for: Regex,
    webcam_from: Regex,
    webcam_wx: Regex,
    aqi_index: Regex,
    pollen_item: Regex,
    sunrise: Regex,
    sunset: Regex,
    time_hm: Regex,
    moved_covers: Regex,
    fc_day: Regex,
    fc_chance: Regex,
    fc_high: Regex,
    fc_low: Regex,
    hourly_cond: Regex,
    city_suffix_1: Regex,
    city_suffix_2: Regex,
    city_suffix_3: Regex,
    city_suffix_4: Regex,
    traffic_for: Regex,
}

fn regexes() -> &'static VoiceRegexes {
    static RX: OnceLock<VoiceRegexes> = OnceLock::new();
    RX.get_or_init(|| VoiceRegexes {
        current_in: Regex::new(r"(?i)^current conditions in\s+(.+)$").unwrap_or_else(|_| unreachable!()),
        current_full: Regex::new(r"(?i)(-?\d+)\s*degrees?\s+and\s+(.+?)\s+in\s+(.+?)\.?$").unwrap_or_else(|_| unreachable!()),
        ext_day: Regex::new(r"(?i)(Monday|Tuesday|Wednesday|Thursday|Friday|Saturday|Sunday|Today|Tonight|Tomorrow|This Afternoon),?\s*([^,]*?),?\s*high\s+(-?\d+),?\s*low\s+(-?\d+)").unwrap_or_else(|_| unreachable!()),
        obs_count: Regex::new(r"(?i)(\d+)\s+stations?").unwrap_or_else(|_| unreachable!()),
        obs_including: Regex::new(r"(?i)including\s+(.+?)(?:,|$)").unwrap_or_else(|_| unreachable!()),
        obs_avg: Regex::new(r"(?i)temperature of\s+(-?\d+)").unwrap_or_else(|_| unreachable!()),
        adv_for: Regex::new(r"(?i)for\s+(.+?)\.?$").unwrap_or_else(|_| unreachable!()),
        webcam_from: Regex::new(r"(?i)from\s+(.+?)(?:[,.]|$)").unwrap_or_else(|_| unreachable!()),
        webcam_wx: Regex::new(r"(?i)(?:Local|Nearby)\s+weather:\s*(-?\d+)[^A-Za-z0-9]+([A-Za-z][A-Za-z '\-/]*)").unwrap_or_else(|_| unreachable!()),
        aqi_index: Regex::new(r"(?i)index is\s+(\d+)(?:,|\s)+(.*?)(?:\.|$)").unwrap_or_else(|_| unreachable!()),
        pollen_item: Regex::new(r"(?i)(\w+)\s+pollen\s+is\s+(\w[\w\s]*?)(?:\.|,|$)").unwrap_or_else(|_| unreachable!()),
        sunrise: Regex::new(r"(?i)sunrise at\s+(\d{1,2}:\d{2}(?:\s*[AP]M)?)").unwrap_or_else(|_| unreachable!()),
        sunset: Regex::new(r"(?i)sunset at\s+(\d{1,2}:\d{2}(?:\s*[AP]M)?)").unwrap_or_else(|_| unreachable!()),
        time_hm: Regex::new(r"(?i)(\d{1,2}):(\d{2})(?:\s*(AM|PM))?").unwrap_or_else(|_| unreachable!()),
        moved_covers: Regex::new(r"(?i)covers\s+(.+?)(?:,\s*([A-Za-z .]+?))?\.?$").unwrap_or_else(|_| unreachable!()),
        fc_day: Regex::new(r"(?i)^(tomorrow|this afternoon|today|tonight|monday|tuesday|wednesday|thursday|friday|saturday|sunday)\b").unwrap_or_else(|_| unreachable!()),
        fc_chance: Regex::new(r"(?i)(?:slight\s+)?chance\s+of\s+(rain\s*showers?|rain|snow\s*showers?|snow|thunderstorms?|showers?\s*(?:and\s*)?thunderstorms?|showers?|freezing\s*rain|sleet|wintry\s*mix)(?:\s+(\d+)\s*(?:%|percent))?").unwrap_or_else(|_| unreachable!()),
        fc_high: Regex::new(r"(?i)highs?\s+(?:near|around|of|up to)\s+(-?\d+)").unwrap_or_else(|_| unreachable!()),
        fc_low: Regex::new(r"(?i)lows?\s+(?:near|around|of|down to)\s+(-?\d+)").unwrap_or_else(|_| unreachable!()),
        hourly_cond: Regex::new(r"(?i)(-?\d+)\s*degrees?\s+and\s+([A-Za-z ]+?)(?:\.|$)").unwrap_or_else(|_| unreachable!()),
        city_suffix_1: Regex::new(r"_(international|municipal|regional|county|memorial|metro|downtown)_.*$").unwrap_or_else(|_| unreachable!()),
        city_suffix_2: Regex::new(r"_(airport|airfield|afb|air_force_base|sunport|intl)$").unwrap_or_else(|_| unreachable!()),
        city_suffix_3: Regex::new(r"_station$").unwrap_or_else(|_| unreachable!()),
        city_suffix_4: Regex::new(r"_city$").unwrap_or_else(|_| unreachable!()),
        traffic_for: Regex::new(r"(?i)(?:map|traffic)\s+for\s+(.+?)(?:[,.]|$)").unwrap_or_else(|_| unreachable!()),
    })
}

impl VoiceEngine {
    pub fn new() -> Self {
        Self {
            phrases: RwLock::new(HashMap::new()),
            reverse: RwLock::new(HashMap::new()),
            voice_dir: RwLock::new(None),
            mp3_count: AtomicUsize::new(0),
            variant_cursor: AtomicUsize::new(0),
            speaking: AtomicBool::new(false),
            muted: AtomicBool::new(false),
            generation: AtomicU64::new(0),
            last_text: RwLock::new(String::new()),
            active_playback: RwLock::new(None),
            pending: RwLock::new(None),
        }
    }

    pub fn load_manifest(&self, path: impl AsRef<Path>) -> Result<usize> {
        let raw = fs::read_to_string(path)?;
        let mut map: HashMap<String, String> = serde_json::from_str(&raw)?;
        if map.len() > MAX_PHRASES {
            map = map.into_iter().take(MAX_PHRASES).collect();
        }
        let mut rev = HashMap::with_capacity(map.len());
        for (k, v) in &map {
            let norm = normalize_phrase(v);
            if !norm.is_empty() {
                rev.entry(norm).or_insert_with(|| k.clone());
            }
        }
        let count = map.len();
        if let Ok(mut g) = self.phrases.write() {
            *g = map;
        }
        if let Ok(mut g) = self.reverse.write() {
            *g = rev;
        }
        Ok(count)
    }

    /// Iterative bounded scan of `<assets_dir>/voice/` (no recursion, capped at `MAX_PHRASES`).
    pub fn set_voice_dir(&self, dir: impl AsRef<Path>) -> usize {
        let dir = dir.as_ref().to_path_buf();
        if !dir.is_dir() {
            return 0;
        }
        let mut queue = VecDeque::new();
        queue.push_back(dir.clone());
        let mut dirs_seen = 0usize;
        let mut count = 0usize;

        while let Some(cur) = queue.pop_front() {
            dirs_seen += 1;
            if dirs_seen > MAX_SCAN_DIRS || count >= MAX_PHRASES {
                break;
            }
            let Ok(entries) = fs::read_dir(&cur) else {
                continue;
            };
            for entry in entries.flatten() {
                if count >= MAX_PHRASES {
                    break;
                }
                let path = entry.path();
                if path.is_dir() {
                    if queue.len() < MAX_SCAN_DIRS {
                        queue.push_back(path);
                    }
                } else if path
                    .extension()
                    .and_then(|e| e.to_str())
                    .map(|s| s.eq_ignore_ascii_case("mp3"))
                    .unwrap_or(false)
                {
                    count += 1;
                }
            }
        }

        if let Ok(mut g) = self.voice_dir.write() {
            *g = Some(dir);
        }
        self.mp3_count.store(count, Ordering::SeqCst);
        count
    }

    pub fn mp3_count(&self) -> usize {
        self.mp3_count.load(Ordering::SeqCst)
    }

    fn has_voice_dir(&self) -> bool {
        self.voice_dir.read().map(|g| g.is_some()).unwrap_or(false)
    }

    pub fn clip_exists(&self, key: &str) -> bool {
        if !is_safe_rel_path(key) {
            return false;
        }
        let Ok(g) = self.voice_dir.read() else {
            return false;
        };
        let Some(dir) = g.as_ref() else {
            return false;
        };
        dir.join(format!("{key}.mp3")).is_file()
    }

    pub fn resolve_voice_file(&self, rel: &str) -> Result<PathBuf> {
        let cleaned = rel.trim_start_matches('/');
        if !is_safe_rel_path(cleaned) {
            return Err(CoreError::InvalidInput("invalid voice clip path".into()));
        }
        let dir = self
            .voice_dir
            .read()
            .ok()
            .and_then(|g| g.clone())
            .ok_or_else(|| CoreError::NotFound("voice directory not configured".into()))?;
        let target = dir.join(cleaned);
        if !target.is_file() {
            return Err(CoreError::NotFound(format!("voice clip {cleaned}")));
        }
        Ok(target)
    }

    pub fn set_muted(&self, muted: bool) {
        self.muted.store(muted, Ordering::SeqCst);
    }

    pub fn is_muted(&self) -> bool {
        self.muted.load(Ordering::SeqCst)
    }

    pub fn is_speaking(&self) -> bool {
        self.speaking.load(Ordering::SeqCst)
    }

    pub fn generation(&self) -> u64 {
        self.generation.load(Ordering::SeqCst)
    }

    pub fn active_playback(&self) -> Option<ActivePlayback> {
        self.active_playback.read().ok()?.clone()
    }

    /// v9.5.3 + v9.7.2 speech policy:
    /// - Boot announcements require `voice_boot_enabled == true`.
    /// - Location move announcements require `voice_announce_move == true`.
    /// - Muted check runs BEFORE starting speech.
    /// - `WeatherCycle` calls arriving while speaking replace a 1-slot pending queue
    ///   so consecutive On-the-8s screens narrate in order instead of dropping.
    /// - Non-weather overlapping calls are dropped.
    pub fn speak(&self, text: &str, trigger: SpeakTrigger, settings: &SettingsStore) -> SpeakOutcome {
        let trimmed = text.trim();
        if trimmed.is_empty() {
            return SpeakOutcome {
                accepted: false,
                reason: "empty text".into(),
                generation: self.generation(),
                clips: vec![],
                clip_urls: vec![],
            };
        }
        let mut clips = self.text_to_clip_keys(trimmed);
        if clips.is_empty() {
            clips = self.resolve_clips(trimmed);
        }
        let resolved = self.resolve_playable_clips(&clips);
        if !resolved.is_empty() {
            self.start_playback(trimmed, &resolved, trigger, settings)
        } else if !self.has_voice_dir() && !clips.is_empty() {
            self.start_playback(trimmed, &clips, trigger, settings)
        } else if !self.has_voice_dir() {
            self.start_playback(trimmed, &[], trigger, settings)
        } else {
            SpeakOutcome {
                accepted: false,
                reason: "no playable clips".into(),
                generation: self.generation(),
                clips,
                clip_urls: vec![],
            }
        }
    }

    pub fn speak_clips(
        &self,
        clip_keys: &[String],
        label: &str,
        trigger: SpeakTrigger,
        settings: &SettingsStore,
    ) -> SpeakOutcome {
        let bounded: Vec<String> = clip_keys
            .iter()
            .take(MAX_CLIPS_PER_UTTERANCE)
            .filter(|k| is_safe_rel_path(k))
            .cloned()
            .collect();
        if bounded.is_empty() {
            return SpeakOutcome {
                accepted: false,
                reason: "no valid clips".into(),
                generation: self.generation(),
                clips: vec![],
                clip_urls: vec![],
            };
        }
        let resolved = if self.has_voice_dir() {
            self.resolve_playable_clips(&bounded)
        } else {
            bounded
        };
        if resolved.is_empty() {
            return SpeakOutcome {
                accepted: false,
                reason: "no playable clips".into(),
                generation: self.generation(),
                clips: vec![],
                clip_urls: vec![],
            };
        }
        self.start_playback(label, &resolved, trigger, settings)
    }

    fn start_playback(
        &self,
        text: &str,
        clips: &[String],
        trigger: SpeakTrigger,
        settings: &SettingsStore,
    ) -> SpeakOutcome {
        if trigger == SpeakTrigger::Boot && !settings.is_truthy("voice_boot_enabled") {
            return SpeakOutcome {
                accepted: false,
                reason: "voice_boot_enabled is off".into(),
                generation: self.generation(),
                clips: vec![],
                clip_urls: vec![],
            };
        }

        if trigger == SpeakTrigger::LocationMove && !settings.is_truthy("voice_announce_move") {
            return SpeakOutcome {
                accepted: false,
                reason: "voice_announce_move is off".into(),
                generation: self.generation(),
                clips: vec![],
                clip_urls: vec![],
            };
        }

        if self.is_muted() || settings.is_truthy("voice_muted") {
            return SpeakOutcome {
                accepted: false,
                reason: "muted".into(),
                generation: self.generation(),
                clips: vec![],
                clip_urls: vec![],
            };
        }

        if trigger == SpeakTrigger::WeatherCycle && is_quiet_hours_now(settings) {
            return SpeakOutcome {
                accepted: false,
                reason: "quiet_hours_22_08".into(),
                generation: self.generation(),
                clips: vec![],
                clip_urls: vec![],
            };
        }

        let has_dir = self.has_voice_dir();
        let clip_urls: Vec<String> = clips
            .iter()
            .take(MAX_CLIPS_PER_UTTERANCE)
            .filter(|k| !has_dir || self.clip_exists(k))
            .map(|k| format!("/voice/{k}.mp3"))
            .collect();

        if has_dir && clip_urls.is_empty() {
            return SpeakOutcome {
                accepted: false,
                reason: "no playable clips".into(),
                generation: self.generation(),
                clips: clips.to_vec(),
                clip_urls: vec![],
            };
        }

        if self
            .speaking
            .compare_exchange(false, true, Ordering::SeqCst, Ordering::SeqCst)
            .is_err()
        {
            if trigger == SpeakTrigger::WeatherCycle {
                if let Ok(mut pg) = self.pending.write() {
                    *pg = Some(PendingSpeech {
                        text: text.to_string(),
                        clip_urls: clip_urls.clone(),
                    });
                }
                return SpeakOutcome {
                    accepted: true,
                    reason: "queued".into(),
                    generation: self.generation(),
                    clips: clips.to_vec(),
                    clip_urls,
                };
            }
            return SpeakOutcome {
                accepted: false,
                reason: "already speaking (overlap dropped)".into(),
                generation: self.generation(),
                clips: vec![],
                clip_urls: vec![],
            };
        }

        let gen = self.generation.fetch_add(1, Ordering::SeqCst) + 1;
        if let Ok(mut g) = self.last_text.write() {
            *g = text.to_string();
        }
        if let Ok(mut g) = self.active_playback.write() {
            *g = Some(ActivePlayback {
                generation: gen,
                text: text.to_string(),
                clip_urls: clip_urls.clone(),
                started_at_ms: Utc::now().timestamp_millis(),
            });
        }

        SpeakOutcome {
            accepted: true,
            reason: "started".into(),
            generation: gen,
            clips: clips.to_vec(),
            clip_urls,
        }
    }

    /// Build a live Allen Jackson weather narration clip sequence from existing MP3 files.
    pub fn build_current_weather_clips(&self, w: &WeatherSnapshot) -> Vec<String> {
        let mut keys = Vec::with_capacity(8);
        keys.push("transition/current_intro".to_string());
        let city_slug = voice_slug(&w.city);
        if !city_slug.is_empty() {
            keys.push(format!("city_in/{city_slug}"));
        }
        if let Ok(t) = w.temp.trim().parse::<i32>() {
            keys.push(format!("temp/{}", t.clamp(-40, 140)));
        }
        let cond_slug = condition_voice_slug(&w.condition);
        if !cond_slug.is_empty() {
            keys.push(format!("condition/{cond_slug}"));
        }
        if let Some(state_name) = state_code_to_slug(&w.state) {
            keys.push(format!("state/{state_name}"));
        }
        self.resolve_playable_clips(&keys)
    }

    /// Marks speech finished only if the caller's generation matches the current generation.
    /// If a `WeatherCycle` announcement is queued in the 1-slot pending buffer, promotes it
    /// immediately and returns the new `ActivePlayback` so the server can arm its timeout.
    pub fn finish(&self, gen: u64) -> Option<ActivePlayback> {
        if self.generation.load(Ordering::SeqCst) != gen {
            return None;
        }
        let next = if self.is_muted() {
            if let Ok(mut pg) = self.pending.write() {
                *pg = None;
            }
            None
        } else {
            self.pending.write().ok().and_then(|mut pg| pg.take())
        };

        if let Some(p) = next {
            let new_gen = self.generation.fetch_add(1, Ordering::SeqCst) + 1;
            let active = ActivePlayback {
                generation: new_gen,
                text: p.text.clone(),
                clip_urls: p.clip_urls,
                started_at_ms: Utc::now().timestamp_millis(),
            };
            if let Ok(mut g) = self.last_text.write() {
                *g = p.text;
            }
            if let Ok(mut g) = self.active_playback.write() {
                *g = Some(active.clone());
            }
            self.speaking.store(true, Ordering::SeqCst);
            return Some(active);
        }

        self.speaking.store(false, Ordering::SeqCst);
        if let Ok(mut g) = self.active_playback.write() {
            *g = None;
        }
        None
    }

    /// v9.5.3 stop semantics: bump generation and clear active + pending playback immediately.
    pub fn stop(&self) -> u64 {
        let gen = self.generation.fetch_add(1, Ordering::SeqCst) + 1;
        self.speaking.store(false, Ordering::SeqCst);
        if let Ok(mut g) = self.active_playback.write() {
            *g = None;
        }
        if let Ok(mut pg) = self.pending.write() {
            *pg = None;
        }
        gen
    }

    /// Full TWC 90s screen-by-screen parser ported from `LocationBridge.java:655-1044`
    /// plus gaps from `docs/voice_gaps_report_20260409.md`.
    pub fn text_to_clip_keys(&self, text: &str) -> Vec<String> {
        let rx = regexes();
        let s = text.trim();
        let sl = s.to_ascii_lowercase();
        let mut keys: Vec<String> = Vec::with_capacity(16);

        if sl.starts_with("now it's time")
            || sl.starts_with("now its time")
            || sl.contains("local on the 8")
            || sl.contains("local on the eights")
        {
            if sl.starts_with("looks like we've moved") || sl.starts_with("your local on the 8's now covers") {
                self.parse_moved_phrase(s, &mut keys);
            } else {
                keys.push("template/on_the_8s".to_string());
            }
        } else if sl.starts_with("currently") || sl.starts_with("current conditions") {
            if let Some(c) = rx.current_in.captures(s) {
                keys.push("transition/current_intro".to_string());
                if let Some(city) = c.get(1) {
                    keys.push(format!("city_in/{}", voice_slug(city.as_str())));
                }
            } else if let Some(c) = rx.current_full.captures(s) {
                keys.push("transition/current_intro".to_string());
                if let Some(city) = c.get(3) {
                    keys.push(format!("city_in/{}", voice_slug(city.as_str())));
                }
                if let Some(t) = c.get(1).and_then(|m| m.as_str().parse::<i32>().ok()) {
                    keys.push(format!("temp/{}", t.clamp(-40, 140)));
                }
                if let Some(cond) = c.get(2) {
                    keys.push(format!("condition/{}", condition_voice_slug(cond.as_str())));
                }
            } else {
                keys.push("transition/current_intro".to_string());
            }
        } else if sl.starts_with("extended forecast") || sl.starts_with("and continuing") {
            if sl.starts_with("and") {
                keys.push("transition/extended_cont".to_string());
            } else {
                keys.push("transition/extended_intro".to_string());
            }
            for c in rx.ext_day.captures_iter(s) {
                let day_raw = c.get(1).map(|m| m.as_str()).unwrap_or("");
                let day_slug = voice_slug(day_raw);
                if day_slug == "today" || day_slug == "tonight" {
                    keys.push(format!("day/{day_slug}_2"));
                } else if !day_slug.is_empty() {
                    let pick = if (self.variant_cursor.fetch_add(1, Ordering::Relaxed) & 1) == 0 {
                        2
                    } else {
                        3
                    };
                    keys.push(format!("day/{day_slug}_{pick}"));
                }
                let cond_raw = c.get(2).map(|m| m.as_str().trim()).unwrap_or("");
                if !cond_raw.is_empty() {
                    keys.push(format!("condition/{}", condition_voice_slug(cond_raw)));
                }
                if let Some(hi) = c.get(3).and_then(|m| m.as_str().parse::<i32>().ok()) {
                    keys.push(format!("high/{hi}"));
                }
                if let Some(lo) = c.get(4).and_then(|m| m.as_str().parse::<i32>().ok()) {
                    keys.push(format!("low/{lo}"));
                }
                if keys.len() >= MAX_CLIPS_PER_UTTERANCE {
                    break;
                }
            }
        } else if sl.starts_with("your local doppler radar for") {
            keys.push("transition/radar_for".to_string());
            let city = &s["Your local doppler radar for".len()..];
            let slug = voice_slug(city);
            if !slug.is_empty() {
                keys.push(format!("city/{slug}"));
            }
        } else if sl.contains("doppler radar") && !sl.starts_with("advanced radar") {
            keys.push("transition/radar_intro".to_string());
        } else if sl.starts_with("latest observations") {
            keys.push("transition/observations_intro".to_string());
            if let Some(c) = rx.obs_count.captures(s) {
                if let Some(n) = c.get(1).and_then(|m| m.as_str().parse::<i32>().ok()) {
                    keys.push(format!("obs_count/{n}"));
                }
            }
            if let Some(c) = rx.obs_including.captures(s) {
                if let Some(city) = c.get(1) {
                    keys.push("connector/including".to_string());
                    keys.push(format!("city/{}", voice_slug(city.as_str())));
                }
            }
            if sl.contains("average temperature") {
                keys.push("connector/with_avg_temp".to_string());
                if let Some(c) = rx.obs_avg.captures(s) {
                    if let Some(avg) = c.get(1).and_then(|m| m.as_str().parse::<i32>().ok()) {
                        keys.push(format!("temp/{}", avg.clamp(-40, 140)));
                    }
                }
            }
        } else if sl.starts_with("local forecast") {
            let hr = Local::now().hour();
            if !(6..18).contains(&hr) {
                keys.push("transition/forecast_tonight".to_string());
            } else {
                keys.push("transition/forecast_today".to_string());
            }
            let body = s
                .get("local forecast".len()..)
                .unwrap_or("")
                .trim_start_matches(['.', ':', ' '])
                .trim();
            if !body.is_empty() {
                let mut sent_count = 0usize;
                for sentence in body.split(['.', '!', '?']) {
                    let st = sentence.trim();
                    if st.is_empty() {
                        continue;
                    }
                    parse_forecast_body(st, &mut keys);
                    sent_count += 1;
                    if sent_count >= 3 || keys.len() >= MAX_CLIPS_PER_UTTERANCE {
                        break;
                    }
                }
            }
        } else if sl.starts_with("your hourly") {
            keys.push("transition/hourly_intro".to_string());
            if let Some(c) = rx.hourly_cond.captures(s) {
                if let Some(t) = c.get(1).and_then(|m| m.as_str().parse::<i32>().ok()) {
                    keys.push(format!("temp/{}", t.clamp(-40, 140)));
                }
                if let Some(cond) = c.get(2) {
                    let cs = condition_voice_slug(cond.as_str());
                    if !cs.is_empty() {
                        keys.push(format!("condition/{cs}"));
                    }
                }
            }
        } else if sl.starts_with("hourly temperature") {
            keys.push("transition/hourly_graph".to_string());
        } else if sl.starts_with("regional") {
            keys.push("transition/regional_intro".to_string());
        } else if sl.starts_with("advanced radar") {
            keys.push("transition/advanced_radar".to_string());
            if let Some(c) = rx.adv_for.captures(s) {
                if let Some(city) = c.get(1) {
                    keys.push(format!("city/{}", voice_slug(city.as_str())));
                }
            }
        } else if sl.starts_with("live webcam") {
            keys.push("transition/webcam_intro".to_string());
            if let Some(c) = rx.webcam_from.captures(s) {
                if let Some(city) = c.get(1) {
                    keys.push(format!("city/{}", voice_slug(city.as_str())));
                }
            }
            if let Some(c) = rx.webcam_wx.captures(s) {
                if let Some(t) = c.get(1).and_then(|m| m.as_str().parse::<i32>().ok()) {
                    keys.push(format!("temp/{}", t.clamp(-40, 140)));
                }
                if let Some(cond) = c.get(2) {
                    let cs = condition_voice_slug(cond.as_str());
                    if !cs.is_empty() {
                        keys.push(format!("condition/{cs}"));
                    }
                }
            }
        } else if sl.starts_with("air quality") || sl.starts_with("the air quality") {
            keys.push("transition/aqi_intro".to_string());
            if let Some(c) = rx.aqi_index.captures(s) {
                let cat = c.get(2).map(|m| m.as_str()).unwrap_or("");
                keys.push(format!("aqi/{}", aqi_voice_slug(cat)));
                if let Some(n) = c.get(1).and_then(|m| m.as_str().parse::<i32>().ok()) {
                    keys.push("connector/aqi_value".to_string());
                    keys.push(format!("number/{}", n.clamp(0, 999)));
                }
            }
        } else if sl.starts_with("pollen forecast") {
            keys.push("transition/pollen_intro".to_string());
            for c in rx.pollen_item.captures_iter(s) {
                let p_type = voice_slug(c.get(1).map(|m| m.as_str()).unwrap_or(""));
                let p_lvl = voice_slug(c.get(2).map(|m| m.as_str()).unwrap_or(""));
                if !p_type.is_empty() {
                    keys.push(format!("pollen/{p_type}"));
                }
                if !p_lvl.is_empty() {
                    keys.push(format!("pollen/is_{p_lvl}"));
                }
            }
        } else if sl.starts_with("the almanac") {
            keys.push("transition/almanac_intro".to_string());
            if let Some(c) = rx.sunrise.captures(s) {
                keys.push("connector/sunrise_at".to_string());
                parse_time_to_number_clips(c.get(1).map(|m| m.as_str()).unwrap_or(""), &mut keys);
            }
            if let Some(c) = rx.sunset.captures(s) {
                keys.push("connector/sunset_at".to_string());
                parse_time_to_number_clips(c.get(1).map(|m| m.as_str()).unwrap_or(""), &mut keys);
            }
        } else if sl.starts_with("the travel") {
            keys.push("transition/travel_intro".to_string());
        } else if sl.starts_with("storm prediction") {
            keys.push("transition/spc_intro".to_string());
        } else if sl.starts_with("local area map") || sl.starts_with("traffic") {
            keys.push("transition/traffic_intro".to_string());
            if let Some(c) = rx.traffic_for.captures(s) {
                if let Some(city) = c.get(1) {
                    let slug = voice_slug(city.as_str());
                    if !slug.is_empty() {
                        keys.push(format!("city/{slug}"));
                    }
                }
            }
        } else if sl.starts_with("weather alert") || sl.starts_with("emergency alert") {
            keys.push("transition/hazard_intro".to_string());
            let prefix_len = if sl.starts_with("emergency alert") {
                "emergency alert".len()
            } else {
                "weather alert".len()
            };
            let rest = s
                .get(prefix_len..)
                .unwrap_or("")
                .trim_start_matches(['.', ':', ' ']);
            let event = rest.split('.').next().unwrap_or("").trim();
            let slug = voice_slug(event);
            if !slug.is_empty() {
                keys.push(format!("hazard/{slug}"));
            }
        } else if sl.starts_with("looks like we've moved")
            || sl.starts_with("your local on the 8's now covers")
        {
            self.parse_moved_phrase(s, &mut keys);
        } else if sl.starts_with("booting") {
            keys.push("template/booting".to_string());
        } else if sl.starts_with("alarm") {
            keys.push("template/alarm".to_string());
        } else if sl.starts_with("snoozed") {
            keys.push("template/snooze".to_string());
        }

        keys.truncate(MAX_CLIPS_PER_UTTERANCE);
        keys
    }

    fn parse_moved_phrase(&self, s: &str, keys: &mut Vec<String>) {
        keys.push("transition/moved_intro".to_string());
        if let Some(c) = regexes().moved_covers.captures(s) {
            let city_slug = c.get(1).map(|m| voice_slug(m.as_str())).unwrap_or_default();
            let state_raw = c.get(2).map(|m| m.as_str().trim()).unwrap_or("");
            let state_slug = if !state_raw.is_empty() {
                state_code_to_slug(state_raw)
                    .map(|st| st.to_string())
                    .unwrap_or_else(|| voice_slug(state_raw))
            } else {
                String::new()
            };
            let has_city = !city_slug.is_empty() && self.find_stored_clip(&format!("city/{city_slug}")).is_some();
            if has_city {
                keys.push(format!("city/{city_slug}"));
            } else {
                keys.push("connector/your_area".to_string());
            }
            if !state_slug.is_empty()
                && self
                    .find_stored_clip(&format!("state/{state_slug}"))
                    .is_some()
            {
                keys.push(format!("state/{state_slug}"));
            }
        } else {
            keys.push("connector/your_area".to_string());
        }
    }

    /// Resolve a list of logical clip keys (e.g. `transition/current_intro`, `city_in/rio_rancho_airport`)
    /// into existing MP3 clip keys using variants (`_1.._5`), alternates, and safe fallbacks.
    /// Applies anti-repetition guards so "in your area" / "surrounding area" never echoes.
    pub fn resolve_playable_clips(&self, clip_keys: &[String]) -> Vec<String> {
        let mut out = Vec::with_capacity(clip_keys.len().min(MAX_CLIPS_PER_UTTERANCE));
        let mut i = 0usize;
        while i < clip_keys.len() && out.len() < MAX_CLIPS_PER_UTTERANCE {
            let key = &clip_keys[i];
            // If radar_for is followed by an unresolvable city, fall back to radar_intro cleanly.
            if key == "transition/radar_for" {
                let next_ok = clip_keys
                    .get(i + 1)
                    .map(|nk| !self.resolve_key_sequence(nk).is_empty())
                    .unwrap_or(false);
                if !next_ok {
                    if let Some(intro) = self.find_stored_clip("transition/radar_intro") {
                        out.push(intro);
                    }
                    i += 1;
                    continue;
                }
            }
            // Only emit connector/including when the following city clip actually resolves.
            if key == "connector/including" {
                let next_ok = clip_keys
                    .get(i + 1)
                    .map(|nk| nk.starts_with("city/") && !self.resolve_key_sequence(nk).is_empty())
                    .unwrap_or(false);
                if !next_ok {
                    i += 2;
                    continue;
                }
            }
            let seq = self.resolve_key_sequence(key);
            for resolved in seq {
                if out.len() >= MAX_CLIPS_PER_UTTERANCE {
                    break;
                }
                out.push(resolved);
            }
            i += 1;
        }
        self.clean_resolved_clips(out)
    }

    fn clean_resolved_clips(&self, clips: Vec<String>) -> Vec<String> {
        let phrases = self.phrases.read().ok();
        let mut out: Vec<String> = Vec::with_capacity(clips.len());
        let mut saw_area = false;
        for clip in clips {
            if out.last().map(|p| p == &clip).unwrap_or(false) {
                continue;
            }
            let is_area_filler = clip.starts_with("connector/for_surrounding")
                || clip.starts_with("connector/for_area")
                || clip.starts_with("connector/your_area");
            if saw_area && is_area_filler {
                continue;
            }
            if let Some(ref map) = phrases {
                if let Some(tr) = map.get(&clip) {
                    let tl = tr.to_ascii_lowercase();
                    if tl.contains("area") || tl.contains("nearby") {
                        saw_area = true;
                    }
                }
            }
            out.push(clip);
        }
        out
    }

    fn resolve_key_sequence(&self, key: &str) -> Vec<String> {
        if let Some(exact) = self.find_stored_clip(key) {
            return vec![exact];
        }
        let Some((ns, slug)) = key.split_once('/') else {
            return vec![];
        };
        for alt in build_alternate_keys(ns, slug) {
            if let Some(found) = self.find_stored_clip(&alt) {
                return vec![found];
            }
        }
        // Special multi-clip or fallback rules
        match ns {
            "obs_count" => {
                if let Ok(n) = slug.parse::<i32>() {
                    let mut seq = Vec::with_capacity(2);
                    if let Some(num) = self.find_stored_clip(&format!("number/{}", n.clamp(0, 999))) {
                        seq.push(num);
                    }
                    if let Some(conn) = self.find_stored_clip("connector/stations_reporting") {
                        seq.push(conn);
                    }
                    if !seq.is_empty() {
                        return seq;
                    }
                }
            }
            "high" => {
                if let Ok(n) = slug.parse::<i32>() {
                    if n < 0 {
                        if let Some(t) = self.find_stored_clip(&format!("temp/{}", n.clamp(-40, 140))) {
                            return vec![t];
                        }
                    }
                }
            }
            _ => {}
        }
        vec![]
    }

    fn find_stored_clip(&self, key: &str) -> Option<String> {
        if self.clip_exists(key) {
            return Some(key.to_string());
        }
        let mut variants = Vec::with_capacity(5);
        for idx in 1..=5 {
            let candidate = format!("{key}_{idx}");
            if self.clip_exists(&candidate) {
                variants.push(candidate);
            }
        }
        if variants.is_empty() {
            return None;
        }
        let cur = self.variant_cursor.fetch_add(1, Ordering::Relaxed);
        Some(variants[cur % variants.len()].clone())
    }

    pub fn resolve_clips(&self, text: &str) -> Vec<String> {
        let norm = normalize_phrase(text);
        if norm.is_empty() {
            return vec![];
        }
        let Ok(rev) = self.reverse.read() else {
            return vec![];
        };
        if let Some(exact) = rev.get(&norm) {
            return vec![exact.clone()];
        }

        let words: Vec<&str> = norm.split_whitespace().take(MAX_UTTERANCE_WORDS).collect();
        let mut clips = Vec::with_capacity(words.len().min(MAX_CLIPS_PER_UTTERANCE));
        let mut i = 0;
        while i < words.len() && clips.len() < MAX_CLIPS_PER_UTTERANCE {
            let max_len = (words.len() - i).min(8);
            let mut matched = None;
            for len in (1..=max_len).rev() {
                let candidate = words[i..i + len].join(" ");
                if let Some(key) = rev.get(&candidate) {
                    matched = Some((len, key.clone()));
                    break;
                }
            }
            if let Some((len, key)) = matched {
                clips.push(key);
                i += len;
            } else {
                i += 1;
            }
        }
        clips
    }

    pub fn status(&self, settings: &SettingsStore) -> VoiceStatus {
        let phrase_count = self.phrases.read().map(|m| m.len()).unwrap_or(0);
        let last_text = self.last_text.read().map(|s| s.clone()).unwrap_or_default();
        let has_pending = self.pending.read().map(|p| p.is_some()).unwrap_or(false);
        VoiceStatus {
            speaking: self.is_speaking(),
            muted: self.is_muted() || settings.is_truthy("voice_muted"),
            generation: self.generation(),
            phrase_count,
            mp3_count: self.mp3_count(),
            last_text,
            boot_enabled: settings.is_truthy("voice_boot_enabled"),
            announce_move_enabled: settings.is_truthy("voice_announce_move"),
            active_playback: self.active_playback(),
            has_pending,
        }
    }
}

fn parse_time_to_number_clips(raw: &str, keys: &mut Vec<String>) {
    let Some(c) = regexes().time_hm.captures(raw) else {
        return;
    };
    let mut hr = c.get(1).and_then(|m| m.as_str().parse::<i32>().ok()).unwrap_or(12);
    let min = c.get(2).and_then(|m| m.as_str().parse::<i32>().ok()).unwrap_or(0);
    let has_ampm = c.get(3).is_some();
    if !has_ampm {
        if hr == 0 {
            hr = 12;
        } else if hr > 12 {
            hr -= 12;
        }
    }
    keys.push(format!("number/{}", hr.clamp(1, 12)));
    if min >= 10 {
        keys.push(format!("number/{}", min.min(59)));
    } else if min > 0 {
        keys.push("digit/0".to_string());
        keys.push(format!("number/{min}"));
    }
}

fn parse_forecast_body(body: &str, keys: &mut Vec<String>) {
    let rx = regexes();
    let lower = body.to_ascii_lowercase();

    if let Some(c) = rx.fc_day.captures(&lower) {
        let ds = voice_slug(c.get(1).map(|m| m.as_str()).unwrap_or(""));
        if !ds.is_empty() && ds != "today" && ds != "tonight" {
            keys.push(format!("day/{ds}"));
        }
    }

    const BODY_PHRASES: &[(&str, &str)] = &[
        ("areas of fog", "areas_of_fog"),
        ("patchy frost", "patchy_frost"),
        ("clearing late", "clearing_late"),
        ("increasing clouds", "increasing_clouds"),
        ("decreasing clouds", "decreasing_clouds"),
        ("wind chill", "wind_chill"),
        ("heat index", "heat_index"),
        ("overnight", "overnight"),
    ];
    for (needle, slug) in BODY_PHRASES {
        if lower.contains(needle) {
            keys.push(format!("forecast_body/{slug}"));
        }
    }

    if let Some(c) = rx.fc_chance.captures(body) {
        let what = c.get(1).map(|m| m.as_str().to_ascii_lowercase()).unwrap_or_default();
        let kind = if what.contains("thunder") {
            "thunderstorms"
        } else if what.contains("snow") {
            "snow"
        } else if what.contains("shower") {
            "showers"
        } else {
            "rain"
        };
        keys.push(format!("forecast_body/chance_of_{kind}"));
        if let Some(pct) = c.get(2).and_then(|m| m.as_str().parse::<i32>().ok()) {
            keys.push(format!("number/{}", pct.clamp(0, 100)));
            keys.push("unit/percent".to_string());
        }
    } else {
        const CONDS: &[&str] = &[
            "scattered thunderstorms",
            "isolated thunderstorms",
            "showers and thunderstorms",
            "scattered showers",
            "isolated showers",
            "scattered rain",
            "isolated rain",
            "rain showers",
            "mostly clear",
            "mostly sunny",
            "partly sunny",
            "partly cloudy",
            "mostly cloudy",
            "a few clouds",
            "freezing rain",
            "freezing drizzle",
            "light rain",
            "heavy rain",
            "light snow",
            "heavy snow",
            "blowing snow",
            "sunny",
            "cloudy",
            "overcast",
            "clear",
            "rain",
            "showers",
            "snow",
            "thunderstorms",
            "thunderstorm",
            "fog",
            "sleet",
            "windy",
            "breezy",
        ];
        for cond in CONDS {
            if lower.contains(cond) {
                keys.push(format!("condition/{}", condition_voice_slug(cond)));
                break;
            }
        }
    }

    if let Some(c) = rx.fc_high.captures(body) {
        keys.push("forecast_body/highs_near".to_string());
        if let Some(t) = c.get(1).and_then(|m| m.as_str().parse::<i32>().ok()) {
            keys.push(format!("temp/{}", t.clamp(-40, 140)));
        }
    }
    if let Some(c) = rx.fc_low.captures(body) {
        keys.push("forecast_body/lows_near".to_string());
        if let Some(t) = c.get(1).and_then(|m| m.as_str().parse::<i32>().ok()) {
            keys.push(format!("temp/{}", t.clamp(-40, 140)));
        }
    }
}

fn build_alternate_keys(ns: &str, slug: &str) -> Vec<String> {
    let mut out = Vec::with_capacity(12);
    match ns {
        "city" | "city_in" => {
            if ns == "city_in" {
                out.push(format!("city/{slug}"));
            }
            for alt in build_city_alternates(slug) {
                out.push(format!("{ns}/{alt}"));
                if ns == "city_in" {
                    out.push(format!("city/{alt}"));
                }
            }
        }
        "condition" => {
            for alt in build_condition_alternates(slug) {
                out.push(format!("condition/{alt}"));
            }
        }
        "aqi" => {
            if slug.contains("sensitive") {
                out.push("aqi/unhealthy_sensitive".to_string());
            }
            if slug == "veryunhealthy" {
                out.push("aqi/very_unhealthy".to_string());
            }
        }
        "hazard" => {
            out.push(format!("hazard/{}", slug.replace("_advisories", "_advisory")));
            out.push(format!("hazard/{}", slug.replace("_warnings", "_warning")));
            out.push(format!("hazard/{}", slug.replace("_watches", "_watch")));
        }
        "forecast_body" => match slug {
            "chance_of_tstorms" | "chance_of_tstms" => {
                out.push("forecast_body/chance_of_thunderstorms".to_string());
            }
            "chance_of_rain_showers" => out.push("forecast_body/chance_of_showers".to_string()),
            "chance_of_precipitation" | "chance_of_precip" => {
                out.push("forecast_body/chance_of_rain".to_string());
                out.push("forecast_body/chance_of_showers".to_string());
            }
            _ => {}
        },
        _ => {}
    }
    out.retain(|k| k != &format!("{ns}/{slug}"));
    out
}

fn build_city_alternates(slug: &str) -> Vec<String> {
    let rx = regexes();
    let s1 = rx.city_suffix_1.replace(slug, "");
    let s2 = rx.city_suffix_2.replace(&s1, "");
    let s3 = rx.city_suffix_3.replace(&s2, "");
    let base = rx.city_suffix_4.replace(&s3, "").to_string();
    let mut out = Vec::with_capacity(4);
    if !base.is_empty() && base != slug {
        out.push(base.clone());
    }
    if let Some(rest) = base.strip_prefix("saint_") {
        out.push(format!("st_{rest}"));
    } else if let Some(rest) = base.strip_prefix("st_") {
        out.push(format!("saint_{rest}"));
    }
    out
}

fn build_condition_alternates(slug: &str) -> Vec<String> {
    let cleaned = slug
        .replace("_skies", "")
        .replace("_conditions", "")
        .replace("_weather", "");
    let mut out = Vec::with_capacity(8);
    let mapped: &[&str] = match cleaned.as_str() {
        "a_few_clouds" | "few_clouds" => &["partly_cloudy", "mostly_clear"],
        "fair_skies" => &["fair", "clear"],
        "mostly_clear_skies" | "clear_night" => &["mostly_clear", "clear"],
        "mostly_cloudy_skies" => &["mostly_cloudy", "cloudy"],
        "partly_sunny" => &["mostly_sunny", "partly_cloudy"],
        "partly_cloudy_night" => &["partly_cloudy"],
        "rain_showers" | "rain_shower" => &["showers", "rain"],
        "light_showers" => &["showers", "light_rain"],
        "showers_and_thunderstorms" | "showers_thunderstorms" => &["showers_tstorms", "thunderstorms"],
        "scattered_showers_and_thunderstorms" => &["showers_tstorms", "scattered_thunderstorms"],
        "isolated_showers_and_thunderstorms" => &["showers_tstorms", "isolated_thunderstorms"],
        "wintry_precipitation" => &["wintry_mix", "sleet"],
        "drizzle" | "light_drizzle" => &["light_rain", "rain"],
        "freezing_drizzle" => &["freezing_rain"],
        "flurries" | "snow_showers" => &["light_snow", "snow"],
        "blizzard" => &["heavy_snow", "blowing_snow"],
        _ => &[],
    };
    for m in mapped {
        out.push((*m).to_string());
    }
    if cleaned != slug {
        out.push(cleaned.clone());
    }
    if cleaned.contains("thunder") {
        if cleaned.contains("isolated") {
            out.push("isolated_thunderstorms".to_string());
        } else if cleaned.contains("scattered") {
            out.push("scattered_thunderstorms".to_string());
        } else if cleaned.contains("showers") {
            out.push("showers_tstorms".to_string());
        }
        out.push("thunderstorms".to_string());
    }
    if cleaned.contains("rain") {
        if cleaned.contains("light") {
            out.push("light_rain".to_string());
        } else if cleaned.contains("heavy") {
            out.push("heavy_rain".to_string());
        } else if cleaned.contains("isolated") {
            out.push("isolated_rain".to_string());
        } else if cleaned.contains("scattered") {
            out.push("scattered_rain".to_string());
        }
        out.push("rain".to_string());
    }
    if cleaned.contains("snow") {
        if cleaned.contains("light") {
            out.push("light_snow".to_string());
        } else if cleaned.contains("heavy") {
            out.push("heavy_snow".to_string());
        } else if cleaned.contains("blowing") {
            out.push("blowing_snow".to_string());
        }
        out.push("snow".to_string());
    }
    if cleaned.contains("mostly") && cleaned.contains("sun") {
        out.push("mostly_sunny".to_string());
    } else if cleaned.contains("partly") && cleaned.contains("cloud") {
        out.push("partly_cloudy".to_string());
    } else if cleaned.contains("mostly") && cleaned.contains("cloud") {
        out.push("mostly_cloudy".to_string());
    } else if cleaned.contains("overcast") {
        out.push("overcast".to_string());
    } else if cleaned.contains("cloud") {
        out.push("cloudy".to_string());
    } else if cleaned.contains("clear") {
        out.push("clear".to_string());
    }
    if cleaned.contains("fog") {
        out.push("fog".to_string());
    }
    if cleaned.contains("haze") {
        out.push("haze".to_string());
    }
    if cleaned.contains("smoke") {
        out.push("smoke".to_string());
    }
    if cleaned.contains("breezy") {
        out.push("breezy".to_string());
    }
    if cleaned.contains("wind") {
        out.push("windy".to_string());
    }
    out
}

pub fn is_quiet_hour(hour_24: u32, enabled: bool) -> bool {
    enabled && !(8..22).contains(&hour_24)
}

pub fn is_quiet_hours_now(settings: &SettingsStore) -> bool {
    let enabled = settings
        .get("quiet_hours_enabled")
        .map(|v| {
            let t = v.trim();
            !t.eq_ignore_ascii_case("false") && t != "0" && !t.eq_ignore_ascii_case("off")
        })
        .unwrap_or(true);
    is_quiet_hour(Local::now().hour(), enabled)
}

fn is_safe_rel_path(s: &str) -> bool {
    !s.is_empty() && !s.contains("..") && !s.contains('\\') && !s.starts_with('/')
}

fn voice_slug(s: &str) -> String {
    let pre = s
        .trim()
        .to_ascii_lowercase()
        .replace('&', " and ")
        .replace(['.', '\''], "")
        .replace('/', "_");
    pre.chars()
        .map(|c| if c.is_ascii_alphanumeric() { c } else { '_' })
        .collect::<String>()
        .split('_')
        .filter(|p| !p.is_empty())
        .collect::<Vec<_>>()
        .join("_")
}

fn condition_voice_slug(s: &str) -> String {
    let slug = voice_slug(s);
    match slug.as_str() {
        "fair_skies" => "fair".to_string(),
        "mostly_clear_skies" => "mostly_clear".to_string(),
        "mostly_cloudy_skies" => "mostly_cloudy".to_string(),
        "a_few_clouds" | "few_clouds" => "partly_cloudy".to_string(),
        "partly_sunny" => "mostly_sunny".to_string(),
        _ if slug.contains("showers") && slug.contains("thunder") => "showers_tstorms".to_string(),
        _ if slug.contains("isolated") && slug.contains("thunder") => {
            "isolated_thunderstorms".to_string()
        }
        _ if slug.contains("scattered") && slug.contains("thunder") => {
            "scattered_thunderstorms".to_string()
        }
        _ => slug,
    }
}

fn aqi_voice_slug(s: &str) -> &'static str {
    let slug = voice_slug(s);
    if slug.contains("very_unhealthy") {
        "very_unhealthy"
    } else if slug.contains("sensitive") {
        "unhealthy_sensitive"
    } else if slug.contains("hazardous") {
        "hazardous"
    } else if slug.contains("unhealthy") {
        "unhealthy"
    } else if slug.contains("moderate") {
        "moderate"
    } else {
        "good"
    }
}

fn state_code_to_slug(code: &str) -> Option<&'static str> {
    match code.trim().to_ascii_uppercase().as_str() {
        "AL" => Some("alabama"),
        "AK" => Some("alaska"),
        "AZ" => Some("arizona"),
        "AR" => Some("arkansas"),
        "CA" => Some("california"),
        "CO" => Some("colorado"),
        "CT" => Some("connecticut"),
        "DE" => Some("delaware"),
        "FL" => Some("florida"),
        "GA" => Some("georgia"),
        "HI" => Some("hawaii"),
        "ID" => Some("idaho"),
        "IL" => Some("illinois"),
        "IN" => Some("indiana"),
        "IA" => Some("iowa"),
        "KS" => Some("kansas"),
        "KY" => Some("kentucky"),
        "LA" => Some("louisiana"),
        "ME" => Some("maine"),
        "MD" => Some("maryland"),
        "MA" => Some("massachusetts"),
        "MI" => Some("michigan"),
        "MN" => Some("minnesota"),
        "MS" => Some("mississippi"),
        "MO" => Some("missouri"),
        "MT" => Some("montana"),
        "NE" => Some("nebraska"),
        "NV" => Some("nevada"),
        "NH" => Some("new_hampshire"),
        "NJ" => Some("new_jersey"),
        "NM" => Some("new_mexico"),
        "NY" => Some("new_york"),
        "NC" => Some("north_carolina"),
        "ND" => Some("north_dakota"),
        "OH" => Some("ohio"),
        "OK" => Some("oklahoma"),
        "OR" => Some("oregon"),
        "PA" => Some("pennsylvania"),
        "RI" => Some("rhode_island"),
        "SC" => Some("south_carolina"),
        "SD" => Some("south_dakota"),
        "TN" => Some("tennessee"),
        "TX" => Some("texas"),
        "UT" => Some("utah"),
        "VT" => Some("vermont"),
        "VA" => Some("virginia"),
        "WA" => Some("washington"),
        "WV" => Some("west_virginia"),
        "WI" => Some("wisconsin"),
        "WY" => Some("wyoming"),
        "DC" => Some("district_of_columbia"),
        _ => None,
    }
}

fn normalize_phrase(s: &str) -> String {
    let mut out = String::with_capacity(s.len());
    for ch in s.chars() {
        if ch.is_ascii_alphanumeric() || ch == '\'' || ch == '-' || ch.is_whitespace() {
            out.push(ch.to_ascii_lowercase());
        } else {
            out.push(' ');
        }
    }
    out.split_whitespace().collect::<Vec<_>>().join(" ")
}

#[cfg(test)]
mod tests {
    use super::*;

    fn test_settings() -> (PathBuf, SettingsStore) {
        let dir = std::env::temp_dir().join(format!("freemeo_voice_{}", rand::random::<u64>()));
        let store = SettingsStore::open(&dir).unwrap();
        let _ = store.set("quiet_hours_enabled", "false");
        (dir, store)
    }

    fn touch_clips(vdir: &Path, list: &[&str]) {
        for rel in list {
            let p = vdir.join(rel);
            fs::create_dir_all(p.parent().unwrap()).unwrap();
            fs::write(p, b"mp3").unwrap();
        }
    }

    #[test]
    fn v953_voice_guards_and_stop_generation() {
        let (dir, settings) = test_settings();
        let engine = VoiceEngine::new();

        assert!(!engine.speak("Booting", SpeakTrigger::Boot, &settings).accepted);
        assert!(
            !engine
                .speak("Moved to Morgantown", SpeakTrigger::LocationMove, &settings)
                .accepted
        );

        let first = engine.speak("Current conditions", SpeakTrigger::Manual, &settings);
        assert!(first.accepted);
        let overlap = engine.speak("Stale queued phrase", SpeakTrigger::Manual, &settings);
        assert!(!overlap.accepted);
        assert!(overlap.reason.contains("overlap"));

        let stop_gen = engine.stop();
        assert!(stop_gen > first.generation);
        assert!(!engine.is_speaking());
        assert!(engine.active_playback().is_none());

        engine.set_muted(true);
        let muted = engine.speak("Local on the 8s", SpeakTrigger::WeatherCycle, &settings);
        assert!(!muted.accepted);
        assert_eq!(muted.reason, "muted");

        engine.set_muted(false);
        settings.set("voice_boot_enabled", "true").unwrap();
        let boot_ok = engine.speak("Booting", SpeakTrigger::Boot, &settings);
        assert!(boot_ok.accepted);
        assert!(engine.finish(boot_ok.generation).is_none());
        assert!(!engine.is_speaking());

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn weather_clip_builder_and_path_safety() {
        let (dir, settings) = test_settings();
        let vdir = dir.join("voice");
        touch_clips(
            &vdir,
            &[
                "transition/current_intro_1.mp3",
                "temp/41.mp3",
                "condition/clear.mp3",
                "city_in/cassville.mp3",
                "state/west_virginia.mp3",
            ],
        );
        let engine = VoiceEngine::new();
        assert_eq!(engine.set_voice_dir(&vdir), 5);
        assert!(engine.resolve_voice_file("../secret.mp3").is_err());
        assert!(engine.resolve_voice_file("temp/41.mp3").is_ok());

        let w = WeatherSnapshot {
            temp: "41".into(),
            condition: "Clear".into(),
            city: "Cassville".into(),
            state: "WV".into(),
            ..Default::default()
        };
        let clips = engine.build_current_weather_clips(&w);
        assert!(clips.contains(&"temp/41".to_string()));
        assert!(clips.contains(&"city_in/cassville".to_string()));
        assert!(clips.contains(&"state/west_virginia".to_string()));

        let res = engine.speak_clips(&clips, "Current weather", SpeakTrigger::Manual, &settings);
        assert!(res.accepted);
        assert!(res.clip_urls.iter().any(|u| u == "/voice/city_in/cassville.mp3"));
        assert!(engine.active_playback().is_some());
        engine.stop();
        assert!(engine.active_playback().is_none());

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn twc_screen_parser_covers_all_on_the_8s_screens() {
        let engine = VoiceEngine::new();

        assert_eq!(
            engine.text_to_clip_keys("Now it's time for your Local on the 8's"),
            vec!["template/on_the_8s"]
        );
        assert_eq!(
            engine.text_to_clip_keys("Currently 45 degrees and Clear in Cassville"),
            vec![
                "transition/current_intro",
                "city_in/cassville",
                "temp/45",
                "condition/clear",
            ]
        );
        assert_eq!(
            engine.text_to_clip_keys(
                "Latest observations. 12 stations reporting, including Morgantown, with an average temperature of 44"
            ),
            vec![
                "transition/observations_intro",
                "obs_count/12",
                "connector/including",
                "city/morgantown",
                "connector/with_avg_temp",
                "temp/44",
            ]
        );
        let ext = engine.text_to_clip_keys(
            "Extended forecast. Monday, Sunny, high 55, low 34. Tuesday, Mostly Cloudy, high 49, low 31."
        );
        assert_eq!(ext[0], "transition/extended_intro");
        assert!(ext[1] == "day/monday_2" || ext[1] == "day/monday_3");
        assert_eq!(ext[2], "condition/sunny");
        assert_eq!(ext[3], "high/55");
        assert_eq!(ext[4], "low/34");
        assert!(ext[5] == "day/tuesday_2" || ext[5] == "day/tuesday_3");
        assert_eq!(ext[6], "condition/mostly_cloudy");
        assert_eq!(ext[7], "high/49");
        assert_eq!(ext[8], "low/31");
        let ext_cont = engine.text_to_clip_keys("And continuing. Wednesday, Rain, high 46, low 30.");
        assert_eq!(ext_cont[0], "transition/extended_cont");

        let alm = engine.text_to_clip_keys("The almanac. Sunrise at 7:05 AM, sunset at 5:22 PM");
        assert_eq!(
            alm,
            vec![
                "transition/almanac_intro",
                "connector/sunrise_at",
                "number/7",
                "digit/0",
                "number/5",
                "connector/sunset_at",
                "number/5",
                "number/22",
            ]
        );

        let lf = engine.text_to_clip_keys(
            "Local forecast. Mostly clear with lows near 30. Chance of rain 30 percent overnight."
        );
        assert!(lf[0].starts_with("transition/forecast_"));
        assert!(lf.contains(&"condition/mostly_clear".to_string()));
        assert!(lf.contains(&"forecast_body/lows_near".to_string()));
        assert!(lf.contains(&"temp/30".to_string()));
        assert!(lf.contains(&"forecast_body/chance_of_rain".to_string()));
        assert!(lf.contains(&"number/30".to_string()));
        assert!(lf.contains(&"unit/percent".to_string()));

        assert_eq!(
            engine.text_to_clip_keys("Your hourly forecast"),
            vec!["transition/hourly_intro"]
        );
        assert_eq!(
            engine.text_to_clip_keys("Hourly temperature graph"),
            vec!["transition/hourly_graph"]
        );
        assert_eq!(
            engine.text_to_clip_keys("Regional observations"),
            vec!["transition/regional_intro"]
        );
        assert_eq!(
            engine.text_to_clip_keys("The travel forecast"),
            vec!["transition/travel_intro"]
        );
        assert_eq!(
            engine.text_to_clip_keys("Storm prediction center outlook"),
            vec!["transition/spc_intro"]
        );
        assert_eq!(
            engine.text_to_clip_keys("Your local doppler radar for Cassville"),
            vec!["transition/radar_for", "city/cassville"]
        );
        assert_eq!(
            engine.text_to_clip_keys("Local area map for Cassville"),
            vec!["transition/traffic_intro", "city/cassville"]
        );
        assert_eq!(
            engine.text_to_clip_keys("Emergency alert. Tornado Warning. Take cover."),
            vec!["transition/hazard_intro", "hazard/tornado_warning"]
        );
        assert_eq!(
            engine.text_to_clip_keys("The air quality index is 28, Good"),
            vec!["transition/aqi_intro", "aqi/good", "connector/aqi_value", "number/28"]
        );
        assert_eq!(
            engine.text_to_clip_keys("Pollen forecast. Tree pollen is high."),
            vec!["transition/pollen_intro", "pollen/tree", "pollen/is_high"]
        );
    }

    #[test]
    fn weather_cycle_single_slot_queue_and_fallbacks() {
        let (dir, settings) = test_settings();
        let vdir = dir.join("voice");
        touch_clips(
            &vdir,
            &[
                "template/on_the_8s_1.mp3",
                "template/on_the_8s_2.mp3",
                "transition/current_intro_1.mp3",
                "transition/hourly_intro_1.mp3",
                "transition/travel_intro_1.mp3",
                "temp/-5.mp3",
                "number/25.mp3",
                "connector/stations_reporting.mp3",
                "connector/your_area.mp3",
            ],
        );
        let engine = VoiceEngine::new();
        engine.set_voice_dir(&vdir);

        // Fallback rules: negative high -> temp, obs_count > 20 -> number + stations_reporting,
        // unknown city does NOT fall back to "your area", radar_for falls back to radar_intro,
        // and connector/including is dropped if its city is missing.
        assert_eq!(
            engine.resolve_playable_clips(&[
                "high/-5".into(),
                "obs_count/25".into(),
                "city_in/unknown_town_airport".into(),
                "connector/including".into(),
                "city/unknown_town_airport".into(),
            ]),
            vec!["temp/-5", "number/25", "connector/stations_reporting"]
        );

        // Variant rotation alternates between on_the_8s_1 and on_the_8s_2
        let v1 = engine.resolve_playable_clips(&["template/on_the_8s".into()]);
        let v2 = engine.resolve_playable_clips(&["template/on_the_8s".into()]);
        assert_ne!(v1, v2);

        // 1-slot WeatherCycle pending queue: latest screen replaces older pending
        let intro = engine.speak("Now it's time for your Local on the 8's", SpeakTrigger::WeatherCycle, &settings);
        assert!(intro.accepted);
        assert_eq!(intro.reason, "started");

        let q1 = engine.speak("Your hourly forecast", SpeakTrigger::WeatherCycle, &settings);
        assert!(q1.accepted);
        assert_eq!(q1.reason, "queued");

        let q2 = engine.speak("The travel forecast", SpeakTrigger::WeatherCycle, &settings);
        assert!(q2.accepted);
        assert_eq!(q2.reason, "queued");

        let promoted = engine.finish(intro.generation).expect("pending screen promoted");
        assert_eq!(promoted.text, "The travel forecast");
        assert_eq!(promoted.clip_urls, vec!["/voice/transition/travel_intro_1.mp3"]);
        assert!(engine.is_speaking());

        // Stop clears active and pending immediately
        engine.stop();
        assert!(!engine.is_speaking());
        assert!(engine.active_playback().is_none());

        // Unmapped text when voice_dir is set must NOT lock speaking state
        let unmapped = engine.speak("xyzzy foobar", SpeakTrigger::WeatherCycle, &settings);
        assert!(!unmapped.accepted);
        assert!(!engine.is_speaking());

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn quiet_hours_suppresses_weather_cycle_10pm_to_8am() {
        for h in [22, 23, 0, 1, 4, 7] {
            assert!(is_quiet_hour(h, true), "expected hour {h} to be quiet");
            assert!(!is_quiet_hour(h, false), "expected disabled quiet hours to allow {h}");
        }
        for h in [8, 9, 12, 17, 21] {
            assert!(!is_quiet_hour(h, true), "expected hour {h} to be active");
        }
    }
}
