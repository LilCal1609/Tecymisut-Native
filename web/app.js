// Tecymisut Web / iOS PWA + Windows Desktop (Tauri v2)
// Chung tài khoản Google + Supabase library_backups với bản Android Native

const SUPABASE_URL = 'https://ykekybcmliysyvqfyytx.supabase.co';
const SUPABASE_KEY = 'sb_publishable_WsvPSq1B93IpX_wMdnXKyA_ZiQ2vkqT';
const IS_TAURI = Boolean(window.__TAURI_INTERNALS__ || window.__TAURI__);
const tauriInvoke = () => window.__TAURI_INTERNALS__?.invoke || window.__TAURI__?.core?.invoke;

const GENRE_QUERIES = {
  'New Wave': ['Kiddi Lil Liem', 'Hoo Eren nhạc'],
  'Cloud Rap': ['Lil Liem Kiddi cloud rap', 'Eren Hoo Dangrangto'],
  'V-Pop': ['V-Pop hit mới nhất'],
  'Hip-Hop': ['Rap Việt underground hip hop'],
  'K-Pop': ['K-Pop top songs'],
  'Indie': ['Indie Việt chill'],
};

const MOODS = [
  { title: 'Đêm muộn', query: 'Lil Liem Kiddi chill đêm khuya', color: '#1D2D44' },
  { title: 'Buồn', query: 'nhạc Việt buồn chill ballad', color: '#3A2338' },
  { title: 'Gaming', query: 'Phonk EDM gaming bass', color: '#1E3A34' },
  { title: 'Lãng mạn', query: 'R&B Việt tình yêu chill', color: '#4A2535' },
  { title: 'Tập trung', query: 'Lo-Fi chill study beats', color: '#233746' },
  { title: 'Party', query: 'Vinahouse hip hop quẩy', color: '#43301D' },
];

const PIPED_INSTANCES = [
  'https://api.piped.private.coffee',
];

// ---- Helpers bảo mật (SHA-256 + PKCE S256) ----
const safeKey = (k) => String(k || 'guest').replace(/[^a-zA-Z0-9_-]/g, '_');

async function sha256B64Url(str) {
  const buf = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(str));
  return btoa(String.fromCharCode(...new Uint8Array(buf)))
    .replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
}

async function hashPin(pin, salt) {
  let s = `${salt}:${pin}:tecymisut`;
  for (let i = 0; i < 400; i++) s = await sha256B64Url(s);
  return s;
}

function genRandom(len = 64) {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~';
  const arr = new Uint8Array(len);
  crypto.getRandomValues(arr);
  return Array.from(arr, (b) => chars[b % chars.length]).join('');
}

// ---- Trạng thái ứng dụng ----
let authState = loadAuth();
let accountKey = authState.session?.userId || 'guest';
let library = loadLibrary(accountKey);
let serverRootCache = {};
let cloudPulled = false;
let unlocked = !hasPin(accountKey);
let pinBuffer = '';
let pinError = '';

const ui = {
  tab: 'home',
  libFilter: 'liked',
  recapPeriod: 'month',
  recapOpen: false,
  playerOpen: false,
  lyricsMode: false,
  searchQuery: '',
  searchResults: [],
  searchLoading: false,
  homeTracks: [],
  homeLoading: false,
  syncStatus: 'idle',
  authError: '',
  authBusy: false,
  desktopUpdate: null,
};

const player = {
  queue: [],
  index: -1,
  track: null,
  playing: false,
  posMs: 0,
  durMs: 0,
  lyrics: null,
  lyricsLoading: false,
  activeLine: -1,
  listenMs: 0,
  lastTick: 0,
  completedRun: false,
};

let ytPlayer = null;
let ytReady = false;
let pendingVideoId = null;
const localAudio = document.getElementById('local-audio');
const localFilesMap = new Map();

// ---- Lưu trữ tách riêng theo từng tài khoản ----
function loadAuth() {
  try { return JSON.parse(localStorage.getItem('tecymisut_auth_v1') || '{}'); } catch { return {}; }
}
function saveAuth() {
  localStorage.setItem('tecymisut_auth_v1', JSON.stringify(authState));
}
function defaultLibrary() {
  return {
    liked: [], disliked: [], recent: [], searchHistory: [], listenEvents: [],
    profile: { name: 'Cal', avatarPath: null, selectedGenres: ['New Wave', 'Cloud Rap'], onboardingDone: true, uiStyle: 'DEFAULT', joinedAtMs: Date.now() },
  };
}
function loadLibrary(key) {
  try {
    const raw = localStorage.getItem(`tecymisut_lib_${safeKey(key)}`);
    return raw ? { ...defaultLibrary(), ...JSON.parse(raw) } : defaultLibrary();
  } catch { return defaultLibrary(); }
}
function saveLibrary(triggerCloud = true) {
  localStorage.setItem(`tecymisut_lib_${safeKey(accountKey)}`, JSON.stringify(library));
  document.body.classList.toggle('glass', library.profile?.uiStyle === 'LIQUID_GLASS');
  if (triggerCloud && authState.session && cloudPulled) scheduleCloudUpload();
}

// ---- PIN bảo vệ tài khoản ----
function pinStoreKey(k) { return `tecymisut_pin_${safeKey(k)}`; }
function hasPin(k) { return Boolean(localStorage.getItem(pinStoreKey(k))); }
async function setAccountPin(pin) {
  const salt = genRandom(16);
  const hash = await hashPin(pin, salt);
  localStorage.setItem(pinStoreKey(accountKey), JSON.stringify({ salt, hash, fails: 0, until: 0 }));
}
function clearAccountPin() { localStorage.removeItem(pinStoreKey(accountKey)); }
async function verifyAccountPin(pin) {
  const rec = JSON.parse(localStorage.getItem(pinStoreKey(accountKey)) || 'null');
  if (!rec) return { ok: true };
  if (rec.until > Date.now()) return { ok: false, msg: `Thử lại sau ${Math.ceil((rec.until - Date.now()) / 1000)}s` };
  const h = await hashPin(pin, rec.salt);
  if (h === rec.hash) {
    rec.fails = 0; rec.until = 0;
    localStorage.setItem(pinStoreKey(accountKey), JSON.stringify(rec));
    return { ok: true };
  }
  rec.fails = (rec.fails || 0) + 1;
  if (rec.fails >= 5) { rec.fails = 0; rec.until = Date.now() + 30000; }
  localStorage.setItem(pinStoreKey(accountKey), JSON.stringify(rec));
  return { ok: false, msg: rec.until > Date.now() ? 'Khoá tạm 30 giây' : `Sai PIN (còn ${5 - rec.fails} lần)` };
}

// ---- Supabase Google PKCE + Tự đồng bộ library_backups ----
async function startGoogleLogin() {
  ui.authBusy = true; ui.authError = ''; render();
  try {
    const verifier = genRandom(64);
    const challenge = await sha256B64Url(verifier);
    sessionStorage.setItem('tecymisut_pkce_verifier', verifier);
    const redirect = IS_TAURI
      ? 'http://127.0.0.1:43821/auth-callback'
      : `${window.location.origin}${window.location.pathname}`;
    const url = `${SUPABASE_URL}/auth/v1/authorize?provider=google&redirect_to=${encodeURIComponent(redirect)}&code_challenge=${challenge}&code_challenge_method=S256`;
    if (IS_TAURI) {
      const invoke = window.__TAURI_INTERNALS__?.invoke || window.__TAURI__?.core?.invoke;
      const code = await invoke('start_google_oauth', { authUrl: url });
      await exchangeCode(code, verifier);
    } else {
      window.location.href = url;
    }
  } catch (e) {
    ui.authBusy = false;
    ui.authError = String(e?.message || e || 'Không đăng nhập được Google');
    render();
  }
}

