// Screen-off & Background Playback Resilience Module (Web / iOS PWA / Windows Tauri Desktop)
// - Đồng bộ OS MediaSession (màn hình khóa iOS / Android / Windows SMTC)
// - Giữ tiến trình âm thanh Windows tỉnh táo khi tắt màn hình / khóa Win+L (SetThreadExecutionState)
// - Tự đánh thức AudioContext & khôi phục luồng phát khi trình duyệt / WebView tạm ngắt lúc tắt màn hình

let lastKeepAwakeState = null;

export function shouldAutoResumeAfterBackgroundPause({
  wantPlaying,
  userPaused,
  crossfadeActive = false,
  durationSec = 0,
  currentSec = 0,
}) {
  if (!wantPlaying || userPaused || crossfadeActive) return false;
  if (durationSec > 0 && currentSec >= durationSec - 1.2) return false;
  return true;
}

export function bindMediaSessionHandlers(nav, handlers) {
  const ms = nav?.mediaSession;
  if (!ms || typeof ms.setActionHandler !== 'function') return false;
  const pairs = [
    ['play', handlers.onPlay],
    ['pause', handlers.onPause],
    ['previoustrack', handlers.onPrev],
    ['nexttrack', handlers.onNext],
    ['seekto', (details) => {
      if (typeof details?.seekTime === 'number' && Number.isFinite(details.seekTime)) {
        handlers.onSeekMs?.(Math.max(0, Math.round(details.seekTime * 1000)));
      }
    }],
    ['seekbackward', (details) => {
      const stepMs = Math.round(Number(details?.seekOffset || 10) * 1000);
      handlers.onSeekRelativeMs?.(-stepMs);
    }],
    ['seekforward', (details) => {
      const stepMs = Math.round(Number(details?.seekOffset || 10) * 1000);
      handlers.onSeekRelativeMs?.(stepMs);
    }],
  ];
  for (const [action, fn] of pairs) {
    if (typeof fn !== 'function') continue;
    try { ms.setActionHandler(action, fn); } catch {}
  }
  return true;
}

export function syncMediaSessionMetadata(nav, MediaMetadataCtor, track) {
  const ms = nav?.mediaSession;
  if (!ms) return false;
  if (!track) {
    ms.metadata = null;
    return true;
  }
  const art = track.thumbUrl
    ? [
        { src: track.thumbUrl, sizes: '256x256', type: 'image/jpeg' },
        { src: track.thumbUrl, sizes: '512x512', type: 'image/jpeg' },
      ]
    : [];
  const metaInit = {
    title: String(track.title || 'Tecymisut'),
    artist: String(track.artist || 'Tecymisut'),
    album: 'Tecymisut',
    artwork: art,
  };
  try {
    ms.metadata = typeof MediaMetadataCtor === 'function' ? new MediaMetadataCtor(metaInit) : metaInit;
    return true;
  } catch {
    return false;
  }
}

export function syncMediaSessionPlaybackState(nav, isPlaying, posMs = 0, durMs = 0, playbackRate = 1.0) {
  const ms = nav?.mediaSession;
  if (!ms) return false;
  try {
    ms.playbackState = isPlaying ? 'playing' : 'paused';
    if (typeof ms.setPositionState === 'function' && durMs > 0) {
      const duration = Math.max(0.5, durMs / 1000);
      const position = Math.max(0, Math.min(duration, posMs / 1000));
      const rate = Math.max(0.5, Math.min(2.0, Number(playbackRate || 1.0)));
      ms.setPositionState({ duration, position, playbackRate: rate });
    }
    return true;
  } catch {
    return false;
  }
}

export function syncDesktopKeepAwake(tauriInvokeFn, isPlaying) {
  const next = Boolean(isPlaying);
  if (typeof tauriInvokeFn !== 'function' || next === lastKeepAwakeState) return;
  lastKeepAwakeState = next;
  try {
    Promise.resolve(tauriInvokeFn('set_playback_keep_awake', { isPlaying: next })).catch(() => {});
  } catch {}
}

export function resetDesktopKeepAwakeCacheForTest() {
  lastKeepAwakeState = null;
}
