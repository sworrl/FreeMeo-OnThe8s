#![forbid(unsafe_code)]

pub mod api;
pub mod display;
pub mod state;

use std::net::SocketAddr;
use std::sync::Arc;
use tokio::sync::watch;
use tracing::info;

pub use state::{AppState, ServerConfig};

pub async fn run_servers(
    state: Arc<AppState>,
    bind: &str,
    api_port: u16,
    display_port: u16,
    mut shutdown: watch::Receiver<bool>,
) -> std::io::Result<()> {
    state.spawn_background_tasks();

    let api_addr: SocketAddr = format!("{bind}:{api_port}")
        .parse()
        .map_err(|e| std::io::Error::new(std::io::ErrorKind::InvalidInput, e))?;
    let display_addr: SocketAddr = format!("{bind}:{display_port}")
        .parse()
        .map_err(|e| std::io::Error::new(std::io::ErrorKind::InvalidInput, e))?;

    let api_listener = tokio::net::TcpListener::bind(api_addr).await?;
    let display_listener = tokio::net::TcpListener::bind(display_addr).await?;

    info!("FreeMeo API listening on http://{api_addr}");
    info!("FreeMeo Kiosk Display listening on http://{display_addr}");

    let api_router = api::router(state.clone());
    let display_router = display::router(state);

    let mut shutdown_a = shutdown.clone();
    let api_task = tokio::spawn(async move {
        let _ = axum::serve(api_listener, api_router)
            .with_graceful_shutdown(async move {
                let _ = shutdown_a.changed().await;
            })
            .await;
    });

    let display_task = tokio::spawn(async move {
        let _ = axum::serve(display_listener, display_router)
            .with_graceful_shutdown(async move {
                let _ = shutdown.changed().await;
            })
            .await;
    });

    let _ = tokio::join!(api_task, display_task);
    Ok(())
}
