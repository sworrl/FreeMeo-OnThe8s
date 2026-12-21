use std::sync::Arc;

use axum::http::header;
use axum::response::{Html, IntoResponse, Response};
use axum::routing::get;
use axum::Router;
use tower_http::cors::{Any, CorsLayer};

use crate::api;
use crate::state::AppState;

pub const DISPLAY_HTML: &str = include_str!("../ui/display.html");
pub const PHOTO_EFFECTS_JS: &str = include_str!("../ui/photo-effects.js");

pub fn router(state: Arc<AppState>) -> Router {
    let cors = CorsLayer::new()
        .allow_origin(Any)
        .allow_methods(Any)
        .allow_headers(Any);

    // Mount the full API + asset routes on the display port as well so
    // the kiosk UI can run self-contained from either :8088 or :8089.
    Router::new()
        .route("/", get(display_index))
        .route("/index.html", get(display_index))
        .merge(api::shared_routes(state))
        .layer(cors)
}

pub async fn display_index() -> Response {
    (
        [(header::CACHE_CONTROL, "no-store")],
        Html(DISPLAY_HTML),
    )
        .into_response()
}

pub async fn photo_effects_js() -> Response {
    (
        [
            (header::CONTENT_TYPE, "application/javascript; charset=utf-8"),
            (header::CACHE_CONTROL, "no-store"),
        ],
        PHOTO_EFFECTS_JS,
    )
        .into_response()
}
