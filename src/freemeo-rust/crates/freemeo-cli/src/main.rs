#![forbid(unsafe_code)]

use std::path::{Path, PathBuf};
use std::time::{Duration, Instant};

use clap::{Parser, Subcommand};
use freemeo_server::{AppState, ServerConfig};
use serde_json::{json, Value};
use tokio::sync::watch;

const DEFAULT_HOST: &str = "http://10.3.70.255:8088";

#[derive(Parser)]
#[command(name = "freemeo", version = freemeo_core::VERSION, about = "FreeMeo: OnThe8s multi-platform daemon and frame controller")]
struct Cli {
    #[arg(long, default_value = DEFAULT_HOST, global = true)]
    host: String,

    #[command(subcommand)]
    cmd: Command,
}

#[derive(Subcommand)]
enum Command {
    /// Run the multi-platform API + Kiosk Display servers locally
    Run {
        #[arg(long, default_value = "0.0.0.0")]
        bind: String,
        #[arg(long, default_value_t = 8088)]
        port: u16,
        #[arg(long, default_value_t = 8089)]
        display_port: u16,
        #[arg(long)]
        assets: Option<PathBuf>,
        #[arg(long, default_value = "./freemeo_data")]
        data: PathBuf,
        #[arg(long, default_value = "./freemeo_photos")]
        photos: PathBuf,
    },
    /// Show live frame status JSON
    Status,
    /// Upload an APK to the frame via /api/system/install and wait for restart
    Ota {
        apk: PathBuf,
        #[arg(long, default_value_t = 180)]
        timeout: u64,
    },
    /// Switch frame display mode (photos | weather)
    Mode { target: String },
    /// Trigger voice announcement on frame
    Speak { text: String },
    /// Stop active voice playback on frame
    VoiceStop,
    /// List installed plugins and Fog-Bank/KVN-AUST status
    Plugins,
    /// Read or update frame settings
    Settings {
        #[command(subcommand)]
        action: SettingsCmd,
    },
    /// Save a live screenshot from the frame
    Screenshot { out: PathBuf },
    /// Upload a photo to the frame
    Upload { file: PathBuf },
}

#[derive(Subcommand)]
enum SettingsCmd {
    Get,
    Set { key: String, value: String },
}

fn main() {
    tracing_subscriber::fmt()
        .with_env_filter(
            tracing_subscriber::EnvFilter::try_from_default_env()
                .unwrap_or_else(|_| tracing_subscriber::EnvFilter::new("info")),
        )
        .init();

    let runtime = match tokio::runtime::Builder::new_multi_thread()
        .worker_threads(2)
        .max_blocking_threads(4)
        .enable_all()
        .build()
    {
        Ok(rt) => rt,
        Err(e) => {
            eprintln!("error: failed to start runtime: {e}");
            std::process::exit(1);
        }
    };

    let cli = Cli::parse();
    if let Err(e) = runtime.block_on(dispatch(cli)) {
        eprintln!("error: {e}");
        std::process::exit(1);
    }
}