async function exchangeCode(code, verifier) {
  const res = await fetch(`${SUPABASE_URL}/auth/v1/token?grant_type=pkce`, {
    method: 'POST',
    headers: { apikey: SUPABASE_KEY, 'Content-Type': 'application/json' },
    body: JSON.stringify({ auth_code: code, code_verifier: verifier }),
  });
  const data = await res.json();
  if (!res.ok || !data.access_token) throw new Error(data.error_description || data.msg || 'Lỗi xác thực Google');
  const u = data.user || {};
  const meta = u.user_metadata || {};
  authState = {
    guest: false,
    session: {
      userId: u.id,
      email: u.email || '',
      displayName: meta.full_name || meta.name || (u.email || '').split('@')[0] || 'Cal',
      avatarUrl: meta.avatar_url || meta.picture || null,
      accessToken: data.access_token,
      refreshToken: data.refresh_token,
      expiresAtSec: data.expires_at || Math.floor(Date.now() / 1000) + 3500,
    },
  };
  saveAuth();
  accountKey = authState.session.userId;
  library = loadLibrary(accountKey);
  if (library.profile.name === 'Cal' && authState.session.displayName) library.profile.name = authState.session.displayName;
  if (!library.profile.avatarPath && authState.session.avatarUrl) library.profile.avatarPath = authState.session.avatarUrl;
  unlocked = !hasPin(accountKey);
  ui.authBusy = false;
  saveLibrary(false);
  render();
  await pullAndSyncCloud();
}

async function ensureToken() {
  const s = authState.session;
  if (!s) return null;
  if (Date.now() / 1000 < (s.expiresAtSec || 0) - 120) return s;
  const res = await fetch(`${SUPABASE_URL}/auth/v1/token?grant_type=refresh_token`, {
    method: 'POST',
    headers: { apikey: SUPABASE_KEY, 'Content-Type': 'application/json' },
    body: JSON.stringify({ refresh_token: s.refreshToken }),
  });
  if (res.status === 400 || res.status === 401 || res.status === 403) {
    signOut(false); return null;
  }
  const data = await res.json();
  if (res.ok && data.access_token) {
    s.accessToken = data.access_token;
    s.refreshToken = data.refresh_token || s.refreshToken;
    s.expiresAtSec = data.expires_at || Math.floor(Date.now() / 1000) + 3500;
    saveAuth();
  }
  return s;
}

