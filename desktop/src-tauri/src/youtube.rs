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
    log: Mutex<Vec<String>>,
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
        YouTube { http, bodies: Mutex::new(HashMap::new()), next: AtomicU64::new(1), log: Mutex::new(Vec::new()) }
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

    fn note(&self, line: String) {
        let mut log = self.log.lock().unwrap();
        if log.len() > 400 {
            log.drain(..200);
        }
        log.push(line);
    }

    pub fn take_log(&self) -> Vec<String> {
        std::mem::take(&mut *self.log.lock().unwrap())
    }

    /// One piece of the audio, asked for in the given way. Every answer goes to the log.
    async fn piece(&self, url: &str, way: &Way, from: u64, total: Option<u64>) -> Result<(Vec<u8>, Option<u64>), String> {
        let to = match (way.chunk, total) {
            (Some(c), Some(t)) => Some((from + c - 1).min(t - 1)),
            (Some(c), None) => Some(from + c - 1),
            (None, _) => None,
        };
        let range = match to {
            Some(to) => format!("{from}-{to}"),
            None => format!("{from}-"),
        };
        let mut call = if way.in_address {
            self.http.get(format!("{url}&range={range}"))
        } else {
            self.http.get(url).header("Range", format!("bytes={range}"))
        };
        if let Some(agent) = &way.agent {
            call = call.header("User-Agent", agent);
        }
        let started = std::time::Instant::now();
        let res = call
            .timeout(Duration::from_secs(if to.is_some() { 30 } else { 180 }))
            .send()
            .await
            .map_err(|e| {
                self.note(format!("rust: {} range {range}: network error {e}", way.name));
                format!("network error: {e}")
            })?;
        let status = res.status().as_u16();
        let content_range = res.headers().get("content-range").and_then(|v| v.to_str().ok()).map(|v| v.to_string());
        let length = res.headers().get("content-length").and_then(|v| v.to_str().ok()).and_then(|v| v.parse::<u64>().ok());
        let bytes = res.bytes().await.map_err(|e| format!("network error: {e}"))?.to_vec();
        self.note(format!(
            "rust: {} range {range}: HTTP {status}, {} bytes in {} ms, content-range {}",
            way.name,
            bytes.len(),
            started.elapsed().as_millis(),
            content_range.as_deref().unwrap_or("none")
        ));
        if status != 206 && status != 200 {
            let text = String::from_utf8_lossy(&bytes[..bytes.len().min(160)]).replace('\n', " ");
            if !text.trim().is_empty() {
                self.note(format!("rust: answer body: {text}"));
            }
            return Err(format!("{status} at byte {from}"));
        }
        let total = content_range.as_deref().and_then(|v| v.rsplit('/').next()).and_then(|v| v.parse::<u64>().ok());
        let total = match (status, way.in_address) {
            (200, false) => Some(from + bytes.len() as u64),
            (200, true) => total.or(if to.is_none() { length.map(|l| from + l) } else { None }),
            _ => total,
        };
        Ok((bytes, total))
    }

    /// Downloads the audio and plays it. YouTube refuses some ways of asking, so a few are tried for the first piece
    /// (with and without the client's user agent, big and small pieces, the range in the address) and the first that
    /// works is used for the rest.
    pub async fn play(&self, audio: &Audio, id: &str, url: &str, seconds: f64, agent: Option<String>, size: Option<u64>) -> Result<(), String> {
        if !allowed(url) {
            return Err("address not allowed".into());
        }
        let ticket = audio.begin();
        let ways = [
            Way { name: "pieces 1.5 MB", chunk: Some(CHUNK), in_address: false, agent: None },
            Way { name: "pieces 1.5 MB + agent", chunk: Some(CHUNK), in_address: false, agent: agent.clone() },
            Way { name: "pieces 256 KB + agent", chunk: Some(262_144), in_address: false, agent: agent.clone() },
            Way { name: "address range 1 MB + agent", chunk: Some(1_000_000), in_address: true, agent: agent.clone() },
            Way { name: "whole + agent", chunk: None, in_address: false, agent: agent.clone() },
        ];
        let mut found = None;
        let mut last = String::from("no way tried");
        for way in ways {
            if !audio.is_current(ticket) {
                return Ok(());
            }
            match self.piece(url, &way, 0, size).await {
                Ok((data, total)) => {
                    found = Some((way, data, total));
                    break;
                }
                Err(e) => last = e,
            }
        }
        let Some((way, mut data, total)) = found else { return Err(last) };
        let total = total.or(size).unwrap_or(data.len() as u64);
        self.note(format!("rust: using \"{}\", {} of {total} bytes so far", way.name, data.len()));
        if total > MAX_BYTES {
            return Err("This one is too long to play yet".into());
        }
        while (data.len() as u64) < total {
            if !audio.is_current(ticket) {
                return Ok(());
            }
            let from = data.len() as u64;
            let (more, _) = self.piece(url, &way, from, Some(total)).await?;
            if more.is_empty() {
                return Err("The download stopped early".into());
            }
            data.extend_from_slice(&more);
        }
        let result = audio.play_bytes(ticket, format!("yt:{id}"), data, seconds);
        self.note(format!("rust: player: {}", match &result { Ok(()) => "started".to_string(), Err(e) => e.clone() }));
        result
    }
}

struct Way {
    name: &'static str,
    chunk: Option<u64>,
    in_address: bool,
    agent: Option<String>,
}
