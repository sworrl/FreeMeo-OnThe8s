use std::collections::{HashMap, HashSet};
use std::fs;
use std::path::{Path, PathBuf};
use std::sync::RwLock;

use chrono::Utc;
use hmac::{Hmac, Mac};
use rand::Rng;
use serde::{Deserialize, Serialize};
use sha2::{Digest, Sha512};

use crate::config::atomic_write;
use crate::{CoreError, Result};

const PAIRING_TIMEOUT_MS: i64 = 300_000;
const TIMESTAMP_WINDOW_S: i64 = 300;
const MAX_NONCES: usize = 1000;
const RATE_LIMIT_PER_MIN: usize = 60;
const MAX_PAIRED_DEVICES: usize = 32;
const MAX_RATE_TRACKED_KEYS: usize = 64;
const PAIRING_FILE: &str = "pairing.json";

type HmacSha512 = Hmac<Sha512>;

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct PairingSession {
    pub pairing_id: String,
    pub code: String,
    pub expires_at_ms: i64,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct PairedDevice {
    pub phone_id: String,
    pub phone_name: String,
    pub secret_hash: String,
    pub app_cert_hash: String,
    pub paired_at: i64,
    pub last_seen: i64,
    pub permissions: Vec<String>,
    pub revoked: bool,
}

pub struct CompletePairingReq<'a> {
    pub pairing_id: &'a str,
    pub phone_id: &'a str,
    pub phone_name: &'a str,
    pub app_cert_hash: &'a str,
    pub timestamp_s: i64,
    pub nonce: &'a str,
    pub signature: &'a str,
}

pub struct CompletePairingV1Req<'a> {
    pub pairing_id: &'a str,
    pub phone_id: &'a str,
    pub phone_name: &'a str,
    pub app_cert_hash: &'a str,
    pub timestamp_s: i64,
    pub nonce: &'a str,
    pub raw_body: &'a [u8],
    pub signature: &'a str,
}

pub struct VerifyReq<'a> {
    pub phone_id: &'a str,
    pub method: &'a str,
    pub path: &'a str,
    pub timestamp_s: i64,
    pub nonce: &'a str,
    pub body: &'a [u8],
    pub signature: &'a str,
}

struct PairingInner {
    active: Option<PairingSession>,
    devices: Vec<PairedDevice>,
    nonces: HashSet<String>,
    nonce_order: Vec<String>,
    rate_window: HashMap<String, Vec<i64>>,
}

pub struct PairingManager {
    data_dir: PathBuf,
    frame_id: String,
    inner: RwLock<PairingInner>,
}

impl PairingManager {
    pub fn open(data_dir: impl AsRef<Path>, device_seed: &str) -> Result<Self> {
        let data_dir = data_dir.as_ref().to_path_buf();
        let _ = fs::create_dir_all(&data_dir);
        let frame_id = sha512_hex(format!("{device_seed}|freemeo-frame").as_bytes())[..32].to_string();

        let devices: Vec<PairedDevice> = fs::read_to_string(data_dir.join(PAIRING_FILE))
            .ok()
            .and_then(|s| serde_json::from_str(&s).ok())
            .unwrap_or_default();

        Ok(Self {
            data_dir,
            frame_id,
            inner: RwLock::new(PairingInner {
                active: None,
                devices,
                nonces: HashSet::new(),
                nonce_order: Vec::new(),
                rate_window: HashMap::new(),
            }),
        })
    }

    pub fn frame_id(&self) -> &str {
        &self.frame_id
    }

    pub fn start_pairing(&self) -> PairingSession {
        let mut rng = rand::thread_rng();
        let code = format!("{:06}", rng.gen_range(0..1_000_000));
        let mut id_bytes = [0u8; 16];
        rng.fill(&mut id_bytes);
        let session = PairingSession {
            pairing_id: hex::encode(id_bytes),
            code,
            expires_at_ms: Utc::now().timestamp_millis() + PAIRING_TIMEOUT_MS,
        };
        if let Ok(mut g) = self.inner.write() {
            g.active = Some(session.clone());
        }
        session
    }

