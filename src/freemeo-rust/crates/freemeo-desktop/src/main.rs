#![forbid(unsafe_code)]
#![cfg_attr(not(debug_assertions), windows_subsystem = "windows")]

mod bridge;
mod config;

use std::io::Cursor;
use std::sync::{mpsc, Arc};
use std::time::Duration;

use bridge::{start_bridge, BridgeState};
use config::{config_path, webview_data_dir};
use tao::dpi::LogicalSize;
use tao::event::{Event, WindowEvent};
use tao::event_loop::{ControlFlow, EventLoop};
use tao::window::{Icon, WindowBuilder};
use wry::{WebContext, WebViewBuilder};

const ICON_PNG: &[u8] = include_bytes!("../assets/icon.png");

struct CliArgs {
    host: Option<String>,
    headless_check: bool,
}

fn parse_args() -> CliArgs {
    let mut host = None;
    let mut headless_check = false;
    let mut iter = std::env::args().skip(1);
    while let Some(arg) = iter.next() {
        match arg.as_str() {
            "--host" => {
                if let Some(val) = iter.next() {
                    host = Some(val);
                }
            }
            "--headless-check" => headless_check = true,
            _ => {}
        }
    }
    CliArgs {
        host,
        headless_check,
    }
}

fn load_window_icon() -> Option<Icon> {
    let decoder = png::Decoder::new(Cursor::new(ICON_PNG));
    let mut reader = decoder.read_info().ok()?;
    let mut buf = vec![0u8; reader.output_buffer_size()];
    let info = reader.next_frame(&mut buf).ok()?;
    let rgba = match info.color_type {
        png::ColorType::Rgba => buf[..info.buffer_size()].to_vec(),
        png::ColorType::Rgb => buf[..info.buffer_size()]
            .as_chunks::<3>()
            .0
            .iter()
            .flat_map(|p| [p[0], p[1], p[2], 255])
            .collect(),
        _ => return None,
    };
    Icon::from_rgba(rgba, info.width, info.height).ok()
}

fn spawn_bridge_thread(state: Arc<BridgeState>) -> Result<std::net::SocketAddr, String> {
    let (tx, rx) = mpsc::channel();
    std::thread::Builder::new()
        .name("freemeo-bridge".to_string())
        .spawn(move || {
            let rt = match tokio::runtime::Builder::new_multi_thread()
                .worker_threads(2)
                .max_blocking_threads(4)
                .enable_all()
                .build()
            {
                Ok(r) => r,
                Err(e) => {
                    let _ = tx.send(Err(format!("tokio runtime: {e}")));
                    return;
                }
            };
            rt.block_on(async move {
                match start_bridge(state).await {
                    Ok(addr) => {
                        let _ = tx.send(Ok(addr));
                        std::future::pending::<()>().await;
                    }
                    Err(e) => {
                        let _ = tx.send(Err(e));
                    }
                }
            });
        })
        .map_err(|e| format!("spawn bridge thread: {e}"))?;

    rx.recv_timeout(Duration::from_secs(10))
        .map_err(|e| format!("bridge startup timeout: {e}"))?
}

fn run_headless_check(state: Arc<BridgeState>) -> Result<(), String> {
    let rt = tokio::runtime::Builder::new_current_thread()
        .enable_all()
        .build()
        .map_err(|e| format!("runtime init: {e}"))?;

    rt.block_on(async move {
        let addr = start_bridge(Arc::clone(&state)).await?;
        let base = format!("http://{addr}");
        let client = reqwest::Client::builder()
            .timeout(Duration::from_secs(6))
            .build()
            .map_err(|e| format!("client: {e}"))?;

        let html = client
            .get(format!("{base}/"))
            .send()
            .await
            .map_err(|e| format!("GET /: {e}"))?
            .error_for_status()
            .map_err(|e| format!("GET / status: {e}"))?
            .text()
            .await
            .map_err(|e| format!("GET / body: {e}"))?;
        if !html.contains("FreeMeo: OnThe8s") {
            return Err("bridge index missing expected title".to_string());
        }

        let cfg_text = client
            .get(format!("{base}/bridge/config"))
            .send()
            .await
            .map_err(|e| format!("GET /bridge/config: {e}"))?
            .error_for_status()
            .map_err(|e| format!("GET /bridge/config status: {e}"))?
            .text()
            .await
            .map_err(|e| format!("GET /bridge/config body: {e}"))?;

        let disp_text = client
            .get(format!("{base}/bridge/display-url"))
            .send()
            .await
            .map_err(|e| format!("GET /bridge/display-url: {e}"))?
            .error_for_status()
            .map_err(|e| format!("GET /bridge/display-url status: {e}"))?
            .text()
            .await
            .map_err(|e| format!("GET /bridge/display-url body: {e}"))?;

        let live_status = client
            .get(format!("{base}/bridge/frame/api/status"))
            .send()
            .await
            .ok()
            .map(|r| r.status().as_u16());

        println!(
            "OK bridge={base} html_bytes={} active_host={} display={disp_text} frame_http={live_status:?} cfg={cfg_text}",
            html.len(),
            state.active_host()
        );
        Ok(())
    })
}

fn run_gui(addr: std::net::SocketAddr) -> Result<(), String> {
    let url = format!("http://{addr}/");
    let event_loop = EventLoop::new();
    let window = WindowBuilder::new()
        .with_title("FreeMeo: OnThe8s Desktop")
        .with_inner_size(LogicalSize::new(1400.0, 880.0))
        .with_min_inner_size(LogicalSize::new(1024.0, 640.0))
        .with_window_icon(load_window_icon())
        .with_background_color((8, 14, 28, 255))
        .build(&event_loop)
        .map_err(|e| format!("create window: {e}"))?;

    let wv_dir = webview_data_dir();
    let _ = std::fs::create_dir_all(&wv_dir);
    let mut web_context = WebContext::new(Some(wv_dir));

    let _webview = WebViewBuilder::new_with_web_context(&mut web_context)
        .with_url(&url)
        .with_background_color((8, 14, 28, 255))
        .build(&window)
        .map_err(|e| format!("create webview: {e}"))?;

    event_loop.run(move |event, _, control_flow| {
        *control_flow = ControlFlow::Wait;
        if let Event::WindowEvent {
            event: WindowEvent::CloseRequested,
            ..
        } = event
        {
            *control_flow = ControlFlow::Exit;
        }
    });
}

fn main() {
    tracing_subscriber::fmt()
        .with_env_filter(
            tracing_subscriber::EnvFilter::try_from_default_env()
                .unwrap_or_else(|_| tracing_subscriber::EnvFilter::new("info")),
        )
        .init();

    let args = parse_args();
    let state = match BridgeState::new(config_path(), args.host) {
        Ok(s) => Arc::new(s),
        Err(e) => {
            eprintln!("error: {e}");
            std::process::exit(1);
        }
    };

    if args.headless_check {
        if let Err(e) = run_headless_check(state) {
            eprintln!("error: {e}");
            std::process::exit(1);
        }
        return;
    }

    let addr = match spawn_bridge_thread(state) {
        Ok(a) => a,
        Err(e) => {
            eprintln!("error: {e}");
            std::process::exit(1);
        }
    };

    if let Err(e) = run_gui(addr) {
        eprintln!("error: {e}");
        std::process::exit(1);
    }
}
