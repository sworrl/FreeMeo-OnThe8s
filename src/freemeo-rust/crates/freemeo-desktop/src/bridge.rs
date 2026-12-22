use std::net::SocketAddr;
use std::path::PathBuf;
use std::sync::{Arc, RwLock};
use std::time::Duration;

use axum::body::Bytes;
use axum::extract::{DefaultBodyLimit, Path, Request, State};
use axum::http::{header, HeaderValue, Method, StatusCode};
use axum::response::{Html, IntoResponse, Response};
use axum::routing::{any, get, post};
use axum::{Json, Router};
use serde::{Deserialize, Serialize};
use serde_json::{json, Value};
use tokio::net::TcpListener;
use tokio::sync::Semaphore;

use crate::config::{
    derive_display_url, load_config, parse_ipv4_subnet, save_config, validate_frame_host,
    DesktopConfig,
};

const DESKTOP_HTML: &str = include_str!("../ui/desktop.html");
const ICON_PNG: &[u8] = include_bytes!("../assets/icon.png");
const MAX_PROXY_BYTES: usize = 16 * 1024 * 1024;
const MAX_OTA_BYTES: usize = 128 * 1024 * 1024;
const SCAN_CONCURRENCY: usize = 32;
const SCAN_TIMEOUT_MS: u64 = 450;

pub struct BridgeState {
    pub config: RwLock<DesktopConfig>,
    pub config_path: PathBuf,
    pub http: reqwest::Client,
    pub ota_http: reqwest::Client,
}

impl BridgeState {
    pub fn new(config_path: PathBuf, initial_host: Option<String>) -> Result<Self, String> {
        let mut cfg = load_config(&config_path);
        if let Some(h) = initial_host {
            if let Ok(norm) = validate_frame_host(&h) {
                cfg.active_host = norm;
            }
        }
        let http = reqwest::Client::builder()
            .connect_timeout(Duration::from_secs(4))
            .timeout(Duration::from_secs(20))
            .build()
            .map_err(|e| format!("http client init: {e}"))?;
        let ota_http = reqwest::Client::builder()
            .connect_timeout(Duration::from_secs(5))
            .timeout(Duration::from_secs(180))
            .build()
            .map_err(|e| format!("ota client init: {e}"))?;
        Ok(Self {
            config: RwLock::new(cfg),
            config_path,
            http,
            ota_http,
        })
    }

    pub fn active_host(&self) -> String {
        match self.config.read() {
            Ok(g) => g.active_host.clone(),
            Err(_) => crate::config::DEFAULT_FRAME_URL.to_string(),
        }
    }
}

pub async fn start_bridge(state: Arc<BridgeState>) -> Result<SocketAddr, String> {
    let app = build_router(state);
    let listener = TcpListener::bind("127.0.0.1:0")
        .await
        .map_err(|e| format!("bind bridge: {e}"))?;
    let addr = listener
        .local_addr()
        .map_err(|e| format!("bridge local_addr: {e}"))?;
    tokio::spawn(async move {
        if let Err(e) = axum::serve(listener, app).await {
            tracing::error!("bridge server stopped: {e}");
        }
    });
    Ok(addr)
}

fn build_router(state: Arc<BridgeState>) -> Router {
    Router::new()
        .route("/", get(handle_index))
        .route("/icon.png", get(handle_icon))
        .route("/bridge/config", get(handle_get_config).post(handle_set_config))
        .route("/bridge/display-url", get(handle_display_url))
        .route("/bridge/scan", post(handle_scan))
        .route("/bridge/ota", post(handle_ota))
        .route("/bridge/frame/*path", any(handle_frame_proxy))
        .layer(DefaultBodyLimit::max(MAX_OTA_BYTES))
        .with_state(state)
}

async fn handle_index() -> Html<&'static str> {
    Html(DESKTOP_HTML)
}

async fn handle_icon() -> impl IntoResponse {
    ([(header::CONTENT_TYPE, "image/png")], ICON_PNG)
}

async fn handle_get_config(State(s): State<Arc<BridgeState>>) -> Json<DesktopConfig> {
    let cfg = match s.config.read() {
        Ok(g) => g.clone(),
        Err(_) => DesktopConfig::default(),
    };
    Json(cfg)
}

async fn handle_set_config(
    State(s): State<Arc<BridgeState>>,
    Json(body): Json<DesktopConfig>,
) -> Response {
    match save_config(&s.config_path, &body) {
        Ok(clean) => {
            if let Ok(mut g) = s.config.write() {
                *g = clean.clone();
            }
            Json(clean).into_response()
        }
        Err(msg) => error_response(StatusCode::BAD_REQUEST, &msg),
    }
}

async fn handle_display_url(State(s): State<Arc<BridgeState>>, req: Request) -> Response {
    let host_override = extract_query_param(req.uri().query(), "host");
    let raw = host_override.unwrap_or_else(|| s.active_host());
    let api_url = match validate_frame_host(&raw) {
        Ok(u) => u,
        Err(e) => return error_response(StatusCode::BAD_REQUEST, &e),
    };
    let display_url = match derive_display_url(&api_url) {
        Ok(u) => u,
        Err(e) => return error_response(StatusCode::BAD_REQUEST, &e),
    };
    Json(json!({ "apiUrl": api_url, "displayUrl": display_url })).into_response()
}

