use std::sync::RwLock;
use std::time::{Duration, Instant};

use serde::{Deserialize, Serialize};
use serde_json::Value;
use tracing::warn;

const NOAA_SWPC_URL: &str = "https://services.swpc.noaa.gov/products/noaa-planetary-k-index.json";
const FETCH_TTL: Duration = Duration::from_secs(1800);

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct SpaceWeatherData {
    pub kp_index: f64,
    pub storm_level: String,
    pub aurora_likely: bool,
    pub solar_wind_kms: f64,
    pub flare_class: String,
}

impl Default for SpaceWeatherData {
    fn default() -> Self {
        Self {
            kp_index: 2.0,
            storm_level: "G0 (Quiet)".into(),
            aurora_likely: false,
            solar_wind_kms: 350.0,
            flare_class: "Normal".into(),
        }
    }
}

pub fn classify_kp(kp: f64) -> SpaceWeatherData {
    let storm_level = if kp >= 9.0 {
        "G5 (Extreme)"
    } else if kp >= 8.0 {
        "G4 (Severe)"
    } else if kp >= 7.0 {
        "G3 (Strong)"
    } else if kp >= 6.0 {
        "G2 (Moderate)"
    } else if kp >= 5.0 {
        "G1 (Minor)"
    } else if kp >= 4.0 {
        "G0 (Unsettled)"
    } else {
        "G0 (Quiet)"
    };
    let flare_class = if kp >= 9.0 {
        "X-Class"
    } else if kp >= 8.0 {
        "M-Class"
    } else {
        "Normal"
    };
    SpaceWeatherData {
        kp_index: (kp * 10.0).round() / 10.0,
        storm_level: storm_level.to_string(),
        aurora_likely: kp >= 4.5,
        solar_wind_kms: ((kp * 45.0 + 350.0) * 10.0).round() / 10.0,
        flare_class: flare_class.to_string(),
    }
}

pub struct SpaceWeatherCache {
    inner: RwLock<(Option<Instant>, SpaceWeatherData)>,
}

impl Default for SpaceWeatherCache {
    fn default() -> Self {
        Self {
            inner: RwLock::new((None, SpaceWeatherData::default())),
        }
    }
}

impl SpaceWeatherCache {
    pub fn current(&self) -> SpaceWeatherData {
        self.inner
            .read()
            .map(|g| g.1.clone())
            .unwrap_or_default()
    }

    pub async fn fetch(&self, client: &reqwest::Client) -> SpaceWeatherData {
        if let Ok(guard) = self.inner.read() {
            if let Some(ts) = guard.0 {
                if ts.elapsed() < FETCH_TTL {
                    return guard.1.clone();
                }
            }
        }
        match client
            .get(NOAA_SWPC_URL)
            .timeout(Duration::from_secs(10))
            .send()
            .await
        {
            Ok(resp) if resp.status().is_success() => {
                if let Ok(val) = resp.json::<Value>().await {
                    if let Some(kp) = extract_latest_kp(&val) {
                        let data = classify_kp(kp);
                        if let Ok(mut guard) = self.inner.write() {
                            *guard = (Some(Instant::now()), data.clone());
                        }
                        return data;
                    }
                }
            }
            Ok(resp) => warn!("SWPC returned HTTP {}", resp.status()),
            Err(e) => warn!("Failed to fetch NOAA SWPC Kp-index: {e}"),
        }
        self.current()
    }
}

fn extract_latest_kp(val: &Value) -> Option<f64> {
    let arr = val.as_array()?;
    let last = arr.last()?;
    if let Some(kp) = last.get("Kp").and_then(|v| v.as_f64()) {
        return Some(kp);
    }
    if let Some(s) = last.get("Kp").and_then(|v| v.as_str()) {
        return s.parse::<f64>().ok();
    }
    // Older SWPC array-of-arrays format: [time_tag, Kp, ...]
    last.get(1)
        .and_then(|v| v.as_str().and_then(|s| s.parse::<f64>().ok()).or_else(|| v.as_f64()))
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn kp_classification() {
        let q = classify_kp(2.0);
        assert_eq!(q.storm_level, "G0 (Quiet)");
        assert!(!q.aurora_likely);
        let g1 = classify_kp(5.0);
        assert_eq!(g1.storm_level, "G1 (Minor)");
        assert!(g1.aurora_likely);
        let g4 = classify_kp(8.2);
        assert_eq!(g4.flare_class, "M-Class");
        let g5 = classify_kp(9.0);
        assert_eq!(g5.flare_class, "X-Class");
    }
}
