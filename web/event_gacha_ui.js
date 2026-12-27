// Tecymisut Web & Desktop — Christmas 2026 Event Hub (Snowball Catch Mini-Game + Quests + LIMIT Shop) & Name Font/Effect Gacha UI
import {
  RARITY_META, FRAME_BY_ID, NAME_EFFECT_BY_ID, NAME_FONT_BY_ID, TITLE_BY_ID,
} from './cosmetics.js';
import {
  SEASON_EVENT_META, PROFILE_BANNERS, BANNER_BY_ID, XMAS_2026_SHOP_ITEMS,
  resolveXmasShopItemMeta, isXmasShopItemOwned, evaluateXmasQuests,
  NAME_GACHA_CONFIG, getNameGachaPool,
} from './event_gacha.js';
import { renderFramedAvatar, renderStyledName, renderTitleBadge, trOf } from './cosmetics_ui.js';
import { tecyIcon } from './icons.js';

const esc = (s) => String(s || '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

export function renderLimitTag(text = 'LIMIT') {
  return `<span class="limit-pill">${esc(text)}</span>`;
}

export function renderChristmasEventTab({ library, ui }) {
  const p = library.profile;
  const lang = p.language || 'VI';
  const t = (vi, en) => trOf(lang, vi, en);
  const eco = p.economy || {};
  const snowballs = Number(eco.snowballs || 0);
  const tickets = Number(eco.eventTickets ?? 2);
  const gachaTickets = Number(eco.gachaTickets ?? 1);
  const quests = evaluateXmasQuests(library, lang);
  const claimable = quests.filter((q) => q.canClaim).length;
  const sub = ui.xmasTab || 'game';
  const lastRun = ui.xmasLastRun || null;

  let bodyHtml = '';
  if (sub === 'game') {
    bodyHtml = `
      <div class="xmas-game-shell">
        <div class="xmas-game-hud">
          <div class="xmas-hud-stat"><span>${t('Thời gian', 'Time')}</span><strong id="xmas-g-time">20s</strong></div>
          <div class="xmas-hud-stat"><span>${t('Bóng tuyết ván này', 'Snowballs')}</span><strong id="xmas-g-score" style="color:#7dd3fc">0 ❄</strong></div>
          <div class="xmas-hud-stat"><span>Combo</span><strong id="xmas-g-combo" style="color:#fde047">x1</strong></div>
          <div class="xmas-hud-stat"><span>${t('Kỷ lục', 'Best')}</span><strong>${Number(eco.eventBestScore || 0)} ❄</strong></div>
        </div>
        <div class="xmas-canvas-wrap">
          <canvas id="xmas-game-canvas" class="xmas-game-canvas" width="760" height="360"></canvas>
          <div class="xmas-game-overlay" id="xmas-game-overlay">
            <div class="xmas-overlay-card">
              <div class="row" style="justify-content:center;gap:8px;margin-bottom:6px">
                ${renderLimitTag(SEASON_EVENT_META.limitTag)}
                <span class="badge" style="color:#7dd3fc">20s Arcade</span>
              </div>
              <div style="font-size:20px;font-weight:900;margin-bottom:6px">${t('Hứng Bóng Tuyết Đêm Noel', 'Christmas Snowball Catch')}</div>
              <div class="track-sub" style="line-height:1.5;margin-bottom:14px">
                ${t(
                  'Bấm vào <b>Bóng Tuyết (+1❄)</b>, <b>Quà Vàng (+3❄)</b> và <b>Sao Băng (+6❄)</b>. Tránh <b>Than Đen (-3❄)</b> để giữ chuỗi Combo ×2 (~25–55❄/ván)!',
                  'Tap falling <b>Snowballs (+1❄)</b>, <b>Gold Gifts (+3❄)</b> & <b>Stars (+6❄)</b>. Avoid <b>Frozen Coal (-3❄)</b> to keep ×2 Combo!'
                )}
              </div>
              ${lastRun ? `
                <div class="xmas-last-run">
                  ${t(`Ván vừa rồi: +${lastRun.earned} ❄ Bóng tuyết (Combo tối đa x${lastRun.maxCombo})`, `Last run: +${lastRun.earned} ❄ Snowballs (Max x${lastRun.maxCombo})`)}
                </div>` : ''}
              <div class="row" style="justify-content:center;gap:10px;margin-top:12px">
                <button class="pill-btn primary" id="xmas-start-game" ${tickets < 1 ? 'disabled' : ''}>
                  ${tickets >= 1
                    ? `${tecyIcon('snowflake', 16)} ${t('Chơi ngay (-1 Vé sự kiện)', 'Play Now (-1 Ticket)')}`
                    : t('Hết Vé · Làm nhiệm vụ nhận thêm →', 'Out of Tickets · Do Quests →')}
                </button>
                ${tickets < 1 ? `<button class="pill-btn" data-xmastab="quests">${t('Nhận Vé ngay', 'Get Tickets')}</button>` : ''}
              </div>
            </div>
          </div>
        </div>
      </div>`;
  } else if (sub === 'quests') {
    bodyHtml = `
      <div class="track-grid">
        ${quests.map((q) => {
          const pct = Math.min(100, Math.round((q.current / Math.max(1, q.target)) * 100));
          return `
            <div class="card" style="padding:14px;border-color:${q.canClaim ? 'rgba(56,189,248,0.65)' : 'var(--border)'}">
              <div class="row between" style="gap:10px">
                <div class="row" style="gap:10px;min-width:0">
                  <span style="color:#7dd3fc;display:inline-flex">${tecyIcon(q.icon, 22)}</span>
                  <div style="min-width:0">
                    <div style="font-weight:800;font-size:14px">${esc(q.title)}</div>
                    <div class="track-sub" style="font-size:11.5px">${esc(q.subtitle)}</div>
                  </div>
                </div>
                ${q.canClaim
                  ? `<button class="pill-btn primary sm" data-claim-xquest="${esc(q.claimKey)}:${q.ticketReward}">+${q.ticketReward} ${t('Vé SK', 'Tickets')}</button>`
                  : q.claimed
                    ? `<span class="badge" style="color:var(--accent)">✓ ${t('Đã nhận', 'Claimed')}</span>`
                    : `<span class="badge">${q.current}/${q.target} · +${q.ticketReward} ${t('Vé', 'Tix')}</span>`}
              </div>
              <div class="quest-bar"><div style="width:${pct}%;background:linear-gradient(90deg,#38bdf8,#a855f7)"></div></div>
            </div>`;
        }).join('')}
      </div>`;
  } else {
    bodyHtml = `
      <div class="shop-item-grid">
        ${XMAS_2026_SHOP_ITEMS.map((item) => {
          const meta = resolveXmasShopItemMeta(item, lang);
          const owned = isXmasShopItemOwned(item, eco);
          const rMeta = RARITY_META[meta.rarity] || RARITY_META.EPIC;
          let previewHtml = '';
          if (item.kind === 'frame') {
            previewHtml = `<div class="shop-stage">${renderFramedAvatar({ avatarUrl: p.avatarPath, name: p.name, frameId: item.targetId, size: 92 })}</div>`;
          } else if (item.kind === 'banner') {
            previewHtml = `
              <div class="banner-mini-stage">
                <canvas class="profile-banner-canvas" data-banner-id="${esc(item.targetId)}" data-banner-tint="#142E27"></canvas>
                <span class="banner-mini-lbl">${esc(meta.kindLabel)}</span>
              </div>`;
          } else if (item.kind === 'name') {
            previewHtml = `<div class="shop-stage" style="min-height:76px">${renderStyledName({ text: p.name, effectId: item.targetId, fontId: p.nameFont, sizePx: 20 })}</div>`;
          } else if (item.kind === 'font') {
            previewHtml = `<div class="shop-stage" style="min-height:76px">${renderStyledName({ text: p.name, effectId: p.nameEffect, fontId: item.targetId, sizePx: 22 })}</div>`;
          } else if (item.kind === 'title') {
            previewHtml = `<div class="shop-stage" style="min-height:76px">${renderTitleBadge(item.targetId, lang, false, true)}</div>`;
          } else {
            previewHtml = `<div class="shop-stage" style="min-height:76px;flex-direction:column;gap:4px"><span style="color:#facc15">${tecyIcon('sparkles', 30)}</span><span class="badge" style="color:#facc15">GACHA ×1</span></div>`;
          }
          return `
            <div class="shop-card ${owned ? 'equipped' : ''}" style="--ca:${meta.color}">
              <div class="row between" style="margin-bottom:6px;gap:4px">
                <span class="rarity-pill" style="--rc:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
                ${renderLimitTag(item.limitTag)}
              </div>
              ${previewHtml}
              <div class="row" style="gap:5px;margin-top:8px;align-items:center">
                <span class="trunc" style="font-weight:800;font-size:13.5px">${esc(meta.label)}</span>
              </div>
              <div class="track-sub" style="font-size:11px;min-height:28px;margin:2px 0 9px">${esc(meta.kindLabel)} · ${esc(meta.desc)}</div>
              ${owned
                ? `<button class="pill-btn sm primary" style="width:100%" data-xmas-equip="${esc(item.kind)}:${esc(item.targetId)}">✓ ${t('Trang bị ngay', 'Equip Now')}</button>`
                : `<button class="pill-btn sm ${snowballs >= item.snowballCost ? 'primary' : ''}" style="width:100%" data-xmas-redeem="${esc(item.id)}">❄ ${item.snowballCost} ${t('Bóng tuyết', 'Snowballs')}</button>`}
            </div>`;
        }).join('')}
      </div>`;
  }

  return `
    <div class="xmas-hero-banner">
      <canvas class="profile-banner-canvas" data-banner-id="BANNER_XMAS_2026_AURORA" data-banner-tint="#062233"></canvas>
      <div class="xmas-hero-content">
        <div class="row between wrap" style="gap:10px;margin-bottom:10px">
          <button class="pill-btn sm" id="xmas-back">← ${t('Hồ sơ', 'Profile')}</button>
          <div class="row wrap" style="gap:8px">
            <span class="xmas-currency-pill">❄ <strong>${snowballs.toLocaleString()}</strong> ${t('Bóng tuyết', 'Snowballs')}</span>
            <span class="xmas-currency-pill ticket">🎫 <strong>${tickets}</strong> ${t('Vé SK', 'Tickets')}</span>
            <span class="xmas-currency-pill gacha">🎟 <strong>${gachaTickets}</strong> ${t('Vé Gacha', 'Gacha')}</span>
          </div>
        </div>
        <div class="row wrap" style="gap:8px;align-items:center;margin-bottom:4px">
          ${renderLimitTag(SEASON_EVENT_META.limitTag)}
          <span class="badge" style="color:#bae6fd;border-color:rgba(186,230,253,0.45)">${t('Giới hạn Mùa Đông 2026', 'Winter 2026 Exclusive')}</span>
        </div>
        <h2 style="margin:2px 0 4px;font-size:23px;font-weight:900;letter-spacing:-0.3px">${t(SEASON_EVENT_META.titleVi, SEASON_EVENT_META.titleEn)}</h2>
        <div class="track-sub" style="color:rgba(240,249,255,0.82)">${t(SEASON_EVENT_META.subtitleVi, SEASON_EVENT_META.subtitleEn)}</div>
      </div>
    </div>

    <div class="studio-tabs" style="margin:14px 0">
      <button class="studio-tab ${sub === 'game' ? 'active' : ''}" data-xmastab="game">❄ ${t('Hứng Bóng Tuyết', 'Snowball Game')}</button>
      <button class="studio-tab ${sub === 'quests' ? 'active' : ''}" data-xmastab="quests">🎫 ${t('Nhiệm vụ Vé', 'Ticket Quests')}${claimable > 0 ? ` (+${claimable})` : ''}</button>
      <button class="studio-tab ${sub === 'shop' ? 'active' : ''}" data-xmastab="shop">🎁 ${t('Đổi Đồ LIMIT', 'LIMIT Exchange')} (${XMAS_2026_SHOP_ITEMS.length})</button>
    </div>

    ${bodyHtml}
  `;
}

export function renderNameGachaTab({ library, ui }) {
  const p = library.profile;
  const lang = p.language || 'VI';
  const t = (vi, en) => trOf(lang, vi, en);
  const eco = p.economy || {};
  const gems = Number(eco.gems || 0);
  const gachaTickets = Number(eco.gachaTickets ?? 1);
  const pityM = Number(eco.gachaNamePityMythic || 0);
  const pityL = Number(eco.gachaNamePityLegend || 0);
  const mode = ui.nameGachaMode || 'ALL';
  const pool = getNameGachaPool(mode);
  const lastResults = ui.nameGachaLastResults || [];
  const ownedFx = new Set(eco.ownedNameEffects || []);
  const ownedFonts = new Set(eco.ownedNameFonts || []);

  const groups = ['MYTHIC', 'LEGENDARY', 'EPIC', 'UNCOMMON']
    .map((r) => ({ rarity: r, items: pool.filter((x) => x.rarity === r) }))
    .filter((g) => g.items.length > 0);

  return `
    <div class="row between wrap" style="margin-bottom:14px;gap:10px">
      <div class="row">
        <button class="pill-btn sm" id="ngacha-back">← ${t('Hồ sơ', 'Profile')}</button>
        <div>
          <h2 class="page-title" style="margin:0">${tecyIcon('sparkles', 21)} ${t('Gacha Font & Hiệu Ứng Tên', 'Name Font & VFX Gacha')}</h2>
          <div class="track-sub" style="font-size:11.5px">${t('Phân cấp chuẩn hiếm · Giảm 50% tỷ lệ & số lượng Thần Thoại / Huyền Thoại / Sử Thi', 'Halved Mythic / Legendary / Epic pool & rates · Visuals match rarity')}</div>
        </div>
      </div>
      <div class="row" style="gap:8px">
        <span class="xmas-currency-pill gacha">🎟 <strong>${gachaTickets}</strong> ${t('Vé Gacha', 'Tickets')}</span>
        <div class="gem-pill">${tecyIcon('gem', 15)} <span>${gems.toLocaleString()}</span></div>
      </div>
    </div>

    <div class="ngacha-banner">
      <div class="row between wrap" style="gap:10px;margin-bottom:12px">
        <div class="row wrap" style="gap:6px">
          ${[['ALL', t('Tất cả (28)', 'All (28)')], ['FX', t('Hiệu ứng Tên (15)', 'Name VFX (15)')], ['FONT', t('Font Tên (13)', 'Name Fonts (13)')]].map(([k, l]) =>
            `<button class="pill-btn sm ${mode === k ? 'primary' : ''}" data-ngmode="${k}">${l}</button>`
          ).join('')}
        </div>
        <div class="row wrap" style="gap:8px;font-size:11.5px">
          <span class="badge" style="color:#ff4d6d;border-color:#ff4d6d55">Mythic 0.75% · ${pityM}/${NAME_GACHA_CONFIG.PITY_MYTHIC_MAX}</span>
          <span class="badge" style="color:#ffb300;border-color:#ffb30055">Legend 3.25% · ${pityL}/${NAME_GACHA_CONFIG.PITY_LEGENDARY_MAX}</span>
          <span class="badge" style="color:#c084fc;border-color:#c084fc55">Epic 13.5%</span>
          <span class="badge" style="color:#34d399;border-color:#34d39955">Uncommon 82.5%</span>
        </div>
      </div>

      <div class="ngacha-stage-preview">
        <div style="font-size:10.5px;font-weight:800;letter-spacing:1.1px;color:rgba(255,255,255,0.58);margin-bottom:6px">${t('MẪU HIỂN THỊ THẦN THOẠI', 'MYTHIC SHOWCASE PREVIEW')}</div>
        <div>${renderStyledName({ text: p.name, effectId: 'GACHA_FX_PRISM_NOVA', fontId: 'GACHA_FONT_SOVEREIGN', sizePx: 28 })}</div>
        <div style="margin-top:6px">${renderStyledName({ text: p.name, effectId: 'GACHA_FX_VOID_GLITCH', fontId: 'GACHA_FONT_MECHA_APEX', sizePx: 22 })}</div>
      </div>

      <div class="row wrap" style="justify-content:center;gap:10px;margin-top:14px">
        ${gachaTickets > 0 ? `<button class="pill-btn primary" id="ngacha-pull-ticket">🎟 ${t('Quay ×1 bằng Vé miễn phí', 'Pull ×1 (Free Ticket)')}</button>` : ''}
        <button class="pill-btn" id="ngacha-pull-1">${tecyIcon('gem', 14)} ${t(`Quay ×1 (${NAME_GACHA_CONFIG.SINGLE_COST} Gem)`, `Pull ×1 (${NAME_GACHA_CONFIG.SINGLE_COST} Gems)`)}</button>
        <button class="pill-btn primary" id="ngacha-pull-10">${tecyIcon('sparkles', 15)} ${t(`Quay ×10 (${NAME_GACHA_CONFIG.TEN_COST.toLocaleString()} Gem · Đảm bảo Sử Thi+)`, `Pull ×10 (${NAME_GACHA_CONFIG.TEN_COST.toLocaleString()} Gems · Epic+)`) }</button>
      </div>
    </div>

    ${lastResults.length ? `
      <div class="sec-title" style="margin-top:16px"><span>${t('Kết quả vừa quay', 'Latest Pull Results')}</span></div>
      <div class="shop-item-grid" style="margin-bottom:18px">
        ${lastResults.map((r) => {
          const rMeta = RARITY_META[r.rarity] || RARITY_META.UNCOMMON;
          const preview = r.kind === 'font'
            ? renderStyledName({ text: p.name, effectId: p.nameEffect, fontId: r.id, sizePx: 21 })
            : renderStyledName({ text: p.name, effectId: r.id, fontId: p.nameFont, sizePx: 20 });
          return `
            <div class="shop-card ngacha-result-card" style="--ca:${rMeta.color}">
              <div class="row between" style="margin-bottom:6px">
                <span class="rarity-pill" style="--rc:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
                ${r.isNew
                  ? `<span class="badge" style="color:#2ee6a6;border-color:#2ee6a666">NEW</span>`
                  : `<span class="badge" style="color:#ffd54f">+${r.refundGems} Gem</span>`}
              </div>
              <div class="shop-stage" style="min-height:58px">${preview}</div>
              <div class="trunc" style="font-weight:800;font-size:13px;margin:4px 0 8px">${esc(lang === 'EN' ? r.labelEn : r.label)}</div>
              <button class="pill-btn sm primary" style="width:100%" data-equip="${r.kind}:${r.id}">${t('Trang bị ngay', 'Equip Now')}</button>
            </div>`;
        }).join('')}
      </div>` : ''}

    ${groups.map((g) => {
      const rMeta = RARITY_META[g.rarity] || RARITY_META.UNCOMMON;
      return `
        <div class="sec-title" style="margin-top:14px">
          <span style="color:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label} (${g.items.length})</span>
        </div>
        <div class="shop-item-grid">
          ${g.items.map((x) => {
            const owned = x.kind === 'font' ? ownedFonts.has(x.id) : ownedFx.has(x.id);
            const active = x.kind === 'font' ? p.nameFont === x.id : p.nameEffect === x.id;
            const preview = x.kind === 'font'
              ? renderStyledName({ text: p.name, effectId: 'DEFAULT', fontId: x.id, sizePx: 21 })
              : renderStyledName({ text: p.name, effectId: x.id, fontId: 'DEFAULT', sizePx: 19 });
            return `
              <div class="shop-card ${active ? 'equipped' : ''} ${!owned ? 'locked' : ''}" style="--ca:${rMeta.color}">
                <div class="row between" style="margin-bottom:6px">
                  <span class="rarity-pill" style="--rc:${rMeta.color}">${x.kind === 'font' ? 'FONT' : 'VFX'}</span>
                  ${owned ? `<span class="badge" style="color:#2ee6a6">${active ? '✓' : t('Đã có', 'Owned')}</span>` : ''}
                </div>
                <div class="shop-stage" style="min-height:58px">${preview}</div>
                <div class="trunc" style="font-weight:800;font-size:13px;margin:4px 0 8px">${esc(lang === 'EN' ? x.labelEn : x.label)}</div>
                ${owned
                  ? `<button class="pill-btn sm ${active ? 'primary' : ''}" style="width:100%" data-equip="${x.kind}:${x.id}">${active ? t('Đang dùng', 'Equipped') : t('Áp dụng', 'Equip')}</button>`
                  : `<div class="track-sub" style="text-align:center;font-size:11px">${t('Mở qua Gacha', 'Gacha Drop')}</div>`}
              </div>`;
          }).join('')}
        </div>`;
    }).join('')}
  `;
}

// ---- Silky 60fps Interactive 20-second Christmas Snowball Catch Mini-Game (Zero shadowBlur, DPR-scaled, Dirty-checked HUD) ----
let activeGameStop = null;

export function stopSnowballMiniGame() {
  if (activeGameStop) { activeGameStop(); activeGameStop = null; }
}

export function startSnowballMiniGame({ canvas, onHud, onComplete }) {
  stopSnowballMiniGame();
  if (!canvas) return;
  const ctx = canvas.getContext('2d', { alpha: false });
  if (!ctx) return;

  const rect0 = canvas.getBoundingClientRect();
  const dpr = Math.min(window.devicePixelRatio || 1, 2);
  const W = Math.max(360, Math.round((rect0.width || 760)));
  const H = Math.max(240, Math.round((rect0.height || 360)));
  canvas.width = Math.round(W * dpr);
  canvas.height = Math.round(H * dpr);
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

  const bgGrad = ctx.createLinearGradient(0, 0, 0, H);
  bgGrad.addColorStop(0, '#071427');
  bgGrad.addColorStop(1, '#122944');

  const DURATION = 20;
  let score = 0;
  let streak = 0;
  let maxCombo = 1;
  let elapsed = 0;
  let spawnTimer = 0;
  let running = true;
  let lastTs = performance.now();
  let rafId = 0;
  let hudTime = -1, hudScore = -1, hudCombo = -1;

  const items = [];
  const bursts = [];
  const bgFlakes = Array.from({ length: 24 }, (_, i) => ({
    x: ((i * 71) % W), y: ((i * 43) % H), r: 1 + (i % 2) * 0.9, sp: 16 + (i % 4) * 9,
  }));

  function pushHud(force = false) {
    const tLeft = Math.max(0, Math.ceil(DURATION - elapsed));
    const mult = streak >= 10 ? 2 : 1;
    if (force || tLeft !== hudTime || score !== hudScore || mult !== hudCombo) {
      hudTime = tLeft; hudScore = score; hudCombo = mult;
      onHud?.({ timeLeft: tLeft, score, combo: mult });
    }
  }

  function spawnItem() {
    const r = Math.random();
    let kind = 'snow';
    let radius = 21;
    let speed = 115 + Math.random() * 55;
    let pts = 1;
    if (r < 0.11) { kind = 'star'; radius = 19; speed = 185 + Math.random() * 50; pts = 6; }
    else if (r < 0.30) { kind = 'gift'; radius = 22; speed = 135 + Math.random() * 45; pts = 3; }
    else if (r < 0.52) { kind = 'coal'; radius = 21; speed = 130 + Math.random() * 45; pts = -3; }
    items.push({
      kind, radius, speed, pts,
      x: 34 + Math.random() * (W - 68),
      y: -radius,
      drift: (Math.random() - 0.5) * 28,
      rot: Math.random() * Math.PI * 2,
    });
  }

  function handlePointer(e) {
    if (!running) return;
    const rect = canvas.getBoundingClientRect();
    const px = ((e.clientX - rect.left) / rect.width) * W;
    const py = ((e.clientY - rect.top) / rect.height) * H;
    for (let i = items.length - 1; i >= 0; i--) {
      const it = items[i];
      const dx = px - it.x;
      const dy = py - it.y;
      const hitR = it.radius + 14;
      if (dx * dx + dy * dy <= hitR * hitR) {
        items.splice(i, 1);
        if (it.kind === 'coal') {
          score = Math.max(0, score - 3);
          streak = 0;
          bursts.push({ x: it.x, y: it.y, txt: '-3', col: '#f87171', life: 0 });
        } else {
          const mult = streak >= 10 ? 2 : 1;
          const gain = it.pts * mult;
          score += gain;
          streak += 1;
          if (mult > maxCombo) maxCombo = mult;
          bursts.push({
            x: it.x, y: it.y,
            txt: `+${gain}❄${mult > 1 ? ' ×2' : ''}`,
            col: it.kind === 'star' ? '#fde047' : it.kind === 'gift' ? '#38f9ff' : '#e0f2fe',
            life: 0,
          });
        }
        pushHud();
        break;
      }
    }
  }

  canvas.addEventListener('pointerdown', handlePointer, { passive: true });
  pushHud(true);

  function frame(now) {
    if (!running) return;
    const dt = Math.min(0.033, Math.max(0.001, (now - lastTs) / 1000));
    lastTs = now;
    elapsed += dt;
    spawnTimer += dt;
    if (spawnTimer >= 0.42) {
      spawnTimer -= 0.42;
      spawnItem();
    }

    ctx.fillStyle = bgGrad;
    ctx.fillRect(0, 0, W, H);

    ctx.fillStyle = 'rgba(255,255,255,0.22)';
    for (let i = 0; i < bgFlakes.length; i++) {
      const fl = bgFlakes[i];
      fl.y += fl.sp * dt;
      if (fl.y > H) fl.y -= H;
      ctx.fillRect(fl.x, fl.y, fl.r * 2, fl.r * 2);
    }

    for (let i = items.length - 1; i >= 0; i--) {
      const it = items[i];
      it.y += it.speed * dt;
      it.x = Math.max(26, Math.min(W - 26, it.x + it.drift * dt));
      it.rot += dt * 1.5;
      if (it.y > H + it.radius + 10) {
        if (it.kind !== 'coal') streak = 0;
        items.splice(i, 1);
        continue;
      }
      ctx.save();
      ctx.translate(it.x, it.y);
      if (it.kind === 'snow') {
        ctx.fillStyle = 'rgba(56,189,248,0.25)';
        ctx.beginPath(); ctx.arc(0, 0, it.radius + 5, 0, Math.PI * 2); ctx.fill();
        ctx.fillStyle = '#e0f2fe';
        ctx.beginPath(); ctx.arc(0, 0, it.radius, 0, Math.PI * 2); ctx.fill();
        ctx.fillStyle = '#ffffff';
        ctx.beginPath(); ctx.arc(-5, -5, it.radius * 0.42, 0, Math.PI * 2); ctx.fill();
      } else if (it.kind === 'gift') {
        ctx.rotate(Math.sin(it.rot) * 0.14);
        ctx.fillStyle = '#ef4444';
        ctx.fillRect(-17, -17, 34, 34);
        ctx.fillStyle = '#fde047';
        ctx.fillRect(-4, -17, 8, 34);
        ctx.fillRect(-17, -4, 34, 8);
      } else if (it.kind === 'star') {
        ctx.fillStyle = 'rgba(250,204,21,0.26)';
        ctx.beginPath(); ctx.arc(0, 0, 26, 0, Math.PI * 2); ctx.fill();
        ctx.rotate(it.rot);
        ctx.fillStyle = '#fde047';
        ctx.beginPath();
        for (let k = 0; k < 10; k++) {
          const rad = k % 2 === 0 ? 19 : 8;
          const a = (k / 10) * Math.PI * 2;
          if (k === 0) ctx.moveTo(Math.cos(a) * rad, Math.sin(a) * rad);
          else ctx.lineTo(Math.cos(a) * rad, Math.sin(a) * rad);
        }
        ctx.closePath(); ctx.fill();
      } else {
        ctx.fillStyle = '#1e293b';
        ctx.strokeStyle = '#ef4444';
        ctx.lineWidth = 2.4;
        ctx.beginPath(); ctx.arc(0, 0, it.radius - 2, 0, Math.PI * 2); ctx.fill(); ctx.stroke();
        ctx.strokeStyle = '#f87171';
        ctx.beginPath(); ctx.moveTo(-6, -6); ctx.lineTo(6, 6); ctx.moveTo(6, -6); ctx.lineTo(-6, 6); ctx.stroke();
      }
      ctx.restore();
    }

    ctx.font = 'bold 15px "Segoe UI", sans-serif';
    ctx.textAlign = 'center';
    for (let i = bursts.length - 1; i >= 0; i--) {
      const po = bursts[i];
      po.life += dt * 2.2;
      if (po.life >= 1) { bursts.splice(i, 1); continue; }
      const alpha = 1 - po.life;
      ctx.strokeStyle = po.col;
      ctx.globalAlpha = alpha * 0.65;
      ctx.lineWidth = 2;
      ctx.beginPath(); ctx.arc(po.x, po.y, 12 + po.life * 28, 0, Math.PI * 2); ctx.stroke();
      ctx.globalAlpha = alpha;
      ctx.fillStyle = po.col;
      ctx.fillText(po.txt, po.x, po.y - po.life * 32);
    }
    ctx.globalAlpha = 1;

    pushHud();

    if (elapsed >= DURATION) {
      cleanup();
      onComplete?.({ earned: Math.max(3, score), maxCombo });
      return;
    }
    rafId = requestAnimationFrame(frame);
  }

  function cleanup() {
    running = false;
    if (rafId) cancelAnimationFrame(rafId);
    canvas.removeEventListener('pointerdown', handlePointer);
  }

  activeGameStop = cleanup;
  spawnItem();
  rafId = requestAnimationFrame(frame);
}
