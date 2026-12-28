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
import {
  computeLiquidDropDeform,
  computeSpringStep,
  computeContinuousNavSlot,
  computePagerPaneVisuals,
  computeAdjacentSkipPlan,
  shouldEnableLiquidMotion,
  sminCubic,
  WATER_DROP_FRAG_SRC,
} from '../web/liquid_motion.js';
import {
  AVATAR_FRAMES,
  NAME_EFFECTS,
  NAME_FONTS,
  isFrameUnlocked,
  isNameEffectUnlocked,
  isNameFontUnlocked,
  getTrackMasteryTier,
  renderValorantRankSvg,
  renderTrackMasterySlotHtml,
} from '../web/cosmetics.js';
import {
  PROFILE_BANNERS,
  XMAS_2026_SHOP_ITEMS,
  evaluateXmasQuests,
  NAME_GACHA_CONFIG,
  getNameGachaPool,
  runNameStyleGachaPull,
} from '../web/event_gacha.js';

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

// 4. ServiceWorker cache manifest phải bao gồm bg_playback.js + liquid_motion.js & tauri.conf.json phải chống ngủ WebView2
const swSrc = fs.readFileSync(path.join(__dirname, '..', 'web', 'sw.js'), 'utf8');
assert.ok(swSrc.includes('./bg_playback.js'), 'web/sw.js phải cache ./bg_playback.js');
assert.ok(swSrc.includes('./liquid_motion.js'), 'web/sw.js phải cache ./liquid_motion.js');

// 5. Monochrome Liquid Water-Drop physics & accessibility invariants (Shift-Left)
assert.deepEqual(computeLiquidDropDeform(0, 'x', false), { scaleX: 1, scaleY: 1, trailAlpha: 0, trailScale: 0, sheenShift: 0 });
assert.deepEqual(computeLiquidDropDeform(1400, 'x', true), { scaleX: 1, scaleY: 1, trailAlpha: 0, trailScale: 0, sheenShift: 0 });
const hDrop = computeLiquidDropDeform(1200, 'x', false);
assert.ok(hDrop.scaleX > 1.15 && hDrop.scaleX <= 1.25, 'Horizontal drop must stretch X');
assert.ok(hDrop.scaleY >= 0.84 && hDrop.scaleY < 0.96, 'Horizontal drop must squash Y');
assert.ok(hDrop.trailAlpha > 0.3 && hDrop.trailScale > 0.5, 'Trailing droplet must appear on fast glide');
assert.ok(hDrop.sheenShift > 0.5, 'Sheen shift must follow velocity sign');
const vDrop = computeLiquidDropDeform(-1300, 'y', false);
assert.ok(vDrop.scaleY > 1.15 && vDrop.scaleX < 0.96, 'Vertical drop must stretch Y and squash X');
assert.ok(vDrop.sheenShift < -0.5, 'Negative velocity must shift sheen backward');

let spPos = 0; let spVel = 0;
for (let i = 0; i < 120; i++) {
  const next = computeSpringStep(spPos, spVel, 240, 1 / 60, 380, 26);
  spPos = next.pos; spVel = next.vel;
}
assert.ok(Math.abs(spPos - 240) < 0.5, `Spring must converge to target, got ${spPos}`);
assert.equal(shouldEnableLiquidMotion({ lowSpec: false, reducedMotion: false }), true);
assert.equal(shouldEnableLiquidMotion({ lowSpec: true, reducedMotion: false }), false);
assert.equal(shouldEnableLiquidMotion({ lowSpec: false, reducedMotion: true }), false);

