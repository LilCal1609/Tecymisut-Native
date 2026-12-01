use serde::Serialize;
use serde_json::{json, Value};
use std::collections::HashSet;
use std::sync::{Mutex, OnceLock};
use std::time::Duration;
use tokio::io::{AsyncReadExt, AsyncWriteExt};
use tokio::net::TcpListener;
use tokio::sync::oneshot;

static OAUTH_CANCEL: OnceLock<Mutex<Option<oneshot::Sender<()>>>> = OnceLock::new();

#[derive(Serialize, Clone)]
#[serde(rename_all = "camelCase")]
struct TrackDto {
    id: String,
    title: String,
    artist: String,
    duration_sec: i32,
    thumb_url: Option<String>,
    source: &'static str,
}

#[tauri::command]
async fn yt_search(query: String) -> Result<Vec<TrackDto>, String> {
    let client = reqwest::Client::builder()
        .timeout(Duration::from_secs(12))
        .build()
        .map_err(|e| e.to_string())?;

    let body = json!({
        "context": {
            "client": {
                "clientName": "WEB_REMIX",
                "clientVersion": "1.20250210.01.00",
                "hl": "vi",
                "gl": "VN"
            }
        },
        "query": query,
        "params": "EgWKAQIIAWoMEAMQBBAJEAoQBRAV"
    });

    let resp = client
        .post("https://music.youtube.com/youtubei/v1/search?prettyPrint=false")
        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
        .header("Origin", "https://music.youtube.com")
        .json(&body)
        .send()
        .await
        .map_err(|e| e.to_string())?;

    let root: Value = resp.json().await.map_err(|e| e.to_string())?;
    let mut out = Vec::new();
    let mut seen = HashSet::new();
    collect_tracks(&root, &mut out, &mut seen);
    Ok(out)
}

#[tauri::command]
async fn yt_suggest(query: String) -> Result<Vec<String>, String> {
    let q = query.trim();
    if q.is_empty() {
        return Ok(Vec::new());
    }
    let client = reqwest::Client::builder()
        .timeout(Duration::from_secs(6))
        .build()
        .map_err(|e| e.to_string())?;

    let body = json!({
        "context": {
            "client": {
                "clientName": "WEB_REMIX",
                "clientVersion": "1.20250210.01.00",
                "hl": "vi",
                "gl": "VN"
            }
        },
        "input": q
    });

    if let Ok(resp) = client
        .post("https://music.youtube.com/youtubei/v1/music/get_search_suggestions?prettyPrint=false")
        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
        .header("Origin", "https://music.youtube.com")
        .json(&body)
        .send()
        .await
    {
        if let Ok(root) = resp.json::<Value>().await {
            let mut out = Vec::new();
            let mut seen = HashSet::new();
            collect_suggestions(&root, &mut out, &mut seen);
            if !out.is_empty() {
                out.truncate(8);
                return Ok(out);
            }
        }
    }

    // Fallback Google Suggest (client=firefox) nếu InnerTube chưa trả về gợi ý
    let mut url = reqwest::Url::parse("https://suggestqueries.google.com/complete/search")
        .map_err(|e| e.to_string())?;
    url.query_pairs_mut()
        .append_pair("client", "firefox")
        .append_pair("ds", "yt")
        .append_pair("hl", "vi")
        .append_pair("gl", "VN")
        .append_pair("q", q);
    if let Ok(resp) = client.get(url).send().await {
        if let Ok(arr) = resp.json::<Value>().await {
            let list: Vec<String> = arr
                .get(1)
                .and_then(|v| v.as_array())
                .map(|items| {
                    items
                        .iter()
                        .filter_map(|x| x.as_str().map(|s| s.trim().to_string()))
                        .filter(|s| !s.is_empty())
                        .take(8)
                        .collect()
                })
                .unwrap_or_default();
            return Ok(list);
        }
    }
    Ok(Vec::new())
}