    pub fn active_pairing(&self) -> Option<PairingSession> {
        let now = Utc::now().timestamp_millis();
        let mut g = self.inner.write().ok()?;
        if let Some(s) = &g.active {
            if now <= s.expires_at_ms {
                return Some(s.clone());
            }
        }
        g.active = None;
        None
    }

    pub fn derive_secret(&self, code: &str, pairing_id: &str, phone_id: &str) -> String {
        let msg = format!("{code}|{pairing_id}|{}|{phone_id}", self.frame_id);
        sha512_hex(msg.as_bytes())
    }

    pub fn derive_secret_v1(&self, code: &str, pairing_id: &str, phone_id: &str) -> String {
        let ikm = format!("{code}|{pairing_id}|{}|{phone_id}", self.frame_id);
        let salt = sha512_hex(format!("{}{phone_id}", self.frame_id).as_bytes());
        let prk = hmac_sha512_hex(&ikm, &salt);
        hmac_sha512_hex("freemeo-pair-v1", &prk)
    }

    pub fn complete_pairing_v1(&self, req: &CompletePairingV1Req<'_>) -> Result<bool> {
        let now_ms = Utc::now().timestamp_millis();
        let now_s = now_ms / 1000;
        if (now_s - req.timestamp_s).abs() > TIMESTAMP_WINDOW_S {
            return Ok(false);
        }
        let session = match self.active_pairing() {
            Some(s) if s.pairing_id == req.pairing_id => s,
            _ => return Ok(false),
        };
        let secret = self.derive_secret_v1(&session.code, req.pairing_id, req.phone_id);
        let body_hash = sha512_hex(req.raw_body);
        let canonical = format!(
            "POST\n/api/pair/complete\n{body_hash}\n{}\n{}\npair_complete",
            req.timestamp_s, req.nonce
        );
        if !verify_hmac(&canonical, &secret, req.signature) {
            return Ok(false);
        }
        let secret_hash = sha512_hex(secret.as_bytes());
        let dev = PairedDevice {
            phone_id: req.phone_id.to_string(),
            phone_name: req.phone_name.to_string(),
            secret_hash,
            app_cert_hash: req.app_cert_hash.to_string(),
            paired_at: now_ms,
            last_seen: now_ms,
            permissions: vec!["upload".into(), "control".into()],
            revoked: false,
        };
        {
            let mut g = self
                .inner
                .write()
                .map_err(|_| CoreError::Crypto("pairing lock poisoned".into()))?;
            g.active = None;
            g.devices.retain(|d| d.phone_id != req.phone_id);
            if g.devices.len() >= MAX_PAIRED_DEVICES {
                g.devices.remove(0);
            }
            g.devices.push(dev);
        }
        self.persist()?;
        Ok(true)
    }

    pub fn is_phone_paired(&self, phone_id: &str) -> bool {
        if phone_id.is_empty() {
            return false;
        }
        self.inner
            .read()
            .map(|g| g.devices.iter().any(|d| d.phone_id == phone_id && !d.revoked))
            .unwrap_or(false)
    }