const cssSrc = fs.readFileSync(path.join(__dirname, '..', 'web', 'styles.css'), 'utf8');
assert.ok(!cssSrc.includes('168, 228, 255'), 'web/styles.css must stay strictly monochrome (no cyan liquid26 tint)');
assert.ok(cssSrc.includes('prefers-reduced-motion: reduce'), 'web/styles.css must honor prefers-reduced-motion');
assert.ok(cssSrc.includes('body.liquid26:not(.low-spec) .pill-btn.primary'), 'Liquid26 primary pill button must preserve high contrast');
assert.ok(cssSrc.includes('body.motion-pro:not(.low-spec) #ambient-bg'), 'Motion Pro theme must exist as separate style');
assert.ok(!cssSrc.includes('filter: url(#lg-water-drop-refract)'), 'Avoid SVG filter + backdrop-filter combo that breaks Safari/iOS PWA');

const lmSrc = fs.readFileSync(path.join(__dirname, '..', 'web', 'liquid_motion.js'), 'utf8');
assert.ok(lmSrc.includes('activePointerId') && lmSrc.includes('setPointerCapture'), 'BottomNav scrub must gate by pointerId and capture pointer');
assert.ok(lmSrc.includes('onScrubProgress'), 'BottomNav scrub must emit continuous scrub progress for panoramic pager');
assert.equal(computeContinuousNavSlot(50, 400, 4), 0, 'Center of tab 0 maps to slot 0');
assert.equal(computeContinuousNavSlot(100, 400, 4), 0.5, 'Boundary between tab 0 and 1 maps to slot 0.5');
assert.equal(computeContinuousNavSlot(150, 400, 4), 1, 'Center of tab 1 maps to slot 1');
assert.equal(computeContinuousNavSlot(350, 400, 4), 3, 'Center of tab 3 maps to slot 3');
assert.equal(computeContinuousNavSlot(-20, 400, 4), 0, 'Negative relX clamps to 0');
assert.equal(computeContinuousNavSlot(500, 400, 4), 3, 'Overflow relX clamps to count-1');
assert.deepEqual(computePagerPaneVisuals(1, 1, false), { scale: 1, opacity: 1 });
assert.deepEqual(computePagerPaneVisuals(0, 1, true), { scale: 1, opacity: 1 });
assert.deepEqual(computeAdjacentSkipPlan(0, 1, false), { skip: false, hiddenIndices: [], startVisualIdx: 0, endVisualIdx: 1 });
assert.deepEqual(computeAdjacentSkipPlan(0, 2, false), { skip: true, hiddenIndices: [1], startVisualIdx: 0, endVisualIdx: 1 });
assert.deepEqual(computeAdjacentSkipPlan(0, 4, false), { skip: true, hiddenIndices: [1, 2, 3], startVisualIdx: 0, endVisualIdx: 1 });
assert.deepEqual(computeAdjacentSkipPlan(4, 1, false), { skip: true, hiddenIndices: [2, 3], startVisualIdx: 2, endVisualIdx: 1 });
assert.deepEqual(computeAdjacentSkipPlan(0, 3, true), { skip: false, hiddenIndices: [], startVisualIdx: 0, endVisualIdx: 3 });
const midVis = computePagerPaneVisuals(0, 0.5, false);
assert.ok(midVis.scale > 0.97 && midVis.scale < 0.99 && midVis.opacity > 0.80 && midVis.opacity < 0.90, 'Mid-slide pane must gently blend scale and opacity');
assert.ok(WATER_DROP_FRAG_SRC.includes('float smin(') && !WATER_DROP_FRAG_SRC.includes('pow('), 'WebGL water-drop SDF shader must use smin metaballs without undefined pow()');
assert.ok(sminCubic(2, 2, 16) < 2, 'sminCubic must smoothly bridge overlapping SDF shapes');
assert.equal(sminCubic(2, 30, 16), 2, 'sminCubic must cleanly pinch off separated droplets');

assert.ok(swSrc.includes('res.status === 200'), 'ServiceWorker must only cache HTTP 200 OK responses');

const dcSrc = fs.readFileSync(path.join(__dirname, 'src-tauri', 'src', 'desktop_controls.rs'), 'utf8');
assert.ok(dcSrc.includes('tecymisut-keep-awake'), 'SetThreadExecutionState must run on a single dedicated thread');