async function pullAndSyncCloud() {
  const s = await ensureToken();
  if (!s) return;
  ui.syncStatus = 'syncing'; render();
  try {
    const res = await fetch(`${SUPABASE_URL}/rest/v1/library_backups?select=data,updated_at&user_id=eq.${s.userId}`, {
      headers: { apikey: SUPABASE_KEY, Authorization: `Bearer ${s.accessToken}` },
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const rows = await res.json();
    if (rows?.[0]?.data) {
      serverRootCache = rows[0].data;
      mergeCloudBackup(rows[0].data);
    }
    cloudPulled = true;
    await uploadCloudBackup();
    ui.syncStatus = 'synced';
  } catch {
    ui.syncStatus = 'error';
  }
  render();
}

function mergeCloudBackup(root) {
  const nat = root.native || {};
  const map = new Map();
  for (const row of root.tracks || []) {
    if (row?.[0]) map.set(row[0], { id: row[0], title: row[1] || '', artist: row[2] || '', durationSec: row[4] || 0, thumbUrl: row[5] || null, source: 'YOUTUBE' });
  }
  const zyxLiked = (root.liked || []).map((r) => map.get(r?.[0])).filter(Boolean);
  const zyxEvents = (root.history || []).map((r) => {
    const t = map.get(r?.[0]);
    if (!t) return null;
    const secs = r[6] ?? Math.max(t.durationSec || 180, 180);
    return { trackId: t.id, title: t.title, artist: t.artist, thumbUrl: t.thumbUrl, timestampMs: r[1] || 0, listenedSec: secs, completed: true };
  }).filter(Boolean);

  const uniqBy = (arr, fn) => { const s = new Set(); return arr.filter((x) => { const k = fn(x); if (!k || s.has(k)) return false; s.add(k); return true; }); };
  const disliked = uniqBy([...(library.disliked || []), ...(nat.disliked || [])], (t) => t.id);
  const disSet = new Set(disliked.map((t) => t.id));
  library.disliked = disliked;
  library.liked = uniqBy([...(library.liked || []), ...(nat.liked || []), ...zyxLiked], (t) => t.id).filter((t) => !disSet.has(t.id));
  library.recent = uniqBy([...(library.recent || []), ...(nat.recent || [])], (t) => t.id).filter((t) => !disSet.has(t.id)).slice(0, 40);
  library.listenEvents = uniqBy([...(library.listenEvents || []), ...(nat.listenEvents || []), ...zyxEvents], (e) => `${e.trackId}:${e.timestampMs}`)
    .sort((a, b) => (b.timestampMs || 0) - (a.timestampMs || 0)).slice(0, 5000);
  if (nat.profile) {
    library.profile = {
      ...library.profile,
      name: library.profile.name === 'Cal' && nat.profile.name ? nat.profile.name : library.profile.name,
      avatarPath: library.profile.avatarPath || nat.profile.avatarPath || authState.session?.avatarUrl || null,
      selectedGenres: uniqBy([...(library.profile.selectedGenres || []), ...(nat.profile.selectedGenres || [])], (x) => x),
      uiStyle: library.profile.uiStyle === 'DEFAULT' && nat.profile.uiStyle ? nat.profile.uiStyle : library.profile.uiStyle,
    };
  }
  saveLibrary(false);
}

let uploadTimer = null;
function scheduleCloudUpload() {
  clearTimeout(uploadTimer);
  uploadTimer = setTimeout(() => uploadCloudBackup().catch(() => {}), 10000);
}

async function uploadCloudBackup() {
  const s = await ensureToken();
  if (!s || !cloudPulled) return;
  const merged = { ...serverRootCache, native: library };
  const res = await fetch(`${SUPABASE_URL}/rest/v1/library_backups?on_conflict=user_id`, {
    method: 'POST',
    headers: {
      apikey: SUPABASE_KEY,
      Authorization: `Bearer ${s.accessToken}`,
      'Content-Type': 'application/json',
      Prefer: 'resolution=merge-duplicates,return=minimal',
    },
    body: JSON.stringify({ data: merged, updated_at: new Date().toISOString() }),
  });
  if (res.ok) serverRootCache = merged;
}

async function signOut(globalAll = false) {
  const old = authState.session;
  authState = { guest: true, session: null };
  saveAuth();
  accountKey = 'guest';
  library = loadLibrary('guest');
  cloudPulled = false;
  serverRootCache = {};
  unlocked = !hasPin('guest');
  saveLibrary(false);
  render();
  if (old) {
    fetch(`${SUPABASE_URL}/auth/v1/logout?scope=${globalAll ? 'global' : 'local'}`, {
      method: 'POST',
      headers: { apikey: SUPABASE_KEY, Authorization: `Bearer ${old.accessToken}` },
    }).catch(() => {});
  }
}

// ---- Tìm kiếm YouTube Music (Tauri native Rust hoặc Piped CORS cho Web/iOS) ----
async function searchSongs(query) {
  if (IS_TAURI) {
    const invoke = window.__TAURI_INTERNALS__?.invoke || window.__TAURI__?.core?.invoke;
    const rows = await invoke('yt_search', { query });
    if (Array.isArray(rows) && rows.length) return rows;
  }
  for (const base of PIPED_INSTANCES) {
    try {
      const r = await fetch(`${base}/search?q=${encodeURIComponent(query)}&filter=music_songs`);
      if (!r.ok) continue;
      const d = await r.json();
      const items = (d.items || []).map((x) => {
        const id = (x.url || '').split('v=')[1]?.slice(0, 11);
        if (!id) return null;
        return { id, title: x.title || '', artist: x.uploaderName || 'YouTube Music', durationSec: x.duration || 0, thumbUrl: x.thumbnail || `https://i.ytimg.com/vi/${id}/hqdefault.jpg`, source: 'YOUTUBE' };
      }).filter(Boolean);
      if (items.length) return items;
    } catch {}
  }
  return [];
}

// ---- Trình phát nhạc (YouTube IFrame + Local Audio) & Đếm lượt nghe trọn bài ----
window.onYouTubeIframeAPIReady = () => {
  ytPlayer = new YT.Player('yt-host', {
    height: '1', width: '1',
    playerVars: { autoplay: 1, playsinline: 1, controls: 0 },
    events: {
      onReady: () => {
        ytReady = true;
        if (pendingVideoId && ytPlayer?.loadVideoById) {
          ytPlayer.loadVideoById(pendingVideoId);
          pendingVideoId = null;
        }
      },
      onStateChange: (e) => {
        if (e.data === YT.PlayerState.PLAYING) {
          player.playing = true; player.lastTick = performance.now(); renderMiniAndControls();
        } else if (e.data === YT.PlayerState.PAUSED) {
          flushTick(); player.playing = false; renderMiniAndControls();
        } else if (e.data === YT.PlayerState.ENDED) {
          flushListenSession(true);
          nextTrack();
        }
      },
    },
  });
};

localAudio.addEventListener('ended', () => { flushListenSession(true); nextTrack(); });
localAudio.addEventListener('play', () => { player.playing = true; player.lastTick = performance.now(); renderMiniAndControls(); });
localAudio.addEventListener('pause', () => { flushTick(); player.playing = false; renderMiniAndControls(); });

function flushTick() {
  if (player.lastTick > 0) {
    player.listenMs += Math.min(2000, performance.now() - player.lastTick);
    player.lastTick = 0;
  }
}

function flushListenSession(endedNaturally = false) {
  flushTick();
  const t = player.track;
  const secs = Math.floor(player.listenMs / 1000);
  player.listenMs = 0;
  if (!t) return;
  const durSec = Math.floor((player.durMs || (t.durationSec || 0) * 1000) / 1000);
  const completed = !player.completedRun && (
    (endedNaturally && (durSec < 15 || secs >= Math.floor(durSec * 0.5))) ||
    (durSec >= 15 && secs >= Math.floor(durSec * 0.85))
  );
  if (completed) player.completedRun = true;
  if (completed || secs >= 5) {
    library.listenEvents.unshift({
      trackId: t.id, title: t.title, artist: t.artist, thumbUrl: t.thumbUrl,
      timestampMs: Date.now(), listenedSec: secs, completed,
    });
    library.listenEvents = library.listenEvents.slice(0, 5000);
    saveLibrary(true);
  }
}

function playTrack(track, list = [track]) {
  flushListenSession(false);
  const dis = new Set((library.disliked || []).map((x) => x.id));
  const queue = list.filter((x) => x.id === track.id || !dis.has(x.id));
  player.queue = queue.length ? queue : [track];
  player.index = Math.max(0, player.queue.findIndex((x) => x.id === track.id));
  player.track = track;
  player.posMs = 0;
  player.durMs = (track.durationSec || 0) * 1000;
  player.listenMs = 0;
  player.completedRun = false;
  player.activeLine = -1;

  library.recent = [track, ...(library.recent || []).filter((x) => x.id !== track.id)].slice(0, 40);
  saveLibrary(true);
  fetchLyrics(track);

  if (track.source === 'LOCAL') {
    if (ytReady && ytPlayer?.pauseVideo) ytPlayer.pauseVideo();
    localAudio.src = localFilesMap.get(track.id) || '';
    localAudio.play().catch(() => {});
  } else {
    localAudio.pause();
    if (ytReady && ytPlayer?.loadVideoById) {
      pendingVideoId = null;
      ytPlayer.loadVideoById(track.id);
    } else {
      pendingVideoId = track.id;
    }
  }
  render();
}

function togglePlay() {
  if (!player.track) return;
  if (player.track.source === 'LOCAL') {
    if (localAudio.paused) localAudio.play(); else localAudio.pause();
  } else if (ytReady && ytPlayer) {
    if (player.playing) ytPlayer.pauseVideo(); else ytPlayer.playVideo();
  }
}

function nextTrack() {
  if (!player.queue.length) return;
  const idx = (player.index + 1) % player.queue.length;
  playTrack(player.queue[idx], player.queue);
}
function prevTrack() {
  if (!player.queue.length) return;
  const idx = (player.index - 1 + player.queue.length) % player.queue.length;
  playTrack(player.queue[idx], player.queue);
}
function seekToMs(ms) {
  player.posMs = Math.max(0, ms);
  if (player.track?.source === 'LOCAL') localAudio.currentTime = ms / 1000;
  else if (ytReady && ytPlayer?.seekTo) ytPlayer.seekTo(ms / 1000, true);
}

// ---- LRCLIB Synced Lyrics + 60-120fps Karaoke Sweep ----
async function fetchLyrics(track) {
  player.lyrics = null; player.lyricsLoading = true; render();
  try {
    const clean = track.title.replace(/\(.*?\)|\[.*?\]/g, '').trim();
    const res = await fetch(`https://lrclib.net/api/search?q=${encodeURIComponent(`${clean} ${track.artist}`)}`);
    const arr = await res.json();
    const best = arr.find((x) => x.syncedLyrics) || arr.find((x) => x.plainLyrics);
    if (player.track?.id !== track.id) return;
    if (best?.syncedLyrics) {
      player.lyrics = { synced: true, lines: parseLrc(best.syncedLyrics) };
    } else if (best?.plainLyrics) {
      player.lyrics = { synced: false, lines: best.plainLyrics.split('\n').filter(Boolean).map((t) => ({ timeMs: -1, text: t })) };
    }
  } catch {}
  player.lyricsLoading = false;
  render();
}

function parseLrc(raw) {
  const out = [];
  for (const line of raw.split('\n')) {
    const text = line.replace(/\[\d+:\d+(?:\.\d+)?\]/g, '').trim();
    if (!text) continue;
    for (const m of line.matchAll(/\[(\d+):(\d+)(?:\.(\d+))?\]/g)) {
      const ms = Number(m[1]) * 60000 + Number(m[2]) * 1000 + Number((m[3] || '0').padEnd(3, '0').slice(0, 3));
      out.push({ timeMs: ms, text });
    }
  }
  return out.sort((a, b) => a.timeMs - b.timeMs);
}

// Vòng lặp 60-120fps cập nhật thanh tiến trình & tô sáng từng chữ karaoke mượt mà
function animationLoop() {
  if (player.playing && player.track) {
    const now = performance.now();
    if (player.lastTick > 0) {
      player.listenMs += Math.min(250, now - player.lastTick);
    }
    player.lastTick = now;

    if (player.track.source === 'LOCAL') {
      player.posMs = (localAudio.currentTime || 0) * 1000;
      player.durMs = (localAudio.duration || player.track.durationSec || 0) * 1000;
    } else if (ytReady && ytPlayer?.getCurrentTime) {
      player.posMs = (ytPlayer.getCurrentTime() || 0) * 1000;
      const d = ytPlayer.getDuration?.() || 0;
      if (d > 0) player.durMs = d * 1000;
    }

    const bar = document.getElementById('mini-progress');
    if (bar && player.durMs > 0) bar.style.width = `${Math.min(100, (player.posMs / player.durMs) * 100)}%`;
    const seek = document.getElementById('full-seek');
    if (seek && player.durMs > 0) {
      seek.max = Math.floor(player.durMs);
      seek.value = Math.floor(player.posMs);
    }
    const curEl = document.getElementById('full-cur');
    if (curEl) curEl.textContent = fmtDur(player.posMs / 1000);

    // Cập nhật từng chữ karaoke & trượt dòng chậm mượt khi đang mở Lyrics
    if (ui.playerOpen && ui.lyricsMode && player.lyrics?.synced) {
      updateKaraokeDom(player.posMs);
    }
  }
  requestAnimationFrame(animationLoop);
}
requestAnimationFrame(animationLoop);

function updateKaraokeDom(posMs) {
  const lines = player.lyrics.lines;
  let active = -1;
  for (let i = 0; i < lines.length; i++) {
    if (lines[i].timeMs <= posMs) active = i; else break;
  }
  const stage = document.getElementById('lyrics-stage');
  if (!stage) return;

  if (active !== player.activeLine) {
    player.activeLine = active;
    const nodes = stage.querySelectorAll('.lyric-line');
    nodes.forEach((el, idx) => {
      el.classList.remove('active', 'near', 'far', 'past');
      const d = Math.abs(idx - active);
      if (idx === active) el.classList.add('active');
      else if (idx < active) el.classList.add('past');
      else if (d === 1) el.classList.add('near');
      else el.classList.add('far');
      if (idx !== active) {
        el.querySelectorAll('.lyric-word').forEach((w) => { w.style.color = ''; });
      }
    });
    const target = nodes[active];
    if (target) {
      // Trượt từ từ êm dịu đặt câu đang hát ở 24% phía trên khung hình
      const top = Math.max(0, target.offsetTop - stage.clientHeight * 0.24);
      smoothScrollTo(stage, top, 680);
    }
  }

  if (active >= 0) {
    const lineEl = stage.querySelectorAll('.lyric-line')[active];
    if (!lineEl) return;
    const start = lines[active].timeMs;
    const nextStart = lines[active + 1]?.timeMs ?? (start + 4200);
    const dur = Math.max(1400, Math.min(7500, nextStart - start));
    const prog = Math.max(0, Math.min(1, (posMs - start) / (dur * 0.88)));
    const words = lineEl.querySelectorAll('.lyric-word');
    const total = Math.max(1, words.length);
    words.forEach((w, idx) => {
      const s = idx / total;
      const e = (idx + 1) / total;
      const lit = Math.max(0, Math.min(1, (prog - s) / Math.max(0.08, e - s)));
      const alpha = (0.28 + 0.72 * lit).toFixed(2);
      w.style.color = `rgba(255,255,255,${alpha})`;
    });
  }
}

let scrollAnimId = 0;
function smoothScrollTo(el, targetTop, durationMs) {
  cancelAnimationFrame(scrollAnimId);
  const startTop = el.scrollTop;
  const diff = targetTop - startTop;
  const t0 = performance.now();
  const ease = (t) => (t < 0.5 ? 2 * t * t : 1 - Math.pow(-2 * t + 2, 2) / 2);
  const step = (now) => {
    const p = Math.min(1, (now - t0) / durationMs);
    el.scrollTop = startTop + diff * ease(p);
    if (p < 1) scrollAnimId = requestAnimationFrame(step);
  };
  scrollAnimId = requestAnimationFrame(step);
}

// ---- Tiện ích ----
const fmtDur = (sec) => {
  const s = Math.max(0, Math.floor(sec || 0));
  return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, '0')}`;
};
const fmtTotal = (sec) => {
  const s = Math.max(0, Math.floor(sec || 0));
  const h = Math.floor(s / 3600), m = Math.floor((s % 3600) / 60);
  return h > 0 ? `${h}g ${m}p` : m > 0 ? `${m} phút` : `${s} giây`;
};
const esc = (s) => String(s || '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const playCountOf = (id) => (library.listenEvents || []).filter((e) => e.completed && e.trackId === id).length;

function toggleLike(t) {
  const has = library.liked.some((x) => x.id === t.id);
  library.liked = has ? library.liked.filter((x) => x.id !== t.id) : [t, ...library.liked];
  if (!has) library.disliked = library.disliked.filter((x) => x.id !== t.id);
  saveLibrary(true); render();
}
function dislikeTrack(t) {
  if (!library.disliked.some((x) => x.id === t.id)) library.disliked.unshift(t);
  library.liked = library.liked.filter((x) => x.id !== t.id);
  library.recent = library.recent.filter((x) => x.id !== t.id);
  saveLibrary(true);
  if (player.track?.id === t.id) nextTrack();
  render();
}

function buildRecap(period) {
  const now = new Date();
  const events = (library.listenEvents || []).filter((e) => {
    if (period === 'all') return true;
    const d = new Date(e.timestampMs || 0);
    if (period === 'year') return d.getFullYear() === now.getFullYear();
    return d.getFullYear() === now.getFullYear() && d.getMonth() === now.getMonth();
  });
  const byTrack = new Map();
  for (const e of events) {
    const cur = byTrack.get(e.trackId) || { ...e, playCount: 0, totalSec: 0 };
    if (e.completed) cur.playCount++;
    cur.totalSec += e.listenedSec || 0;
    byTrack.set(e.trackId, cur);
  }
  const top = [...byTrack.values()].filter((x) => x.playCount > 0).sort((a, b) => b.playCount - a.playCount || b.totalSec - a.totalSec);
  return {
    totalSec: events.reduce((a, b) => a + (b.listenedSec || 0), 0),
    totalPlays: events.filter((e) => e.completed).length,
    top: top.slice(0, 10),
  };
}

// ---- Render UI ----
function renderMiniAndControls() {
  const btn = document.getElementById('mini-play');
  if (btn) btn.textContent = player.playing ? '❚❚' : '▶';
  const fbtn = document.getElementById('full-play');
  if (fbtn) fbtn.textContent = player.playing ? '❚❚' : '▶';
}

function render() {
  document.body.classList.toggle('glass', library.profile?.uiStyle === 'LIQUID_GLASS');
  const root = document.getElementById('app');

  if (!authState.session && !authState.guest) {
    root.innerHTML = `
      <div class="gate">
        <div></div>
        <div>
          <div style="font-size:12px;font-weight:800;letter-spacing:2.4px;color:var(--accent)">TECYMISUT</div>
          <h1 style="font-size:30px;margin:10px 0">Nghe nhạc siêu mượt,<br/>đồng bộ mọi thiết bị</h1>
          <p style="color:var(--muted);font-size:14px;max-width:340px;margin:0 auto">
            Đăng nhập Google để tự tải bài thích, lịch sử nghe & Recap từ Supabase trên Android, iOS và Windows.
          </p>
        </div>
        <div style="width:100%;max-width:360px">
          ${ui.authError ? `<div style="color:#ff7a7a;font-size:13px;margin-bottom:10px">${esc(ui.authError)}</div>` : ''}
          <button class="pill-btn" id="btn-gg" style="width:100%;justify-content:center;padding:15px;background:#fff;color:#000;font-size:15px">
            ${ui.authBusy ? 'Đang kết nối Google...' : 'G · Tiếp tục với Google'}
          </button>
          <button class="icon-btn" id="btn-guest" style="width:100%;margin-top:10px;font-size:13px;color:var(--muted)">Dùng không cần tài khoản</button>
        </div>
      </div>`;
    document.getElementById('btn-gg').onclick = startGoogleLogin;
    document.getElementById('btn-guest').onclick = () => { authState.guest = true; saveAuth(); render(); };
    return;
  }

  if (!unlocked) {
    root.innerHTML = `
      <div class="gate">
        <div>
          <div style="font-size:20px;font-weight:800">Mở khoá ${esc(library.profile.name)}</div>
          <div style="color:var(--muted);font-size:13px;margin-top:4px">Nhập mã PIN bảo vệ tài khoản (4–6 số)</div>
          <div class="pin-dots">${Array.from({ length: 6 }, (_, i) => `<div class="pin-dot ${i < pinBuffer.length ? 'on' : ''}"></div>`).join('')}</div>
          <div style="color:#ff7a7a;font-size:13px;min-height:18px">${esc(pinError)}</div>
        </div>
        <div class="pin-pad">
          ${['1','2','3','4','5','6','7','8','9','OK','0','⌫'].map((k) => `<button class="pin-key" data-k="${k}">${k}</button>`).join('')}
        </div>
        <button class="icon-btn" id="btn-lock-out" style="width:auto;font-size:13px;color:var(--muted)">Đổi tài khoản / Đăng xuất</button>
      </div>`;
    root.querySelectorAll('.pin-key').forEach((b) => {
      b.onclick = async () => {
        const k = b.dataset.k;
        if (k === '⌫') { pinBuffer = pinBuffer.slice(0, -1); pinError = ''; render(); }
        else if (k === 'OK') {
          if (pinBuffer.length < 4) return;
          const r = await verifyAccountPin(pinBuffer);
          if (r.ok) { unlocked = true; pinBuffer = ''; pinError = ''; render(); }
          else { pinBuffer = ''; pinError = r.msg; render(); }
        } else if (pinBuffer.length < 6) { pinBuffer += k; pinError = ''; render(); }
      };
    });
    document.getElementById('btn-lock-out').onclick = () => signOut(false);
    return;
  }

  const disSet = new Set((library.disliked || []).map((x) => x.id));
  const likedSet = new Set((library.liked || []).map((x) => x.id));

  let mainHtml = '';
  if (ui.tab === 'home') {
    const hero = player.track || ui.homeTracks[0] || library.recent[0];
    const top5 = buildRecap('all').top.slice(0, 5);
    mainHtml = `
      <div class="hero" id="hero-card">
        ${hero?.thumbUrl ? `<img class="bg" src="${esc(hero.thumbUrl)}" />` : ''}
        <div class="shade"></div>
        <div class="row between">
          <div>
            <div style="font-size:21px;font-weight:800">Xin chào, ${esc(library.profile.name)}</div>
            <div style="font-size:12px;color:rgba(255,255,255,0.7)">${IS_TAURI ? 'Tecymisut Windows' : 'Tecymisut Web / iOS'}</div>
          </div>
          <div class="avatar" id="open-prof" style="width:38px;height:38px;cursor:pointer">
            ${library.profile.avatarPath ? `<img src="${esc(library.profile.avatarPath)}"/>` : esc(library.profile.name[0] || 'T')}
          </div>
        </div>
        ${hero ? `
          <div>
            <div style="font-size:12px;font-weight:700;color:var(--accent)">${player.track ? 'Đang phát' : 'Đề xuất New Wave / Cloud Rap'}</div>
            <div style="font-size:20px;font-weight:800;margin:2px 0 10px">${esc(hero.title)} - ${esc(hero.artist)}</div>
            <button class="pill-btn" id="hero-play">${player.track && player.playing ? '❚❚ Tạm dừng' : '▶ Phát ngay'}</button>
          </div>` : ''}
      </div>
      <div class="sec-title">Phát gần đây</div>
      <div class="h-scroll">
        ${library.liked.length ? `
          <div class="q-card" id="play-liked-card">
            <div class="q-art liked">♥</div>
            <div class="trunc" style="font-weight:700;font-size:13px">Đã thích</div>
            <div class="track-sub">${library.liked.length} bài hát</div>
          </div>` : ''}
        ${(library.recent || []).slice(0, 12).map((t, i) => `
          <div class="q-card" data-rec="${i}">
            <div class="q-art">${t.thumbUrl ? `<img src="${esc(t.thumbUrl)}"/>` : '♪'}</div>
            <div class="trunc" style="font-weight:700;font-size:13px;color:${t.id === player.track?.id ? 'var(--accent)' : '#fff'}">${esc(t.title)}</div>
            <div class="track-sub trunc">${esc(t.artist)}</div>
          </div>`).join('')}
      </div>
      ${top5.length ? `
        <div class="sec-title">Nghe nhiều nhất</div>
        ${top5.map((s, i) => `
          <div class="track-row" data-top="${i}">
            <div style="width:22px;font-weight:800;color:${i < 3 ? 'var(--accent)' : 'var(--muted)'}">${i + 1}</div>
            <div class="track-art">${s.thumbUrl ? `<img src="${esc(s.thumbUrl)}"/>` : '♪'}</div>
            <div class="grow"><div class="track-title trunc">${esc(s.title)}</div><div class="track-sub trunc">${esc(s.artist)} · ${s.playCount} lượt</div></div>
          </div>`).join('')}` : ''}
      <div class="sec-title">Dành cho gu New Wave & Cloud Rap Việt</div>
      ${ui.homeLoading && !ui.homeTracks.length ? `<div style="color:var(--muted);padding:16px 0">Đang tải gợi ý Kiddi, Lil Liem, Hoo, Eren...</div>` : ''}
      ${ui.homeTracks.filter((t) => !disSet.has(t.id)).map((t, i) => trackRowHtml(t, likedSet.has(t.id), 'home', i)).join('')}
    `;
  } else if (ui.tab === 'search') {
    mainHtml = `
      <h2 style="margin:6px 0 12px">Tìm kiếm</h2>
      <form id="search-form"><input class="search-input" id="search-box" value="${esc(ui.searchQuery)}" placeholder="Tìm Kiddi, Lil Liem, Hoo, Eren..." /></form>
      ${ui.searchLoading ? `<div style="color:var(--muted);padding:18px 0">Đang tìm...</div>` : ''}
      ${ui.searchResults.length ? `
        <div class="sec-title">Kết quả</div>
        ${ui.searchResults.filter((t) => !disSet.has(t.id)).map((t, i) => trackRowHtml(t, likedSet.has(t.id), 'search', i)).join('')}
      ` : `
        <div class="sec-title">Tâm trạng và khoảnh khắc</div>
        <div class="mood-grid">
          ${MOODS.map((m, i) => `<div class="mood-tile" data-mood="${i}" style="background:linear-gradient(135deg,${m.color},#0d1016)">${esc(m.title)}</div>`).join('')}
        </div>
        <div class="sec-title">Dòng nhạc</div>
        <div class="mood-grid">
          ${Object.keys(GENRE_QUERIES).map((g) => `<div class="mood-tile" data-genre="${esc(g)}" style="background:linear-gradient(135deg,#1d352e,#141722)">${esc(g)}</div>`).join('')}
        </div>
      `}
    `;
  } else if (ui.tab === 'library') {
    const localList = [...localFilesMap.keys()].map((id) => library.recent.find((x) => x.id === id) || { id, title: id.replace('local:', ''), artist: 'Trên máy', source: 'LOCAL' });
    const list = ui.libFilter === 'liked' ? library.liked : ui.libFilter === 'recent' ? library.recent : localList;
    mainHtml = `
      <div class="row between" style="margin-bottom:10px">
        <h2 style="margin:4px 0">Thư viện</h2>
        <label class="pill-btn"><span>+ Mở nhạc máy</span><input type="file" id="pick-local" accept="audio/*" multiple hidden /></label>
      </div>
      <div class="bento-grid">
        <div class="card bento ${ui.libFilter === 'liked' ? 'active' : ''}" data-lf="liked"><div class="track-sub">Đã thích</div><div class="num">${library.liked.length}</div></div>
        <div class="card bento ${ui.libFilter === 'recent' ? 'active' : ''}" data-lf="recent"><div class="track-sub">Gần đây</div><div class="num">${library.recent.length}</div></div>
      </div>
      ${list.length ? list.map((t, i) => trackRowHtml(t, likedSet.has(t.id), 'lib', i)).join('') : `<div style="color:var(--muted);padding:20px 0">Chưa có bài hát nào.</div>`}
    `;
  } else {
    const recap = buildRecap(ui.recapPeriod);
    const totalSec = (library.listenEvents || []).reduce((a, b) => a + (b.listenedSec || 0), 0);
    const totalDone = (library.listenEvents || []).filter((e) => e.completed).length;
    const pinOn = hasPin(accountKey);
    mainHtml = `
      <h2 style="margin:4px 0 14px">Chào bạn, ${esc(library.profile.name)}!</h2>
      <div class="card" style="margin-bottom:12px">
        <div class="track-sub" style="letter-spacing:1.2px;font-weight:700">HỒ SƠ USR#${esc((authState.session?.userId || 'LOCAL').replace(/-/g, '').slice(0, 10).toUpperCase())}</div>
        <div class="row" style="margin-top:12px">
          <div class="avatar" style="width:68px;height:68px;font-size:24px">${library.profile.avatarPath ? `<img src="${esc(library.profile.avatarPath)}"/>` : esc(library.profile.name[0] || 'T')}</div>
          <div class="grow">
            <div style="font-size:20px;font-weight:800">${esc(library.profile.name)}</div>
            <div class="track-sub">${esc(authState.session?.email || 'Chế độ cục bộ')}</div>
          </div>
        </div>
      </div>
      <div class="card" style="margin-bottom:12px">
        <div class="row between">
          <div>
            <div style="font-size:32px;font-weight:800;color:var(--accent)">${fmtTotal(totalSec)}</div>
            <div class="track-sub">Tổng thời gian nghe · ${totalDone} lượt trọn bài</div>
          </div>
          <button class="pill-btn" id="btn-recap">${ui.recapOpen ? 'Ẩn Recap' : 'Xem Recap'}</button>
        </div>
        ${ui.recapOpen ? `
          <div class="row" style="margin-top:12px">
            ${[['month','Tháng này'],['year','Năm nay'],['all','Tất cả']].map(([k,l]) => `<button class="pill-btn ${ui.recapPeriod === k ? 'primary' : ''}" data-rp="${k}">${l}</button>`).join('')}
          </div>
          <div style="margin-top:10px">
            ${recap.top.length ? recap.top.map((s, i) => `<div class="row between" style="padding:6px 0"><span>#${i+1} ${esc(s.title)}</span><span class="track-sub">${s.playCount} lượt</span></div>`).join('') : '<div class="track-sub">Nghe trọn bài để hiện xếp hạng.</div>'}
          </div>` : ''}
      </div>
      <div class="card" style="margin-bottom:12px">
        <div style="font-weight:800;margin-bottom:8px">Chế độ giao diện</div>
        <div class="row">
          <button class="pill-btn ${library.profile.uiStyle !== 'LIQUID_GLASS' ? 'primary' : ''}" id="ui-oled">Mặc định (OLED)</button>
          <button class="pill-btn ${library.profile.uiStyle === 'LIQUID_GLASS' ? 'primary' : ''}" id="ui-glass">Liquid Glass</button>
        </div>
      </div>
      <div class="card" style="margin-bottom:12px">
        <div style="font-weight:800;margin-bottom:6px">Tài khoản & Bảo mật đa người dùng</div>
        <div class="track-sub" style="margin-bottom:10px">Dữ liệu tách riêng theo từng tài khoản · Đồng bộ Supabase: ${ui.syncStatus === 'synced' ? 'Đã đồng bộ' : ui.syncStatus === 'syncing' ? 'Đang đồng bộ...' : 'Sẵn sàng'}</div>
        <div class="row" style="flex-wrap:wrap">
          ${authState.session
            ? `<button class="pill-btn" id="btn-sync">Đồng bộ ngay</button><button class="pill-btn" id="btn-out">Đăng xuất</button><button class="pill-btn danger" id="btn-out-all">Đăng xuất mọi thiết bị</button>`
            : `<button class="pill-btn primary" id="btn-prof-gg">Đăng nhập Google</button>`}
          <button class="pill-btn" id="btn-pin-toggle">${pinOn ? 'Tắt khoá PIN' : 'Bật khoá PIN (4–6 số)'}</button>
        </div>
      </div>
    `;
  }

  root.innerHTML = `
    <div class="main-scroll">${mainHtml}</div>
    <div class="floating-dock">
      ${player.track ? `
        <div class="mini-player" id="mini-open">
          <div class="row" style="padding:8px 10px">
            <div class="track-art" style="width:42px;height:42px">${player.track.thumbUrl ? `<img src="${esc(player.track.thumbUrl)}"/>` : '♪'}</div>
            <div class="grow"><div class="track-title trunc" style="font-size:14px">${esc(player.track.title)}</div><div class="track-sub trunc">${esc(player.track.artist)}</div></div>
            <button class="icon-btn" id="mini-play">${player.playing ? '❚❚' : '▶'}</button>
            <button class="icon-btn" id="mini-next">⏭</button>
          </div>
          <div class="mini-bar"><div id="mini-progress" style="width:${player.durMs ? (player.posMs / player.durMs) * 100 : 0}%"></div></div>
        </div>` : ''}
      <nav class="bottom-nav">
        ${[['home','⌂','Trang chủ'],['search','⌕','Tìm kiếm'],['library','♫','Thư viện'],['profile','☺','Hồ sơ']].map(([k,ic,lb]) =>
          `<button class="nav-item ${ui.tab === k ? 'active' : ''}" data-tab="${k}"><span style="font-size:18px">${ic}</span><span>${lb}</span></button>`).join('')}
      </nav>
    </div>
    ${ui.desktopUpdate ? `
      <div style="position:fixed;inset:0;z-index:60;background:rgba(0,0,0,0.68);display:flex;align-items:center;justify-content:center;padding:20px">
        <div class="card" style="max-width:380px;width:100%;background:#181b22">
          <div style="font-size:18px;font-weight:800">Có bản cập nhật mới (${esc(ui.desktopUpdate.tag)})</div>
          <p class="track-sub" style="margin:8px 0 14px;line-height:1.5">Tải bản cài đặt Windows mới nhất và cài đè trực tiếp không mất dữ liệu.</p>
          <div class="row" style="flex-wrap:wrap;justify-content:flex-end">
            <button class="pill-btn" id="upd-today">Không hiện lại trong hôm nay</button>
            <button class="pill-btn" id="upd-later">Để sau</button>
            <button class="pill-btn primary" id="upd-go">Tải cập nhật</button>
          </div>
        </div>
      </div>` : ''}
    ${ui.playerOpen && player.track ? renderPlayerSheet(likedSet.has(player.track.id)) : ''}
  `;

  bindEvents(disSet);
}

