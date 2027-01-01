// Tecymisut Windows & Web — Full v1.2.31 Cosmetics, Flex VFX, Discord Shop, Quests, Social & Clean Profile UI
import {
  AVATAR_FRAMES, PUBLIC_AVATAR_FRAMES, CARD_EFFECTS, NAME_EFFECTS, NAME_FONTS, COSMETIC_COMBOS, PROFILE_TITLES, CARD_PALETTE,
  RARITY_META, FRAME_BY_ID, CARD_EFFECT_BY_ID, NAME_EFFECT_BY_ID, NAME_FONT_BY_ID, TITLE_BY_ID,
  argbToHex, isFrameUnlocked, isCardEffectUnlocked, isNameEffectUnlocked, isNameFontUnlocked,
  comboOriginalPrice, comboIsOwned, comboEffectivePrice, resolveFlexTheme,
  evaluateUnlockedTitleIds, evaluateQuests, TRACK_MASTERY_TIERS, getTrackMasteryTier,
  formatTrackMasteryDuration, renderValorantRankSvg,
} from './cosmetics.js';
import {
  PROFILE_BANNERS, BANNER_BY_ID, isBannerUnlocked, evaluateXmasQuests, SEASON_EVENT_META,
} from './event_gacha.js';
import { friendCodeOf, isNowPlayingLive, mergeRankedTracks } from './social.js';
import { tecyIcon } from './icons.js';
import { AAA_RIGGED_FRAMES, AAA_BADGE_FRAMES, AAA_CARD_EFFECTS } from './vfx_aaa.js';

