mod desktop_controls;
mod discord_rpc;

use serde::Serialize;
use serde_json::{json, Value};
use std::collections::HashSet;
use std::sync::atomic::Ordering;
use std::sync::{Mutex, OnceLock};
use std::time::{Duration, Instant};
use tokio::io::{AsyncReadExt, AsyncWriteExt};
use tokio::net::TcpListener;
use tokio::sync::oneshot;

static OAUTH_CANCEL: OnceLock<Mutex<Option<oneshot::Sender<()>>>> = OnceLock::new();
static VISITOR_DATA_CACHE: OnceLock<Mutex<Option<(String, Instant)>>> = OnceLock::new();

const CHROME_SEARCH_UA: &str = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36";
const WEB_REMIX_VER: &str = "1.20260401.01.00";
const WEB_CLIENT_VER: &str = "2.20260401.01.00";

fn extract_visitor_data_from_sw_js(raw: &str) -> Option<String> {
    let bytes = raw.as_bytes();
    let mut i = 0;
    while i + 16 < bytes.len() {
        if bytes[i] == b'"' && bytes[i + 1] == b'C' && bytes[i + 2] == b'g' {
            let start = i + 1;
            let mut end = start + 2;
            while end < bytes.len() && bytes[end] != b'"' {
                end += 1;
            }
            if end < bytes.len() && end - start >= 12 {
                let candidate = &raw[start..end];
                if candidate
                    .bytes()
                    .all(|b| b.is_ascii_alphanumeric() || matches!(b, b'_' | b'%' | b'-'))
                {
                    return Some(candidate.to_string());
                }
            }
        }
        i += 1;
    }
    None
}

fn extract_yt_initial_data(html: &str) -> Option<Value> {
    let start_pos = html
        .find("var ytInitialData = ")
        .map(|p| p + "var ytInitialData = ".len())
        .or_else(|| html.find("ytInitialData = ").map(|p| p + "ytInitialData = ".len()))?;
    let tail = &html[start_pos..];
    let brace_offset = tail.find('{')?;
    let slice = &tail[brace_offset..];
    let mut depth = 0i32;
    let mut in_str = false;
    let mut escaped = false;
    for (idx, ch) in slice.char_indices() {
        if in_str {
            if escaped {
                escaped = false;
            } else if ch == '\\' {
                escaped = true;
            } else if ch == '"' {
                in_str = false;
            }
        } else {
            match ch {
                '"' => in_str = true,
                '{' => depth += 1,
                '}' => {
                    depth -= 1;
                    if depth == 0 {
                        return serde_json::from_str::<Value>(&slice[..=idx]).ok();
                    }
                }
                _ => {}
            }
        }
    }
    None
}

async fn get_visitor_data(client: &reqwest::Client, force_refresh: bool) -> Option<String> {
    let cache = VISITOR_DATA_CACHE.get_or_init(|| Mutex::new(None));
    if !force_refresh {
        if let Ok(guard) = cache.lock() {
            if let Some((ref vd, at)) = *guard {
                if at.elapsed() < Duration::from_secs(6 * 3600) {
                    return Some(vd.clone());
                }
            }
        }
    }
    let resp = client
        .get("https://www.youtube.com/sw.js_data")
        .header("User-Agent", CHROME_SEARCH_UA)
        .header("Cookie", "SOCS=CAI")
        .send()
        .await
        .ok()?;
    if !resp.status().is_success() {
        return None;
    }
    let txt = resp.text().await.ok()?;
    let vd = extract_visitor_data_from_sw_js(&txt)?;
    if let Ok(mut guard) = cache.lock() {
        *guard = Some((vd.clone(), Instant::now()));
    }
    Some(vd)
}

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

async fn post_innertube_search_json(
    client: &reqwest::Client,
    url: &str,
    client_name: &str,
    client_ver: &str,
    client_id_hdr: &str,
    origin: &str,
    referer: &str,
    query: &str,
    params: Option<&str>,
) -> Result<Value, String> {
    for attempt in 0..2 {
        let vd = get_visitor_data(client, attempt > 0).await;
        let mut client_obj = json!({
            "clientName": client_name,
            "clientVersion": client_ver,
            "hl": "vi",
            "gl": "VN"
        });
        if let Some(ref v) = vd {
            client_obj["visitorData"] = Value::String(v.clone());
        }
        let mut body = json!({
            "context": { "client": client_obj },
            "query": query
        });
        if let Some(p) = params {
            body["params"] = Value::String(p.to_string());
        }
        let mut req = client
            .post(url)
            .header("User-Agent", CHROME_SEARCH_UA)
            .header("Origin", origin)
            .header("Referer", referer)
            .header("X-YouTube-Client-Name", client_id_hdr)
            .header("X-YouTube-Client-Version", client_ver)
            .header("Cookie", "SOCS=CAI")
            .json(&body);
        if let Some(ref v) = vd {
            req = req.header("X-Goog-Visitor-Id", v);
        }
        let resp = req.send().await.map_err(|e| e.to_string())?;
        let status = resp.status();
        if status.as_u16() == 403 && attempt == 0 {
            continue;
        }
        if !status.is_success() {
            return Err(format!("HTTP {}", status.as_u16()));
        }
        return resp.json::<Value>().await.map_err(|e| e.to_string());
    }
    Err("HTTP 403".to_string())
}

async fn fetch_yt_html_fallback(client: &reqwest::Client, query: &str) -> Result<Vec<TrackDto>, String> {
    let mut url = reqwest::Url::parse("https://www.youtube.com/results").map_err(|e| e.to_string())?;
    url.query_pairs_mut()
        .append_pair("search_query", query)
        .append_pair("hl", "vi")
        .append_pair("gl", "VN");
    let resp = client
        .get(url)
        .header("User-Agent", CHROME_SEARCH_UA)
        .header("Accept-Language", "vi-VN,vi;q=0.9,en;q=0.8")
        .header("Cookie", "CONSENT=YES+cb.20230531-07-p0.en+FX+417; SOCS=CAI")
        .send()
        .await
        .map_err(|e| e.to_string())?;
    if !resp.status().is_success() {
        return Err(format!("HTTP {}", resp.status().as_u16()));
    }
    let html = resp.text().await.map_err(|e| e.to_string())?;
    if let Some(vd) = extract_visitor_data_from_sw_js(&html) {
        let cache = VISITOR_DATA_CACHE.get_or_init(|| Mutex::new(None));
        if let Ok(mut guard) = cache.lock() {
            *guard = Some((vd, Instant::now()));
        }
    }
    let root = extract_yt_initial_data(&html).ok_or_else(|| "Missing ytInitialData".to_string())?;
    let mut out = Vec::new();
    let mut seen = HashSet::new();
    collect_yt_videos(&root, &mut out, &mut seen);
    Ok(out)
}

async fn fetch_yt_music_tracks(client: &reqwest::Client, query: &str) -> Result<Vec<TrackDto>, String> {
    let root = post_innertube_search_json(
        client,
        "https://music.youtube.com/youtubei/v1/search?prettyPrint=false",
        "WEB_REMIX",
        WEB_REMIX_VER,
        "67",
        "https://music.youtube.com",
        "https://music.youtube.com/",
        query,
        Some("EgWKAQIIAWoMEAMQBBAJEAoQBRAV"),
    )
    .await?;
    let mut out = Vec::new();
    let mut seen = HashSet::new();
    collect_tracks(&root, &mut out, &mut seen);
    Ok(out)
}