const libRsSrc = fs.readFileSync(path.join(__dirname, 'src-tauri', 'src', 'lib.rs'), 'utf8');
assert.ok(libRsSrc.includes('!path.starts_with("/auth-callback")'), 'OAuth listener must ignore preconnect and favicon requests');

const webAppSrc = fs.readFileSync(path.join(__dirname, '..', 'web', 'app.js'), 'utf8');
assert.ok(
  webAppSrc.includes('.sort((a, b) => (b.totalSec || 0) - (a.totalSec || 0) || b.playCount - a.playCount)'),
  'Web Recap & topArtists must rank by listening time (totalSec) first',
);
assert.ok(
  webAppSrc.includes('id="core-pager-track"') && webAppSrc.includes('function scrubCorePager('),
  'Web app must mount continuous 4-pane panoramic pager linked to water-drop scrub',
);
assert.ok(
  webAppSrc.includes('`${today}:${bestRel.tag}`') && webAppSrc.includes("cache: 'no-store'") && webAppSrc.includes('checkWinUpdateIfStale'),
  'Windows updater must mute per-build (not block newer builds today), bypass cache, and re-check on focus',
);
assert.ok(
  webAppSrc.includes('function filterGenreTracks(') && webAppSrc.includes('id="home-refill-recs"') && !webAppSrc.includes('Frank Sinatra'),
  'Web genre recommendations must use modern artists, filter old medleys, and never vanish on dislike',
);
assert.ok(
  !webAppSrc.includes('const [s, idx] = parseSrcIdx(btn.dataset.like)'),
  'syncLikeButtonsDom must not call out-of-scope parseSrcIdx',
);
const cosUiSrc = fs.readFileSync(path.join(__dirname, '..', 'web', 'cosmetics_ui.js'), 'utf8');
assert.ok(
  cosUiSrc.includes('data-gg-login="1"') && cosUiSrc.includes("t('Đăng nhập bằng Google'") && webAppSrc.includes("querySelectorAll('[data-gg-login]')"),
  'Signed-out profile & settings must show prominent Google Sign-In buttons bound to startGoogleLogin',
);
// Per-track mastery tiers: <10m empty slot, 10m Iron, 30m Bronze, 1h Silver, 5h Gold, 10h Platinum, 25h Diamond
assert.equal(getTrackMasteryTier(0), null);
assert.equal(getTrackMasteryTier(599), null);
assert.equal(getTrackMasteryTier(600)?.labelVi, 'Sắt');
assert.equal(getTrackMasteryTier(1800)?.labelVi, 'Đồng');
assert.equal(getTrackMasteryTier(3600)?.labelVi, 'Bạc');
assert.equal(getTrackMasteryTier(5 * 3600)?.labelVi, 'Vàng');
assert.equal(getTrackMasteryTier(10 * 3600)?.labelVi, 'Bạch Kim');
assert.equal(getTrackMasteryTier(25 * 3600)?.labelVi, 'Kim Cương');
assert.ok(renderTrackMasterySlotHtml(0).includes('track-rank-mini is-empty'), 'Unplayed track must show compact empty rank emblem');
assert.ok(renderTrackMasterySlotHtml(25 * 3600).includes('rank-diamond'), '25h track must show Valorant Diamond SVG crest');
assert.ok(renderValorantRankSvg('PLATINUM', 44).includes('rank-platinum'), 'Valorant Platinum emblem must render SVG');
assert.ok(
  webAppSrc.includes('vinyl-showcase-grid') && webAppSrc.includes('.filter((x) => x.tier != null)'),
  'Vinyl Rank Showcase must display only ranked tracks (>= 10m)',
);

