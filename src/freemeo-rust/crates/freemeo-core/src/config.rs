use std::collections::BTreeMap;
use std::fs;
use std::path::{Path, PathBuf};
use std::sync::RwLock;

use base64::engine::general_purpose::STANDARD as B64;
use base64::Engine;
use chacha20poly1305::aead::{Aead, KeyInit};
use chacha20poly1305::{ChaCha20Poly1305, Nonce};
use rand::RngCore;
use serde::{Deserialize, Serialize};

use crate::{CoreError, Result};

const SETTINGS_FILE: &str = "settings.json";
const SECRETS_FILE: &str = "secrets.json";
const DEVICE_KEY_FILE: &str = "device.key";
const MASK_VALUE: &str = "********";

#[derive(Debug, Clone, Serialize, Deserialize)]
struct EncryptedEntry {
    nonce: String,
    ciphertext: String,
}

pub struct SettingsStore {
    data_dir: PathBuf,
    cipher: ChaCha20Poly1305,
    settings: RwLock<BTreeMap<String, String>>,
    secrets: RwLock<BTreeMap<String, EncryptedEntry>>,
}

impl SettingsStore {
    pub fn open(data_dir: impl AsRef<Path>) -> Result<Self> {
        let data_dir = data_dir.as_ref().to_path_buf();
        fs::create_dir_all(&data_dir)?;

        let key = load_or_create_key(&data_dir.join(DEVICE_KEY_FILE))?;
        let cipher = ChaCha20Poly1305::new_from_slice(&key)
            .map_err(|e| CoreError::Crypto(format!("invalid key length: {e}")))?;

        let mut settings = default_settings();
        let settings_path = data_dir.join(SETTINGS_FILE);
        if settings_path.exists() {
            let raw = fs::read_to_string(&settings_path)?;
            if let Ok(loaded) = serde_json::from_str::<BTreeMap<String, String>>(&raw) {
                for (k, v) in loaded {
                    settings.insert(k, v);
                }
            }
        }

        let secrets_path = data_dir.join(SECRETS_FILE);
        let secrets = if secrets_path.exists() {
            let raw = fs::read_to_string(&secrets_path)?;
            serde_json::from_str::<BTreeMap<String, EncryptedEntry>>(&raw).unwrap_or_default()
        } else {
            BTreeMap::new()
        };

        let store = Self {
            data_dir,
            cipher,
            settings: RwLock::new(settings),
            secrets: RwLock::new(secrets),
        };
        if !settings_path.exists() {
            store.persist_settings()?;
        }
        Ok(store)
    }

    pub fn is_secret_key(key: &str) -> bool {
        key == "google_api_key"
            || key == "ote_api_key"
            || key.ends_with("_api_key")
            || key.ends_with("_point_key")
            || key.ends_with("_map_key")
            || key.ends_with("_webcams_key")
    }

    pub fn is_truthy_value(val: &str) -> bool {
        matches!(
            val.trim().to_ascii_lowercase().as_str(),
            "1" | "true" | "yes" | "on"
        )
    }

    pub fn get(&self, key: &str) -> Option<String> {
        if Self::is_secret_key(key) {
            return self.get_secret(key);
        }
        self.settings
            .read()
            .ok()
            .and_then(|map| map.get(key).cloned())
    }

    pub fn get_or(&self, key: &str, default: &str) -> String {
        self.get(key).unwrap_or_else(|| default.to_string())
    }

    pub fn get_f64(&self, key: &str, default: f64) -> f64 {
        self.get(key)
            .and_then(|s| s.parse::<f64>().ok())
            .unwrap_or(default)
    }

    pub fn get_u32(&self, key: &str, default: u32) -> u32 {
        self.get(key)
            .and_then(|s| s.parse::<u32>().ok())
            .unwrap_or(default)
    }

    pub fn is_truthy(&self, key: &str) -> bool {
        self.get(key)
            .map(|v| Self::is_truthy_value(&v))
            .unwrap_or(false)
    }