function trackRowHtml(t, liked, src, idx) {
  const c = playCountOf(t.id);
  return `
    <div class="track-row" data-src="${src}" data-idx="${idx}">
      <div class="track-art">${t.thumbUrl ? `<img src="${esc(t.thumbUrl)}"/>` : '♪'}</div>
      <div class="grow">
        <div class="track-title trunc ${t.id === player.track?.id ? 'active' : ''}">${esc(t.title)}</div>
        <div class="track-sub trunc">${esc(t.artist)}${t.durationSec ? ` · ${fmtDur(t.durationSec)}` : ''}${c ? ` · ${c} lượt` : ''}</div>
      </div>
      <button class="icon-btn" data-dis="${src}:${idx}" title="Không thích">👎</button>
      <button class="icon-btn" data-like="${src}:${idx}" style="color:${liked ? 'var(--accent)' : 'var(--muted)'}">${liked ? '♥' : '♡'}</button>
    </div>`;
}

function renderPlayerSheet(isLiked) {
  const t = player.track;
  if (ui.lyricsMode) {
    const lines = player.lyrics?.lines || [];
    return `
      <div class="sheet lyrics-full">
        <div id="lyrics-head" style="cursor:pointer">
          <div class="grabber"></div>
          <div class="row" style="margin-bottom:10px">
            <div class="track-art" style="width:52px;height:52px;border-radius:11px">${t.thumbUrl ? `<img src="${esc(t.thumbUrl)}"/>` : '♪'}</div>
            <div class="grow"><div style="font-weight:800;font-size:17px" class="trunc">${esc(t.title)}</div><div class="track-sub trunc">${esc(t.artist)}</div></div>
            <button class="icon-btn" id="full-play">${player.playing ? '❚❚' : '▶'}</button>
          </div>
        </div>
        <div class="lyrics-stage" id="lyrics-stage">
          ${player.lyricsLoading ? '<div class="track-sub">Đang tải lời bài hát...</div>' : !lines.length ? '<div class="track-sub">Chưa tìm thấy lời cho bài hát này</div>' : lines.map((l, idx) => `
            <div class="lyric-line ${idx === player.activeLine ? 'active' : idx < player.activeLine ? 'past' : 'near'}" data-seek="${l.timeMs}">
              ${l.text.split(' ').map((w) => `<span class="lyric-word">${esc(w)} </span>`).join('')}
            </div>`).join('')}
        </div>
      </div>`;
  }
  return `
    <div class="sheet">
      <div class="row between">
        <button class="icon-btn" id="sheet-close">⌄</button>
        <button class="pill-btn" id="toggle-lyrics">Lời bài hát</button>
        <span class="badge">${t.source === 'LOCAL' ? 'LOCAL' : 'YT'}</span>
      </div>
      <div class="cover-big">${t.thumbUrl ? `<img src="${esc(t.thumbUrl)}"/>` : ''}</div>
      <div class="row between" style="margin-top:16px">
        <div class="grow"><div style="font-size:21px;font-weight:800" class="trunc">${esc(t.title)}</div><div class="track-sub trunc">${esc(t.artist)}</div></div>
        <button class="icon-btn" id="full-dis">👎</button>
        <button class="icon-btn" id="full-like" style="color:${isLiked ? 'var(--accent)' : '#fff'}">${isLiked ? '♥' : '♡'}</button>
      </div>
      <input type="range" class="seek" id="full-seek" min="0" max="${Math.floor(player.durMs || 1000)}" value="${Math.floor(player.posMs)}" />
      <div class="row between track-sub"><span id="full-cur">${fmtDur(player.posMs / 1000)}</span><span>${fmtDur((player.durMs || 0) / 1000)}</span></div>
      <div class="row" style="justify-content:center;gap:24px;margin-top:12px">
        <button class="icon-btn" id="full-prev" style="font-size:26px">⏮</button>
        <button class="pill-btn" id="full-play" style="width:62px;height:62px;justify-content:center;background:#fff;color:#000;font-size:22px">${player.playing ? '❚❚' : '▶'}</button>
        <button class="icon-btn" id="full-next" style="font-size:26px">⏭</button>
      </div>
    </div>`;
}

