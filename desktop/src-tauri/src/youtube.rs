use crate::audio::Audio;
use serde::{Deserialize, Serialize};
use std::collections::HashMap;
use rodio::Decoder;
use std::io::{Read, Seek, SeekFrom};
use std::sync::atomic::{AtomicU64, Ordering};
use std::sync::{Arc, Condvar, Mutex};
use tauri::async_runtime as rt;
use std::time::Duration;

const CHUNK: u64 = 1_500_000;
const MAX_BYTES: u64 = 300_000_000;

pub struct YouTube {
    http: reqwest::Client,
    bodies: Mutex<HashMap<u64, Vec<u8>>>,
    next: AtomicU64,
    log: Arc<Mutex<Vec<String>>>,
    /// The last few songs played, whole, so going back to one starts at once. Memory only, gone when the app closes.
    kept: Arc<Mutex<Vec<(String, f64, Arc<Shared>)>>>,
}

/// A song while it downloads: the player reads from the front as the rest arrives.
pub struct Shared {
    state: Mutex<(Vec<u8>, bool)>,
    total: u64,
    more: Condvar,
}

impl Shared {
    fn push(&self, bytes: &[u8]) {
        self.state.lock().unwrap().0.extend_from_slice(bytes);
        self.more.notify_all();
    }

    fn fail(&self) {
        self.state.lock().unwrap().1 = true;
        self.more.notify_all();
    }

    fn have(&self) -> u64 {
        self.state.lock().unwrap().0.len() as u64
    }
}

pub struct StreamReader {
    shared: Arc<Shared>,
    pos: u64,
}

impl Read for StreamReader {
    fn read(&mut self, out: &mut [u8]) -> std::io::Result<usize> {
        if self.pos >= self.shared.total || out.is_empty() {
            return Ok(0);
        }
        let mut state = self.shared.state.lock().unwrap();
        loop {
            let have = state.0.len() as u64;
            if self.pos < have {
                let from = self.pos as usize;
                let n = out.len().min(state.0.len() - from);
                out[..n].copy_from_slice(&state.0[from..from + n]);
                self.pos += n as u64;
                return Ok(n);
            }
            if state.1 {
                return Err(std::io::Error::new(std::io::ErrorKind::UnexpectedEof, "the download stopped"));
            }
            state = self.shared.more.wait_timeout(state, Duration::from_millis(500)).unwrap().0;
        }
    }
}

impl Seek for StreamReader {
    fn seek(&mut self, to: SeekFrom) -> std::io::Result<u64> {
        let next = match to {
            SeekFrom::Start(n) => n as i64,
            SeekFrom::Current(d) => self.pos as i64 + d,
            SeekFrom::End(d) => self.shared.total as i64 + d,
        };
        if next < 0 {
            return Err(std::io::Error::new(std::io::ErrorKind::InvalidInput, "before the start"));
        }
        self.pos = next as u64;
        Ok(self.pos)
    }
}

/// Hides the picture track of a picture+sound MP4 from the decoder by renaming its `trak` box to `free`, so only the
/// sound is read. The player would otherwise stop at the first picture packet. Returns how many tracks were hidden,
/// or None when the file's index (`moov`) is not whole inside these first bytes.
pub fn hide_picture(data: &mut [u8]) -> Option<usize> {
    fn boxes(data: &[u8], mut at: usize, end: usize) -> Vec<(usize, usize, [u8; 4])> {
        let mut out = Vec::new();
        while at + 8 <= end {
            let mut size = u32::from_be_bytes([data[at], data[at + 1], data[at + 2], data[at + 3]]) as usize;
            let kind = [data[at + 4], data[at + 5], data[at + 6], data[at + 7]];
            let mut head = 8;
            if size == 1 && at + 16 <= end {
                size = u64::from_be_bytes(data[at + 8..at + 16].try_into().unwrap()) as usize;
                head = 16;
            }
            if size < head {
                break;
            }
            out.push((at, size, kind));
            at += size;
        }
        out
    }
    let len = data.len();
    let (moov_at, moov_size, _) = boxes(data, 0, len).into_iter().find(|b| &b.2 == b"moov")?;
    if moov_at + moov_size > len {
        return None;
    }
    let mut hidden = 0;
    for (at, size, kind) in boxes(data, moov_at + 8, moov_at + moov_size) {
        if &kind != b"trak" {
            continue;
        }
        let inside = &data[at..at + size];
        let picture = inside.windows(4).enumerate().any(|(i, w)| w == b"hdlr" && inside.get(i + 12..i + 16) == Some(b"vide"));
        if picture {
            data[at + 4..at + 8].copy_from_slice(b"free");
            hidden += 1;
        }
    }
    Some(hidden)
}

