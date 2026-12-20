use std::collections::{HashMap, VecDeque};
use std::fs;
use std::path::{Path, PathBuf};
use std::sync::atomic::{AtomicBool, AtomicU64, AtomicUsize, Ordering};
use std::sync::RwLock;

use chrono::Utc;
use serde::{Deserialize, Serialize};

use crate::config::SettingsStore;
use crate::weather::WeatherSnapshot;
use crate::{CoreError, Result};

const MAX_PHRASES: usize = 4096;
const MAX_UTTERANCE_WORDS: usize = 64;
const MAX_CLIPS_PER_UTTERANCE: usize = 32;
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
}

pub struct VoiceEngine {
    phrases: RwLock<HashMap<String, String>>,
    reverse: RwLock<HashMap<String, String>>,
    voice_dir: RwLock<Option<PathBuf>>,
    mp3_count: AtomicUsize,
    speaking: AtomicBool,
    muted: AtomicBool,
    generation: AtomicU64,
    last_text: RwLock<String>,
    active_playback: RwLock<Option<ActivePlayback>>,
}

impl Default for VoiceEngine {
    fn default() -> Self {
        Self::new()
    }
}

impl VoiceEngine {
    pub fn new() -> Self {
        Self {
            phrases: RwLock::new(HashMap::new()),
            reverse: RwLock::new(HashMap::new()),
            voice_dir: RwLock::new(None),
            mp3_count: AtomicUsize::new(0),
            speaking: AtomicBool::new(false),
            muted: AtomicBool::new(false),
            generation: AtomicU64::new(0),
            last_text: RwLock::new(String::new()),
            active_playback: RwLock::new(None),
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

    /// v9.5.3 speech policy:
    /// - Boot announcements require `voice_boot_enabled == true`.
    /// - Location move announcements require `voice_announce_move == true`.
    /// - Muted check runs BEFORE starting speech.
    /// - Overlapping calls while `speaking` is true are dropped (never queued).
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
        let clips = self.resolve_clips(trimmed);
        self.start_playback(trimmed, &clips, trigger, settings)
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
        self.start_playback(label, &bounded, trigger, settings)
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

        if self
            .speaking
            .compare_exchange(false, true, Ordering::SeqCst, Ordering::SeqCst)
            .is_err()
        {
            return SpeakOutcome {
                accepted: false,
                reason: "already speaking (overlap dropped)".into(),
                generation: self.generation(),
                clips: vec![],
                clip_urls: vec![],
            };
        }

        let has_dir = self.voice_dir.read().map(|g| g.is_some()).unwrap_or(false);
        let clip_urls: Vec<String> = clips
            .iter()
            .filter(|k| !has_dir || self.clip_exists(k))
            .map(|k| format!("/voice/{k}.mp3"))
            .collect();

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
        let mut out = Vec::with_capacity(6);
        let push_if = |list: &mut Vec<String>, candidate: String| {
            if list.len() < MAX_CLIPS_PER_UTTERANCE && self.clip_exists(&candidate) {
                list.push(candidate);
            }
        };

        let intro_variant = (Utc::now().timestamp() as usize % 3) + 1;
        let intro = format!("transition/current_intro_{intro_variant}");
        if self.clip_exists(&intro) {
            out.push(intro);
        } else {
            push_if(&mut out, "transition/current_intro_1".into());
        }

        if let Ok(t) = w.temp.trim().parse::<i32>() {
            let clamped = t.clamp(-40, 120);
            push_if(&mut out, format!("temp/{clamped}"));
        }

        let cond_slug = slugify(&w.condition);
        if !cond_slug.is_empty() {
            push_if(&mut out, format!("condition/{cond_slug}"));
        }

        let city_slug = slugify(&w.city);
        if !city_slug.is_empty() {
            let city_in = format!("city_in/{city_slug}");
            if self.clip_exists(&city_in) {
                out.push(city_in);
            } else {
                push_if(&mut out, format!("city/{city_slug}"));
            }
        }

        if let Some(state_name) = state_code_to_slug(&w.state) {
            push_if(&mut out, format!("state/{state_name}"));
        }

        out
    }

    /// Marks speech finished only if the caller's generation matches the current generation.
    pub fn finish(&self, gen: u64) {
        if self.generation.load(Ordering::SeqCst) == gen {
            self.speaking.store(false, Ordering::SeqCst);
            if let Ok(mut g) = self.active_playback.write() {
                *g = None;
            }
        }
    }

    /// v9.5.3 stop semantics: bump generation and clear active playback immediately.
    pub fn stop(&self) -> u64 {
        let gen = self.generation.fetch_add(1, Ordering::SeqCst) + 1;
        self.speaking.store(false, Ordering::SeqCst);
        if let Ok(mut g) = self.active_playback.write() {
            *g = None;
        }
        gen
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
        }
    }
}

fn is_safe_rel_path(s: &str) -> bool {
    !s.is_empty() && !s.contains("..") && !s.contains('\\') && !s.starts_with('/')
}

fn slugify(s: &str) -> String {
    s.trim()
        .to_ascii_lowercase()
        .chars()
        .map(|c| if c.is_ascii_alphanumeric() { c } else { '_' })
        .collect::<String>()
        .split('_')
        .filter(|p| !p.is_empty())
        .collect::<Vec<_>>()
        .join("_")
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
        (dir, store)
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
        engine.finish(boot_ok.generation);
        assert!(!engine.is_speaking());

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn weather_clip_builder_and_path_safety() {
        let (dir, settings) = test_settings();
        let vdir = dir.join("voice");
        for rel in [
            "transition/current_intro_1.mp3",
            "temp/41.mp3",
            "condition/clear.mp3",
            "city_in/cassville.mp3",
            "state/west_virginia.mp3",
        ] {
            let p = vdir.join(rel);
            fs::create_dir_all(p.parent().unwrap()).unwrap();
            fs::write(p, b"mp3").unwrap();
        }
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
}