async fn dispatch(cli: Cli) -> Result<(), Box<dyn std::error::Error>> {
    let host = cli.host.trim_end_matches('/').to_string();
    let http = reqwest::Client::builder()
        .timeout(Duration::from_secs(180))
        .build()?;

    match cli.cmd {
        Command::Run {
            bind,
            port,
            display_port,
            assets,
            data,
            photos,
        } => {
            let assets_dir = assets.unwrap_or_else(default_assets_dir);
            let cfg = ServerConfig {
                assets_dir,
                data_dir: data,
                photos_dir: photos,
                device_seed: format!("{}-{}", std::env::consts::OS, std::env::consts::ARCH),
                api_port: port,
                display_port,
            };
            let state = AppState::init(cfg)?;
            let (tx, rx) = watch::channel(false);
            tokio::spawn(async move {
                let _ = tokio::signal::ctrl_c().await;
                let _ = tx.send(true);
            });
            freemeo_server::run_servers(state, &bind, port, display_port, rx).await?;
        }
        Command::Status => {
            let v: Value = http
                .get(format!("{host}/api/status"))
                .timeout(Duration::from_secs(10))
                .send()
                .await?
                .json()
                .await?;
            println!("{}", serde_json::to_string_pretty(&v)?);
        }
        Command::Ota { apk, timeout } => {
            let pre_uptime = http
                .get(format!("{host}/api/status"))
                .timeout(Duration::from_secs(5))
                .send()
                .await
                .ok();
            let pre_val = if let Some(r) = pre_uptime {
                r.json::<Value>()
                    .await
                    .ok()
                    .and_then(|v| v.get("appUptimeSec").and_then(|u| u.as_u64()))
            } else {
                None
            };
            let bytes = std::fs::read(&apk)?;
            println!(
                "Uploading {} ({} bytes) to {host}/api/system/install ...",
                apk.display(),
                bytes.len()
            );
            let resp = http
                .post(format!("{host}/api/system/install"))
                .header("Content-Type", "application/vnd.android.package-archive")
                .body(bytes)
                .send()
                .await?;
            let status = resp.status();
            let text = resp.text().await?;
            println!("HTTP {}: {text}", status.as_u16());
            if !status.is_success() {
                return Err(format!("OTA failed: HTTP {status}").into());
            }
            tokio::time::sleep(Duration::from_secs(15)).await;
            let deadline = Instant::now() + Duration::from_secs(timeout);
            let mut saw_drop = false;
            let mut last_uptime = pre_val;
            while Instant::now() < deadline {
                match http
                    .get(format!("{host}/api/status"))
                    .timeout(Duration::from_secs(5))
                    .send()
                    .await
                {
                    Ok(r) if r.status().is_success() => {
                        if let Ok(v) = r.json::<Value>().await {
                            let cur = v.get("appUptimeSec").and_then(|u| u.as_u64());
                            let restarted = saw_drop
                                || match (cur, last_uptime) {
                                    (Some(c), Some(l)) => c < l,
                                    _ => false,
                                }
                                || match (cur, pre_val) {
                                    (Some(c), Some(p)) => c < p,
                                    _ => false,
                                };
                            if restarted {
                                println!("{}", serde_json::to_string_pretty(&v)?);
                                return Ok(());
                            }
                            last_uptime = cur;
                        }
                    }
                    _ => saw_drop = true,
                }
                tokio::time::sleep(Duration::from_secs(5)).await;
            }
            return Err("Timed out waiting for frame restart".into());
        }
        Command::Mode { target } => {
            let t = target.to_ascii_lowercase();
            let path = match t.as_str() {
                "photos" | "photo" => "/api/mode/photos",
                "weather" => "/api/mode/weather",
                _ => return Err("mode must be 'photos' or 'weather'".into()),
            };
            let text = http.post(format!("{host}{path}")).send().await?.text().await?;
            println!("{text}");
        }
        Command::Speak { text } => {
            let body = json!({ "text": text });
            let out = http
                .post(format!("{host}/api/speak"))
                .json(&body)
                .send()
                .await?
                .text()
                .await?;
            println!("{out}");
        }
        Command::VoiceStop => {
            let out = http
                .post(format!("{host}/api/voice/stop"))
                .send()
                .await?
                .text()
                .await?;
            println!("{out}");
        }
        Command::Plugins => {
            let v: Value = http
                .get(format!("{host}/api/plugins"))
                .send()
                .await?
                .json()
                .await?;
            println!("{}", serde_json::to_string_pretty(&v)?);
        }
        Command::Settings { action } => match action {
            SettingsCmd::Get => {
                let v: Value = http
                    .get(format!("{host}/api/settings/get"))
                    .send()
                    .await?
                    .json()
                    .await?;
                println!("{}", serde_json::to_string_pretty(&v)?);
            }
            SettingsCmd::Set { key, value } => {
                let mut map = serde_json::Map::new();
                map.insert(key, Value::String(value));
                let out = http
                    .post(format!("{host}/api/settings/set"))
                    .json(&Value::Object(map))
                    .send()
                    .await?
                    .text()
                    .await?;
                println!("{out}");
            }
        },
        Command::Screenshot { out } => {
            let bytes = http
                .get(format!("{host}/api/screenshot"))
                .timeout(Duration::from_secs(20))
                .send()
                .await?
                .bytes()
                .await?;
            std::fs::write(&out, &bytes)?;
            println!("Saved {} bytes to {}", bytes.len(), out.display());
        }
        Command::Upload { file } => {
            let name = file
                .file_name()
                .and_then(|n| n.to_str())
                .ok_or("invalid filename")?;
            let bytes = std::fs::read(&file)?;
            let out = http
                .post(format!("{host}/api/photos/upload?name={name}"))
                .body(bytes)
                .send()
                .await?
                .text()
                .await?;
            println!("{out}");
        }
    }
    Ok(())
}

fn default_assets_dir() -> PathBuf {
    let candidates = [
        "src/freemeo-frame/assets",
        "../freemeo-frame/assets",
        "../../src/freemeo-frame/assets",
    ];
    for c in candidates {
        let p = Path::new(c);
        if p.is_dir() {
            return p.to_path_buf();
        }
    }
    PathBuf::from("assets")
}
