use serde::{Deserialize, Serialize};
use serde_json::{json, Value};
use std::path::PathBuf;
use std::sync::Mutex;
use std::time::{SystemTime, UNIX_EPOCH};

const BASE: &str = "https://ykekybcmliysyvqfyytx.supabase.co";
const KEY: &str = "sb_publishable_WsvPSq1B93IpX_wMdnXKyA_ZiQ2vkqT";

#[derive(Serialize, Deserialize, Clone)]
struct Session {
    access_token: String,
    refresh_token: String,
    expires_at: u64,
    user_id: String,
    username: Option<String>,
}

#[derive(Serialize, Clone)]
pub struct Account {
    pub user_id: String,
    pub username: Option<String>,
}

#[derive(Deserialize)]
struct Token {
    access_token: String,
    refresh_token: String,
    expires_in: u64,
    user: TokenUser,
}

#[derive(Deserialize)]
struct TokenUser {
    id: String,
}

pub struct Store {
    http: reqwest::Client,
    session: Mutex<Option<Session>>,
    file: PathBuf,
}

fn now() -> u64 {
    SystemTime::now().duration_since(UNIX_EPOCH).map(|d| d.as_secs()).unwrap_or(0)
}

fn account_of(s: &Session) -> Account {
    Account { user_id: s.user_id.clone(), username: s.username.clone() }
}

impl Store {
    pub fn new(dir: PathBuf) -> Self {
        let file = dir.join("session.json");
        let session = std::fs::read(&file).ok().and_then(|b| serde_json::from_slice::<Session>(&b).ok());
        let http = reqwest::Client::builder()
            .user_agent("ZYX-PC")
            .timeout(std::time::Duration::from_secs(20))
            .build()
            .expect("http client");
        Store { http, session: Mutex::new(session), file }
    }

    fn save(&self, s: Option<Session>) {
        match &s {
            Some(v) => {
                if let Some(dir) = self.file.parent() {
                    let _ = std::fs::create_dir_all(dir);
                }
                let _ = std::fs::write(&self.file, serde_json::to_vec(v).unwrap_or_default());
            }
            None => {
                let _ = std::fs::remove_file(&self.file);
            }
        }
        *self.session.lock().unwrap() = s;
    }

    fn current(&self) -> Option<Session> {
        self.session.lock().unwrap().clone()
    }

    pub fn account(&self) -> Option<Account> {
        self.current().as_ref().map(account_of)
    }

    async fn post(&self, path: &str, body: &Value, bearer: Option<&str>) -> Result<(u16, Value), String> {
        let res = self
            .http
            .post(format!("{BASE}/{path}"))
            .header("apikey", KEY)
            .bearer_auth(bearer.unwrap_or(KEY))
            .json(body)
            .send()
            .await
            .map_err(|e| format!("network error: {e}"))?;
        let status = res.status().as_u16();
        let text = res.text().await.map_err(|e| format!("network error: {e}"))?;
        let value = if text.is_empty() { Value::Null } else { serde_json::from_str(&text).unwrap_or(Value::String(text)) };
        Ok((status, value))
    }

    fn from_token(t: Token, username: Option<String>) -> Session {
        Session {
            access_token: t.access_token,
            refresh_token: t.refresh_token,
            expires_at: now() + t.expires_in,
            user_id: t.user.id,
            username,
        }
    }

    async fn fresh_token(&self) -> Option<String> {
        let s = self.current()?;
        if s.expires_at > now() + 60 {
            return Some(s.access_token);
        }
        let (status, v) = self
            .post("auth/v1/token?grant_type=refresh_token", &json!({ "refresh_token": s.refresh_token }), None)
            .await
            .ok()?;
        if status >= 400 {
            if status == 400 || status == 401 {
                self.save(None);
            }
            return None;
        }
        let t: Token = serde_json::from_value(v).ok()?;
        let next = Self::from_token(t, s.username);
        let token = next.access_token.clone();
        self.save(Some(next));
        Some(token)
    }

