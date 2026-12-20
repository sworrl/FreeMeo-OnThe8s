use std::collections::HashMap;
use std::fs;
use std::path::Path;
use std::sync::atomic::{AtomicBool, AtomicU64, Ordering};
use std::sync::RwLock;

use serde::{Deserialize, Serialize};

use crate::config::SettingsStore;
use crate::Result;

const MAX_PHRASES: usize = 4096;
const MAX_UTTERANCE_WORDS: usize = 64;
const MAX_CLIPS_PER_UTTERANCE: usize = 32;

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
pub struct SpeakOutcome {
    pub accepted: bool,
    pub reason: String,
    pub generation: u64,
    pub clips: Vec<String>,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct VoiceStatus {
    pub speaking: bool,
    pub muted: bool,
    pub generation: u64,
    pub phrase_count: usize,
    pub last_text: String,
    pub boot_enabled: bool,
    pub announce_move_enabled: bool,
}

pub struct VoiceEngine {
    phrases: RwLock<HashMap<String, String>>,
    reverse: RwLock<HashMap<String, String>>,
    speaking: AtomicBool,
    muted: AtomicBool,
    generation: AtomicU64,
    last_text: RwLock<String>,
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
            speaking: AtomicBool::new(false),
            muted: AtomicBool::new(false),
            generation: AtomicU64::new(0),
            last_text: RwLock::new(String::new()),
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
            };
        }

        if trigger == SpeakTrigger::Boot && !settings.is_truthy("voice_boot_enabled") {
            return SpeakOutcome {
                accepted: false,
                reason: "voice_boot_enabled is off".into(),
                generation: self.generation(),
                clips: vec![],
            };
        }

        if trigger == SpeakTrigger::LocationMove && !settings.is_truthy("voice_announce_move") {
            return SpeakOutcome {
                accepted: false,
                reason: "voice_announce_move is off".into(),
                generation: self.generation(),
                clips: vec![],
            };
        }

        if self.is_muted() || settings.is_truthy("voice_muted") {
            return SpeakOutcome {
                accepted: false,
                reason: "muted".into(),
                generation: self.generation(),
                clips: vec![],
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
            };
        }

        let gen = self.generation.fetch_add(1, Ordering::SeqCst) + 1;
        if let Ok(mut g) = self.last_text.write() {
            *g = trimmed.to_string();
        }
        let clips = self.resolve_clips(trimmed);

        SpeakOutcome {
            accepted: true,
            reason: "started".into(),
            generation: gen,
            clips,
        }
    }

    /// Marks speech finished only if the caller's generation matches the current generation.
    pub fn finish(&self, gen: u64) {
        if self.generation.load(Ordering::SeqCst) == gen {
            self.speaking.store(false, Ordering::SeqCst);
        }
    }

    /// v9.5.3 stop semantics: bump generation so any delayed clip callbacks abort immediately.
    pub fn stop(&self) -> u64 {
        let gen = self.generation.fetch_add(1, Ordering::SeqCst) + 1;
        self.speaking.store(false, Ordering::SeqCst);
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

        // Greedy longest-phrase match (bounded: up to 8 words/span, 64 words, 32 clips)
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
            last_text,
            boot_enabled: settings.is_truthy("voice_boot_enabled"),
            announce_move_enabled: settings.is_truthy("voice_announce_move"),
        }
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

    fn test_settings() -> (std::path::PathBuf, SettingsStore) {
        let dir = std::env::temp_dir().join(format!("freemeo_voice_{}", rand::random::<u64>()));
        let store = SettingsStore::open(&dir).unwrap();
        (dir, store)
    }

    #[test]
    fn v953_voice_guards_and_stop_generation() {
        let (dir, settings) = test_settings();
        let engine = VoiceEngine::new();

        // Boot & move blocked by default
        assert!(!engine.speak("Booting", SpeakTrigger::Boot, &settings).accepted);
        assert!(
            !engine
                .speak("Moved to Morgantown", SpeakTrigger::LocationMove, &settings)
                .accepted
        );

        // Manual accepted; overlapping call dropped instead of queued
        let first = engine.speak("Current conditions", SpeakTrigger::Manual, &settings);
        assert!(first.accepted);
        let overlap = engine.speak("Stale queued phrase", SpeakTrigger::Manual, &settings);
        assert!(!overlap.accepted);
        assert!(overlap.reason.contains("overlap"));

        // Stop invalidates active generation immediately
        let stop_gen = engine.stop();
        assert!(stop_gen > first.generation);
        assert!(!engine.is_speaking());

        // Muted check runs before speaking
        engine.set_muted(true);
        let muted = engine.speak("Local on the 8s", SpeakTrigger::WeatherCycle, &settings);
        assert!(!muted.accepted);
        assert_eq!(muted.reason, "muted");

        // Enable boot gate explicitly
        engine.set_muted(false);
        settings.set("voice_boot_enabled", "true").unwrap();
        let boot_ok = engine.speak("Booting", SpeakTrigger::Boot, &settings);
        assert!(boot_ok.accepted);
        engine.finish(boot_ok.generation);
        assert!(!engine.is_speaking());

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn greedy_phrase_resolution() {
        let engine = VoiceEngine::new();
        {
            let mut p = engine.phrases.write().unwrap();
            let mut r = engine.reverse.write().unwrap();
            p.insert("transition/current_intro_1".into(), "Current conditions".into());
            r.insert("current conditions".into(), "transition/current_intro_1".into());
            p.insert("temp/46".into(), "forty six degrees".into());
            r.insert("forty six degrees".into(), "temp/46".into());
        }
        let clips = engine.resolve_clips("Current conditions, forty six degrees!");
        assert_eq!(clips, vec!["transition/current_intro_1", "temp/46"]);
    }
}