    pub fn complete_pairing(&self, req: &CompletePairingReq<'_>) -> Result<bool> {
        let now_ms = Utc::now().timestamp_millis();
        let now_s = now_ms / 1000;
        if (now_s - req.timestamp_s).abs() > TIMESTAMP_WINDOW_S {
            return Ok(false);
        }
        let session = match self.active_pairing() {
            Some(s) if s.pairing_id == req.pairing_id => s,
            _ => return Ok(false),
        };
        let secret = self.derive_secret(&session.code, req.pairing_id, req.phone_id);
        let canonical = format!(
            "PAIR|{}|{}|{}|{}",
            req.pairing_id, req.phone_id, req.timestamp_s, req.nonce
        );
        if !verify_hmac(&canonical, &secret, req.signature) {
            return Ok(false);
        }
        let secret_hash = sha512_hex(secret.as_bytes());
        let dev = PairedDevice {
            phone_id: req.phone_id.to_string(),
            phone_name: req.phone_name.to_string(),
            secret_hash,
            app_cert_hash: req.app_cert_hash.to_string(),
            paired_at: now_ms,
            last_seen: now_ms,
            permissions: vec!["upload".into(), "control".into()],
            revoked: false,
        };
        {
            let mut g = self
                .inner
                .write()
                .map_err(|_| CoreError::Crypto("pairing lock poisoned".into()))?;
            g.active = None;
            g.devices.retain(|d| d.phone_id != req.phone_id);
            if g.devices.len() >= MAX_PAIRED_DEVICES {
                g.devices.remove(0);
            }
            g.devices.push(dev);
        }
        self.persist()?;
        Ok(true)
    }

    pub fn verify_request(&self, req: &VerifyReq<'_>) -> bool {
        let now_ms = Utc::now().timestamp_millis();
        let now_s = now_ms / 1000;
        if (now_s - req.timestamp_s).abs() > TIMESTAMP_WINDOW_S {
            return false;
        }
        let mut g = match self.inner.write() {
            Ok(g) => g,
            Err(_) => return false,
        };
        if g.nonces.contains(req.nonce) {
            return false;
        }
        if !g.rate_window.contains_key(req.phone_id) && g.rate_window.len() >= MAX_RATE_TRACKED_KEYS
        {
            g.rate_window.retain(|_, ts| {
                ts.retain(|t| now_ms - *t < 60_000);
                !ts.is_empty()
            });
            if g.rate_window.len() >= MAX_RATE_TRACKED_KEYS {
                return false;
            }
        }
        let window = g.rate_window.entry(req.phone_id.to_string()).or_default();
        window.retain(|t| now_ms - *t < 60_000);
        if window.len() >= RATE_LIMIT_PER_MIN {
            return false;
        }
        window.push(now_ms);

        let secret_hash = match g
            .devices
            .iter()
            .find(|d| d.phone_id == req.phone_id && !d.revoked)
        {
            Some(d) => d.secret_hash.clone(),
            None => return false,
        };
        let body_hash = sha512_hex(req.body);
        let canonical = format!(
            "{}|{}|{}|{}|{body_hash}",
            req.method, req.path, req.timestamp_s, req.nonce
        );
        if !verify_hmac(&canonical, &secret_hash, req.signature) {
            return false;
        }
        g.nonces.insert(req.nonce.to_string());
        g.nonce_order.push(req.nonce.to_string());
        if g.nonce_order.len() > MAX_NONCES {
            let old = g.nonce_order.remove(0);
            g.nonces.remove(&old);
        }
        if let Some(d) = g.devices.iter_mut().find(|d| d.phone_id == req.phone_id) {
            d.last_seen = now_ms;
        }
        true
    }

    pub fn devices(&self) -> Vec<PairedDevice> {
        self.inner.read().map(|g| g.devices.clone()).unwrap_or_default()
    }

    pub fn revoke(&self, phone_id: &str) -> Result<bool> {
        let found = {
            let mut g = self
                .inner
                .write()
                .map_err(|_| CoreError::Crypto("pairing lock poisoned".into()))?;
            let mut hit = false;
            for d in &mut g.devices {
                if d.phone_id == phone_id {
                    d.revoked = true;
                    hit = true;
                }
            }
            hit
        };
        if found {
            self.persist()?;
        }
        Ok(found)
    }

    fn persist(&self) -> Result<()> {
        let snapshot = self
            .inner
            .read()
            .map_err(|_| CoreError::Crypto("pairing lock poisoned".into()))?
            .devices
            .clone();
        let bytes = serde_json::to_vec_pretty(&snapshot)?;
        atomic_write(&self.data_dir.join(PAIRING_FILE), &bytes)
    }
}

