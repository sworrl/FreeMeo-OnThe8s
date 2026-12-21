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
const MIN_PHOTO_BYTES: u64 = 256;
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
    cache_dir: PathBuf,
    inner: RwLock<PhotoInner>,
}

impl PhotoManager {
    pub fn open(photos_dir: impl AsRef<Path>) -> Result<Self> {
        let photos_dir = photos_dir.as_ref().to_path_buf();
        let cache_dir = photos_dir.join(".cache");
        Self::open_with_cache(photos_dir, cache_dir)
    }

    pub fn open_with_cache(
        photos_dir: impl AsRef<Path>,
        cache_dir: impl AsRef<Path>,
    ) -> Result<Self> {
        let photos_dir = photos_dir.as_ref().to_path_buf();
        let cache_dir = cache_dir.as_ref().to_path_buf();
        let _ = fs::create_dir_all(&photos_dir);
        let _ = fs::create_dir_all(&cache_dir);
        let mgr = Self {
            photos_dir,
            cache_dir,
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
                if meta.len() < MIN_PHOTO_BYTES {
                    continue;
                }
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

    pub fn current_entry(&self) -> Option<PhotoEntry> {
        self.inner
            .read()
            .ok()
            .and_then(|g| g.entries.get(g.index).cloned())
    }

    pub fn upcoming_photos(&self, count: usize) -> Vec<PhotoEntry> {
        let limit = count.min(8);
        if limit == 0 {
            return Vec::new();
        }
        let Ok(g) = self.inner.read() else {
            return Vec::new();
        };
        let len = g.entries.len();
        if len <= 1 {
            return Vec::new();
        }
        let take = limit.min(len - 1);
        let mut out = Vec::with_capacity(take);
        for offset in 1..=take {
            out.push(g.entries[(g.index + offset) % len].clone());
        }
        out
    }

    pub fn resolve_cached_variant(&self, name: &str, tier: &str) -> Result<(PathBuf, &'static str)> {
        let orig = self.resolve_file(name)?;
        let mime = photo_mime_from_name(name);
        if tier != "display" && tier != "thumb" {
            return Ok((orig, mime));
        }
        let size_bytes = fs::metadata(&orig).map(|m| m.len()).unwrap_or(0);
        if size_bytes >= MIN_PHOTO_BYTES {
            let cached = self
                .cache_dir
                .join(tier)
                .join(format!("{name}.{size_bytes}.webp"));
            if let Ok(meta) = fs::metadata(&cached) {
                if meta.is_file() && meta.len() > 0 {
                    return Ok((cached, "image/webp"));
                }
            }
        }
        Ok((orig, mime))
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

fn photo_mime_from_name(name: &str) -> &'static str {
    let lower = name.to_ascii_lowercase();
    if lower.ends_with(".webp") {
        "image/webp"
    } else if lower.ends_with(".png") {
        "image/png"
    } else if lower.ends_with(".gif") {
        "image/gif"
    } else {
        "image/jpeg"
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
        let data = vec![b'x'; 512];
        fs::write(dir.join("a.jpg"), &data).unwrap();
        fs::write(dir.join("b.jpg"), &data).unwrap();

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

    #[test]
    fn filters_corrupt_stubs_upcoming_wraps_and_variant_cache() {
        let base = std::env::temp_dir().join(format!("freemeo_photo_cache_{}", std::process::id()));
        let photos = base.join("photos");
        let cache = base.join("cache");
        let _ = fs::remove_dir_all(&base);
        fs::create_dir_all(&photos).unwrap();
        fs::create_dir_all(cache.join("display")).unwrap();

        let stub = vec![b's'; 79];
        let a_data = vec![b'a'; 600];
        let b_data = vec![b'b'; 700];
        let c_data = vec![b'c'; 800];
        fs::write(photos.join("alpha3_test.jpg"), &stub).unwrap();
        fs::write(photos.join("a.webp"), &a_data).unwrap();
        fs::write(photos.join("b.jpg"), &b_data).unwrap();
        fs::write(photos.join("c.png"), &c_data).unwrap();

        let mgr = PhotoManager::open_with_cache(&photos, &cache).unwrap();
        assert_eq!(mgr.count(), 3);
        let up = mgr.upcoming_photos(4);
        assert_eq!(up.len(), 2);
        assert_eq!(up[0].name, "b.jpg");
        assert_eq!(up[1].name, "c.png");

        // Cache miss falls back to original.
        let (p_miss, mime_miss) = mgr.resolve_cached_variant("b.jpg", "display").unwrap();
        assert_eq!(p_miss, photos.join("b.jpg"));
        assert_eq!(mime_miss, "image/jpeg");

        // Cache hit serves webp variant.
        let cached_path = cache.join("display").join("b.jpg.700.webp");
        fs::write(&cached_path, b"RIFFwebp").unwrap();
        let (p_hit, mime_hit) = mgr.resolve_cached_variant("b.jpg", "display").unwrap();
        assert_eq!(p_hit, cached_path);
        assert_eq!(mime_hit, "image/webp");

        let _ = fs::remove_dir_all(&base);
    }
}
