use crate::audio::Audio;
use serde::{Deserialize, Serialize};
use std::collections::HashMap;
use std::sync::atomic::{AtomicU64, Ordering};
use std::sync::Mutex;
use std::time::Duration;

const CHUNK: u64 = 1_500_000;
const MAX_BYTES: u64 = 300_000_000;

pub struct YouTube {
    http: reqwest::Client,
    bodies: Mutex<HashMap<u64, Vec<u8>>>,
    next: AtomicU64,
}

#[derive(Deserialize)]
pub struct FetchRequest {
    pub url: String,
    pub method: String,
    pub headers: Vec<(String, String)>,
    pub text: Option<String>,
    pub bytes: Option<Vec<u8>>,
}

#[derive(Serialize)]
pub struct FetchAnswer {
    pub status: u16,
    pub url: String,
    pub headers: Vec<(String, String)>,
    pub body: u64,
}

fn allowed(url: &str) -> bool {
    let Ok(parsed) = reqwest::Url::parse(url) else { return false };
    if parsed.scheme() != "https" {
        return false;
    }
    let host = parsed.host_str().unwrap_or("");
    ["youtube.com", "googlevideo.com", "youtubei.googleapis.com"].iter().any(|ok| host == *ok || host.ends_with(&format!(".{ok}")))
}

impl YouTube {
    pub fn new() -> Self {
        let http = reqwest::Client::builder().timeout(Duration::from_secs(30)).build().expect("http client");
        YouTube { http, bodies: Mutex::new(HashMap::new()), next: AtomicU64::new(1) }
    }

    pub async fn fetch(&self, req: FetchRequest) -> Result<FetchAnswer, String> {
        if !allowed(&req.url) {
            return Err("address not allowed".into());
        }
        let method = reqwest::Method::from_bytes(req.method.to_uppercase().as_bytes()).map_err(|e| e.to_string())?;
        let mut call = self.http.request(method, &req.url);
        for (name, value) in &req.headers {
            let lower = name.to_lowercase();
            if matches!(lower.as_str(), "accept-encoding" | "content-length" | "host" | "connection" | "cookie") {
                continue;
            }
            call = call.header(name, value);
        }
        if let Some(text) = req.text {
            call = call.body(text);
        } else if let Some(bytes) = req.bytes {
            call = call.body(bytes);
        }
        let res = call.send().await.map_err(|e| format!("network error: {e}"))?;
        let status = res.status().as_u16();
        let url = res.url().to_string();
        let headers = res
            .headers()
            .iter()
            .filter(|(k, _)| !matches!(k.as_str(), "content-encoding" | "content-length" | "transfer-encoding" | "set-cookie"))
            .filter_map(|(k, v)| v.to_str().ok().map(|v| (k.to_string(), v.to_string())))
            .collect();
        let bytes = res.bytes().await.map_err(|e| format!("network error: {e}"))?.to_vec();
        let id = self.next.fetch_add(1, Ordering::Relaxed);
        let mut bodies = self.bodies.lock().unwrap();
        if bodies.len() > 32 {
            bodies.clear();
        }
        bodies.insert(id, bytes);
        Ok(FetchAnswer { status, url, headers, body: id })
    }

    pub fn take_body(&self, id: u64) -> Vec<u8> {
        self.bodies.lock().unwrap().remove(&id).unwrap_or_default()
    }

    /// One piece of the audio; `to` None asks for everything from `from` on.
    async fn range(&self, url: &str, from: u64, to: Option<u64>) -> Result<(Vec<u8>, Option<u64>), String> {
        let range = match to {
            Some(to) => format!("bytes={from}-{to}"),
            None => format!("bytes={from}-"),
        };
        let res = self
            .http
            .get(url)
            .header("Range", range)
            .timeout(Duration::from_secs(if to.is_some() { 30 } else { 180 }))
            .send()
            .await
            .map_err(|e| format!("network error: {e}"))?;
        let status = res.status().as_u16();
        if status != 206 && status != 200 {
            return Err(format!("{status} at byte {from}"));
        }
        let total = res
            .headers()
            .get("content-range")
            .and_then(|v| v.to_str().ok())
            .and_then(|v| v.rsplit('/').next())
            .and_then(|v| v.parse::<u64>().ok());
        let bytes = res.bytes().await.map_err(|e| format!("network error: {e}"))?.to_vec();
        let total = if status == 200 { Some(bytes.len() as u64) } else { total };
        Ok((bytes, total))
    }

    /// Downloads the audio in small ranges (whole-file requests are slowed down by YouTube) and plays it.
    pub async fn play(&self, audio: &Audio, id: &str, url: &str, seconds: f64) -> Result<(), String> {
        if !allowed(url) {
            return Err("address not allowed".into());
        }
        let ticket = audio.begin();
        let (mut data, total) = match self.range(url, 0, Some(CHUNK - 1)).await {
            Ok(v) => v,
            Err(_) => self.range(url, 0, None).await?,
        };
        let total = total.unwrap_or(data.len() as u64);
        if total > MAX_BYTES {
            return Err("This one is too long to play yet".into());
        }
        while (data.len() as u64) < total {
            if !audio.is_current(ticket) {
                return Ok(());
            }
            let from = data.len() as u64;
            let (more, _) = match self.range(url, from, Some((from + CHUNK - 1).min(total - 1))).await {
                Ok(v) => v,
                Err(_) => self.range(url, from, None).await?,
            };
            if more.is_empty() {
                return Err("The download stopped early".into());
            }
            data.extend_from_slice(&more);
        }
        audio.play_bytes(ticket, format!("yt:{id}"), data, seconds)
    }
}
