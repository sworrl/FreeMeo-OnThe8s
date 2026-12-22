use std::fs;
use std::io::Write;
use std::net::Ipv4Addr;
use std::path::{Path, PathBuf};

use serde::{Deserialize, Serialize};

pub const DEFAULT_FRAME_URL: &str = "http://192.168.1.100:8088";
pub const DEFAULT_LOCAL_URL: &str = "http://127.0.0.1:8088";
pub const DEFAULT_SUBNET: &str = "192.168.1.0/24";
pub const DEFAULT_CAPTURE_MS: u64 = 1000;
pub const MAX_SAVED_FRAMES: usize = 32;

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct SavedFrame {
    pub name: String,
    pub url: String,
}

#[derive(Debug, Clone, PartialEq, Eq, Serialize, Deserialize)]
pub struct DesktopConfig {
    pub active_host: String,
    pub saved_frames: Vec<SavedFrame>,
    pub view_mode: String,
    pub capture_interval_ms: u64,
    pub last_subnet: String,
}

impl Default for DesktopConfig {
    fn default() -> Self {
        Self {
            active_host: DEFAULT_FRAME_URL.to_string(),
            saved_frames: vec![
                SavedFrame {
                    name: "Frameo 192.168.1.100".to_string(),
                    url: DEFAULT_FRAME_URL.to_string(),
                },
                SavedFrame {
                    name: "Local Preview".to_string(),
                    url: DEFAULT_LOCAL_URL.to_string(),
                },
            ],
            view_mode: "capture".to_string(),
            capture_interval_ms: DEFAULT_CAPTURE_MS,
            last_subnet: DEFAULT_SUBNET.to_string(),
        }
    }
}

pub fn config_path() -> PathBuf {
    if let Some(appdata) = std::env::var_os("APPDATA") {
        return PathBuf::from(appdata)
            .join("FalconTechnix")
            .join("FreeMeoDesktop")
            .join("config.json");
    }
    PathBuf::from(".").join("freemeo_desktop_config.json")
}

pub fn webview_data_dir() -> PathBuf {
    if let Some(local) = std::env::var_os("LOCALAPPDATA") {
        return PathBuf::from(local)
            .join("FalconTechnix")
            .join("FreeMeoDesktop")
            .join("WebView2");
    }
    PathBuf::from(".").join("freemeo_desktop_webview")
}

pub fn load_config(path: &Path) -> DesktopConfig {
    let Ok(bytes) = fs::read(path) else {
        return DesktopConfig::default();
    };
    let Ok(mut cfg) = serde_json::from_slice::<DesktopConfig>(&bytes) else {
        return DesktopConfig::default();
    };
    sanitize_config(&mut cfg);
    cfg
}

pub fn save_config(path: &Path, cfg: &DesktopConfig) -> Result<DesktopConfig, String> {
    let mut clean = cfg.clone();
    sanitize_config(&mut clean);
    let _ = validate_frame_host(&clean.active_host)?;
    if let Some(parent) = path.parent() {
        fs::create_dir_all(parent).map_err(|e| format!("create config dir: {e}"))?;
    }
    let data = serde_json::to_vec_pretty(&clean).map_err(|e| format!("serialize config: {e}"))?;
    let tmp = path.with_extension("json.tmp");
    {
        let mut f = fs::File::create(&tmp).map_err(|e| format!("create temp config: {e}"))?;
        f.write_all(&data)
            .map_err(|e| format!("write temp config: {e}"))?;
        f.sync_all()
            .map_err(|e| format!("sync temp config: {e}"))?;
    }
    if path.exists() {
        let _ = fs::remove_file(path);
    }
    fs::rename(&tmp, path).map_err(|e| format!("commit config: {e}"))?;
    Ok(clean)
}

pub fn sanitize_config(cfg: &mut DesktopConfig) {
    if let Ok(norm) = validate_frame_host(&cfg.active_host) {
        cfg.active_host = norm;
    } else {
        cfg.active_host = DEFAULT_FRAME_URL.to_string();
    }

    let mut valid_frames = Vec::with_capacity(cfg.saved_frames.len().min(MAX_SAVED_FRAMES));
    for frame in cfg.saved_frames.drain(..).take(MAX_SAVED_FRAMES) {
        if let Ok(url) = validate_frame_host(&frame.url) {
            let name = frame.name.trim();
            let final_name = if name.is_empty() {
                url.clone()
            } else {
                name.chars().take(64).collect()
            };
            if !valid_frames.iter().any(|f: &SavedFrame| f.url == url) {
                valid_frames.push(SavedFrame {
                    name: final_name,
                    url,
                });
            }
        }
    }
    if valid_frames.is_empty() {
        valid_frames = DesktopConfig::default().saved_frames;
    }
    cfg.saved_frames = valid_frames;

    if cfg.view_mode != "mirror" && cfg.view_mode != "capture" {
        cfg.view_mode = "capture".to_string();
    }
    cfg.capture_interval_ms = match cfg.capture_interval_ms {
        0 | 500 | 1000 | 2000 => cfg.capture_interval_ms,
        other => other.clamp(400, 10_000),
    };
    if parse_ipv4_subnet(&cfg.last_subnet).is_err() {
        cfg.last_subnet = DEFAULT_SUBNET.to_string();
    }
}