async fn fetch_yt_video_tracks(client: &reqwest::Client, query: &str) -> Result<Vec<TrackDto>, String> {
    match post_innertube_search_json(
        client,
        "https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
        "WEB",
        WEB_CLIENT_VER,
        "1",
        "https://www.youtube.com",
        "https://www.youtube.com/",
        query,
        None,
    )
    .await
    {
        Ok(root) => {
            let mut out = Vec::new();
            let mut seen = HashSet::new();
            collect_yt_videos(&root, &mut out, &mut seen);
            if !out.is_empty() {
                return Ok(out);
            }
            fetch_yt_html_fallback(client, query).await
        }
        Err(_) => fetch_yt_html_fallback(client, query).await,
    }
}

fn merge_interleaved_tracks(ytm: Vec<TrackDto>, yt: Vec<TrackDto>, limit: usize) -> Vec<TrackDto> {
    let mut out = Vec::new();
    let mut seen = HashSet::new();
    let max_len = ytm.len().max(yt.len());
    for i in 0..max_len {
        if out.len() >= limit {
            break;
        }
        if let Some(t) = ytm.get(i) {
            if seen.insert(t.id.clone()) {
                out.push(t.clone());
            }
        }
        if out.len() >= limit {
            break;
        }
        if let Some(t) = yt.get(i) {
            if seen.insert(t.id.clone()) {
                out.push(t.clone());
            }
        }
    }
    out
}

