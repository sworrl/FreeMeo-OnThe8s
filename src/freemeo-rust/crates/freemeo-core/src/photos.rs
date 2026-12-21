use std::fs;
use std::path::{Path, PathBuf};
use std::sync::RwLock;
use std::time::{Duration, Instant};

use serde::{Deserialize, Serialize};
use sha2::{Digest, Sha256};

use crate::{CoreError, Result};

const ALLOWED_EXTS: &[&str] = &["jpg", "jpeg", "png", "gif", "webp"];
pub const MAX_PHOTOS: usize = 2000;
pub const MAX_PHOTO_BYTES: usize = 20 * 1024 * 1024;
const MAX_RECEIPTS: usize = 4096;

#[derive(Debug, Clone, Copy, PartialEq, Eq, Serialize, Deserialize)]
#[serde(rename_all = "UPPERCASE")]
pub enum DisplayMode {
    Photo,
    Weather,
}

impl DisplayMode {
    pub fn as_str(&self) -> &'static str {
        match self {
            DisplayMode::Photo => "PHOTO",
            DisplayMode::Weather => "WEATHER",
        }
    }
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct PhotoEntry {
    pub name: String,
    pub size_bytes: u64,
    pub modified_ms: i64,
}

struct PhotoInner {
    mode: DisplayMode,
    running: bool,
    night_mode: bool,
    current_screen: String,
    index: usize,
    entries: Vec<PhotoEntry>,
    receipts: std::collections::HashSet<String>,
    mode_entered_at: Instant,
    last_photo_advance: Instant,
}

pub struct PhotoManager {
    photos_dir: PathBuf,
    inner: RwLock<PhotoInner>,
}

impl PhotoManager {
    pub fn open(photos_dir: impl AsRef<Path>) -> Result<Self> {
        let photos_dir = photos_dir.as_ref().to_path_buf();
        let _ = fs::create_dir_all(&photos_dir);
        let mgr = Self {
            photos_dir,
            inner: RwLock::new(PhotoInner {
                mode: DisplayMode::Photo,
                running: true,
                night_mode: false,
                current_screen: "Photo Mode".into(),
                index: 0,
                entries: Vec::new(),
                receipts: std::collections::HashSet::new(),
                mode_entered_at: Instant::now(),
                last_photo_advance: Instant::now(),
            }),
        };
        mgr.rescan()?;
        Ok(mgr)
    }

    pub fn rescan(&self) -> Result<usize> {
        let mut entries = Vec::new();
        if self.photos_dir.is_dir() {
            for entry in fs::read_dir(&self.photos_dir)?.take(MAX_PHOTOS) {
                let entry = entry?;
                let path = entry.path();
                if !path.is_file() {
                    continue;
                }
                let ext = path
                    .extension()
                    .and_then(|e| e.to_str())
                    .map(|s| s.to_ascii_lowercase())
                    .unwrap_or_default();
                if !ALLOWED_EXTS.contains(&ext.as_str()) {
                    continue;
                }
                let meta = entry.metadata()?;
                let modified_ms = meta
                    .modified()
                    .ok()
                    .and_then(|t| t.duration_since(std::time::UNIX_EPOCH).ok())
                    .map(|d| d.as_millis() as i64)
                    .unwrap_or(0);
                if let Some(name) = path.file_name().and_then(|n| n.to_str()) {
                    entries.push(PhotoEntry {
                        name: name.to_string(),
                        size_bytes: meta.len(),
                        modified_ms,
                    });
                }
            }
        }
        entries.sort_by(|a, b| a.name.cmp(&b.name));
        let count = entries.len();
        if let Ok(mut inner) = self.inner.write() {
            inner.entries = entries;
            if inner.index >= count && count > 0 {
                inner.index = 0;
            }
        }
        Ok(count)
    }

    pub fn mode(&self) -> DisplayMode {
        self.inner.read().map(|g| g.mode).unwrap_or(DisplayMode::Photo)
    }

    pub fn set_mode(&self, mode: DisplayMode) {
        if let Ok(mut g) = self.inner.write() {
            let now = Instant::now();
            g.mode = mode;
            g.mode_entered_at = now;
            if mode == DisplayMode::Photo {
                g.last_photo_advance = now;
            }
            g.current_screen = match mode {
                DisplayMode::Photo => "Photo Mode".into(),
                DisplayMode::Weather => "Current Conditions".into(),
            };
        }
    }

    pub fn mode_elapsed(&self) -> Duration {
        self.inner
            .read()
            .map(|g| g.mode_entered_at.elapsed())
            .unwrap_or_default()
    }

    pub fn advance_if_due(&self, interval: Duration) -> Option<String> {
        let mut g = self.inner.write().ok()?;
        if g.mode != DisplayMode::Photo || !g.running || g.entries.len() <= 1 {
            return None;
        }
        if g.last_photo_advance.elapsed() < interval {
            return None;
        }
        g.index = (g.index + 1) % g.entries.len();
        g.last_photo_advance = Instant::now();
        Some(g.entries[g.index].name.clone())
    }