#[derive(Deserialize)]
struct ScanRequest {
    subnet: Option<String>,
}

#[derive(Serialize)]
struct DiscoveredFrame {
    url: String,
    city: String,
    state: String,
    mode: String,
    version: String,
    arch: String,
    platform: String,
}

async fn handle_scan(
    State(s): State<Arc<BridgeState>>,
    body: Option<Json<ScanRequest>>,
) -> Response {
    let requested = body
        .and_then(|b| b.subnet.clone())
        .unwrap_or_else(|| match s.config.read() {
            Ok(g) => g.last_subnet.clone(),
            Err(_) => crate::config::DEFAULT_SUBNET.to_string(),
        });
    let octets = match parse_ipv4_subnet(&requested) {
        Ok(o) => o,
        Err(e) => return error_response(StatusCode::BAD_REQUEST, &e),
    };
    let subnet_label = format!("{}.{}.{}.0/24", octets[0], octets[1], octets[2]);
    let frames = scan_subnet(octets).await;
    Json(json!({ "subnet": subnet_label, "frames": frames })).into_response()
}

async fn scan_subnet(octets: [u8; 3]) -> Vec<DiscoveredFrame> {
    let client = match reqwest::Client::builder()
        .connect_timeout(Duration::from_millis(SCAN_TIMEOUT_MS))
        .timeout(Duration::from_millis(SCAN_TIMEOUT_MS))
        .build()
    {
        Ok(c) => c,
        Err(_) => return Vec::new(),
    };
    let sem = Arc::new(Semaphore::new(SCAN_CONCURRENCY));
    let mut handles = Vec::with_capacity(254);
    for last in 1u8..=254u8 {
        let permit_sem = Arc::clone(&sem);
        let http = client.clone();
        let url = format!("http://{}.{}.{}.{}:8088", octets[0], octets[1], octets[2], last);
        handles.push(tokio::spawn(async move {
            let Ok(_permit) = permit_sem.acquire().await else {
                return None;
            };
            probe_frame(&http, url).await
        }));
    }
    let mut found = Vec::new();
    for h in handles {
        if let Ok(Some(frame)) = h.await {
            found.push(frame);
        }
    }
    found.sort_by(|a, b| a.url.cmp(&b.url));
    found
}

async fn probe_frame(http: &reqwest::Client, base_url: String) -> Option<DiscoveredFrame> {
    let status_url = format!("{base_url}/api/status");
    let resp = http.get(&status_url).send().await.ok()?;
    if !resp.status().is_success() {
        return None;
    }
    let v: Value = resp.json().await.ok()?;
    if !v.is_object() {
        return None;
    }
    let has_frame_fields = v.get("mode").is_some()
        || v.get("rustVersion").is_some()
        || v.get("version").is_some();
    if !has_frame_fields {
        return None;
    }
    Some(DiscoveredFrame {
        url: base_url,
        city: str_field(&v, "city"),
        state: str_field(&v, "state"),
        mode: str_field(&v, "mode"),
        version: {
            let rv = str_field(&v, "rustVersion");
            if rv.is_empty() {
                str_field(&v, "version")
            } else {
                rv
            }
        },
        arch: str_field(&v, "arch"),
        platform: str_field(&v, "platform"),
    })
}

async fn handle_frame_proxy(
    State(s): State<Arc<BridgeState>>,
    Path(path): Path<String>,
    req: Request,
) -> Response {
    let method = req.method().clone();
    let content_type = req
        .headers()
        .get(header::CONTENT_TYPE)
        .and_then(|v| v.to_str().ok())
        .map(str::to_string);
    let raw_query = req.uri().query().map(str::to_string);
    let host_override = extract_query_param(raw_query.as_deref(), "host");
    let target_raw = host_override.unwrap_or_else(|| s.active_host());
    let base_url = match validate_frame_host(&target_raw) {
        Ok(u) => u,
        Err(e) => return error_response(StatusCode::BAD_REQUEST, &e),
    };
    let clean_path = path.trim_start_matches('/');
    if clean_path.contains("..") {
        return error_response(StatusCode::BAD_REQUEST, "invalid proxy path");
    }
    let forwarded_query = strip_query_param(raw_query.as_deref(), "host");
    let upstream_url = if forwarded_query.is_empty() {
        format!("{base_url}/{clean_path}")
    } else {
        format!("{base_url}/{clean_path}?{forwarded_query}")
    };
    let body = match axum::body::to_bytes(req.into_body(), MAX_PROXY_BYTES).await {
        Ok(b) => b,
        Err(e) => return error_response(StatusCode::PAYLOAD_TOO_LARGE, &format!("body limit: {e}")),
    };
    forward_request(&s.http, method, &upstream_url, content_type, body, MAX_PROXY_BYTES).await
}