#[tauri::command]
async fn yt_search(query: String, scope: Option<String>) -> Result<Vec<TrackDto>, String> {
    let client = reqwest::Client::builder()
        .timeout(Duration::from_secs(12))
        .build()
        .map_err(|e| e.to_string())?;

    match scope.as_deref().map(str::trim).unwrap_or("ALL") {
        "YOUTUBE" => fetch_yt_video_tracks(&client, &query).await,
        "YT_MUSIC" => match fetch_yt_music_tracks(&client, &query).await {
            Ok(v) if !v.is_empty() => Ok(v),
            _ => fetch_yt_video_tracks(&client, &query).await,
        },
        _ => {
            let (ytm_res, yt_res) = tokio::join!(
                fetch_yt_music_tracks(&client, &query),
                fetch_yt_video_tracks(&client, &query)
            );
            match (ytm_res, yt_res) {
                (Ok(ytm), Ok(yt)) => Ok(merge_interleaved_tracks(ytm, yt, 60)),
                (Ok(ytm), Err(_)) => Ok(ytm),
                (Err(_), Ok(yt)) => Ok(yt),
                (Err(e1), Err(_)) => Err(e1),
            }
        }
    }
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

    let vd = get_visitor_data(&client, false).await;
    let mut client_obj = json!({
        "clientName": "WEB_REMIX",
        "clientVersion": WEB_REMIX_VER,
        "hl": "vi",
        "gl": "VN"
    });
    if let Some(ref v) = vd {
        client_obj["visitorData"] = Value::String(v.clone());
    }
    let body = json!({
        "context": { "client": client_obj },
        "input": q
    });

    let mut req = client
        .post("https://music.youtube.com/youtubei/v1/music/get_search_suggestions?prettyPrint=false")
        .header("User-Agent", CHROME_SEARCH_UA)
        .header("Origin", "https://music.youtube.com")
        .header("Referer", "https://music.youtube.com/")
        .header("X-YouTube-Client-Name", "67")
        .header("X-YouTube-Client-Version", WEB_REMIX_VER)
        .header("Cookie", "SOCS=CAI")
        .json(&body);
    if let Some(ref v) = vd {
        req = req.header("X-Goog-Visitor-Id", v);
    }
    if let Ok(resp) = req.send().await {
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
            if txt.is_empty()
                || matches!(txt, "•" | "·" | "," | "&" | "Bài hát" | "Song" | "Video")
                || txt.eq_ignore_ascii_case("and")
                || txt.to_lowercase() == "và"
            {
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

fn collect_yt_videos(node: &Value, out: &mut Vec<TrackDto>, seen: &mut HashSet<String>) {
    match node {
        Value::Array(arr) => {
            for item in arr {
                collect_yt_videos(item, out, seen);
            }
        }
        Value::Object(map) => {
            if let Some(vr) = map.get("videoRenderer") {
                if let Some(t) = parse_video_renderer(vr) {
                    if seen.insert(t.id.clone()) {
                        out.push(t);
                    }
                }
            }
            for (_, v) in map {
                collect_yt_videos(v, out, seen);
            }
        }
        _ => {}
    }
}

fn parse_video_renderer(vr: &Value) -> Option<TrackDto> {
    let vid = vr.get("videoId").and_then(|v| v.as_str())?;
    if vid.len() != 11 {
        return None;
    }
    let title = vr
        .pointer("/title/runs")
        .and_then(|r| r.as_array())
        .map(|runs| {
            runs.iter()
                .filter_map(|x| x.get("text").and_then(|t| t.as_str()))
                .collect::<String>()
        })
        .or_else(|| vr.pointer("/title/simpleText").and_then(|v| v.as_str()).map(str::to_string))
        .unwrap_or_default()
        .trim()
        .to_string();
    if title.is_empty() {
        return None;
    }
    let artist = vr
        .pointer("/ownerText/runs/0/text")
        .or_else(|| vr.pointer("/longBylineText/runs/0/text"))
        .and_then(|v| v.as_str())
        .map(str::trim)
        .filter(|s| !s.is_empty())
        .unwrap_or("YouTube")
        .to_string();
    let duration_sec = vr
        .pointer("/lengthText/simpleText")
        .and_then(|v| v.as_str())
        .and_then(parse_duration)
        .unwrap_or(0);
    // Skip livestreams / shorts without duration
    if duration_sec <= 0 {
        return None;
    }
    let thumb_url = vr
        .pointer("/thumbnail/thumbnails")
        .and_then(|v| v.as_array())
        .and_then(|arr| arr.last())
        .and_then(|t| t.get("url"))
        .and_then(|u| u.as_str())
        .map(str::to_string)
        .or_else(|| Some(format!("https://i.ytimg.com/vi/{vid}/hqdefault.jpg")));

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

    let deadline = tokio::time::Instant::now() + Duration::from_secs(180);
    let (code, err_msg) = loop {
        let remaining = deadline.saturating_duration_since(tokio::time::Instant::now());
        if remaining.is_zero() {
            if let Ok(mut guard) = slot.lock() { *guard = None; }
            return Err("Hết thời gian chờ đăng nhập Google".to_string());
        }
        let accept_res = tokio::select! {
            _ = &mut cancel_rx => {
                if let Ok(mut guard) = slot.lock() { *guard = None; }
                return Err("Đã huỷ phiên đăng nhập trước đó".to_string());
            }
            res = tokio::time::timeout(remaining, listener.accept()) => res,
        };
        let (mut socket, _) = match accept_res {
            Ok(Ok(pair)) => pair,
            Ok(Err(e)) => {
                if let Ok(mut guard) = slot.lock() { *guard = None; }
                return Err(e.to_string());
            }
            Err(_) => {
                if let Ok(mut guard) = slot.lock() { *guard = None; }
                return Err("Hết thời gian chờ đăng nhập Google".to_string());
            }
        };

        let mut buf = [0u8; 4096];
        let n = tokio::time::timeout(Duration::from_secs(5), socket.read(&mut buf))
            .await
            .ok()
            .and_then(|r| r.ok())
            .unwrap_or(0);
        if n == 0 {
            continue; // Bỏ qua kết nối preconnect rỗng của Chrome/Edge
        }
        let req_str = String::from_utf8_lossy(&buf[..n]);
        let first_line = req_str.lines().next().unwrap_or("");
        let path = first_line.split_whitespace().nth(1).unwrap_or("");
        if !path.starts_with("/auth-callback") {
            let _ = socket.write_all(b"HTTP/1.1 204 No Content\r\nConnection: close\r\n\r\n").await;
            continue; // Bỏ qua /favicon.ico hoặc các probe phụ
        }

        let query = path.split('?').nth(1).unwrap_or("");
        let found_code = query
            .split('&')
            .find_map(|kv| kv.strip_prefix("code=").map(|v| v.to_string()));
        let found_err = query
            .split('&')
            .find_map(|kv| kv.strip_prefix("error_description=").or_else(|| kv.strip_prefix("error=")).map(|v| v.replace('+', " ")));

        let html = if found_code.is_some() {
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
        if let Ok(mut guard) = slot.lock() { *guard = None; }
        break (found_code, found_err);
    };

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

#[derive(serde::Serialize)]
#[serde(rename_all = "camelCase")]
struct LatestWindowsRelease {
    tag: String,
    num: u32,
    size_mb: String,
    url: String,
    notes: String,
}

fn parse_latest_windows_build_from_atom(xml: &str) -> Option<u32> {
    let needle = "releases/tag/windows-build-";
    let mut best: u32 = 0;
    let mut rest = xml;
    while let Some(idx) = rest.find(needle) {
        let after = &rest[idx + needle.len()..];
        let digits: String = after.chars().take_while(|c| c.is_ascii_digit()).collect();
        if let Ok(n) = digits.parse::<u32>() {
            if n > best {
                best = n;
            }
        }
        rest = after;
    }
    if best > 0 { Some(best) } else { None }
}

#[tauri::command]
async fn fetch_latest_windows_release() -> Result<Option<LatestWindowsRelease>, String> {
    let client = reqwest::Client::builder()
        .timeout(Duration::from_secs(12))
        .user_agent("Tecymisut-Desktop")
        .build()
        .map_err(|e| e.to_string())?;
    let atom = client
        .get("https://github.com/LilCal1609/Tecymisut-Native/releases.atom")
        .send()
        .await
        .map_err(|e| e.to_string())?
        .text()
        .await
        .map_err(|e| e.to_string())?;
    let Some(num) = parse_latest_windows_build_from_atom(&atom) else {
        return Ok(None);
    };
    let notes = client
        .get("https://raw.githubusercontent.com/LilCal1609/Tecymisut-Native/main/RELEASE_NOTES.md")
        .send()
        .await
        .ok()
        .and_then(|r| if r.status().is_success() { Some(r) } else { None });
    let notes_text = match notes {
        Some(r) => r.text().await.unwrap_or_default(),
        None => String::new(),
    };
    let tag = format!("windows-build-{num}");
    Ok(Some(LatestWindowsRelease {
        url: format!("https://github.com/LilCal1609/Tecymisut-Native/releases/download/{tag}/Tecymisut-Windows-Setup.exe"),
        tag,
        num,
        size_mb: "~4.8".to_string(),
        notes: notes_text,
    }))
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

const MAX_IMAGE_BYTES: usize = 8 * 1024 * 1024;

fn validate_image_meta(mime: &str, byte_len: usize) -> Result<(), String> {
    if !mime.to_ascii_lowercase().starts_with("image/") {
        return Err(format!("Định dạng không phải ảnh hợp lệ ({mime})"));
    }
    if byte_len == 0 || byte_len > MAX_IMAGE_BYTES {
        return Err(format!("Ảnh vượt giới hạn 8 MB ({byte_len} bytes)"));
    }
    Ok(())
}

/// SHA-256 chuẩn FIPS 180-4 viết thuần Rust (0 dependency ngoài) để kiểm chứng chữ ký tệp cài đặt Windows.
fn sha256_hex(data: &[u8]) -> String {
    const K: [u32; 64] = [
        0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
        0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
        0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
        0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
        0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
        0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
        0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
        0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2,
    ];
    let mut h: [u32; 8] = [
        0x6a09e667, 0xbb67ae85, 0x3c6ef372, 0xa54ff53a,
        0x510e527f, 0x9b05688c, 0x1f83d9ab, 0x5be0cd19,
    ];
    let bit_len = (data.len() as u64).wrapping_mul(8);
    let mut msg = Vec::with_capacity(data.len() + 72);
    msg.extend_from_slice(data);
    msg.push(0x80);
    while (msg.len() % 64) != 56 {
        msg.push(0);
    }
    msg.extend_from_slice(&bit_len.to_be_bytes());

    let mut w = [0u32; 64];
    for chunk in msg.chunks_exact(64) {
        for i in 0..16 {
            w[i] = u32::from_be_bytes([chunk[i * 4], chunk[i * 4 + 1], chunk[i * 4 + 2], chunk[i * 4 + 3]]);
        }
        for i in 16..64 {
            let s0 = w[i - 15].rotate_right(7) ^ w[i - 15].rotate_right(18) ^ (w[i - 15] >> 3);
            let s1 = w[i - 2].rotate_right(17) ^ w[i - 2].rotate_right(19) ^ (w[i - 2] >> 10);
            w[i] = w[i - 16].wrapping_add(s0).wrapping_add(w[i - 7]).wrapping_add(s1);
        }
        let [mut a, mut b, mut c, mut d, mut e, mut f, mut g, mut hh] = h;
        for i in 0..64 {
            let s1 = e.rotate_right(6) ^ e.rotate_right(11) ^ e.rotate_right(25);
            let ch = (e & f) ^ ((!e) & g);
            let t1 = hh.wrapping_add(s1).wrapping_add(ch).wrapping_add(K[i]).wrapping_add(w[i]);
            let s0 = a.rotate_right(2) ^ a.rotate_right(13) ^ a.rotate_right(22);
            let maj = (a & b) ^ (a & c) ^ (b & c);
            let t2 = s0.wrapping_add(maj);
            hh = g; g = f; f = e; e = d.wrapping_add(t1);
            d = c; c = b; b = a; a = t1.wrapping_add(t2);
        }
        h[0] = h[0].wrapping_add(a); h[1] = h[1].wrapping_add(b);
        h[2] = h[2].wrapping_add(c); h[3] = h[3].wrapping_add(d);
        h[4] = h[4].wrapping_add(e); h[5] = h[5].wrapping_add(f);
        h[6] = h[6].wrapping_add(g); h[7] = h[7].wrapping_add(hh);
    }
    let mut out = String::with_capacity(64);
    for word in h {
        use std::fmt::Write;
        let _ = write!(&mut out, "{word:08x}");
    }
    out
}

/// Tải trực tiếp bộ cài Windows (.exe) từ GitHub Releases về thư mục tạm, đối chiếu SHA-256, khởi chạy cài đè và tự đóng app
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

    // Kiểm chứng SHA-256 từ tệp .sha256 đi kèm trên GitHub Release trước khi chạy bộ cài .exe
    let sha_url = format!("{url}.sha256");
    let sha_resp = client
        .get(&sha_url)
        .header("User-Agent", "Tecymisut-Desktop")
        .send()
        .await
        .map_err(|e| format!("Không tải được mã kiểm chứng SHA-256: {e}"))?;
    if !sha_resp.status().is_success() {
        return Err(format!("Thiếu mã kiểm chứng SHA-256 (HTTP {})", sha_resp.status()));
    }
    let sha_text = sha_resp.text().await.map_err(|e| format!("Lỗi đọc SHA-256: {e}"))?;
    let expected = sha_text
        .split_whitespace()
        .next()
        .unwrap_or("")
        .trim()
        .to_ascii_lowercase();
    if expected.len() != 64 || !expected.chars().all(|c| c.is_ascii_hexdigit()) {
        return Err("Định dạng SHA-256 phát hành không hợp lệ".to_string());
    }
    let actual = sha256_hex(&bytes);
    if actual != expected {
        return Err("Tệp cài đặt sai mã SHA-256 (tải lỗi hoặc bị thay đổi), đã huỷ cài đặt".to_string());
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

const B64_ALPHA: &[u8; 64] = b"ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";

fn b64_encode(input: &[u8]) -> String {
    let mut out = String::with_capacity((input.len() + 2) / 3 * 4);
    for chunk in input.chunks(3) {
        let b0 = chunk[0] as u32;
        let b1 = if chunk.len() > 1 { chunk[1] as u32 } else { 0 };
        let b2 = if chunk.len() > 2 { chunk[2] as u32 } else { 0 };
        let n = (b0 << 16) | (b1 << 8) | b2;
        out.push(B64_ALPHA[((n >> 18) & 63) as usize] as char);
        out.push(B64_ALPHA[((n >> 12) & 63) as usize] as char);
        out.push(if chunk.len() > 1 { B64_ALPHA[((n >> 6) & 63) as usize] as char } else { '=' });
        out.push(if chunk.len() > 2 { B64_ALPHA[(n & 63) as usize] as char } else { '=' });
    }
    out
}

fn b64_val(c: u8) -> Option<u8> {
    match c {
        b'A'..=b'Z' => Some(c - b'A'),
        b'a'..=b'z' => Some(c - b'a' + 26),
        b'0'..=b'9' => Some(c - b'0' + 52),
        b'+' => Some(62),
        b'/' => Some(63),
        _ => None,
    }
}

fn b64_decode(input: &str) -> Result<Vec<u8>, String> {
    let bytes: Vec<u8> = input.bytes().filter(|b| !b.is_ascii_whitespace()).collect();
    if bytes.len() % 4 != 0 {
        return Err("Dữ liệu base64 không hợp lệ".to_string());
    }
    let mut out = Vec::with_capacity(bytes.len() / 4 * 3);
    for chunk in bytes.chunks(4) {
        let a = b64_val(chunk[0]).ok_or_else(|| "Ký tự base64 không hợp lệ".to_string())? as u32;
        let b = b64_val(chunk[1]).ok_or_else(|| "Ký tự base64 không hợp lệ".to_string())? as u32;
        let c_pad = chunk[2] == b'=';
        let d_pad = chunk[3] == b'=';
        let c = if c_pad { 0 } else { b64_val(chunk[2]).ok_or_else(|| "Ký tự base64 không hợp lệ".to_string())? as u32 };
        let d = if d_pad { 0 } else { b64_val(chunk[3]).ok_or_else(|| "Ký tự base64 không hợp lệ".to_string())? as u32 };
        let n = (a << 18) | (b << 12) | (c << 6) | d;
        out.push(((n >> 16) & 0xFF) as u8);
        if !c_pad {
            out.push(((n >> 8) & 0xFF) as u8);
        }
        if !d_pad {
            out.push((n & 0xFF) as u8);
        }
    }
    Ok(out)
}

fn sanitize_export_name(raw: &str) -> String {
    let mut cleaned: String = raw
        .chars()
        .map(|c| if c.is_ascii_alphanumeric() || c == '.' || c == '_' || c == '-' { c } else { '_' })
        .collect();
    while cleaned.contains("..") {
        cleaned = cleaned.replace("..", ".");
    }
    let trimmed = cleaned.trim_start_matches('.');
    if trimmed.is_empty() {
        "tecymisut_export.png".to_string()
    } else {
        trimmed.to_string()
    }
}

/// Tải ảnh bìa bài hát từ Rust về dạng data URL để Canvas xuất 1080p không bao giờ bị lỗi CORS taint
#[tauri::command]
async fn fetch_image_data_url(url: String) -> Result<String, String> {
    if !url.starts_with("https://") {
        return Err("Chỉ hỗ trợ ảnh https://".to_string());
    }
    let client = reqwest::Client::builder()
        .timeout(Duration::from_secs(10))
        .build()
        .map_err(|e| e.to_string())?;
    let resp = client
        .get(&url)
        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
        .send()
        .await
        .map_err(|e| e.to_string())?;
    if !resp.status().is_success() {
        return Err(format!("HTTP {}", resp.status()));
    }
    if let Some(len) = resp.content_length() {
        if len as usize > MAX_IMAGE_BYTES {
            return Err(format!("Ảnh vượt giới hạn 8 MB ({len} bytes)"));
        }
    }
    let mime = resp
        .headers()
        .get(reqwest::header::CONTENT_TYPE)
        .and_then(|v| v.to_str().ok())
        .and_then(|s| s.split(';').next())
        .unwrap_or("")
        .trim()
        .to_string();
    if !mime.to_ascii_lowercase().starts_with("image/") {
        return Err(format!("Định dạng không phải ảnh hợp lệ ({mime})"));
    }
    let bytes = resp.bytes().await.map_err(|e| e.to_string())?;
    validate_image_meta(&mime, bytes.len())?;
    Ok(format!("data:{mime};base64,{}", b64_encode(&bytes)))
}

/// Tải trực tiếp luồng MP4 có âm thanh gốc (AAC 44.1kHz stereo từ YouTube InnerTube ANDROID itag 18) để ghép tiếng vào video 1080p
#[tauri::command]
async fn yt_fetch_audio_b64(video_id: String) -> Result<String, String> {
    let vid = video_id.trim();
    if vid.len() != 11 || !vid.chars().all(|c| c.is_ascii_alphanumeric() || c == '_' || c == '-') {
        return Err("Video ID không hợp lệ".to_string());
    }
    let client = reqwest::Client::builder()
        .timeout(Duration::from_secs(45))
        .build()
        .map_err(|e| e.to_string())?;

    // Ưu tiên ANDROID progressive formats (itag 18 MP4 chứa AAC stereo, tải trọn tệp HTTP 200 không dính 403 poToken)
    let android_ua = "com.google.android.youtube/20.10.38 (Linux; U; Android 14) gzip";
    let android_body = json!({
        "videoId": vid,
        "context": {
            "client": {
                "clientName": "ANDROID",
                "clientVersion": "20.10.38",
                "androidSdkVersion": 34,
                "hl": "vi",
                "gl": "VN"
            }
        },
        "contentCheckOk": true,
        "racyCheckOk": true
    });

    if let Ok(resp) = client
        .post("https://www.youtube.com/youtubei/v1/player?prettyPrint=false")
        .header("User-Agent", android_ua)
        .header("X-YouTube-Client-Name", "3")
        .header("X-YouTube-Client-Version", "20.10.38")
        .json(&android_body)
        .send()
        .await
    {
        if let Ok(root) = resp.json::<Value>().await {
            if let Some(formats) = root.pointer("/streamingData/formats").and_then(|v| v.as_array()) {
                let mut best_url: Option<String> = None;
                let mut best_score: i64 = i64::MAX;
                for f in formats {
                    let mime = f.get("mimeType").and_then(|v| v.as_str()).unwrap_or("");
                    let url = f.get("url").and_then(|v| v.as_str()).unwrap_or("");
                    if !mime.contains("mp4") || url.is_empty() {
                        continue;
                    }
                    let itag = f.get("itag").and_then(|v| v.as_i64()).unwrap_or(0);
                    let height = f.get("height").and_then(|v| v.as_i64()).filter(|&h| h > 0).unwrap_or(720);
                    let score = if itag == 18 { 0 } else { height };
                    if score < best_score {
                        best_score = score;
                        best_url = Some(url.to_string());
                    }
                }
                if let Some(url) = best_url {
                    if let Ok(audio_resp) = client.get(&url).header("User-Agent", android_ua).send().await {
                        if audio_resp.status().is_success() {
                            if let Ok(bytes) = audio_resp.bytes().await {
                                if bytes.len() > 1024 {
                                    return Ok(b64_encode(&bytes));
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    Err("Không tải được luồng âm thanh gốc cho bài này".to_string())
}

/// Lưu từng mảnh video/ảnh xuất chất lượng cao vào %USERPROFILE%\Videos\Tecymisut và mở thư mục khi hoàn tất
#[tauri::command]
fn write_export_chunk(filename: String, chunk_b64: String, reset: bool, reveal: bool) -> Result<String, String> {
    use std::io::Write;
    let safe = sanitize_export_name(&filename);
    let lower = safe.to_lowercase();
    if !(lower.ends_with(".png") || lower.ends_with(".mp4") || lower.ends_with(".webm")) {
        return Err("Định dạng xuất không hỗ trợ".to_string());
    }
    let base = std::env::var("USERPROFILE")
        .map(std::path::PathBuf::from)
        .unwrap_or_else(|_| std::env::temp_dir());
    let dir = base.join("Videos").join("Tecymisut");
    std::fs::create_dir_all(&dir).map_err(|e| format!("Không tạo được thư mục lưu: {e}"))?;
    let path = dir.join(&safe);

    let data = if chunk_b64.is_empty() { Vec::new() } else { b64_decode(&chunk_b64)? };
    let mut file = if reset {
        std::fs::OpenOptions::new()
            .create(true)
            .write(true)
            .truncate(true)
            .open(&path)
    } else {
        std::fs::OpenOptions::new()
            .create(true)
            .append(true)
            .open(&path)
    }
    .map_err(|e| format!("Không mở được tệp xuất: {e}"))?;

    if !data.is_empty() {
        file.write_all(&data).map_err(|e| format!("Lỗi ghi tệp xuất: {e}"))?;
    }

    if reveal {
        #[cfg(target_os = "windows")]
        {
            let arg = format!("/select,{}", path.display());
            let _ = std::process::Command::new("explorer").arg(arg).spawn();
        }
    }

    Ok(path.to_string_lossy().to_string())
}

#[derive(Serialize, Clone)]
#[serde(rename_all = "camelCase")]
struct YtCommentDto {
    pinned: bool,
    text: String,
}

#[derive(Serialize, Clone)]
#[serde(rename_all = "camelCase")]
struct YtLyricsSourcesDto {
    description: String,
    comments: Vec<YtCommentDto>,
}

fn find_yt_desc(node: &Value) -> Option<String> {
    match node {
        Value::Object(map) => {
            if let Some(s) = map.get("attributedDescription").and_then(|v| v.get("content")).and_then(|v| v.as_str()) {
                if !s.trim().is_empty() { return Some(s.to_string()); }
            }
            if let Some(runs) = map.get("description").and_then(|v| v.get("runs")).and_then(|v| v.as_array()) {
                let s: String = runs.iter().filter_map(|r| r.get("text").and_then(|t| t.as_str())).collect();
                if !s.trim().is_empty() { return Some(s); }
            }
            for v in map.values() {
                if let Some(found) = find_yt_desc(v) { return Some(found); }
            }
            None
        }
        Value::Array(arr) => {
            for v in arr {
                if let Some(found) = find_yt_desc(v) { return Some(found); }
            }
            None
        }
        _ => None,
    }
}

fn find_first_cont_token(node: &Value) -> Option<String> {
    match node {
        Value::Object(map) => {
            if let Some(tok) = map.get("continuationCommand").and_then(|v| v.get("token")).and_then(|v| v.as_str()) {
                if !tok.trim().is_empty() { return Some(tok.to_string()); }
            }
            for v in map.values() {
                if let Some(found) = find_first_cont_token(v) { return Some(found); }
            }
            None
        }
        Value::Array(arr) => {
            for v in arr {
                if let Some(found) = find_first_cont_token(v) { return Some(found); }
            }
            None
        }
        _ => None,
    }
}

fn find_comment_sec_token(node: &Value) -> Option<String> {
    match node {
        Value::Object(map) => {
            if let Some(sec) = map.get("itemSectionRenderer") {
                if sec.get("sectionIdentifier").and_then(|v| v.as_str()) == Some("comment-item-section") {
                    if let Some(tok) = find_first_cont_token(sec) { return Some(tok); }
                }
            }
            for v in map.values() {
                if let Some(found) = find_comment_sec_token(v) { return Some(found); }
            }
            None
        }
        Value::Array(arr) => {
            for v in arr {
                if let Some(found) = find_comment_sec_token(v) { return Some(found); }
            }
            None
        }
        _ => None,
    }
}

fn collect_yt_comments(node: &Value, out: &mut Vec<YtCommentDto>) {
    if out.len() >= 24 { return; }
    match node {
        Value::Object(map) => {
            if let Some(p) = map.get("commentEntityPayload") {
                if let Some(txt) = p.get("properties").and_then(|v| v.get("content")).and_then(|v| v.get("content")).and_then(|v| v.as_str()) {
                    let pinned = p.get("author").and_then(|v| v.get("isCreator")).and_then(|v| v.as_bool()).unwrap_or(false);
                    if !txt.trim().is_empty() {
                        out.push(YtCommentDto { pinned, text: txt.to_string() });
                    }
                }
            }
            if let Some(r) = map.get("commentRenderer") {
                if let Some(runs) = r.get("contentText").and_then(|v| v.get("runs")).and_then(|v| v.as_array()) {
                    let txt: String = runs.iter().filter_map(|x| x.get("text").and_then(|t| t.as_str())).collect();
                    let pinned = r.get("pinnedCommentBadge").is_some();
                    if !txt.trim().is_empty() {
                        out.push(YtCommentDto { pinned, text: txt });
                    }
                }
            }
            for v in map.values() {
                collect_yt_comments(v, out);
            }
        }
        Value::Array(arr) => {
            for v in arr {
                collect_yt_comments(v, out);
            }
        }
        _ => {}
    }
}

#[tauri::command]
async fn yt_fetch_lyrics_sources(video_id: String) -> Result<YtLyricsSourcesDto, String> {
    if video_id.len() != 11 {
        return Ok(YtLyricsSourcesDto { description: String::new(), comments: vec![] });
    }
    let client = reqwest::Client::builder()
        .timeout(Duration::from_secs(10))
        .build()
        .map_err(|e| e.to_string())?;
    let ctx = json!({
        "client": {
            "clientName": "WEB",
            "clientVersion": "2.20250101.00.00",
            "hl": "vi",
            "gl": "VN"
        }
    });
    let j1: Value = client
        .post("https://www.youtube.com/youtubei/v1/next?prettyPrint=false")
        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
        .json(&json!({ "context": ctx, "videoId": video_id }))
        .send()
        .await
        .map_err(|e| e.to_string())?
        .json()
        .await
        .map_err(|e| e.to_string())?;

    let description = find_yt_desc(&j1).unwrap_or_default();
    let mut comments = Vec::new();
    if let Some(tok) = find_comment_sec_token(&j1) {
        if let Ok(resp) = client
            .post("https://www.youtube.com/youtubei/v1/next?prettyPrint=false")
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .json(&json!({ "context": ctx, "continuation": tok }))
            .send()
            .await
        {
            if let Ok(j2) = resp.json::<Value>().await {
                collect_yt_comments(&j2, &mut comments);
            }
        }
    }
    Ok(YtLyricsSourcesDto { description, comments })
}

#[derive(Serialize, Clone)]
#[serde(rename_all = "camelCase")]
struct NetEaseLrcDto {
    name: String,
    artists: Vec<String>,
    duration_sec: i32,
    lrc: String,
}

#[derive(Serialize, Clone)]
#[serde(rename_all = "camelCase")]
struct ExtraLyricsSourcesDto {
    netease: Vec<NetEaseLrcDto>,
    yt_music_text: String,
}

fn find_ytm_lyrics_browse_id(node: &Value) -> Option<String> {
    match node {
        Value::Object(map) => {
            if let Some(bid) = map.get("browseId").and_then(|v| v.as_str()) {
                if bid.starts_with("MPLYt_") { return Some(bid.to_string()); }
            }
            for v in map.values() {
                if let Some(found) = find_ytm_lyrics_browse_id(v) { return Some(found); }
            }
            None
        }
        Value::Array(arr) => {
            for v in arr {
                if let Some(found) = find_ytm_lyrics_browse_id(v) { return Some(found); }
            }
            None
        }
        _ => None,
    }
}

fn find_ytm_desc_text(node: &Value) -> Option<String> {
    match node {
        Value::Object(map) => {
            if let Some(runs) = map.get("musicDescriptionShelfRenderer")
                .and_then(|v| v.get("description"))
                .and_then(|v| v.get("runs"))
                .and_then(|v| v.as_array())
            {
                let txt: String = runs.iter().filter_map(|r| r.get("text").and_then(|t| t.as_str())).collect();
                if txt.lines().filter(|l| !l.trim().is_empty()).count() >= 5 {
                    return Some(txt.trim().to_string());
                }
            }
            for v in map.values() {
                if let Some(found) = find_ytm_desc_text(v) { return Some(found); }
            }
            None
        }
        Value::Array(arr) => {
            for v in arr {
                if let Some(found) = find_ytm_desc_text(v) { return Some(found); }
            }
            None
        }
        _ => None,
    }
}

#[tauri::command]
async fn fetch_extra_lyrics_sources(video_id: String, title: String, artist: String) -> Result<ExtraLyricsSourcesDto, String> {
    let client = reqwest::Client::builder()
        .timeout(Duration::from_secs(7))
        .build()
        .map_err(|e| e.to_string())?;

    // 1. NetEase Cloud Music LRC (mạnh cho V-Pop, Ballad, Indie, nhạc châu Á)
    let mut netease = Vec::new();
    let q = if artist.trim().is_empty() { title.trim().to_string() } else { format!("{} {}", title.trim(), artist.trim()) };
    if !q.is_empty() {
        if let Ok(resp) = client
            .get("https://music.163.com/api/search/get")
            .query(&[("s", q.as_str()), ("type", "1"), ("limit", "5")])
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .header("Referer", "https://music.163.com/")
            .send()
            .await
        {
            if let Ok(sj) = resp.json::<Value>().await {
                if let Some(songs) = sj.get("result").and_then(|v| v.get("songs")).and_then(|v| v.as_array()) {
                    for song in songs.iter().take(3) {
                        let id = song.get("id").and_then(|v| v.as_i64()).unwrap_or(0);
                        if id <= 0 { continue; }
                        let name = song.get("name").and_then(|v| v.as_str()).unwrap_or("").to_string();
                        let duration_sec = (song.get("duration").and_then(|v| v.as_i64()).unwrap_or(0) / 1000) as i32;
                        let artists: Vec<String> = song.get("artists")
                            .and_then(|v| v.as_array())
                            .map(|arr| arr.iter().filter_map(|a| a.get("name").and_then(|n| n.as_str()).map(|s| s.to_string())).collect())
                            .unwrap_or_default();
                        let lrc_url = format!("https://music.163.com/api/song/lyric?os=pc&id={id}&lv=-1&tv=-1");
                        if let Ok(lr) = client
                            .get(&lrc_url)
                            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                            .header("Referer", "https://music.163.com/")
                            .send()
                            .await
                        {
                            if let Ok(lj) = lr.json::<Value>().await {
                                let lrc = lj.get("lrc").and_then(|v| v.get("lyric")).and_then(|v| v.as_str()).unwrap_or("").to_string();
                                if !lrc.trim().is_empty() {
                                    netease.push(NetEaseLrcDto { name, artists, duration_sec, lrc });
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // 2. YouTube Music chính chủ (khớp tuyệt đối theo videoId qua MPLYt_)
    let mut yt_music_text = String::new();
    if video_id.len() == 11 {
        let ctx = json!({
            "client": {
                "clientName": "WEB_REMIX",
                "clientVersion": "1.20250101.01.00",
                "hl": "vi",
                "gl": "VN"
            }
        });
        if let Ok(r1) = client
            .post("https://music.youtube.com/youtubei/v1/next?prettyPrint=false")
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .json(&json!({ "context": ctx, "videoId": video_id }))
            .send()
            .await
        {
            if let Ok(j1) = r1.json::<Value>().await {
                if let Some(bid) = find_ytm_lyrics_browse_id(&j1) {
                    if let Ok(r2) = client
                        .post("https://music.youtube.com/youtubei/v1/browse?prettyPrint=false")
                        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
                        .json(&json!({ "context": ctx, "browseId": bid }))
                        .send()
                        .await
                    {
                        if let Ok(j2) = r2.json::<Value>().await {
                            if let Some(txt) = find_ytm_desc_text(&j2) {
                                yt_music_text = txt;
                            }
                        }
                    }
                }
            }
        }
    }

    Ok(ExtraLyricsSourcesDto { netease, yt_music_text })
}

#[derive(Serialize, Clone)]
#[serde(rename_all = "camelCase")]
struct StreamProbeDto {
    mode: String,
    codec: String,
    bitrate_kbps: u32,
    ping_ms: Option<u64>,
    reachable: bool,
    detail: String,
}

fn score_stream_probe(ping_ms: Option<u64>, bitrate_kbps: u32, reachable: bool) -> f64 {
    if !reachable {
        return f64::INFINITY;
    }
    let Some(ms) = ping_ms else {
        return f64::INFINITY;
    };
    (ms as f64) - (bitrate_kbps.min(256) as f64) * 0.28
}

#[cfg(test)]
fn pick_best_probe_mode(probes: &[StreamProbeDto]) -> String {
    probes
        .iter()
        .filter(|p| p.reachable && p.ping_ms.is_some())
        .min_by(|a, b| {
            let sa = score_stream_probe(a.ping_ms, a.bitrate_kbps, a.reachable);
            let sb = score_stream_probe(b.ping_ms, b.bitrate_kbps, b.reachable);
            sa.total_cmp(&sb)
        })
        .map(|p| p.mode.clone())
        .unwrap_or_else(|| "OPUS_HQ".to_string())
}

async fn measure_cdn_ping_ms(client: &reqwest::Client, url: &str, ua: &str) -> Option<u64> {
    let t0 = Instant::now();
    // Dùng HTTP HEAD (không dùng Range: bytes=0-0 giả) để phát hiện chính xác link bị chặn HTTP 403
    let resp = client
        .head(url)
        .header("User-Agent", ua)
        .send()
        .await
        .ok()?;
    let ms = t0.elapsed().as_millis().max(1) as u64;
    if resp.status().is_success() {
        Some(ms)
    } else {
        None
    }
}

async fn probe_single_route(client: &reqwest::Client, vid: &str, mode: &str) -> StreamProbeDto {
    let (client_name, client_ver, client_id, ua) = match mode {
        "AAC_STUDIO" | "HLS_ADAPTIVE" => (
            "IOS",
            "20.10.4",
            "5",
            "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_2 like Mac OS X)",
        ),
        _ => (
            "ANDROID",
            "20.10.38",
            "3",
            "com.google.android.youtube/20.10.38 (Linux; U; Android 14) gzip",
        ),
    };
    let body = json!({
        "videoId": vid,
        "context": {
            "client": {
                "clientName": client_name,
                "clientVersion": client_ver,
                "hl": "vi",
                "gl": "VN"
            }
        },
        "contentCheckOk": true,
        "racyCheckOk": true
    });
    let resp = client
        .post("https://www.youtube.com/youtubei/v1/player?prettyPrint=false")
        .header("User-Agent", ua)
        .header("X-YouTube-Client-Name", client_id)
        .header("X-YouTube-Client-Version", client_ver)
        .json(&body)
        .send()
        .await;
    let Ok(r) = resp else {
        return StreamProbeDto {
            mode: mode.to_string(),
            codec: mode.to_string(),
            bitrate_kbps: 0,
            ping_ms: None,
            reachable: false,
            detail: "Không phản hồi".to_string(),
        };
    };
    let Ok(root) = r.json::<Value>().await else {
        return StreamProbeDto {
            mode: mode.to_string(),
            codec: mode.to_string(),
            bitrate_kbps: 0,
            ping_ms: None,
            reachable: false,
            detail: "Lỗi dữ liệu".to_string(),
        };
    };

    let picked: Option<(String, String, u32)> = if mode == "HLS_ADAPTIVE" {
        root.pointer("/streamingData/hlsManifestUrl")
            .and_then(|v| v.as_str())
            .filter(|s| !s.is_empty())
            .map(|u| (u.to_string(), "HLS".to_string(), 128))
    } else if mode == "ANDROID_DIRECT" {
        root.pointer("/streamingData/formats")
            .and_then(|v| v.as_array())
            .and_then(|arr| {
                arr.iter()
                    .filter_map(|f| {
                        let u = f.get("url")?.as_str()?;
                        let m = f.get("mimeType")?.as_str()?;
                        if u.is_empty() || !m.contains("mp4") {
                            return None;
                        }
                        let itag = f.get("itag").and_then(|v| v.as_i64()).unwrap_or(0);
                        Some((if itag == 18 { 0 } else { 1 }, u.to_string()))
                    })
                    .min_by_key(|x| x.0)
                    .map(|(_, u)| (u, "AAC".to_string(), 96))
            })
    } else {
        let prefer_opus = mode == "OPUS_HQ";
        root.pointer("/streamingData/adaptiveFormats")
            .and_then(|v| v.as_array())
            .and_then(|arr| {
                arr.iter()
                    .filter_map(|f| {
                        let u = f.get("url")?.as_str()?;
                        let m = f.get("mimeType")?.as_str()?;
                        if u.is_empty() || !m.to_ascii_lowercase().starts_with("audio/") {
                            return None;
                        }
                        let ml = m.to_ascii_lowercase();
                        let is_opus = ml.contains("opus") || ml.contains("webm");
                        let is_aac = ml.contains("mp4") || ml.contains("mp4a");
                        let kbps = (f
                            .get("averageBitrate")
                            .and_then(|v| v.as_u64())
                            .or_else(|| f.get("bitrate").and_then(|v| v.as_u64()))
                            .unwrap_or(128_000)
                            / 1000) as u32;
                        let bonus = if (prefer_opus && is_opus) || (!prefer_opus && is_aac) {
                            100_000
                        } else {
                            0
                        };
                        Some((
                            bonus + kbps,
                            u.to_string(),
                            if is_opus { "OPUS" } else { "AAC" }.to_string(),
                            kbps.max(64),
                        ))
                    })
                    .max_by_key(|x| x.0)
                    .map(|(_, u, c, k)| (u, c, k))
            })
    };

    let Some((url, codec, kbps)) = picked else {
        return StreamProbeDto {
            mode: mode.to_string(),
            codec: mode.to_string(),
            bitrate_kbps: 0,
            ping_ms: None,
            reachable: false,
            detail: "Không có luồng".to_string(),
        };
    };
    let ping = measure_cdn_ping_ms(client, &url, ua).await;
    StreamProbeDto {
        mode: mode.to_string(),
        codec: codec.clone(),
        bitrate_kbps: kbps,
        ping_ms: ping,
        reachable: ping.is_some(),
        detail: if ping.is_some() {
            format!("{codec} {kbps}k")
        } else {
            "Chặn CDN".to_string()
        },
    }
}

#[tauri::command]
async fn yt_probe_streams(video_id: Option<String>) -> Result<Vec<StreamProbeDto>, String> {
    let vid = video_id
        .as_deref()
        .map(str::trim)
        .filter(|s| s.len() == 11 && s.chars().all(|c| c.is_ascii_alphanumeric() || c == '_' || c == '-'))
        .unwrap_or("dQw4w9WgXcQ");
    let client = reqwest::Client::builder()
        .timeout(Duration::from_secs(4))
        .build()
        .map_err(|e| e.to_string())?;
    let (p1, p2, p3, p4) = tokio::join!(
        probe_single_route(&client, vid, "OPUS_HQ"),
        probe_single_route(&client, vid, "AAC_STUDIO"),
        probe_single_route(&client, vid, "ANDROID_DIRECT"),
        probe_single_route(&client, vid, "HLS_ADAPTIVE"),
    );
    let mut out = vec![p1, p2, p3, p4];
    out.sort_by(|a, b| {
        let sa = score_stream_probe(a.ping_ms, a.bitrate_kbps, a.reachable);
        let sb = score_stream_probe(b.ping_ms, b.bitrate_kbps, b.reachable);
        sa.total_cmp(&sb)
    });
    Ok(out)
}

#[tauri::command]
fn toggle_fullscreen(window: tauri::WebviewWindow) -> Result<bool, String> {
    let cur = window.is_fullscreen().map_err(|e| e.to_string())?;
    let next = !cur;
    window.set_fullscreen(next).map_err(|e| e.to_string())?;
    Ok(next)
}

#[tauri::command]
fn set_minimize_to_tray(enabled: bool) -> bool {
    desktop_controls::MINIMIZE_TO_TRAY.store(enabled, Ordering::Relaxed);
    enabled
}

#[tauri::command]
fn set_playback_keep_awake(is_playing: bool) -> bool {
    desktop_controls::set_playback_awake(is_playing);
    is_playing
}

#[tauri::command]
async fn discord_update_presence(
    enabled: bool,
    client_id: Option<String>,
    title: Option<String>,
    artist: Option<String>,
    thumb_url: Option<String>,
    is_playing: bool,
    position_sec: i64,
    duration_sec: i64,
) -> Result<String, String> {
    desktop_controls::set_playback_awake(is_playing);
    tokio::task::spawn_blocking(move || {
        discord_rpc::update_presence(
            enabled,
            client_id.as_deref(),
            title.as_deref(),
            artist.as_deref(),
            thumb_url.as_deref(),
            is_playing,
            position_sec,
            duration_sec,
        )
    })
    .await
    .map_err(|e| e.to_string())?
}

#[cfg_attr(mobile, tauri::mobile_entry_point)]
pub fn run() {
    tauri::Builder::default()
        .setup(|app| {
            let _ = desktop_controls::setup_system_tray(app.handle());
            desktop_controls::spawn_global_media_hotkeys(app.handle().clone());
            Ok(())
        })
        .on_window_event(|window, event| {
            if let tauri::WindowEvent::CloseRequested { api, .. } = event {
                if desktop_controls::MINIMIZE_TO_TRAY.load(Ordering::Relaxed)
                    && !desktop_controls::QUITTING_APP.load(Ordering::Relaxed)
                {
                    api.prevent_close();
                    let _ = window.hide();
                }
            }
        })
        .invoke_handler(tauri::generate_handler![
            yt_search,
            yt_suggest,
            start_google_oauth,
            get_build_number,
            fetch_latest_windows_release,
            open_url,
            download_and_install_update,
            fetch_image_data_url,
            yt_fetch_audio_b64,
            yt_fetch_lyrics_sources,
            fetch_extra_lyrics_sources,
            yt_probe_streams,
            write_export_chunk,
            toggle_fullscreen,
            set_minimize_to_tray,
            set_playback_keep_awake,
            discord_update_presence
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

    #[test]
    fn base64_roundtrip_and_safe_filename() {
        let raw = b"Tecymisut 1080p export test \x00\xff\x7f!";
        let enc = b64_encode(raw);
        assert_eq!(b64_decode(&enc).unwrap(), raw);
        assert_eq!(sanitize_export_name("../../evil name!.mp4"), "_._evil_name_.mp4");
        assert_eq!(sanitize_export_name("May_Obito_1080p.mp4"), "May_Obito_1080p.mp4");
    }

    #[test]
    fn sha256_matches_standard_nist_vectors() {
        assert_eq!(
            sha256_hex(b""),
            "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855"
        );
        assert_eq!(
            sha256_hex(b"abc"),
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
        );
        assert_eq!(
            sha256_hex(b"abcdbcdecdefdefgefghfghighijhijkijkljklmklmnlmnomnopnopq"),
            "248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1"
        );
    }

    #[test]
    fn image_guard_rejects_non_image_and_oversize() {
        assert!(validate_image_meta("image/jpeg", 1024).is_ok());
        assert!(validate_image_meta("text/html", 512).is_err());
        assert!(validate_image_meta("image/png", MAX_IMAGE_BYTES + 1).is_err());
        assert!(validate_image_meta("image/webp", 0).is_err());
    }

    #[test]
    fn stream_probe_ranking_prefers_low_ping_high_bitrate() {
        let probes = vec![
            StreamProbeDto { mode: "ANDROID_DIRECT".into(), codec: "AAC".into(), bitrate_kbps: 96, ping_ms: Some(36), reachable: true, detail: String::new() },
            StreamProbeDto { mode: "OPUS_HQ".into(), codec: "OPUS".into(), bitrate_kbps: 160, ping_ms: Some(40), reachable: true, detail: String::new() },
            StreamProbeDto { mode: "AAC_STUDIO".into(), codec: "AAC".into(), bitrate_kbps: 256, ping_ms: Some(260), reachable: true, detail: String::new() },
            StreamProbeDto { mode: "HLS_ADAPTIVE".into(), codec: "HLS".into(), bitrate_kbps: 128, ping_ms: None, reachable: false, detail: String::new() },
        ];
        // Opus 160k at 40ms (score -4.8) beats AAC 96k at 36ms (score +9.12) and beats laggy 260ms
        assert_eq!(pick_best_probe_mode(&probes), "OPUS_HQ");
    }

    #[test]
    fn parses_yt_videos_and_interleaves_with_yt_music_deduped() {
        let sample = json!({
            "contents": [
                {
                    "videoRenderer": {
                        "videoId": "aaaaaaaaaaa",
                        "title": { "runs": [{ "text": "Song Remix" }] },
                        "ownerText": { "runs": [{ "text": "DJ Channel" }] },
                        "lengthText": { "simpleText": "3:45" }
                    }
                },
                {
                    "videoRenderer": {
                        "videoId": "bbbbbbbbbbb",
                        "title": { "runs": [{ "text": "Live Radio 24/7" }] },
                        "ownerText": { "runs": [{ "text": "Live" }] }
                    }
                },
                {
                    "videoRenderer": {
                        "videoId": "ccccccccccc",
                        "title": { "runs": [{ "text": "Shared Track" }] },
                        "ownerText": { "runs": [{ "text": "Official" }] },
                        "lengthText": { "simpleText": "4:00" }
                    }
                }
            ]
        });
        let mut yt = Vec::new();
        let mut seen = HashSet::new();
        collect_yt_videos(&sample, &mut yt, &mut seen);
        assert_eq!(yt.len(), 2);
        assert_eq!(yt[0].id, "aaaaaaaaaaa");
        assert_eq!(yt[0].duration_sec, 225);

        let ytm = vec![
            TrackDto { id: "ccccccccccc".into(), title: "Shared Track".into(), artist: "Official".into(), duration_sec: 240, thumb_url: None, source: "YOUTUBE" },
            TrackDto { id: "ddddddddddd".into(), title: "YTM Track".into(), artist: "Artist".into(), duration_sec: 180, thumb_url: None, source: "YOUTUBE" },
        ];
        let merged = merge_interleaved_tracks(ytm, yt, 10);
        let ids: Vec<&str> = merged.iter().map(|t| t.id.as_str()).collect();
        assert_eq!(ids, vec!["ccccccccccc", "aaaaaaaaaaa", "ddddddddddd"]);
    }

    #[test]
    fn discord_rpc_encodes_ipc_frame_and_listening_activity() {
        let act = discord_rpc::build_listening_activity_payload(
            4242,
            "Chạy Ngay Đi",
            "Sơn Tùng M-TP",
            Some("https://i.ytimg.com/vi/32sYGCOYJUM/hqdefault.jpg"),
            true,
            Some(1700000000),
            Some(1700000240),
            "n1",
        );
        assert_eq!(act["cmd"], "SET_ACTIVITY");
        assert_eq!(act["args"]["activity"]["type"], 2);
        assert_eq!(act["args"]["activity"]["details"], "Chạy Ngay Đi");
        assert_eq!(act["args"]["activity"]["timestamps"]["end"], 1700000240);

        let frame = discord_rpc::encode_ipc_frame(1, &act);
        let op = u32::from_le_bytes([frame[0], frame[1], frame[2], frame[3]]);
        let len = u32::from_le_bytes([frame[4], frame[5], frame[6], frame[7]]) as usize;
        assert_eq!(op, 1);
        assert_eq!(len + 8, frame.len());

        let cleared = discord_rpc::build_listening_activity_payload(4242, "", "", None, false, None, None, "n2");
        assert!(cleared["args"]["activity"].is_null());
    }

    #[test]
    fn extracts_visitor_data_and_yt_initial_data_for_403_fallback() {
        let sw = r#")]}'
[["CgtXb3dmN3ZtN0RjQSiEnsrZBjIKCgJWThIEGgAg",12345]]"#;
        assert_eq!(
            extract_visitor_data_from_sw_js(sw).as_deref(),
            Some("CgtXb3dmN3ZtN0RjQSiEnsrZBjIKCgJWThIEGgAg")
        );
        let html = r#"<html><script>var ytInitialData = {"contents":{"nested":{"title":"a}b"}}};</script></html>"#;
        let parsed = extract_yt_initial_data(html).expect("must extract ytInitialData JSON");
        assert_eq!(parsed["contents"]["nested"]["title"], "a}b");
    }

    #[test]
    fn shift_left_web_playback_suite_passes() {
        let status = std::process::Command::new("node")
            .arg("../shift_left_web_test.mjs")
            .status()
            .expect("node runtime must be available to run shift_left_web_test.mjs");
        assert!(status.success(), "shift_left_web_test.mjs failed");
    }
}