const esc = (s) => String(s || '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

// ---- SHA-256 Admin Access Gate (owner email hash only — never stores plaintext email in repo) ----
const ADMIN_SALT = 'tecy-admin-v1:';
const ADMIN_EMAIL_HASH = '54a02f0135d0a69af9865e77c3c9eac2949e5da0973e90d43b5cf62b19236f49';
const SHA256_K = [
  0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
  0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
  0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
  0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
  0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
  0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
  0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
  0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2,
];

function sha256HexSync(str) {
  const bytes = new TextEncoder().encode(str);
  const bitLen = bytes.length * 8;
  const paddedLen = Math.ceil((bytes.length + 9) / 64) * 64;
  const buf = new Uint8Array(paddedLen);
  buf.set(bytes);
  buf[bytes.length] = 0x80;
  const view = new DataView(buf.buffer);
  view.setUint32(paddedLen - 8, Math.floor(bitLen / 0x100000000), false);
  view.setUint32(paddedLen - 4, bitLen >>> 0, false);

  let h0 = 0x6a09e667, h1 = 0xbb67ae85, h2 = 0x3c6ef372, h3 = 0xa54ff53a;
  let h4 = 0x510e527f, h5 = 0x9b05688c, h6 = 0x1f83d9ab, h7 = 0x5be0cd19;
  const w = new Uint32Array(64);
  const rotr = (x, n) => (x >>> n) | (x << (32 - n));

  for (let off = 0; off < paddedLen; off += 64) {
    for (let i = 0; i < 16; i++) w[i] = view.getUint32(off + i * 4, false);
    for (let i = 16; i < 64; i++) {
      const s0 = rotr(w[i - 15], 7) ^ rotr(w[i - 15], 18) ^ (w[i - 15] >>> 3);
      const s1 = rotr(w[i - 2], 17) ^ rotr(w[i - 2], 19) ^ (w[i - 2] >>> 10);
      w[i] = (w[i - 16] + s0 + w[i - 7] + s1) >>> 0;
    }
    let a = h0, b = h1, c = h2, d = h3, e = h4, f = h5, g = h6, h = h7;
    for (let i = 0; i < 64; i++) {
      const S1 = rotr(e, 6) ^ rotr(e, 11) ^ rotr(e, 25);
      const ch = (e & f) ^ (~e & g);
      const t1 = (h + S1 + ch + SHA256_K[i] + w[i]) >>> 0;
      const S0 = rotr(a, 2) ^ rotr(a, 13) ^ rotr(a, 22);
      const maj = (a & b) ^ (a & c) ^ (b & c);
      const t2 = (S0 + maj) >>> 0;
      h = g; g = f; f = e; e = (d + t1) >>> 0;
      d = c; c = b; b = a; a = (t1 + t2) >>> 0;
    }
    h0 = (h0 + a) >>> 0; h1 = (h1 + b) >>> 0; h2 = (h2 + c) >>> 0; h3 = (h3 + d) >>> 0;
    h4 = (h4 + e) >>> 0; h5 = (h5 + f) >>> 0; h6 = (h6 + g) >>> 0; h7 = (h7 + h) >>> 0;
  }
  return [h0, h1, h2, h3, h4, h5, h6, h7].map((x) => x.toString(16).padStart(8, '0')).join('');
}

export function isAdminEmail(email) {
  if (!email || typeof email !== 'string') return false;
  const actual = sha256HexSync(ADMIN_SALT + email.trim().toLowerCase());
  if (actual.length !== ADMIN_EMAIL_HASH.length) return false;
  let diff = 0;
  for (let i = 0; i < actual.length; i++) diff |= actual.charCodeAt(i) ^ ADMIN_EMAIL_HASH.charCodeAt(i);
  return diff === 0;
}

export function trOf(lang, vi, en) {
  return lang === 'EN' ? en : vi;
}

export function fmtTotalLang(sec, lang = 'VI') {
  const s = Math.max(0, Math.floor(sec || 0));
  const h = Math.floor(s / 3600);
  const m = Math.floor((s % 3600) / 60);
  if (lang === 'EN') return h > 0 ? `${h}h ${m}m` : m > 0 ? `${m}m` : `${s}s`;
  return h > 0 ? `${h}g ${m}p` : m > 0 ? `${m} phút` : `${s} giây`;
}

// ---- 1. Framed Avatar (52 frames incl. 10,000h Supreme 3D flapping wings + spinning halo) ----
export function renderFramedAvatar({ avatarUrl, name = 'T', frameId = 'NONE', size = 64, secretLocked = false, clickId = '' }) {
  const f = FRAME_BY_ID[frameId] || FRAME_BY_ID.NONE;
  const hasFrame = f && f.id !== 'NONE';
  const c0 = f?.colors?.[0] || '#2ee6a6';
  const c1 = f?.colors?.[1] || c0;
  const innerRatio = f.id === 'ARCANE_MAESTRO' ? 0.54
    : (f.id === 'THUNDER_GOD' || f.id === 'ROYAL_DRAGON' || f.id === 'INK_ECLIPSE' || f.id === 'CHRONO_MASTER') ? 0.58
    : f.id === 'SHARK_FANG' ? 0.62
    : f.peak ? 0.629
    : f.lottie ? 0.66
    : f.art ? 0.65
    : 0.84;
  const innerSize = hasFrame ? Math.round(size * innerRatio) : size;
  const letter = esc((name || 'T').trim().slice(0, 1).toUpperCase() || 'T');
  const idAttr = clickId ? `id="${clickId}"` : '';

  let backOverlay = '';
  let overlay = '';
  if (f.id === 'ETERNAL_SOVEREIGN') {
    if (secretLocked) {
      overlay = `<img class="af-art" style="width:${Math.round(size * 1.18)}px;height:${Math.round(size * 1.18)}px" src="./assets/frames/frame_supreme_locked.webp" alt="???" />`;
    } else {
      const sup = Math.round(size * 1.48);
      overlay = `
        <div class="af-halo" style="width:${Math.round(sup * 0.40)}px;height:${Math.round(sup * 0.10)}px;top:${Math.round((size - sup) / 2 + sup * 0.08)}px"></div>
        <img class="af-art af-wing-l" style="width:${sup}px;height:${sup}px" src="./assets/frames/frame_supreme_wing_left.webp" alt="" />
        <img class="af-art af-wing-r" style="width:${sup}px;height:${sup}px" src="./assets/frames/frame_supreme_wing_right.webp" alt="" />
        <img class="af-art" style="width:${sup}px;height:${sup}px" src="./assets/frames/frame_supreme_core.webp" alt="${esc(f.label)}" />
      `;
    }
  } else if (f.peak && !secretLocked) {
    const peakSz = Math.round(size * 1.48);
    backOverlay = `<canvas class="af-peak-back peak-frame-canvas" data-peak-frame="${f.id}" data-peak-layer="back" style="width:${peakSz}px;height:${peakSz}px" aria-hidden="true"></canvas>`;
    overlay = `<canvas class="af-art af-peak-front peak-frame-canvas" data-peak-frame="${f.id}" data-peak-layer="front" style="width:${peakSz}px;height:${peakSz}px" aria-label="${esc(f.label)}"></canvas>`;
  } else if (f.lottie && !secretLocked) {
    const lotSz = Math.round(size * 1.28);
    overlay = `<div class="af-art af-lottie-host" data-lottie-src="${esc(f.lottie)}" style="width:${lotSz}px;height:${lotSz}px;pointer-events:none" aria-label="${esc(f.label)}"></div>`;
  } else if (f.art && AAA_RIGGED_FRAMES.has(f.id) && !secretLocked) {
    const artSz = Math.round(size * 1.24);
    overlay = `<canvas class="af-art aaa-frame-canvas" data-aaa-frame="${f.id}" style="width:${artSz}px;height:${artSz}px" aria-label="${esc(f.label)}"></canvas>`;
  } else if (f.art) {
    const artSz = Math.round(size * 1.10);
    overlay = `<img class="af-art" style="width:${artSz}px;height:${artSz}px;--fc:${c0}" src="${f.art}" alt="${esc(f.label)}" />`;
  } else if (hasFrame) {
    overlay = `<div class="af-ring ${f.animated ? 'af-ring-spin' : ''}" style="--c0:${c0};--c1:${c1};--c2:${f.colors?.[2] || c0}"></div>`;
  }

  return `
    <div class="af-box ${hasFrame ? 'has-frame' : ''} ${clickId ? 'clickable' : ''}" ${idAttr} style="width:${size}px;height:${size}px;--fc:${c0}">
      ${backOverlay}
      <div class="af-inner" style="width:${innerSize}px;height:${innerSize}px;font-size:${Math.round(innerSize * 0.40)}px">
        ${f.id === 'ETERNAL_SOVEREIGN' && secretLocked
          ? `<span style="color:#d8b4fe;font-weight:900">???</span>`
          : avatarUrl
            ? `<img src="${esc(avatarUrl)}" alt="${esc(name)}" />`
            : `<span>${letter}</span>`}
      </div>
      ${overlay}
    </div>
  `;
}

// ---- 2. Styled Profile Name (Effects + Snowfall/Aurora/Ember Particle Overlay + Fonts + LIMIT support) ----
export function renderStyledName({ text, effectId = 'DEFAULT', fontId = 'DEFAULT', sizePx = 20, extraClass = '' }) {
  const fx = NAME_EFFECT_BY_ID[effectId] || NAME_EFFECT_BY_ID.DEFAULT;
  const fn = NAME_FONT_BY_ID[fontId] || NAME_FONT_BY_ID.DEFAULT;
  const scaled = Math.round(sizePx * (fn?.scale || 1));
  const fam = fn?.cssFamily ? `font-family:'${fn.cssFamily}','Segoe UI Variable','Segoe UI',sans-serif;` : '';
  const lSp = fn?.letterSpacing ? `letter-spacing:${fn.letterSpacing};` : '';
  const tTr = fn?.textTransform ? `text-transform:${fn.textTransform};` : '';
  const fSt = fn?.fontStyle ? `font-style:${fn.fontStyle};` : '';
  const colors = fx?.colors || ['#FFFFFF'];
  const isGrad = colors.length > 1;
  const grad = isGrad ? `background-image:linear-gradient(90deg,${[...colors, colors[0]].join(',')});` : `color:${colors[0]};`;
  const glow = fx?.glow ? `filter:drop-shadow(0 0 8px ${fx.glow}99);` : '';
  const glitchCls = fx?.specialStyle === 'glitch' ? 'name-glitch' : fx?.specialStyle === 'prism' ? 'name-prism' : '';
  const vfx = fx?.vfx || 'NONE';
  let vfxLayer = '';
  if (vfx === 'SNOWFALL') {
    vfxLayer = `<span class="name-vfx-layer vfx-snow" aria-hidden="true">${[8, 22, 39, 54, 71, 86].map((left, i) => `<i style="left:${left}%;animation-delay:-${(i * 0.42).toFixed(2)}s;animation-duration:${(2.0 + (i % 3) * 0.55).toFixed(2)}s"></i>`).join('')}</span>`;
  } else if (vfx === 'AURORA') {
    vfxLayer = `<span class="name-vfx-layer vfx-aurora" style="--ac0:${colors[0]};--ac1:${colors[1] || colors[0]};--ac2:${colors[2] || colors[0]}" aria-hidden="true"></span>`;
  } else if (vfx === 'EMBER' || vfx === 'FLAME') {
    vfxLayer = `<span class="name-vfx-layer vfx-ember" style="--ec:${colors[0]}" aria-hidden="true">${[10, 28, 46, 65, 83].map((left, i) => `<i style="left:${left}%;animation-delay:-${(i * 0.36).toFixed(2)}s;animation-duration:${(1.7 + (i % 3) * 0.45).toFixed(2)}s"></i>`).join('')}</span>`;
  } else if (vfx === 'FROST' || vfx === 'SPARKLE' || vfx === 'PRISM') {
    vfxLayer = `<span class="name-vfx-layer vfx-sparkle" style="--sc:${colors[0]}" aria-hidden="true">${[12, 38, 66, 88].map((left, i) => `<i style="left:${left}%;animation-delay:-${(i * 0.45).toFixed(2)}s"></i>`).join('')}</span>`;
  }
  const vfxGlyph = vfx !== 'NONE'
    ? ({ SPARKLE: 'sparkles', FLAME: 'flame', EMBER: 'flame', THUNDER: 'lightning', PETALS: 'sakura', FROST: 'snowflake', SNOWFALL: 'snowflake', AURORA: 'sparkles', PRISM: 'card_vfx' }[vfx] || '')
    : '';
  return `<span class="styled-name-wrap ${extraClass}">${vfxLayer}<span class="styled-name ${isGrad ? 'grad' : ''} ${fx?.animated ? 'anim' : ''} ${glitchCls}" style="font-size:${scaled}px;${fam}${lSp}${tTr}${fSt}${grad}${glow}">${esc(text)}${vfxGlyph ? ` <span class="name-vfx-glyph">${tecyIcon(vfxGlyph, Math.max(12, Math.round(scaled * 0.62)))}</span>` : ''}</span></span>`;
}

// ---- 3. Title Badge ----
export function renderTitleBadge(titleId, lang = 'VI', compact = false, revealed = true) {
  const t = TITLE_BY_ID[titleId];
  if (!t) return '';
  const secretLocked = t.isSecret && !revealed;
  const isSupreme = t.id === 'eternal_sovereign' && !secretLocked;
  const isMythic = t.category === 'MYTHIC';
  const label = secretLocked
    ? trOf(lang, '??? · Bí Ẩn Tối Thượng', '??? · Supreme Mystery')
    : (lang === 'EN' ? t.badgeEn : t.badge);
  const cls = isSupreme ? 'title-badge supreme' : isMythic ? 'title-badge mythic' : 'title-badge';
  const limitHtml = t.isLimit ? `<span class="limit-pill mini">LIMIT</span>` : '';
  return `<span class="${cls} ${compact ? 'compact' : ''}" style="--tc:${secretLocked ? '#C084FC' : t.color}">${tecyIcon(secretLocked ? 'mystery' : t.icon, compact ? 12 : 14)}<span>${esc(label)}</span>${limitHtml}</span>`;
}

// ---- 4. Card Effect Overlay (32 Effects, 6 AAA 60fps Canvas VFX) & Cinematic Profile Flex Overlay ----
export function renderCardEffectLayer(cardEffectId) {
  if (!cardEffectId || cardEffectId === 'NONE') return '';
  if (AAA_CARD_EFFECTS.has(cardEffectId)) {
    return `<canvas class="aaa-card-canvas" data-aaa-card="${cardEffectId}" aria-hidden="true"></canvas>`;
  }
  const fx = CARD_EFFECT_BY_ID[cardEffectId];
  if (!fx) return '';
  const c0 = fx.colors[0] || '#2ee6a6';
  const c1 = fx.colors[1] || c0;
  const c2 = fx.colors[2] || c1;
  const cls = cardEffectId.toLowerCase();
  const particles = Array.from({ length: 14 }, (_, i) => {
    const left = ((i * 37 + 7) % 94) + 3;
    const delay = ((i * 0.43) % 4.5).toFixed(2);
    const dur = (3.4 + (i % 4) * 1.1).toFixed(2);
    const sz = 4 + (i % 4) * 2;
    const col = i % 3 === 0 ? c0 : i % 3 === 1 ? c1 : c2;
    return `<i style="left:${left}%;animation-delay:-${delay}s;animation-duration:${dur}s;width:${sz}px;height:${sz}px;background:${col};box-shadow:0 0 10px ${col}"></i>`;
  }).join('');
  return `<div class="card-vfx-layer vfx-${cls}" style="--vc0:${c0};--vc1:${c1};--vc2:${c2}" aria-hidden="true">${particles}</div>`;
}

export function renderFlexOverlay(frameId, cardEffectId, flexNonce = 0) {
  const theme = resolveFlexTheme(frameId, cardEffectId);
  if (theme === 'NONE') return '';
  return `<canvas class="aaa-flex-canvas" data-aaa-flex="${theme}" data-nonce="${flexNonce}" aria-hidden="true"></canvas>`;
}

// ---- 5. Live "Now Playing" Music Presence Card ----
export function renderNowPlayingCard({ title, artist, thumbUrl, actionLabel, btnId = '', lang = 'VI' }) {
  return `
    <div class="np-live-card ${btnId ? 'clickable' : ''}" ${btnId ? `id="${btnId}"` : ''}>
      <div class="np-art">${thumbUrl ? `<img src="${esc(thumbUrl)}" alt=""/>` : tecyIcon('music_note', 20)}</div>
      <div class="grow" style="min-width:0">
        <div class="np-live-tag">
          <span class="np-dot"></span>
          <span>${trOf(lang, 'ĐANG NGHE NHẠC', 'LISTENING NOW')}</span>
          <span class="np-eq"><i></i><i></i><i></i></span>
        </div>
        <div class="trunc" style="font-weight:800;font-size:13.5px;color:#fff">${esc(title)}</div>
        ${artist ? `<div class="trunc" style="font-size:11.5px;color:rgba(255,255,255,0.68)">${esc(artist)}</div>` : ''}
      </div>
      ${actionLabel ? `<span class="np-action-pill">▶ ${esc(actionLabel)}</span>` : ''}
    </div>
  `;
}

// ---- 6. Discord-Style Rich Profile View (Animated Banner + Achievements Showcase: Titles / Frames / Ranks) ----
export function renderProfileTab({ library, authState, player, ui, ico, totalSec, totalDone }) {
  const p = library.profile;
  const lang = p.language || 'VI';
  const t = (vi, en) => trOf(lang, vi, en);
  const eco = p.economy || {};
  const cardHex = argbToHex(p.profileCardColorHex, '#142E27');
  const bannerId = p.profileBanner || 'BANNER_DEFAULT';
  const bannerObj = BANNER_BY_ID[bannerId] || BANNER_BY_ID.BANNER_DEFAULT;
  const frameObj = FRAME_BY_ID[p.avatarFrame] || FRAME_BY_ID.NONE;
  const frameAccent = frameObj.colors[0] || '#2ee6a6';
  const eligible = evaluateUnlockedTitleIds(library);
  const claimedSet = new Set(eco.claimedTitleIds || []);
  const unclaimedTitles = [...eligible].filter((id) => !claimedSet.has(id)).length;
  const quests = evaluateQuests(library, lang);
  const claimableQuests = quests.daily.filter((q) => q.canClaim).length + quests.weekly.filter((q) => q.canClaim).length;
  const xmasQuests = evaluateXmasQuests(library, lang);
  const xmasClaimable = xmasQuests.filter((q) => q.canClaim).length;
  const activeTitleId = p.selectedTitleId && (claimedSet.has(p.selectedTitleId) || (p.selectedTitleId === 'newbie' && eligible.has('newbie')))
    ? p.selectedTitleId : null;
  const isSupreme = p.avatarFrame === 'ETERNAL_SOVEREIGN';
  const pinOn = Boolean(ui.pinOn);
  const recap = ui.recapData || { top: [] };

  // Compute achieved Titles, Frames & Ranked Vinyl Tracks for Discord "Đã đạt được" Showcase
  const unlockedTitles = PROFILE_TITLES.filter((tl) => claimedSet.has(tl.id) || (tl.id === 'newbie' && eligible.has('newbie')));
  const totalFramesCount = PUBLIC_AVATAR_FRAMES.length - 1;
  const totalTitlesCount = PROFILE_TITLES.length;
  const unlockedFrames = PUBLIC_AVATAR_FRAMES.filter((f) => f.id !== 'NONE' && isFrameUnlocked(f, totalSec, eco));
  const listenByTrack = new Map();
  const trackMeta = new Map();
  const allKnown = [
    ...(library.recent || []),
    ...(library.liked || []),
    ...(library.playlists || []).flatMap((pl) => pl.tracks || []),
    ...(library.linkedCollections || []).flatMap((col) => col.tracks || []),
  ];
  for (const tk of allKnown) {
    if (tk?.id && !trackMeta.has(tk.id)) trackMeta.set(tk.id, tk);
  }
  for (const ev of (library.listenEvents || [])) {
    if (!ev?.trackId) continue;
    listenByTrack.set(ev.trackId, (listenByTrack.get(ev.trackId) || 0) + Math.max(0, Number(ev.listenedSec || 0)));
    if (!trackMeta.has(ev.trackId)) {
      trackMeta.set(ev.trackId, { id: ev.trackId, title: ev.title || 'Track', artist: ev.artist || '', thumbUrl: ev.thumbUrl || null });
    }
  }
  const rankedTracks = [];
  const rankCounts = Object.fromEntries(TRACK_MASTERY_TIERS.map((tr) => [tr.id, 0]));
  for (const [tid, sec] of listenByTrack.entries()) {
    const tier = getTrackMasteryTier(sec);
    if (!tier) continue;
    rankCounts[tier.id] += 1;
    rankedTracks.push({ track: trackMeta.get(tid), listenSec: sec, tier });
  }
  rankedTracks.sort((a, b) => b.listenSec - a.listenSec);
  const achTab = ui.profAchTab || 'frames';

  const syncDot = ui.syncStatus === 'error' ? '#ffb74d' : '#23a55a';
  const syncTxt = authState.session
    ? (ui.syncStatus === 'syncing' ? t('Đang đồng bộ...', 'Syncing...')
      : ui.syncStatus === 'error' ? t('Lỗi đồng bộ · Thử lại', 'Sync error · Retry')
      : `${t('Trực tuyến', 'Online')} · ${(authState.session.email || '').split('@')[0]}`)
    : t('Chế độ khách · Đăng nhập Google', 'Guest · Sign in with Google');

  return `
    <div class="prof-shell discord-prof-shell">
      <!-- 1. Top Bar -->
      <div class="row between wrap" style="margin-bottom:12px;gap:8px">
        <div class="row" style="gap:8px">
          <h2 class="page-title" style="margin:0">${t('Hồ sơ', 'Profile')}</h2>
          <span class="badge">${esc(friendCodeOf(authState.session?.userId))}</span>
        </div>
        <div class="row wrap" style="gap:6px">
          ${isAdminEmail(authState.session?.email) ? `<button class="pill-btn sm" id="prof-open-admin" style="font-weight:800;letter-spacing:0.5px">ADMIN</button>` : ''}
          <button class="gem-pill" id="prof-open-store" title="${t('Mở Cửa hàng Gem', 'Open Gem Shop')}">${tecyIcon('gem', 15)} <span>${Number(eco.gems || 0).toLocaleString()}</span></button>
          <button class="pill-btn sm" id="prof-toggle-settings">${ico('sliders', 15)}<span>${ui.settingsOpen ? t('Đóng', 'Close') : t('Cài đặt', 'Settings')}</span></button>
        </div>
      </div>

      <!-- 2. Matte Monochrome Discord-Style Profile Card (Card VFX merged into Banner with silky middle blur fade) -->
      <div class="discord-profile-card">
        ${renderFlexOverlay(p.avatarFrame, p.profileCardEffect, ui.flexNonce)}

        <div class="discord-banner">
          <canvas class="profile-banner-canvas" data-banner-id="${esc(bannerId)}" data-banner-tint="${esc(cardHex)}"></canvas>
          ${renderCardEffectLayer(p.profileCardEffect)}
          <div class="discord-banner-feather" aria-hidden="true"></div>
          <div class="discord-banner-top-pills">
            ${bannerObj.isLimit ? `<span class="limit-pill">${esc(bannerObj.seasonTag || 'LIMIT')}</span>` : ''}
            <button class="discord-banner-edit" id="prof-edit-banner">${t('Đổi nền', 'Banner')}</button>
          </div>
        </div>

        <div class="discord-body">
          <div class="discord-body-inner">
            <div class="discord-avatar-row">
              <div class="discord-avatar-anchor">
                ${renderFramedAvatar({ avatarUrl: p.avatarPath, name: p.name, frameId: p.avatarFrame, size: 92, clickId: 'prof-avatar-edit' })}
                <span class="discord-status-dot" title="${player.playing ? t('Đang nghe nhạc', 'Listening') : t('Trực tuyến', 'Online')}"></span>
              </div>
              <div class="discord-collection-counters" title="${t('Bộ sưu tập đã mở khóa', 'Unlocked Collection')}">
                <button class="coll-stat" data-achtab="frames"><strong>${unlockedFrames.length}<span>/${totalFramesCount}</span></strong><em>${t('Khung', 'Frames')}</em></button>
                <button class="coll-stat" data-achtab="titles"><strong>${unlockedTitles.length}<span>/${totalTitlesCount}</span></strong><em>${t('Danh hiệu', 'Titles')}</em></button>
                <button class="coll-stat" data-achtab="ranks"><strong>${rankedTracks.length}</strong><em>Rank</em></button>
              </div>
            </div>

            <div class="discord-identity-clean">
              <div class="row wrap" style="gap:8px;align-items:center">
                ${renderStyledName({ text: p.name, effectId: p.nameEffect, fontId: p.nameFont, sizePx: 23 })}
                ${isSupreme ? `<span class="badge">10.000H SUPREME</span>` : ''}
              </div>
              <div class="row wrap" style="gap:8px;align-items:center;margin-top:5px">
                ${activeTitleId ? renderTitleBadge(activeTitleId, lang, true) : ''}
                ${frameObj.isLimit ? `<span class="limit-pill mini">${esc(frameObj.seasonTag || 'LIMIT')}</span>` : ''}
                ${authState.session ? `
                  <button class="prof-sync-line" id="btn-sync" style="background:none;border:0;padding:0;cursor:pointer">
                    <span class="dot" style="background:${syncDot}"></span>
                    <span>${esc(syncTxt)}</span>
                  </button>` : `
                  <button class="pill-btn primary sm" id="btn-prof-gg" data-gg-login="1">${t('Đăng nhập Google', 'Sign in with Google')}</button>`}
              </div>

              ${player.track && player.playing ? `<div style="margin-top:12px">${renderNowPlayingCard({
                title: player.track.title,
                artist: player.track.artist,
                thumbUrl: player.track.thumbUrl,
                actionLabel: t('Mở', 'Open'),
                btnId: 'prof-open-np',
                lang,
              })}</div>` : ''}

              <div class="discord-quick-actions">
                <button class="pill-btn sm" id="prof-open-cust" style="flex:1;justify-content:center">${t('Tùy chỉnh hồ sơ', 'Edit Profile')}</button>
                <button class="pill-btn primary sm" id="prof-open-store-2" style="flex:1;justify-content:center">${t('Cửa hàng', 'Shop')}</button>
              </div>

              <div class="discord-stats-bar" id="btn-recap" title="${t('Chạm để xem Recap chi tiết', 'Click to view Recap')}">
                <div class="stat-cell"><div class="stat-val">${fmtTotalLang(totalSec, lang)}</div><div class="stat-lbl">${t('Tổng nghe', 'Total Time')}</div></div>
                <div class="stat-div"></div>
                <div class="stat-cell"><div class="stat-val">${totalDone}</div><div class="stat-lbl">${t('Lượt nghe', 'Plays')}</div></div>
                <div class="stat-div"></div>
                <div class="stat-cell"><div class="stat-val">${(library.liked || []).length}</div><div class="stat-lbl">${t('Yêu thích', 'Favorites')}</div></div>
                <span style="color:var(--muted);font-size:16px">›</span>
              </div>
            </div>

            <!-- 3. Borderless "Đã đạt được" Showcase (Khung AVT · Danh hiệu · Rank đĩa) -->
            <div class="discord-ach-section">
              <div class="row between wrap" style="gap:8px;margin-bottom:10px">
                <div class="row wrap" style="gap:8px;align-items:baseline">
                  <span style="font-weight:800;font-size:14.5px">${t('Đã đạt được', 'Collection')}</span>
                  <span class="track-sub" style="font-size:11.5px">${unlockedFrames.length}/${totalFramesCount} ${t('khung', 'frames')} · ${unlockedTitles.length}/${totalTitlesCount} ${t('danh hiệu', 'titles')} · ${rankedTracks.length} rank</span>
                </div>
                <div class="discord-ach-tabs">
                  <button class="ach-tab ${achTab === 'frames' ? 'active' : ''}" data-achtab="frames">${t('Khung AVT', 'Frames')} (${unlockedFrames.length})</button>
                  <button class="ach-tab ${achTab === 'titles' ? 'active' : ''}" data-achtab="titles">${t('Danh hiệu', 'Titles')} (${unlockedTitles.length})</button>
                  <button class="ach-tab ${achTab === 'ranks' ? 'active' : ''}" data-achtab="ranks">${t('Rank đĩa', 'Ranks')} (${rankedTracks.length})</button>
                </div>
              </div>

              ${achTab === 'frames' ? `
                <div class="ach-frame-grid">
                  ${unlockedFrames.length ? unlockedFrames.slice(0, 18).map((f) => `
                    <button class="ach-frame-tile ${p.avatarFrame === f.id ? 'active' : ''}" data-equip="frame:${f.id}" title="${esc(lang === 'EN' ? f.labelEn : f.label)}">
                      ${f.isLimit ? `<span class="limit-pill mini" style="position:absolute;top:2px;right:4px;z-index:4">LIMIT</span>` : ''}
                      ${renderFramedAvatar({ avatarUrl: p.avatarPath, name: p.name, frameId: f.id, size: 60 })}
                      <span class="trunc ach-frame-lbl">${p.avatarFrame === f.id ? '● ' : ''}${esc(lang === 'EN' ? f.labelEn : f.label)}</span>
                    </button>`).join('') : `<div class="track-sub">${t('Chưa mở khóa khung nào — thử Sự kiện Tết 2027 hoặc Cửa hàng!', 'No frames unlocked yet!')}</div>`}
                </div>
                ${unlockedFrames.length > 18 ? `<div class="track-sub" style="margin-top:8px">+${unlockedFrames.length - 18} ${t('khung khác trong Tùy chỉnh → Khung AVT', 'more in Customize → Frames')}</div>` : ''}
              ` : achTab === 'titles' ? `
                <div class="ach-pill-grid">
                  ${unlockedTitles.length ? unlockedTitles.slice(0, 20).map((tl) => `
                    <button class="ach-title-btn ${p.selectedTitleId === tl.id ? 'active' : ''}" data-equip="title:${tl.id}" title="${t('Bấm để gắn danh hiệu', 'Click to equip')}">
                      ${renderTitleBadge(tl.id, lang, true, true)}
                    </button>`).join('') : `<div class="track-sub">${t('Chưa mở khóa danh hiệu nào.', 'No titles unlocked yet.')}</div>`}
                </div>
                ${unlockedTitles.length > 20 ? `<div class="track-sub" style="margin-top:8px">+${unlockedTitles.length - 20} ${t('danh hiệu khác trong Tùy chỉnh → Danh hiệu', 'more in Customize → Titles')}</div>` : ''}
              ` : `
                <div class="ach-rank-summary">
                  ${[...TRACK_MASTERY_TIERS].reverse().map((tier) => `
                    <div class="ach-rank-chip" style="--tc:${tier.color}">
                      ${renderValorantRankSvg(tier.id, 22)}
                      <div>
                        <div style="font-size:11px;font-weight:800;color:${tier.color}">${lang === 'EN' ? tier.labelEn : tier.labelVi}</div>
                        <div style="font-size:12px;font-weight:700">${rankCounts[tier.id] || 0}</div>
                      </div>
                    </div>`).join('')}
                </div>
                ${rankedTracks.length ? `
                  <div class="ach-ranked-list">
                    ${rankedTracks.map((entry, idx) => `
                      <div class="ach-ranked-row" data-own-ranked="${idx}" style="cursor:pointer">
                        ${renderValorantRankSvg(entry.tier.id, 24)}
                        <div class="grow" style="min-width:0">
                          <div class="trunc" style="font-weight:700;font-size:12.5px">${esc(entry.track?.title || 'Track')}</div>
                          <div class="track-sub trunc" style="font-size:11px">${esc(entry.track?.artist || '')}</div>
                        </div>
                        <span style="font-size:11px;font-weight:700;color:${entry.tier.color}">${lang === 'EN' ? entry.tier.labelEn : entry.tier.labelVi} · ${formatTrackMasteryDuration(entry.listenSec, lang)}</span>
                      </div>`).join('')}
                  </div>` : `<div class="track-sub" style="padding:8px 0">${t('Nghe một bài đủ 10 phút để lên hạng Sắt và hiện tại đây.', 'Listen 10m to a song to unlock Iron rank.')}</div>`}
                <button class="pill-btn sm" id="ach-open-showcase" style="margin-top:10px;width:100%;justify-content:center">${tecyIcon('trophy', 14)} ${t('Mở tab Rank đĩa nhạc →', 'Open Rank Tab →')}</button>
              `}
            </div>
          </div>
        </div>
      </div>

      ${ui.recapOpen ? (() => {
        const yrs = recap.availableYears || [2026];
        const bkSec = recap.breakdownSeconds || [];
        const bkLbl = recap.breakdownLabels || [];
        const bkMax = Math.max(1, ...bkSec);
        const peakIdx = bkSec.length ? bkSec.indexOf(Math.max(...bkSec)) : -1;
        return `
        <div class="recap-ed-panel">
          <div class="recap-ed-cover" id="btn-open-recap-book" role="button" tabindex="0">
            <div class="recap-ed-kicker">
              <span>TECYMISUT EDITION · ${esc((recap.periodLabel || 'NĂM 2026').toUpperCase())}</span>
              <span class="recap-ed-dot"></span>
            </div>
            <div class="recap-ed-hero-row">
              <div class="recap-ed-year">${esc(String(recap.editionYear || 2026))}</div>
              <div class="recap-ed-cta-col">
                <div class="recap-ed-total">${fmtTotalLang(recap.totalSec || 0, lang)}</div>
                <div class="recap-ed-sub">${recap.totalPlays || 0} ${t('lượt hoàn tất', 'plays')} · ${recap.activeDays || 0} ${t('ngày', 'days')}</div>
                <span class="recap-ed-flip-btn">${t('Mở Tập San 6 Trang (Lật 3D) →', 'Open 6-Page Book (3D Flip) →')}</span>
              </div>
            </div>
          </div>

          <div class="recap-vault-bar">
            <div class="row between" style="margin-bottom:8px">
              <span class="recap-ed-sec-lbl" style="margin:0">${t('HỘP VÉ LƯU NIỆM', 'SAVED TICKET VAULT')} (${(library.savedRecapTickets || []).length})</span>
              <button class="recap-vault-save-link" id="btn-save-recap-ticket">+ ${t(`Lưu vé ${recap.editionYear || 2026}`, `Save ${recap.editionYear || 2026} stub`)}</button>
            </div>
            ${(library.savedRecapTickets || []).length ? `
              <div class="recap-vault-row">
                ${(library.savedRecapTickets || []).map((tk) => `
                  <button class="recap-mini-stub" data-open-saved-ticket="${esc(tk.id)}">
                    <div class="ms-top"><span>ADMIT ONE</span><span class="ms-red">VERIFIED</span></div>
                    <div class="ms-yr">${esc(tk.editionYear || '2026')}</div>
                    <div class="ms-sub trunc">${esc(tk.periodLabel || '')}</div>
                    <div class="ms-dur">${fmtTotalLang(tk.totalSeconds || 0, lang)}</div>
                    ${tk.artistRankLabel ? `<div class="ms-rank trunc">${esc(tk.artistRankLabel)}</div>` : ''}
                  </button>`).join('')}
              </div>` : `<div class="track-sub" style="font-size:11.5px">${t('Lưu cuống vé ở trang cuối Tập San (hoặc bấm + Lưu vé) để mở xem lại bất cứ lúc nào.', 'Save the concert stub on Page 6 to view it again anytime.')}</div>`}
          </div>

          <div class="recap-ed-controls">
            <div class="row wrap" style="gap:6px">
              ${yrs.map((y) => `<button class="recap-ed-chip ${ui.recapPeriod === 'year' && Number(recap.targetYear) === Number(y) ? 'active' : ''}" data-ry="${y}">${t('Năm', 'Year')} ${y}</button>`).join('')}
              <button class="recap-ed-chip ${ui.recapPeriod === 'month' ? 'active' : ''}" data-rp="month">${t('Tháng này', 'Month')}</button>
              <button class="recap-ed-chip ${ui.recapPeriod === 'all' ? 'active' : ''}" data-rp="all">${t('Tất cả', 'All')}</button>
            </div>
          </div>

          ${bkSec.length && (recap.totalSec || 0) > 0 ? `
            <div class="recap-ed-chart">
              <div class="recap-ed-sec-lbl">${t('NHỊP ĐIỆU NGHE NHẠC', 'LISTENING RHYTHM')} · ${t('GIỜ VÀNG', 'GOLDEN HOUR')} ${String(recap.peakHour || 0).padStart(2, '0')}:00</div>
              <div class="recap-ed-bars">
                ${bkSec.map((sec, idx) => {
                  const pct = Math.max(4, Math.round((sec / bkMax) * 100));
                  const isPeak = idx === peakIdx && sec > 0;
                  return `<div class="recap-ed-bar-col"><div class="recap-ed-bar-track"><div class="recap-ed-bar-fill ${isPeak ? 'peak' : ''}" style="height:${pct}%"></div></div><span>${esc(bkLbl[idx] || '')}</span></div>`;
                }).join('')}
              </div>
            </div>` : ''}

          <div class="recap-ed-list">
            <div class="recap-ed-sec-lbl">SIDE A · ${t('BÀI HÁT NGHE NHIỀU NHẤT', 'TOP TRACKS BY TIME')}</div>
            ${recap.top.length ? recap.top.map((s, i) => `
              <div class="recap-ed-track-row" data-recap-play-idx="${i}">
                <span class="recap-ed-num">${String(i + 1).padStart(2, '0')}</span>
                <div class="grow" style="min-width:0">
                  <div class="trunc" style="font-weight:700;font-size:13px;color:#F4EFE6">${esc(s.title)}</div>
                  <div class="trunc" style="font-size:11.5px;color:#8E8E93">${esc(s.artist)}</div>
                </div>
                <span class="recap-ed-dur">${fmtTotalLang(s.totalSec || 0, lang)}</span>
              </div>`).join('') : `<div class="track-sub" style="padding:10px 0">${t('Chưa có dữ liệu nghe trong giai đoạn này. Thử chọn Năm 2026 hoặc Tất cả.', 'No listening data in this period yet. Try Year 2026 or All.')}</div>`}
          </div>
        </div>`;
      })() : ''}

      <!-- 4. Single Unified Compact Menu (Monochrome, zero rainbow buttons) -->
      <div class="compact-menu">
        <button class="menu-row" id="menu-xmas">
          <span class="menu-ico" style="color:#E5B85B">${tecyIcon('sparkles', 18)}</span><span class="grow">${t('Sự kiện Tết Đinh Mùi 2027 & Quay Lì Xì', 'Tet 2027 Event & Lucky Gacha')} <span class="limit-pill mini" style="margin-left:5px">LIMIT</span></span>
          <span class="menu-trail">${xmasClaimable > 0 ? `+${xmasClaimable} ${t('vé', 'tix')}` : `${Number(eco.snowballs || 0)} Lì Xì`}</span><span class="menu-chev">›</span>
        </button>
        <button class="menu-row" id="hub-quests">
          <span class="menu-ico">${tecyIcon('target', 18)}</span><span class="grow">${t('Nhiệm vụ Gem hàng ngày', 'Daily Gem Quests')}</span>
          <span class="menu-trail ${claimableQuests > 0 ? 'on' : ''}">${claimableQuests > 0 ? `+${claimableQuests} ${t('chờ nhận', 'ready')}` : t('Kiếm Gem', 'Earn')}</span><span class="menu-chev">›</span>
        </button>
        <button class="menu-row" id="hub-titles">
          <span class="menu-ico">${tecyIcon('trophy', 18)}</span><span class="grow">${t('Bộ sưu tập Danh hiệu', 'Title Collection')}</span>
          <span class="menu-trail ${unclaimedTitles > 0 ? 'on' : ''}">${unclaimedTitles > 0 ? `+${unclaimedTitles} ${t('mới', 'new')}` : `${claimedSet.size}/${totalTitlesCount}`}</span><span class="menu-chev">›</span>
        </button>
        <button class="menu-row" id="hub-friends">
          <span class="menu-ico">${tecyIcon('users', 18)}</span><span class="grow">${t('Bạn bè & Chat nhạc', 'Friends & Music Chat')}</span><span class="menu-chev">›</span>
        </button>
        <button class="menu-row" id="hub-lb">
          <span class="menu-ico">${tecyIcon('medal', 18)}</span><span class="grow">${t('Bảng xếp hạng nghe nhạc', 'Listening Leaderboard')}</span><span class="menu-chev">›</span>
        </button>
        <button class="menu-row" id="menu-community">
          <span class="menu-ico">${tecyIcon('cloud', 18)}</span><span class="grow">${t('Nhạc cộng đồng & Kho Beat', 'Community Music & Beat Store')}</span><span class="menu-chev">›</span>
        </button>
        <button class="menu-row" id="menu-audiolab">
          <span class="menu-ico">${tecyIcon('equalizer', 18)}</span><span class="grow">Audio Lab · EQ & Bass</span>
          <span class="menu-trail ${p.eqEnabled ? 'on' : ''}">${p.eqEnabled ? esc(p.eqPreset || 'EQ') : t('Tắt', 'Off')}</span><span class="menu-chev">›</span>
        </button>
        <button class="menu-row" id="btn-toggle-genres">
          <span class="menu-ico">${tecyIcon('music_note', 18)}</span><span class="grow">${t('Gu thể loại yêu thích', 'Favorite Genres')}</span>
          <span class="menu-trail">${(p.selectedGenres || []).length ? `${p.selectedGenres.length}` : t('Mặc định', 'Default')}</span><span class="menu-chev">›</span>
        </button>
        ${authState.session ? `
          <button class="menu-row danger" id="btn-out">
            <span class="menu-ico">${tecyIcon('door_out', 18)}</span><span class="grow">${t('Đăng xuất tài khoản', 'Sign Out')}</span><span class="menu-chev">›</span>
          </button>` : `
          <button class="menu-row" data-gg-login="1">
            <span class="menu-ico">${tecyIcon('sparkles', 18)}</span><span class="grow" style="font-weight:700">${t('Đăng nhập bằng Google', 'Sign in with Google')}</span><span class="menu-trail on">${t('Khôi phục dữ liệu', 'Restore')}</span><span class="menu-chev">›</span>
          </button>`}
      </div>

      ${ui.genrePickerOpen ? `
        <div class="card" style="margin-top:12px">
          <div class="row between" style="margin-bottom:10px">
            <strong>${t('Chọn gu thể loại yêu thích', 'Pick Favorite Genres')}</strong>
            ${(p.selectedGenres || []).length ? `<button class="pill-btn danger sm" id="btn-clear-genres">${t('Về mặc định', 'Reset')}</button>` : ''}
          </div>
          <div class="row wrap">
            ${(ui.genreKeys || []).map((g) => `<button class="pill-btn sm ${(p.selectedGenres || []).includes(g) ? 'primary' : ''}" data-pickg="${esc(g)}">${esc(g)}</button>`).join('')}
          </div>
        </div>` : ''}

      ${ui.settingsOpen ? `
        <div class="set-panel">
          <div class="set-group-lbl">${t('Giao diện & Theme', 'Appearance & Theme')}</div>
          <div class="set-group">
            <div class="set-row">
              <div class="set-row-head">
                <span class="set-row-title">${t('Chủ đề giao diện', 'UI Theme')}</span>
                <span class="set-row-sub">${p.uiStyle === 'TRANSLUCENT_GLASS' ? t('Kính Xuyên Thấu', 'Translucent Glass') : p.uiStyle === 'MOTION_PRO' ? 'Motion Pro' : p.uiStyle === 'LIQUID_GLASS_26' ? 'Liquid Glass 26' : p.uiStyle === 'CLASSIC' ? t('Giao diện cũ', 'Classic') : p.uiStyle === 'LIQUID_GLASS' ? 'Liquid Glass' : t('Tối giản', 'Minimal')}</span>
              </div>
              <div class="seg-bar" style="flex-wrap:wrap">
                <button class="seg-btn ${!['LIQUID_GLASS', 'LIQUID_GLASS_26', 'CLASSIC', 'MOTION_PRO', 'TRANSLUCENT_GLASS'].includes(p.uiStyle) ? 'active' : ''}" id="ui-oled">${t('Tối giản', 'Minimal')}</button>
                <button class="seg-btn ${p.uiStyle === 'CLASSIC' ? 'active' : ''}" id="ui-classic">${t('Giao diện cũ', 'Classic')}</button>
                <button class="seg-btn ${p.uiStyle === 'LIQUID_GLASS' ? 'active' : ''}" id="ui-glass">Liquid Glass</button>
                <button class="seg-btn ${p.uiStyle === 'LIQUID_GLASS_26' ? 'active' : ''}" id="ui-liquid26">Liquid 26</button>
                <button class="seg-btn ${p.uiStyle === 'MOTION_PRO' ? 'active' : ''}" id="ui-motionpro">Motion Pro</button>
                <button class="seg-btn ${p.uiStyle === 'TRANSLUCENT_GLASS' ? 'active' : ''}" id="ui-translucent">${t('Xuyên thấu', 'Translucent')}</button>
              </div>
            </div>
            <div class="set-row inline">
              <div>
                <div class="set-row-title">${t('Thanh công cụ đáy', 'Bottom Navigation Bar')}</div>
                <div class="set-row-sub">${t('Đổi qua lại giữa thanh Liquid 3+1 mới và thanh công cụ cũ 5 mục (nhẹ hơn, không blur nền)', 'Switch between the new Liquid 3+1 dock and the original 5-tab bar (lighter, no live backdrop blur)')}</div>
              </div>
              <div class="seg-bar compact">
                <button class="seg-btn ${p.navBarStyle !== 'CLASSIC' ? 'active' : ''}" id="nav-style-liquid">Liquid 3+1</button>
                <button class="seg-btn ${p.navBarStyle === 'CLASSIC' ? 'active' : ''}" id="nav-style-classic">${t('Thanh cũ (5 mục)', 'Classic (5 tabs)')}</button>
              </div>
            </div>
            <div class="set-row inline">
              <div>
                <div class="set-row-title">${t('Chế độ máy yếu (Animation nhẹ)', 'Low-Spec Mode (Light Motion)')}</div>
                <div class="set-row-sub">${t('Tắt hiệu ứng kính khúc xạ & spring nặng, giữ chuyển động nhẹ cũ', 'Disable heavy glass refraction & springs, keep fast legacy fades')}</div>
              </div>
              <button class="pill-btn sm ${p.lowSpecMode ? 'primary' : ''}" id="set-lowspec">${p.lowSpecMode ? t('Đang bật', 'On') : t('Đang tắt', 'Off')}</button>
            </div>
            <div class="set-row inline">
              <span class="set-row-title">${t('Ngôn ngữ', 'Language')}</span>
              <div class="seg-bar compact">
                <button class="seg-btn ${lang !== 'EN' ? 'active' : ''}" id="set-lang-vi">Tiếng Việt</button>
                <button class="seg-btn ${lang === 'EN' ? 'active' : ''}" id="set-lang-en">English</button>
              </div>
            </div>
            <div class="set-row inline">
              <span class="set-row-title">${t('Đĩa nhạc xoay', 'Spinning Vinyl')}</span>
              <button class="pill-btn sm ${p.vinylMode ? 'primary' : ''}" id="set-vinyl">${p.vinylMode ? t('Đang bật', 'On') : t('Đang tắt', 'Off')}</button>
            </div>
            <div class="set-row">
              <div class="set-row-head">
                <span class="set-row-title">${t('Kiểu lời bài hát', 'Lyrics Style')}</span>
                <span class="set-row-sub">${p.lyricsStyle === 'CODING' ? 'Coding IDE' : p.lyricsStyle === 'FULL_LINE' ? t('Cả dòng', 'Full Line') : t('Từng chữ', 'Word Sweep')}</span>
              </div>
              <div class="seg-bar">
                <button class="seg-btn ${p.lyricsStyle !== 'CODING' && p.lyricsStyle !== 'FULL_LINE' ? 'active' : ''}" id="set-lyr-classic">${t('Từng chữ', 'Sweep')}</button>
                <button class="seg-btn ${p.lyricsStyle === 'FULL_LINE' ? 'active' : ''}" id="set-lyr-fullline">${t('Cả dòng', 'Full Line')}</button>
                <button class="seg-btn ${p.lyricsStyle === 'CODING' ? 'active' : ''}" id="set-lyr-coding">Coding IDE</button>
              </div>
            </div>
            <div class="set-row">
              ${(() => {
                const pal = [
                  [0xFFFFFFFF, 'Trắng'], [0xFF4ADE80, 'Xanh ngọc'], [0xFF38BDF8, 'Xanh băng'],
                  [0xFFFACC15, 'Vàng ấm'], [0xFFFB7185, 'Hồng đào'], [0xFFC084FC, 'Tím cực quang'],
                  [0xFFFB923C, 'Cam hoàng hôn'], [0xFF2DD4BF, 'Ngọc lam'], [0xFFA3E635, 'Chanh neon'], [0xFFFDE68A, 'Kem ấm'],
                ];
                const rawHex = Number(p.lyricsColorHex || 0xFFFFFFFF);
                const curArgb = ((rawHex & 0xFFFFFF) | 0xFF000000) >>> 0;
                const curCss = `#${(curArgb & 0xFFFFFF).toString(16).padStart(6, '0')}`;
                const curName = pal.find(([v]) => (v >>> 0) === curArgb)?.[1] || curCss.toUpperCase();
                return `
                  <div class="set-row-head">
                    <span class="set-row-title">${t('Màu chữ lời bài hát', 'Lyrics Color')}</span>
                    <span class="set-row-sub" style="color:${curCss};font-weight:700">${esc(curName)}</span>
                  </div>
                  <div class="lyric-color-row" style="margin-top:6px">
                    ${pal.map(([v, name]) => {
                      const c = `#${(v & 0xFFFFFF).toString(16).padStart(6, '0')}`;
                      return `<button class="lyric-swatch ${(v >>> 0) === curArgb ? 'active' : ''}" data-lyric-color="${v >>> 0}" style="background:${c}" title="${esc(name)}" aria-label="${esc(name)}"></button>`;
                    }).join('')}
                    <input type="color" class="lyric-color-picker" id="set-lyrics-color-custom" value="${curCss}" title="${t('Chọn màu tuỳ ý', 'Custom color')}" aria-label="${t('Chọn màu tuỳ ý', 'Custom color')}" />
                  </div>`;
              })()}
            </div>
            <div class="set-row">
              <div class="set-row-head">
                <span class="set-row-title">${t('Crossfade chuyển bài mượt', 'Crossfade Transition')}</span>
                <span class="set-row-sub">${(p.crossfadeSec ?? 5) > 0 ? `${p.crossfadeSec ?? 5}s` : t('Tắt', 'Off')}</span>
              </div>
              <div class="seg-bar">
                ${[0, 3, 5, 8, 12].map((sec) => `<button class="seg-btn ${(p.crossfadeSec ?? 5) === sec ? 'active' : ''}" data-cf="${sec}">${sec === 0 ? t('Tắt', 'Off') : `${sec}s`}</button>`).join('')}
              </div>
            </div>
            <div class="set-row row between">
              <div>
                <div class="set-row-title">${t('Cân bằng âm lượng', 'Volume Normalization')}</div>
                <div class="set-row-sub">${t('Tự giữ âm lượng đồng đều giữa các bài hát (-14 LUFS)', 'Keep consistent loudness across tracks (-14 LUFS)')}</div>
              </div>
              <button class="pill-btn ${p.normalizeVolume !== false ? 'primary' : ''}" id="set-normalize-vol">${p.normalizeVolume !== false ? t('Đang bật', 'On') : t('Đang tắt', 'Off')}</button>
            </div>
            ${(window.__TAURI_INTERNALS__ || window.__TAURI__) ? `
            <div class="set-row row between">
              <div>
                <div class="set-row-title">${t('Thu nhỏ xuống khay hệ thống (System Tray)', 'Minimize to System Tray')}</div>
                <div class="set-row-sub">${t('Bấm X ẩn xuống khay góc phải, nhạc vẫn phát nền · Phím tắt toàn cục: Ctrl+Alt+Space / ← / →', 'Keep playing in tray when closing · Global hotkeys: Ctrl+Alt+Space / ← / →')}</div>
              </div>
              <button class="pill-btn ${p.minimizeToTray !== false ? 'primary' : ''}" id="set-tray-toggle">${p.minimizeToTray !== false ? t('Đang bật', 'On') : t('Đang tắt', 'Off')}</button>
            </div>
            <div class="set-row">
              <div class="set-row-head">
                <div>
                  <div class="set-row-title">Discord Rich Presence</div>
                  <div class="set-row-sub">${t('Tự hiện bài đang nghe & thời lượng trên Discord Desktop (không cần đăng nhập)', 'Show Listening activity on Discord Desktop automatically')}</div>
                </div>
                <button class="pill-btn ${p.discordRpcEnabled !== false ? 'primary' : ''}" id="set-discord-toggle">${p.discordRpcEnabled !== false ? t('Đang bật', 'On') : t('Đang tắt', 'Off')}</button>
              </div>
              <div class="row" style="gap:6px;margin-top:8px">
                <input class="search-input" id="set-discord-cid" value="${esc(p.discordClientId || '')}" placeholder="${t('Discord App Client ID riêng (tuỳ chọn)', 'Custom Discord App Client ID (optional)')}" style="font-size:12px;padding:7px 10px" />
                <button class="pill-btn sm" id="set-discord-cid-save">${t('Lưu ID', 'Save')}</button>
              </div>
            </div>` : ''}
            <div class="set-row">
              <div class="set-row-head">
                <span class="set-row-title">${tecyIcon('signal', 14)} ${t('Luồng nghe & Đo ping CDN', 'Audio Stream & CDN Ping')}</span>
                <div class="row" style="gap:6px">
                  <button class="pill-btn sm" id="btn-probe-streams" ${ui.probingStreams ? 'disabled' : ''}>${ui.probingStreams ? t('Đang đo...', 'Pinging...') : t('Đo ping lại', 'Re-test Ping')}</button>
                  <button class="pill-btn primary sm" id="btn-pick-fastest-stream" ${ui.probingStreams ? 'disabled' : ''}>${t('Chọn ping thấp nhất', 'Lowest Ping')}</button>
                </div>
              </div>
              ${(() => {
                const curStream = p.streamMode || 'AUTO_FASTEST';
                const probes = Array.isArray(ui.streamProbes) ? ui.streamProbes : [];
                const pMap = new Map(probes.map((x) => [x.mode, x]));
                const fastest = probes.find((x) => x.reachable && x.pingMs != null)?.mode || null;
                const defs = [
                  { id: 'AUTO_FASTEST', name: t('Tự động · Ping thấp nhất', 'Auto · Lowest Ping'), desc: t('Ưu tiên luồng chất lượng cao phản hồi nhanh nhất', 'Automatically picks best quality & lowest ping') },
                  { id: 'OPUS_HQ', name: 'Opus 160k · Hi-Res', desc: t('Âm thanh thuần WebM Opus 48kHz chi tiết cao', 'Audio-only WebM Opus 48kHz') },
                  { id: 'AAC_STUDIO', name: 'AAC Studio · M4A', desc: t('Âm thanh thuần AAC 128–256kbps chuẩn Bluetooth', 'Audio-only AAC 128–256kbps') },
                  { id: 'ANDROID_DIRECT', name: t('Direct · Ping siêu thấp', 'Direct · Ultra Low Ping'), desc: t('Bắt tay trực tiếp độ trễ thấp, chuyển bài tức thì', 'Fastest handshake & instant switching') },
                  { id: 'HLS_ADAPTIVE', name: t('HLS Adaptive · Ổn định', 'HLS Adaptive · Stable'), desc: t('Phân mảnh thích ứng chống giật khi mạng yếu', 'Adaptive segmented stream for weak networks') },
                ];
                return `<div style="display:flex;flex-direction:column;gap:6px;margin-top:6px">
                  ${defs.map((d) => {
                    const pr = d.id === 'AUTO_FASTEST' ? (fastest ? pMap.get(fastest) : null) : pMap.get(d.id);
                    const isSel = curStream === d.id;
                    const isBest = d.id !== 'AUTO_FASTEST' && d.id === fastest;
                    const ms = pr?.reachable && pr?.pingMs != null ? `${pr.pingMs} ms` : (ui.probingStreams ? '...' : (pr ? t('Chặn', 'N/A') : '—'));
                    const msColor = pr?.pingMs == null ? 'var(--muted)' : (pr.pingMs <= 80 ? '#4ade80' : pr.pingMs <= 180 ? '#fbbf24' : '#f87171');
                    return `<button class="menu-row" data-stream-mode="${d.id}" style="padding:9px 11px;border-radius:10px;border:1px solid ${isSel ? 'rgba(244,244,245,0.45)' : 'rgba(255,255,255,0.08)'};background:${isSel ? 'rgba(255,255,255,0.10)' : 'rgba(255,255,255,0.03)'};text-align:left">
                      <span class="grow" style="display:flex;flex-direction:column;gap:2px">
                        <span style="display:inline-flex;align-items:center;gap:6px;font-weight:600;font-size:13px">${esc(d.name)} ${isBest ? `<span style="background:#f4f4f5;color:#0a0a0c;border-radius:5px;padding:1px 5px;font-size:9.5px;font-weight:800">${t('Nhanh nhất', 'Fastest')}</span>` : ''}</span>
                        <span style="font-size:11px;color:var(--muted)">${pr?.reachable && pr?.bitrateKbps ? `${esc(pr.codec)} ${pr.bitrateKbps}kbps · ` : ''}${esc(d.desc)}</span>
                      </span>
                      <span style="font-weight:700;font-size:12px;color:${msColor};white-space:nowrap">${ms}</span>
                    </button>`;
                  }).join('')}
                </div>`;
              })()}
            </div>
            <div class="set-row">
              <div class="set-row-head">
                <span class="set-row-title">${t('Luồng nguồn nhạc & Tìm kiếm', 'Music & Search Stream')}</span>
                <span class="set-row-sub">${p.searchScope === 'YT_MUSIC' ? 'YT Music' : p.searchScope === 'YOUTUBE' ? 'YouTube' : t('Tất cả', 'All')}</span>
              </div>
              <div class="set-row-sub" style="margin-bottom:6px">${p.searchScope === 'YT_MUSIC'
                ? t('Chỉ lấy luồng nhạc chuẩn từ YouTube Music', 'YouTube Music stream only')
                : p.searchScope === 'YOUTUBE'
                  ? t('Chỉ lấy luồng video từ YouTube (MV, remix, cover, slowed)', 'YouTube video stream only (MV, remix, cover, slowed)')
                  : t('Gộp cả YouTube Music & YouTube thường', 'Combine both YouTube Music & YouTube')}</div>
              <div class="seg-bar">
                <button class="seg-btn ${p.searchScope !== 'YT_MUSIC' && p.searchScope !== 'YOUTUBE' ? 'active' : ''}" data-search-scope="ALL">${t('Tất cả', 'All')}</button>
                <button class="seg-btn ${p.searchScope === 'YT_MUSIC' ? 'active' : ''}" data-search-scope="YT_MUSIC">YT Music</button>
                <button class="seg-btn ${p.searchScope === 'YOUTUBE' ? 'active' : ''}" data-search-scope="YOUTUBE">YouTube</button>
              </div>
            </div>
            <div class="set-row inline">
              <span class="set-row-title">${t('Bố cục trình phát', 'Player Layout')}</span>
              <div class="seg-bar compact">
                <button class="seg-btn ${!p.landscapeLyricsOnLeft ? 'active' : ''}" id="set-pos-r">${t('Đĩa trái', 'Disc Left')}</button>
                <button class="seg-btn ${p.landscapeLyricsOnLeft ? 'active' : ''}" id="set-pos-l">${t('Lời trái', 'Lyrics Left')}</button>
              </div>
            </div>
          </div>

          <div class="set-group-lbl">${t('Hệ thống & Dữ liệu', 'System & Data')}</div>
          <div class="set-group">
            <div class="set-row inline">
              <div>
                <div class="set-row-title">${t('Phiên bản', 'Version')} · ${ui.myBuildNum && ui.myBuildNum !== 999 ? `build-${ui.myBuildNum}` : 'v1.2.42'}</div>
                <div class="set-row-sub">${esc(ui.updateMsg || (ui.desktopUpdate ? `Có bản mới ${ui.desktopUpdate.tag} (${ui.desktopUpdate.sizeMb} MB)` : t('Đồng bộ Cloud chung với Android', 'Synced with Android')))}</div>
              </div>
              <div class="row">
                <button class="pill-btn sm" id="btn-check-upd" ${ui.updateChecking ? 'disabled' : ''}>${ui.updateChecking ? '...' : t('Kiểm tra', 'Check')}</button>
                ${ui.desktopUpdate ? `<button class="pill-btn primary sm" id="btn-install-upd">${t('Cập nhật', 'Update')} ${esc(ui.desktopUpdate.tag)}</button>` : ''}
              </div>
            </div>
            <div class="set-row inline">
              <span class="set-row-title">${t('Khoá ứng dụng bằng PIN', 'App PIN Lock')}</span>
              <button class="pill-btn sm" id="btn-pin-toggle">${pinOn ? t('Tắt PIN', 'Disable') : t('Bật PIN', 'Enable')}</button>
            </div>
            <div class="set-row inline">
              <span class="set-row-title">${t('Sao lưu & Khôi phục', 'Backup & Restore')}</span>
              <div class="row">
                <button class="pill-btn sm" id="btn-export">${t('Xuất JSON', 'Export')}</button>
                <label class="pill-btn sm">${t('Khôi phục', 'Restore')}<input type="file" id="inp-import" accept="application/json" hidden /></label>
              </div>
            </div>
            <div class="set-row">
              <div class="set-row-head">
                <span class="set-row-title">${t('Nhạc đã ẩn', 'Hidden Tracks')} (${(library.disliked || []).length})</span>
                <button class="pill-btn sm" id="btn-disliked">${ui.dislikedOpen ? t('Thu gọn', 'Hide') : t('Xem', 'View')}</button>
              </div>
              ${ui.dislikedOpen ? `
                <div style="margin-top:8px;max-height:150px;overflow-y:auto">
                  ${(library.disliked || []).length ? library.disliked.map((x, i) => `
                    <div class="row between" style="padding:5px 0;border-top:1px solid var(--border)">
                      <span class="trunc" style="font-size:12.5px">${esc(x.title)}</span>
                      <button class="pill-btn sm" data-undis="${i}">${t('Bỏ ẩn', 'Unhide')}</button>
                    </div>`).join('') : `<div class="track-sub">${t('Không có bài ẩn.', 'No hidden songs.')}</div>`}
                </div>` : ''}
            </div>
            ${authState.session ? `
              <div class="set-row inline">
                <span class="set-row-title" style="color:#ff7a7a">${t('Đăng xuất mọi thiết bị', 'Sign out all devices')}</span>
                <button class="pill-btn danger sm" id="btn-out-all">${t('Đăng xuất', 'Sign out')}</button>
              </div>` : `
              <div class="set-row inline">
                <span class="set-row-title">${t('Tài khoản Google', 'Google Account')}</span>
                <button class="pill-btn primary sm" data-gg-login="1">${t('Đăng nhập Google', 'Sign in')}</button>
              </div>`}
          </div>
        </div>` : ''}
    </div>
  `;
}

// ---- 7. Discord-Style Shop View ----
export function renderShopTab({ library, ui }) {
  const p = library.profile;
  const lang = p.language || 'VI';
  const t = (vi, en) => trOf(lang, vi, en);
  const eco = p.economy || {};
  const gems = Number(eco.gems || 0);
  const stTab = ui.shopTab || 'combos';
  const pvFrame = ui.shopPreview?.frame || p.avatarFrame;
  const pvCard = ui.shopPreview?.cardEffect || p.profileCardEffect;
  const pvName = ui.shopPreview?.nameEffect || p.nameEffect;
  const pvFont = ui.shopPreview?.nameFont || p.nameFont;
  const cardHex = argbToHex(p.profileCardColorHex, '#142E27');
  const frameAccent = (FRAME_BY_ID[pvFrame]?.colors?.[0]) || '#2ee6a6';

  let gridHtml = '';
  if (stTab === 'combos') {
    gridHtml = `
      <div class="shop-combo-grid">
        ${COSMETIC_COMBOS.map((c) => {
          const owned = comboIsOwned(c, eco);
          const price = comboEffectivePrice(c, eco);
          const orig = comboOriginalPrice(c);
          const rMeta = RARITY_META[c.rarity] || RARITY_META.EPIC;
          const fr = FRAME_BY_ID[c.frame];
          return `
            <div class="shop-combo-card" style="--ca:${c.accent}">
              <div class="row between" style="margin-bottom:10px">
                <span class="rarity-pill" style="--rc:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
                <span class="badge" style="color:${c.accent};border-color:${c.accent}55">-22% COMBO</span>
              </div>
              <div class="row" style="gap:14px;margin-bottom:12px">
                ${renderFramedAvatar({ avatarUrl: p.avatarPath, name: p.name, frameId: c.frame, size: 76 })}
                <div class="grow" style="min-width:0">
                  <div style="font-size:17px;font-weight:900">${esc(lang === 'EN' ? c.labelEn : c.label)}</div>
                  <div class="track-sub" style="margin-top:4px;line-height:1.4">${esc(lang === 'EN' ? c.descEn : c.desc)}</div>
                </div>
              </div>
              <div class="row between wrap">
                <button class="pill-btn sm" data-try-combo="${c.id}">${tecyIcon('eye', 14)} ${t('Thử lên thẻ', 'Try On')}</button>
                ${owned
                  ? `<button class="pill-btn primary sm" data-equip-combo="${c.id}">✓ ${t('Đeo cả bộ', 'Equip Set')}</button>`
                  : `<button class="pill-btn primary sm" data-buy-combo="${c.id}">${tecyIcon('gem', 14)} ${price.toLocaleString()} <span style="opacity:0.6;text-decoration:line-through;font-size:11px;margin-left:4px">${orig.toLocaleString()}</span></button>`}
              </div>
            </div>`;
        }).join('')}
      </div>`;
  } else if (stTab === 'frames') {
    const items = PUBLIC_AVATAR_FRAMES.filter((x) => x.gemPrice > 0 && !x.eventOnly);
    gridHtml = `<div class="shop-item-grid">${items.map((f) => {
      const owned = (eco.ownedFrames || []).includes(f.id);
      const rMeta = RARITY_META[f.rarity] || RARITY_META.RARE;
      return `
        <div class="shop-card" style="--ca:${f.colors[0]}">
          <div class="row between" style="margin-bottom:8px">
            <span class="rarity-pill" style="--rc:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
            <button class="pill-btn sm" data-try="frame:${f.id}" style="padding:3px 9px;font-size:11px">${tecyIcon('eye', 14)}</button>
          </div>
          <div class="shop-stage">${renderFramedAvatar({ avatarUrl: p.avatarPath, name: p.name, frameId: f.id, size: 96 })}</div>
          <div class="trunc" style="font-weight:800;font-size:14px;margin-top:8px">${esc(lang === 'EN' ? f.labelEn : f.label)}</div>
          <div class="track-sub" style="font-size:11.5px;min-height:32px;margin:3px 0 10px">${esc(lang === 'EN' ? f.descEn : f.desc)}</div>
          ${owned
            ? `<button class="pill-btn sm ${p.avatarFrame === f.id ? 'primary' : ''}" style="width:100%" data-equip="frame:${f.id}">${p.avatarFrame === f.id ? t('Đang đeo', 'Equipped') : t('Trang bị', 'Equip')}</button>`
            : `<button class="pill-btn primary sm" style="width:100%" data-buy="frame:${f.id}">${tecyIcon('gem', 14)} ${f.gemPrice.toLocaleString()}</button>`}
        </div>`;
    }).join('')}</div>`;
  } else if (stTab === 'cards') {
    const items = CARD_EFFECTS.filter((x) => x.gemPrice > 0);
    gridHtml = `<div class="shop-item-grid">${items.map((fx) => {
      const owned = (eco.ownedCardEffects || []).includes(fx.id);
      const rMeta = RARITY_META[fx.rarity] || RARITY_META.RARE;
      return `
        <div class="shop-card" style="--ca:${fx.colors[0]}">
          <div class="row between" style="margin-bottom:8px">
            <span class="rarity-pill" style="--rc:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
            <button class="pill-btn sm" data-try="card:${fx.id}" style="padding:3px 9px;font-size:11px">${tecyIcon('eye', 14)}</button>
          </div>
          <div class="shop-card-vfx-preview" style="background:radial-gradient(circle at 30% 30%, ${fx.colors[0]}33, #0c1018)">
            ${renderCardEffectLayer(fx.id)}
            <span style="position:relative;z-index:2;font-weight:800;font-size:12px;color:#fff">${esc(lang === 'EN' ? fx.labelEn : fx.label)}</span>
          </div>
          <div class="track-sub" style="font-size:11.5px;min-height:32px;margin:8px 0 10px">${esc(lang === 'EN' ? fx.descEn : fx.desc)}</div>
          ${owned
            ? `<button class="pill-btn sm ${p.profileCardEffect === fx.id ? 'primary' : ''}" style="width:100%" data-equip="card:${fx.id}">${p.profileCardEffect === fx.id ? t('Đang dùng', 'Equipped') : t('Trang bị', 'Equip')}</button>`
            : `<button class="pill-btn primary sm" style="width:100%" data-buy="card:${fx.id}">${tecyIcon('gem', 14)} ${fx.gemPrice.toLocaleString()}</button>`}
        </div>`;
    }).join('')}</div>`;
  } else if (stTab === 'names') {
    const items = NAME_EFFECTS.filter((x) => x.gemPrice > 0 && !x.gachaPool && !x.eventOnly);
    gridHtml = `<div class="shop-item-grid">${items.map((fx) => {
      const owned = (eco.ownedNameEffects || []).includes(fx.id);
      const rMeta = RARITY_META[fx.rarity] || RARITY_META.RARE;
      return `
        <div class="shop-card" style="--ca:${fx.colors[0]}">
          <div class="row between" style="margin-bottom:8px">
            <span class="rarity-pill" style="--rc:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
            <button class="pill-btn sm" data-try="name:${fx.id}" style="padding:3px 9px;font-size:11px">${tecyIcon('eye', 14)}</button>
          </div>
          <div class="shop-stage" style="min-height:66px">${renderStyledName({ text: p.name, effectId: fx.id, fontId: pvFont, sizePx: 20 })}</div>
          <div class="trunc" style="font-weight:700;font-size:13px;margin:6px 0 10px">${esc(lang === 'EN' ? fx.labelEn : fx.label)}</div>
          ${owned
            ? `<button class="pill-btn sm ${p.nameEffect === fx.id ? 'primary' : ''}" style="width:100%" data-equip="name:${fx.id}">${p.nameEffect === fx.id ? t('Đang dùng', 'Equipped') : t('Trang bị', 'Equip')}</button>`
            : `<button class="pill-btn primary sm" style="width:100%" data-buy="name:${fx.id}">${tecyIcon('gem', 14)} ${fx.gemPrice.toLocaleString()}</button>`}
        </div>`;
    }).join('')}</div>`;
  } else {
    const storeFonts = NAME_FONTS.filter((fn) => fn.gemPrice > 0 && !fn.gachaPool && !fn.eventOnly);
    gridHtml = `<div class="shop-item-grid">${storeFonts.map((fn) => {
      const owned = isNameFontUnlocked(fn, eco);
      const rMeta = RARITY_META[fn.rarity] || RARITY_META.BASIC;
      return `
        <div class="shop-card" style="--ca:${fn.accent}">
          <div class="row between" style="margin-bottom:8px">
            <span class="rarity-pill" style="--rc:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
            <button class="pill-btn sm" data-try="font:${fn.id}" style="padding:3px 9px;font-size:11px">${tecyIcon('eye', 14)}</button>
          </div>
          <div class="shop-stage" style="min-height:66px">${renderStyledName({ text: p.name, effectId: pvName, fontId: fn.id, sizePx: 22 })}</div>
          <div class="trunc" style="font-weight:700;font-size:13px;margin:6px 0 10px">${esc(lang === 'EN' ? fn.labelEn : fn.label)}</div>
          ${owned
            ? `<button class="pill-btn sm ${p.nameFont === fn.id ? 'primary' : ''}" style="width:100%" data-equip="font:${fn.id}">${p.nameFont === fn.id ? t('Đang dùng', 'Equipped') : t('Trang bị', 'Equip')}</button>`
            : `<button class="pill-btn primary sm" style="width:100%" data-buy="font:${fn.id}">${tecyIcon('gem', 14)} ${fn.gemPrice.toLocaleString()}</button>`}
        </div>`;
    }).join('')}</div>`;
  }

  return `
    <div class="row between wrap" style="margin-bottom:14px">
      <div class="row">
        <button class="pill-btn sm" id="shop-back">← ${t('Hồ sơ', 'Profile')}</button>
        <h2 class="page-title">${tecyIcon('shop', 22)} ${t('Cửa hàng', 'Shop')}</h2>
      </div>
      <div class="row">
        <button class="pill-btn sm" id="shop-goto-quests">${tecyIcon('target', 15)} ${t('Kiếm thêm Gem', 'Earn Gems')}</button>
        <div class="gem-pill">${tecyIcon('gem', 15)} <span>${gems.toLocaleString()}</span></div>
      </div>
    </div>

    <!-- Live Try-On Discord Hero Banner -->
    <div class="vip-hero-card compact-preview" style="--card-tint:${cardHex};--frame-accent:${frameAccent};margin-bottom:16px">
      ${renderCardEffectLayer(pvCard)}
      ${renderFlexOverlay(pvFrame, pvCard, ui.flexNonce)}
      <div class="vip-hero-inner">
        <div class="row between wrap">
          <div class="row" style="gap:16px">
            ${renderFramedAvatar({ avatarUrl: p.avatarPath, name: p.name, frameId: pvFrame, size: 92 })}
            <div>
              <div style="font-size:10.5px;font-weight:800;letter-spacing:1px;color:var(--accent)">${t('PHÒNG THỬ ĐỒ TRỰC TIẾP', 'LIVE TRY-ON PREVIEW')}</div>
              <div style="margin:4px 0">${renderStyledName({ text: p.name, effectId: pvName, fontId: pvFont, sizePx: 22 })}</div>
              <div class="track-sub">${esc(lang === 'EN' ? FRAME_BY_ID[pvFrame]?.labelEn : FRAME_BY_ID[pvFrame]?.label)} · ${esc(lang === 'EN' ? CARD_EFFECT_BY_ID[pvCard]?.labelEn : CARD_EFFECT_BY_ID[pvCard]?.label)}</div>
            </div>
          </div>
          ${ui.shopPreview ? `<button class="pill-btn sm" id="shop-reset-pv">${t('Về đồ đang đeo', 'Reset Preview')}</button>` : ''}
        </div>
      </div>
    </div>

    <div class="row wrap" style="margin-bottom:16px">
      ${[
        ['combos', `${tecyIcon('sparkles', 14)} ${t('Combo Bộ 3', 'Bundles')} (3)`],
        ['frames', `${tecyIcon('frame', 14)} ${t('Khung AVT', 'Frames')} (${PUBLIC_AVATAR_FRAMES.filter((x) => x.gemPrice > 0 && !x.eventOnly).length})`],
        ['cards', `${tecyIcon('card_vfx', 14)} ${t('Hiệu ứng Thẻ', 'Card VFX')} (${CARD_EFFECTS.filter((x) => x.gemPrice > 0).length})`],
        ['names', `${tecyIcon('flame', 14)} ${t('Hiệu ứng Tên', 'Name VFX')} (${NAME_EFFECTS.filter((x) => x.gemPrice > 0 && !x.gachaPool && !x.eventOnly).length})`],
        ['fonts', `${tecyIcon('font', 14)} ${t('Phông chữ', 'Fonts')} (${NAME_FONTS.filter((x) => x.gemPrice > 0 && !x.gachaPool && !x.eventOnly).length})`],
      ].map(([k, l]) => `<button class="pill-btn sm ${stTab === k ? 'primary' : ''}" data-shoptab="${k}">${l}</button>`).join('')}
    </div>

    ${gridHtml}
  `;
}

// ---- 8. Clean 3-Tab Customize Studio (v1.2.34: Khung & Thẻ · Tên & Danh hiệu · Hồ sơ & Màu) ----
export function renderCustomizeTab({ library, ui, totalSec }) {
  const p = library.profile;
  const lang = p.language || 'VI';
  const t = (vi, en) => trOf(lang, vi, en);
  const eco = p.economy || {};
  // Backward-compatible mapping from legacy 6-tab keys to clean 3-tab + sub-pill keys
  const rawTab = ui.custTab || 'frames';
  const mainGroup = (rawTab === 'frames' || rawTab === 'cards' || rawTab === 'banners' || rawTab === 'visual')
    ? 'visual'
    : (rawTab === 'names' || rawTab === 'fonts' || rawTab === 'titles' || rawTab === 'identity')
      ? 'identity'
      : 'profile';
  const subKey = mainGroup === 'visual'
    ? (rawTab === 'cards' ? 'cards' : rawTab === 'banners' ? 'banners' : 'frames')
    : mainGroup === 'identity'
      ? (rawTab === 'titles' ? 'titles' : rawTab === 'fonts' ? 'fonts' : 'names')
      : 'info';

  const eligible = evaluateUnlockedTitleIds(library);
  const claimedSet = new Set(eco.claimedTitleIds || []);
  const unclaimedTitles = [...eligible].filter((id) => !claimedSet.has(id)).length;
  const cardHex = argbToHex(p.profileCardColorHex, '#142E27');
  const frameAccent = (FRAME_BY_ID[p.avatarFrame]?.colors?.[0]) || '#2ee6a6';
  const curFrameLbl = lang === 'EN' ? FRAME_BY_ID[p.avatarFrame]?.labelEn : FRAME_BY_ID[p.avatarFrame]?.label;
  const curCardLbl = lang === 'EN' ? CARD_EFFECT_BY_ID[p.profileCardEffect]?.labelEn : CARD_EFFECT_BY_ID[p.profileCardEffect]?.label;

  let subBar = '';
  let body = '';
  if (mainGroup === 'visual') {
    subBar = `
      <div class="sub-pills">
        <button class="sub-pill ${subKey === 'frames' ? 'active' : ''}" data-custtab="frames">${tecyIcon('frame', 13)} ${t('Khung AVT', 'Frames')} (${PUBLIC_AVATAR_FRAMES.length})</button>
        <button class="sub-pill ${subKey === 'banners' ? 'active' : ''}" data-custtab="banners">${tecyIcon('sparkles', 13)} ${t('Nền ảnh động', 'Animated Banners')} (${PROFILE_BANNERS.length})</button>
        <button class="sub-pill ${subKey === 'cards' ? 'active' : ''}" data-custtab="cards">${tecyIcon('card_vfx', 13)} ${t('Hiệu ứng Thẻ', 'Card VFX')} (${CARD_EFFECTS.length})</button>
      </div>`;
    if (subKey === 'banners') {
      body = `<div class="shop-item-grid">${PROFILE_BANNERS.map((b) => {
        const unlocked = isBannerUnlocked(b, eco);
        const active = (p.profileBanner || 'BANNER_DEFAULT') === b.id;
        const rMeta = RARITY_META[b.rarity] || RARITY_META.BASIC;
        return `
          <div class="shop-card ${active ? 'equipped' : ''} ${!unlocked ? 'locked' : ''}" style="--ca:${b.colors[1] || b.colors[0]}">
            <div class="row between" style="margin-bottom:6px;gap:4px">
              <span class="rarity-pill" style="--rc:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
              ${b.isLimit ? `<span class="limit-pill mini">${esc(b.seasonTag || 'LIMIT')}</span>` : ''}
            </div>
            <div class="banner-mini-stage">
              <canvas class="profile-banner-canvas" data-banner-id="${esc(b.id)}" data-banner-tint="${esc(cardHex)}"></canvas>
            </div>
            <div class="trunc" style="font-weight:800;font-size:13.5px;margin-top:8px">${esc(lang === 'EN' ? b.labelEn : b.label)}</div>
            <div class="track-sub" style="font-size:11px;min-height:28px;margin:2px 0 8px">${esc(lang === 'EN' ? b.descEn : b.desc)}</div>
            ${unlocked
              ? `<button class="pill-btn sm ${active ? 'primary' : ''}" style="width:100%" data-equip="banner:${b.id}">${active ? t('Đang dùng', 'Equipped') : t('Áp dụng nền', 'Equip Banner')}</button>`
              : b.snowballPrice > 0
                ? `<button class="pill-btn sm" style="width:100%" id="goto-xmas-from-cust">${b.snowballPrice} Lì Xì · ${t('Sự kiện Tết', 'Tet Event')}</button>`
                : `<button class="pill-btn sm" style="width:100%" data-buy="banner:${b.id}">${tecyIcon('gem', 14)} ${b.gemPrice.toLocaleString()}</button>`}
          </div>`;
      }).join('')}</div>`;
    } else if (subKey === 'frames') {
      body = `<div class="shop-item-grid">${PUBLIC_AVATAR_FRAMES.map((f) => {
        const unlocked = isFrameUnlocked(f, totalSec, eco);
        const active = p.avatarFrame === f.id;
        const rMeta = RARITY_META[f.rarity] || RARITY_META.BASIC;
        const label = f.isSecret && !unlocked ? t('??? · Bí Ẩn Tối Thượng', '??? · Supreme Mystery') : (lang === 'EN' ? f.labelEn : f.label);
        const isAaa = AAA_BADGE_FRAMES.has(f.id);
        return `
          <div class="shop-card ${active ? 'equipped' : ''} ${!unlocked ? 'locked' : ''}" style="--ca:${f.colors[0]}">
            <div class="row between" style="margin-bottom:6px">
              <span class="rarity-pill" style="--rc:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
              <div class="row" style="gap:4px">
                ${f.isLimit ? `<span class="limit-pill mini">LIMIT</span>` : ''}
                ${isAaa ? '<span class="aaa-pill">AAA</span>' : ''}
                ${active ? '<span class="badge" style="color:var(--accent)">✓</span>' : ''}
              </div>
            </div>
            <div class="shop-stage">${renderFramedAvatar({ avatarUrl: p.avatarPath, name: p.name, frameId: f.id, size: 96, secretLocked: f.isSecret && !unlocked })}</div>
            <div class="trunc" style="font-weight:800;font-size:13.5px;margin-top:8px">${esc(label)}</div>
            <div class="track-sub" style="font-size:11px;margin:2px 0 8px">${esc(unlocked ? t('Đã mở khoá', 'Unlocked') : (lang === 'EN' ? f.hintEn : f.hint))}</div>
            ${unlocked
              ? `<button class="pill-btn sm ${active ? 'primary' : ''}" style="width:100%" data-equip="frame:${f.id}">${active ? t('Đang đeo', 'Equipped') : t('Chọn khung', 'Equip')}</button>`
              : f.gemPrice > 0
                ? `<button class="pill-btn sm" style="width:100%" data-buy="frame:${f.id}">${tecyIcon('gem', 14)} ${t('Mua', 'Buy')} ${f.gemPrice.toLocaleString()}</button>`
                : `<button class="pill-btn sm" style="width:100%" disabled>${tecyIcon('lock', 13)} ${t('Chưa mở', 'Locked')}</button>`}
          </div>`;
      }).join('')}</div>`;
    } else {
      body = `<div class="shop-item-grid">${CARD_EFFECTS.map((fx) => {
        const unlocked = isCardEffectUnlocked(fx, eco);
        const active = p.profileCardEffect === fx.id;
        const isAaa = AAA_CARD_EFFECTS.has(fx.id);
        return `
          <div class="shop-card ${active ? 'equipped' : ''} ${!unlocked ? 'locked' : ''}" style="--ca:${fx.colors[0]}">
            <div class="shop-card-vfx-preview" style="background:radial-gradient(circle at 30% 30%, ${fx.colors[0]}33, #0c1018)">
              ${renderCardEffectLayer(fx.id)}
              ${isAaa ? '<span class="aaa-pill" style="position:absolute;top:6px;right:6px;z-index:3">AAA</span>' : ''}
              <span style="position:relative;z-index:2;font-weight:800;font-size:12px">${esc(lang === 'EN' ? fx.labelEn : fx.label)}</span>
            </div>
            <div class="track-sub" style="font-size:11px;margin:6px 0 8px">${esc(unlocked ? t('Đã sở hữu', 'Owned') : (lang === 'EN' ? fx.hintEn : fx.hint))}</div>
            ${unlocked
              ? `<button class="pill-btn sm ${active ? 'primary' : ''}" style="width:100%" data-equip="card:${fx.id}">${active ? t('Đang dùng', 'Equipped') : t('Áp dụng', 'Equip')}</button>`
              : `<button class="pill-btn sm" style="width:100%" data-buy="card:${fx.id}">${tecyIcon('gem', 14)} ${fx.gemPrice.toLocaleString()}</button>`}
          </div>`;
      }).join('')}</div>`;
    }
  } else if (mainGroup === 'identity') {
    subBar = `
      <div class="sub-pills">
        <button class="sub-pill ${subKey === 'names' ? 'active' : ''}" data-custtab="names">${tecyIcon('flame', 13)} ${t('Hiệu ứng Tên', 'Name VFX')} (${NAME_EFFECTS.length})</button>
        <button class="sub-pill ${subKey === 'fonts' ? 'active' : ''}" data-custtab="fonts">${tecyIcon('font', 13)} ${t('Phông chữ', 'Fonts')} (${NAME_FONTS.length})</button>
        <button class="sub-pill ${subKey === 'titles' ? 'active' : ''}" data-custtab="titles">${tecyIcon('trophy', 13)} ${t('Danh hiệu', 'Titles')} ${unclaimedTitles > 0 ? `(+${unclaimedTitles})` : `(${PROFILE_TITLES.length})`}</button>
      </div>`;
    if (subKey === 'names') {
      body = `<div class="shop-item-grid">${NAME_EFFECTS.map((fx) => {
        const unlocked = isNameEffectUnlocked(fx, totalSec, eco);
        const active = p.nameEffect === fx.id;
        const rMeta = RARITY_META[fx.rarity] || RARITY_META.BASIC;
        return `
          <div class="shop-card ${active ? 'equipped' : ''} ${!unlocked ? 'locked' : ''}" style="--ca:${fx.colors[0]}">
            <div class="row between" style="margin-bottom:4px">
              <span class="rarity-pill" style="--rc:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
              ${fx.isLimit ? `<span class="limit-pill mini">LIMIT</span>` : ''}
            </div>
            <div class="shop-stage" style="min-height:60px">${renderStyledName({ text: p.name, effectId: fx.id, fontId: p.nameFont, sizePx: 19 })}</div>
            <div class="trunc" style="font-weight:700;font-size:13px">${esc(lang === 'EN' ? fx.labelEn : fx.label)}</div>
            <div class="track-sub" style="font-size:11px;margin:2px 0 8px">${esc(unlocked ? t('Đã mở khoá', 'Unlocked') : (lang === 'EN' ? fx.hintEn : fx.hint))}</div>
            ${unlocked
              ? `<button class="pill-btn sm ${active ? 'primary' : ''}" style="width:100%" data-equip="name:${fx.id}">${active ? t('Đang dùng', 'Equipped') : t('Áp dụng', 'Equip')}</button>`
              : fx.gemPrice > 0
                ? `<button class="pill-btn sm" style="width:100%" data-buy="name:${fx.id}">${tecyIcon('gem', 14)} ${fx.gemPrice.toLocaleString()}</button>`
                : `<button class="pill-btn sm" style="width:100%" disabled>${tecyIcon('lock', 13)} ${t('Chưa mở', 'Locked')}</button>`}
          </div>`;
      }).join('')}</div>`;
    } else if (subKey === 'fonts') {
      body = `<div class="shop-item-grid">${NAME_FONTS.map((fn) => {
        const unlocked = isNameFontUnlocked(fn, eco);
        const active = p.nameFont === fn.id;
        const rMeta = RARITY_META[fn.rarity] || RARITY_META.BASIC;
        return `
          <div class="shop-card ${active ? 'equipped' : ''} ${!unlocked ? 'locked' : ''}" style="--ca:${fn.accent}">
            <div class="row between" style="margin-bottom:4px">
              <span class="rarity-pill" style="--rc:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
              ${fn.isLimit ? `<span class="limit-pill mini">LIMIT</span>` : ''}
            </div>
            <div class="shop-stage" style="min-height:62px">${renderStyledName({ text: p.name, effectId: p.nameEffect, fontId: fn.id, sizePx: 22 })}</div>
            <div class="trunc" style="font-weight:700;font-size:13px">${esc(lang === 'EN' ? fn.labelEn : fn.label)}</div>
            <div class="track-sub" style="font-size:11px;margin:2px 0 8px">${esc(unlocked ? t('Đã mở khoá', 'Unlocked') : (lang === 'EN' ? fn.hintEn : fn.hint))}</div>
            ${unlocked
              ? `<button class="pill-btn sm ${active ? 'primary' : ''}" style="width:100%" data-equip="font:${fn.id}">${active ? t('Đang dùng', 'Equipped') : t('Chọn phông', 'Equip')}</button>`
              : fn.gemPrice > 0
                ? `<button class="pill-btn sm" style="width:100%" data-buy="font:${fn.id}">${tecyIcon('gem', 14)} ${fn.gemPrice.toLocaleString()}</button>`
                : `<button class="pill-btn sm" style="width:100%" disabled>${tecyIcon('lock', 13)} ${t('Chưa mở', 'Locked')}</button>`}
          </div>`;
      }).join('')}</div>`;
    } else {
      const filter = ui.titleCat || 'ALL';
      const list = PROFILE_TITLES.filter((x) => filter === 'ALL' || x.category === filter);
      body = `
        <div class="row wrap" style="margin-bottom:12px">
          ${[['ALL', t('Tất cả', 'All')], ['MYTHIC', t('Siêu Danh Hiệu', 'Mythic')], ['GENERAL', t('Thành Tích', 'Achievements')], ['GENRE', t('Thể Loại', 'Genres')]].map(([k, l]) => `<button class="pill-btn sm ${filter === k ? 'primary' : ''}" data-tcat="${k}">${l}</button>`).join('')}
          ${p.selectedTitleId ? `<button class="pill-btn sm" data-equip="title:">${t('Gỡ danh hiệu', 'Unequip')}</button>` : ''}
        </div>
        <div class="track-grid">
          ${list.map((tl) => {
            const isElig = eligible.has(tl.id);
            const isClaimed = claimedSet.has(tl.id);
            const isEquipped = p.selectedTitleId === tl.id;
            const canClaim = isElig && !isClaimed;
            const req = tl.isSecret && !isElig
              ? t('Thử thách Tối Thượng ẩn · Chạm mốc 10.000 giờ để giải ấn', 'Hidden Supreme Trial · Reach 10,000h to unveil')
              : (lang === 'EN' ? tl.reqEn : tl.req);
            return `
              <div class="card" style="padding:14px;border-color:${canClaim ? '#1ed76088' : isEquipped ? 'var(--accent)' : 'var(--border)'}">
                <div class="row between" style="gap:8px;margin-bottom:6px">
                  ${renderTitleBadge(tl.id, lang, false, isElig || isClaimed)}
                  <span class="badge" style="color:#ffd54f">+${tl.gemReward} ${tecyIcon('gem', 12)}</span>
                </div>
                <div class="track-sub" style="font-size:12px;margin-bottom:10px">${esc(req)}</div>
                ${canClaim
                  ? `<button class="pill-btn primary sm" style="width:100%" data-claim-title="${tl.id}">${tecyIcon('gift', 14)} ${t('Nhận Danh Hiệu & Gem', 'Claim Title & Gems')}${tl.rewardFrame ? ` + ${tecyIcon('frame', 14)}` : ''}</button>`
                  : isClaimed || (tl.id === 'newbie' && isElig)
                    ? `<button class="pill-btn sm ${isEquipped ? 'primary' : ''}" style="width:100%" data-equip="title:${tl.id}">${isEquipped ? t('Đang gắn', 'Equipped') : t('Gắn danh hiệu', 'Equip')}</button>`
                    : `<div class="track-sub" style="font-size:11.5px;display:inline-flex;align-items:center;gap:4px">${tecyIcon('lock', 12)} ${t('Chưa đạt điều kiện', 'Not unlocked yet')}</div>`}
              </div>`;
          }).join('')}
        </div>`;
    }
  } else {
    body = `
      <div class="settings-grid">
        <div class="card">
          <div style="font-weight:800;margin-bottom:10px">${t('Tên hiển thị & Ảnh đại diện', 'Display Name & Avatar')}</div>
          <div class="row" style="margin-bottom:12px">
            <input class="search-input" id="cust-name-input" value="${esc(p.name)}" maxlength="40" style="background:var(--surface2);padding:10px 14px;border-radius:12px;border:1px solid var(--border)" />
            <button class="pill-btn primary sm" id="cust-save-name">${t('Lưu tên', 'Save')}</button>
          </div>
          <div class="row wrap">
            <label class="pill-btn sm">${tecyIcon('camera', 15)} ${t('Tải ảnh đại diện mới', 'Upload New Avatar')}<input type="file" id="cust-pick-avatar" accept="image/*" hidden /></label>
          </div>
          <div class="track-sub" style="margin-top:8px">${t('Tên & ảnh đại diện được đồng bộ lên đám mây chung với Android và không bao giờ bị đặt lại khi cập nhật.', 'Name & avatar sync across Windows & Android and never reset on updates.')}</div>
        </div>
        <div class="card">
          <div style="font-weight:800;margin-bottom:10px">${t('Màu nền Thẻ OLED (33 màu)', 'OLED Card Colors (33)')}</div>
          <div class="color-grid">
            ${CARD_PALETTE.map((c) => {
              const active = Number(p.profileCardColorHex) === c.argb;
              return `<button class="color-swatch ${active ? 'active' : ''}" data-cardcol="${c.argb}" title="${esc(lang === 'EN' ? c.labelEn : c.label)}" style="background:${c.hex}">${active ? '✓' : ''}</button>`;
            }).join('')}
          </div>
        </div>
      </div>`;
  }

  return `
    <div class="row between wrap" style="margin-bottom:12px">
      <div class="row">
        <button class="pill-btn sm" id="cust-back">← ${t('Hồ sơ', 'Profile')}</button>
        <div>
          <h2 class="page-title" style="margin:0">${tecyIcon('sparkles', 21)} ${t('Tùy chỉnh Hồ sơ', 'Customize Studio')}</h2>
          <div class="track-sub" style="font-size:11.5px">${t('Gọn 3 tab · Lưới trực quan · Thử Flex 1 chạm', 'Clean 3 tabs · Visual grid · 1-tap Flex preview')}</div>
        </div>
      </div>
      <div class="row">
        <button class="pill-btn primary sm" id="cust-open-store">${tecyIcon('shop', 15)} ${t('Cửa hàng', 'Shop')}</button>
      </div>
    </div>

    <div class="vip-hero-card compact-preview" style="--card-tint:${cardHex};--frame-accent:${frameAccent};margin-bottom:14px">
      ${renderCardEffectLayer(p.profileCardEffect)}
      ${renderFlexOverlay(p.avatarFrame, p.profileCardEffect, ui.flexNonce)}
      <button class="mini-flex-btn" id="cust-replay-flex">▶ ${t('Thử Flex', 'Test Flex')}</button>
      <div class="vip-hero-inner">
        <div class="row" style="gap:22px;align-items:center">
          ${renderFramedAvatar({ avatarUrl: p.avatarPath, name: p.name, frameId: p.avatarFrame, size: 104 })}
          <div style="display:flex;flex-direction:column;gap:5px;min-width:0">
            <div style="font-size:10px;font-weight:900;letter-spacing:1.1px;color:rgba(255,255,255,0.62)">${t('XEM TRƯỚC TRỰC TIẾP', 'LIVE PREVIEW')}</div>
            ${renderStyledName({ text: p.name, effectId: p.nameEffect, fontId: p.nameFont, sizePx: 23 })}
            ${p.selectedTitleId ? renderTitleBadge(p.selectedTitleId, lang) : ''}
            <div class="track-sub" style="font-size:11.5px">${esc(curFrameLbl)} · ${esc(curCardLbl)}</div>
          </div>
        </div>
      </div>
    </div>

    <div class="studio-tabs">
      <button class="studio-tab ${mainGroup === 'visual' ? 'active' : ''}" data-custtab="frames">${t('Khung & Thẻ', 'Frames & VFX')}</button>
      <button class="studio-tab ${mainGroup === 'identity' ? 'active' : ''}" data-custtab="${unclaimedTitles > 0 ? 'titles' : 'names'}">${t('Tên & Danh hiệu', 'Name & Titles')}${unclaimedTitles > 0 ? ` (+${unclaimedTitles})` : ''}</button>
      <button class="studio-tab ${mainGroup === 'profile' ? 'active' : ''}" data-custtab="info">${t('Hồ sơ & Màu', 'Profile & Colors')}</button>
    </div>
    ${subBar}
    ${body}
  `;
}

// ---- 9. Quests View ----
export function renderQuestsTab({ library }) {
  const lang = library.profile.language || 'VI';
  const t = (vi, en) => trOf(lang, vi, en);
  const eco = library.profile.economy || {};
  const { daily, weekly } = evaluateQuests(library, lang);
  const renderList = (list) => list.map((q) => {
    const pct = Math.min(100, Math.round((q.current / Math.max(1, q.target)) * 100));
    return `
      <div class="card" style="padding:14px;border-color:${q.canClaim ? '#2ee6a688' : 'var(--border)'}">
        <div class="row between" style="gap:10px">
          <div class="row" style="gap:10px;min-width:0">
            <span style="display:inline-flex;align-items:center">${tecyIcon(q.icon, 24)}</span>
            <div style="min-width:0">
              <div style="font-weight:800;font-size:14px">${esc(q.title)}</div>
              <div class="track-sub" style="font-size:11.5px">${esc(q.subtitle)}</div>
            </div>
          </div>
          ${q.canClaim
            ? `<button class="pill-btn primary sm" data-claim-quest="${esc(q.claimKey)}:${q.gemReward}">+${q.gemReward} ${tecyIcon('gem', 13)}</button>`
            : q.claimed
              ? `<span class="badge" style="color:var(--accent)">✓ ${t('Đã nhận', 'Claimed')}</span>`
              : `<span class="badge">${q.current}/${q.target} · +${q.gemReward} ${tecyIcon('gem', 12)}</span>`}
        </div>
        <div class="quest-bar"><div style="width:${pct}%"></div></div>
      </div>`;
  }).join('');

  return `
    <div class="row between wrap" style="margin-bottom:14px">
      <div class="row">
        <button class="pill-btn sm" id="quests-back">← ${t('Hồ sơ', 'Profile')}</button>
        <h2 class="page-title">${tecyIcon('target', 22)} ${t('Nhiệm vụ Gem', 'Gem Quests')}</h2>
      </div>
      <div class="gem-pill">${tecyIcon('gem', 15)} <span>${Number(eco.gems || 0).toLocaleString()}</span></div>
    </div>
    <div class="sec-title"><span style="display:inline-flex;align-items:center;gap:6px">${tecyIcon('sun', 16)} ${t('Nhiệm vụ hằng ngày', 'Daily Quests')}</span></div>
    <div class="track-grid">${renderList(daily)}</div>
    <div class="sec-title"><span style="display:inline-flex;align-items:center;gap:6px">${tecyIcon('calendar', 16)} ${t('Nhiệm vụ tuần', 'Weekly Quests')}</span></div>
    <div class="track-grid">${renderList(weekly)}</div>
  `;
}

// ---- 10. Friends & Music Chat View ----
export function renderFriendsTab({ library, authState, ui, player }) {
  const lang = library.profile.language || 'VI';
  const t = (vi, en) => trOf(lang, vi, en);
  if (!authState.session) {
    return `
      <div class="row" style="margin-bottom:14px"><button class="pill-btn sm" id="fr-back">← ${t('Hồ sơ', 'Profile')}</button><h2 class="page-title">${tecyIcon('users', 22)} ${t('Bạn bè & Chat nhạc', 'Friends & Music Chat')}</h2></div>
      <div class="card" style="text-align:center;padding:34px">
        <div style="font-size:17px;font-weight:800;margin-bottom:8px">${t('Đăng nhập Google để kết bạn & xem bạn đang nghe gì', 'Sign in with Google to add friends & see what they listen to')}</div>
        <button class="pill-btn primary" id="btn-prof-gg">${t('Đăng nhập Google', 'Sign in with Google')}</button>
      </div>`;
  }
  const myCode = friendCodeOf(authState.session.userId);
  const pMap = ui.socialProfileMap || {};
  const friends = ui.friendsList || [];
  const accepted = friends.filter((f) => f.status === 'accepted');
  const pending = friends.filter((f) => f.status !== 'accepted');
  const activeChat = ui.activeChatFriend;

  const renderPerson = (u, actionsHtml) => {
    const sc = pMap[u.userId];
    const live = sc?.nowPlaying && isNowPlayingLive(sc.nowPlaying) ? sc.nowPlaying : null;
    return `
      <div class="card social-row" data-view-prof="${esc(u.userId)}" style="padding:12px 14px;cursor:pointer">
        ${renderFramedAvatar({ avatarUrl: sc?.avatarUrl || u.avatarUrl, name: sc?.displayName || u.displayName, frameId: sc?.avatarFrame || 'NONE', size: 52 })}
        <div class="grow" style="min-width:0">
          <div class="row wrap" style="gap:6px">
            ${renderStyledName({ text: sc?.displayName || u.displayName, effectId: sc?.nameEffect || 'DEFAULT', fontId: sc?.nameFont || 'DEFAULT', sizePx: 15 })}
            ${sc?.titleId ? renderTitleBadge(sc.titleId, lang, true) : ''}
          </div>
          ${live
            ? `<div class="trunc" style="font-size:12px;font-weight:700;color:var(--accent);margin-top:2px;display:flex;align-items:center;gap:5px">${tecyIcon('headphones', 13)} <span class="trunc">${t('Đang nghe', 'Listening')}: ${esc(live.title)}</span></div>`
            : `<div class="track-sub trunc">${esc(u.friendCode)} · ${t('Chạm để xem hồ sơ', 'Click to view profile')}</div>`}
        </div>
        <div class="row" onclick="event.stopPropagation()">${actionsHtml}</div>
      </div>`;
  };

  return `
    <div class="row between wrap" style="margin-bottom:14px">
      <div class="row">
        <button class="pill-btn sm" id="fr-back">← ${t('Hồ sơ', 'Profile')}</button>
        <h2 class="page-title">${tecyIcon('users', 22)} ${t('Bạn bè & Chat nhạc', 'Friends & Music Chat')}</h2>
      </div>
      <div class="row">
        <button class="pill-btn primary sm" id="btn-open-jam">${tecyIcon('headphones', 14)} ${t('Phòng Jam', 'Jam Room')}</button>
        <button class="pill-btn sm" id="fr-copy-code">${tecyIcon('copy', 14)} ${esc(myCode)}</button>
        <button class="pill-btn sm" id="fr-refresh">${tecyIcon('refresh', 14)} ${t('Làm mới', 'Refresh')}</button>
      </div>
    </div>

    <div class="friends-layout">
      <div>
        <form id="fr-search-form" class="search-field" style="margin-bottom:12px">
          <input class="search-input" id="fr-search-inp" value="${esc(ui.friendQuery || '')}" placeholder="${t('Tìm bạn theo tên hoặc mã USR#...', 'Search by name or USR# code...')}" />
          <button class="pill-btn primary sm" type="submit">${t('Tìm', 'Find')}</button>
        </form>

        ${(ui.friendSearchResults || []).length ? `
          <div class="sec-title"><span>${t('Kết quả tìm kiếm', 'Search Results')}</span></div>
          <div style="display:flex;flex-direction:column;gap:8px;margin-bottom:14px">
            ${ui.friendSearchResults.map((u) => renderPerson(u, `<button class="pill-btn primary sm" data-add-fr="${esc(u.userId)}">+ ${t('Kết bạn', 'Add')}</button>`)).join('')}
          </div>` : ''}

        ${pending.length ? `
          <div class="sec-title"><span>${t('Lời mời chờ xử lý', 'Pending Requests')} (${pending.length})</span></div>
          <div style="display:flex;flex-direction:column;gap:8px;margin-bottom:14px">
            ${pending.map((u) => renderPerson(u, u.incoming
              ? `<button class="pill-btn primary sm" data-acc-fr="${esc(u.userId)}">${t('Chấp nhận', 'Accept')}</button>`
              : `<span class="badge">${t('Đang chờ', 'Pending')}</span>`)).join('')}
          </div>` : ''}

        <div class="sec-title"><span>${t('Bạn bè', 'Friends')} (${accepted.length})</span></div>
        <div style="display:flex;flex-direction:column;gap:8px">
          ${accepted.length
            ? accepted.map((u) => renderPerson(u, `<button class="pill-btn sm ${activeChat?.userId === u.userId ? 'primary' : ''}" data-open-chat="${esc(u.userId)}">${tecyIcon('chat', 14)} Chat</button>`)).join('')
            : `<div class="track-sub">${t('Chưa có bạn bè. Tìm mã USR# hoặc chọn người bên dưới để kết bạn!', 'No friends yet. Search a USR# code or add suggested members below!')}</div>`}
        </div>

        ${(ui.suggestedUsers || []).length ? `
          <div class="sec-title"><span>${t('Thành viên gợi ý', 'Suggested Members')}</span></div>
          <div style="display:flex;flex-direction:column;gap:8px">
            ${ui.suggestedUsers.slice(0, 6).map((u) => renderPerson(u, `<button class="pill-btn sm" data-add-fr="${esc(u.userId)}">+ ${t('Kết bạn', 'Add')}</button>`)).join('')}
          </div>` : ''}
      </div>

      <!-- Music Chat Panel -->
      <div class="card chat-panel">
        ${activeChat ? `
          <div class="row between" style="padding-bottom:10px;border-bottom:1px solid var(--border)">
            <div class="row">
              <strong style="display:inline-flex;align-items:center;gap:6px">${tecyIcon('chat', 16)} ${esc(activeChat.displayName)}</strong>
              <span class="track-sub">${esc(activeChat.friendCode)}</span>
            </div>
            <button class="pill-btn sm" id="chat-reload">${tecyIcon('refresh', 14)}</button>
          </div>
          <div class="chat-messages" id="chat-messages">
            ${(ui.chatMessages || []).length ? ui.chatMessages.map((m, idx) => {
              const mine = m.senderId === authState.session.userId;
              const tk = m.tracks[0];
              return `
                <div class="chat-bubble ${mine ? 'mine' : ''}">
                  <div class="row" style="gap:10px">
                    <div class="track-art" style="width:42px;height:42px;flex:0 0 42px">${tk?.thumbUrl ? `<img src="${esc(tk.thumbUrl)}" alt=""/>` : tecyIcon('music_note', 18)}</div>
                    <div class="grow" style="min-width:0">
                      <div class="trunc" style="font-weight:700;font-size:13px">${esc(m.title || tk?.title)}</div>
                      <div class="track-sub trunc">${esc(m.subtitle || tk?.artist)}</div>
                    </div>
                    <button class="pill-btn primary sm" data-play-chat="${idx}">▶</button>
                  </div>
                  ${m.note ? `<div style="margin-top:6px;font-size:12.5px;color:#e2e8f0">"${esc(m.note)}"</div>` : ''}
                </div>`;
            }).join('') : `<div class="track-sub" style="text-align:center;padding:30px 0">${t('Chưa có bài nhạc nào được chia sẻ. Gửi bài bạn đang nghe cho bạn ấy ngay!', 'No shared songs yet. Send what you are listening to!')}</div>`}
          </div>
          <div class="chat-compose">
            <input class="search-input" id="chat-note-inp" placeholder="${t('Lời nhắn kèm bài hát đang phát...', 'Add a note with current song...')}" style="background:var(--surface2);padding:9px 12px;border-radius:12px;border:1px solid var(--border)" />
            <button class="pill-btn primary sm" id="chat-send-cur" ${!player.track ? 'disabled' : ''}>${tecyIcon('send', 14)} ${t('Gửi bài đang phát', 'Send Playing')}</button>
          </div>`
          : `<div style="text-align:center;padding:48px 16px;color:var(--muted)">
              <div style="margin-bottom:8px">${tecyIcon('chat', 36)}</div>
              <div style="font-weight:700;color:var(--text)">${t('Chọn 1 người bạn để mở Chat nhạc', 'Select a friend to open Music Chat')}</div>
              <div class="track-sub" style="margin-top:4px">${t('Gửi thẳng bài đang nghe hoặc bấm vào hồ sơ để xem họ đang phát bài gì.', 'Share playing tracks or click profiles to see what they are listening to.')}</div>
            </div>`}
      </div>
    </div>
  `;
}

// ---- 11. Leaderboard View ----
export function renderLeaderboardTab({ library, authState, ui }) {
  const lang = library.profile.language || 'VI';
  const t = (vi, en) => trOf(lang, vi, en);
  const tab = ui.lbTab || 'MONTH';
  const rows = ui.lbRows || [];
  const myId = authState.session?.userId;

  return `
    <div class="row between wrap" style="margin-bottom:14px">
      <div class="row">
        <button class="pill-btn sm" id="lb-back">← ${t('Hồ sơ', 'Profile')}</button>
        <h2 class="page-title">${tecyIcon('medal', 22)} ${t('Bảng xếp hạng nghe nhạc', 'Listening Leaderboard')}</h2>
      </div>
      <div class="row">
        ${[['MONTH', t('Tháng này', 'This Month')], ['ALL', t('Tất cả', 'All Time')], ['FRIENDS', t('Bạn bè', 'Friends')]].map(([k, l]) => `<button class="pill-btn sm ${tab === k ? 'primary' : ''}" data-lbtab="${k}">${l}</button>`).join('')}
        <button class="pill-btn sm" id="lb-refresh">${tecyIcon('refresh', 14)}</button>
      </div>
    </div>

    ${ui.lbLoading ? `<div class="track-sub" style="padding:24px 0">${t('Đang tải bảng xếp hạng...', 'Loading leaderboard...')}</div>` : `
      <div style="display:flex;flex-direction:column;gap:8px">
        ${rows.map((e, i) => {
          const rankCol = i === 0 ? '#ffd54f' : i === 1 ? '#d0d7e2' : i === 2 ? '#e09f67' : 'var(--muted)';
          const sec = tab === 'MONTH' ? e.monthSeconds : e.totalSeconds;
          const plays = tab === 'MONTH' ? (e.monthPlays || 0) : (e.totalPlays || 0);
          const live = e.nowPlaying && isNowPlayingLive(e.nowPlaying) ? e.nowPlaying : null;
          const isMe = myId && e.userId === myId;
          return `
            <div class="card social-row ${isMe ? 'lb-me' : ''}" data-view-prof="${esc(e.userId)}" style="padding:12px 16px;cursor:pointer">
              <div style="width:28px;text-align:center;font-size:16px;font-weight:900;color:${rankCol}">#${i + 1}</div>
              ${renderFramedAvatar({ avatarUrl: e.avatarUrl, name: e.displayName, frameId: e.avatarFrame || 'NONE', size: 52 })}
              <div class="grow" style="min-width:0">
                <div class="row wrap" style="gap:6px">
                  ${renderStyledName({ text: isMe ? `${e.displayName} (${t('Bạn', 'You')})` : e.displayName, effectId: e.nameEffect || 'DEFAULT', fontId: e.nameFont || 'DEFAULT', sizePx: 15.5 })}
                  ${e.titleId ? renderTitleBadge(e.titleId, lang, true) : ''}
                </div>
                ${live
                  ? `<div class="trunc" style="font-size:12px;font-weight:700;color:var(--accent);margin-top:2px;display:flex;align-items:center;gap:5px">${tecyIcon('headphones', 13)} <span class="trunc">${t('Đang nghe', 'Listening')}: ${esc(live.title)}</span></div>`
                  : `<div class="track-sub trunc">${plays} ${t('lượt', 'plays')}${sec > 0 && e.topArtist ? ` · ${esc(e.topArtist)}` : ''}</div>`}
              </div>
              <div style="text-align:right">
                <div style="font-weight:900;color:var(--accent);font-size:15px">${fmtTotalLang(sec, lang)}</div>
                <div class="track-sub" style="font-size:11px">${t('Xem hồ sơ ›', 'Profile ›')}</div>
              </div>
            </div>`;
        }).join('')}
      </div>`}
  `;
}

// ---- 12. Community Music & Beat Store View ----
export function renderCommunityTab({ library, authState, ui, player }) {
  const lang = library.profile.language || 'VI';
  const t = (vi, en) => trOf(lang, vi, en);
  const kind = ui.commKind || 'all';
  const list = (ui.commTracks || []).filter((x) => kind === 'all' || x.kind === kind);

  return `
    <div class="row between wrap" style="margin-bottom:14px">
      <div class="row">
        <button class="pill-btn sm" id="comm-back">← ${t('Hồ sơ', 'Profile')}</button>
        <h2 class="page-title">${tecyIcon('cloud', 22)} ${t('Nhạc cộng đồng & Kho Beat', 'Community Music & Beat Store')}</h2>
      </div>
      <div class="row">
        ${[['all', t('Tất cả', 'All')], ['song', t('Nhạc cộng đồng', 'Songs')], ['beat', t('Kho Beat', 'Beats')]].map(([k, l]) => `<button class="pill-btn sm ${kind === k ? 'primary' : ''}" data-commk="${k}">${l}</button>`).join('')}
        <button class="pill-btn primary sm" id="comm-toggle-up">${ui.commUploadOpen ? t('Đóng form', 'Close') : `+ ${t('Đăng nhạc / Beat', 'Upload')}`}</button>
        <button class="pill-btn sm" id="comm-refresh">${tecyIcon('refresh', 14)}</button>
      </div>
    </div>

    ${ui.commUploadOpen ? `
      <form class="card" id="comm-upload-form" style="margin-bottom:16px">
        <div style="font-weight:800;margin-bottom:10px">${t('Đăng bài hát hoặc Beat lên cộng đồng (tối đa 24 MB)', 'Upload Track or Beat (max 24 MB)')}</div>
        ${!authState.session ? `<div class="track-sub">${t('Vui lòng đăng nhập Google để đăng tải.', 'Please sign in with Google to upload.')}</div>` : `
          <div class="settings-grid" style="margin-bottom:10px">
            <input class="search-input" id="cu-title" required placeholder="${t('Tên bài hát / Beat *', 'Title *')}" style="background:var(--surface2);padding:10px 12px;border-radius:12px;border:1px solid var(--border)" />
            <input class="search-input" id="cu-artist" required placeholder="${t('Nghệ sĩ / Producer *', 'Artist / Producer *')}" style="background:var(--surface2);padding:10px 12px;border-radius:12px;border:1px solid var(--border)" />
            <select id="cu-kind" style="background:var(--surface2);color:#fff;padding:10px 12px;border-radius:12px;border:1px solid var(--border)">
              <option value="song">${t('Nhạc cộng đồng', 'Community Song')}</option>
              <option value="beat">${t('Kho Beat', 'Beat')}</option>
            </select>
            <input class="search-input" id="cu-bpm" type="number" min="40" max="240" placeholder="BPM (tuỳ chọn cho Beat)" style="background:var(--surface2);padding:10px 12px;border-radius:12px;border:1px solid var(--border)" />
          </div>
          <div class="row wrap between">
            <input type="file" id="cu-file" accept="audio/*" required />
            <button class="pill-btn primary sm" type="submit" ${ui.commUploading ? 'disabled' : ''}>${ui.commUploading ? t('Đang tải lên...', 'Uploading...') : t('Đăng ngay', 'Publish')}</button>
          </div>`}
      </form>` : ''}

    ${ui.commLoading ? `<div class="track-sub" style="padding:20px 0">${t('Đang tải nhạc cộng đồng...', 'Loading community tracks...')}</div>` : `
      <div class="track-grid">
        ${list.map((c, idx) => {
          const playing = player.track?.id === `comm:${c.id}`;
          return `
            <div class="track-row ${playing ? 'playing-row' : ''}" data-play-comm="${idx}">
              <div class="track-art">${c.coverUrl ? `<img src="${esc(c.coverUrl)}" alt=""/>` : (c.kind === 'beat' ? tecyIcon('piano', 20) : tecyIcon('music_note', 20))}<div class="art-play">▶</div></div>
              <div class="grow" style="min-width:0">
                <div class="track-title trunc ${playing ? 'active' : ''}">${esc(c.title)}${c.kind === 'beat' && c.bpm ? ` (${c.bpm} BPM)` : ''}</div>
                <div class="track-sub trunc">${esc(c.artist)} · ${c.kind === 'beat' ? 'Beat' : esc(c.uploaderName)} · ${c.playCount} ${t('lượt', 'plays')}</div>
              </div>
              <span class="badge">${c.kind === 'beat' ? 'BEAT' : 'SONG'}</span>
            </div>`;
        }).join('')}
      </div>`}
  `;
}

// ---- 13. Public Profile Dialog Modal (with Flex VFX + Live Now Playing "Nghe cùng" + Top 3 + Like) ----
export function renderPublicProfileModal({ ui, authState, lang = 'VI' }) {
  const sc = ui.viewingProfile;
  if (!sc) return '';
  const t = (vi, en) => trOf(lang, vi, en);
  const isMe = Boolean(authState.session?.userId && sc.userId === authState.session.userId);
  const isFriend = (ui.friendsList || []).some((f) => f.userId === sc.userId && f.status === 'accepted');
  const cardHex = argbToHex(sc.cardColorHex, '#142E27');
  const frameAccent = (FRAME_BY_ID[sc.avatarFrame]?.colors?.[0]) || '#2ee6a6';
  const live = sc.nowPlaying && isNowPlayingLive(sc.nowPlaying) ? sc.nowPlaying : null;
  const isSupreme = sc.avatarFrame === 'ETERNAL_SOVEREIGN';
  const pubTotalFrames = PUBLIC_AVATAR_FRAMES.length - 1;
  const pubEco = sc.economy || {};
  const pubUnlockedFramesList = PUBLIC_AVATAR_FRAMES.filter((f) => f.id !== 'NONE' && isFrameUnlocked(f, sc.totalSeconds || 0, pubEco));
  const pubClaimedSet = new Set(pubEco.claimedTitleIds || []);
  if (sc.titleId) pubClaimedSet.add(sc.titleId);
  const pubUnlockedTitlesList = PROFILE_TITLES.filter((tl) => pubClaimedSet.has(tl.id));
  const pubRankedRaw = mergeRankedTracks(sc.rankedTracks, sc.topTracks);
  const pubRankedList = pubRankedRaw
    .map((s) => ({ track: s, listenSec: Number(s.totalSec || 0), tier: getTrackMasteryTier(Number(s.totalSec || 0)) }))
    .filter((x) => x.tier != null)
    .sort((a, b) => b.listenSec - a.listenSec);
  const pubRankCounts = Object.fromEntries(TRACK_MASTERY_TIERS.map((tr) => [tr.id, 0]));
  for (const r of pubRankedList) pubRankCounts[r.tier.id] += 1;
  const pubAchTab = ui.pubAchTab || 'frames';
  const pubBannerObj = BANNER_BY_ID[sc.profileBanner || 'BANNER_DEFAULT'] || BANNER_BY_ID.BANNER_DEFAULT;
  const pubFrameObj = FRAME_BY_ID[sc.avatarFrame] || FRAME_BY_ID.NONE;

  return `
    <div class="modal-backdrop" id="pub-prof-backdrop">
      <div class="modal-card pub-profile-modal">
        <div class="discord-profile-card" style="margin-bottom:12px">
          ${renderFlexOverlay(sc.avatarFrame, sc.profileCardEffect, ui.pubFlexNonce)}
          <div class="discord-banner" style="height:142px">
            <canvas class="profile-banner-canvas" data-banner-id="${esc(sc.profileBanner || 'BANNER_DEFAULT')}" data-banner-tint="${esc(cardHex)}"></canvas>
            ${renderCardEffectLayer(sc.profileCardEffect)}
            <div class="discord-banner-feather" aria-hidden="true"></div>
            <div class="discord-banner-top-pills" style="right:46px">
              ${pubBannerObj.isLimit ? `<span class="limit-pill mini">${esc(pubBannerObj.seasonTag || 'LIMIT')}</span>` : ''}
            </div>
            <button class="icon-btn pub-close-btn" id="pub-prof-close" aria-label="Close" style="z-index:5">✕</button>
          </div>
          <div class="discord-body">
            <div class="discord-body-inner">
              <div class="discord-avatar-row">
                <div class="discord-avatar-anchor">
                  ${renderFramedAvatar({ avatarUrl: sc.avatarUrl, name: sc.displayName, frameId: sc.avatarFrame, size: 88 })}
                  ${live ? `<span class="discord-status-dot" title="${t('Đang nghe nhạc', 'Listening')}"></span>` : ''}
                </div>
                <div class="discord-collection-counters">
                  <button class="coll-stat" data-pub-achtab="frames"><strong>${pubUnlockedFramesList.length}<span>/${pubTotalFrames}</span></strong><em>${t('Khung', 'Frames')}</em></button>
                  <button class="coll-stat" data-pub-achtab="titles"><strong>${pubUnlockedTitlesList.length}<span>/${PROFILE_TITLES.length}</span></strong><em>${t('Danh hiệu', 'Titles')}</em></button>
                  <button class="coll-stat" data-pub-achtab="ranks"><strong>${pubRankedList.length}</strong><em>Rank</em></button>
                </div>
              </div>

              <div class="discord-identity-clean">
                <div class="row wrap" style="gap:7px;align-items:center">
                  ${renderStyledName({ text: isMe ? `${sc.displayName} (${t('Bạn', 'You')})` : sc.displayName, effectId: sc.nameEffect, fontId: sc.nameFont, sizePx: 21 })}
                  ${isSupreme ? `<span class="badge">10.000H SUPREME</span>` : ''}
                </div>
                <div class="row wrap" style="gap:7px;align-items:center;margin-top:5px">
                  ${sc.titleId ? renderTitleBadge(sc.titleId, lang, true) : ''}
                  ${pubFrameObj.isLimit ? `<span class="limit-pill mini">${esc(pubFrameObj.seasonTag || 'LIMIT')}</span>` : ''}
                  <span class="track-sub">${esc(sc.friendCode)}</span>
                  ${(!isMe || ui.viewingLikeCount > 0) ? `
                    <button class="pill-btn sm ${ui.viewingLikedByMe ? 'danger' : ''}" id="pub-like-btn" ${isMe || !authState.session || ui.viewingLikedByMe ? 'disabled' : ''}>
                      ${tecyIcon(ui.viewingLikedByMe ? 'heart' : 'heart_outline', 14)} ${ui.viewingLikedByMe ? t(`Đã thích (${ui.viewingLikeCount})`, `Liked (${ui.viewingLikeCount})`) : t(`Thích (${ui.viewingLikeCount})`, `Like (${ui.viewingLikeCount})`)}
                    </button>` : ''}
                </div>

                ${live ? `<div style="margin-top:12px">${renderNowPlayingCard({
                  title: live.title,
                  artist: live.artist,
                  thumbUrl: live.thumbUrl,
                  actionLabel: live.trackId && !live.trackId.startsWith('local:') ? t('Nghe cùng', 'Listen') : '',
                  btnId: live.trackId && !live.trackId.startsWith('local:') ? 'pub-listen-along' : '',
                  lang,
                })}</div>` : (!ui.loadingProfile ? `
                  <div class="np-idle-pill" style="margin-top:10px"><span class="dot"></span><span>${t('Hiện không phát nhạc', 'Not listening right now')}</span></div>` : '')}

                <div class="discord-stats-bar" style="cursor:default">
                  <div class="stat-cell"><div class="stat-val">${fmtTotalLang(sc.totalSeconds, lang)}</div><div class="stat-lbl">${t('Tổng nghe', 'Total')}</div></div>
                  <div class="stat-div"></div>
                  <div class="stat-cell"><div class="stat-val">${fmtTotalLang(sc.monthSeconds, lang)}</div><div class="stat-lbl">${t('Tháng này', 'Month')}</div></div>
                  <div class="stat-div"></div>
                  <div class="stat-cell"><div class="stat-val">${sc.totalPlays}</div><div class="stat-lbl">${t('Lượt nghe', 'Plays')}</div></div>
                </div>
              </div>

              <!-- Full Borderless "Đã đạt được" Showcase of Viewed User (Frames · Titles · Ranks) -->
              <div class="discord-ach-section">
                <div class="row between wrap" style="gap:8px;margin-bottom:10px">
                  <span style="font-weight:700;font-size:13.5px">${t('Đã đạt được', 'Collection')}</span>
                  <div class="discord-ach-tabs">
                    <button class="ach-tab ${pubAchTab === 'frames' ? 'active' : ''}" data-pub-achtab="frames">${t('Khung', 'Frames')} (${pubUnlockedFramesList.length})</button>
                    <button class="ach-tab ${pubAchTab === 'titles' ? 'active' : ''}" data-pub-achtab="titles">${t('Danh hiệu', 'Titles')} (${pubUnlockedTitlesList.length})</button>
                    <button class="ach-tab ${pubAchTab === 'ranks' ? 'active' : ''}" data-pub-achtab="ranks">Rank (${pubRankedList.length})</button>
                  </div>
                </div>

                ${pubAchTab === 'frames' ? `
                  <div class="ach-frame-grid">
                    ${pubUnlockedFramesList.length ? pubUnlockedFramesList.slice(0, 18).map((f) => `
                      <div class="ach-frame-tile ${sc.avatarFrame === f.id ? 'active' : ''}" style="cursor:default">
                        ${f.isLimit ? `<span class="limit-pill mini" style="position:absolute;top:2px;right:4px;z-index:4">LIMIT</span>` : ''}
                        ${renderFramedAvatar({ avatarUrl: sc.avatarUrl, name: sc.displayName, frameId: f.id, size: 54 })}
                        <span class="trunc ach-frame-lbl">${sc.avatarFrame === f.id ? '● ' : ''}${esc(lang === 'EN' ? f.labelEn : f.label)}</span>
                      </div>`).join('') : `<div class="track-sub">${t('Chưa mở khóa khung nào.', 'No frames unlocked yet.')}</div>`}
                  </div>
                ` : pubAchTab === 'titles' ? `
                  <div class="ach-pill-grid">
                    ${pubUnlockedTitlesList.length ? pubUnlockedTitlesList.slice(0, 20).map((tl) => `
                      <span class="ach-title-btn ${sc.titleId === tl.id ? 'active' : ''}" style="cursor:default">
                        ${renderTitleBadge(tl.id, lang, true, true)}
                      </span>`).join('') : `<div class="track-sub">${t('Chưa có danh hiệu nào.', 'No titles yet.')}</div>`}
                  </div>
                ` : `
                  <div class="ach-rank-summary">
                    ${[...TRACK_MASTERY_TIERS].reverse().map((tier) => `
                      <div class="ach-rank-chip">
                        ${renderValorantRankSvg(tier.id, 20)}
                        <div>
                          <div style="font-size:10.5px;font-weight:700;color:${tier.color}">${lang === 'EN' ? tier.labelEn : tier.labelVi}</div>
                          <div style="font-size:11.5px;font-weight:700">${pubRankCounts[tier.id] || 0}</div>
                        </div>
                      </div>`).join('')}
                  </div>
                  ${pubRankedList.length ? `
                    <div class="ach-ranked-list">
                      ${pubRankedList.map((entry, idx) => `
                        <div class="ach-ranked-row" data-pub-ranked="${idx}" style="cursor:pointer">
                          ${renderValorantRankSvg(entry.tier.id, 22)}
                          <div class="grow" style="min-width:0">
                            <div class="trunc" style="font-weight:600;font-size:12.5px">${esc(entry.track.title)}</div>
                            <div class="track-sub trunc" style="font-size:11px">${esc(entry.track.artist || '')}</div>
                          </div>
                          <span style="font-size:11px;font-weight:600;color:${entry.tier.color}">${esc(lang === 'EN' ? entry.tier.labelEn : entry.tier.labelVi)} · ${formatTrackMasteryDuration(entry.listenSec, lang)}</span>
                        </div>`).join('')}
                    </div>` : `<div class="track-sub">${t('Chưa có đĩa nào lên hạng.', 'No ranked discs yet.')}</div>`}
                `}
              </div>
            </div>
          </div>
        </div>

        ${sc.topTracks?.length ? `
          <div style="font-weight:800;font-size:13.5px;margin-bottom:6px">${t('Top 3 bài hát nghe nhiều nhất', 'Top 3 Most Played Songs')}</div>
          <div style="display:flex;flex-direction:column;gap:6px;margin-bottom:12px">
            ${sc.topTracks.slice(0, 3).map((s, idx) => `
              <div class="track-row" data-pub-track="${idx}" style="background:rgba(255,255,255,0.04);padding:7px 10px">
                <strong style="color:${idx === 0 ? '#ffd54f' : idx === 1 ? '#d0d7e2' : '#e09f67'};width:18px">${idx + 1}</strong>
                <div class="track-art" style="width:38px;height:38px;flex:0 0 38px">${s.thumbUrl ? `<img src="${esc(s.thumbUrl)}" alt=""/>` : tecyIcon('music_note', 18)}</div>
                <div class="grow" style="min-width:0">
                  <div class="trunc" style="font-weight:700;font-size:13px">${esc(s.title)}</div>
                  <div class="track-sub trunc">${esc(s.artist)} · ${fmtTotalLang(s.totalSec || 0, lang)}${s.playCount > 0 ? ` · ${s.playCount} ${t('lượt', 'plays')}` : ''}</div>
                </div>
                <span style="color:var(--accent)">▶</span>
              </div>`).join('')}
          </div>` : ''}

        ${sc.topArtists?.length ? `
          <div style="font-weight:800;font-size:13.5px;margin-bottom:6px">${t('Top 3 nghệ sĩ yêu thích', 'Top 3 Favorite Artists')}</div>
          <div class="row" style="gap:8px;margin-bottom:12px">
            ${sc.topArtists.slice(0, 3).map((a, idx) => `
              <div class="card" style="flex:1;padding:10px 6px;text-align:center;min-width:0">
                <div style="font-size:11px;font-weight:900;color:${idx === 0 ? '#ffd54f' : idx === 1 ? '#d0d7e2' : '#e09f67'}">#${idx + 1}</div>
                <div class="trunc" style="font-weight:700;font-size:12.5px;margin-top:2px">${esc(a.artist)}</div>
                <div class="track-sub" style="font-size:10.5px">${fmtTotalLang(a.totalSec || 0, lang)}</div>
              </div>`).join('')}
          </div>` : ''}

        ${!isMe && authState.session ? `
          <div class="row" style="gap:8px;margin-top:6px">
            <button class="pill-btn primary" style="flex:1" id="pub-open-chat">${tecyIcon('chat', 15)} ${t('Chat nhạc', 'Music Chat')}</button>
            ${!isFriend ? `<button class="pill-btn" style="flex:1" id="pub-add-friend">+ ${t('Kết bạn', 'Add Friend')}</button>` : ''}
          </div>` : ''}
      </div>
    </div>
  `;
}

// ---- 14. Owner-Only Admin Panel Modal (SHA-256 Email Gated) ----
export function renderAdminModal({ library, authState }) {
  if (!isAdminEmail(authState.session?.email)) return '';
  const eco = library.profile?.economy || {};
  return `
    <div class="modal-backdrop" id="admin-backdrop">
      <div class="modal-card" style="max-width:520px;border-color:rgba(255,213,79,0.58)">
        <div class="row between" style="margin-bottom:12px">
          <div>
            <div style="font-size:16px;font-weight:900;color:#ffe57f;letter-spacing:0.6px">TECYMISUT ADMIN PANEL</div>
            <div class="track-sub" style="font-size:11.5px">Quyền Chủ Sở Hữu · Đồng bộ Cloud Android & PC</div>
          </div>
          <button class="icon-btn" id="admin-close" aria-label="Close">✕</button>
        </div>
        <div class="card" style="padding:10px 12px;margin-bottom:12px;font-size:12px;line-height:1.55;color:#e2e8f0">
          Khung: <strong>${(eco.ownedFrames || []).length}/${PUBLIC_AVATAR_FRAMES.length - 1}</strong> ·
          Thẻ: <strong>${(eco.ownedCardEffects || []).length}/${CARD_EFFECTS.length - 1}</strong> ·
          Tên: <strong>${(eco.ownedNameEffects || []).length}/${NAME_EFFECTS.length}</strong> ·
          Phông: <strong>${(eco.ownedNameFonts || []).length}/${NAME_FONTS.length}</strong> ·
          Danh hiệu: <strong>${(eco.claimedTitleIds || []).length}/${PROFILE_TITLES.length}</strong> ·
          Gem: <strong style="color:#ffd54f">${Number(eco.gems || 0).toLocaleString()}</strong>
        </div>
        <button class="pill-btn" id="admin-unlock-all" style="width:100%;justify-content:center;padding:12px;margin-bottom:12px;background:#ffd54f;color:#1a1000;border-color:transparent;font-weight:900">
          MỞ KHÓA TẤT CẢ (52 Khung · 32 Thẻ · 87 DH + 999K Gem)
        </button>
        <div style="font-weight:800;font-size:12.5px;margin-bottom:8px">Mở nhanh từng mục & Nạp Gem</div>
        <div class="row wrap" style="gap:7px;margin-bottom:12px">
          <button class="pill-btn sm" data-admin-cat="frames">52 Khung AVT</button>
          <button class="pill-btn sm" data-admin-cat="cards">32 Thẻ VFX</button>
          <button class="pill-btn sm" data-admin-cat="names">15 Tên VFX</button>
          <button class="pill-btn sm" data-admin-cat="fonts">8 Phông chữ</button>
          <button class="pill-btn sm" data-admin-cat="titles">87 Danh hiệu</button>
          <button class="pill-btn sm" data-admin-gems="100000">+100.000 Gem</button>
          <button class="pill-btn sm" data-admin-gems="999999">+999.999 Gem</button>
        </div>
        <div style="font-weight:800;font-size:12.5px;margin-bottom:8px">Đeo nhanh Bộ VIP Test Ngay</div>
        <div class="row wrap" style="gap:7px;margin-bottom:14px">
          <button class="pill-btn sm" data-admin-equip="ETERNAL_SOVEREIGN:CARD_ECLIPSE_CORONA:PRISMATIC_GOD_NAME:eternal_sovereign">10.000h Tối Thượng</button>
          <button class="pill-btn sm" data-admin-equip="ABYSSAL_DEMON:CARD_INFERNO_EMBERS:INFERNO_FLAME_NAME:immortal">Combo Hắc Long</button>
          <button class="pill-btn sm" data-admin-equip="SAKURA_SHRINE:CARD_SAKURA_STORM:SAKURA_BLOOM_NAME:legend">Combo Anh Đào</button>
          <button class="pill-btn sm" data-admin-equip="THUNDER_GOD:CARD_THUNDER_STORM:THUNDER_SPARK_NAME:night_owl">Combo Lôi Thần</button>
        </div>
        <button class="pill-btn primary" id="admin-sync-now" style="width:100%;justify-content:center;padding:10px">
          Đồng bộ lên Cloud (Android nhận ngay)
        </button>
      </div>
    </div>
  `;
}

// ---- 15. Editorial 2026 6-Page 3D Book-Flip Recap Modal (Signature Anti-AI Physical Artifacts) ----
function buildDeterministicBarcodeSvg(seed, bars = 34) {
  let h = 2166136261 >>> 0;
  for (let i = 0; i < seed.length; i++) h = Math.imul((h ^ seed.charCodeAt(i)) >>> 0, 16777619) >>> 0;
  const widths = Array.from({ length: bars }, (_, idx) => {
    const v = (((h >>> (idx % 24)) ^ ((idx * 31) >>> 0)) & 3);
    return v === 0 ? 1 : v === 1 ? 2 : v === 2 ? 3 : 1;
  });
  const totalU = widths.reduce((a, b) => a + b, 0) + widths.length;
  let x = 0;
  const rects = widths.map((w) => {
    const r = `<rect x="${x}" y="0" width="${w}" height="32" fill="#111113"/>`;
    x += w + 1;
    return r;
  }).join('');
  return `<svg viewBox="0 0 ${totalU} 32" preserveAspectRatio="none" class="recap-stub-barcode" aria-hidden="true">${rects}</svg>`;
}

function buildPolar24hClockSvg(tod, peakHour) {
  const sum = Math.max(1, tod.reduce((a, b) => a + b, 0));
  const fracs = tod.map((s) => Math.max(0.12, Math.min(1, s / sum)));
  const cx = 100, cy = 100, outerR = 82;
  const ticks = Array.from({ length: 24 }, (_, h) => {
    const ang = (h / 24) * Math.PI * 2 - Math.PI / 2;
    const major = h % 6 === 0;
    const r0 = outerR * (major ? 0.84 : 0.91);
    return `<line x1="${(cx + Math.cos(ang) * r0).toFixed(1)}" y1="${(cy + Math.sin(ang) * r0).toFixed(1)}" x2="${(cx + Math.cos(ang) * outerR).toFixed(1)}" y2="${(cy + Math.sin(ang) * outerR).toFixed(1)}" stroke="rgba(244,239,230,${major ? 0.72 : 0.25})" stroke-width="${major ? 2 : 1}"/>`;
  }).join('');

  const arcPath = (startDeg, sweepDeg, radius) => {
    const a0 = ((startDeg - 90) * Math.PI) / 180;
    const a1 = ((startDeg + sweepDeg - 90) * Math.PI) / 180;
    const x0 = cx + Math.cos(a0) * radius, y0 = cy + Math.sin(a0) * radius;
    const x1 = cx + Math.cos(a1) * radius, y1 = cy + Math.sin(a1) * radius;
    return `M ${x0.toFixed(1)} ${y0.toFixed(1)} A ${radius.toFixed(1)} ${radius.toFixed(1)} 0 ${sweepDeg > 180 ? 1 : 0} 1 ${x1.toFixed(1)} ${y1.toFixed(1)}`;
  };
  const arcDefs = [
    [75, 90, '#E8DFD1'],
    [180, 82, '#C9A67D'],
    [270, 62, '#E0734A'],
    [338, 92, '#8B847E'],
  ];
  const arcs = arcDefs.map(([st, sw, col], idx) => {
    const r = outerR * (0.36 + fracs[idx] * 0.44);
    return `<path d="${arcPath(st, sw, r)}" fill="none" stroke="${col}" stroke-width="8.5" stroke-opacity="0.88"/>`;
  }).join('');

  const pk = Number.isFinite(Number(peakHour)) ? Number(peakHour) : 22;
  const pAng = (pk / 24) * Math.PI * 2 - Math.PI / 2;
  const nx = cx + Math.cos(pAng) * outerR * 0.94;
  const ny = cy + Math.sin(pAng) * outerR * 0.94;
  return `
    <svg viewBox="0 0 200 200" class="recap-polar-svg" aria-hidden="true">
      <circle cx="${cx}" cy="${cy}" r="${outerR}" fill="none" stroke="rgba(244,239,230,0.18)" stroke-width="1.2"/>
      <circle cx="${cx}" cy="${cy}" r="${(outerR * 0.62).toFixed(1)}" fill="none" stroke="rgba(244,239,230,0.1)" stroke-width="1"/>
      ${ticks}
      ${arcs}
      <line x1="${cx}" y1="${cy}" x2="${nx.toFixed(1)}" y2="${ny.toFixed(1)}" stroke="#D9381E" stroke-width="3" stroke-linecap="round"/>
      <circle cx="${cx}" cy="${cy}" r="5.5" fill="#D9381E"/>
      <circle cx="${cx}" cy="${cy}" r="2.2" fill="#161210"/>
    </svg>
  `;
}

export function renderEditorialRecapBookModal({ ui, library, recap, lang = 'VI' }) {
  const t = (vi, en) => trOf(lang, vi, en);
  const page = Math.max(0, Math.min(5, Number(ui.recapStoryPage || 0)));
  const flipCls = ui.recapFlipDir === 'next' ? 'flip-next' : ui.recapFlipDir === 'prev' ? 'flip-prev' : '';
  const userName = library?.profile?.name || 'Tecymisut Listener';
  const yr = String(recap.editionYear || 2026);
  const top1 = recap.top?.[0] || null;
  const topArtist = recap.topArtists?.[0] || null;
  const bkSec = recap.breakdownSeconds || [];
  const bkLbl = recap.breakdownLabels || [];
  const bkMax = Math.max(1, ...bkSec);
  const peakIdx = bkSec.length ? bkSec.indexOf(Math.max(...bkSec)) : 0;
  const vuIdx = (ui.recapVuIdx != null && ui.recapVuIdx >= 0 && ui.recapVuIdx < bkSec.length) ? ui.recapVuIdx : peakIdx;
  const tod = recap.timeOfDaySeconds || [0, 0, 0, 0];
  const todSum = Math.max(1, tod.reduce((a, b) => a + b, 0));
  const todMeta = [
    { lbl: t('Sáng', 'Morning'), pct: Math.round((tod[0] / todSum) * 100) },
    { lbl: t('Chiều', 'Afternoon'), pct: Math.round((tod[1] / todSum) * 100) },
    { lbl: t('Tối', 'Evening'), pct: Math.round((tod[2] / todSum) * 100) },
    { lbl: t('Đêm', 'Night'), pct: Math.round((tod[3] / todSum) * 100) },
  ];
  const spinning = ui.recapVinylSpin !== false;

  const pageThemes = ['theme-ink has-obi', 'theme-paper', 'theme-charcoal', 'theme-pine', 'theme-espresso', 'theme-paper'];
  const pageLabels = [
    t('01 · Bìa Đĩa Obi', '01 · LP Obi Cover'),
    t('02 · Studio VU', '02 · Studio VU'),
    t('03 · Mâm Đĩa #1', '03 · Turntable #1'),
    t('04 · Festival #1', '04 · Festival #1'),
    t('05 · Đồng Hồ 24H', '05 · 24H Dial'),
    t('06 · Cuống Vé 2026', '06 · Stub 2026'),
  ];

  let bodyHtml = '';
  let decoHtml = '';
  if (page === 0) {
    decoHtml = `
      <div class="recap-obi-strip" aria-hidden="true">
        <span class="recap-obi-seal">${esc(yr.slice(-2))}</span>
        <span class="recap-obi-vert">STEREO · 33⅓ RPM · LP-${esc(yr)}</span>
        <span class="recap-obi-foot">HI-FI</span>
      </div>
      <div class="recap-bleed-num" aria-hidden="true">${esc(yr.slice(-2))}</div>
    `;
    const waveBars = bkSec.length ? bkSec : new Array(12).fill(1);
    bodyHtml = `
      <div class="recap-pg-kicker"><span style="color:#D9381E">PRESSING NO. 001 / ${esc(yr)}</span></div>
      <div class="recap-pg-cover-year">${esc(yr)}</div>
      <div class="recap-pg-cover-lead">${t('Bản ép đĩa riêng của', 'Private vinyl pressing for')} <strong>${esc(userName.toUpperCase())}</strong></div>
      <div class="recap-wave-ribbon">
        ${waveBars.map((sec, idx) => `<span class="${idx === peakIdx && sec > 0 ? 'pk' : ''}" style="height:${Math.max(16, Math.round((sec / bkMax) * 100))}%"></span>`).join('')}
      </div>
      <div class="recap-pg-hairline"></div>
      <div class="recap-pg-cover-time">${fmtTotalLang(recap.totalSec || 0, lang)}</div>
      <div class="recap-pg-metrics3" style="margin-top:12px">
        <div><div class="m-lbl">${t('LƯỢT PHÁT', 'PLAYS')}</div><div class="m-val">${recap.totalPlays || 0}</div></div>
        <div><div class="m-lbl">${t('NGÀY NGHE', 'DAYS')}</div><div class="m-val">${recap.activeDays || 0}</div></div>
        <div><div class="m-lbl">${t('CHUỖI DÀI', 'STREAK')}</div><div class="m-val">${recap.longestStreakDays || 0}d</div></div>
      </div>
    `;
  } else if (page === 1) {
    const selSec = bkSec[vuIdx] || 0;
    const selLbl = bkLbl[vuIdx] || '—';
    const selPct = Math.round((selSec / bkMax) * 100);
    bodyHtml = `
      <div class="recap-pg-kicker paper"><span style="color:#D9381E">CHAPTER 02 · STUDIO VU METER</span><span>${esc(yr)}</span></div>
      <h3 class="recap-pg-title paper">${vuIdx === peakIdx ? `${esc(selLbl)} ${t('là đỉnh cao của bạn.', 'was your peak.')}` : `${t('Nhịp nghe tại', 'Listening at')} ${esc(selLbl)}.`}</h3>
      <div class="recap-vu-readout">
        <div>
          <div class="vu-lbl">${t('CON TRỎ ĐANG ĐỌC', 'NEEDLE READOUT')} · ${esc(selLbl)}</div>
          <div class="vu-val">${fmtTotalLang(selSec, lang)}</div>
        </div>
        <div style="text-align:right">
          <div class="vu-peak">${vuIdx === peakIdx ? 'PEAK 100%' : `${selPct}% SO ĐỈNH`}</div>
          <div class="vu-lbl">${t('GIỜ VÀNG', 'GOLDEN HOUR')} ${String(recap.peakHour || 0).padStart(2, '0')}:00</div>
        </div>
      </div>
      <div class="recap-vu-hint">${t('Bấm từng cột để di chuyển kim Đỏ Son', 'Click any column to move the Vermilion needle')}</div>
      <div class="recap-vu-stage">
        <div class="recap-vu-grid" aria-hidden="true"><span></span><span></span><span></span><span></span></div>
        <div class="recap-pg-bars-stage vu">
          ${bkSec.map((sec, idx) => {
            const pct = Math.max(6, Math.round((sec / bkMax) * 100));
            const isSel = idx === vuIdx;
            const isPk = idx === peakIdx && sec > 0;
            return `<div class="recap-pg-bar-col ${isSel ? 'selected' : ''}" data-recap-vu="${idx}">
              <div class="recap-pg-bar-track">
                ${isSel ? '<i class="recap-vu-needle"></i>' : ''}
                <div class="recap-pg-bar-fill ${isSel ? 'peak' : isPk ? 'ink' : ''}" style="height:${pct}%"></div>
              </div>
              <span>${esc(bkLbl[idx] || '')}</span>
            </div>`;
          }).join('')}
        </div>
      </div>
    `;
  } else if (page === 2) {
    const pool = (recap.top || []).slice(0, 5);
    let quizOpts = [];
    if (pool.length >= 2) {
      const picked = [pool[0], ...pool.slice(1, 3)];
      const seedStr = `${yr}-${recap.totalSec || 0}`;
      let h = 2166136261 >>> 0;
      for (let i = 0; i < seedStr.length; i++) h = Math.imul((h ^ seedStr.charCodeAt(i)) >>> 0, 16777619) >>> 0;
      const shift = h % picked.length;
      quizOpts = picked.map((_, i) => picked[(i + shift) % picked.length]);
    }
    const quizRevealed = quizOpts.length < 2 || ui.recapQuizTrackPick != null;
    const quizCorrect = Boolean(top1 && ui.recapQuizTrackPick === top1.trackId);
    if (!quizRevealed) {
      const letters = ['A', 'B', 'C'];
      bodyHtml = `
        <div class="recap-pg-kicker"><span style="color:#D9381E">${t('CÂU HỎI #01 · TRƯỚC KHI LẬT ĐĨA', 'QUIZ #01 · GUESS YOUR #1')}</span><span>${esc(yr)}</span></div>
        <h3 class="recap-pg-title" style="margin-top:12px">${t(`Trong ${yr}, bài hát nào bạn nghe lâu nhất?`, `In ${yr}, which track did you listen to most?`)}</h3>
        <div class="recap-pg-sub">${t('Chọn 1 đáp án để kéo đĩa than #01 ra khỏi bìa.', 'Pick one answer to slide out vinyl #01.')}</div>
        <div class="recap-quiz-list">
          ${quizOpts.map((opt, idx) => `
            <button class="recap-quiz-opt" data-recap-quiz-track="${esc(opt.trackId)}">
              <span class="q-ltr">${letters[idx] || 'A'}</span>
              <span class="grow" style="min-width:0;text-align:left">
                <strong class="trunc" style="display:block">${esc(opt.title)}</strong>
                <span class="trunc" style="display:block;font-size:11px;color:#8E8E93">${esc(opt.artist)}</span>
              </span>
            </button>`).join('')}
        </div>
        <button class="recap-quiz-skip" id="recap-quiz-track-skip">${t('Bỏ qua câu hỏi · Mở đáp án ngay →', 'Skip quiz · Reveal now →')}</button>
      `;
    } else {
      const headerTxt = ui.recapQuizTrackPick == null || ui.recapQuizTrackPick === '__skip__'
        ? 'CHAPTER 03 · SIDE A #01'
        : quizCorrect
          ? t('CHÍNH XÁC · CHUẨN GU 100%', 'EXACTLY RIGHT · 100% YOUR VIBE')
          : t('SUÝT TRÚNG · ĐÁP ÁN LÀ #01', 'SO CLOSE · THE #01 TRACK IS');
      bodyHtml = `
      <div class="recap-pg-kicker"><span style="color:#D9381E">${esc(headerTxt)}</span><span style="color:${spinning ? '#D9381E' : '#8E8E93'}">${spinning ? '33⅓ RPM ●' : 'PAUSED'}</span></div>
      <div class="recap-pg-sub" style="margin-top:4px">${t('Bấm vào mâm đĩa để hạ / nhấc kim phát', 'Click turntable to drop / lift tonearm')}</div>
      ${top1 ? `
        <div class="recap-turntable-stage ${spinning ? 'spinning' : 'paused'}" id="recap-turntable-stage" title="${t('Bấm để quay / dừng đĩa', 'Toggle vinyl spin')}">
          <div class="recap-vinyl-disc-33">
            <div class="recap-vinyl-sheen"></div>
            <div class="recap-vinyl-label-33"><span></span></div>
          </div>
          <div class="recap-tonearm" aria-hidden="true">
            <span class="arm-pivot"></span>
            <span class="arm-rod"><span class="arm-head"></span></span>
          </div>
          <div class="recap-vinyl-sleeve">
            ${top1.thumbUrl ? `<img src="${esc(top1.thumbUrl)}" alt="">` : `<div class="recap-vinyl-fallback">#01</div>`}
            <span class="sleeve-stamp">NO. 01</span>
          </div>
        </div>
        <div class="recap-pg-track-title">${esc(top1.title)}</div>
        <div class="recap-pg-track-artist">${esc(top1.artist)}</div>
        <div class="recap-pg-hairline"></div>
        <div class="recap-pg-row-between">
          <span><strong>${fmtTotalLang(top1.totalSec || 0, lang)}</strong> · ${top1.playCount || 0} ${t('lượt', 'plays')}</span>
          <button class="recap-pg-action-btn" id="recap-book-play-top">▶ ${t('Phát bài #1', 'Play #1')}</button>
        </div>` : `<div class="recap-pg-sub">${t('Chưa có bài hát #1 trong giai đoạn này.', 'No #1 track yet in this period.')}</div>`}
      `;
    }
  } else if (page === 3) {
    const ghost = (topArtist?.name || 'TECYMISUT').toUpperCase();
    decoHtml = `<div class="recap-fest-ghost" aria-hidden="true"><div>${esc(ghost)}</div><div>${esc(ghost)}</div></div>`;
    const tiers = ['HEADLINER', 'CO-HEADLINER', 'SPECIAL GUEST', 'SUPPORT', 'OPENER'];
    const st = ui.recapArtistStanding;
    bodyHtml = `
      <div class="recap-pg-kicker"><span style="color:#E0734A">CHAPTER 04 · FESTIVAL BILLING</span>${topArtist ? `<span class="recap-share-badge">${topArtist.sharePct || 0}% SHARE</span>` : ''}</div>
      ${topArtist ? `
        <div class="recap-pg-artist-head">
          <div class="recap-fest-frame">${topArtist.thumbUrl ? `<img src="${esc(topArtist.thumbUrl)}" alt="">` : esc(topArtist.name.slice(0, 1).toUpperCase())}</div>
          <div style="min-width:0">
            <div class="recap-fest-stage">MAIN STAGE · ${esc(yr)}</div>
            <h3 class="recap-pg-title" style="margin:2px 0 4px;font-size:24px">${esc(topArtist.name.toUpperCase())}</h3>
            <div class="recap-pg-sub">${fmtTotalLang(topArtist.totalSec || 0, lang)} · ${topArtist.playCount || 0} ${t('lượt', 'plays')}</div>
          </div>
        </div>
        <div class="recap-standing-box">
          <span class="st-rank">${st ? `#${st.rank}` : '...'}</span>
          <div class="grow" style="min-width:0">
            <div class="st-badge">${esc(st ? st.badge : t('ĐANG TRA CỨU THỨ HẠNG CỘNG ĐỒNG...', 'CHECKING COMMUNITY RANK...'))}</div>
            <div class="st-sub">${st && st.totalListeners > 1 ? t(`Trong số ${st.totalListeners} thành viên Tecymisut nghe ${topArtist.name}`, `Among ${st.totalListeners} Tecymisut listeners of ${topArtist.name}`) : t(`Thứ hạng người nghe ${topArtist.name} trên hệ thống Tecymisut`, `Your listener rank for ${topArtist.name} on Tecymisut`)}</div>
          </div>
        </div>
        <div class="recap-pg-hairline" style="margin:12px 0"></div>
        <div class="recap-pg-roster">
          ${(recap.topArtists || []).slice(0, 4).map((a, i) => `
            <div class="recap-pg-roster-row">
              <div class="grow" style="min-width:0">
                <div class="fest-tier ${i === 0 ? 'top' : ''}">${tiers[i] || 'GUEST'}</div>
                <div class="trunc" style="font-size:${i === 0 ? 15 : 13.5}px">${esc(a.name)}</div>
              </div>
              <span class="recap-ed-dur">${fmtTotalLang(a.totalSec || 0, lang)}</span>
            </div>`).join('')}
        </div>` : `<div class="recap-pg-sub">${t('Chưa có nghệ sĩ #1', 'No Top Artist yet')}</div>`}
    `;
  } else if (page === 4) {
    const pkH = Number(recap.peakHour ?? 22);
    const trueBucket = pkH >= 5 && pkH <= 11 ? 0 : pkH >= 12 && pkH <= 17 ? 1 : pkH >= 18 && pkH <= 21 ? 2 : 3;
    if (ui.recapQuizHourPick == null) {
      const hourOpts = [
        t('Sáng sớm (05h–11h)', 'Morning (05h–11h)'),
        t('Buổi chiều (12h–17h)', 'Afternoon (12h–17h)'),
        t('Chập tối (18h–21h)', 'Evening (18h–21h)'),
        t('Đêm khuya (22h–04h)', 'Late Night (22h–04h)'),
      ];
      bodyHtml = `
        <div class="recap-pg-kicker"><span style="color:#E0734A">${t('CÂU HỎI #02 · NHỊP SINH HỌC', 'QUIZ #02 · GOLDEN HOUR')}</span><span>${esc(yr)}</span></div>
        <h3 class="recap-pg-title" style="margin-top:12px">${t('Khung giờ nào bạn bật nhạc nhiều nhất?', 'When did you listen most?')}</h3>
        <div class="recap-pg-sub">${t('Chọn 1 khung giờ để xoay kim Đỏ Son tới Giờ Vàng thật của bạn.', 'Pick a slot to spin the Vermilion needle to your true golden hour.')}</div>
        <div class="recap-quiz-list">
          ${hourOpts.map((lbl, idx) => `
            <button class="recap-quiz-opt dark-esp" data-recap-quiz-hour="${idx}">
              <span class="grow" style="text-align:left;font-weight:700">${esc(lbl)}</span>
              <span class="q-ltr" style="border-color:#E0734A;color:#E0734A">0${idx + 1}</span>
            </button>`).join('')}
        </div>
        <button class="recap-quiz-skip" id="recap-quiz-hour-skip">${t('Mở thẳng Đồng Hồ 24H →', 'Skip to 24H Dial →')}</button>
      `;
    } else {
      const tag = ui.recapQuizHourPick === trueBucket
        ? `${t('CHÍNH XÁC · GIỜ VÀNG', 'SPOT ON · GOLDEN HOUR')} ${String(pkH).padStart(2, '0')}:00`
        : ui.recapQuizHourPick === -1
          ? `SIDE B · CASSETTE C-90 · ${String(pkH).padStart(2, '0')}:00`
          : `${t('THỰC TẾ LÀ', 'ACTUALLY')} ${String(pkH).padStart(2, '0')}:00 · C-90`;
      bodyHtml = `
      <div class="recap-cassette-box">
        <div class="recap-pg-kicker"><span style="color:#E0734A">${esc(tag)}</span><span class="recap-reels"><i></i><i></i></span></div>
        <h3 class="recap-pg-persona-title" style="font-size:28px;margin:6px 0">${esc(recap.personaTitle || 'Kẻ Lang Thang Giai Điệu')}</h3>
        <p class="recap-pg-persona-desc" style="font-size:12.5px">${esc(recap.personaDesc || '')}</p>
      </div>
      <div class="recap-polar-wrap">
        <span class="p-lbl p-top">00H</span>
        <span class="p-lbl p-bot">12H</span>
        <span class="p-lbl p-left">18H</span>
        <span class="p-lbl p-right">06H</span>
        ${buildPolar24hClockSvg(tod, recap.peakHour)}
      </div>
      <div class="recap-tod-grid4">
        ${todMeta.map((seg) => `<div><strong>${seg.pct}%</strong><span>${esc(seg.lbl)}</span></div>`).join('')}
      </div>
      `;
    }
  } else {
    const seed = `${yr}-${recap.totalSec || 0}-${recap.totalPlays || 0}-${userName}`;
    const st = ui.recapArtistStanding;
    const rankLine = st?.badge ? `${st.badge} · ${st.artistName}` : '';
    const tid = recap.period === 'year' ? `YEAR_${recap.targetYear || yr}` : recap.period === 'all' ? 'ALL' : `MONTH_${new Date().getFullYear()}_${new Date().getMonth() + 1}`;
    const isSaved = (library?.savedRecapTickets || []).some((x) => x.id === tid);
    bodyHtml = `
      <div class="recap-ticket-frame">
        <span class="recap-rubber-stamp">VERIFIED · ${esc(yr)}</span>
        <div class="recap-pg-kicker paper"><span>ADMIT ONE · ARCHIVE STUB</span><span>NO. ${esc(yr)}-TM</span></div>
        <div class="recap-ticket-name">${esc(userName)}</div>
        <div class="recap-pg-sub paper">${esc(recap.periodLabel || `Năm ${yr}`)} · ${fmtTotalLang(recap.totalSec || 0, lang)}</div>
        <div class="recap-pg-hairline paper" style="margin:9px 0"></div>
        <div class="recap-ticket-list">
          ${(recap.top || []).slice(0, 3).map((tr, i) => `
            <div class="recap-ticket-row">
              <span>0${i + 1}</span>
              <span class="grow trunc"><strong>${esc(tr.title)}</strong> — ${esc(tr.artist)}</span>
              <span>${fmtTotalLang(tr.totalSec || 0, lang)}</span>
            </div>`).join('')}
        </div>
        <div class="recap-stub-perf" aria-hidden="true"></div>
        <div class="recap-ticket-meta">
          <span>${t('Nghệ sĩ #1', 'Top Artist')}: <strong>${esc(topArtist?.name || '—')}</strong></span>
          <span>${t('Gu nhạc', 'Persona')}: <strong style="color:#D9381E">${esc(recap.personaTitle || '—')}</strong></span>
          ${rankLine ? `<span class="trunc" style="font-family:monospace;font-size:10px;font-weight:900;color:#111113">${esc(rankLine)}</span>` : ''}
        </div>
        ${buildDeterministicBarcodeSvg(seed)}
        <div class="recap-stub-code">TM-${esc(yr)}-${String(recap.totalPlays || 0).padStart(4, '0')}-${String(recap.activeDays || 0).padStart(3, '0')}</div>
        <div class="recap-book-actions2">
          <button class="recap-ticket-save ${isSaved ? 'saved' : ''}" id="recap-book-save-ticket">${isSaved ? t('✓ Đã lưu Hộp Vé', '✓ Saved in Vault') : t('★ Lưu vào Hộp Vé', '★ Save to Vault')}</button>
          <button class="recap-ticket-download" id="recap-book-share-png">↓ ${t('Xuất PNG', 'PNG')}</button>
        </div>
      </div>
    `;
  }

  return `
    <div class="recap-book-backdrop" id="recap-book-backdrop">
      <div class="recap-book-shell">
        <div class="recap-book-topbar">
          <div class="recap-book-chapter">${esc(pageLabels[page])}</div>
          <div class="recap-book-dots">
            ${[0, 1, 2, 3, 4, 5].map((idx) => `<button class="recap-book-dot ${idx === page ? 'active' : ''}" data-recap-dot="${idx}" aria-label="Page ${idx + 1}"></button>`).join('')}
          </div>
          <button class="recap-book-close" id="recap-book-close" aria-label="Close">✕</button>
        </div>

        <div class="recap-book-stage" id="recap-book-stage">
          <div class="recap-book-page ${pageThemes[page]} ${flipCls}" data-page="${page}">
            <div class="recap-book-spine" aria-hidden="true"></div>
            ${page < 5 ? '<div class="recap-page-edges" aria-hidden="true"></div>' : ''}
            ${decoHtml}
            <div class="recap-book-content">
              ${bodyHtml}
            </div>
          </div>
        </div>

        <div class="recap-book-nav">
          <button class="recap-book-nav-btn" id="recap-flip-prev" ${page <= 0 ? 'disabled' : ''}>‹ ${t('Trang trước', 'Prev')}</button>
          <span class="recap-book-counter">${page + 1} / 6</span>
          <button class="recap-book-nav-btn primary" id="recap-flip-next" ${page >= 5 ? 'disabled' : ''}>${t('Lật trang', 'Flip')} ›</button>
        </div>
      </div>
    </div>
  `;
}