    pub fn set(&self, key: &str, value: &str) -> Result<()> {
        if Self::is_secret_key(key) {
            return self.set_secret(key, value);
        }
        {
            let mut map = self
                .settings
                .write()
                .map_err(|_| CoreError::Crypto("settings lock poisoned".into()))?;
            map.insert(key.to_string(), value.to_string());
        }
        self.persist_settings()
    }

    pub fn set_many(&self, entries: impl IntoIterator<Item = (String, String)>) -> Result<Vec<String>> {
        let mut updated = Vec::new();
        let mut touched_settings = false;
        let mut touched_secrets = false;
        for (k, v) in entries {
            if Self::is_secret_key(&k) {
                self.insert_secret_locked(&k, &v)?;
                touched_secrets = true;
            } else {
                let mut map = self
                    .settings
                    .write()
                    .map_err(|_| CoreError::Crypto("settings lock poisoned".into()))?;
                map.insert(k.clone(), v);
                touched_settings = true;
            }
            updated.push(k);
        }
        if touched_settings {
            self.persist_settings()?;
        }
        if touched_secrets {
            self.persist_secrets()?;
        }
        Ok(updated)
    }

    pub fn set_secret(&self, key: &str, value: &str) -> Result<()> {
        self.insert_secret_locked(key, value)?;
        self.persist_secrets()
    }

    pub fn get_secret(&self, key: &str) -> Option<String> {
        let entry = self
            .secrets
            .read()
            .ok()
            .and_then(|map| map.get(key).cloned())?;
        let nonce_bytes = B64.decode(&entry.nonce).ok()?;
        let ct = B64.decode(&entry.ciphertext).ok()?;
        if nonce_bytes.len() != 12 {
            return None;
        }
        let nonce = Nonce::from_slice(&nonce_bytes);
        let pt = self.cipher.decrypt(nonce, ct.as_ref()).ok()?;
        String::from_utf8(pt).ok()
    }

    pub fn has_secret(&self, key: &str) -> bool {
        self.get_secret(key)
            .map(|s| !s.trim().is_empty())
            .unwrap_or(false)
    }

    pub fn get_all_masked(&self) -> BTreeMap<String, String> {
        let mut out = self
            .settings
            .read()
            .map(|m| m.clone())
            .unwrap_or_default();
        if let Ok(secrets) = self.secrets.read() {
            for k in secrets.keys() {
                out.insert(k.clone(), MASK_VALUE.to_string());
            }
        }
        out
    }

    fn insert_secret_locked(&self, key: &str, value: &str) -> Result<()> {
        if value.trim().is_empty() {
            let mut secrets = self
                .secrets
                .write()
                .map_err(|_| CoreError::Crypto("secrets lock poisoned".into()))?;
            secrets.remove(key);
            return Ok(());
        }
        let mut nonce_bytes = [0u8; 12];
        rand::thread_rng().fill_bytes(&mut nonce_bytes);
        let nonce = Nonce::from_slice(&nonce_bytes);
        let ct = self
            .cipher
            .encrypt(nonce, value.as_bytes())
            .map_err(|e| CoreError::Crypto(format!("encrypt failed: {e}")))?;
        let entry = EncryptedEntry {
            nonce: B64.encode(nonce_bytes),
            ciphertext: B64.encode(ct),
        };
        let mut secrets = self
            .secrets
            .write()
            .map_err(|_| CoreError::Crypto("secrets lock poisoned".into()))?;
        secrets.insert(key.to_string(), entry);
        Ok(())
    }

    fn persist_settings(&self) -> Result<()> {
        let snapshot = self
            .settings
            .read()
            .map_err(|_| CoreError::Crypto("settings lock poisoned".into()))?
            .clone();
        let json = serde_json::to_string_pretty(&snapshot)?;
        atomic_write(&self.data_dir.join(SETTINGS_FILE), json.as_bytes())
    }

    fn persist_secrets(&self) -> Result<()> {
        let snapshot = self
            .secrets
            .read()
            .map_err(|_| CoreError::Crypto("secrets lock poisoned".into()))?
            .clone();
        let json = serde_json::to_string_pretty(&snapshot)?;
        atomic_write(&self.data_dir.join(SECRETS_FILE), json.as_bytes())
    }
}

