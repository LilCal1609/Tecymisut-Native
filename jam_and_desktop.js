// Modular Listen Together (Jam) + Windows Desktop Bridge (Discord Rich Presence, System Tray, Global Media Hotkeys)
import { SOCIAL_URL, SOCIAL_KEY, ensureSocialToken } from './social.js';

export const JAM_STATE_KIND = 'jam_state';
const CODE_ALPHABET = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';

export function normalizeJamCode(raw) {
  return String(raw || '').toUpperCase().replace(/[^A-Z0-9]/g, '').slice(0, 6);
}

export function generateJamCode() {
  let out = '';
  const buf = new Uint8Array(6);
  if (typeof crypto !== 'undefined' && crypto.getRandomValues) {
    crypto.getRandomValues(buf);
    for (let i = 0; i < 6; i++) out += CODE_ALPHABET[buf[i] % CODE_ALPHABET.length];
  } else {
    for (let i = 0; i < 6; i++) out += CODE_ALPHABET[Math.floor(Math.random() * CODE_ALPHABET.length)];
  }
  return out;
}

export function computeSyncedPositionMs(hostPosMs, updatedAtMs, isPlaying, durationMs = 0, nowMs = Date.now()) {
  const base = Math.max(0, Number(hostPosMs || 0));
  const elapsed = isPlaying && updatedAtMs > 0 ? Math.max(0, Math.min(120_000, nowMs - updatedAtMs)) : 0;
  const target = base + elapsed;
  return durationMs > 0 ? Math.max(0, Math.min(durationMs, target)) : target;
}

export function shouldSeekToSync(localPosMs, targetPosMs, thresholdMs = 3500) {
  return Math.abs(Number(localPosMs || 0) - Number(targetPosMs || 0)) > thresholdMs;
}

function receiverForRoom(code) {
  return `__jam_${normalizeJamCode(code)}__`;
}

async function publishJamState(state) {
  const token = await ensureSocialToken();
  if (!token) return false;
  try {
    const body = {
      sender_id: state.hostId,
      sender_name: String(state.hostName || 'Host').slice(0, 40),
      receiver_id: receiverForRoom(state.roomCode),
      item_kind: JAM_STATE_KIND,
      title: String(state.track?.title || `Jam ${state.roomCode}`).slice(0, 120),
      subtitle: String(state.track?.artist || state.hostName || '').slice(0, 80),
      note: state.active ? 'active' : 'closed',
      payload: state,
    };
    const res = await fetch(`${SOCIAL_URL}/rest/v1/shared_music`, {
      method: 'POST',
      headers: {
        apikey: SOCIAL_KEY,
        Authorization: `Bearer ${token}`,
        'Content-Type': 'application/json',
        Prefer: 'return=minimal',
      },
      body: JSON.stringify(body),
    });
    return res.ok;
  } catch {
    return false;
  }
}

async function fetchLatestJamState(roomCode) {
  const token = await ensureSocialToken();
  if (!token) return null;
  try {
    const enc = encodeURIComponent(receiverForRoom(roomCode));
    const res = await fetch(
      `${SOCIAL_URL}/rest/v1/shared_music?select=payload,created_at&receiver_id=eq.${enc}&item_kind=eq.${JAM_STATE_KIND}&order=created_at.desc&limit=1`,
      { headers: { apikey: SOCIAL_KEY, Authorization: `Bearer ${token}` } },
    );
    if (!res.ok) return null;
    const rows = await res.json();
    const p = rows?.[0]?.payload;
    if (!p || !p.roomCode) return null;
    if (p.active && Date.now() - Number(p.updatedAtMs || 0) > 20 * 60_000) {
      return { ...p, active: false };
    }
    return p;
  } catch {
    return null;
  }
}

