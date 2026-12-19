mod account;
mod audio;
mod youtube;

use account::{Account, Store};
use audio::{Audio, Library, Status};
use serde_json::Value;
use youtube::{FetchAnswer, FetchRequest, YouTube};
use tauri::{Manager, State};

#[tauri::command]
fn account(store: State<'_, Store>) -> Option<Account> {
    store.account()
}

#[tauri::command]
async fn sign_in(store: State<'_, Store>, identifier: String, password: String) -> Result<Account, String> {
    store.sign_in(&identifier, &password).await
}

#[tauri::command]
async fn sign_out(store: State<'_, Store>) -> Result<(), String> {
    store.sign_out().await;
    Ok(())
}

#[tauri::command]
async fn rpc(store: State<'_, Store>, name: String, body: Value) -> Result<Value, String> {
    store.rpc(&name, body).await
}

#[tauri::command]
async fn phone_library(store: State<'_, Store>) -> Result<Value, String> {
    store.phone_library().await
}

#[tauri::command]
fn music_library(audio: State<'_, Audio>) -> Library {
    audio.library()
}

#[tauri::command]
async fn music_scan(audio: State<'_, Audio>, folder: String) -> Result<Library, String> {
    audio.scan(&folder)
}

#[tauri::command]
async fn music_cover(audio: State<'_, Audio>, path: String) -> Result<tauri::ipc::Response, String> {
    audio.cover(&path).map(tauri::ipc::Response::new).ok_or_else(|| "no cover".to_string())
}

#[tauri::command]
fn music_play(audio: State<'_, Audio>, path: String) -> Result<(), String> {
    audio.play(&path)
}

#[tauri::command]
fn music_toggle(audio: State<'_, Audio>) -> Result<(), String> {
    audio.toggle()
}

#[tauri::command]
fn music_seek(audio: State<'_, Audio>, seconds: f64) -> Result<(), String> {
    audio.seek(seconds)
}

#[tauri::command]
fn music_volume(audio: State<'_, Audio>, volume: f32) -> Result<(), String> {
    audio.set_volume(volume)
}

#[tauri::command]
fn music_status(audio: State<'_, Audio>) -> Status {
    audio.status()
}

#[tauri::command]
async fn yt_fetch(yt: State<'_, YouTube>, request: FetchRequest) -> Result<FetchAnswer, String> {
    yt.fetch(request).await
}

#[tauri::command]
fn yt_body(yt: State<'_, YouTube>, id: u64) -> tauri::ipc::Response {
    tauri::ipc::Response::new(yt.take_body(id))
}

#[tauri::command]
async fn yt_play(yt: State<'_, YouTube>, audio: State<'_, Audio>, id: String, url: String, seconds: f64, agent: Option<String>, size: Option<u64>) -> Result<(), String> {
    yt.play(&audio, &id, &url, seconds, agent, size).await
}

#[tauri::command]
async fn yt_play_kept(yt: State<'_, YouTube>, audio: State<'_, Audio>, id: String) -> Result<bool, String> {
    yt.play_kept(&audio, &id).await
}

#[tauri::command]
fn yt_log(yt: State<'_, YouTube>) -> Vec<String> {
    yt.take_log()
}

#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    tauri::Builder::default()
        .plugin(tauri_plugin_dialog::init())
        .setup(|app| {
            let dir = app.path().app_data_dir()?;
            app.manage(Store::new(dir.clone()));
            app.manage(Audio::new(dir));
            app.manage(YouTube::new());
            Ok(())
        })
        .invoke_handler(tauri::generate_handler![
            account, sign_in, sign_out, rpc,
            phone_library, music_library, music_scan, music_cover, music_play, music_toggle, music_seek,
            music_volume, music_status, yt_fetch, yt_body, yt_play, yt_play_kept, yt_log
        ])
        .run(tauri::generate_context!())
        .expect("error while running ZYX");
}