fn collect_suggestions(node: &Value, out: &mut Vec<String>, seen: &mut HashSet<String>) {
    match node {
        Value::Array(arr) => {
            for item in arr {
                collect_suggestions(item, out, seen);
            }
        }
        Value::Object(map) => {
            if let Some(sr) = map.get("searchSuggestionRenderer") {
                let text = sr
                    .pointer("/navigationEndpoint/searchEndpoint/query")
                    .and_then(|v| v.as_str())
                    .map(|s| s.trim().to_string())
                    .filter(|s| !s.is_empty())
                    .or_else(|| {
                        sr.pointer("/suggestion/runs")
                            .and_then(|r| r.as_array())
                            .map(|runs| {
                                runs.iter()
                                    .filter_map(|x| x.get("text").and_then(|t| t.as_str()))
                                    .collect::<String>()
                                    .trim()
                                    .to_string()
                            })
                            .filter(|s| !s.is_empty())
                    });
                if let Some(t) = text {
                    if seen.insert(t.to_lowercase()) {
                        out.push(t);
                    }
                }
            }
            for (_, v) in map {
                collect_suggestions(v, out, seen);
            }
        }
        _ => {}
    }
}

fn collect_tracks(node: &Value, out: &mut Vec<TrackDto>, seen: &mut HashSet<String>) {
    match node {
        Value::Array(arr) => {
            for item in arr {
                collect_tracks(item, out, seen);
            }
        }
        Value::Object(map) => {
            if let Some(item) = map.get("musicResponsiveListItemRenderer") {
                if let Some(t) = parse_responsive_item(item) {
                    if seen.insert(t.id.clone()) {
                        out.push(t);
                    }
                }
            }
            for (_, v) in map {
                collect_tracks(v, out, seen);
            }
        }
        _ => {}
    }
}

fn parse_responsive_item(item: &Value) -> Option<TrackDto> {
    let vid = item
        .pointer("/playlistItemData/videoId")
        .and_then(|v| v.as_str())
        .or_else(|| {
            item.pointer("/overlay/musicItemThumbnailOverlayRenderer/content/musicPlayButtonRenderer/playNavigationEndpoint/watchEndpoint/videoId")
                .and_then(|v| v.as_str())
        })?;
    if vid.len() != 11 {
        return None;
    }

    let cols = item.get("flexColumns")?.as_array()?;
    let title = cols
        .first()
        .and_then(|c| c.pointer("/musicResponsiveListItemFlexColumnRenderer/text/runs"))
        .and_then(|r| r.as_array())
        .map(|runs| {
            runs.iter()
                .filter_map(|x| x.get("text").and_then(|t| t.as_str()))
                .collect::<String>()
        })
        .unwrap_or_default()
        .trim()
        .to_string();
    if title.is_empty() {
        return None;
    }

    let mut artist = String::from("YouTube Music");
    let mut duration_sec = 0;
    if let Some(runs) = cols
        .get(1)
        .and_then(|c| c.pointer("/musicResponsiveListItemFlexColumnRenderer/text/runs"))
        .and_then(|r| r.as_array())
    {
        let mut artists = Vec::new();
        for r in runs {
            let txt = r.get("text").and_then(|t| t.as_str()).unwrap_or("").trim();
            if txt.is_empty() || txt == "•" || txt == "·" || txt == "Bài hát" || txt == "Song" || txt == "Video" {
                continue;
            }
            if let Some(d) = parse_duration(txt) {
                duration_sec = d;
            } else if !txt.contains("lượt") && !txt.contains("views") && !txt.contains("plays") {
                artists.push(txt);
            }
        }
        if !artists.is_empty() {
            artist = artists.into_iter().take(2).collect::<Vec<_>>().join(", ");
        }
    }

    let thumb_url = item
        .pointer("/thumbnail/musicThumbnailRenderer/thumbnail/thumbnails")
        .and_then(|v| v.as_array())
        .and_then(|arr| arr.last())
        .and_then(|t| t.get("url"))
        .and_then(|u| u.as_str())
        .map(|s| s.to_string());

    Some(TrackDto {
        id: vid.to_string(),
        title,
        artist,
        duration_sec,
        thumb_url,
        source: "YOUTUBE",
    })
}

