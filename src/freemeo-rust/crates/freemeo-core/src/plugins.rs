use std::collections::HashMap;
use std::fs;
use std::path::{Path, PathBuf};
use std::sync::{OnceLock, RwLock};
use std::time::Duration;

use chrono::{FixedOffset, Utc};
use rand::seq::SliceRandom;
use regex::Regex;
use serde::{Deserialize, Serialize};
use serde_json::{json, Value};
use tracing::warn;

use crate::config::{atomic_write, SettingsStore};
use crate::{CoreError, Result};

const HISTORY_KEEP_MS: i64 = 5_184_000_000; // 60 days
const HISTORY_MIN_GAP_MS: i64 = 3_300_000; // 55 min
const RECENT_PICKS: usize = 25;
const MAX_PLUGINS: usize = 32;
const MAX_CATALOG_ITEMS: usize = 256;
const MAX_HISTORY_POINTS: usize = 1500;
const MAX_SCRAPED_VIDEOS: usize = 31;
const UA: &str = "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0 Safari/537.36";

fn iso_dur_re() -> Option<&'static Regex> {
    static RE: OnceLock<Option<Regex>> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^P(?:(\d+)D)?(?:T(?:(\d+)H)?(?:(\d+)M)?(?:(\d+)S)?)?$").ok())
        .as_ref()
}

fn count_re() -> Option<&'static Regex> {
    static RE: OnceLock<Option<Regex>> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r"^([0-9]+(?:\.[0-9]+)?)\s*([KMB])?$").ok())
        .as_ref()
}

fn about_subs_re() -> Option<&'static Regex> {
    static RE: OnceLock<Option<Regex>> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r#""subscriberCountText":"([^"]+?)\s*subscribers?""#).ok())
        .as_ref()
}

fn about_views_re() -> Option<&'static Regex> {
    static RE: OnceLock<Option<Regex>> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r#""viewCountText":"([0-9,]+)\s*views?""#).ok())
        .as_ref()
}

fn about_vids_re() -> Option<&'static Regex> {
    static RE: OnceLock<Option<Regex>> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r#""videoCountText":"([0-9,]+)\s*videos?""#).ok())
        .as_ref()
}

fn about_title_re() -> Option<&'static Regex> {
    static RE: OnceLock<Option<Regex>> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r#"<meta property="og:title" content="([^"]+)""#).ok())
        .as_ref()
}

fn about_avatar_re() -> Option<&'static Regex> {
    static RE: OnceLock<Option<Regex>> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r#"<meta property="og:image" content="([^"]+)""#).ok())
        .as_ref()
}