// Christmas 2026 Event LIMIT items, Animated Banners & Ticket Quests
const xmasFrames = AVATAR_FRAMES.filter((f) => f.id.startsWith('XMAS_2026_'));
assert.equal(xmasFrames.length, 4, 'Must define 4 seasonal Christmas 2026 LIMIT frames');
assert.ok(xmasFrames.every((f) => f.isLimit && f.eventOnly && !isFrameUnlocked(f, 999999, {})), 'Christmas LIMIT frames must stay locked until redeemed');
assert.ok(PROFILE_BANNERS.filter((b) => b.isLimit).length === 3, 'Must define 3 seasonal animated Christmas 2026 LIMIT banners');
assert.ok(XMAS_2026_SHOP_ITEMS.every((x) => String(x.limitTag || '').includes('LIMIT')), 'Every Christmas shop reward must carry LIMIT tag');
assert.ok(XMAS_2026_SHOP_ITEMS[0].snowballCost >= 1000, 'Rebalanced Christmas Mythic LIMIT reward must require meaningful grinding (>= 1000 snowballs)');
const xQuests = evaluateXmasQuests({ listenEvents: [], profile: { economy: {} } });
assert.ok(xQuests.length >= 5 && xQuests[0].canClaim && xQuests[0].ticketReward === 1, 'Daily Christmas check-in quest must grant balanced 1 ticket');

