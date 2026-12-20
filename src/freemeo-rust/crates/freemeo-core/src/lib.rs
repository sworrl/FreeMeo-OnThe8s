#![forbid(unsafe_code)]

pub mod celestial;
pub mod clock;
pub mod config;
pub mod host;
pub mod music;
pub mod optics;
pub mod pairing;
pub mod photos;
pub mod plugins;
pub mod space_weather;
pub mod voice;
pub mod weather;

pub const VERSION: &str = "9.6.0-rust";
pub const COMPAT_API_VERSION: &str = "9.5.3";

#[derive(Debug, thiserror::Error)]
pub enum CoreError {
    #[error("io error: {0}")]
    Io(#[from] std::io::Error),
    #[error("json error: {0}")]
    Json(#[from] serde_json::Error),
    #[error("http error: {0}")]
    Http(#[from] reqwest::Error),
    #[error("crypto error: {0}")]
    Crypto(String),
    #[error("not found: {0}")]
    NotFound(String),
    #[error("invalid input: {0}")]
    InvalidInput(String),
}

pub type Result<T> = std::result::Result<T, CoreError>;