    pub async fn rpc(&self, name: &str, body: Value) -> Result<Value, String> {
        if name.is_empty() || !name.chars().all(|c| c.is_ascii_lowercase() || c == '_') {
            return Err("bad function name".into());
        }
        let token = self.fresh_token().await;
        let (status, v) = self.post(&format!("rest/v1/rpc/{name}"), &body, token.as_deref()).await?;
        if status >= 400 {
            let msg = v.get("message").and_then(|m| m.as_str()).unwrap_or("server error");
            return Err(format!("{name}: {msg} ({status})"));
        }
        Ok(v)
    }

    pub async fn phone_library(&self) -> Result<Value, String> {
        let Some(s) = self.current() else { return Err("Sign in to see your library from the phone".into()) };
        if !s.user_id.chars().all(|c| c.is_ascii_hexdigit() || c == '-') {
            return Err("Sign in again".into());
        }
        let token = self.fresh_token().await.unwrap_or(s.access_token.clone());
        let res = self
            .http
            .get(format!("{BASE}/rest/v1/library_backups?select=data,updated_at&user_id=eq.{}", s.user_id))
            .header("apikey", KEY)
            .bearer_auth(token)
            .send()
            .await
            .map_err(|e| format!("network error: {e}"))?;
        let status = res.status().as_u16();
        let text = res.text().await.map_err(|e| format!("network error: {e}"))?;
        if status >= 500 {
            return Err("The ZYX server isn't answering right now".into());
        }
        if status >= 400 {
            return Err(format!("Couldn't read your library ({status})"));
        }
        let rows: Value = serde_json::from_str(&text).map_err(|_| "Couldn't read the server's answer".to_string())?;
        Ok(rows.get(0).cloned().unwrap_or(Value::Null))
    }

    pub async fn sign_in(&self, identifier: &str, password: &str) -> Result<Account, String> {
        let id = identifier.trim();
        if id.is_empty() || password.is_empty() {
            return Err("Enter your username and password".into());
        }
        let mut email = id.to_lowercase();
        let username = if id.contains('@') { None } else { Some(id.to_lowercase()) };
        if let Some(name) = &username {
            let (status, v) = self.post("rest/v1/rpc/login_email", &json!({ "p_username": name, "p_password": password }), None).await?;
            match (status, v.as_str()) {
                (200, Some(found)) if !found.is_empty() => email = found.to_string(),
                (200, _) => return Err("Wrong username or password".into()),
                (s, _) if s >= 500 => return Err("The ZYX server isn't answering right now. Try again in a few minutes".into()),
                _ => return Err(format!("Couldn't sign in ({status})")),
            }
        }
        let (status, v) = self
            .post("auth/v1/token?grant_type=password", &json!({ "email": email, "password": password }), None)
            .await?;
        if status == 400 {
            return Err("Wrong username or password".into());
        }
        if status >= 500 {
            return Err("The ZYX server isn't answering right now. Try again in a few minutes".into());
        }
        if status >= 400 {
            let msg = v.get("msg").or_else(|| v.get("error_description")).and_then(|m| m.as_str()).unwrap_or("server error");
            return Err(format!("Couldn't sign in: {msg}"));
        }
        let t: Token = serde_json::from_value(v).map_err(|_| "Couldn't read the server's answer".to_string())?;
        let mut s = Self::from_token(t, username);
        if s.username.is_none() {
            if let Ok((200, Value::String(name))) = self.post("rest/v1/rpc/my_username", &json!({}), Some(&s.access_token)).await {
                s.username = Some(name);
            }
        }
        let account = account_of(&s);
        self.save(Some(s));
        Ok(account)
    }

    pub async fn sign_out(&self) {
        if let Some(s) = self.current() {
            let _ = self.post("auth/v1/logout", &json!({}), Some(&s.access_token)).await;
        }
        self.save(None);
    }
}