pub fn sha512_hex(data: &[u8]) -> String {
    hex::encode(Sha512::digest(data))
}

pub fn hmac_sha512_hex(data: &str, key: &str) -> String {
    let Ok(mut mac) = HmacSha512::new_from_slice(key.as_bytes()) else {
        return String::new();
    };
    mac.update(data.as_bytes());
    hex::encode(mac.finalize().into_bytes())
}

fn verify_hmac(data: &str, key: &str, sig_hex: &str) -> bool {
    let expected = hmac_sha512_hex(data, key);
    if expected.len() != sig_hex.len() {
        return false;
    }
    expected
        .bytes()
        .zip(sig_hex.bytes().map(|b| b.to_ascii_lowercase()))
        .fold(0u8, |acc, (a, b)| acc | (a ^ b))
        == 0
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn pairing_hmac_and_nonce_replay() {
        let dir = std::env::temp_dir().join(format!("freemeo_pair_{}", rand::random::<u64>()));
        let mgr = PairingManager::open(&dir, "test-frame-seed").unwrap();
        assert_eq!(mgr.frame_id().len(), 32);

        let sess = mgr.start_pairing();
        let ts = Utc::now().timestamp();
        let phone = "phone-1";
        let secret = mgr.derive_secret(&sess.code, &sess.pairing_id, phone);
        let sig = hmac_sha512_hex(&format!("PAIR|{}|{phone}|{ts}|n1", sess.pairing_id), &secret);
        assert!(mgr
            .complete_pairing(&CompletePairingReq {
                pairing_id: &sess.pairing_id,
                phone_id: phone,
                phone_name: "Pixel",
                app_cert_hash: "cert",
                timestamp_s: ts,
                nonce: "n1",
                signature: &sig,
            })
            .unwrap());

        let sh = sha512_hex(secret.as_bytes());
        let body = b"hello";
        let bh = sha512_hex(body);
        let req_sig = hmac_sha512_hex(&format!("POST|/api/photos/upload|{ts}|n2|{bh}"), &sh);
        let vreq = VerifyReq {
            phone_id: phone,
            method: "POST",
            path: "/api/photos/upload",
            timestamp_s: ts,
            nonce: "n2",
            body,
            signature: &req_sig,
        };
        assert!(mgr.verify_request(&vreq));
        // Replay rejected
        assert!(!mgr.verify_request(&vreq));

        let _ = fs::remove_dir_all(&dir);
    }

    #[test]
    fn pairing_v1_kotlin_client_compat() {
        let dir = std::env::temp_dir().join(format!("freemeo_pair_v1_{}", rand::random::<u64>()));
        let mgr = PairingManager::open(&dir, "test-v1-seed").unwrap();
        let sess = mgr.start_pairing();
        let ts = Utc::now().timestamp();
        let phone = "phone-v1";
        let raw_body = br#"{"pairing_id":"x","phone_id":"phone-v1"}"#;
        let secret = mgr.derive_secret_v1(&sess.code, &sess.pairing_id, phone);
        assert_eq!(secret.len(), 128);
        assert!(!mgr.is_phone_paired(phone));

        let canonical = format!(
            "POST\n/api/pair/complete\n{}\n{ts}\nn-v1\npair_complete",
            sha512_hex(raw_body)
        );
        let sig = hmac_sha512_hex(&canonical, &secret);
        assert!(mgr
            .complete_pairing_v1(&CompletePairingV1Req {
                pairing_id: &sess.pairing_id,
                phone_id: phone,
                phone_name: "Pixel 9",
                app_cert_hash: "cert-abc",
                timestamp_s: ts,
                nonce: "n-v1",
                raw_body,
                signature: &sig,
            })
            .unwrap());
        assert!(mgr.is_phone_paired(phone));
        assert!(mgr.revoke(phone).unwrap());
        assert!(!mgr.is_phone_paired(phone));

        let _ = fs::remove_dir_all(&dir);
    }
}