fn note_to(log: &Mutex<Vec<String>>, line: String) {
    let mut log = log.lock().unwrap();
    if log.len() > 400 {
        log.drain(..200);
    }
    log.push(line);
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
        YouTube { http, bodies: Mutex::new(HashMap::new()), next: AtomicU64::new(1), log: Arc::new(Mutex::new(Vec::new())), kept: Arc::new(Mutex::new(Vec::new())) }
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
        note_to(&self.log, line);
    }

    pub fn take_log(&self) -> Vec<String> {
        std::mem::take(&mut *self.log.lock().unwrap())
    }

    async fn start(&self, audio: &Audio, ticket: u64, id: &str, shared: Arc<Shared>, seconds: f64) -> Result<(), String> {
        let total = shared.total;
        let reader = StreamReader { shared, pos: 0 };
        // reading the file's header can wait for bytes still on their way, so it runs off the async threads
        let decoder = rt::spawn_blocking(move || {
            Decoder::builder().with_data(reader).with_byte_len(total).with_seekable(true).with_hint("mp4").build()
        })
        .await
        .map_err(|e| e.to_string())?
        .map_err(|e| format!("can't read this song: {e}"))?;
        let result = audio.play_decoder(ticket, format!("yt:{id}"), decoder, seconds);
        self.note(format!("rust: player: {}", match &result { Ok(()) => "started".to_string(), Err(e) => e.clone() }));
        result
    }

    /// A song played a moment ago starts again from memory, with no request to YouTube.
    pub async fn play_kept(&self, audio: &Audio, id: &str) -> Result<bool, String> {
        let hit = self.kept.lock().unwrap().iter().find(|k| k.0 == id).map(|k| (k.1, k.2.clone()));
        let Some((seconds, shared)) = hit else { return Ok(false) };
        let ticket = audio.begin();
        self.note(format!("rust: {id} played from memory ({} bytes)", shared.total));
        self.start(audio, ticket, id, shared, seconds).await?;
        Ok(true)
    }

    /// Plays a song while it downloads: the first piece is fetched (trying a few ways of asking, as YouTube refuses
    /// some), playback starts from it, and the rest arrives in the background.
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
            match piece(&self.http, &self.log, url, &way, 0, size).await {
                Ok((data, total)) => {
                    found = Some((way, data, total));
                    break;
                }
                Err(e) => last = e,
            }
        }
        let Some((way, data, total)) = found else { return Err(last) };
        let total = total.or(size).unwrap_or(data.len() as u64);
        if total > MAX_BYTES {
            return Err("This one is too long to play yet".into());
        }
        // An audio-only link stops after its first megabyte: better to know before the song starts than to go silent
        if total > 1_048_576 && (data.len() as u64) <= 1_048_576 {
            let probe = Way { name: way.name, chunk: Some(2), in_address: way.in_address, agent: way.agent.clone() };
            piece(&self.http, &self.log, url, &probe, 1_048_576, Some(total)).await?;
        }
        let mut first = Vec::with_capacity(total as usize);
        first.extend_from_slice(&data);
        match hide_picture(&mut first) {
            Some(n) => self.note(format!("rust: picture tracks hidden: {n}")),
            None => self.note("rust: the file's index is not in the first piece, picture track left as it is".to_string()),
        }
        let shared = Arc::new(Shared { state: Mutex::new((first, false)), total, more: Condvar::new() });

        let (http, log, kept, current) = (self.http.clone(), self.log.clone(), self.kept.clone(), audio.ticket_handle());
        let (rest, url, key) = (shared.clone(), url.to_string(), id.to_string());
        let began = std::time::Instant::now();
        rt::spawn(async move {
            loop {
                let from = rest.have();
                if from >= rest.total {
                    note_to(&log, format!("rust: {key} fully downloaded, {} bytes in {} ms", rest.total, began.elapsed().as_millis()));
                    let mut kept = kept.lock().unwrap();
                    kept.retain(|k| k.0 != key);
                    kept.push((key.clone(), seconds, rest.clone()));
                    if kept.len() > 3 {
                        kept.remove(0);
                    }
                    return;
                }
                if current.load(Ordering::SeqCst) != ticket {
                    note_to(&log, format!("rust: {key} download stopped at {from} bytes: another song was asked for"));
                    rest.fail();
                    return;
                }
                match piece(&http, &log, &url, &way, from, Some(rest.total)).await {
                    Ok((more, _)) if !more.is_empty() => rest.push(&more),
                    Ok(_) => {
                        note_to(&log, format!("rust: {key} download stopped early at {from} bytes"));
                        rest.fail();
                        return;
                    }
                    Err(e) => {
                        note_to(&log, format!("rust: {key} download failed: {e}"));
                        rest.fail();
                        return;
                    }
                }
            }
        });

        self.start(audio, ticket, id, shared, seconds).await
    }
}

struct Way {
    name: &'static str,
    chunk: Option<u64>,
    in_address: bool,
    agent: Option<String>,
}

/// One piece of the audio, asked for in the given way. Only refusals and the first piece go to the log.
async fn piece(http: &reqwest::Client, log: &Mutex<Vec<String>>, url: &str, way: &Way, from: u64, total: Option<u64>) -> Result<(Vec<u8>, Option<u64>), String> {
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
        http.get(format!("{url}&range={range}"))
    } else {
        http.get(url).header("Range", format!("bytes={range}"))
    };
    if let Some(agent) = &way.agent {
        call = call.header("User-Agent", agent);
    }
    let started = std::time::Instant::now();
    let res = call.timeout(Duration::from_secs(if to.is_some() { 30 } else { 180 })).send().await.map_err(|e| {
        note_to(log, format!("rust: {} range {range}: network error {e}", way.name));
        format!("network error: {e}")
    })?;
    let status = res.status().as_u16();
    let content_range = res.headers().get("content-range").and_then(|v| v.to_str().ok()).map(|v| v.to_string());
    let length = res.headers().get("content-length").and_then(|v| v.to_str().ok()).and_then(|v| v.parse::<u64>().ok());
    let bytes = res.bytes().await.map_err(|e| format!("network error: {e}"))?.to_vec();
    let ok = status == 206 || status == 200;
    if !ok || from == 0 || from == 1_048_576 {
        note_to(log, format!(
            "rust: {} range {range}: HTTP {status}, {} bytes in {} ms, content-range {}",
            way.name,
            bytes.len(),
            started.elapsed().as_millis(),
            content_range.as_deref().unwrap_or("none")
        ));
    }
    if !ok {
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