// ---- 16. Saved Recap Ticket Full-Screen Viewer Modal ----
export function renderSavedRecapTicketModal({ ticket, lang = 'VI' }) {
  if (!ticket) return '';
  const t = (vi, en) => trOf(lang, vi, en);
  const yr = String(ticket.editionYear || '2026');
  const seed = `${yr}-${ticket.totalSeconds || 0}-${ticket.totalPlays || 0}-${ticket.userName || ''}`;
  return `
    <div class="recap-book-backdrop" id="saved-ticket-backdrop">
      <div class="recap-saved-modal">
        <div class="recap-ticket-frame" style="height:auto">
          <span class="recap-rubber-stamp">VERIFIED · ${esc(yr)}</span>
          <div class="recap-pg-kicker paper"><span>SAVED TICKET · ARCHIVE STUB</span><span>NO. ${esc(yr)}-TM</span></div>
          <div class="recap-ticket-name">${esc(ticket.userName || 'Tecymisut')}</div>
          <div class="recap-pg-sub paper">${esc(ticket.periodLabel || `Năm ${yr}`)} · ${fmtTotalLang(ticket.totalSeconds || 0, lang)}</div>
          <div class="recap-pg-hairline paper" style="margin:10px 0"></div>
          <div class="recap-ticket-list">
            ${(ticket.topTracks || []).slice(0, 4).map((title, i) => `
              <div class="recap-ticket-row"><span>0${i + 1}</span><strong class="grow trunc">${esc(title)}</strong></div>`).join('')}
          </div>
          <div class="recap-stub-perf" aria-hidden="true"></div>
          <div class="recap-ticket-meta">
            <span>${t('Nghệ sĩ #1', 'Top Artist')}: <strong>${esc(ticket.topArtists?.[0] || '—')}</strong></span>
            <span>${t('Gu nhạc', 'Persona')}: <strong style="color:#D9381E">${esc(ticket.personaTitle || '—')}</strong></span>
            ${ticket.artistRankLabel ? `<span style="font-family:monospace;font-size:10.5px;font-weight:900;color:#111113">${esc(ticket.artistRankLabel)}</span>` : ''}
          </div>
          ${buildDeterministicBarcodeSvg(seed)}
          <div class="recap-stub-code">TM-${esc(yr)}-${String(ticket.totalPlays || 0).padStart(4, '0')}-${String(ticket.activeDays || 0).padStart(3, '0')}</div>
        </div>
        <div class="recap-book-actions2" style="margin-top:12px">
          <button class="recap-ticket-save saved" id="saved-ticket-close">${t('Đóng', 'Close')}</button>
          <button class="recap-ticket-download" id="saved-ticket-export-png">↓ ${t('Xuất PNG', 'Export PNG')}</button>
        </div>
      </div>
    </div>
  `;
}
