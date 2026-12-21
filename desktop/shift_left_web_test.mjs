import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import {
  shouldAutoResumeAfterBackgroundPause,
  bindMediaSessionHandlers,
  syncMediaSessionMetadata,
  syncMediaSessionPlaybackState,
  syncDesktopKeepAwake,
  resetDesktopKeepAwakeCacheForTest,
} from '../web/bg_playback.js';

const __dirname = path.dirname(fileURLToPath(import.meta.url));

// 1. Tự khôi phục khi màn hình khóa gây tạm dừng bất thường, nhưng tuyệt đối tôn trọng khi người dùng bấm Pause hoặc bài đã kết thúc
assert.equal(
  shouldAutoResumeAfterBackgroundPause({ wantPlaying: true, userPaused: false, crossfadeActive: false, durationSec: 210, currentSec: 84 }),
  true,
);
assert.equal(
  shouldAutoResumeAfterBackgroundPause({ wantPlaying: true, userPaused: true, crossfadeActive: false, durationSec: 210, currentSec: 84 }),
  false,
);
assert.equal(
  shouldAutoResumeAfterBackgroundPause({ wantPlaying: true, userPaused: false, crossfadeActive: true, durationSec: 210, currentSec: 207 }),
  false,
);
assert.equal(
  shouldAutoResumeAfterBackgroundPause({ wantPlaying: true, userPaused: false, crossfadeActive: false, durationSec: 210, currentSec: 209.4 }),
  false,
);

// 2. Đăng ký đầy đủ MediaSession OS (khóa màn hình iOS / Android / Windows SMTC)
const registeredActions = new Map();
let currentPositionState = null;
const fakeNavigator = {
  mediaSession: {
    metadata: null,
    playbackState: 'none',
    setActionHandler(action, fn) { registeredActions.set(action, fn); },
    setPositionState(st) { currentPositionState = st; },
  },
};

let seekedMs = -1;
assert.equal(
  bindMediaSessionHandlers(fakeNavigator, {
    onPlay: () => {},
    onPause: () => {},
    onPrev: () => {},
    onNext: () => {},
    onSeekMs: (ms) => { seekedMs = ms; },
    onSeekRelativeMs: (d) => { seekedMs += d; },
  }),
  true,
);
for (const act of ['play', 'pause', 'previoustrack', 'nexttrack', 'seekto', 'seekbackward', 'seekforward']) {
  assert.equal(typeof registeredActions.get(act), 'function', `Thiếu handler MediaSession: ${act}`);
}
registeredActions.get('seekto')({ seekTime: 42.5 });
assert.equal(seekedMs, 42500);

syncMediaSessionMetadata(fakeNavigator, null, { id: 'abc12345678', title: 'Mây', artist: 'Obito', thumbUrl: 'https://example.com/a.jpg' });
assert.equal(fakeNavigator.mediaSession.metadata.title, 'Mây');
assert.equal(fakeNavigator.mediaSession.metadata.artist, 'Obito');
assert.equal(fakeNavigator.mediaSession.metadata.artwork.length, 2);

syncMediaSessionPlaybackState(fakeNavigator, true, 65000, 180000, 1.0);
assert.equal(fakeNavigator.mediaSession.playbackState, 'playing');
assert.deepEqual(currentPositionState, { duration: 180, position: 65, playbackRate: 1 });

// 3. Tauri Windows Modern Standby keep-awake deduplication
resetDesktopKeepAwakeCacheForTest();
const calls = [];
const fakeInvoke = (cmd, payload) => { calls.push([cmd, payload.isPlaying]); return Promise.resolve(true); };
syncDesktopKeepAwake(fakeInvoke, true);
syncDesktopKeepAwake(fakeInvoke, true); // duplicate ignored
syncDesktopKeepAwake(fakeInvoke, false);
assert.deepEqual(calls, [
  ['set_playback_keep_awake', true],
  ['set_playback_keep_awake', false],
]);

// 4. ServiceWorker cache manifest phải bao gồm bg_playback.js & tauri.conf.json phải chống ngủ WebView2
const swSrc = fs.readFileSync(path.join(__dirname, '..', 'web', 'sw.js'), 'utf8');
assert.ok(swSrc.includes('./bg_playback.js'), 'web/sw.js phải cache ./bg_playback.js');

const tauriConf = JSON.parse(fs.readFileSync(path.join(__dirname, 'src-tauri', 'tauri.conf.json'), 'utf8'));
const args = tauriConf.app.windows[0].additionalBrowserArgs || '';
assert.ok(args.includes('--disable-background-timer-throttling'));
assert.ok(args.includes('--disable-backgrounding-occluded-windows'));
assert.ok(args.includes('--disable-renderer-backgrounding'));
assert.ok(args.includes('--autoplay-policy=no-user-gesture-required'));

console.log('SHIFT_LEFT_WEB_AND_DESKTOP_PLAYBACK_TESTS_PASSED');
