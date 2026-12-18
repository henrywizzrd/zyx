use lofty::prelude::*;
use rodio::{Decoder, DeviceSinkBuilder, Player};
use serde::{Deserialize, Serialize};
use std::fs::File;
use std::path::{Path, PathBuf};
use std::io::Cursor;
use std::sync::atomic::{AtomicU64, Ordering};
use std::sync::{mpsc, Mutex};
use std::time::Duration;

const EXTENSIONS: [&str; 9] = ["mp3", "m4a", "aac", "flac", "wav", "ogg", "aif", "aiff", "alac"];

#[derive(Serialize, Deserialize, Clone)]
pub struct Track {
    pub path: String,
    pub title: String,
    pub artist: String,
    pub album: String,
    pub seconds: f64,
}

#[derive(Serialize, Deserialize, Clone, Default)]
pub struct Library {
    pub folder: Option<String>,
    pub tracks: Vec<Track>,
}

#[derive(Serialize, Clone)]
pub struct Status {
    pub path: Option<String>,
    pub position: f64,
    pub duration: f64,
    pub paused: bool,
    pub ended: bool,
    pub volume: f32,
}

pub struct Audio {
    player: Mutex<Option<Player>>,
    current: Mutex<Option<(String, f64)>>,
    library: Mutex<Library>,
    file: PathBuf,
    ticket: AtomicU64,
}

fn open_player() -> Result<Player, String> {
    let (tx, rx) = mpsc::channel();
    std::thread::Builder::new()
        .name("zyx-audio".into())
        .spawn(move || match DeviceSinkBuilder::open_default_sink() {
            Ok(sink) => {
                let _ = tx.send(Ok(sink.mixer().clone()));
                loop {
                    std::thread::park();
                }
            }
            Err(e) => {
                let _ = tx.send(Err(format!("no sound device: {e}")));
            }
        })
        .map_err(|e| e.to_string())?;
    let mixer = rx.recv().map_err(|e| e.to_string())??;
    Ok(Player::connect_new(&mixer))
}

fn read_track(path: &Path) -> Option<Track> {
    let name = path.file_stem()?.to_string_lossy().to_string();
    let mut track = Track { path: path.to_string_lossy().to_string(), title: name, artist: String::new(), album: String::new(), seconds: 0.0 };
    if let Ok(file) = lofty::read_from_path(path) {
        track.seconds = file.properties().duration().as_secs_f64();
        if let Some(tag) = file.primary_tag().or_else(|| file.first_tag()) {
            if let Some(t) = tag.title() {
                if !t.trim().is_empty() {
                    track.title = t.trim().to_string();
                }
            }
            if let Some(a) = tag.artist() {
                track.artist = a.trim().to_string();
            }
            if let Some(a) = tag.album() {
                track.album = a.trim().to_string();
            }
        }
    }
    Some(track)
}

fn walk(dir: &Path, depth: usize, out: &mut Vec<PathBuf>) {
    if depth > 6 || out.len() > 20000 {
        return;
    }
    let Ok(entries) = std::fs::read_dir(dir) else { return };
    for entry in entries.flatten() {
        let path = entry.path();
        if path.is_dir() {
            walk(&path, depth + 1, out);
        } else if let Some(ext) = path.extension() {
            if EXTENSIONS.contains(&ext.to_string_lossy().to_lowercase().as_str()) {
                out.push(path);
            }
        }
    }
}

impl Audio {
    pub fn new(dir: PathBuf) -> Self {
        let file = dir.join("library.json");
        let library = std::fs::read(&file).ok().and_then(|b| serde_json::from_slice(&b).ok()).unwrap_or_default();
        Audio { player: Mutex::new(None), current: Mutex::new(None), library: Mutex::new(library), file, ticket: AtomicU64::new(0) }
    }

    pub fn library(&self) -> Library {
        self.library.lock().unwrap().clone()
    }

