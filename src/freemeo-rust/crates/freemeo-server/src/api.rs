use std::collections::HashMap;
use std::sync::{Arc, OnceLock};
use std::time::Duration;

use axum::body::Bytes;
use axum::extract::{DefaultBodyLimit, Path, Query, State};
use axum::http::{header, HeaderMap, StatusCode};
use axum::response::{Html, IntoResponse, Response};
use axum::routing::{get, post};
use axum::{Json, Router};
use chrono::{Local, Utc};
use freemeo_core::celestial::upcoming_moon_phases;
use freemeo_core::clock::build_clock_state;
use freemeo_core::photos::DisplayMode;
use freemeo_core::voice::SpeakTrigger;
use serde::Deserialize;
use serde_json::{json, Value};
use tower_http::cors::{Any, CorsLayer};

use crate::display::display_index;
use crate::state::AppState;

const CONTROL_HTML: &str = include_str!("../ui/control.html");
const MAX_PROXY_BYTES: usize = 8 * 1024 * 1024;
const APPASSETS_PREFIX: &str = "https://appassets.androidplatform.net/assets/";
const KIOSK_INJECT_SCRIPTS: [&str; 7] = [
    "/assets/location.js",
    "/assets/music.js",
    "/assets/settings.js",
    "/assets/displays.js",
    "/assets/overlay.js",
    "/assets/weather-bridge.js",
    "/assets/voice-announcer.js",
];

pub fn spawn_voice_timeout(s: Arc<AppState>, mut gen: u64, mut clip_count: usize) {
    tokio::spawn(async move {
        // Iterative bounded loop (at most 16 chained promotions)
        for _ in 0..16 {
            let wait_secs = ((clip_count as u64).saturating_mul(3) + 8).clamp(12, 45);
            tokio::time::sleep(Duration::from_secs(wait_secs)).await;
            if let Some(promoted) = s.voice.finish(gen) {
                gen = promoted.generation;
                clip_count = promoted.clip_urls.len();
            } else {
                break;
            }
        }
    });
}

fn proxy_client() -> &'static reqwest::Client {
    static CLIENT: OnceLock<reqwest::Client> = OnceLock::new();
    CLIENT.get_or_init(|| {
        let policy = reqwest::redirect::Policy::custom(|attempt| {
            if attempt.previous().len() >= 3 {
                return attempt.stop();
            }
            let url = attempt.url();
            let host = url.host_str().map(|h| h.to_ascii_lowercase()).unwrap_or_default();
            if url.scheme() == "https" && is_allowed_proxy_host(&host) {
                attempt.follow()
            } else {
                attempt.stop()
            }
        });
        reqwest::Client::builder()
            .connect_timeout(Duration::from_secs(10))
            .timeout(Duration::from_secs(20))
            .redirect(policy)
            .user_agent("WeatherStarKiosk/1.0")
            .build()
            .unwrap_or_else(|_| reqwest::Client::new())
    })
}

pub fn router(state: Arc<AppState>) -> Router {
    let cors = CorsLayer::new()
        .allow_origin(Any)
        .allow_methods(Any)
        .allow_headers(Any);

    Router::new()
        .route("/", get(handle_root))
        .route("/display", get(display_index))
        .route("/control", get(handle_control))
        .merge(shared_routes(state))
        .layer(cors)
}

async fn handle_control() -> Html<&'static str> {
    Html(CONTROL_HTML)
}

pub fn shared_routes(state: Arc<AppState>) -> Router {
    Router::new()
        .route("/api/status", get(handle_status))
        .route("/api/weather", get(handle_weather))
        .route("/api/clock", get(handle_clock))
        .route("/api/broadcast", get(handle_broadcast))
        .route("/api/host/status", get(handle_host_status))
        .route("/api/host/skits", get(handle_host_skits))
        .route("/api/host/trigger", post(handle_host_trigger))
        .route("/api/host/clip/*file", get(handle_host_clip))
        .route(
            "/api/host/upload",
            post(handle_host_upload).layer(DefaultBodyLimit::max(50 * 1024 * 1024)),
        )
        .route(
            "/api/system/install",
            post(handle_system_install).layer(DefaultBodyLimit::max(100 * 1024 * 1024)),
        )
        .route("/api/config", get(handle_config))
        .route("/api/time", get(handle_time))
        .route("/api/system/info", get(handle_system_info))
        .route("/api/screenshot", get(handle_screenshot))
        .route("/api/photo-effects.js", get(crate::display::photo_effects_js))
        .route("/api/settings/get", get(handle_settings_get))
        .route("/api/settings/set", post(handle_settings_set))
        .route("/api/location", get(handle_location_get))
        .route("/api/location/set", post(handle_location_set))
        .route("/api/mode/weather", post(handle_mode_weather))
        .route("/api/mode/photos", post(handle_mode_photos))
        .route("/api/night/on", post(handle_night_on))
        .route("/api/night/off", post(handle_night_off))
        .route("/api/brightness", post(handle_brightness))
        .route("/api/volume", post(handle_volume))
        .route("/api/music/status", get(handle_music_status))
        .route("/api/music/play", post(handle_music_play))
        .route("/api/music/pause", post(handle_music_pause))
        .route("/api/music/next", post(handle_music_next))
        .route("/api/music/volume", post(handle_music_volume))
        .route("/api/speak", post(handle_speak))
        .route("/api/voice/status", get(handle_voice_status))
        .route("/api/voice/active", get(handle_voice_active))
        .route("/api/voice/ack", post(handle_voice_ack))
        .route("/api/voice/speak-weather", post(handle_speak_weather))
        .route("/api/voice/stop", post(handle_voice_stop))
        .route("/api/voice/rescan", post(handle_voice_rescan))
        .route("/voice/*file", get(handle_voice_file))
        .route("/api/photos/status", get(handle_photos_status))
        .route("/api/photos/list", get(handle_photos_list))
        .route("/api/photos/rescan", post(handle_photos_rescan))
        .route("/api/photos/next", post(handle_photos_next))
        .route("/api/photos/enable", post(handle_photos_enable))
        .route("/api/photos/disable", post(handle_photos_disable))
        .route(
            "/api/photos/upload",
            post(handle_photos_upload).layer(DefaultBodyLimit::max(20 * 1024 * 1024)),
        )
        .route("/api/photos/file", get(handle_photos_file))
        .route("/api/photos/delete", post(handle_photos_delete))
        .route("/api/plugins", get(handle_plugins_list))
        .route("/api/plugins/:id", get(handle_plugin_get))
        .route("/api/plugins/:id/refresh", post(handle_plugin_refresh))
        .route("/api/plugins/:id/settings", post(handle_plugin_settings))
        .route("/plugins/:id/*file", get(handle_plugin_file))
        .route("/api/pair/start", post(handle_pair_start))
        .route("/api/pair/active", get(handle_pair_active))
        .route("/api/pair/complete", post(handle_pair_complete))
        .route("/api/pair/devices", get(handle_pair_devices))
        .route("/api/pair/revoke", post(handle_pair_revoke))
        .route("/api/pair/verify", get(handle_pair_verify))
        .route("/api/proxy", get(handle_proxy))
        .route("/api/android-bridge.js", get(handle_android_bridge))
        .route("/api/weather-url", get(handle_weather_url))
        .route("/api/merged-weather", get(handle_merged_weather))
        .route("/weather", get(handle_weather_page))
        .route("/assets/*file", get(handle_root_asset))
        .route("/data/*file", get(handle_core_data_asset))
        .route("/scripts/*file", get(handle_core_scripts_asset))
        .route("/images/*file", get(handle_core_images_asset))
        .route("/resources/*file", get(handle_core_resources_asset))
        .route("/fonts/*file", get(handle_core_fonts_asset))
        .route("/onthe8s/*file", get(handle_onthe8s_asset))
        .layer(DefaultBodyLimit::max(2 * 1024 * 1024))
        .with_state(state)
}