async fn handle_ota(State(s): State<Arc<BridgeState>>, req: Request) -> Response {
    let raw_query = req.uri().query().map(str::to_string);
    let host_override = extract_query_param(raw_query.as_deref(), "host");
    let target_raw = host_override.unwrap_or_else(|| s.active_host());
    let base_url = match validate_frame_host(&target_raw) {
        Ok(u) => u,
        Err(e) => return error_response(StatusCode::BAD_REQUEST, &e),
    };
    let body = match axum::body::to_bytes(req.into_body(), MAX_OTA_BYTES).await {
        Ok(b) => b,
        Err(e) => return error_response(StatusCode::PAYLOAD_TOO_LARGE, &format!("apk too large: {e}")),
    };
    if body.is_empty() {
        return error_response(StatusCode::BAD_REQUEST, "empty APK upload");
    }
    let upstream_url = format!("{base_url}/api/system/install");
    forward_request(
        &s.ota_http,
        Method::POST,
        &upstream_url,
        Some("application/vnd.android.package-archive".to_string()),
        body,
        MAX_PROXY_BYTES,
    )
    .await
}

async fn forward_request(
    client: &reqwest::Client,
    method: Method,
    url: &str,
    content_type: Option<String>,
    body: Bytes,
    max_resp: usize,
) -> Response {
    let req_method = match reqwest::Method::from_bytes(method.as_str().as_bytes()) {
        Ok(m) => m,
        Err(_) => return error_response(StatusCode::METHOD_NOT_ALLOWED, "unsupported method"),
    };
    let mut builder = client.request(req_method, url);
    if let Some(ct) = content_type {
        builder = builder.header(header::CONTENT_TYPE, ct);
    }
    if !body.is_empty() {
        builder = builder.body(body);
    }
    let resp = match builder.send().await {
        Ok(r) => r,
        Err(e) => return error_response(StatusCode::BAD_GATEWAY, &format!("frame unreachable: {e}")),
    };
    let status = StatusCode::from_u16(resp.status().as_u16()).unwrap_or(StatusCode::BAD_GATEWAY);
    let resp_ct = resp
        .headers()
        .get(header::CONTENT_TYPE)
        .and_then(|v| v.to_str().ok())
        .unwrap_or("application/octet-stream")
        .to_string();
    let bytes = match resp.bytes().await {
        Ok(b) if b.len() <= max_resp => b,
        Ok(_) => return error_response(StatusCode::BAD_GATEWAY, "upstream response too large"),
        Err(e) => return error_response(StatusCode::BAD_GATEWAY, &format!("read upstream: {e}")),
    };
    let mut out = (status, bytes).into_response();
    if let Ok(hv) = HeaderValue::from_str(&resp_ct) {
        out.headers_mut().insert(header::CONTENT_TYPE, hv);
    }
    out.headers_mut()
        .insert(header::CACHE_CONTROL, HeaderValue::from_static("no-store"));
    out
}

fn extract_query_param(query: Option<&str>, key: &str) -> Option<String> {
    let q = query?;
    for pair in q.split('&') {
        let (k, v) = pair.split_once('=')?;
        if k == key {
            return Some(percent_decode(v));
        }
    }
    None
}

fn strip_query_param(query: Option<&str>, key: &str) -> String {
    let Some(q) = query else {
        return String::new();
    };
    q.split('&')
        .filter(|pair| {
            let k = pair.split_once('=').map(|(k, _)| k).unwrap_or(pair);
            !k.is_empty() && k != key
        })
        .collect::<Vec<_>>()
        .join("&")
}

fn percent_decode(input: &str) -> String {
    let bytes = input.as_bytes();
    let mut out = Vec::with_capacity(bytes.len());
    let mut i = 0;
    while i < bytes.len() {
        if bytes[i] == b'%' && i + 2 < bytes.len() {
            if let (Some(h), Some(l)) = (hex_val(bytes[i + 1]), hex_val(bytes[i + 2])) {
                out.push((h << 4) | l);
                i += 3;
                continue;
            }
        } else if bytes[i] == b'+' {
            out.push(b' ');
            i += 1;
            continue;
        }
        out.push(bytes[i]);
        i += 1;
    }
    String::from_utf8_lossy(&out).into_owned()
}

fn hex_val(b: u8) -> Option<u8> {
    match b {
        b'0'..=b'9' => Some(b - b'0'),
        b'a'..=b'f' => Some(b - b'a' + 10),
        b'A'..=b'F' => Some(b - b'A' + 10),
        _ => None,
    }
}

fn str_field(v: &Value, key: &str) -> String {
    v.get(key)
        .and_then(|x| x.as_str())
        .unwrap_or("")
        .to_string()
}

fn error_response(status: StatusCode, msg: &str) -> Response {
    (status, Json(json!({ "status": "error", "message": msg }))).into_response()
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn query_param_extract_and_strip() {
        let q = Some("host=http%3A%2F%2F192.168.1.100%3A8088&name=test.jpg&t=123");
        assert_eq!(
            extract_query_param(q, "host").as_deref(),
            Some("http://192.168.1.100:8088")
        );
        assert_eq!(strip_query_param(q, "host"), "name=test.jpg&t=123");
        assert_eq!(strip_query_param(Some("host=192.168.1.100"), "host"), "");
    }
}