export function createJamController(deps) {
  const state = {
    role: 'NONE', // 'NONE' | 'HOST' | 'LISTENER'
    roomCode: '',
    hostId: '',
    hostName: '',
    currentTrackTitle: '',
    statusMessage: '',
    error: '',
    open: false,
  };
  let timer = null;
  let lastPubTrackId = '';
  let lastPubPlaying = null;
  let lastPubPosMs = -1;
  let lastPubAtMs = 0;
  let missCount = 0;

  function stopLoop() {
    if (timer) { clearInterval(timer); timer = null; }
  }

  async function hostTick(force = false) {
    if (state.role !== 'HOST') return;
    const snap = deps.getPlayback();
    const now = Date.now();
    const expectedPos = lastPubPlaying && lastPubAtMs > 0 ? lastPubPosMs + (now - lastPubAtMs) : lastPubPosMs;
    const jumped = lastPubPosMs >= 0 && Math.abs(snap.posMs - expectedPos) > 3500;
    const changed = force ||
      (snap.track?.id || '') !== lastPubTrackId ||
      snap.playing !== lastPubPlaying ||
      jumped ||
      (now - lastPubAtMs >= 10_000);
    if (!changed) return;

    const ok = await publishJamState({
      roomCode: state.roomCode,
      hostId: state.hostId,
      hostName: state.hostName,
      track: snap.track ? {
        id: snap.track.id,
        title: snap.track.title,
        artist: snap.track.artist,
        durationSec: snap.track.durationSec || 0,
        thumbUrl: snap.track.thumbUrl || null,
        source: snap.track.source || 'YOUTUBE',
      } : null,
      isPlaying: Boolean(snap.playing),
      positionMs: Math.max(0, Math.round(snap.posMs || 0)),
      updatedAtMs: now,
      active: true,
    });
    if (ok) {
      lastPubTrackId = snap.track?.id || '';
      lastPubPlaying = Boolean(snap.playing);
      lastPubPosMs = Math.max(0, Math.round(snap.posMs || 0));
      lastPubAtMs = now;
      state.currentTrackTitle = snap.track?.title || '';
      state.statusMessage = snap.track ? `Đang phát đồng bộ: ${snap.track.title}` : `Phòng ${state.roomCode} đang chờ bạn chọn nhạc`;
      state.error = '';
      deps.onChange();
    }
  }

  async function listenerTick() {
    if (state.role !== 'LISTENER') return;
    const remote = await fetchLatestJamState(state.roomCode);
    if (!remote) {
      missCount += 1;
      if (missCount >= 3 && !state.hostName) {
        stopLoop();
        state.role = 'NONE';
        state.error = `Không tìm thấy phòng ${state.roomCode} hoặc phòng đã đóng`;
        deps.onChange();
      }
      return;
    }
    missCount = 0;
    if (!remote.active) {
      stopLoop();
      state.role = 'NONE';
      state.statusMessage = `${remote.hostName || 'Chủ phòng'} đã kết thúc phòng nghe chung`;
      deps.showToast(state.statusMessage);
      deps.onChange();
      return;
    }
    state.hostName = remote.hostName || 'Host';
    state.currentTrackTitle = remote.track?.title || '';
    state.statusMessage = remote.track ? `Đang nghe cùng ${state.hostName}` : `Đã vào phòng của ${state.hostName}`;
    state.error = '';

    if (remote.track && remote.track.id) {
      const snap = deps.getPlayback();
      const durMs = (remote.track.durationSec || 0) * 1000;
      const targetPos = computeSyncedPositionMs(remote.positionMs, remote.updatedAtMs, remote.isPlaying, durMs);
      if (snap.track?.id !== remote.track.id) {
        deps.playSyncedTrack(remote.track, targetPos, Boolean(remote.isPlaying));
      } else {
        if (shouldSeekToSync(snap.posMs, targetPos)) {
          deps.seekSynced(targetPos);
        }
        if (Boolean(snap.playing) !== Boolean(remote.isPlaying)) {
          deps.setSyncedPlaying(Boolean(remote.isPlaying));
        }
      }
    }
    deps.onChange();
  }

  return {
    state,
    openModal() { state.open = true; state.error = ''; deps.onChange(); },
    closeModal() { state.open = false; deps.onChange(); },
    hostRoom(hostId, hostName) {
      this.leaveRoom(true);
      state.role = 'HOST';
      state.roomCode = generateJamCode();
      state.hostId = hostId || `guest_${state.roomCode.toLowerCase()}`;
      state.hostName = String(hostName || 'Host').slice(0, 32);
      state.statusMessage = `Đang mở phòng ${state.roomCode} — gửi mã cho bạn bè!`;
      state.error = '';
      lastPubTrackId = ''; lastPubPlaying = null; lastPubPosMs = -1; lastPubAtMs = 0;
      hostTick(true);
      timer = setInterval(() => hostTick(false), 2500);
      deps.onChange();
    },
    joinRoom(rawCode) {
      const code = normalizeJamCode(rawCode);
      if (code.length < 4) {
        state.error = 'Mã phòng phải gồm 6 ký tự';
        deps.onChange();
        return;
      }
      this.leaveRoom(true);
      state.role = 'LISTENER';
      state.roomCode = code;
      state.hostName = '';
      state.statusMessage = `Đang kết nối phòng ${code}...`;
      state.error = '';
      missCount = 0;
      listenerTick();
      timer = setInterval(listenerTick, 3000);
      deps.onChange();
    },
    leaveRoom(silent = false) {
      stopLoop();
      const wasHost = state.role === 'HOST' && state.roomCode;
      const oldCode = state.roomCode;
      const oldHostId = state.hostId;
      const oldHostName = state.hostName;
      state.role = 'NONE';
      state.roomCode = '';
      state.hostName = '';
      state.currentTrackTitle = '';
      state.error = '';
      state.statusMessage = silent ? '' : 'Đã rời phòng nghe chung';
      if (wasHost) {
        publishJamState({
          roomCode: oldCode,
          hostId: oldHostId,
          hostName: oldHostName,
          track: null,
          isPlaying: false,
          positionMs: 0,
          updatedAtMs: Date.now(),
          active: false,
        });
      }
      if (!silent) {
        deps.showToast('Đã rời phòng nghe chung');
        deps.onChange();
      }
    },
  };
}