fn parse_duration(s: &str) -> Option<i32> {
    let parts: Vec<&str> = s.split(':').collect();
    if parts.len() == 2 {
        let m: i32 = parts[0].parse().ok()?;
        let sec: i32 = parts[1].parse().ok()?;
        Some(m * 60 + sec)
    } else if parts.len() == 3 {
        let h: i32 = parts[0].parse().ok()?;
        let m: i32 = parts[1].parse().ok()?;
        let sec: i32 = parts[2].parse().ok()?;
        Some(h * 3600 + m * 60 + sec)
    } else {
        None
    }
}

/// Mở trình duyệt đăng nhập Google và lắng nghe 1 lượt callback cục bộ 127.0.0.1:43821 để nhận mã PKCE
#[tauri::command]
async fn start_google_oauth(auth_url: String) -> Result<String, String> {
    // Huỷ phiên lắng nghe cũ (nếu người dùng bấm lại) để giải phóng cổng 43821 ngay lập tức
    let slot = OAUTH_CANCEL.get_or_init(|| Mutex::new(None));
    if let Ok(mut guard) = slot.lock() {
        if let Some(prev) = guard.take() {
            let _ = prev.send(());
        }
    }
    tokio::time::sleep(Duration::from_millis(80)).await;

    let listener = TcpListener::bind("127.0.0.1:43821")
        .await
        .map_err(|e| format!("Không mở được cổng callback cục bộ: {e}"))?;

    let (cancel_tx, mut cancel_rx) = oneshot::channel::<()>();
    if let Ok(mut guard) = slot.lock() {
        *guard = Some(cancel_tx);
    }

    // Dùng rundll32 url.dll,FileProtocolHandler để Windows KHÔNG cắt mất dấu '&' trong URL OAuth
    #[cfg(target_os = "windows")]
    {
        std::process::Command::new("rundll32")
            .args(["url.dll,FileProtocolHandler", &auth_url])
            .spawn()
            .map_err(|e| format!("Không mở được trình duyệt: {e}"))?;
    }

    let accept_res = tokio::select! {
        _ = &mut cancel_rx => {
            return Err("Đã huỷ phiên đăng nhập trước đó".to_string());
        }
        res = tokio::time::timeout(Duration::from_secs(180), listener.accept()) => res,
    };

    if let Ok(mut guard) = slot.lock() {
        *guard = None;
    }

    let (mut socket, _) = accept_res
        .map_err(|_| "Hết thời gian chờ đăng nhập Google".to_string())?
        .map_err(|e| e.to_string())?;

    let mut buf = [0u8; 4096];
    let n = socket.read(&mut buf).await.unwrap_or(0);
    let req_str = String::from_utf8_lossy(&buf[..n]);
    let first_line = req_str.lines().next().unwrap_or("");
    let path = first_line.split_whitespace().nth(1).unwrap_or("");
    let query = path.split('?').nth(1).unwrap_or("");

    let code = query
        .split('&')
        .find_map(|kv| kv.strip_prefix("code=").map(|v| v.to_string()));
    let err_msg = query
        .split('&')
        .find_map(|kv| kv.strip_prefix("error_description=").or_else(|| kv.strip_prefix("error=")).map(|v| v.replace('+', " ")));

    let html = if code.is_some() {
        "<!doctype html><html><meta charset='utf-8'><body style='background:#080b0e;color:#fff;font-family:sans-serif;text-align:center;padding:60px'><h2 style='color:#2ee6a6'>Đăng nhập thành công!</h2><p>Bạn có thể đóng tab này và quay lại ứng dụng Tecymisut.</p></body></html>"
    } else {
        "<!doctype html><html><meta charset='utf-8'><body style='background:#080b0e;color:#fff;font-family:sans-serif;text-align:center;padding:60px'><h2 style='color:#ff7a7a'>Đăng nhập chưa hoàn tất</h2><p>Hãy quay lại Tecymisut và thử lại.</p></body></html>"
    };
    let resp = format!(
        "HTTP/1.1 200 OK\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: {}\r\nConnection: close\r\n\r\n{}",
        html.len(),
        html
    );
    let _ = socket.write_all(resp.as_bytes()).await;

    if let Some(c) = code {
        Ok(c)
    } else if let Some(e) = err_msg {
        Err(format!("Google trả về lỗi: {e}"))
    } else {
        Err("Không nhận được mã xác thực từ Google (hãy kiểm tra Redirect URL http://127.0.0.1:43821/auth-callback trên Supabase)".to_string())
    }
}