pub fn default_settings() -> BTreeMap<String, String> {
    let mut m = BTreeMap::new();
    m.insert("lat".into(), "40.7128".into());
    m.insert("lon".into(), "-74.0060".into());
    m.insert("location_mode".into(), "auto".into());
    m.insert("location_detected".into(), "false".into());
    m.insert("music_enabled".into(), "true".into());
    m.insert("photos_enabled".into(), "true".into());
    m.insert("night_mode".into(), "false".into());
    m.insert("brightness".into(), "200".into());
    m.insert("volume".into(), "70".into());
    m.insert("voice_boot_enabled".into(), "false".into());
    m.insert("voice_announce_move".into(), "false".into());
    m.insert("voice_muted".into(), "false".into());
    m.insert("quiet_hours_enabled".into(), "true".into());
    m.insert("auto_update_enabled".into(), "true".into());
    m.insert("clock_accent".into(), "#FFD54F".into());
    m.insert("clock_opacity".into(), "220".into());
    m.insert("photo_interval_sec".into(), "30".into());
    m.insert("frame_name".into(), "FreeMeo OnThe8s".into());
    m
}

fn load_or_create_key(path: &Path) -> Result<[u8; 32]> {
    if path.exists() {
        let raw = fs::read_to_string(path)?;
        let bytes = hex::decode(raw.trim())
            .map_err(|e| CoreError::Crypto(format!("bad device.key hex: {e}")))?;
        if bytes.len() == 32 {
            let mut arr = [0u8; 32];
            arr.copy_from_slice(&bytes);
            return Ok(arr);
        }
    }
    let mut key = [0u8; 32];
    rand::thread_rng().fill_bytes(&mut key);
    atomic_write(path, hex::encode(key).as_bytes())?;
    Ok(key)
}

pub(crate) fn atomic_write(path: &Path, data: &[u8]) -> Result<()> {
    if let Some(parent) = path.parent() {
        fs::create_dir_all(parent)?;
    }
    let tmp = path.with_extension("tmp");
    fs::write(&tmp, data)?;
    fs::rename(&tmp, path)?;
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    fn temp_dir(label: &str) -> PathBuf {
        let p = std::env::temp_dir().join(format!(
            "freemeo_cfg_test_{}_{}",
            label,
            rand::random::<u64>()
        ));
        let _ = fs::remove_dir_all(&p);
        p
    }

    #[test]
    fn secrets_encrypt_and_mask_roundtrip() {
        let dir = temp_dir("secrets");
        let store = SettingsStore::open(&dir).unwrap();
        store.set("youtube_api_key", "yt-secret-123").unwrap();
        store.set("windy_webcams_key", "windy-456").unwrap();
        store.set("music_enabled", "1").unwrap();

        assert!(store.is_truthy("music_enabled"));
        assert_eq!(store.get("youtube_api_key").as_deref(), Some("yt-secret-123"));
        assert!(store.has_secret("windy_webcams_key"));

        let raw_secrets = fs::read_to_string(dir.join(SECRETS_FILE)).unwrap();
        assert!(!raw_secrets.contains("yt-secret-123"));
        assert!(!raw_secrets.contains("windy-456"));

        let masked = store.get_all_masked();
        assert_eq!(masked.get("youtube_api_key").map(String::as_str), Some(MASK_VALUE));

        let reopened = SettingsStore::open(&dir).unwrap();
        assert_eq!(
            reopened.get("youtube_api_key").as_deref(),
            Some("yt-secret-123")
        );
        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn truthy_accepts_one_and_true() {
        assert!(SettingsStore::is_truthy_value("1"));
        assert!(SettingsStore::is_truthy_value("true"));
        assert!(SettingsStore::is_truthy_value("TRUE"));
        assert!(!SettingsStore::is_truthy_value("0"));
        assert!(!SettingsStore::is_truthy_value("false"));
    }
}