function bindEvents(disSet) {
  document.querySelectorAll('[data-tab]').forEach((b) => { b.onclick = () => { ui.tab = b.dataset.tab; render(); }; });
  const srcList = (src) => {
    if (src === 'home') return ui.homeTracks.filter((t) => !disSet.has(t.id));
    if (src === 'search') return ui.searchResults.filter((t) => !disSet.has(t.id));
    return ui.libFilter === 'liked' ? library.liked : library.recent;
  };
  document.querySelectorAll('.track-row[data-src]').forEach((el) => {
    el.onclick = (e) => {
      if (e.target.closest('button')) return;
      const list = srcList(el.dataset.src);
      const t = list[Number(el.dataset.idx)];
      if (t) playTrack(t, list);
    };
  });
  document.querySelectorAll('[data-like]').forEach((b) => {
    b.onclick = (e) => { e.stopPropagation(); const [s, i] = b.dataset.like.split(':'); const t = srcList(s)[Number(i)]; if (t) toggleLike(t); };
  });
  document.querySelectorAll('[data-dis]').forEach((b) => {
    b.onclick = (e) => { e.stopPropagation(); const [s, i] = b.dataset.dis.split(':'); const t = srcList(s)[Number(i)]; if (t) dislikeTrack(t); };
  });
  document.querySelectorAll('[data-rec]').forEach((el) => {
    el.onclick = () => playTrack(library.recent[Number(el.dataset.rec)], library.recent);
  });
  document.querySelectorAll('[data-top]').forEach((el) => {
    const s = buildRecap('all').top[Number(el.dataset.top)];
    el.onclick = () => s && playTrack({ id: s.trackId, title: s.title, artist: s.artist, thumbUrl: s.thumbUrl, source: 'YOUTUBE' });
  });
  document.getElementById('play-liked-card')?.addEventListener('click', () => playTrack(library.liked[0], library.liked));
  document.getElementById('open-prof')?.addEventListener('click', (e) => { e.stopPropagation(); ui.tab = 'profile'; render(); });
  document.getElementById('hero-play')?.addEventListener('click', (e) => {
    e.stopPropagation();
    if (player.track) togglePlay();
    else if (ui.homeTracks[0]) playTrack(ui.homeTracks[0], ui.homeTracks);
  });
  document.getElementById('hero-card')?.addEventListener('click', () => { if (player.track) { ui.playerOpen = true; render(); } });

  document.getElementById('search-form')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const q = document.getElementById('search-box').value.trim();
    ui.searchQuery = q;
    if (!q) { ui.searchResults = []; render(); return; }
    ui.searchLoading = true; render();
    ui.searchResults = await searchSongs(q);
    ui.searchLoading = false; render();
  });
  document.querySelectorAll('[data-mood]').forEach((el) => {
    el.onclick = async () => {
      const m = MOODS[Number(el.dataset.mood)];
      ui.searchQuery = m.title; ui.searchLoading = true; render();
      ui.searchResults = await searchSongs(m.query);
      ui.searchLoading = false; render();
    };
  });
  document.querySelectorAll('[data-genre]').forEach((el) => {
    el.onclick = async () => {
      const g = el.dataset.genre;
      ui.searchQuery = g; ui.searchLoading = true; render();
      ui.searchResults = await searchSongs(GENRE_QUERIES[g][0]);
      ui.searchLoading = false; render();
    };
  });

  document.querySelectorAll('[data-lf]').forEach((el) => { el.onclick = () => { ui.libFilter = el.dataset.lf; render(); }; });
  document.getElementById('pick-local')?.addEventListener('change', (e) => {
    const files = [...(e.target.files || [])];
    const tracks = files.map((f) => {
      const id = `local:${f.name}`;
      localFilesMap.set(id, URL.createObjectURL(f));
      return { id, title: f.name.replace(/\.[^.]+$/, ''), artist: 'Trên máy', durationSec: 0, thumbUrl: null, source: 'LOCAL' };
    });
    if (tracks.length) playTrack(tracks[0], tracks);
  });

  document.getElementById('ui-oled')?.addEventListener('click', () => { library.profile.uiStyle = 'DEFAULT'; saveLibrary(true); render(); });
  document.getElementById('ui-glass')?.addEventListener('click', () => { library.profile.uiStyle = 'LIQUID_GLASS'; saveLibrary(true); render(); });
  document.getElementById('btn-recap')?.addEventListener('click', () => { ui.recapOpen = !ui.recapOpen; render(); });
  document.querySelectorAll('[data-rp]').forEach((b) => { b.onclick = () => { ui.recapPeriod = b.dataset.rp; render(); }; });
  document.getElementById('btn-sync')?.addEventListener('click', () => pullAndSyncCloud());
  document.getElementById('btn-out')?.addEventListener('click', () => signOut(false));
  document.getElementById('btn-out-all')?.addEventListener('click', () => { if (confirm('Đăng xuất tất cả thiết bị?')) signOut(true); });
  document.getElementById('btn-prof-gg')?.addEventListener('click', startGoogleLogin);
  document.getElementById('btn-pin-toggle')?.addEventListener('click', async () => {
    if (hasPin(accountKey)) {
      const cur = prompt('Nhập mã PIN hiện tại để tắt:');
      if (!cur) return;
      const r = await verifyAccountPin(cur);
      if (r.ok) { clearAccountPin(); alert('Đã tắt khoá PIN'); render(); } else alert(r.msg);
    } else {
      const p = prompt('Đặt mã PIN mới (4–6 chữ số):');
      if (!p || !/^\d{4,6}$/.test(p)) { alert('PIN phải gồm 4–6 chữ số'); return; }
      await setAccountPin(p); alert('Đã bật khoá PIN cho tài khoản này'); render();
    }
  });

  document.getElementById('mini-open')?.addEventListener('click', (e) => { if (!e.target.closest('button')) { ui.playerOpen = true; render(); } });
  document.getElementById('mini-play')?.addEventListener('click', (e) => { e.stopPropagation(); togglePlay(); });
  document.getElementById('mini-next')?.addEventListener('click', (e) => { e.stopPropagation(); nextTrack(); });
  document.getElementById('sheet-close')?.addEventListener('click', () => { ui.playerOpen = false; ui.lyricsMode = false; render(); });
  document.getElementById('toggle-lyrics')?.addEventListener('click', () => { ui.lyricsMode = true; render(); });
  document.getElementById('lyrics-head')?.addEventListener('click', (e) => { if (!e.target.closest('button')) { ui.lyricsMode = false; render(); } });
  document.getElementById('full-play')?.addEventListener('click', (e) => { e.stopPropagation(); togglePlay(); });
  document.getElementById('full-prev')?.addEventListener('click', prevTrack);
  document.getElementById('full-next')?.addEventListener('click', nextTrack);
  document.getElementById('full-like')?.addEventListener('click', () => player.track && toggleLike(player.track));
  document.getElementById('full-dis')?.addEventListener('click', () => player.track && dislikeTrack(player.track));
  document.getElementById('full-seek')?.addEventListener('change', (e) => seekToMs(Number(e.target.value)));
  document.getElementById('upd-go')?.addEventListener('click', () => {
    const url = ui.desktopUpdate?.url;
    if (!url) return;
    if (IS_TAURI) tauriInvoke()?.('open_url', { url }).catch(() => {});
    else window.open(url, '_blank');
  });
  document.getElementById('upd-later')?.addEventListener('click', () => { ui.desktopUpdate = null; render(); });
  document.getElementById('upd-today')?.addEventListener('click', () => {
    localStorage.setItem('tecymisut_win_upd_hide', new Date().toISOString().slice(0, 10));
    ui.desktopUpdate = null; render();
  });
  document.querySelectorAll('.lyric-line[data-seek]').forEach((el) => {
    el.onclick = () => { const ms = Number(el.dataset.seek); if (ms >= 0) seekToMs(ms); };
  });
}

