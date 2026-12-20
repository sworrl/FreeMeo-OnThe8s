use std::sync::RwLock;

use serde::{Deserialize, Serialize};

use crate::config::SettingsStore;

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct MusicStatus {
    pub enabled: bool,
    pub playing: bool,
    pub volume: u32,
    pub ducked: bool,
    pub quality: String,
    pub track: String,
}

pub struct MusicController {
    inner: RwLock<MusicStatus>,
}

impl MusicController {
    pub fn from_settings(settings: &SettingsStore) -> Self {
        let enabled = settings.is_truthy("music_enabled");
        let volume = settings.get_u32("volume", 70).min(100);
        Self {
            inner: RwLock::new(MusicStatus {
                enabled,
                playing: enabled,
                volume,
                ducked: false,
                quality: "128k".into(),
                track: "Trammell Starks - Local Forecast".into(),
            }),
        }
    }

    pub fn status(&self, settings: &SettingsStore) -> MusicStatus {
        let mut s = self.inner.read().map(|g| g.clone()).unwrap_or(MusicStatus {
            enabled: false,
            playing: false,
            volume: 70,
            ducked: false,
            quality: "128k".into(),
            track: String::new(),
        });
        s.enabled = settings.is_truthy("music_enabled");
        s
    }

    pub fn play(&self, settings: &SettingsStore) {
        let _ = settings.set("music_enabled", "true");
        if let Ok(mut g) = self.inner.write() {
            g.enabled = true;
            g.playing = true;
        }
    }

    pub fn pause(&self, settings: &SettingsStore) {
        let _ = settings.set("music_enabled", "false");
        if let Ok(mut g) = self.inner.write() {
            g.enabled = false;
            g.playing = false;
        }
    }

    pub fn next_track(&self) {
        if let Ok(mut g) = self.inner.write() {
            g.track = if g.track.contains("Forecast") {
                "Trammell Starks - Smooth Horizon".into()
            } else {
                "Trammell Starks - Local Forecast".into()
            };
        }
    }

    pub fn set_volume(&self, volume: u32) {
        let clamped = volume.min(100);
        if let Ok(mut g) = self.inner.write() {
            g.volume = clamped;
        }
    }

    pub fn set_ducked(&self, ducked: bool) {
        if let Ok(mut g) = self.inner.write() {
            g.ducked = ducked;
        }
    }
}