fn video_id_re() -> Option<&'static Regex> {
    static RE: OnceLock<Option<Regex>> = OnceLock::new();
    RE.get_or_init(|| Regex::new(r#""videoId":"([A-Za-z0-9_-]{11})""#).ok())
        .as_ref()
}

fn video_title_re() -> Option<&'static Regex> {
    static RE: OnceLock<Option<Regex>> = OnceLock::new();
    RE.get_or_init(|| {
        Regex::new(
            r#""videoId":"([A-Za-z0-9_-]{11})".{0,1200}?"title":\{"runs":\[\{"text":"((?:[^"\\]|\\.)*)""#,
        )
        .ok()
    })
    .as_ref()
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct PluginDisplay {
    #[serde(default = "default_mode")]
    pub mode: String,
    #[serde(default = "default_freq")]
    pub frequency: u32,
    #[serde(default = "default_dur")]
    pub duration: u64,
    #[serde(default = "default_pos")]
    pub position: String,
    #[serde(default = "default_origin")]
    pub origin: String,
}

fn default_mode() -> String { "both".into() }
fn default_freq() -> u32 { 10 }
fn default_dur() -> u64 { 20000 }
fn default_pos() -> String { "fullscreen".into() }
fn default_origin() -> String { "file".into() }

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct PluginDataCfg {
    pub url: Option<String>,
    pub provider: Option<String>,
    #[serde(rename = "refreshInterval", default = "default_refresh")]
    pub refresh_interval: u64,
    #[serde(default)]
    pub headers: HashMap<String, String>,
}

fn default_refresh() -> u64 { 300 }

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct PluginSettingDef {
    #[serde(rename = "type")]
    pub kind: String,
    pub default: String,
    pub label: String,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct PluginManifest {
    pub id: String,
    pub name: String,
    pub version: String,
    pub author: String,
    pub description: String,
    pub card: String,
    pub display: PluginDisplay,
    pub data: PluginDataCfg,
    #[serde(default)]
    pub settings: HashMap<String, PluginSettingDef>,
}

struct LoadedPlugin {
    manifest: PluginManifest,
    asset_dir: PathBuf,
    state_dir: PathBuf,
    enabled: bool,
    settings: HashMap<String, String>,
    data: Value,
    last_fetch_ms: i64,
}

pub struct PluginManager {
    data_dir: PathBuf,
    plugins: RwLock<HashMap<String, LoadedPlugin>>,
}

impl PluginManager {
    pub fn load(assets_dir: impl AsRef<Path>, data_dir: impl AsRef<Path>) -> Result<Self> {
        let data_dir = data_dir.as_ref().to_path_buf();
        let plugins_root = assets_dir.as_ref().join("plugins");
        let mut map = HashMap::new();

        if plugins_root.is_dir() {
            for entry in fs::read_dir(&plugins_root)?.take(MAX_PLUGINS) {
                let entry = entry?;
                let path = entry.path();
                if !path.is_dir() {
                    continue;
                }
                let manifest_path = path.join("plugin.json");
                if !manifest_path.exists() {
                    continue;
                }
                let raw = fs::read_to_string(&manifest_path)?;
                let manifest: PluginManifest = match serde_json::from_str(&raw) {
                    Ok(m) => m,
                    Err(e) => {
                        warn!("Skipping invalid plugin manifest {}: {e}", manifest_path.display());
                        continue;
                    }
                };
                let state_dir = data_dir.join("plugins").join(&manifest.id).join("state");
                let _ = fs::create_dir_all(&state_dir);

                let mut settings = HashMap::new();
                for (k, def) in &manifest.settings {
                    settings.insert(k.clone(), def.default.clone());
                }
                let settings_file = state_dir.join("settings.json");
                if settings_file.exists() {
                    if let Ok(raw_s) = fs::read_to_string(&settings_file) {
                        if let Ok(saved) = serde_json::from_str::<HashMap<String, String>>(&raw_s) {
                            for (k, v) in saved {
                                settings.insert(k, v);
                            }
                        }
                    }
                }

                let data_file = state_dir.join(if manifest.data.provider.as_deref() == Some("youtube") {
                    "channel.json"
                } else {
                    "data.json"
                });
                let data = if data_file.exists() {
                    fs::read_to_string(&data_file)
                        .ok()
                        .and_then(|s| serde_json::from_str::<Value>(&s).ok())
                        .unwrap_or_else(|| json!({}))
                } else {
                    json!({})
                };
                let last_fetch_ms = data
                    .get("fetched_at")
                    .and_then(|v| v.as_i64())
                    .unwrap_or(0);

                map.insert(
                    manifest.id.clone(),
                    LoadedPlugin {
                        manifest,
                        asset_dir: path,
                        state_dir,
                        enabled: true,
                        settings,
                        data,
                        last_fetch_ms,
                    },
                );
            }
        }

        Ok(Self {
            data_dir,
            plugins: RwLock::new(map),
        })
    }

    pub fn list_ids(&self) -> Vec<String> {
        let mut ids: Vec<String> = self
            .plugins
            .read()
            .map(|m| m.keys().cloned().collect())
            .unwrap_or_default();
        ids.sort();
        ids
    }

    pub fn list_json(&self, settings_store: &SettingsStore) -> Value {
        let mut list = Vec::new();
        let has_yt_key = settings_store.has_secret("youtube_api_key");
        if let Ok(guard) = self.plugins.read() {
            let mut ids: Vec<_> = guard.keys().cloned().collect();
            ids.sort();
            for id in ids {
                if let Some(p) = guard.get(&id) {
                    list.push(plugin_summary_json(p, has_yt_key));
                }
            }
        }
        json!({ "plugins": list, "count": list.len() })
    }

    pub fn get_json(&self, id: &str, settings_store: &SettingsStore) -> Option<Value> {
        let has_yt_key = settings_store.has_secret("youtube_api_key");
        self.plugins
            .read()
            .ok()?
            .get(id)
            .map(|p| plugin_summary_json(p, has_yt_key))
    }

    pub fn get_plugin_payload(&self, id: &str) -> Option<(Value, Value, Value)> {
        let guard = self.plugins.read().ok()?;
        let p = guard.get(id)?;
        let meta = json!({
            "id": p.manifest.id,
            "name": p.manifest.name,
            "version": p.manifest.version,
            "author": p.manifest.author,
            "duration": p.manifest.display.duration,
            "position": p.manifest.display.position,
        });
        let cfg = serde_json::to_value(&p.settings).unwrap_or_else(|_| json!({}));
        Some((p.data.clone(), cfg, meta))
    }

    pub fn read_asset(&self, id: &str, rel_path: &str) -> Result<Option<(PathBuf, Vec<u8>)>> {
        if rel_path.contains("..") {
            return Err(CoreError::InvalidInput("path traversal rejected".into()));
        }
        let asset_dir = match self.plugins.read().ok().and_then(|m| m.get(id).map(|p| p.asset_dir.clone())) {
            Some(d) => d,
            None => return Ok(None),
        };
        let target = asset_dir.join(rel_path);
        if !target.is_file() {
            return Ok(None);
        }
        let bytes = fs::read(&target)?;
        Ok(Some((target, bytes)))
    }

    pub fn update_settings(&self, id: &str, updates: HashMap<String, String>) -> Result<()> {
        let (state_dir, snapshot) = {
            let mut guard = self
                .plugins
                .write()
                .map_err(|_| CoreError::Crypto("plugins lock poisoned".into()))?;
            let p = guard
                .get_mut(id)
                .ok_or_else(|| CoreError::NotFound(format!("plugin {id}")))?;
            for (k, v) in updates {
                if k == "enabled" {
                    p.enabled = SettingsStore::is_truthy_value(&v);
                } else {
                    p.settings.insert(k, v);
                }
            }
            (p.state_dir.clone(), p.settings.clone())
        };
        let json = serde_json::to_string_pretty(&snapshot)?;
        atomic_write(&state_dir.join("settings.json"), json.as_bytes())
    }

    pub async fn refresh_plugin(
        &self,
        id: &str,
        client: &reqwest::Client,
        settings_store: &SettingsStore,
    ) -> Result<Value> {
        let (manifest, state_dir, plugin_settings, existing_data) = {
            let guard = self
                .plugins
                .read()
                .map_err(|_| CoreError::Crypto("plugins lock poisoned".into()))?;
            let p = guard
                .get(id)
                .ok_or_else(|| CoreError::NotFound(format!("plugin {id}")))?;
            (
                p.manifest.clone(),
                p.state_dir.clone(),
                p.settings.clone(),
                p.data.clone(),
            )
        };

        let new_data = if manifest.data.provider.as_deref() == Some("youtube") {
            let channel = plugin_settings
                .get("channel")
                .map(String::as_str)
                .unwrap_or("@Fog-Bank");
            let kinds = plugin_settings
                .get("kinds")
                .map(String::as_str)
                .unwrap_or("all");
            let api_key = settings_store.get_secret("youtube_api_key");
            refresh_youtube(
                client,
                &state_dir,
                channel,
                kinds,
                api_key.as_deref(),
                existing_data,
            )
            .await
        } else if let Some(url) = manifest.data.url.as_deref() {
            refresh_http_json(client, url, &manifest.data.headers, &state_dir, existing_data).await
        } else {
            existing_data
        };

        let fetched_at = new_data
            .get("fetched_at")
            .and_then(|v| v.as_i64())
            .unwrap_or_else(|| Utc::now().timestamp_millis());

        if let Ok(mut guard) = self.plugins.write() {
            if let Some(p) = guard.get_mut(id) {
                p.data = new_data.clone();
                p.last_fetch_ms = fetched_at;
            }
        }
        Ok(new_data)
    }

    pub fn data_dir(&self) -> &Path {
        &self.data_dir
    }
}

fn plugin_summary_json(p: &LoadedPlugin, has_yt_key: bool) -> Value {
    let settings_arr: Vec<Value> = p
        .manifest
        .settings
        .iter()
        .map(|(k, def)| {
            let val = p.settings.get(k).cloned().unwrap_or_else(|| def.default.clone());
            json!({
                "key": k,
                "type": def.kind,
                "label": def.label,
                "default": def.default,
                "value": val,
            })
        })
        .collect();
    let data_bytes = serde_json::to_vec(&p.data).map(|b| b.len()).unwrap_or(0);
    let mut obj = json!({
        "id": p.manifest.id,
        "name": p.manifest.name,
        "version": p.manifest.version,
        "author": p.manifest.author,
        "description": p.manifest.description,
        "enabled": p.enabled,
        "mode": p.manifest.display.mode,
        "frequency": p.manifest.display.frequency,
        "duration": p.manifest.display.duration,
        "position": p.manifest.display.position,
        "origin": p.manifest.display.origin,
        "provider": p.manifest.data.provider,
        "dataUrl": p.manifest.data.url,
        "refreshInterval": p.manifest.data.refresh_interval,
        "dir": p.state_dir.display().to_string(),
        "lastFetch": p.last_fetch_ms,
        "dataBytes": data_bytes,
        "settings": settings_arr,
    });
    if p.manifest.data.provider.as_deref() == Some("youtube") {
        let ch = p.data.get("channel");
        let cat_size = p.data.pointer("/catalog/size").and_then(|v| v.as_u64()).unwrap_or(0);
        let hist_pts = p.data.get("history").and_then(|v| v.as_array()).map(|a| a.len()).unwrap_or(0);
        let next_video = p.data.get("video").map(|v| {
            json!({
                "id": v.get("video_id"),
                "title": v.get("title"),
                "kind": v.get("kind"),
                "duration_s": v.get("duration_s").unwrap_or(&json!(0)),
            })
        });
        obj["youtube"] = json!({
            "hasApiKey": has_yt_key,
            "source": p.data.get("source").and_then(|v| v.as_str()).unwrap_or("none"),
            "quotaToday": p.data.get("quota_today").and_then(|v| v.as_u64()).unwrap_or(0),
            "catalogSize": cat_size,
            "historyPoints": hist_pts,
            "fetchedAt": p.data.get("fetched_at").and_then(|v| v.as_i64()).unwrap_or(0),
            "channel": ch.and_then(|c| c.get("title")).and_then(|v| v.as_str()).unwrap_or(""),
            "subscribers": ch.and_then(|c| c.get("subscribers")).and_then(|v| v.as_u64()).unwrap_or(0),
            "views": ch.and_then(|c| c.get("views")).and_then(|v| v.as_u64()).unwrap_or(0),
            "videos": ch.and_then(|c| c.get("videos")).and_then(|v| v.as_u64()).unwrap_or(0),
            "nextVideo": next_video,
        });
    }
    obj
}

async fn refresh_http_json(
    client: &reqwest::Client,
    url: &str,
    headers: &HashMap<String, String>,
    state_dir: &Path,
    mut existing: Value,
) -> Value {
    let mut req = client.get(url).header("User-Agent", UA).timeout(Duration::from_secs(12));
    for (k, v) in headers {
        req = req.header(k, v);
    }
    match req.send().await {
        Ok(resp) if resp.status().is_success() => {
            if let Ok(mut val) = resp.json::<Value>().await {
                let now = Utc::now().timestamp_millis();
                if let Some(obj) = val.as_object_mut() {
                    obj.insert("fetched_at".into(), json!(now));
                } else {
                    val = json!({ "items": val, "fetched_at": now });
                }
                if let Ok(bytes) = serde_json::to_vec_pretty(&val) {
                    let _ = atomic_write(&state_dir.join("data.json"), &bytes);
                }
                return val;
            }
        }
        Ok(resp) => {
            warn!("Plugin fetch {url} returned HTTP {}", resp.status());
            if let Some(obj) = existing.as_object_mut() {
                obj.insert("error".into(), json!(format!("HTTP {}", resp.status())));
            }
        }
        Err(e) => {
            warn!("Plugin fetch {url} failed: {e}");
            if let Some(obj) = existing.as_object_mut() {
                obj.insert("error".into(), json!(e.to_string()));
            }
        }
    }
    existing
}

pub fn classify_video(title: &str) -> &'static str {
    let lower = title.to_lowercase();
    if lower.contains("one hour, every frame") {
        return "hourly";
    }
    if lower.contains("every frame of the day") {
        return "daily";
    }
    if lower.contains("in seconds")
        || lower.contains("sunrise")
        || lower.contains("sunset")
        || lower.contains("most alive hour")
        || lower.contains("#shorts")
        || lower
            .split([' ', '\u{00b7}', ':'])
            .any(|tok| tok == "short")
    {
        return "short";
    }
    "other"
}

pub fn parse_iso_duration(iso: &str) -> u32 {
    let Some(re) = iso_dur_re() else {
        return 0;
    };
    let Some(caps) = re.captures(iso.trim()) else {
        return 0;
    };
    let d: u32 = caps.get(1).and_then(|m| m.as_str().parse().ok()).unwrap_or(0);
    let h: u32 = caps.get(2).and_then(|m| m.as_str().parse().ok()).unwrap_or(0);
    let m: u32 = caps.get(3).and_then(|m| m.as_str().parse().ok()).unwrap_or(0);
    let s: u32 = caps.get(4).and_then(|m| m.as_str().parse().ok()).unwrap_or(0);
    d * 86400 + h * 3600 + m * 60 + s
}

pub fn parse_count(text: &str) -> u64 {
    let cleaned = text.trim().replace(',', "").to_uppercase();
    let Some(re) = count_re() else {
        return 0;
    };
    let Some(caps) = re.captures(&cleaned) else {
        return 0;
    };
    let base: f64 = caps.get(1).and_then(|m| m.as_str().parse().ok()).unwrap_or(0.0);
    let mult = match caps.get(2).map(|m| m.as_str()) {
        Some("K") => 1_000.0,
        Some("M") => 1_000_000.0,
        Some("B") => 1_000_000_000.0,
        _ => 1.0,
    };
    (base * mult).round() as u64
}

fn pacific_day_now() -> String {
    if let Some(pt) = FixedOffset::west_opt(8 * 3600) {
        return Utc::now().with_timezone(&pt).format("%Y-%m-%d").to_string();
    }
    Utc::now().format("%Y-%m-%d").to_string()
}

fn load_catalog(path: &Path) -> Vec<Value> {
    fs::read_to_string(path)
        .ok()
        .and_then(|s| serde_json::from_str::<Vec<Value>>(&s).ok())
        .unwrap_or_default()
}

fn merge_catalog(existing: &mut Vec<Value>, incoming: Vec<Value>) {
    let mut seen: HashMap<String, usize> = existing
        .iter()
        .enumerate()
        .filter_map(|(i, v)| v.get("video_id").and_then(|x| x.as_str()).map(|s| (s.to_string(), i)))
        .collect();
    for item in incoming {
        if let Some(id) = item.get("video_id").and_then(|v| v.as_str()) {
            if let Some(&idx) = seen.get(id) {
                existing[idx] = item;
            } else if existing.len() < MAX_CATALOG_ITEMS {
                seen.insert(id.to_string(), existing.len());
                existing.push(item);
            }
        }
    }
}

fn compute_deltas(history: &[Value], subs: u64, views: u64, videos: u64) -> Value {
    let now = Utc::now().timestamp_millis();
    let find_near = |target_age_ms: i64| -> Option<&Value> {
        let target = now - target_age_ms;
        history
            .iter()
            .filter(|h| h.get("ts").and_then(|v| v.as_i64()).map(|t| t <= target + 3_600_000).unwrap_or(false))
            .min_by_key(|h| (h.get("ts").and_then(|v| v.as_i64()).unwrap_or(0) - target).abs())
    };
    let mut out = json!({});
    if let Some(first_ts) = history.first().and_then(|h| h.get("ts")).and_then(|v| v.as_i64()) {
        out["since"] = json!(first_ts);
    }
    if let Some(d1) = find_near(86_400_000) {
        if let Some(ts) = d1.get("ts").and_then(|v| v.as_i64()) {
            if now - ts >= 18 * 3_600_000 {
                out["subs_day"] = json!(subs as i64 - d1.get("subs").and_then(|v| v.as_i64()).unwrap_or(0));
                out["views_day"] = json!(views as i64 - d1.get("views").and_then(|v| v.as_i64()).unwrap_or(0));
                out["videos_day"] = json!(videos as i64 - d1.get("videos").and_then(|v| v.as_i64()).unwrap_or(0));
            }
        }
    }
    if let Some(d7) = find_near(7 * 86_400_000) {
        if let Some(ts) = d7.get("ts").and_then(|v| v.as_i64()) {
            if now - ts >= 5 * 86_400_000 {
                out["subs_week"] = json!(subs as i64 - d7.get("subs").and_then(|v| v.as_i64()).unwrap_or(0));
                out["views_week"] = json!(views as i64 - d7.get("views").and_then(|v| v.as_i64()).unwrap_or(0));
                out["videos_week"] = json!(videos as i64 - d7.get("videos").and_then(|v| v.as_i64()).unwrap_or(0));
            }
        }
    }
    out
}

fn record_history(state: &mut Value, subs: u64, views: u64, videos: u64, now_ms: i64) {
    let mut history: Vec<Value> = state
        .get("history")
        .and_then(|v| v.as_array())
        .cloned()
        .unwrap_or_default();
    let should_push = history
        .last()
        .and_then(|h| h.get("ts"))
        .and_then(|v| v.as_i64())
        .map(|ts| now_ms - ts >= HISTORY_MIN_GAP_MS)
        .unwrap_or(true);
    if should_push {
        history.push(json!({
            "ts": now_ms,
            "subs": subs,
            "views": views,
            "videos": videos,
        }));
    }
    history.retain(|h| {
        h.get("ts")
            .and_then(|v| v.as_i64())
            .map(|ts| now_ms - ts <= HISTORY_KEEP_MS)
            .unwrap_or(false)
    });
    if history.len() > MAX_HISTORY_POINTS {
        let drop_n = history.len() - MAX_HISTORY_POINTS;
        history.drain(0..drop_n);
    }
    if let Some(obj) = state.as_object_mut() {
        obj.insert("history".into(), json!(history));
    }
}

fn pick_video(catalog: &[Value], kinds_csv: &str, recent_picks: &mut Vec<String>) -> Option<Value> {
    if catalog.is_empty() {
        return None;
    }
    let allowed: Vec<String> = if kinds_csv.trim().eq_ignore_ascii_case("all") || kinds_csv.trim().is_empty() {
        vec![]
    } else {
        kinds_csv
            .split(',')
            .map(|s| s.trim().to_ascii_lowercase())
            .filter(|s| !s.is_empty())
            .collect()
    };
    let filtered: Vec<&Value> = catalog
        .iter()
        .filter(|v| {
            if allowed.is_empty() {
                return true;
            }
            let k = v.get("kind").and_then(|x| x.as_str()).unwrap_or("other");
            allowed.iter().any(|a| a == k)
        })
        .collect();
    let pool: Vec<&Value> = if filtered.is_empty() { catalog.iter().collect() } else { filtered };
    let fresh: Vec<&Value> = pool
        .iter()
        .copied()
        .filter(|v| {
            v.get("video_id")
                .and_then(|x| x.as_str())
                .map(|id| !recent_picks.iter().any(|r| r == id))
                .unwrap_or(true)
        })
        .collect();
    let chosen_pool = if fresh.is_empty() { &pool } else { &fresh };
    let chosen = (*chosen_pool.choose(&mut rand::thread_rng())?).clone();
    if let Some(id) = chosen.get("video_id").and_then(|v| v.as_str()) {
        recent_picks.push(id.to_string());
        if recent_picks.len() > RECENT_PICKS {
            recent_picks.remove(0);
        }
    }
    Some(chosen)
}

async fn refresh_youtube(
    client: &reqwest::Client,
    state_dir: &Path,
    channel_spec: &str,
    kinds_csv: &str,
    api_key: Option<&str>,
    mut state: Value,
) -> Value {
    let now_ms = Utc::now().timestamp_millis();
    let catalog_path = state_dir.join("catalog.json");
    let state_path = state_dir.join("channel.json");
    let quota_path = state_dir.join("quota.json");
    let mut catalog = load_catalog(&catalog_path);

    let mut quota_today: u64 = fs::read_to_string(&quota_path)
        .ok()
        .and_then(|s| serde_json::from_str::<Value>(&s).ok())
        .filter(|v| v.get("day").and_then(|d| d.as_str()) == Some(pacific_day_now().as_str()))
        .and_then(|v| v.get("units").and_then(|u| u.as_u64()))
        .unwrap_or(0);

    let spec = if channel_spec.starts_with("UC") {
        format!("channel/{channel_spec}")
    } else if channel_spec.starts_with('@') {
        channel_spec.to_string()
    } else {
        format!("@{channel_spec}")
    };

    let mut source = "scrape";
    let mut err_msg: Option<String> = None;
    let mut ch_obj = state.get("channel").cloned().unwrap_or_else(|| json!({}));

    if let Some(key) = api_key.filter(|k| !k.trim().is_empty()) {
        let param = if channel_spec.starts_with("UC") {
            format!("id={channel_spec}")
        } else {
            let h = channel_spec.trim_start_matches('@');
            format!("forHandle=@{h}")
        };
        let url = format!(
            "https://www.googleapis.com/youtube/v3/channels?part=snippet,statistics,contentDetails&{param}&key={key}"
        );
        match client.get(&url).timeout(Duration::from_secs(12)).send().await {
            Ok(resp) if resp.status().is_success() => {
                if let Ok(json) = resp.json::<Value>().await {
                    quota_today += 1;
                    if let Ok(qbytes) =
                        serde_json::to_vec(&json!({ "day": pacific_day_now(), "units": quota_today }))
                    {
                        let _ = atomic_write(&quota_path, &qbytes);
                    }
                    if let Some(item) = json.pointer("/items/0") {
                        source = "api";
                        let subs = item.pointer("/statistics/subscriberCount").and_then(|v| v.as_str()).and_then(|s| s.parse::<u64>().ok()).unwrap_or(0);
                        let views = item.pointer("/statistics/viewCount").and_then(|v| v.as_str()).and_then(|s| s.parse::<u64>().ok()).unwrap_or(0);
                        let videos = item.pointer("/statistics/videoCount").and_then(|v| v.as_str()).and_then(|s| s.parse::<u64>().ok()).unwrap_or(0);
                        ch_obj = json!({
                            "title": item.pointer("/snippet/title").and_then(|v| v.as_str()).unwrap_or(channel_spec),
                            "handle": item.pointer("/snippet/customUrl").and_then(|v| v.as_str()).unwrap_or(channel_spec),
                            "country": item.pointer("/snippet/country").and_then(|v| v.as_str()).unwrap_or(""),
                            "avatar_url": item.pointer("/snippet/thumbnails/default/url").and_then(|v| v.as_str()).unwrap_or(""),
                            "subscribers": subs,
                            "views": views,
                            "videos": videos,
                            "subscribers_approx": false,
                            "subscribers_hidden": item.pointer("/statistics/hiddenSubscriberCount").and_then(|v| v.as_bool()).unwrap_or(false),
                        });
                    }
                }
            }
            Ok(resp) => err_msg = Some(format!("YouTube API HTTP {}", resp.status())),
            Err(e) => err_msg = Some(format!("YouTube API error: {e}")),
        }
    }

    if source == "scrape" {
        let about_url = format!("https://www.youtube.com/{spec}/about");
        if let Ok(resp) = client
            .get(&about_url)
            .header("User-Agent", UA)
            .header("Accept-Language", "en-US,en;q=0.9")
            .timeout(Duration::from_secs(12))
            .send()
            .await
        {
            if resp.status().is_success() {
                if let Ok(html) = resp.text().await {
                    parse_about_html(&html, channel_spec, &mut ch_obj);
                }
            } else {
                err_msg = Some(format!("YouTube about HTTP {}", resp.status()));
            }
        }
        let videos_url = format!("https://www.youtube.com/{spec}/videos");
        if let Ok(resp) = client
            .get(&videos_url)
            .header("User-Agent", UA)
            .header("Accept-Language", "en-US,en;q=0.9")
            .timeout(Duration::from_secs(12))
            .send()
            .await
        {
            if resp.status().is_success() {
                if let Ok(html) = resp.text().await {
                    let scraped = parse_videos_html(&html);
                    if !scraped.is_empty() {
                        merge_catalog(&mut catalog, scraped);
                    }
                }
            }
        }
    }

    let subs = ch_obj.get("subscribers").and_then(|v| v.as_u64()).unwrap_or(0);
    let views = ch_obj.get("views").and_then(|v| v.as_u64()).unwrap_or(0);
    let videos = ch_obj.get("videos").and_then(|v| v.as_u64()).unwrap_or(0);
    record_history(&mut state, subs, views, videos, now_ms);

    let history = state.get("history").and_then(|v| v.as_array()).cloned().unwrap_or_default();
    let deltas = compute_deltas(&history, subs, views, videos);
    let mut recent_picks: Vec<String> = state
        .get("recent_picks")
        .and_then(|v| v.as_array())
        .map(|a| a.iter().filter_map(|x| x.as_str().map(String::from)).collect())
        .unwrap_or_default();
    let picked = pick_video(&catalog, kinds_csv, &mut recent_picks);
    let recent: Vec<Value> = catalog.iter().take(6).cloned().collect();

    let out = json!({
        "channel": ch_obj,
        "deltas": deltas,
        "recent": recent,
        "video": picked,
        "catalog": { "size": catalog.len() },
        "history": history,
        "recent_picks": recent_picks,
        "fetched_at": now_ms,
        "source": source,
        "quota_today": quota_today,
        "error": err_msg,
    });

    if let Ok(cat_bytes) = serde_json::to_vec(&catalog) {
        let _ = atomic_write(&catalog_path, &cat_bytes);
    }
    if let Ok(st_bytes) = serde_json::to_vec_pretty(&out) {
        let _ = atomic_write(&state_path, &st_bytes);
    }
    out
}

fn parse_about_html(html: &str, fallback_title: &str, ch: &mut Value) {
    if let Some(obj) = ch.as_object_mut() {
        let title = about_title_re()
            .and_then(|re| re.captures(html))
            .and_then(|c| c.get(1))
            .map(|m| m.as_str().to_string())
            .unwrap_or_else(|| fallback_title.trim_start_matches('@').to_string());
        obj.insert("title".into(), json!(title));
        obj.insert("handle".into(), json!(fallback_title));
        if let Some(av) = about_avatar_re()
            .and_then(|re| re.captures(html))
            .and_then(|c| c.get(1))
        {
            obj.insert("avatar_url".into(), json!(av.as_str()));
        }
        if let Some(s) = about_subs_re()
            .and_then(|re| re.captures(html))
            .and_then(|c| c.get(1))
        {
            obj.insert("subscribers".into(), json!(parse_count(s.as_str())));
            obj.insert("subscribers_approx".into(), json!(true));
        }
        if let Some(v) = about_views_re()
            .and_then(|re| re.captures(html))
            .and_then(|c| c.get(1))
        {
            obj.insert("views".into(), json!(parse_count(v.as_str())));
        }
        if let Some(vc) = about_vids_re()
            .and_then(|re| re.captures(html))
            .and_then(|c| c.get(1))
        {
            obj.insert("videos".into(), json!(parse_count(vc.as_str())));
        }
    }
}

fn parse_videos_html(html: &str) -> Vec<Value> {
    let (Some(id_re), Some(title_re)) = (video_id_re(), video_title_re()) else {
        return Vec::new();
    };
    let mut titles: HashMap<String, String> = HashMap::new();
    for caps in title_re.captures_iter(html).take(MAX_SCRAPED_VIDEOS * 2) {
        let t = caps[2]
            .replace("\\u00b7", "\u{00b7}")
            .replace("\\u0026", "&")
            .replace("\\\"", "\"");
        titles.entry(caps[1].to_string()).or_insert(t);
    }
    let mut out = Vec::with_capacity(MAX_SCRAPED_VIDEOS);
    let mut seen = std::collections::HashSet::with_capacity(MAX_SCRAPED_VIDEOS);
    for caps in id_re.captures_iter(html) {
        let id = caps[1].to_string();
        if !seen.insert(id.clone()) {
            continue;
        }
        let title = titles.remove(&id).unwrap_or_else(|| id.clone());
        let kind = classify_video(&title);
        out.push(json!({
            "video_id": id,
            "title": title,
            "kind": kind,
            "duration_s": 0,
            "thumbnail_url": format!("https://img.youtube.com/vi/{id}/mqdefault.jpg"),
        }));
        if out.len() >= MAX_SCRAPED_VIDEOS {
            break;
        }
    }
    out
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn youtube_helpers_match_v953() {
        assert_eq!(classify_video("FogCam \u{00b7} Dec 20 \u{00b7} one hour, every frame"), "hourly");
        assert_eq!(classify_video("FogCam \u{00b7} every frame of the day"), "daily");
        assert_eq!(classify_video("Morning Sunrise Timelapse"), "short");
        assert_eq!(classify_video("Channel Update"), "other");
        assert_eq!(parse_iso_duration("PT1H2M3S"), 3723);
        assert_eq!(parse_iso_duration("PT45S"), 45);
        assert_eq!(parse_count("79,090"), 79090);
        assert_eq!(parse_count("1.5K"), 1500);
        assert_eq!(parse_count("2.3M"), 2_300_000);
    }

    #[test]
    fn history_and_deltas_track_correctly() {
        let now = Utc::now().timestamp_millis();
        let mut state = json!({
            "history": [
                { "ts": now - 25 * 3_600_000, "subs": 40, "views": 79000, "videos": 4670 },
                { "ts": now - 7 * 86_400_000, "subs": 35, "views": 78000, "videos": 4600 }
            ]
        });
        record_history(&mut state, 44, 79090, 4674, now);
        let hist = state.get("history").unwrap().as_array().unwrap();
        assert_eq!(hist.len(), 3);
        let deltas = compute_deltas(hist, 44, 79090, 4674);
        assert_eq!(deltas["subs_day"], 4);
        assert_eq!(deltas["views_day"], 90);
        assert_eq!(deltas["subs_week"], 9);
    }
}
