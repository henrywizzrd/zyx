mod account;

use account::{Account, Store};
use serde_json::Value;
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

#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    tauri::Builder::default()
        .setup(|app| {
            let dir = app.path().app_data_dir()?;
            app.manage(Store::new(dir));
            Ok(())
        })
        .invoke_handler(tauri::generate_handler![account, sign_in, sign_out, rpc])
        .run(tauri::generate_context!())
        .expect("error while running ZYX");
}