pub fn validate_frame_host(raw: &str) -> Result<String, String> {
    let trimmed = raw.trim().trim_end_matches('/');
    if trimmed.is_empty() {
        return Err("host cannot be empty".to_string());
    }
    if trimmed.len() > 200 {
        return Err("host is too long".to_string());
    }
    if trimmed.chars().any(|c| c.is_whitespace() || c.is_control()) {
        return Err("host contains whitespace or control chars".to_string());
    }
    let with_scheme = if let Some(rest) = trimmed.strip_prefix("http://") {
        rest
    } else if trimmed.contains("://") {
        return Err("only http:// frame hosts are allowed".to_string());
    } else {
        trimmed
    };
    if with_scheme.contains('@')
        || with_scheme.contains('/')
        || with_scheme.contains('?')
        || with_scheme.contains('#')
    {
        return Err("host must not include userinfo, path, query, or fragment".to_string());
    }
    let (host, port) = split_host_port(with_scheme)?;
    if host.is_empty() {
        return Err("missing hostname or IP".to_string());
    }
    if !is_valid_host_chars(host) {
        return Err("invalid host characters".to_string());
    }
    let parsed_port = port.unwrap_or(8088);
    if parsed_port == 0 {
        return Err("port must be 1..=65535".to_string());
    }
    Ok(format!("http://{host}:{parsed_port}"))
}

fn split_host_port(authority: &str) -> Result<(&str, Option<u16>), String> {
    if let Some((h, p)) = authority.rsplit_once(':') {
        if p.is_empty() {
            return Err("empty port".to_string());
        }
        let port = p
            .parse::<u16>()
            .map_err(|_| format!("invalid port '{p}'"))?;
        Ok((h, Some(port)))
    } else {
        Ok((authority, None))
    }
}

fn is_valid_host_chars(host: &str) -> bool {
    if host.parse::<Ipv4Addr>().is_ok() {
        return true;
    }
    host.bytes()
        .all(|b| b.is_ascii_alphanumeric() || b == b'.' || b == b'-')
}

pub fn derive_display_url(api_url: &str) -> Result<String, String> {
    let normalized = validate_frame_host(api_url)?;
    let authority = normalized
        .strip_prefix("http://")
        .ok_or_else(|| "expected http:// host".to_string())?;
    let (host, _) = split_host_port(authority)?;
    Ok(format!("http://{host}:8089/"))
}

pub fn parse_ipv4_subnet(raw: &str) -> Result<[u8; 3], String> {
    let trimmed = raw.trim();
    let base = trimmed.split('/').next().unwrap_or(trimmed);
    let parts: Vec<&str> = base.split('.').collect();
    if parts.len() != 3 && parts.len() != 4 {
        return Err("expected subnet like 192.168.1.0/24 or 192.168.1".to_string());
    }
    let a = parts[0]
        .parse::<u8>()
        .map_err(|_| "invalid first octet".to_string())?;
    let b = parts[1]
        .parse::<u8>()
        .map_err(|_| "invalid second octet".to_string())?;
    let c = parts[2]
        .parse::<u8>()
        .map_err(|_| "invalid third octet".to_string())?;
    if parts.len() == 4 && parts[3].parse::<u8>().is_err() {
        return Err("invalid fourth octet".to_string());
    }
    Ok([a, b, c])
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn normalizes_bare_ipv4_and_host() {
        assert_eq!(
            validate_frame_host("192.168.1.100").unwrap(),
            "http://192.168.1.100:8088"
        );
        assert_eq!(
            validate_frame_host("http://127.0.0.1:8088/").unwrap(),
            "http://127.0.0.1:8088"
        );
        assert_eq!(
            validate_frame_host("frameo.local:9000").unwrap(),
            "http://frameo.local:9000"
        );
    }

    #[test]
    fn rejects_invalid_or_injected_hosts() {
        assert!(validate_frame_host("").is_err());
        assert!(validate_frame_host("https://192.168.1.100").is_err());
        assert!(validate_frame_host("user@192.168.1.100:8088").is_err());
        assert!(validate_frame_host("192.168.1.100:8088/api").is_err());
        assert!(validate_frame_host("192.168.1.100:8088?foo=bar").is_err());
        assert!(validate_frame_host("192.168.1.100:0").is_err());
    }

    #[test]
    fn derives_display_url_on_8089() {
        assert_eq!(
            derive_display_url("192.168.1.100").unwrap(),
            "http://192.168.1.100:8089/"
        );
        assert_eq!(
            derive_display_url("http://127.0.0.1:8088").unwrap(),
            "http://127.0.0.1:8089/"
        );
    }

    #[test]
    fn parses_subnets() {
        assert_eq!(parse_ipv4_subnet("192.168.1.0/24").unwrap(), [192, 168, 1]);
        assert_eq!(parse_ipv4_subnet("192.168.1").unwrap(), [192, 168, 1]);
        assert!(parse_ipv4_subnet("bad.subnet").is_err());
    }

    #[test]
    fn saves_and_loads_config_roundtrip() {
        let dir = std::env::temp_dir().join(format!("freemeo_cfg_test_{}", std::process::id()));
        let path = dir.join("config.json");
        let cfg = DesktopConfig {
            active_host: "192.168.1.100".to_string(),
            saved_frames: vec![SavedFrame {
                name: "Office".to_string(),
                url: "192.168.1.101".to_string(),
            }],
            view_mode: "mirror".to_string(),
            capture_interval_ms: 500,
            last_subnet: "192.168.1.0/24".to_string(),
        };
        let saved = save_config(&path, &cfg).unwrap();
        assert_eq!(saved.active_host, "http://192.168.1.100:8088");
        assert_eq!(saved.saved_frames[0].url, "http://192.168.1.101:8088");
        let loaded = load_config(&path);
        assert_eq!(loaded, saved);
        let _ = fs::remove_dir_all(&dir);
    }
}