#[tauri::command]
fn get_build_number() -> u32 {
    option_env!("GITHUB_RUN_NUMBER")
        .and_then(|s| s.parse::<u32>().ok())
        .unwrap_or(999)
}

#[tauri::command]
fn open_url(url: String) -> Result<(), String> {
    if !url.starts_with("https://") {
        return Err("Chỉ hỗ trợ mở liên kết https://".to_string());
    }
    #[cfg(target_os = "windows")]
    {
        std::process::Command::new("rundll32")
            .args(["url.dll,FileProtocolHandler", &url])
            .spawn()
            .map_err(|e| e.to_string())?;
    }
    Ok(())
}

/// Tải trực tiếp bộ cài Windows (.exe) từ GitHub Releases về thư mục tạm, khởi chạy cài đè và tự đóng app
#[tauri::command]
async fn download_and_install_update(app: tauri::AppHandle, url: String) -> Result<(), String> {
    if !url.starts_with("https://github.com/LilCal1609/Tecymisut-Native/releases/download/")
        || !url.ends_with(".exe")
    {
        return Err("Liên kết cập nhật không hợp lệ".to_string());
    }

    let client = reqwest::Client::builder()
        .timeout(Duration::from_secs(180))
        .build()
        .map_err(|e| format!("Lỗi mạng: {e}"))?;

    let resp = client
        .get(&url)
        .header("User-Agent", "Tecymisut-Desktop")
        .send()
        .await
        .map_err(|e| format!("Không tải được bản cập nhật: {e}"))?;

    if !resp.status().is_success() {
        return Err(format!("Máy chủ trả về lỗi HTTP {}", resp.status()));
    }

    let bytes = resp
        .bytes()
        .await
        .map_err(|e| format!("Lỗi đọc dữ liệu tải về: {e}"))?;

    if bytes.len() < 200_000 {
        return Err("Tệp cài đặt tải về bị thiếu dung lượng, hãy thử lại".to_string());
    }

    let installer_path = std::env::temp_dir().join("Tecymisut-Windows-Setup-Update.exe");
    std::fs::write(&installer_path, &bytes)
        .map_err(|e| format!("Không lưu được tệp cài đặt: {e}"))?;

    #[cfg(target_os = "windows")]
    {
        std::process::Command::new(&installer_path)
            .spawn()
            .map_err(|e| format!("Không mở được trình cài đặt: {e}"))?;
    }

    // Đóng app hiện tại sau 350ms để bộ cài NSIS ghi đè sạch sẽ không bị khoá tệp
    let app_handle = app.clone();
    tokio::spawn(async move {
        tokio::time::sleep(Duration::from_millis(350)).await;
        app_handle.exit(0);
    });

    Ok(())
}

#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    tauri::Builder::default()
        .invoke_handler(tauri::generate_handler![
            yt_search,
            yt_suggest,
            start_google_oauth,
            get_build_number,
            open_url,
            download_and_install_update
        ])
        .run(tauri::generate_context!())
        .expect("Lỗi khởi chạy Tecymisut Desktop");
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn parses_yt_music_suggestions_deduped() {
        let sample = json!({
            "contents": [{
                "searchSuggestionsSectionRenderer": {
                    "contents": [
                        { "searchSuggestionRenderer": { "navigationEndpoint": { "searchEndpoint": { "query": "dangrangto" } } } },
                        { "searchSuggestionRenderer": { "suggestion": { "runs": [{ "text": "dang" }, { "text": "rangto" }] } } },
                        { "searchSuggestionRenderer": { "suggestion": { "runs": [{ "text": "mck" }, { "text": " xa xôi" }] } } }
                    ]
                }
            }]
        });
        let mut out = Vec::new();
        let mut seen = HashSet::new();
        collect_suggestions(&sample, &mut out, &mut seen);
        assert_eq!(out, vec!["dangrangto", "mck xa xôi"]);
    }
}
