use serde_json::{json, Value};
use std::io::{Read, Write};
use std::sync::{Mutex, OnceLock};

const OP_HANDSHAKE: u32 = 0;
const OP_FRAME: u32 = 1;

// shortcut: dùng Discord IPC named pipe cục bộ trực tiếp (không cần OAuth/token); người dùng có thể nhập Client ID ứng dụng Discord riêng trong Cài đặt để hiện đúng tên "Tecymisut"
pub const DEFAULT_DISCORD_CLIENT_ID: &str = "1317471981690490931";

struct RpcConn {
    client_id: String,
    #[cfg(windows)]
    pipe: std::fs::File,
}

static RPC_STATE: OnceLock<Mutex<Option<RpcConn>>> = OnceLock::new();

fn state_mutex() -> &'static Mutex<Option<RpcConn>> {
    RPC_STATE.get_or_init(|| Mutex::new(None))
}

/// Đóng gói khung nhị phân Discord IPC: [opcode u32 LE][len u32 LE][utf8 json].
pub fn encode_ipc_frame(opcode: u32, payload: &Value) -> Vec<u8> {
    let body = payload.to_string().into_bytes();
    let mut out = Vec::with_capacity(8 + body.len());
    out.extend_from_slice(&opcode.to_le_bytes());
    out.extend_from_slice(&(body.len() as u32).to_le_bytes());
    out.extend_from_slice(&body);
    out
}

/// Xây dựng payload SET_ACTIVITY kiểu Listening (type = 2) chuẩn Discord Rich Presence.
pub fn build_listening_activity_payload(
    pid: u32,
    title: &str,
    artist: &str,
    thumb_url: Option<&str>,
    is_playing: bool,
    start_epoch_sec: Option<i64>,
    end_epoch_sec: Option<i64>,
    nonce: &str,
) -> Value {
    let safe_title: String = title.trim().chars().take(120).collect();
    let safe_artist: String = artist.trim().chars().take(120).collect();
    if safe_title.is_empty() {
        return json!({
            "cmd": "SET_ACTIVITY",
            "args": { "pid": pid, "activity": Value::Null },
            "nonce": nonce
        });
    }

    let mut activity = json!({
        "type": 2,
        "details": safe_title,
        "state": if safe_artist.is_empty() { "Tecymisut".to_string() } else { safe_artist },
        "assets": {
            "large_text": if is_playing { "Đang phát · Tecymisut" } else { "Tạm dừng · Tecymisut" }
        }
    });

    if let Some(url) = thumb_url.map(str::trim).filter(|u| u.starts_with("http://") || u.starts_with("https://")) {
        activity["assets"]["large_image"] = json!(url);
    }

    if is_playing {
        if let (Some(st), Some(en)) = (start_epoch_sec, end_epoch_sec) {
            if en > st {
                activity["timestamps"] = json!({ "start": st, "end": en });
            }
        }
    }

    json!({
        "cmd": "SET_ACTIVITY",
        "args": {
            "pid": pid,
            "activity": activity
        },
        "nonce": nonce
    })
}

#[cfg(windows)]
fn open_discord_pipe(client_id: &str) -> Result<std::fs::File, String> {
    use std::fs::OpenOptions;
    for idx in 0..10 {
        let path = format!(r"\\.\pipe\discord-ipc-{}", idx);
        if let Ok(mut f) = OpenOptions::new().read(true).write(true).open(&path) {
            let handshake = encode_ipc_frame(
                OP_HANDSHAKE,
                &json!({ "v": 1, "client_id": client_id }),
            );
            if f.write_all(&handshake).is_ok() {
                let mut hdr = [0u8; 8];
                if f.read_exact(&mut hdr).is_ok() {
                    let len = u32::from_le_bytes([hdr[4], hdr[5], hdr[6], hdr[7]]) as usize;
                    if len > 0 && len < 65_536 {
                        let mut sink = vec![0u8; len];
                        let _ = f.read_exact(&mut sink);
                    }
                    return Ok(f);
                }
            }
        }
    }
    Err("Không tìm thấy Discord Desktop đang chạy".to_string())
}

#[cfg(windows)]
fn send_frame(conn: &mut RpcConn, payload: &Value) -> Result<(), String> {
    let frame = encode_ipc_frame(OP_FRAME, payload);
    conn.pipe.write_all(&frame).map_err(|e| e.to_string())?;
    let mut hdr = [0u8; 8];
    if conn.pipe.read_exact(&mut hdr).is_ok() {
        let len = u32::from_le_bytes([hdr[4], hdr[5], hdr[6], hdr[7]]) as usize;
        if len > 0 && len < 65_536 {
            let mut sink = vec![0u8; len];
            let _ = conn.pipe.read_exact(&mut sink);
        }
    }
    Ok(())
}

pub fn update_presence(
    enabled: bool,
    client_id_opt: Option<&str>,
    title: Option<&str>,
    artist: Option<&str>,
    thumb_url: Option<&str>,
    is_playing: bool,
    position_sec: i64,
    duration_sec: i64,
) -> Result<String, String> {
    #[cfg(not(windows))]
    {
        let _ = (enabled, client_id_opt, title, artist, thumb_url, is_playing, position_sec, duration_sec);
        return Ok("unsupported".to_string());
    }

    #[cfg(windows)]
    {
        let mut guard = state_mutex().lock().map_err(|_| "lock error".to_string())?;
        if !enabled {
            if let Some(mut conn) = guard.take() {
                let clear = build_listening_activity_payload(std::process::id(), "", "", None, false, None, None, "clear");
                let _ = send_frame(&mut conn, &clear);
            }
            return Ok("disabled".to_string());
        }

        let cid = client_id_opt
            .map(str::trim)
            .filter(|s| s.len() >= 15 && s.chars().all(|c| c.is_ascii_digit()))
            .unwrap_or(DEFAULT_DISCORD_CLIENT_ID)
            .to_string();

        if guard.as_ref().map(|c| c.client_id.as_str()) != Some(cid.as_str()) {
            *guard = None;
        }
        if guard.is_none() {
            let pipe = open_discord_pipe(&cid)?;
            *guard = Some(RpcConn { client_id: cid, pipe });
        }

        let now_sec = std::time::SystemTime::now()
            .duration_since(std::time::UNIX_EPOCH)
            .map(|d| d.as_secs() as i64)
            .unwrap_or(0);
        let (start_s, end_s) = if is_playing && duration_sec > 5 {
            let safe_pos = position_sec.clamp(0, duration_sec);
            let st = (now_sec - safe_pos).max(0);
            (Some(st), Some(st + duration_sec))
        } else {
            (None, None)
        };

        let nonce = format!("tm-{}", now_sec);
        let payload = build_listening_activity_payload(
            std::process::id(),
            title.unwrap_or(""),
            artist.unwrap_or(""),
            thumb_url,
            is_playing,
            start_s,
            end_s,
            &nonce,
        );

        let send_res = if let Some(conn) = guard.as_mut() {
            send_frame(conn, &payload)
        } else {
            Err("no pipe".to_string())
        };
        if send_res.is_err() {
            *guard = None;
            return Err("Mất kết nối Discord Desktop".to_string());
        }
        Ok("connected".to_string())
    }
}