    pub fn scan(&self, folder: &str) -> Result<Library, String> {
        let root = PathBuf::from(folder);
        if !root.is_dir() {
            return Err("That folder can't be opened".into());
        }
        let mut paths = Vec::new();
        walk(&root, 0, &mut paths);
        paths.sort();
        let tracks: Vec<Track> = paths.iter().filter_map(|p| read_track(p)).collect();
        let library = Library { folder: Some(folder.to_string()), tracks };
        if let Some(parent) = self.file.parent() {
            let _ = std::fs::create_dir_all(parent);
        }
        let _ = std::fs::write(&self.file, serde_json::to_vec(&library).unwrap_or_default());
        *self.library.lock().unwrap() = library.clone();
        Ok(library)
    }

    pub fn cover(&self, path: &str) -> Option<Vec<u8>> {
        let file = lofty::read_from_path(path).ok()?;
        let tag = file.primary_tag().or_else(|| file.first_tag())?;
        tag.pictures().first().map(|p| p.data().to_vec())
    }

    fn with_player<T>(&self, f: impl FnOnce(&Player) -> T) -> Result<T, String> {
        let mut guard = self.player.lock().unwrap();
        if guard.is_none() {
            *guard = Some(open_player()?);
        }
        Ok(f(guard.as_ref().unwrap()))
    }

    pub fn play(&self, path: &str) -> Result<(), String> {
        let known = self.library.lock().unwrap().tracks.iter().any(|t| t.path == path);
        if !known {
            return Err("That song is not in your music folder".into());
        }
        self.begin();
        let file = File::open(path).map_err(|e| format!("can't open the file: {e}"))?;
        let decoder = Decoder::try_from(file).map_err(|e| format!("can't read this file: {e}"))?;
        let seconds = rodio::Source::total_duration(&decoder).map(|d| d.as_secs_f64()).unwrap_or(0.0);
        self.with_player(|p| {
            p.clear();
            p.append(decoder);
            p.play();
        })?;
        *self.current.lock().unwrap() = Some((path.to_string(), seconds));
        Ok(())
    }

    /// A new song was asked for: an older download still running must not start playing after it.
    pub fn begin(&self) -> u64 {
        self.ticket.fetch_add(1, Ordering::SeqCst) + 1
    }

    pub fn is_current(&self, ticket: u64) -> bool {
        self.ticket.load(Ordering::SeqCst) == ticket
    }

    pub fn play_bytes(&self, ticket: u64, key: String, bytes: Vec<u8>, seconds_hint: f64) -> Result<(), String> {
        if !self.is_current(ticket) {
            return Ok(());
        }
        let len = bytes.len() as u64;
        let decoder = Decoder::builder()
            .with_data(Cursor::new(bytes))
            .with_byte_len(len)
            .with_seekable(true)
            .with_hint("mp4")
            .build()
            .map_err(|e| format!("can't read this song: {e}"))?;
        // YouTube says how long the song is; the decoder's own figure is wrong for video+audio files
        let seconds = if seconds_hint > 0.0 { seconds_hint } else { rodio::Source::total_duration(&decoder).map(|d| d.as_secs_f64()).unwrap_or(0.0) };
        self.with_player(|p| {
            p.clear();
            p.append(decoder);
            p.play();
        })?;
        *self.current.lock().unwrap() = Some((key, seconds));
        Ok(())
    }

    pub fn toggle(&self) -> Result<(), String> {
        self.with_player(|p| if p.is_paused() { p.play() } else { p.pause() })
    }

    pub fn seek(&self, seconds: f64) -> Result<(), String> {
        self.with_player(|p| p.try_seek(Duration::from_secs_f64(seconds.max(0.0))).map_err(|e| e.to_string()))?
    }

    pub fn set_volume(&self, volume: f32) -> Result<(), String> {
        self.with_player(|p| p.set_volume(volume.clamp(0.0, 1.0) as rodio::Float))
    }

    pub fn status(&self) -> Status {
        let current = self.current.lock().unwrap().clone();
        let guard = self.player.lock().unwrap();
        match (guard.as_ref(), current) {
            (Some(p), Some((path, duration))) => Status {
                path: Some(path),
                position: p.get_pos().as_secs_f64(),
                duration,
                paused: p.is_paused(),
                ended: p.empty(),
                volume: p.volume() as f32,
            },
            (p, _) => Status { path: None, position: 0.0, duration: 0.0, paused: true, ended: true, volume: p.map(|p| p.volume() as f32).unwrap_or(1.0) },
        }
    }
}