export function renderJamBannerHtml(jam, esc) {
  if (!jam || jam.role === 'NONE') return '';
  const title = jam.role === 'HOST'
    ? `Phòng Jam · Mã ${jam.roomCode}`
    : `Đang nghe cùng ${jam.hostName || '...'} (${jam.roomCode})`;
  return `
    <div id="jam-active-banner" style="display:flex;align-items:center;justify-content:space-between;gap:10px;padding:7px 12px;margin:0 12px 6px;border-radius:12px;background:rgba(20,26,36,0.92);border:1px solid rgba(244,244,245,0.28);cursor:pointer">
      <div style="min-width:0;flex:1">
        <div style="font-size:12px;font-weight:800;color:#fff;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(title)}</div>
        ${jam.currentTrackTitle ? `<div style="font-size:11px;color:var(--muted);white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(jam.currentTrackTitle)}</div>` : ''}
      </div>
      <button class="pill-btn sm" id="jam-banner-leave" style="color:#ff8a80">Rời</button>
    </div>`;
}

export function renderJamModalHtml(jam, esc) {
  if (!jam?.open) return '';
  let body = '';
  if (jam.role === 'NONE') {
    body = `
      <div class="track-sub" style="margin-bottom:10px">Đồng bộ bài hát và đúng từng giây phát giữa Android, Windows và Web.</div>
      <button class="pill-btn primary" id="jam-host-btn" style="width:100%;justify-content:center;padding:10px">Tạo phòng mới (Làm chủ phòng)</button>
      <div class="track-sub" style="margin:12px 0 6px">Hoặc nhập mã 6 ký tự của bạn bè:</div>
      <div class="row" style="gap:8px">
        <input class="search-input" id="jam-code-input" maxlength="6" placeholder="VD: K7M2P9" style="text-transform:uppercase;letter-spacing:2px;font-weight:700" />
        <button class="pill-btn primary" id="jam-join-btn">Vào</button>
      </div>`;
  } else if (jam.role === 'HOST') {
    body = `
      <div class="track-sub" style="margin-bottom:8px">Chia sẻ mã dưới đây để bạn bè vào nghe đồng bộ cùng bạn:</div>
      <div id="jam-copy-code" title="Bấm để sao chép mã" style="display:flex;align-items:center;justify-content:space-between;padding:12px 14px;border-radius:12px;background:rgba(255,255,255,0.08);cursor:pointer;margin-bottom:10px">
        <span style="font-size:24px;font-weight:900;letter-spacing:5px;color:#fff">${esc(jam.roomCode)}</span>
        <span class="pill-btn sm">Sao chép</span>
      </div>
      <div class="track-sub" style="margin-bottom:12px">${esc(jam.statusMessage || '')}</div>
      <button class="pill-btn" id="jam-leave-btn" style="width:100%;justify-content:center;color:#ff8a80">Kết thúc phòng</button>`;
  } else {
    body = `
      <div style="font-size:15px;font-weight:800;margin-bottom:4px">Mã phòng: ${esc(jam.roomCode)}</div>
      <div class="track-sub" style="margin-bottom:6px">${esc(jam.statusMessage || 'Đang đồng bộ...')}</div>
      ${jam.currentTrackTitle ? `<div class="track-sub" style="color:#fff;margin-bottom:12px">Đang phát: ${esc(jam.currentTrackTitle)}</div>` : ''}
      <button class="pill-btn" id="jam-leave-btn" style="width:100%;justify-content:center;color:#ff8a80">Rời phòng nghe chung</button>`;
  }
  return `
    <div class="queue-backdrop" id="jam-backdrop" style="align-items:center;justify-content:center">
      <div class="card" style="width:min(390px,92vw);padding:18px;border-radius:18px;background:#14171f;border:1px solid rgba(255,255,255,0.12)">
        <div class="row between" style="margin-bottom:12px">
          <div style="font-size:16px;font-weight:800">Phòng nghe chung (Jam)</div>
          <button class="icon-btn" id="jam-close" aria-label="Đóng">✕</button>
        </div>
        ${body}
        ${jam.error ? `<div style="color:#ff8a80;font-size:12px;margin-top:8px">${esc(jam.error)}</div>` : ''}
      </div>
    </div>`;
}

// ---- Windows Desktop Bridge (System Tray + Global Hotkeys + Discord Rich Presence) ----
let desktopBridgeInit = false;
let lastDiscordSig = '';
let lastDiscordPushAt = 0;

export const desktopBridgeState = {
  discordStatus: 'idle', // 'idle' | 'connected' | 'waiting' | 'disabled'
};

export function initDesktopBridge(tauriInvoke, callbacks) {
  if (desktopBridgeInit) return;
  desktopBridgeInit = true;
  const tauriListen = window.__TAURI__?.event?.listen;
  if (typeof tauriListen === 'function') {
    tauriListen('desktop-media-action', (event) => {
      const act = event?.payload;
      if (act === 'toggle') callbacks.onTogglePlay?.();
      else if (act === 'next') callbacks.onNext?.();
      else if (act === 'prev') callbacks.onPrev?.();
    }).catch(() => {});
  }
  if (typeof tauriInvoke === 'function') {
    tauriInvoke('set_minimize_to_tray', { enabled: callbacks.getMinimizeToTray?.() !== false }).catch(() => {});
  }
}

export function syncDiscordPresenceDesktop(tauriInvoke, profile, playerSnap, force = false) {
  if (typeof tauriInvoke !== 'function') return;
  const enabled = profile?.discordRpcEnabled !== false;
  const clientId = String(profile?.discordClientId || '').trim() || null;
  const track = playerSnap?.track || null;
  const isPlaying = Boolean(playerSnap?.playing);
  const posSec = Math.max(0, Math.floor((playerSnap?.posMs || 0) / 1000));
  const durSec = Math.max(0, Math.floor((playerSnap?.durMs || (track?.durationSec || 0) * 1000) / 1000));
  const now = Date.now();
  const sig = `${enabled}|${clientId || ''}|${track?.id || ''}|${isPlaying}|${Math.floor(posSec / 25)}`;
  if (!force && sig === lastDiscordSig && now - lastDiscordPushAt < 20_000) return;
  lastDiscordSig = sig;
  lastDiscordPushAt = now;

  tauriInvoke('discord_update_presence', {
    enabled,
    clientId,
    title: track?.title || null,
    artist: track?.artist || null,
    thumbUrl: track?.thumbUrl || null,
    isPlaying,
    positionSec: posSec,
    durationSec: durSec,
  }).then((res) => {
    desktopBridgeState.discordStatus = res === 'disabled' ? 'disabled' : 'connected';
  }).catch(() => {
    desktopBridgeState.discordStatus = enabled ? 'waiting' : 'disabled';
  });
}