// Name Font & Effect Gacha inside Christmas Event + Shop leak prevention + +50 Fonts & +50 Name Effects
assert.equal(NAME_FONTS.length, 72, 'Must include +50 new fonts (22 -> 72 total)');
assert.equal(NAME_EFFECTS.length, 81, 'Must include +50 new name effects (31 -> 81 total)');
const shopFonts = NAME_FONTS.filter((fn) => fn.gemPrice > 0 && !fn.gachaPool && !fn.eventOnly);
assert.ok(shopFonts.length >= 40 && shopFonts.every((fn) => !fn.gachaPool && !fn.eventOnly && fn.gemPrice > 0), 'Shop fonts must exclude gacha/event items and never be free');
assert.ok(
  cosUiSrc.includes('NAME_FONTS.filter((fn) => fn.gemPrice > 0 && !fn.gachaPool && !fn.eventOnly)'),
  'Web Shop UI must filter out gacha/event fonts',
);
const xmasGachaFx = getNameGachaPool('FX');
const xmasGachaFonts = getNameGachaPool('FONT');
const xmasGachaPool = getNameGachaPool('XMAS');
assert.equal(xmasGachaFx.length, 10, 'Christmas Gacha must include 10 seasonal Christmas Name Effects (snowfall/aurora/ember/frost)');
assert.equal(xmasGachaFonts.length, 15, 'Christmas Gacha must include 15 seasonal Christmas Fonts');
assert.equal(xmasGachaPool.length, 25, 'Christmas Gacha banner must combine 10 FX + 15 Fonts');
assert.ok(xmasGachaFx.some((x) => x.item?.vfx === 'SNOWFALL') && xmasGachaFx.some((x) => x.item?.vfx === 'AURORA') && xmasGachaFx.some((x) => x.item?.vfx === 'EMBER'), 'Christmas Gacha FX must feature Snowfall, Aurora & Ember VFX');
assert.equal(xmasGachaPool.filter((x) => x.rarity === 'MYTHIC').length, 3, 'Christmas Gacha Mythic pool = 3');
assert.equal(xmasGachaPool.filter((x) => x.rarity === 'LEGENDARY').length, 5, 'Christmas Gacha Legendary pool = 5');
assert.equal(xmasGachaPool.filter((x) => x.rarity === 'EPIC').length, 10, 'Christmas Gacha Epic pool = 10');
assert.equal(NAME_GACHA_CONFIG.RATE_MYTHIC, 0.0075);
assert.equal(NAME_GACHA_CONFIG.RATE_LEGENDARY, 0.0325);
assert.equal(NAME_GACHA_CONFIG.RATE_EPIC, 0.135);
const gachaFxMythic = NAME_EFFECTS.find((x) => x.id === 'XMAS_GACHA_FX_BLIZZARD_CROWN');
assert.ok(gachaFxMythic && !isNameEffectUnlocked(gachaFxMythic, 999999, {}), 'Christmas Gacha Name VFX must require ownership');
const gachaFontMythic = NAME_FONTS.find((x) => x.id === 'XMAS_GACHA_FONT_NORTH_STAR');
assert.ok(gachaFontMythic && !isNameFontUnlocked(gachaFontMythic, {}), 'Christmas Gacha Name Font must require ownership');
const ticketPull = runNameStyleGachaPull({ gems: 0, gachaTickets: 1, ownedNameEffects: [], ownedNameFonts: [] }, 1, 'XMAS', true, () => 0.001);
assert.ok(ticketPull.success && ticketPull.results.length === 1 && ticketPull.patch.gachaTickets === 0 && ticketPull.results[0].rarity === 'MYTHIC');
const eventGachaUiSrc = fs.readFileSync(path.join(__dirname, '..', 'web', 'event_gacha_ui.js'), 'utf8');
assert.ok(eventGachaUiSrc.includes('data-xmastab="gacha"') && eventGachaUiSrc.includes('gumball-machine-canvas'), 'Gumball Gacha Machine must live inside Christmas Event');
assert.ok(eventGachaUiSrc.includes('drawBellSprite') && eventGachaUiSrc.includes('bladeTrail'), 'Christmas mini-game must include Golden Fever Bell & ice blade swipe trail');
assert.ok(cosUiSrc.includes('discord-profile-card') && cosUiSrc.includes('discord-ach-section') && cosUiSrc.includes('discord-collection-counters') && cosUiSrc.includes('data-achtab="ranks"'), 'Discord Profile must include animated banner, visible collection counts, and borderless Achievements showcase');
assert.ok(webAppSrc.includes("CORE_PAGER_TABS = ['home', 'search', 'rank', 'library', 'profile']"), 'Bottom nav & core pager must expose Rank as a dedicated core tab');
assert.ok(webAppSrc.includes('home-snow-tile') && webAppSrc.includes('id="home-open-xmas"'), 'Home screen must include compact falling-snow event tile');
assert.ok(cosUiSrc.includes('data-pub-achtab="frames"') && cosUiSrc.includes('data-pub-achtab="ranks"') && cosUiSrc.includes('data-pub-ranked='), 'Public Profile modal must display full unlocked Frames, Titles, and Ranked Discs');
assert.ok(!cosUiSrc.includes('rankedTracks.slice(0, 6)') && !cosUiSrc.includes('pubRankedList.slice(0, 8)'), 'Profile and Public Profile must render ALL ranked tracks without truncating to 6-8');
const expFrames = AVATAR_FRAMES.filter((f) => f.lottie || (f.peak && !f.eventOnly));
assert.equal(expFrames.length, 14, '14 experimental test frames must be quarantined from production');
assert.ok(expFrames.every((f) => !isFrameUnlocked(f, 999999, {})), 'Experimental test frames must NEVER be unlocked for free in production');
assert.ok(cosUiSrc.includes('PUBLIC_AVATAR_FRAMES'), 'Web UI must list only PUBLIC_AVATAR_FRAMES');
assert.ok(webAppSrc.includes('fetch_latest_windows_release') && webAppSrc.includes('WEB_WHATS_NEW'), 'Windows/Web updater must include rate-limit-free Atom fallback and What\'s New popup');

const tauriConf = JSON.parse(fs.readFileSync(path.join(__dirname, 'src-tauri', 'tauri.conf.json'), 'utf8'));
const args = tauriConf.app.windows[0].additionalBrowserArgs || '';
assert.ok(args.includes('--disable-background-timer-throttling'));
assert.ok(args.includes('--disable-backgrounding-occluded-windows'));
assert.ok(args.includes('--disable-renderer-backgrounding'));
assert.ok(args.includes('--autoplay-policy=no-user-gesture-required'));

console.log('SHIFT_LEFT_WEB_AND_DESKTOP_TESTS_PASSED');