async fn handle_root() -> Html<String> {
    let body = format!(
        r#"<html><head><title>FreeMeo: OnThe8s (Rust)</title>
<style>body{{font-family:sans-serif;background:#0a1628;color:#fff;padding:24px}}
a{{color:#4fc3f7}}h1{{color:#ffd54f}}pre{{background:#1a2b44;padding:12px;border-radius:8px}}</style>
</head><body>
<h1>FreeMeo: OnThe8s - Rust Core API</h1>
<p>Version: {} | Kiosk Display: <a href="/display">/display</a></p>
<pre>
GET  /display               - Unified 1280x800 kiosk display
GET  /onthe8s/index.html    - WeatherStar 4000+ engine
GET  /api/status            - mode, weather, photos, music, uptime
GET  /api/weather           - live weather + hourly + tomorrow + alerts
GET  /api/clock             - advanced weather clock + celestial + optics + space weather
GET  /api/settings/get      - masked settings + secrets
POST /api/settings/set      - update settings / encrypted secrets
POST /api/mode/weather      - switch to WeatherStar mode
POST /api/mode/photos       - switch to Photo + Advanced Clock mode
POST /api/speak             - Allen Jackson voice trigger
GET  /api/voice/status      - voice state machine status
POST /api/voice/stop        - stop active voice and bump generation
GET  /api/plugins           - plugin list (Fog-Bank YouTube + KVN AUST)
GET  /plugins/{{id}}/card.html - rendered plugin card with injected state
POST /api/pair/start        - begin FreeMeo Link pairing
</pre></body></html>"#,
        freemeo_core::VERSION
    );
    Html(body)
}

async fn handle_status(State(s): State<Arc<AppState>>) -> Json<Value> {
    let w = s.weather.current();
    let lat = s.settings.get_f64("lat", 40.7128);
    let lon = s.settings.get_f64("lon", -74.0060);
    Json(json!({
        "version": freemeo_core::COMPAT_API_VERSION,
        "rustVersion": freemeo_core::VERSION,
        "mode": s.photos.mode().as_str(),
        "running": s.photos.is_running(),
        "nightMode": s.photos.is_night_mode(),
        "currentScreen": s.photos.current_screen(),
        "currentPhoto": s.photos.current_photo().unwrap_or_default(),
        "temp": w.temp,
        "condition": w.condition,
        "city": w.city,
        "state": w.state,
        "lat": lat,
        "lon": lon,
        "locationSource": s.settings.get_or("location_mode", "auto"),
        "photosEnabled": s.settings.is_truthy("photos_enabled"),
        "musicEnabled": s.settings.is_truthy("music_enabled"),
        "deviceId": s.pairing.frame_id(),
        "frameId": s.pairing.frame_id(),
        "frameName": s.settings.get_or("frame_name", "FreeMeo OnThe8s"),
        "photoCount": s.photos.count(),
        "engine": "rust",
        "deviceUptimeSec": s.app_uptime_sec(),
        "appUptimeSec": s.app_uptime_sec(),
        "platform": std::env::consts::OS,
        "arch": std::env::consts::ARCH,
    }))
}

async fn handle_weather(State(s): State<Arc<AppState>>) -> Json<Value> {
    let w = s.weather.current();
    Json(serde_json::to_value(w).unwrap_or_else(|_| json!({})))
}

async fn handle_clock(State(s): State<Arc<AppState>>) -> Json<Value> {
    let w = s.weather.current();
    let sw = s.space_weather.current();
    let clock = build_clock_state(&s.settings, w, sw);
    Json(serde_json::to_value(clock).unwrap_or_else(|_| json!({})))
}

async fn handle_broadcast(State(s): State<Arc<AppState>>) -> Json<Value> {
    let w = s.weather.current();
    let sw = s.space_weather.current();
    let clock = build_clock_state(&s.settings, w.clone(), sw.clone());
    let moon_calendar = upcoming_moon_phases(Utc::now());
    let host_active = s.host.active();
    let plugins = s.plugins.list_json(&s.settings);

    let city_up = if w.city.is_empty() {
        "LOCAL AREA".to_string()
    } else {
        w.city.to_uppercase()
    };
    let trend_arrow = match w.pressure_trend.as_str() {
        "rising" => "RISING",
        "falling" => "FALLING",
        _ => "STEADY",
    };
    let mut ldl_lines = vec![
        format!("CONDITIONS AT {city_up}"),
        format!(
            "TEMP: {}F  FEELS LIKE: {}F  DEWPOINT: {}F",
            if w.temp.is_empty() { "--" } else { &w.temp },
            w.feels_like_f,
            w.dewpoint_f
        ),
        format!(
            "WIND: {} {} MPH  GUSTS: {} MPH  HUMIDITY: {}%",
            w.wind_dir, w.wind_mph, w.wind_gust_mph, w.humidity_pct
        ),
        format!(
            "VISIB: {:.1} MI  CEILING: {}  UV: {:.1}",
            w.visibility_mi,
            w.ceiling.to_uppercase(),
            w.uv_index
        ),
        format!(
            "BAROMETRIC PRESSURE: {:.2} IN. ({trend_arrow})",
            w.pressure_inhg
        ),
        format!(
            "AIR QUALITY INDEX: {} ({})  PM2.5: {:.1}",
            w.air_quality.us_aqi,
            w.air_quality.category.to_uppercase(),
            w.air_quality.pm2_5
        ),
        format!(
            "SPACE WEATHER: KP {:.1} {}  SOLAR WIND: {:.0} KM/S",
            sw.kp_index,
            sw.storm_level.to_uppercase(),
            sw.solar_wind_kms
        ),
    ];
    if let Some(q) = w.earthquakes.first() {
        ldl_lines.push(format!(
            "LATEST QUAKE: M{:.1} {}",
            q.magnitude,
            q.place.to_uppercase()
        ));
    }
    if let Some(a) = w.alerts.first() {
        ldl_lines.insert(0, format!("ALERT: {}", a.event.to_uppercase()));
    }

    Json(json!({
        "clock": clock,
        "weather": w,
        "moon_calendar": moon_calendar,
        "host_active": host_active,
        "plugins": plugins,
        "ldl_lines": ldl_lines,
        "era": s.settings.get_or("broadcast_era", "allen_jackson"),
        "crt_enabled": s.settings.is_truthy("crt_enabled"),
    }))
}

async fn handle_host_status(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(json!({
        "active": s.host.active(),
        "clips": s.host.list_clips(),
    }))
}

async fn handle_host_skits(State(s): State<Arc<AppState>>) -> Json<Value> {
    let w = s.weather.current();
    let sw = s.space_weather.current();
    let clock = build_clock_state(&s.settings, w.clone(), sw.clone());
    let skits = s.host.catalog_skits(&w, &sw, Some(&clock));
    Json(json!({ "skits": skits, "count": skits.len() }))
}

#[derive(Deserialize)]
struct HostTriggerBody {
    id: Option<String>,
}

async fn handle_host_trigger(
    State(s): State<Arc<AppState>>,
    body: Option<Json<HostTriggerBody>>,
) -> Json<Value> {
    let id = body.and_then(|b| b.id.clone());
    let w = s.weather.current();
    let sw = s.space_weather.current();
    let clock = build_clock_state(&s.settings, w.clone(), sw.clone());
    let skit = s.host.trigger(id.as_deref(), &w, &sw, Some(&clock));
    Json(json!({ "status": "ok", "skit": skit }))
}

async fn handle_host_clip(
    State(s): State<Arc<AppState>>,
    Path(file): Path<String>,
) -> Response {
    let Ok(path) = s.host.resolve_clip(&file) else {
        return (StatusCode::NOT_FOUND, "clip not found").into_response();
    };
    match tokio::fs::read(&path).await {
        Ok(bytes) => ([(header::CONTENT_TYPE, mime_for(&file))], bytes).into_response(),
        Err(_) => (StatusCode::NOT_FOUND, "read error").into_response(),
    }
}

#[derive(Deserialize)]
struct HostUploadQuery {
    name: String,
    kind: Option<String>,
}

async fn handle_host_upload(
    State(s): State<Arc<AppState>>,
    Query(q): Query<HostUploadQuery>,
    body: Bytes,
) -> Response {
    let kind = q.kind.as_deref().unwrap_or("bumpers");
    match s.host.save_clip(kind, &q.name, &body) {
        Ok(saved) => Json(json!({ "status": "ok", "path": saved })).into_response(),
        Err(e) => (
            StatusCode::BAD_REQUEST,
            Json(json!({ "status": "error", "message": e.to_string() })),
        )
            .into_response(),
    }
}

async fn handle_system_install(State(s): State<Arc<AppState>>, body: Bytes) -> Response {
    #[cfg(target_os = "android")]
    {
        use std::process::Command;
        if body.is_empty() {
            return (
                StatusCode::BAD_REQUEST,
                Json(json!({ "status": "error", "message": "empty APK" })),
            )
                .into_response();
        }
        let stage_local = s.cfg.data_dir.join("remote_install.apk");
        if let Err(e) = std::fs::write(&stage_local, &body) {
            return (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(json!({ "status": "error", "message": e.to_string() })),
            )
                .into_response();
        }
        let stage_cmd = format!(
            "cp '{}' /data/local/tmp/ot8_ota.apk && chmod 644 /data/local/tmp/ot8_ota.apk && rm -f '{}'",
            stage_local.display(),
            stage_local.display()
        );
        let ok_stage = Command::new("su")
            .args(["-c", &stage_cmd])
            .status()
            .map(|st| st.success())
            .unwrap_or(false);
        if !ok_stage {
            return (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(json!({ "status": "error", "message": "su staging failed" })),
            )
                .into_response();
        }
        let _ = Command::new("su")
            .args([
                "-c",
                "nohup sh -c 'sleep 1; pm install -r -d /data/local/tmp/ot8_ota.apk && am start -n com.onthe8s/com.weatherstartv.MainActivity; rm -f /data/local/tmp/ot8_ota.apk' >/data/local/tmp/ot8_ota.log 2>&1 </dev/null &",
            ])
            .spawn();
        return Json(json!({ "status": "ok", "message": "Install started" })).into_response();
    }
    #[cfg(not(target_os = "android"))]
    {
        let _ = (s, body);
        (
            StatusCode::NOT_IMPLEMENTED,
            Json(json!({ "status": "error", "message": "OTA install is Android-only" })),
        )
            .into_response()
    }
}

async fn handle_config(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(json!({
        "version": freemeo_core::VERSION,
        "compatVersion": freemeo_core::COMPAT_API_VERSION,
        "frameId": s.pairing.frame_id(),
        "settings": s.settings.get_all_masked(),
    }))
}

async fn handle_time() -> Json<Value> {
    let now = Local::now();
    Json(json!({
        "iso": now.to_rfc3339(),
        "epochMs": now.timestamp_millis(),
        "time24": now.format("%H:%M:%S").to_string(),
        "date": now.format("%Y-%m-%d").to_string(),
    }))
}

async fn handle_system_info(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(json!({
        "version": freemeo_core::COMPAT_API_VERSION,
        "rustVersion": freemeo_core::VERSION,
        "os": std::env::consts::OS,
        "arch": std::env::consts::ARCH,
        "frameId": s.pairing.frame_id(),
        "appUptimeSec": s.app_uptime_sec(),
        "photoCount": s.photos.count(),
        "pluginCount": s.plugins.list_ids().len(),
    }))
}

async fn handle_screenshot() -> Response {
    #[cfg(target_os = "android")]
    {
        let res = tokio::task::spawn_blocking(|| {
            std::process::Command::new("su")
                .args(["-c", "screencap -p"])
                .output()
        })
        .await;
        match res {
            Ok(Ok(out)) if out.status.success() && !out.stdout.is_empty() => {
                ([(header::CONTENT_TYPE, "image/png")], out.stdout).into_response()
            }
            Ok(Ok(out)) => (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(json!({
                    "status": "error",
                    "message": String::from_utf8_lossy(&out.stderr).trim().to_string()
                })),
            )
                .into_response(),
            Ok(Err(e)) => (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(json!({ "status": "error", "message": e.to_string() })),
            )
                .into_response(),
            Err(e) => (
                StatusCode::INTERNAL_SERVER_ERROR,
                Json(json!({ "status": "error", "message": e.to_string() })),
            )
                .into_response(),
        }
    }
    #[cfg(not(target_os = "android"))]
    {
        (
            StatusCode::NOT_IMPLEMENTED,
            Json(json!({ "status": "error", "message": "screenshot is Android-only" })),
        )
            .into_response()
    }
}

async fn handle_settings_get(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(json!({ "settings": s.settings.get_all_masked() }))
}

async fn handle_settings_set(
    State(s): State<Arc<AppState>>,
    Json(body): Json<Value>,
) -> Response {
    let Some(obj) = body.as_object() else {
        return (StatusCode::BAD_REQUEST, Json(json!({"status":"error","message":"expected JSON object"}))).into_response();
    };
    let entries: Vec<(String, String)> = obj
        .iter()
        .map(|(k, v)| {
            let s_val = match v {
                Value::String(st) => st.clone(),
                other => other.to_string(),
            };
            (k.clone(), s_val)
        })
        .collect();
    match s.settings.set_many(entries) {
        Ok(updated) => {
            s.voice.set_muted(s.settings.is_truthy("voice_muted"));
            Json(json!({ "status": "ok", "updated": updated })).into_response()
        }
        Err(e) => (StatusCode::INTERNAL_SERVER_ERROR, Json(json!({"status":"error","message":e.to_string()}))).into_response(),
    }
}

async fn handle_location_get(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(json!({
        "lat": s.settings.get_f64("lat", 40.7128),
        "lon": s.settings.get_f64("lon", -74.0060),
        "mode": s.settings.get_or("location_mode", "auto"),
    }))
}

#[derive(Deserialize)]
struct LocationBody {
    lat: f64,
    lon: f64,
    mode: Option<String>,
}

async fn handle_location_set(
    State(s): State<Arc<AppState>>,
    Json(body): Json<LocationBody>,
) -> Json<Value> {
    let _ = s.settings.set("lat", &body.lat.to_string());
    let _ = s.settings.set("lon", &body.lon.to_string());
    let _ = s.settings.set("location_detected", "true");
    if let Some(m) = body.mode {
        let _ = s.settings.set("location_mode", &m);
    } else {
        let _ = s.settings.set("location_mode", "manual");
    }
    let w = s.weather.refresh_if_needed(&s.http, body.lat, body.lon, true).await;
    Json(json!({ "status": "ok", "lat": body.lat, "lon": body.lon, "city": w.city, "state": w.state }))
}

async fn handle_mode_weather(State(s): State<Arc<AppState>>) -> Json<Value> {
    s.photos.set_mode(DisplayMode::Weather);
    let muted = s.settings.is_truthy("voice_muted");
    s.voice.set_muted(muted);
    if !s.photos.is_night_mode()
        && !muted
        && !freemeo_core::voice::is_quiet_hours_now(&s.settings)
    {
        let outcome = s.voice.speak(
            "Now it's time for your Local on the 8's",
            SpeakTrigger::WeatherCycle,
            &s.settings,
        );
        if outcome.accepted && outcome.reason == "started" {
            spawn_voice_timeout(s.clone(), outcome.generation, outcome.clip_urls.len());
        }
    }
    Json(json!({ "status": "ok", "mode": "WEATHER" }))
}

async fn handle_mode_photos(State(s): State<Arc<AppState>>) -> Json<Value> {
    s.photos.set_mode(DisplayMode::Photo);
    let _ = s.voice.stop();
    Json(json!({ "status": "ok", "mode": "PHOTO" }))
}

async fn handle_night_on(State(s): State<Arc<AppState>>) -> Json<Value> {
    s.photos.set_night_mode(true);
    let _ = s.settings.set("night_mode", "true");
    Json(json!({ "status": "ok", "nightMode": true }))
}

async fn handle_night_off(State(s): State<Arc<AppState>>) -> Json<Value> {
    s.photos.set_night_mode(false);
    let _ = s.settings.set("night_mode", "false");
    Json(json!({ "status": "ok", "nightMode": false }))
}

#[derive(Deserialize)]
struct ValueBody {
    value: u32,
}

async fn handle_brightness(State(s): State<Arc<AppState>>, Json(b): Json<ValueBody>) -> Json<Value> {
    let v = b.value.min(255);
    let _ = s.settings.set("brightness", &v.to_string());
    Json(json!({ "status": "ok", "brightness": v }))
}

async fn handle_volume(State(s): State<Arc<AppState>>, Json(b): Json<ValueBody>) -> Json<Value> {
    let v = b.value.min(100);
    let _ = s.settings.set("volume", &v.to_string());
    s.music.set_volume(v);
    Json(json!({ "status": "ok", "volume": v }))
}

async fn handle_music_status(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(serde_json::to_value(s.music.status(&s.settings)).unwrap_or_else(|_| json!({})))
}

async fn handle_music_play(State(s): State<Arc<AppState>>) -> Json<Value> {
    s.music.play(&s.settings);
    Json(json!({ "status": "ok", "musicEnabled": true }))
}

async fn handle_music_pause(State(s): State<Arc<AppState>>) -> Json<Value> {
    s.music.pause(&s.settings);
    Json(json!({ "status": "ok", "musicEnabled": false }))
}

async fn handle_music_next(State(s): State<Arc<AppState>>) -> Json<Value> {
    s.music.next_track();
    Json(serde_json::to_value(s.music.status(&s.settings)).unwrap_or_else(|_| json!({})))
}

async fn handle_music_volume(State(s): State<Arc<AppState>>, Json(b): Json<ValueBody>) -> Json<Value> {
    let v = b.value.min(100);
    s.music.set_volume(v);
    let _ = s.settings.set("volume", &v.to_string());
    Json(json!({ "status": "ok", "volume": v }))
}

#[derive(Deserialize)]
struct SpeakBody {
    #[serde(default)]
    text: String,
    trigger: Option<String>,
    clips: Option<Vec<String>>,
}

async fn handle_speak(State(s): State<Arc<AppState>>, Json(b): Json<SpeakBody>) -> Json<Value> {
    let trigger = match b.trigger.as_deref() {
        Some("boot") => SpeakTrigger::Boot,
        Some("location_move") => SpeakTrigger::LocationMove,
        Some("weather_cycle") => SpeakTrigger::WeatherCycle,
        Some("alarm") => SpeakTrigger::Alarm,
        _ => SpeakTrigger::Manual,
    };
    if s.photos.is_night_mode() {
        return Json(json!({
            "accepted": false,
            "reason": "night mode",
            "generation": s.voice.generation(),
            "clips": [],
            "clip_urls": [],
        }));
    }
    if trigger == SpeakTrigger::WeatherCycle && s.photos.mode() != DisplayMode::Weather {
        return Json(json!({
            "accepted": false,
            "reason": "not in weather mode",
            "generation": s.voice.generation(),
            "clips": [],
            "clip_urls": [],
        }));
    }
    let outcome = if let Some(ref clips) = b.clips {
        s.voice.speak_clips(clips, &b.text, trigger, &s.settings)
    } else {
        s.voice.speak(&b.text, trigger, &s.settings)
    };
    if outcome.accepted && outcome.reason == "started" {
        spawn_voice_timeout(s.clone(), outcome.generation, outcome.clip_urls.len());
    }
    Json(serde_json::to_value(outcome).unwrap_or_else(|_| json!({})))
}

async fn handle_speak_weather(State(s): State<Arc<AppState>>) -> Json<Value> {
    let w = s.weather.current();
    let clips = s.voice.build_current_weather_clips(&w);
    let label = format!(
        "Current conditions {} degrees {} in {}, {}",
        w.temp, w.condition, w.city, w.state
    );
    let outcome = s
        .voice
        .speak_clips(&clips, &label, SpeakTrigger::Manual, &s.settings);
    if outcome.accepted && outcome.reason == "started" {
        spawn_voice_timeout(s.clone(), outcome.generation, outcome.clip_urls.len());
    }
    Json(serde_json::to_value(outcome).unwrap_or_else(|_| json!({})))
}

async fn handle_voice_active(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(json!({
        "active": s.voice.active_playback(),
        "generation": s.voice.generation(),
        "muted": s.voice.is_muted() || s.settings.is_truthy("voice_muted"),
        "mp3_count": s.voice.mp3_count(),
    }))
}

#[derive(Deserialize)]
struct VoiceAckBody {
    generation: u64,
}

async fn handle_voice_ack(
    State(s): State<Arc<AppState>>,
    Json(b): Json<VoiceAckBody>,
) -> Json<Value> {
    if let Some(promoted) = s.voice.finish(b.generation) {
        spawn_voice_timeout(s.clone(), promoted.generation, promoted.clip_urls.len());
    }
    Json(json!({ "status": "ok", "generation": b.generation }))
}

async fn handle_voice_file(
    State(s): State<Arc<AppState>>,
    Path(file): Path<String>,
) -> Response {
    let rel = file.trim_start_matches('/');
    let path = if rel == "eas_tone.mp3" {
        s.cfg.assets_dir.join("eas_tone.mp3")
    } else {
        match s.voice.resolve_voice_file(rel) {
            Ok(p) => p,
            Err(_) => return (StatusCode::NOT_FOUND, "voice clip not found").into_response(),
        }
    };
    if !path.is_file() {
        return (StatusCode::NOT_FOUND, "voice clip not found").into_response();
    }
    match tokio::fs::read(&path).await {
        Ok(bytes) => (
            [
                (header::CONTENT_TYPE, "audio/mpeg"),
                (header::CACHE_CONTROL, "public, max-age=86400"),
            ],
            bytes,
        )
            .into_response(),
        Err(_) => (StatusCode::NOT_FOUND, "read error").into_response(),
    }
}

async fn handle_voice_status(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(serde_json::to_value(s.voice.status(&s.settings)).unwrap_or_else(|_| json!({})))
}

async fn handle_voice_stop(State(s): State<Arc<AppState>>) -> Json<Value> {
    let gen = s.voice.stop();
    Json(json!({ "status": "ok", "generation": gen, "speaking": false }))
}

async fn handle_voice_rescan(State(s): State<Arc<AppState>>) -> Json<Value> {
    let mp3_count = s.voice.set_voice_dir(s.cfg.assets_dir.join("voice"));
    Json(json!({ "status": "ok", "mp3_count": mp3_count }))
}

async fn handle_photos_status(State(s): State<Arc<AppState>>) -> Json<Value> {
    let current_meta = s.photos.current_entry();
    let upcoming = s.photos.upcoming_photos(4);
    Json(json!({
        "enabled": s.settings.is_truthy("photos_enabled"),
        "mode": s.photos.mode().as_str(),
        "count": s.photos.count(),
        "current": current_meta.as_ref().map(|e| e.name.clone()),
        "current_meta": current_meta,
        "upcoming": upcoming,
    }))
}

async fn handle_photos_list(State(s): State<Arc<AppState>>) -> Json<Value> {
    let _ = s.photos.rescan();
    let list = s.photos.list();
    Json(json!({ "photos": list, "count": list.len() }))
}

async fn handle_photos_rescan(State(s): State<Arc<AppState>>) -> Response {
    match s.photos.rescan() {
        Ok(count) => Json(json!({ "status": "ok", "count": count })).into_response(),
        Err(e) => (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(json!({ "status": "error", "message": e.to_string() })),
        )
            .into_response(),
    }
}

async fn handle_photos_next(State(s): State<Arc<AppState>>) -> Json<Value> {
    let next = s.photos.next_photo();
    Json(json!({ "status": "ok", "current": next }))
}

async fn handle_photos_enable(State(s): State<Arc<AppState>>) -> Json<Value> {
    let _ = s.settings.set("photos_enabled", "true");
    s.photos.set_running(true);
    Json(json!({ "status": "ok", "photosEnabled": true }))
}

async fn handle_photos_disable(State(s): State<Arc<AppState>>) -> Json<Value> {
    let _ = s.settings.set("photos_enabled", "false");
    Json(json!({ "status": "ok", "photosEnabled": false }))
}

#[derive(Deserialize)]
struct NameQuery {
    name: String,
}

#[derive(Deserialize)]
struct PhotoFileQuery {
    name: String,
    tier: Option<String>,
    v: Option<String>,
}

async fn handle_photos_upload(
    State(s): State<Arc<AppState>>,
    Query(q): Query<NameQuery>,
    body: Bytes,
) -> Response {
    match s.photos.save_upload(&q.name, &body) {
        Ok((name, dup)) => Json(json!({ "status": "ok", "name": name, "duplicate": dup })).into_response(),
        Err(e) => (StatusCode::BAD_REQUEST, Json(json!({"status":"error","message":e.to_string()}))).into_response(),
    }
}

async fn handle_photos_file(
    State(s): State<Arc<AppState>>,
    Query(q): Query<PhotoFileQuery>,
) -> Response {
    let (path, mime) = if let Some(tier) = q.tier.as_deref() {
        match s.photos.resolve_cached_variant(&q.name, tier) {
            Ok(pair) => pair,
            Err(_) => return (StatusCode::NOT_FOUND, "photo not found").into_response(),
        }
    } else {
        match s.photos.resolve_file(&q.name) {
            Ok(p) => (p, mime_for(&q.name)),
            Err(_) => return (StatusCode::NOT_FOUND, "photo not found").into_response(),
        }
    };
    let cache_ctrl = if q.v.is_some() {
        "public, max-age=604800, immutable"
    } else {
        "public, max-age=3600"
    };
    match tokio::fs::read(&path).await {
        Ok(bytes) => (
            [
                (header::CONTENT_TYPE, mime),
                (header::CACHE_CONTROL, cache_ctrl),
            ],
            bytes,
        )
            .into_response(),
        Err(_) => (StatusCode::NOT_FOUND, "read failed").into_response(),
    }
}

#[derive(Deserialize, Default)]
struct DeletePhotoQuery {
    name: Option<String>,
    filename: Option<String>,
}

async fn handle_photos_delete(
    State(s): State<Arc<AppState>>,
    Query(q): Query<DeletePhotoQuery>,
    body: Bytes,
) -> Response {
    let target = q.name.or(q.filename).or_else(|| {
        if body.is_empty() {
            return None;
        }
        serde_json::from_slice::<Value>(&body).ok().and_then(|v| {
            v.get("filename")
                .or_else(|| v.get("name"))
                .and_then(|n| n.as_str())
                .map(|s| s.to_string())
        })
    });
    let Some(name) = target.filter(|n| !n.is_empty()) else {
        return (
            StatusCode::BAD_REQUEST,
            Json(json!({"status":"error","message":"missing filename"})),
        )
            .into_response();
    };
    match s.photos.delete(&name) {
        Ok(()) => Json(json!({ "status": "ok", "deleted": name })).into_response(),
        Err(e) => (StatusCode::NOT_FOUND, Json(json!({"status":"error","message":e.to_string()}))).into_response(),
    }
}

async fn handle_plugins_list(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(s.plugins.list_json(&s.settings))
}

async fn handle_plugin_get(State(s): State<Arc<AppState>>, Path(id): Path<String>) -> Response {
    match s.plugins.get_json(&id, &s.settings) {
        Some(v) => Json(v).into_response(),
        None => (StatusCode::NOT_FOUND, Json(json!({"error":"plugin not found"}))).into_response(),
    }
}

async fn handle_plugin_refresh(State(s): State<Arc<AppState>>, Path(id): Path<String>) -> Response {
    match s.plugins.refresh_plugin(&id, &s.http, &s.settings).await {
        Ok(data) => Json(json!({ "status": "ok", "id": id, "data": data })).into_response(),
        Err(e) => (StatusCode::NOT_FOUND, Json(json!({"status":"error","message":e.to_string()}))).into_response(),
    }
}

async fn handle_plugin_settings(
    State(s): State<Arc<AppState>>,
    Path(id): Path<String>,
    Json(body): Json<HashMap<String, Value>>,
) -> Response {
    let updates: HashMap<String, String> = body
        .into_iter()
        .map(|(k, v)| {
            let val = match v {
                Value::String(st) => st,
                other => other.to_string(),
            };
            (k, val)
        })
        .collect();
    match s.plugins.update_settings(&id, updates) {
        Ok(()) => Json(json!({ "status": "ok", "id": id })).into_response(),
        Err(e) => (StatusCode::NOT_FOUND, Json(json!({"status":"error","message":e.to_string()}))).into_response(),
    }
}

async fn handle_plugin_file(
    State(s): State<Arc<AppState>>,
    Path((id, file)): Path<(String, String)>,
) -> Response {
    let rel = file.trim_start_matches('/');
    let bytes = match s.plugins.read_asset(&id, rel) {
        Ok(Some((_, b))) => b,
        Ok(None) => return (StatusCode::NOT_FOUND, "not found").into_response(),
        Err(e) => return (StatusCode::BAD_REQUEST, e.to_string()).into_response(),
    };
    let mime = mime_for(rel);
    if rel.ends_with(".html") {
        let html = String::from_utf8_lossy(&bytes);
        if let Some((data, cfg, meta)) = s.plugins.get_plugin_payload(&id) {
            let inject = format!(
                r#"<script>
window.pluginData = {data};
window.pluginConfig = {cfg};
window.pluginMeta = {meta};
window.Android = window.Android || {{
  pluginReady: function() {{ try {{ parent.postMessage({{type:'pluginReady',id:{id_json}}},'*'); }} catch(e){{}} }},
  pluginDone: function() {{ try {{ parent.postMessage({{type:'pluginDone',id:{id_json}}},'*'); }} catch(e){{}} }},
  pluginExtend: function(ms) {{ try {{ parent.postMessage({{type:'pluginExtend',id:{id_json},ms:ms}},'*'); }} catch(e){{}} }},
  pluginLog: function(m) {{ console.log('[plugin:' + {id_json} + ']', m); }}
}};
</script>"#,
                data = data,
                cfg = cfg,
                meta = meta,
                id_json = serde_json::to_string(&id).unwrap_or_else(|_| "\"\"".into()),
            );
            let injected = if let Some(pos) = html.find("<head>") {
                format!("{}{}{}", &html[..pos + 6], inject, &html[pos + 6..])
            } else {
                format!("{inject}{html}")
            };
            return ([(header::CONTENT_TYPE, mime)], injected).into_response();
        }
    }
    ([(header::CONTENT_TYPE, mime)], bytes).into_response()
}

fn detect_lan_ipv4(headers: &HeaderMap) -> String {
    if let Some(host_hdr) = headers.get(header::HOST).and_then(|v| v.to_str().ok()) {
        let host = host_hdr
            .trim()
            .split(':')
            .next()
            .unwrap_or("")
            .trim();
        if !host.is_empty()
            && host != "127.0.0.1"
            && host != "localhost"
            && host != "0.0.0.0"
        {
            return host.to_string();
        }
    }
    if let Ok(sock) = std::net::UdpSocket::bind("0.0.0.0:0") {
        if sock.connect("8.8.8.8:80").is_ok() {
            if let Ok(addr) = sock.local_addr() {
                let ip = addr.ip();
                if !ip.is_loopback() && !ip.is_unspecified() {
                    return ip.to_string();
                }
            }
        }
    }
    "127.0.0.1".to_string()
}

fn build_pair_json(s: &AppState, headers: &HeaderMap, sess: &freemeo_core::pairing::PairingSession) -> Value {
    let frame_ip = detect_lan_ipv4(headers);
    let port = s.cfg.api_port;
    let frame_id = s.pairing.frame_id();
    let frame_name = s.settings.get_or("frame_name", "FreeMeo OnThe8s");
    let qr_payload = format!(
        "freemeo://pair?id={}&code={}&ip={}&port={}&fid={}",
        sess.pairing_id, sess.code, frame_ip, port, frame_id
    );
    json!({
        "status": "ok",
        "active": true,
        "frame_id": frame_id,
        "frameId": frame_id,
        "frame_name": frame_name,
        "frameName": frame_name,
        "pairing_id": sess.pairing_id,
        "pairingId": sess.pairing_id,
        "code": sess.code,
        "frame_ip": frame_ip,
        "port": port,
        "expires_at_ms": sess.expires_at_ms,
        "expiresAtMs": sess.expires_at_ms,
        "qr_payload": qr_payload,
    })
}

async fn handle_pair_start(State(s): State<Arc<AppState>>, headers: HeaderMap) -> Json<Value> {
    let sess = s.pairing.start_pairing();
    Json(build_pair_json(&s, &headers, &sess))
}

async fn handle_pair_active(State(s): State<Arc<AppState>>, headers: HeaderMap) -> Json<Value> {
    match s.pairing.active_pairing() {
        Some(sess) => Json(build_pair_json(&s, &headers, &sess)),
        None => Json(json!({
            "status": "none",
            "active": false,
            "frame_id": s.pairing.frame_id(),
            "frameId": s.pairing.frame_id(),
        })),
    }
}

fn header_str(headers: &HeaderMap, key: &str) -> String {
    headers
        .get(key)
        .and_then(|v| v.to_str().ok())
        .map(|s| s.trim().to_string())
        .unwrap_or_default()
}

async fn handle_pair_complete(
    State(s): State<Arc<AppState>>,
    headers: HeaderMap,
    body: Bytes,
) -> Response {
    let Ok(v) = serde_json::from_slice::<Value>(&body) else {
        return (
            StatusCode::BAD_REQUEST,
            Json(json!({ "status": "error", "error": "invalid JSON", "message": "invalid JSON" })),
        )
            .into_response();
    };
    let field = |snake: &str, camel: &str| -> String {
        v.get(snake)
            .or_else(|| v.get(camel))
            .and_then(|x| x.as_str())
            .unwrap_or("")
            .to_string()
    };
    let pairing_id = field("pairing_id", "pairingId");
    let phone_id = field("phone_id", "phoneId");
    let phone_name = field("phone_name", "phoneName");
    let body_cert = field("app_cert_hash", "appCertHash");

    let sig_hdr = header_str(&headers, "x-pair-sig");
    let result = if !sig_hdr.is_empty() {
        let ts_s = header_str(&headers, "x-pair-timestamp")
            .parse::<i64>()
            .unwrap_or(0);
        let nonce = header_str(&headers, "x-pair-nonce");
        let cert_hdr = header_str(&headers, "x-pair-appcert");
        let app_cert = if cert_hdr.is_empty() {
            body_cert.as_str()
        } else {
            cert_hdr.as_str()
        };
        let pid_hdr = header_str(&headers, "x-pair-id");
        let eff_phone_id = if phone_id.is_empty() {
            pid_hdr.as_str()
        } else {
            phone_id.as_str()
        };
        s.pairing.complete_pairing_v1(&freemeo_core::pairing::CompletePairingV1Req {
            pairing_id: &pairing_id,
            phone_id: eff_phone_id,
            phone_name: &phone_name,
            app_cert_hash: app_cert,
            timestamp_s: ts_s,
            nonce: &nonce,
            raw_body: &body,
            signature: &sig_hdr,
        })
    } else {
        let timestamp_s = v.get("timestamp").and_then(|x| x.as_i64()).unwrap_or(0);
        let nonce = v.get("nonce").and_then(|x| x.as_str()).unwrap_or("");
        let signature = v.get("signature").and_then(|x| x.as_str()).unwrap_or("");
        s.pairing.complete_pairing(&freemeo_core::pairing::CompletePairingReq {
            pairing_id: &pairing_id,
            phone_id: &phone_id,
            phone_name: &phone_name,
            app_cert_hash: &body_cert,
            timestamp_s,
            nonce,
            signature,
        })
    };

    match result {
        Ok(true) => Json(json!({
            "status": "ok",
            "paired": true,
            "frame_id": s.pairing.frame_id(),
            "frameId": s.pairing.frame_id(),
            "frame_name": s.settings.get_or("frame_name", "FreeMeo OnThe8s"),
            "permissions": ["upload", "control"],
        }))
        .into_response(),
        Ok(false) => (
            StatusCode::UNAUTHORIZED,
            Json(json!({
                "status": "error",
                "error": "pairing verification failed",
                "message": "pairing verification failed",
            })),
        )
            .into_response(),
        Err(e) => (
            StatusCode::INTERNAL_SERVER_ERROR,
            Json(json!({ "status": "error", "error": e.to_string(), "message": e.to_string() })),
        )
            .into_response(),
    }
}

async fn handle_pair_devices(State(s): State<Arc<AppState>>) -> Json<Value> {
    let devices = s.pairing.devices();
    Json(json!({ "devices": devices, "count": devices.len() }))
}

#[derive(Deserialize)]
struct RevokeBody {
    #[serde(alias = "phone_id")]
    #[serde(rename = "phoneId")]
    phone_id: String,
}

async fn handle_pair_revoke(
    State(s): State<Arc<AppState>>,
    Json(b): Json<RevokeBody>,
) -> Json<Value> {
    let revoked = s.pairing.revoke(&b.phone_id).unwrap_or(false);
    Json(json!({ "status": "ok", "revoked": revoked }))
}

async fn handle_pair_verify(State(s): State<Arc<AppState>>, headers: HeaderMap) -> Json<Value> {
    let phone_id = header_str(&headers, "x-pair-id");
    let paired = s.pairing.is_phone_paired(&phone_id);
    Json(json!({
        "status": "ok",
        "paired": paired,
        "frame_id": s.pairing.frame_id(),
        "frameId": s.pairing.frame_id(),
        "pairedCount": s.pairing.devices().iter().filter(|d| !d.revoked).count(),
    }))
}

async fn handle_weather_page(State(s): State<Arc<AppState>>) -> Response {
    serve_onthe8s_index(&s).await
}

async fn handle_root_asset(
    State(s): State<Arc<AppState>>,
    Path(file): Path<String>,
) -> Response {
    serve_static_asset(&s.cfg.assets_dir, &file, true).await
}

async fn handle_core_data_asset(
    State(s): State<Arc<AppState>>,
    Path(file): Path<String>,
) -> Response {
    let base = s.cfg.assets_dir.join("onthe8s").join("data");
    serve_static_asset(&base, &file, false).await
}

async fn handle_core_scripts_asset(
    State(s): State<Arc<AppState>>,
    Path(file): Path<String>,
) -> Response {
    let base = s.cfg.assets_dir.join("onthe8s").join("scripts");
    serve_static_asset(&base, &file, true).await
}

async fn handle_core_images_asset(
    State(s): State<Arc<AppState>>,
    Path(file): Path<String>,
) -> Response {
    let base = s.cfg.assets_dir.join("onthe8s").join("images");
    serve_static_asset(&base, &file, false).await
}

async fn handle_core_resources_asset(
    State(s): State<Arc<AppState>>,
    Path(file): Path<String>,
) -> Response {
    let base = s.cfg.assets_dir.join("onthe8s").join("resources");
    serve_static_asset(&base, &file, true).await
}

async fn handle_core_fonts_asset(
    State(s): State<Arc<AppState>>,
    Path(file): Path<String>,
) -> Response {
    let base = s.cfg.assets_dir.join("onthe8s").join("fonts");
    serve_static_asset(&base, &file, false).await
}

async fn handle_onthe8s_asset(
    State(s): State<Arc<AppState>>,
    Path(file): Path<String>,
) -> Response {
    let rel = file.trim_start_matches('/');
    if rel.is_empty() || rel == "index.html" {
        return serve_onthe8s_index(&s).await;
    }
    let base = s.cfg.assets_dir.join("onthe8s");
    serve_static_asset(&base, rel, true).await
}

fn sanitize_rel_path(raw: &str) -> Option<&str> {
    let rel = raw.trim_start_matches('/');
    if rel.is_empty() || rel.contains("..") || rel.contains('\\') || rel.contains('\0') {
        return None;
    }
    Some(rel)
}

async fn serve_static_asset(base: &std::path::Path, raw_rel: &str, rewrite_appassets: bool) -> Response {
    let Some(rel) = sanitize_rel_path(raw_rel) else {
        return (StatusCode::BAD_REQUEST, "bad path").into_response();
    };
    let path = base.join(rel);
    if !path.is_file() {
        return (StatusCode::NOT_FOUND, "not found").into_response();
    }
    let mime = mime_for(rel);
    if rewrite_appassets && (rel.ends_with(".js") || rel.ends_with(".html") || rel.ends_with(".css")) {
        match tokio::fs::read_to_string(&path).await {
            Ok(text) => {
                let rewritten = text.replace(APPASSETS_PREFIX, "/assets/");
                return (
                    [
                        (header::CONTENT_TYPE, mime),
                        (header::CACHE_CONTROL, "no-store"),
                    ],
                    rewritten,
                )
                    .into_response();
            }
            Err(_) => {
                // Fall back to raw bytes if non-UTF-8
            }
        }
    }
    match tokio::fs::read(&path).await {
        Ok(bytes) => ([(header::CONTENT_TYPE, mime)], bytes).into_response(),
        Err(_) => (StatusCode::NOT_FOUND, "read error").into_response(),
    }
}

async fn serve_onthe8s_index(s: &AppState) -> Response {
    let path = s.cfg.assets_dir.join("onthe8s").join("index.html");
    let raw = match tokio::fs::read_to_string(&path).await {
        Ok(t) => t,
        Err(_) => return (StatusCode::NOT_FOUND, "onthe8s/index.html not found").into_response(),
    };
    let mut html = raw.replace(APPASSETS_PREFIX, "/assets/");
    let head_inject = concat!(
        r#"<style>html,body{margin:0;padding:0;width:100%;height:100%;overflow:hidden;background:#000;}</style>"#,
        r#"<link rel="stylesheet" type="text/css" href="/assets/css/logo.css">"#,
        r#"<link rel="stylesheet" type="text/css" href="/assets/css/extended-forecast.css">"#,
        r#"<link rel="stylesheet" type="text/css" href="/assets/css/map-icons.css">"#,
        r#"<link rel="stylesheet" type="text/css" href="/assets/css/travel-forecast.css">"#,
        r#"<link rel="stylesheet" type="text/css" href="/assets/css/crt-effect.css">"#,
        r#"<link rel="stylesheet" type="text/css" href="/assets/css/vcr-effect.css">"#,
        r#"<script src="/api/android-bridge.js"></script>"#,
    );
    if let Some(pos) = html.find("<head>") {
        html.insert_str(pos + 6, head_inject);
    } else {
        html.insert_str(0, head_inject);
    }
    let scripts_json = serde_json::to_string(&KIOSK_INJECT_SCRIPTS).unwrap_or_else(|_| "[]".into());
    let tail_inject = format!(
        r#"<script>(function(){{
if(window.__kioskOK)return;
window.__kioskOK=true;
var list={scripts_json};
function loadNext(i){{
  if(i>=list.length)return;
  var s=document.createElement('script');
  s.type='text/javascript';
  s.src=list[i];
  s.onload=function(){{loadNext(i+1);}};
  s.onerror=function(){{console.warn('[kiosk] failed to load',list[i]);loadNext(i+1);}};
  (document.head||document.documentElement).appendChild(s);
}}
if(document.readyState==='complete'){{loadNext(0);}}
else{{window.addEventListener('load',function(){{loadNext(0);}});}}
}})();</script>"#
    );
    if let Some(pos) = html.rfind("</body>") {
        html.insert_str(pos, &tail_inject);
    } else {
        html.push_str(&tail_inject);
    }
    (
        [
            (header::CONTENT_TYPE, "text/html; charset=utf-8"),
            (header::CACHE_CONTROL, "no-store"),
        ],
        html,
    )
        .into_response()
}

fn format_minutes_12h(minutes: i32) -> String {
    let m = minutes.rem_euclid(1440);
    let h24 = m / 60;
    let mm = m % 60;
    let (h12, ap) = match h24 {
        0 => (12, "AM"),
        1..=11 => (h24, "AM"),
        12 => (12, "PM"),
        _ => (h24 - 12, "PM"),
    };
    format!("{h12}:{mm:02} {ap}")
}

fn build_merged_weather_json(s: &AppState) -> Value {
    let w = s.weather.current();
    let sw = s.space_weather.current();
    let clock = build_clock_state(&s.settings, w.clone(), sw.clone());
    let hourly_temps: Vec<i32> = w.hourly.iter().map(|h| h.temp_f).collect();
    let hourly_precip: Vec<i32> = w.hourly.iter().map(|h| h.precip_prob).collect();
    let hourly_labels: Vec<String> = w.hourly.iter().map(|h| h.label.clone()).collect();
    let (today_day, today_cond, today_hi, today_lo) = match w.extended.first() {
        Some(d) => (d.day.clone(), d.condition.clone(), d.high_f.to_string(), d.low_f.to_string()),
        None => (String::new(), String::new(), String::new(), String::new()),
    };
    let (tomorrow_day, tomorrow_cond, tomorrow_hi, tomorrow_lo) = match w.tomorrow.as_ref() {
        Some(t) => (t.day.clone(), t.condition.clone(), t.high_f.to_string(), t.low_f.to_string()),
        None => match w.extended.get(1) {
            Some(d) => (d.day.clone(), d.condition.clone(), d.high_f.to_string(), d.low_f.to_string()),
            None => (String::new(), String::new(), String::new(), String::new()),
        },
    };
    let next_precip = w
        .hourly
        .iter()
        .find(|h| h.precip_prob >= 30)
        .map(|h| format!("{}% CHANCE AT {}", h.precip_prob, h.label.to_uppercase()))
        .unwrap_or_default();

    let mut map = serde_json::Map::with_capacity(64);
    map.insert("temp".into(), json!(w.temp));
    map.insert("condition".into(), json!(w.condition));
    map.insert("humidity".into(), json!(format!("{}%", w.humidity_pct)));
    map.insert("windSpeed".into(), json!(format!("{} mph", w.wind_mph)));
    map.insert("windDir".into(), json!(w.wind_dir));
    map.insert(
        "windGust".into(),
        json!(if w.wind_gust_mph > 0 { format!("{} mph", w.wind_gust_mph) } else { String::new() }),
    );
    map.insert("cloudCover".into(), json!(w.cloud_cover_low.max(w.cloud_cover_high).to_string()));
    map.insert("pressure".into(), json!(format!("{:.2}", w.pressure_inhg)));
    map.insert("dewPoint".into(), json!(w.dewpoint_f.to_string()));
    map.insert("feelsLike".into(), json!(w.feels_like_f.to_string()));
    map.insert(
        "aqi".into(),
        json!(if w.air_quality.us_aqi > 0 { w.air_quality.us_aqi.to_string() } else { String::new() }),
    );
    map.insert("aqiCategory".into(), json!(w.air_quality.category));
    map.insert("pollenGrass".into(), json!(w.air_quality.grass_pollen.to_string()));
    map.insert("pollenTree".into(), json!(w.air_quality.birch_pollen.to_string()));
    map.insert("pollenWeed".into(), json!(w.air_quality.ragweed_pollen.to_string()));
    map.insert("uvIndex".into(), json!(format!("{:.1}", w.uv_index)));
    map.insert(
        "precipProb".into(),
        json!(w.hourly.first().map(|h| h.precip_prob.to_string()).unwrap_or_default()),
    );
    map.insert("sunrise".into(), json!(format_minutes_12h(w.sunrise_min)));
    map.insert("sunset".into(), json!(format_minutes_12h(w.sunset_min)));
    map.insert("city".into(), json!(w.city));
    map.insert("state".into(), json!(w.state));
    map.insert("sources".into(), json!("open-meteo,nws,rust-core"));
    let ics = freemeo_core::optics::get_ics_flag(w.wind_mph as f64, &w.condition);
    let sem = freemeo_core::optics::get_semaphore_aspect(&w.condition, clock.celestial.is_sun_up);
    map.insert("sunAltitude".into(), json!(clock.celestial.sun_altitude_deg));
    map.insert("sunAzimuth".into(), json!(clock.celestial.sun_azimuth_deg));
    map.insert("solarPhase".into(), json!(clock.celestial.twilight_phase));
    map.insert("isSunUp".into(), json!(clock.celestial.is_sun_up));
    map.insert("moonAltitude".into(), json!(clock.celestial.moon_altitude_deg));
    map.insert("moonAzimuth".into(), json!(clock.celestial.moon_azimuth_deg));
    map.insert("moonIllumination".into(), json!(format!("{:.0}", clock.celestial.moon_illumination_pct)));
    map.insert("moonPhaseName".into(), json!(clock.celestial.moon_phase_name));
    map.insert("isMoonUp".into(), json!(clock.celestial.is_moon_up));
    map.insert("kpIndex".into(), json!(sw.kp_index));
    map.insert("geomagneticScale".into(), json!(sw.storm_level));
    map.insert("auroraActive".into(), json!(sw.aurora_likely));
    map.insert("solarWindSpeed".into(), json!(sw.solar_wind_kms));
    map.insert("solarFlareClass".into(), json!(sw.flare_class));
    map.insert("hasSolarHalo22Deg".into(), json!(clock.optics.halo_possible));
    map.insert("hasSunDogsParhelia".into(), json!(clock.optics.sundog_possible));
    map.insert("hasRainbow42Deg".into(), json!(clock.optics.rainbow_possible));
    map.insert("turbidityIndex".into(), json!(clock.optics.scattering_index));
    map.insert("skyReddeningFactor".into(), json!(clock.optics.haze_factor));
    map.insert("cloudCoverLow".into(), json!(w.cloud_cover_low));
    map.insert("cloudCoverHigh".into(), json!(w.cloud_cover_high));
    map.insert("stormglassMorphology".into(), json!(clock.stormglass.crystal_state));
    map.insert("stormglassForecast".into(), json!(clock.stormglass.forecast));
    map.insert("stormglassColorHex".into(), json!(clock.stormglass.hex_color));
    map.insert("icsCode".into(), json!(ics.code));
    map.insert("icsName".into(), json!(ics.name));
    map.insert("icsDescription".into(), json!(ics.meaning));
    map.insert("semaphoreSymbol".into(), json!(sem.aspect));
    map.insert("semaphoreMeaning".into(), json!(sem.description));
    map.insert("hourlyTemps".into(), json!(hourly_temps));
    map.insert("hourlyPrecip".into(), json!(hourly_precip));
    map.insert("hourlyLabels".into(), json!(hourly_labels));
    map.insert("todayDay".into(), json!(today_day));
    map.insert("todayCond".into(), json!(today_cond));
    map.insert("todayHi".into(), json!(today_hi));
    map.insert("todayLo".into(), json!(today_lo));
    map.insert("tomorrowDay".into(), json!(tomorrow_day));
    map.insert("tomorrowCond".into(), json!(tomorrow_cond));
    map.insert("tomorrowHi".into(), json!(tomorrow_hi));
    map.insert("tomorrowLo".into(), json!(tomorrow_lo));
    map.insert("nextPrecipLabel".into(), json!(next_precip));
    Value::Object(map)
}

async fn handle_merged_weather(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(build_merged_weather_json(&s))
}

fn urlencode_component(raw: &str) -> String {
    let mut out = String::with_capacity(raw.len() * 2);
    for b in raw.bytes() {
        if b.is_ascii_alphanumeric() || matches!(b, b'-' | b'_' | b'.' | b'~') {
            out.push(b as char);
        } else {
            out.push_str(&format!("%{b:02X}"));
        }
    }
    out
}

fn build_weather_initial_url(s: &AppState) -> String {
    let music_enabled = s.settings.get_or("music_enabled", "1");
    let music_flag = if music_enabled == "0" || music_enabled.eq_ignore_ascii_case("false") {
        "0"
    } else {
        "1"
    };
    let music_vol = (s.settings.get_u32("music_volume", 50).min(100) as f64) / 100.0;
    let speed_raw = s.settings.get_or("display_speed", "1.25");
    let speed = match speed_raw.as_str() {
        "0.75" | "1.0" | "1.00" | "1.25" | "1.5" | "1.50" => speed_raw.as_str(),
        _ => "1.25",
    };
    let np_raw = s.settings.get_or("now_playing_modal", "true").to_ascii_lowercase();
    let now_playing = match np_raw.as_str() {
        "0" | "no" | "off" | "false" => "false",
        _ => "true",
    };
    let bg_fmt = if s.settings.get_or("background_format", "png").eq_ignore_ascii_case("svg") {
        "svg"
    } else {
        "png"
    };
    let loc_mode = if s.settings.get_or("location_mode", "auto") == "manual" {
        "manual"
    } else {
        "auto"
    };
    let ipgeo = if s.settings.get_or("ipgeo_enabled", "1") == "0" { "0" } else { "1" };
    let lat = s.settings.get_f64("lat", 40.7128);
    let lon = s.settings.get_f64("lon", -74.0060);
    let lat_lon_json = format!(r#"{{"lat":{lat},"lon":{lon}}}"#);
    format!(
        "/onthe8s/index.html?settings-kiosk-checkbox=true&settings-wide-checkbox=true&settings-mediaPlaying-boolean=false&settings-speed-select={speed}&settings-backgroundFormat-select={bg_fmt}&settings-nowPlayingModal-checkbox={now_playing}&settings-units-select=us&settings-refreshTime-select=300000&kiosk_music={music_flag}&kiosk_vol={music_vol}&kiosk_shuffle=1&kiosk_loc_mode={loc_mode}&kiosk_ipgeo={ipgeo}&settings-customFeedEnable-checkbox=true&settings-customFeed-string={feed}&hourly-checkbox=true&hourly-graph-checkbox=true&travel-checkbox=true&spc-outlook-checkbox=true&regional-forecast-checkbox=true&almanac-checkbox=true&webcam-checkbox=true&latLon={ll}",
        feed = urlencode_component("https://news.kagi.com/tech.xml"),
        ll = urlencode_component(&lat_lon_json),
    )
}

async fn handle_weather_url(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(json!({ "url": build_weather_initial_url(&s) }))
}

fn is_allowed_proxy_host(host: &str) -> bool {
    matches!(
        host,
        "api.weather.gov"
            | "forecast.weather.gov"
            | "radar.weather.gov"
            | "www.spc.noaa.gov"
            | "api.rainviewer.com"
            | "tilecache.rainviewer.com"
            | "mesonet.agron.iastate.edu"
            | "iem.weather.im"
            | "basemaps.cartocdn.com"
            | "a.basemaps.cartocdn.com"
            | "b.basemaps.cartocdn.com"
            | "c.basemaps.cartocdn.com"
            | "d.basemaps.cartocdn.com"
            | "falcontechnix.com"
            | "api.windy.com"
            | "images-webcams.windy.com"
            | "aviationweather.gov"
            | "archive.org"
            | "ipinfo.io"
            | "ipapi.co"
            | "map.blitzortung.org"
            | "news.kagi.com"
            | "geocode.arcgis.com"
            | "api.open-meteo.com"
            | "air-quality-api.open-meteo.com"
            | "airquality.googleapis.com"
            | "weather.googleapis.com"
    )
}

#[derive(Deserialize)]
struct ProxyQuery {
    url: String,
}

async fn handle_proxy(
    State(s): State<Arc<AppState>>,
    Query(q): Query<ProxyQuery>,
) -> Response {
    let Ok(parsed) = reqwest::Url::parse(&q.url) else {
        return (StatusCode::BAD_REQUEST, "invalid proxy url").into_response();
    };
    if parsed.scheme() != "https" {
        return (StatusCode::BAD_REQUEST, "only https allowed").into_response();
    }
    let Some(host) = parsed.host_str().map(|h| h.to_ascii_lowercase()) else {
        return (StatusCode::BAD_REQUEST, "missing host").into_response();
    };
    if host == "pollen.googleapis.com" {
        return (
            StatusCode::FORBIDDEN,
            [(header::CONTENT_TYPE, "application/json")],
            r#"{"error":"pollen api disabled"}"#,
        )
            .into_response();
    }
    if host == "airquality.googleapis.com"
        && !s.settings.is_truthy("google_api_enabled")
        && !s.settings.is_truthy("google_aqi_enabled")
    {
        return (
            StatusCode::FORBIDDEN,
            [(header::CONTENT_TYPE, "application/json")],
            r#"{"error":"endpoint disabled by user pref"}"#,
        )
            .into_response();
    }
    if host == "weather.googleapis.com"
        && !s.settings.is_truthy("google_api_enabled")
        && !s.settings.is_truthy("google_weather_enabled")
    {
        return (
            StatusCode::FORBIDDEN,
            [(header::CONTENT_TYPE, "application/json")],
            r#"{"error":"endpoint disabled by user pref"}"#,
        )
            .into_response();
    }
    if !is_allowed_proxy_host(&host) {
        return (
            StatusCode::FORBIDDEN,
            [(header::CONTENT_TYPE, "application/json")],
            r#"{"error":"host not allowlisted"}"#,
        )
            .into_response();
    }

    let mut req = proxy_client().get(parsed.as_str());
    if host == "api.windy.com" {
        let key = s.settings.get_or("windy_webcams_key", "");
        if !key.is_empty() {
            req = req.header("x-windy-api-key", key);
        }
    }
    let resp = match req.send().await {
        Ok(r) => r,
        Err(e) => {
            return (
                StatusCode::BAD_GATEWAY,
                [(header::CONTENT_TYPE, "application/json")],
                json!({ "error": e.to_string() }).to_string(),
            )
                .into_response();
        }
    };
    let status = StatusCode::from_u16(resp.status().as_u16()).unwrap_or(StatusCode::BAD_GATEWAY);
    let content_type = resp
        .headers()
        .get(header::CONTENT_TYPE)
        .and_then(|v| v.to_str().ok())
        .unwrap_or("application/octet-stream")
        .to_string();
    let bytes = match resp.bytes().await {
        Ok(b) if b.len() <= MAX_PROXY_BYTES => b,
        Ok(_) => {
            return (StatusCode::BAD_GATEWAY, "upstream response too large").into_response();
        }
        Err(e) => {
            return (StatusCode::BAD_GATEWAY, e.to_string()).into_response();
        }
    };
    (
        status,
        [
            (header::CONTENT_TYPE, content_type),
            (header::ACCESS_CONTROL_ALLOW_ORIGIN, "*".to_string()),
        ],
        bytes,
    )
        .into_response()
}

async fn handle_android_bridge(State(s): State<Arc<AppState>>) -> Response {
    let settings_map = s.settings.get_all_masked();
    let settings_json = serde_json::to_string(&settings_map).unwrap_or_else(|_| "{}".into());
    let merged = build_merged_weather_json(&s);
    let merged_json = serde_json::to_string(&merged).unwrap_or_else(|_| "{}".into());
    let version_json = serde_json::to_string(freemeo_core::COMPAT_API_VERSION)
        .unwrap_or_else(|_| "\"9.5.3\"".into());
    let night_mode = s.photos.is_night_mode();
    let lat = s.settings.get_f64("lat", 40.7128);
    let lon = s.settings.get_f64("lon", -74.0060);
    let windy_webcams = serde_json::to_string(&s.settings.get_or("windy_webcams_key", ""))
        .unwrap_or_else(|_| "\"\"".into());
    let windy_point = serde_json::to_string(&s.settings.get_or("windy_point_key", ""))
        .unwrap_or_else(|_| "\"\"".into());
    let windy_map = serde_json::to_string(&s.settings.get_or("windy_map_key", ""))
        .unwrap_or_else(|_| "\"\"".into());
    let google_key = serde_json::to_string(&s.settings.get_or("google_api_key", ""))
        .unwrap_or_else(|_| "\"\"".into());

    let js = format!(
        r#"(function(){{
'use strict';
var APP_VER={version_json};
var NIGHT={night_mode};
var SETTINGS={settings_json};
var MERGED={merged_json};
var LAT={lat};
var LON={lon};
var KEYS={{
  windyWebcams:{windy_webcams},
  windyPoint:{windy_point},
  windyMap:{windy_map},
  google:{google_key}
}};
var PROXY_HOSTS={{
  'api.weather.gov':1,'forecast.weather.gov':1,'radar.weather.gov':1,'www.spc.noaa.gov':1,
  'api.rainviewer.com':1,'tilecache.rainviewer.com':1,'mesonet.agron.iastate.edu':1,'iem.weather.im':1,
  'basemaps.cartocdn.com':1,'a.basemaps.cartocdn.com':1,'b.basemaps.cartocdn.com':1,
  'c.basemaps.cartocdn.com':1,'d.basemaps.cartocdn.com':1,'falcontechnix.com':1,
  'api.windy.com':1,'images-webcams.windy.com':1,'aviationweather.gov':1,'archive.org':1,
  'ipinfo.io':1,'ipapi.co':1,'map.blitzortung.org':1,'news.kagi.com':1,'geocode.arcgis.com':1,
  'api.open-meteo.com':1,'air-quality-api.open-meteo.com':1,'airquality.googleapis.com':1,
  'weather.googleapis.com':1
}};
function rewriteUrl(u){{
  if(!u)return u;
  var s=(typeof u==='string')?u:(typeof u.href==='string'?u.href:String(u));
  if(s.indexOf('https://appassets.androidplatform.net/assets/')===0){{
    return '/assets/'+s.substring(45);
  }}
  if(s.indexOf('https://')===0){{
    var rest=s.substring(8);
    var slash=rest.indexOf('/');
    var host=(slash>=0?rest.substring(0,slash):rest).split(':')[0].toLowerCase();
    if(PROXY_HOSTS[host])return '/api/proxy?url='+encodeURIComponent(s);
  }}
  return s;
}}
var origOpen=XMLHttpRequest.prototype.open;
XMLHttpRequest.prototype.open=function(method,url,async,user,pass){{
  return origOpen.call(this,method,rewriteUrl(url),async!==false,user,pass);
}};
if(window.fetch){{
  var origFetch=window.fetch.bind(window);
  window.fetch=function(input,init){{
    if(typeof input==='string')return origFetch(rewriteUrl(input),init);
    if(input&&typeof input.href==='string')return origFetch(rewriteUrl(input.href),init);
    if(input&&typeof input.url==='string'){{
      var ru=rewriteUrl(input.url);
      if(ru!==input.url)return origFetch(ru,init);
    }}
    return origFetch(input,init);
  }};
}}
function postJson(url,body){{
  try{{origFetch(url,{{method:'POST',headers:{{'Content-Type':'application/json'}},body:JSON.stringify(body)}});}}
  catch(e){{
    try{{var x=new XMLHttpRequest();origOpen.call(x,'POST',url,true);x.setRequestHeader('Content-Type','application/json');x.send(JSON.stringify(body));}}catch(_e){{}}
  }}
}}
function refreshMerged(){{
  try{{
    var x=new XMLHttpRequest();
    origOpen.call(x,'GET','/api/merged-weather',true);
    x.onreadystatechange=function(){{
      if(x.readyState===4&&x.status===200){{
        try{{MERGED=JSON.parse(x.responseText);window.__nativeWeather=MERGED;window.__nativeWeatherAt=Date.now();}}catch(_e){{}}
      }}
    }};
    x.send();
  }}catch(e){{}}
}}
setInterval(refreshMerged,30000);
window.Android={{
  getAppVersion:function(){{return APP_VER;}},
  isMusicApiEnabled:function(){{return true;}},
  isNightModeActive:function(){{return NIGHT;}},
  getMergedWeather:function(){{return JSON.stringify(MERGED);}},
  onWeatherCycleComplete:function(){{try{{parent.postMessage({{type:'weatherCycleComplete'}},'*');}}catch(e){{}}}},
  speak:function(text){{if(text)postJson('/api/speak',{{text:String(text),trigger:'weather_cycle'}});}},
  setTtsEnabled:function(enabled){{SETTINGS.voice_muted=enabled?'false':'true';postJson('/api/settings/set',{{voice_muted:SETTINGS.voice_muted}});}},
  requestLocation:function(){{}},
  saveLocation:function(lat,lon){{LAT=Number(lat);LON=Number(lon);SETTINGS.lat=String(LAT);SETTINGS.lon=String(LON);postJson('/api/location/set',{{lat:LAT,lon:LON}});}},
  clearSavedLocation:function(){{}},
  setLocationMode:function(mode,ipGeo){{SETTINGS.location_mode=String(mode||'auto');SETTINGS.ipgeo_enabled=ipGeo?'1':'0';postJson('/api/settings/set',{{location_mode:SETTINGS.location_mode,ipgeo_enabled:SETTINGS.ipgeo_enabled}});}},
  redetectLocation:function(){{}},
  requestReload:function(){{window.location.reload();}},
  getWindyWebcamsKey:function(){{return KEYS.windyWebcams||'';}},
  getWindyPointKey:function(){{return KEYS.windyPoint||'';}},
  getWindyMapKey:function(){{return KEYS.windyMap||'';}},
  getGoogleApiKey:function(){{return KEYS.google||'';}},
  getMapAssetMode:function(){{return SETTINGS.map_asset_mode||'bundled';}},
  cacheRemoteAsset:function(url){{return rewriteUrl(url);}},
  cacheRemoteAssetFresh:function(url){{return rewriteUrl(url);}},
  saveSettings:function(qs){{if(qs)postJson('/api/settings/set',{{last_query:String(qs)}});}},
  setSystemVolume:function(pct){{SETTINGS.system_volume=String(pct);postJson('/api/volume',{{volume:Number(pct)}});}},
  getSystemVolume:function(){{return parseInt(SETTINGS.system_volume||'85',10)||85;}},
  setScreenBrightness:function(v){{SETTINGS.brightness=String(v);postJson('/api/brightness',{{brightness:Number(v)}});}},
  getScreenBrightness:function(){{return parseInt(SETTINGS.brightness||'180',10)||180;}},
  saveCustomSetting:function(k,v){{var key=String(k);var val=String(v);SETTINGS[key]=val;var body={{}};body[key]=val;postJson('/api/settings/set',body);}},
  getCustomSetting:function(k,def){{var key=String(k);if(Object.prototype.hasOwnProperty.call(SETTINGS,key)&&SETTINGS[key]!==null&&SETTINGS[key]!==undefined&&SETTINGS[key]!=='')return String(SETTINGS[key]);return def===undefined?'':String(def);}},
  exitApp:function(){{}},
  showNativeSettings:function(){{try{{parent.postMessage({{type:'openControl'}},'*');}}catch(e){{}}}},
  showScreen:function(){{}},
  showClockSettings:function(){{try{{parent.postMessage({{type:'openControl'}},'*');}}catch(e){{}}}},
  setAlarm:function(){{}},
  getMusicApiCatalog:function(){{return '[]';}},
  getMusicApiStreamUrl:function(){{return '';}},
  registerMusicApi:function(){{}}
}};
window._ot8OnCycleComplete=function(){{
  if(window.Android&&window.Android.onWeatherCycleComplete){{
    window.Android.onWeatherCycleComplete();
  }}
}};
window._ot8CycleActive=(SETTINGS.photos_enabled!=='false');
window.addEventListener('message',function(ev){{
  var m=ev&&ev.data;
  if(!m||typeof m!=='object')return;
  if(m.type==='ot8StartCycle'){{
    window._ot8OnCycleComplete=function(){{
      if(window.Android&&window.Android.onWeatherCycleComplete){{
        window.Android.onWeatherCycleComplete();
      }}
    }};
    window._ot8CycleActive=(SETTINGS.photos_enabled!=='false');
    if(window._ot8ResetVoiceCycle)window._ot8ResetVoiceCycle();
    if(window.resetDisplayCycle)window.resetDisplayCycle();
    if(window.musicSetEnabled)window.musicSetEnabled(SETTINGS.music_enabled!=='0'&&!NIGHT);
  }}else if(m.type==='ot8PauseCycle'){{
    window._ot8CycleActive=false;
    if(window._ot8PauseVoiceCycle)window._ot8PauseVoiceCycle();
    if(window.musicSetEnabled)window.musicSetEnabled(false);
  }}else if(m.type==='ot8MusicDuck'){{
    if(window.musicDuck)window.musicDuck();
  }}else if(m.type==='ot8MusicUnduck'){{
    if(window.musicUnduck)window.musicUnduck();
  }}
}});
}})();"#
    );
    (
        [
            (header::CONTENT_TYPE, "application/javascript; charset=utf-8"),
            (header::CACHE_CONTROL, "no-store"),
        ],
        js,
    )
        .into_response()
}

fn mime_for(path: &str) -> &'static str {
    let lower = path.to_ascii_lowercase();
    if lower.ends_with(".html") || lower.ends_with(".htm") {
        "text/html; charset=utf-8"
    } else if lower.ends_with(".css") {
        "text/css"
    } else if lower.ends_with(".js") || lower.ends_with(".mjs") {
        "application/javascript"
    } else if lower.ends_with(".json") {
        "application/json"
    } else if lower.ends_with(".png") {
        "image/png"
    } else if lower.ends_with(".jpg") || lower.ends_with(".jpeg") {
        "image/jpeg"
    } else if lower.ends_with(".gif") {
        "image/gif"
    } else if lower.ends_with(".webp") {
        "image/webp"
    } else if lower.ends_with(".svg") {
        "image/svg+xml"
    } else if lower.ends_with(".woff2") {
        "font/woff2"
    } else if lower.ends_with(".woff") {
        "font/woff"
    } else if lower.ends_with(".ttf") {
        "font/ttf"
    } else if lower.ends_with(".mp3") {
        "audio/mpeg"
    } else if lower.ends_with(".wav") {
        "audio/wav"
    } else {
        "application/octet-stream"
    }
}