    pub fn is_running(&self) -> bool {
        self.inner.read().map(|g| g.running).unwrap_or(true)
    }

    pub fn set_running(&self, running: bool) {
        if let Ok(mut g) = self.inner.write() {
            g.running = running;
        }
    }

    pub fn is_night_mode(&self) -> bool {
        self.inner.read().map(|g| g.night_mode).unwrap_or(false)
    }

    pub fn set_night_mode(&self, night: bool) {
        if let Ok(mut g) = self.inner.write() {
            g.night_mode = night;
        }
    }

    pub fn current_screen(&self) -> String {
        self.inner
            .read()
            .map(|g| g.current_screen.clone())
            .unwrap_or_else(|_| "Photo Mode".into())
    }

    pub fn set_current_screen(&self, screen: impl Into<String>) {
        if let Ok(mut g) = self.inner.write() {
            g.current_screen = screen.into();
        }
    }

    pub fn list(&self) -> Vec<PhotoEntry> {
        self.inner.read().map(|g| g.entries.clone()).unwrap_or_default()
    }

    pub fn count(&self) -> usize {
        self.inner.read().map(|g| g.entries.len()).unwrap_or(0)
    }

    pub fn current_photo(&self) -> Option<String> {
        self.inner
            .read()
            .ok()
            .and_then(|g| g.entries.get(g.index).map(|e| e.name.clone()))
    }

    pub fn next_photo(&self) -> Option<String> {
        let mut g = self.inner.write().ok()?;
        if g.entries.is_empty() {
            return None;
        }
        g.index = (g.index + 1) % g.entries.len();
        g.last_photo_advance = Instant::now();
        Some(g.entries[g.index].name.clone())
    }

    pub fn resolve_file(&self, name: &str) -> Result<PathBuf> {
        if name.contains("..") || name.contains('/') || name.contains('\\') {
            return Err(CoreError::InvalidInput("invalid photo filename".into()));
        }
        let path = self.photos_dir.join(name);
        if !path.is_file() {
            return Err(CoreError::NotFound(format!("photo {name}")));
        }
        Ok(path)
    }

    pub fn save_upload(&self, filename: &str, bytes: &[u8]) -> Result<(String, bool)> {
        if bytes.is_empty() {
            return Err(CoreError::InvalidInput("empty photo upload".into()));
        }
        if bytes.len() > MAX_PHOTO_BYTES {
            return Err(CoreError::InvalidInput("photo exceeds 20 MB limit".into()));
        }
        let safe_name: String = Path::new(filename)
            .file_name()
            .and_then(|n| n.to_str())
            .unwrap_or("upload.jpg")
            .chars()
            .filter(|c| c.is_ascii_alphanumeric() || *c == '.' || *c == '_' || *c == '-')
            .collect();
        let hash = hex::encode(Sha256::digest(bytes));
        {
            let inner = self
                .inner
                .read()
                .map_err(|_| CoreError::Crypto("photo lock poisoned".into()))?;
            if inner.receipts.contains(&hash) {
                return Ok((safe_name, true));
            }
        }
        let target = self.photos_dir.join(&safe_name);
        fs::write(&target, bytes)?;
        if let Ok(mut inner) = self.inner.write() {
            if inner.receipts.len() >= MAX_RECEIPTS {
                inner.receipts.clear();
            }
            inner.receipts.insert(hash);
        }
        self.rescan()?;
        Ok((safe_name, false))
    }

    pub fn delete(&self, name: &str) -> Result<()> {
        let path = self.resolve_file(name)?;
        fs::remove_file(path)?;
        self.rescan()?;
        Ok(())
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn advance_if_due_cycles_in_photo_mode_only() {
        let dir = std::env::temp_dir().join(format!("freemeo_photo_test_{}", std::process::id()));
        let _ = fs::remove_dir_all(&dir);
        fs::create_dir_all(&dir).unwrap();
        fs::write(dir.join("a.jpg"), b"aaa").unwrap();
        fs::write(dir.join("b.jpg"), b"bbb").unwrap();

        let mgr = PhotoManager::open(&dir).unwrap();
        assert_eq!(mgr.current_photo().as_deref(), Some("a.jpg"));
        assert_eq!(mgr.advance_if_due(Duration::from_secs(60)), None);
        assert_eq!(mgr.advance_if_due(Duration::ZERO).as_deref(), Some("b.jpg"));
        assert_eq!(mgr.current_photo().as_deref(), Some("b.jpg"));

        mgr.set_mode(DisplayMode::Weather);
        assert_eq!(mgr.advance_if_due(Duration::ZERO), None);
        assert_eq!(mgr.current_photo().as_deref(), Some("b.jpg"));

        let _ = fs::remove_dir_all(&dir);
    }
}