async function checkWindowsUpdateOnStart() {
  if (!IS_TAURI) return;
  const today = new Date().toISOString().slice(0, 10);
  if (localStorage.getItem('tecymisut_win_upd_hide') === today) return;
  try {
    const myBuild = Number(await tauriInvoke()?.('get_build_number')) || 999;
    const r = await fetch('https://api.github.com/repos/LilCal1609/Tecymisut-Native/releases?per_page=15');
    const rels = await r.json();
    let bestNum = 0;
    let bestRel = null;
    for (const x of rels || []) {
      const m = /^windows-build-(\d+)$/.exec(x.tag_name || '');
      if (!m) continue;
      const num = Number(m[1]);
      const exe = (x.assets || []).find((a) => (a.name || '').endsWith('.exe'));
      if (num > bestNum && exe?.browser_download_url) {
        bestNum = num;
        bestRel = { tag: x.tag_name, url: exe.browser_download_url };
      }
    }
    if (bestRel && bestNum > myBuild) {
      ui.desktopUpdate = bestRel;
      render();
    }
  } catch {}
}

// ---- Khởi động ----
async function boot() {
  if ('serviceWorker' in navigator && !IS_TAURI) {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  }
  checkWindowsUpdateOnStart();
  const params = new URLSearchParams(window.location.search);
  const code = params.get('code');
  const verifier = sessionStorage.getItem('tecymisut_pkce_verifier');
  if (code && verifier) {
    history.replaceState({}, '', window.location.pathname);
    try { await exchangeCode(code, verifier); } catch (e) { ui.authError = String(e.message || e); }
  }
  render();
  if (authState.session) pullAndSyncCloud();
  ui.homeLoading = true; render();
  const [a, b] = await Promise.all([
    searchSongs(GENRE_QUERIES['New Wave'][0]),
    searchSongs(GENRE_QUERIES['Cloud Rap'][0]),
  ]);
  const seen = new Set();
  ui.homeTracks = [...a, ...b].filter((t) => !seen.has(t.id) && seen.add(t.id)).slice(0, 14);
  ui.homeLoading = false;
  render();
}
boot();
