use std::collections::HashMap;
use std::sync::Arc;

use axum::body::Bytes;
use axum::extract::{DefaultBodyLimit, Path, Query, State};
use axum::http::{header, StatusCode};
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
        .route("/voice/*file", get(handle_voice_file))
        .route("/api/photos/status", get(handle_photos_status))
        .route("/api/photos/list", get(handle_photos_list))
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
    let lat = s.settings.get_f64("lat", 39.7033);
    let lon = s.settings.get_f64("lon", -80.0682);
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
                "nohup sh -c 'sleep 1; pm install -r /data/local/tmp/ot8_ota.apk && am start -n com.onthe8s/com.weatherstartv.MainActivity; rm -f /data/local/tmp/ot8_ota.apk' >/data/local/tmp/ot8_ota.log 2>&1 </dev/null &",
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
        "lat": s.settings.get_f64("lat", 39.7033),
        "lon": s.settings.get_f64("lon", -80.0682),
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
    if let Some(m) = body.mode {
        let _ = s.settings.set("location_mode", &m);
    }
    let w = s.weather.refresh_if_needed(&s.http, body.lat, body.lon, true).await;
    Json(json!({ "status": "ok", "lat": body.lat, "lon": body.lon, "city": w.city, "state": w.state }))
}

async fn handle_mode_weather(State(s): State<Arc<AppState>>) -> Json<Value> {
    s.photos.set_mode(DisplayMode::Weather);
    s.voice.set_muted(s.settings.is_truthy("voice_muted"));
    Json(json!({ "status": "ok", "mode": "WEATHER" }))
}

async fn handle_mode_photos(State(s): State<Arc<AppState>>) -> Json<Value> {
    s.photos.set_mode(DisplayMode::Photo);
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
    let outcome = if let Some(ref clips) = b.clips {
        s.voice.speak_clips(clips, &b.text, trigger, &s.settings)
    } else {
        s.voice.speak(&b.text, trigger, &s.settings)
    };
    if outcome.accepted {
        let s2 = s.clone();
        let gen = outcome.generation;
        tokio::spawn(async move {
            tokio::time::sleep(std::time::Duration::from_secs(25)).await;
            s2.voice.finish(gen);
        });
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
    if outcome.accepted {
        let s2 = s.clone();
        let gen = outcome.generation;
        tokio::spawn(async move {
            tokio::time::sleep(std::time::Duration::from_secs(25)).await;
            s2.voice.finish(gen);
        });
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
    s.voice.finish(b.generation);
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

async fn handle_photos_status(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(json!({
        "enabled": s.settings.is_truthy("photos_enabled"),
        "mode": s.photos.mode().as_str(),
        "count": s.photos.count(),
        "current": s.photos.current_photo(),
    }))
}

async fn handle_photos_list(State(s): State<Arc<AppState>>) -> Json<Value> {
    let _ = s.photos.rescan();
    let list = s.photos.list();
    Json(json!({ "photos": list, "count": list.len() }))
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

async fn handle_photos_file(State(s): State<Arc<AppState>>, Query(q): Query<NameQuery>) -> Response {
    let Ok(path) = s.photos.resolve_file(&q.name) else {
        return (StatusCode::NOT_FOUND, "photo not found").into_response();
    };
    match tokio::fs::read(&path).await {
        Ok(bytes) => ([(header::CONTENT_TYPE, mime_for(&q.name))], bytes).into_response(),
        Err(_) => (StatusCode::NOT_FOUND, "read failed").into_response(),
    }
}

async fn handle_photos_delete(
    State(s): State<Arc<AppState>>,
    Query(q): Query<NameQuery>,
) -> Response {
    match s.photos.delete(&q.name) {
        Ok(()) => Json(json!({ "status": "ok", "deleted": q.name })).into_response(),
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

async fn handle_pair_start(State(s): State<Arc<AppState>>) -> Json<Value> {
    let sess = s.pairing.start_pairing();
    Json(json!({
        "status": "ok",
        "frameId": s.pairing.frame_id(),
        "pairingId": sess.pairing_id,
        "code": sess.code,
        "expiresAtMs": sess.expires_at_ms,
    }))
}

async fn handle_pair_active(State(s): State<Arc<AppState>>) -> Json<Value> {
    match s.pairing.active_pairing() {
        Some(sess) => Json(json!({
            "active": true,
            "frameId": s.pairing.frame_id(),
            "pairingId": sess.pairing_id,
            "expiresAtMs": sess.expires_at_ms,
        })),
        None => Json(json!({ "active": false, "frameId": s.pairing.frame_id() })),
    }
}

#[derive(Deserialize)]
struct PairCompleteBody {
    #[serde(rename = "pairingId")]
    pairing_id: String,
    #[serde(rename = "phoneId")]
    phone_id: String,
    #[serde(rename = "phoneName")]
    phone_name: String,
    #[serde(rename = "appCertHash", default)]
    app_cert_hash: String,
    timestamp: i64,
    nonce: String,
    signature: String,
}

async fn handle_pair_complete(
    State(s): State<Arc<AppState>>,
    Json(b): Json<PairCompleteBody>,
) -> Response {
    match s.pairing.complete_pairing(&freemeo_core::pairing::CompletePairingReq {
        pairing_id: &b.pairing_id,
        phone_id: &b.phone_id,
        phone_name: &b.phone_name,
        app_cert_hash: &b.app_cert_hash,
        timestamp_s: b.timestamp,
        nonce: &b.nonce,
        signature: &b.signature,
    }) {
        Ok(true) => Json(json!({ "status": "ok", "paired": true })).into_response(),
        Ok(false) => (StatusCode::UNAUTHORIZED, Json(json!({ "status": "error", "message": "pairing verification failed" }))).into_response(),
        Err(e) => (StatusCode::INTERNAL_SERVER_ERROR, Json(json!({ "status": "error", "message": e.to_string() }))).into_response(),
    }
}

async fn handle_pair_devices(State(s): State<Arc<AppState>>) -> Json<Value> {
    let devices = s.pairing.devices();
    Json(json!({ "devices": devices, "count": devices.len() }))
}

#[derive(Deserialize)]
struct RevokeBody {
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

async fn handle_pair_verify(State(s): State<Arc<AppState>>) -> Json<Value> {
    Json(json!({
        "frameId": s.pairing.frame_id(),
        "pairedCount": s.pairing.devices().iter().filter(|d| !d.revoked).count(),
    }))
}

async fn handle_onthe8s_asset(
    State(s): State<Arc<AppState>>,
    Path(file): Path<String>,
) -> Response {
    let rel = file.trim_start_matches('/');
    if rel.contains("..") {
        return (StatusCode::BAD_REQUEST, "bad path").into_response();
    }
    let rel = if rel.is_empty() { "index.html" } else { rel };
    let path = s.cfg.assets_dir.join("onthe8s").join(rel);
    if !path.is_file() {
        return (StatusCode::NOT_FOUND, "not found").into_response();
    }
    match tokio::fs::read(&path).await {
        Ok(bytes) => ([(header::CONTENT_TYPE, mime_for(rel))], bytes).into_response(),
        Err(_) => (StatusCode::NOT_FOUND, "read error").into_response(),
    }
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
