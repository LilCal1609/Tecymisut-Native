// Tecymisut Web & Desktop — Christmas 2026 Event Hub (Overhauled Snowfall Catch Mini-Game + Vintage Gumball Capsule Gacha Machine + Quests + LIMIT Shop)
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

// ---- Embedded Gumball Capsule Gacha Machine Section (Lives INSIDE Christmas Event) ----
function renderGumballGachaSection({ library, ui }) {
  const p = library.profile;
  const lang = p.language || 'VI';
  const t = (vi, en) => trOf(lang, vi, en);
  const eco = p.economy || {};
  const gems = Number(eco.gems || 0);
  const gachaTickets = Number(eco.gachaTickets ?? 1);
  const pityM = Number(eco.gachaNamePityMythic || 0);
  const pityL = Number(eco.gachaNamePityLegend || 0);
  const mode = ui.nameGachaMode || 'XMAS';
  const pool = getNameGachaPool(mode);
  const lastResults = ui.nameGachaLastResults || [];
  const ownedFx = new Set(eco.ownedNameEffects || []);
  const ownedFonts = new Set(eco.ownedNameFonts || []);

  const xmasCount = getNameGachaPool('XMAS').length;
  const fxCount = getNameGachaPool('FX').length;
  const fontCount = getNameGachaPool('FONT').length;
  const allCount = getNameGachaPool('ALL').length;

  const groups = ['MYTHIC', 'LEGENDARY', 'EPIC', 'UNCOMMON']
    .map((r) => ({ rarity: r, items: pool.filter((x) => x.rarity === r) }))
    .filter((g) => g.items.length > 0);

  return `
    <div class="gumball-hub">
      <div class="gumball-head-row">
        <div class="row wrap" style="gap:6px">
          ${[
            ['XMAS', t(`Noel 2026 (${xmasCount})`, `Xmas 2026 (${xmasCount})`)],
            ['FX', t(`Hiệu ứng Noel (${fxCount})`, `Xmas VFX (${fxCount})`)],
            ['FONT', t(`Font Noel (${fontCount})`, `Xmas Fonts (${fontCount})`)],
            ['ALL', t(`Tất cả (${allCount})`, `All (${allCount})`)],
          ].map(([k, l]) =>
            `<button class="pill-btn sm ${mode === k ? 'primary' : ''}" data-ngmode="${k}">${l}</button>`
          ).join('')}
        </div>
        <div class="row wrap" style="gap:8px;align-items:center">
          <span class="xmas-currency-pill gacha">🎟 <strong>${gachaTickets}</strong> ${t('Vé Gacha', 'Tickets')}</span>
          <div class="gem-pill">${tecyIcon('gem', 14)} <span>${gems.toLocaleString()}</span></div>
        </div>
      </div>

      <div class="gumball-machine-layout">
        <div class="gumball-canvas-col">
          <div class="gumball-canvas-frame">
            <canvas id="gumball-machine-canvas" class="gumball-canvas" width="320" height="390"></canvas>
            <button class="gumball-dial-hit" id="gumball-crank-btn" title="${t('Xoay nút thả bóng Gacha!', 'Twist knob to drop a capsule!')}" aria-label="Twist Gumball Crank"></button>
          </div>
          <div class="gumball-crank-hint">${t('Bấm xoay núm vặn trên máy hoặc chọn nút quay bên cạnh', 'Click the metallic dial on the machine or pick a spin button')}</div>
        </div>

        <div class="gumball-controls-col">
          <div class="gumball-showcase">
            <div class="gumball-showcase-lbl">${t('ĐỘC QUYỀN GIÁNG SINH 2026 · LIMIT', 'CHRISTMAS 2026 EXCLUSIVE · LIMIT')}</div>
            <div style="margin:6px 0 4px">${renderStyledName({ text: p.name, effectId: 'XMAS_GACHA_FX_BLIZZARD_CROWN', fontId: 'XMAS_GACHA_FONT_NORTH_STAR', sizePx: 25 })}</div>
            <div>${renderStyledName({ text: p.name, effectId: 'XMAS_GACHA_FX_AURORA_NOEL', fontId: 'XMAS_GACHA_FONT_FROST_CALLI', sizePx: 20 })}</div>
          </div>

          <div class="gumball-pity-grid">
            <div class="gumball-pity-item">
              <span style="color:#ff4d6d;font-weight:800">Mythic 0.75%</span>
              <span>${pityM}/${NAME_GACHA_CONFIG.PITY_MYTHIC_MAX}</span>
            </div>
            <div class="gumball-pity-item">
              <span style="color:#ffb300;font-weight:800">Legend 3.25%</span>
              <span>${pityL}/${NAME_GACHA_CONFIG.PITY_LEGENDARY_MAX}</span>
            </div>
            <div class="gumball-pity-item">
              <span style="color:#c084fc;font-weight:700">Epic 13.5%</span>
              <span>Uncommon 82.5%</span>
            </div>
          </div>

          <div class="gumball-btn-stack">
            ${gachaTickets > 0 ? `<button class="pill-btn primary" id="ngacha-pull-ticket" style="width:100%;justify-content:center">🎟 ${t('Xoay ×1 bằng Vé Gacha miễn phí', 'Spin ×1 (Free Ticket)')}</button>` : ''}
            <button class="pill-btn" id="ngacha-pull-1" style="width:100%;justify-content:center">${tecyIcon('gem', 14)} ${t(`Xoay ×1 (${NAME_GACHA_CONFIG.SINGLE_COST} Gem)`, `Spin ×1 (${NAME_GACHA_CONFIG.SINGLE_COST} Gems)`)}</button>
            <button class="pill-btn primary" id="ngacha-pull-10" style="width:100%;justify-content:center">${tecyIcon('sparkles', 15)} ${t(`Xoay ×10 (${NAME_GACHA_CONFIG.TEN_COST.toLocaleString()} Gem · Đảm bảo Sử Thi+)`, `Spin ×10 (${NAME_GACHA_CONFIG.TEN_COST.toLocaleString()} Gems · Epic+)`) }</button>
          </div>
        </div>
      </div>

      ${lastResults.length ? `
        <div class="sec-title" style="margin-top:18px"><span>${t('Bóng kẹo vừa rớt ra', 'Dropped Capsules')}</span></div>
        <div class="shop-item-grid" style="margin-bottom:18px">
          ${lastResults.map((r) => {
            const rMeta = RARITY_META[r.rarity] || RARITY_META.UNCOMMON;
            const preview = r.kind === 'font'
              ? renderStyledName({ text: p.name, effectId: p.nameEffect, fontId: r.id, sizePx: 20 })
              : renderStyledName({ text: p.name, effectId: r.id, fontId: p.nameFont, sizePx: 19 });
            return `
              <div class="shop-card ngacha-result-card" style="--ca:${rMeta.color}">
                <div class="row between" style="margin-bottom:6px">
                  <span class="rarity-pill" style="--rc:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
                  ${r.isNew
                    ? `<span class="badge" style="color:#2ee6a6;border-color:#2ee6a666">NEW</span>`
                    : `<span class="badge" style="color:#ffd54f">+${r.refundGems} Gem</span>`}
                </div>
                <div class="shop-stage" style="min-height:56px">${preview}</div>
                <div class="trunc" style="font-weight:800;font-size:13px;margin:4px 0 8px">${esc(lang === 'EN' ? r.labelEn : r.label)}</div>
                <button class="pill-btn sm primary" style="width:100%;justify-content:center" data-equip="${r.kind}:${r.id}">${t('Trang bị ngay', 'Equip Now')}</button>
              </div>`;
          }).join('')}
        </div>` : ''}

      <details class="gumball-pool-details">
        <summary>${t(`Xem danh sách vật phẩm trong máy (${pool.length} món)`, `Inspect Machine Capsule Pool (${pool.length} items)`)}</summary>
        ${groups.map((g) => {
          const rMeta = RARITY_META[g.rarity] || RARITY_META.UNCOMMON;
          return `
            <div class="sec-title" style="margin-top:12px">
              <span style="color:${rMeta.color}">${lang === 'EN' ? rMeta.labelEn : rMeta.label} (${g.items.length})</span>
            </div>
            <div class="shop-item-grid">
              ${g.items.map((x) => {
                const owned = x.kind === 'font' ? ownedFonts.has(x.id) : ownedFx.has(x.id);
                const active = x.kind === 'font' ? p.nameFont === x.id : p.nameEffect === x.id;
                const preview = x.kind === 'font'
                  ? renderStyledName({ text: p.name, effectId: 'DEFAULT', fontId: x.id, sizePx: 20 })
                  : renderStyledName({ text: p.name, effectId: x.id, fontId: 'DEFAULT', sizePx: 19 });
                return `
                  <div class="shop-card ${active ? 'equipped' : ''} ${!owned ? 'locked' : ''}" style="--ca:${rMeta.color}">
                    <div class="row between" style="margin-bottom:6px">
                      <span class="rarity-pill" style="--rc:${rMeta.color}">${x.kind === 'font' ? 'FONT' : 'VFX'}</span>
                      ${x.item?.isLimit ? `<span class="limit-pill mini">LIMIT</span>` : ''}
                    </div>
                    <div class="shop-stage" style="min-height:54px">${preview}</div>
                    <div class="trunc" style="font-weight:800;font-size:12.5px;margin:4px 0 8px">${esc(lang === 'EN' ? x.labelEn : x.label)}</div>
                    ${owned
                      ? `<button class="pill-btn sm ${active ? 'primary' : ''}" style="width:100%;justify-content:center" data-equip="${x.kind}:${x.id}">${active ? t('Đang dùng', 'Equipped') : t('Áp dụng', 'Equip')}</button>`
                      : `<div class="track-sub" style="text-align:center;font-size:11px">${t('Quay Máy Gacha', 'Gumball Drop')}</div>`}
                  </div>`;
              }).join('')}
            </div>`;
        }).join('')}
      </details>
    </div>
  `;
}

export function renderChristmasEventTab({ library, ui }) {
  const p = library.profile;
  const lang = p.language || 'VI';
  const t = (vi, en) => trOf(lang, vi, en);
  const eco = p.economy || {};
  const snowballs = Number(eco.snowballs || 0);
  const tickets = Number(eco.eventTickets ?? 2);
  const quests = evaluateXmasQuests(library, lang);
  const claimable = quests.filter((q) => q.canClaim).length;
  const sub = ui.xmasTab || 'game';
  const lastRun = ui.xmasLastRun || null;

  let bodyHtml = '';
  if (sub === 'game') {
    bodyHtml = `
      <div class="xmas-stage">
        <div class="xmas-hud-float">
          <span class="xmas-hud-item"><em class="xmas-hud-lbl">${t('Còn', 'Time')}</em> <strong id="xmas-g-time">20s</strong></span>
          <span class="xmas-hud-center"><strong id="xmas-g-score">0 ❄</strong> <em id="xmas-g-combo" class="xmas-hud-combo">×1</em></span>
          <span class="xmas-hud-item"><em class="xmas-hud-lbl">${t('Kỷ lục', 'Best')}</em> <strong>${Number(eco.eventBestScore || 0)} ❄</strong></span>
        </div>
        <div class="xmas-canvas-wrap">
          <canvas id="xmas-game-canvas" class="xmas-game-canvas" width="760" height="390"></canvas>
          <div class="xmas-game-overlay" id="xmas-game-overlay">
            <div class="xmas-start-clean">
              <div class="xmas-start-ico">${tecyIcon('snowflake', 28)}</div>
              <div class="xmas-start-title">${t('Đêm Tuyết Rơi · Chém & Hứng Quà', 'Winter Snowfall · Slice & Catch')}</div>
              <div class="xmas-start-legend">❄ +1 · ${t('Quà', 'Gift')} +3 · ★ +6 · 🔔 Fever ×2 (+3s) · 💣 -3</div>
              <div class="track-sub" style="font-size:11.5px;margin-top:4px">${t('Vuốt nhanh để chém dây băng hoặc chạm trực tiếp!', 'Swipe to slice with an ice blade or tap directly!')}</div>
              ${lastRun ? `
                <div class="xmas-last-inline">
                  ${t(`Ván trước: +${lastRun.earned} ❄ (Combo ×${lastRun.maxCombo})`, `Last run: +${lastRun.earned} ❄ (Max ×${lastRun.maxCombo})`)}
                </div>` : ''}
              <div class="row" style="justify-content:center;gap:8px;margin-top:14px">
                <button class="pill-btn primary" id="xmas-start-game" ${tickets < 1 ? 'disabled' : ''}>
                  ${tickets >= 1
                    ? t('Bắt đầu · -1 Vé', 'Start · -1 Ticket')
                    : t('Hết Vé sự kiện', 'No Tickets Left')}
                </button>
                ${tickets < 1 ? `<button class="pill-btn" data-xmastab="quests">${t('Nhận Vé', 'Get Tickets')}</button>` : ''}
              </div>
            </div>
          </div>
        </div>
      </div>`;
  } else if (sub === 'gacha') {
    bodyHtml = renderGumballGachaSection({ library, ui });
  } else if (sub === 'quests') {
    bodyHtml = `
      <div class="xmas-quest-grid">
        ${quests.map((q) => {
          const pct = Math.min(100, Math.round((q.current / Math.max(1, q.target)) * 100));
          return `
            <div class="xmas-quest-tile">
              <div class="row between" style="gap:6px;align-items:flex-start">
                <div class="xmas-quest-title">${esc(q.title)}</div>
                <span class="xmas-q-reward">+${q.ticketReward} ${t('Vé', 'Tix')}</span>
              </div>
              <div class="track-sub" style="font-size:11.5px;line-height:1.4">${esc(q.subtitle)}</div>
              <div class="xmas-qbar"><div style="width:${pct}%"></div></div>
              <div style="margin-top:auto;padding-top:6px">
                ${q.canClaim
                  ? `<button class="pill-btn primary sm" style="width:100%;justify-content:center" data-claim-xquest="${esc(q.claimKey)}:${q.ticketReward}">${t(`Nhận +${q.ticketReward} Vé`, `Claim +${q.ticketReward}`)}</button>`
                  : q.claimed
                    ? `<div class="xmas-q-btn-muted">${t('Đã nhận', 'Claimed')}</div>`
                    : `<div class="xmas-q-btn-muted">${q.current}/${q.target}</div>`}
              </div>
            </div>`;
        }).join('')}
      </div>`;
  } else {
    const renderPreview = (item, meta, size = 72) => {
      if (item.kind === 'frame') {
        return `<div class="xmas-item-stage">${renderFramedAvatar({ avatarUrl: p.avatarPath, name: p.name, frameId: item.targetId, size })}</div>`;
      }
      if (item.kind === 'banner') {
        return `<div class="banner-mini-stage"><canvas class="profile-banner-canvas" data-banner-id="${esc(item.targetId)}" data-banner-tint="#142E27"></canvas></div>`;
      }
      if (item.kind === 'name') {
        return `<div class="xmas-item-stage">${renderStyledName({ text: p.name, effectId: item.targetId, fontId: p.nameFont, sizePx: 18 })}</div>`;
      }
      if (item.kind === 'font') {
        return `<div class="xmas-item-stage">${renderStyledName({ text: p.name, effectId: p.nameEffect, fontId: item.targetId, sizePx: 20 })}</div>`;
      }
      if (item.kind === 'title') {
        return `<div class="xmas-item-stage">${renderTitleBadge(item.targetId, lang, true, true)}</div>`;
      }
      return `<div class="xmas-item-stage">${tecyIcon('sparkles', 24)}</div>`;
    };
    bodyHtml = `
      <div class="xmas-shop-grid">
        ${XMAS_2026_SHOP_ITEMS.map((item) => {
          const meta = resolveXmasShopItemMeta(item, lang);
          const owned = isXmasShopItemOwned(item, eco);
          const rMeta = RARITY_META[meta.rarity] || RARITY_META.EPIC;
          return `
            <div class="xmas-shop-tile">
              ${renderPreview(item, meta, 68)}
              <div class="xmas-tile-info">
                <div class="trunc" style="font-weight:600;font-size:13px">${esc(meta.label)}</div>
                <div class="row between" style="gap:4px;margin-top:2px">
                  <span class="track-sub trunc" style="font-size:11px">${esc(meta.kindLabel)} · ${lang === 'EN' ? rMeta.labelEn : rMeta.label}</span>
                  <span class="limit-pill mini">LIMIT</span>
                </div>
              </div>
              ${owned
                ? `<button class="pill-btn sm" style="width:100%;justify-content:center" data-xmas-equip="${esc(item.kind)}:${esc(item.targetId)}">${t('Trang bị', 'Equip')}</button>`
                : `<button class="pill-btn sm ${snowballs >= item.snowballCost ? 'primary' : ''}" style="width:100%;justify-content:center" data-xmas-redeem="${esc(item.id)}">❄ ${item.snowballCost}</button>`}
            </div>`;
        }).join('')}
      </div>`;
  }

  return `
    <div class="xmas-shell">
      <div class="xmas-topbar">
        <div class="row" style="gap:10px;min-width:0">
          <button class="icon-btn" id="xmas-back" aria-label="Back">←</button>
          <div style="min-width:0">
            <div class="row" style="gap:7px;align-items:center">
              <h2 style="margin:0;font-size:19px;font-weight:700;letter-spacing:-0.02em">${t('Giáng Sinh 2026', 'Winter 2026')}</h2>
              <span class="limit-pill mini">LIMIT</span>
            </div>
          </div>
        </div>
        <div class="xmas-wallet">
          <span>❄ <strong>${snowballs.toLocaleString()}</strong></span>
          <span class="xmas-wallet-sep">·</span>
          <span>${t('Vé', 'Tickets')} <strong>${tickets}</strong></span>
        </div>
      </div>

      <div class="xmas-tabs">
        <button class="xmas-tab ${sub === 'game' ? 'active' : ''}" data-xmastab="game">${t('Chơi hứng tuyết', 'Play')}</button>
        <button class="xmas-tab ${sub === 'gacha' ? 'active' : ''}" data-xmastab="gacha">${t('Máy Gacha', 'Gumball Gacha')}</button>
        <button class="xmas-tab ${sub === 'quests' ? 'active' : ''}" data-xmastab="quests">${t('Nhiệm vụ', 'Quests')}${claimable > 0 ? ` (${claimable})` : ''}</button>
        <button class="xmas-tab ${sub === 'shop' ? 'active' : ''}" data-xmastab="shop">${t('Đổi quà', 'Rewards')}</button>
      </div>

      ${bodyHtml}
    </div>
  `;
}

// Legacy alias kept so any older call still routes into Christmas Event Gacha cleanly
export function renderNameGachaTab({ library, ui }) {
  return renderChristmasEventTab({ library, ui: { ...ui, xmasTab: 'gacha' } });
}

// ============================================================================
// 60FPS INTERACTIVE VINTAGE GUMBALL / GACHAPON CAPSULE MACHINE ENGINE
// ============================================================================
let activeGumballCtrl = null;

export function stopGumballMachineCanvas() {
  if (activeGumballCtrl) { activeGumballCtrl.stop(); activeGumballCtrl = null; }
}

export function mountGumballMachineCanvas(canvas) {
  stopGumballMachineCanvas();
  if (!canvas) return null;
  const ctx = canvas.getContext('2d');
  if (!ctx) return null;

  const dpr = Math.min(window.devicePixelRatio || 1, 2);
  const W = 320, H = 390;
  canvas.width = W * dpr;
  canvas.height = H * dpr;
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

  const domeCx = W * 0.5, domeCy = 132, domeR = 96;
  const capsulePalette = ['#ff4d6d', '#facc15', '#c084fc', '#34d399', '#38bdf8', '#fb7185', '#fde047', '#a855f7'];
  const capsules = Array.from({ length: 19 }, (_, i) => {
    const ring = i < 7 ? 0.68 : i < 14 ? 0.44 : 0.22;
    const ang = (i * 1.92) + (i % 3) * 0.3;
    const bx = domeCx + Math.cos(ang) * domeR * ring * 0.92;
    const by = domeCy + 26 + Math.sin(ang) * domeR * ring * 0.56;
    return {
      bx, by,
      x: bx, y: by,
      r: 16 + (i % 3) * 1.4,
      color: capsulePalette[i % capsulePalette.length],
      angle: (i * 0.7) % (Math.PI * 2),
      phase: i * 0.85,
    };
  });

  let spinStart = 0;
  let spinning = false;
  let winColor = '#facc15';
  let onSpinEnd = null;
  let rafId = 0;
  let alive = true;
  const sparks = [];

  function drawCapsule(x, y, r, topColor, rot, crack = 0) {
    ctx.save();
    ctx.translate(x, y);
    ctx.rotate(rot);
    const gap = crack * 8;
    // Lower frosted white half
    ctx.save();
    ctx.translate(0, gap);
    ctx.beginPath();
    ctx.arc(0, 0, r, 0, Math.PI, false);
    ctx.closePath();
    ctx.fillStyle = '#f1f5f9';
    ctx.fill();
    ctx.restore();
    // Upper rarity colored half
    ctx.save();
    ctx.translate(0, -gap);
    ctx.beginPath();
    ctx.arc(0, 0, r, Math.PI, 0, false);
    ctx.closePath();
    ctx.fillStyle = topColor;
    ctx.fill();
    // Glossy highlight arc
    ctx.fillStyle = 'rgba(255,255,255,0.42)';
    ctx.beginPath();
    ctx.ellipse(-r * 0.32, -r * 0.36, r * 0.34, r * 0.18, -0.5, 0, Math.PI * 2);
    ctx.fill();
    ctx.restore();
    // Equatorial seam band
    if (crack < 0.05) {
      ctx.fillStyle = 'rgba(15,23,42,0.28)';
      ctx.fillRect(-r, -1.2, r * 2, 2.4);
    }
    ctx.restore();
  }

  function drawFrame(now) {
    if (!alive || !canvas.isConnected) { alive = false; return; }
    const t = now / 1000;
    const spinP = spinning ? Math.min(1, (now - spinStart) / 1150) : 0;
    ctx.clearRect(0, 0, W, H);

    // Subtle soft dark radial backdrop behind machine
    const bg = ctx.createRadialGradient(domeCx, 175, 20, domeCx, 185, 190);
    bg.addColorStop(0, 'rgba(56, 189, 248, 0.14)');
    bg.addColorStop(0.65, 'rgba(239, 68, 68, 0.06)');
    bg.addColorStop(1, 'transparent');
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, W, H);

    // 1. Machine Pedestal & Festive Red Body
    const bodyGrad = ctx.createLinearGradient(domeCx - 76, 200, domeCx + 76, 200);
    bodyGrad.addColorStop(0, '#7f1d1d');
    bodyGrad.addColorStop(0.28, '#dc2626');
    bodyGrad.addColorStop(0.55, '#ef4444');
    bodyGrad.addColorStop(1, '#6b1218');
    ctx.fillStyle = bodyGrad;
    ctx.beginPath();
    ctx.moveTo(domeCx - 58, 214);
    ctx.lineTo(domeCx + 58, 214);
    ctx.lineTo(domeCx + 76, 354);
    ctx.quadraticCurveTo(domeCx + 76, 368, domeCx + 60, 368);
    ctx.lineTo(domeCx - 60, 368);
    ctx.quadraticCurveTo(domeCx - 76, 368, domeCx - 76, 354);
    ctx.closePath();
    ctx.fill();
    ctx.strokeStyle = 'rgba(255,255,255,0.16)';
    ctx.lineWidth = 1.4;
    ctx.stroke();

    // Base plinth chrome strip
    const chrome = ctx.createLinearGradient(domeCx - 82, 0, domeCx + 82, 0);
    chrome.addColorStop(0, '#64748b');
    chrome.addColorStop(0.35, '#f8fafc');
    chrome.addColorStop(0.65, '#94a3b8');
    chrome.addColorStop(1, '#475569');
    ctx.fillStyle = chrome;
    ctx.beginPath();
    ctx.roundRect(domeCx - 82, 360, 164, 14, 7);
    ctx.fill();

    // 2. Glass Globe Dome + Jostling Capsules
    ctx.save();
    ctx.beginPath();
    ctx.arc(domeCx, domeCy, domeR, 0, Math.PI * 2);
    ctx.fillStyle = 'rgba(15, 23, 42, 0.58)';
    ctx.fill();
    ctx.clip();

    const swirl = spinning && spinP < 0.72 ? Math.sin(spinP * Math.PI * 6) * (1 - spinP) : 0;
    for (let i = 0; i < capsules.length; i++) {
      const c = capsules[i];
      const kick = spinning && spinP < 0.75 ? Math.sin(t * 20 + c.phase) * 14 * (1 - spinP) : Math.sin(t * 1.4 + c.phase) * 1.8;
      const sx = c.bx + swirl * ((i % 2 === 0 ? 1 : -1) * 16);
      const sy = Math.min(domeCy + domeR - c.r - 4, c.by - Math.abs(kick));
      drawCapsule(sx, sy, c.r, c.color, c.angle + swirl * 1.2, 0);
    }

    // Subtle festive snow speckles inside top of glass
    ctx.fillStyle = 'rgba(255,255,255,0.5)';
    for (let i = 0; i < 10; i++) {
      const fx = domeCx - 64 + ((i * 37) % 128);
      const fy = domeCy - 72 + ((t * 18 + i * 21) % 70);
      ctx.beginPath(); ctx.arc(fx, fy, 1.6, 0, Math.PI * 2); ctx.fill();
    }
    ctx.restore();

    // Glass dome rim & specular crescent
    ctx.strokeStyle = 'rgba(224, 242, 254, 0.45)';
    ctx.lineWidth = 3;
    ctx.beginPath(); ctx.arc(domeCx, domeCy, domeR, 0, Math.PI * 2); ctx.stroke();
    ctx.strokeStyle = 'rgba(255,255,255,0.42)';
    ctx.lineWidth = 6;
    ctx.lineCap = 'round';
    ctx.beginPath(); ctx.arc(domeCx, domeCy, domeR - 12, -Math.PI * 0.82, -Math.PI * 0.52); ctx.stroke();

    // Top Festive Cap + Gold Finial Knob
    ctx.fillStyle = bodyGrad;
    ctx.beginPath();
    ctx.ellipse(domeCx, domeCy - domeR + 5, 44, 14, 0, Math.PI, 0, false);
    ctx.closePath();
    ctx.fill();
    ctx.fillStyle = '#facc15';
    ctx.beginPath(); ctx.arc(domeCx, domeCy - domeR - 8, 9, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = '#fef9c3';
    ctx.beginPath(); ctx.arc(domeCx - 2.5, domeCy - domeR - 10.5, 3, 0, Math.PI * 2); ctx.fill();

    // Brushed Chrome Neck Collar
    ctx.fillStyle = chrome;
    ctx.beginPath();
    ctx.roundRect(domeCx - 66, 206, 132, 16, 8);
    ctx.fill();

    // 3. Rotating Metallic Crank Plate & Handle (Centerpiece!)
    const dialCx = domeCx, dialCy = 266;
    ctx.fillStyle = chrome;
    ctx.beginPath(); ctx.arc(dialCx, dialCy, 31, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = '#0f172a';
    ctx.beginPath(); ctx.arc(dialCx, dialCy, 25, 0, Math.PI * 2); ctx.fill();

    // Crank rotation 0 -> 360 deg during spin
    const crankAngle = spinning
      ? Math.min(1, spinP / 0.58) * Math.PI * 2
      : Math.sin(t * 1.8) * 0.06;
    ctx.save();
    ctx.translate(dialCx, dialCy);
    ctx.rotate(crankAngle);
    ctx.fillStyle = chrome;
    ctx.beginPath(); ctx.roundRect(-24, -7, 48, 14, 7); ctx.fill();
    ctx.fillStyle = '#facc15';
    ctx.beginPath(); ctx.arc(0, 0, 8, 0, Math.PI * 2); ctx.fill();
    ctx.restore();

    // 4. Lower Exit Chute Flap + Dropped Winning Capsule!
    ctx.fillStyle = '#0b0f19';
    ctx.beginPath(); ctx.roundRect(domeCx - 30, 308, 60, 42, 10); ctx.fill();
    ctx.strokeStyle = 'rgba(255,255,255,0.22)';
    ctx.lineWidth = 2;
    ctx.stroke();

    // Hinged chrome flap swings open when capsule drops
    const dropP = spinning && spinP > 0.52 ? Math.min(1, (spinP - 0.52) / 0.48) : 0;
    const flapScale = dropP > 0 && dropP < 0.7 ? 0.35 : 1;
    ctx.fillStyle = 'rgba(226,232,240,0.24)';
    ctx.beginPath(); ctx.roundRect(domeCx - 24, 313, 48, 22 * flapScale, 6); ctx.fill();

    if (dropP > 0) {
      // Bounce trajectory out of chute & crack open!
      const bounce = dropP < 0.55
        ? Math.sin((dropP / 0.55) * Math.PI * 0.5)
        : 1 - Math.abs(Math.sin(((dropP - 0.55) / 0.45) * Math.PI)) * 0.14;
      const cy = 316 + bounce * 38;
      const crack = dropP > 0.72 ? (dropP - 0.72) / 0.28 : 0;
      // Glow halo behind dropped capsule
      ctx.fillStyle = `${winColor}44`;
      ctx.beginPath(); ctx.arc(domeCx, cy, 24 + crack * 16, 0, Math.PI * 2); ctx.fill();
      drawCapsule(domeCx, cy, 17, winColor, dropP * 3.8, crack);
    }

    // Burst sparks
    for (let i = sparks.length - 1; i >= 0; i--) {
      const sp = sparks[i];
      sp.life += 0.032;
      sp.x += sp.vx;
      sp.y += sp.vy;
      sp.vy += 0.14;
      if (sp.life >= 1) { sparks.splice(i, 1); continue; }
      ctx.globalAlpha = 1 - sp.life;
      ctx.fillStyle = sp.col;
      ctx.beginPath(); ctx.arc(sp.x, sp.y, sp.r * (1 - sp.life * 0.5), 0, Math.PI * 2); ctx.fill();
    }
    ctx.globalAlpha = 1;

    if (spinning && spinP >= 1) {
      spinning = false;
      const cb = onSpinEnd;
      onSpinEnd = null;
      cb?.();
    }
    rafId = requestAnimationFrame(drawFrame);
  }

  rafId = requestAnimationFrame(drawFrame);

  const ctrl = {
    spin(rarityColor = '#facc15', doneCb = null) {
      if (spinning) return false;
      winColor = rarityColor || '#facc15';
      spinStart = performance.now();
      spinning = true;
      onSpinEnd = doneCb;
      // Spawn celebration sparks at chute when capsule bursts
      setTimeout(() => {
        if (!alive) return;
        for (let i = 0; i < 18; i++) {
          const a = (i / 18) * Math.PI * 2;
          const spd = 2.0 + Math.random() * 3.6;
          sparks.push({ x: domeCx, y: 350, vx: Math.cos(a) * spd, vy: Math.sin(a) * spd - 1.5, r: 2.2 + Math.random() * 2.4, col: i % 2 === 0 ? winColor : '#ffffff', life: 0 });
        }
      }, 820);
      return true;
    },
    stop() {
      alive = false;
      if (rafId) cancelAnimationFrame(rafId);
    },
  };
  activeGumballCtrl = ctrl;
  return ctrl;
}

export function triggerGumballSpinVisual(rarityColor, onDone) {
  if (activeGumballCtrl) return activeGumballCtrl.spin(rarityColor, onDone);
  onDone?.();
  return false;
}

// ============================================================================
// OVERHAULED INDIE-GRADE 60FPS CHRISTMAS SNOWFALL SLICE & CATCH MINI-GAME
// (Layered Aurora Night Sky · Parallax Pines & Cozy Village · Handcrafted Sprites
//  Golden Bell FEVER ×2 (+3s) · Swipe-to-Slice Ice Blade Trail · Crystal Shatter Shards)
// ============================================================================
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
  const W = Math.max(360, Math.round(rect0.width || 760));
  const H = Math.max(250, Math.round(rect0.height || 390));
  canvas.width = Math.round(W * dpr);
  canvas.height = Math.round(H * dpr);
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0);

  const skyNormal = ctx.createLinearGradient(0, 0, 0, H);
  skyNormal.addColorStop(0, '#040b18');
  skyNormal.addColorStop(0.55, '#0b1e38');
  skyNormal.addColorStop(1, '#143052');

  const skyFever = ctx.createLinearGradient(0, 0, 0, H);
  skyFever.addColorStop(0, '#091529');
  skyFever.addColorStop(0.5, '#173642');
  skyFever.addColorStop(1, '#2d2a16');

  let duration = 20;
  let score = 0;
  let streak = 0;
  let maxCombo = 1;
  let elapsed = 0;
  let feverLeft = 0;
  let shakeAmp = 0;
  let spawnTimer = 0;
  let running = true;
  let pointerDown = false;
  let lastTs = performance.now();
  let rafId = 0;
  let hudTime = -1, hudScore = -1, hudCombo = '';

  const items = [];
  const popups = [];
  const shards = [];
  const bladeTrail = [];

  const stars = Array.from({ length: 34 }, (_, i) => ({
    x: ((i * 89.3 + 17) % W),
    y: ((i * 31.7 + 9) % (H * 0.52)),
    r: 0.9 + (i % 3) * 0.55,
    tw: i * 1.3,
  }));
  const bgFlakes = Array.from({ length: 32 }, (_, i) => ({
    x: (i * 71) % W,
    y: (i * 43) % H,
    r: 1.0 + (i % 3) * 0.85,
    sp: 18 + (i % 4) * 10,
    drift: (i % 2 === 0 ? 1 : -1) * (8 + (i % 3) * 4),
  }));
  const pines = Array.from({ length: 13 }, (_, i) => ({
    x: (i / 12) * W,
    h: 36 + (i % 4) * 16,
    layer: i % 2,
  }));

  function currentMult() {
    if (feverLeft > 0) return 2;
    return streak >= 8 ? 2 : 1;
  }

  function pushHud(force = false) {
    const tLeft = Math.max(0, Math.ceil(duration - elapsed));
    const mult = currentMult();
    const comboStr = feverLeft > 0 ? 'FEVER ×2' : `×${mult}`;
    if (force || tLeft !== hudTime || score !== hudScore || comboStr !== hudCombo) {
      hudTime = tLeft; hudScore = score; hudCombo = comboStr;
      onHud?.({ timeLeft: tLeft, score, combo: mult, fever: feverLeft > 0, comboLabel: comboStr });
    }
  }

  function spawnItem() {
    const r = Math.random();
    const isFever = feverLeft > 0;
    let kind = 'snow', radius = 22, speed = 115 + Math.random() * 52, pts = 1;
    if (r < 0.08 && !isFever) { kind = 'bell'; radius = 22; speed = 148 + Math.random() * 38; pts = 4; }
    else if (r < 0.19) { kind = 'star'; radius = 20; speed = 175 + Math.random() * 48; pts = 6; }
    else if (r < 0.42) { kind = 'gift'; radius = 23; speed = 132 + Math.random() * 44; pts = 3; }
    else if (r < 0.60 && !isFever) { kind = 'coal'; radius = 22; speed = 128 + Math.random() * 45; pts = -3; }
    items.push({
      kind, radius, speed, pts,
      x: 38 + Math.random() * (W - 76),
      y: -radius - 6,
      drift: (Math.random() - 0.5) * 34,
      rot: (Math.random() - 0.5) * 0.4,
      rotSpd: (Math.random() - 0.5) * 2.4,
      variant: Math.random() < 0.5 ? 0 : 1,
    });
  }

  function spawnShatter(x, y, colors, count = 9) {
    for (let i = 0; i < count; i++) {
      const a = (i / count) * Math.PI * 2 + Math.random() * 0.4;
      const spd = 70 + Math.random() * 140;
      shards.push({
        x, y,
        vx: Math.cos(a) * spd,
        vy: Math.sin(a) * spd - 40,
        r: 2.5 + Math.random() * 3.5,
        col: colors[i % colors.length],
        life: 0,
      });
    }
  }

  function hitTestPoint(px, py) {
    for (let i = items.length - 1; i >= 0; i--) {
      const it = items[i];
      const dx = px - it.x;
      const dy = py - it.y;
      const hitR = it.radius + 15;
      if (dx * dx + dy * dy <= hitR * hitR) {
        items.splice(i, 1);
        if (it.kind === 'coal') {
          score = Math.max(0, score - 3);
          streak = 0;
          shakeAmp = 8;
          spawnShatter(it.x, it.y, ['#ef4444', '#f97316', '#334155'], 10);
          popups.push({ x: it.x, y: it.y, txt: '-3 💣', col: '#f87171', life: 0 });
        } else if (it.kind === 'bell') {
          feverLeft = 4.2;
          duration += 3;
          streak += 2;
          const gain = it.pts * 2;
          score += gain;
          maxCombo = 2;
          shakeAmp = 5;
          spawnShatter(it.x, it.y, ['#fde047', '#f59e0b', '#ffffff', '#2ee6a6'], 14);
          popups.push({ x: it.x, y: it.y, txt: 'FEVER ×2! +3s', col: '#fde047', life: 0 });
        } else {
          const mult = currentMult();
          const gain = it.pts * mult;
          score += gain;
          streak += 1;
          if (mult > maxCombo) maxCombo = mult;
          const pal = it.kind === 'star'
            ? ['#fde047', '#ffffff', '#fbbf24']
            : it.kind === 'gift'
              ? ['#38f9ff', '#ef4444', '#fde047']
              : ['#e0f2fe', '#7dd3fc', '#ffffff'];
          spawnShatter(it.x, it.y, pal, it.kind === 'star' ? 12 : 8);
          popups.push({
            x: it.x, y: it.y,
            txt: `+${gain}❄${mult > 1 ? ' ×2' : ''}`,
            col: it.kind === 'star' ? '#fde047' : it.kind === 'gift' ? '#38f9ff' : '#e0f2fe',
            life: 0,
          });
        }
        pushHud();
      }
    }
  }

  function toCanvasCoords(e) {
    const rect = canvas.getBoundingClientRect();
    return {
      x: ((e.clientX - rect.left) / rect.width) * W,
      y: ((e.clientY - rect.top) / rect.height) * H,
    };
  }

  function onPointerDown(e) {
    if (!running) return;
    pointerDown = true;
    const pt = toCanvasCoords(e);
    bladeTrail.push({ x: pt.x, y: pt.y, life: 0 });
    hitTestPoint(pt.x, pt.y);
  }

  function onPointerMove(e) {
    if (!running || !pointerDown) return;
    const pt = toCanvasCoords(e);
    bladeTrail.push({ x: pt.x, y: pt.y, life: 0 });
    if (bladeTrail.length > 22) bladeTrail.shift();
    hitTestPoint(pt.x, pt.y);
  }

  function onPointerUp() { pointerDown = false; }

  canvas.addEventListener('pointerdown', onPointerDown, { passive: true });
  canvas.addEventListener('pointermove', onPointerMove, { passive: true });
  window.addEventListener('pointerup', onPointerUp, { passive: true });
  pushHud(true);

  function drawSnowflakeSprite(r, rot) {
    // Translucent frost halo + crystal sphere + 6-arm etched snowflake
    ctx.fillStyle = 'rgba(125,211,252,0.22)';
    ctx.beginPath(); ctx.arc(0, 0, r + 5, 0, Math.PI * 2); ctx.fill();
    const g = ctx.createRadialGradient(-r * 0.3, -r * 0.35, 2, 0, 0, r);
    g.addColorStop(0, '#ffffff');
    g.addColorStop(0.55, '#bae6fd');
    g.addColorStop(1, '#38bdf8');
    ctx.fillStyle = g;
    ctx.beginPath(); ctx.arc(0, 0, r, 0, Math.PI * 2); ctx.fill();
    ctx.save();
    ctx.rotate(rot);
    ctx.strokeStyle = 'rgba(255,255,255,0.88)';
    ctx.lineWidth = 1.7;
    ctx.lineCap = 'round';
    for (let k = 0; k < 6; k++) {
      const a = (k * Math.PI) / 3;
      const dx = Math.cos(a), dy = Math.sin(a);
      ctx.beginPath();
      ctx.moveTo(0, 0);
      ctx.lineTo(dx * r * 0.66, dy * r * 0.66);
      ctx.stroke();
    }
    ctx.restore();
    ctx.fillStyle = 'rgba(255,255,255,0.65)';
    ctx.beginPath(); ctx.ellipse(-r * 0.32, -r * 0.36, r * 0.28, r * 0.14, -0.5, 0, Math.PI * 2); ctx.fill();
  }

  function drawGiftSprite(r, rot, variant) {
    ctx.rotate(Math.sin(rot) * 0.18);
    const s = r * 1.48;
    const half = s * 0.5;
    // Box body with festive gradient
    const bg = ctx.createLinearGradient(-half, -half, half, half);
    if (variant === 0) { bg.addColorStop(0, '#f43f5e'); bg.addColorStop(1, '#9f1239'); }
    else { bg.addColorStop(0, '#10b981'); bg.addColorStop(1, '#065f46'); }
    ctx.fillStyle = bg;
    ctx.beginPath(); ctx.roundRect(-half, -half + 4, s, s - 4, 6); ctx.fill();
    // Overhanging box lid
    ctx.fillStyle = variant === 0 ? '#fb7185' : '#34d399';
    ctx.beginPath(); ctx.roundRect(-half - 2, -half, s + 4, 9, 4); ctx.fill();
    // Golden ribbon cross
    ctx.fillStyle = '#fde047';
    ctx.fillRect(-3.5, -half, 7, s);
    ctx.fillRect(-half, -1, s, 6);
    // Double-loop bow on top
    ctx.strokeStyle = '#fef08a';
    ctx.lineWidth = 2.6;
    ctx.beginPath(); ctx.ellipse(-6, -half - 3, 6, 3.8, -0.4, 0, Math.PI * 2); ctx.stroke();
    ctx.beginPath(); ctx.ellipse(6, -half - 3, 6, 3.8, 0.4, 0, Math.PI * 2); ctx.stroke();
  }

  function drawStarSprite(r, rot) {
    // Comet trail behind star
    const tr = ctx.createLinearGradient(0, -r * 2.4, 0, 0);
    tr.addColorStop(0, 'transparent');
    tr.addColorStop(1, 'rgba(253,224,71,0.45)');
    ctx.fillStyle = tr;
    ctx.beginPath();
    ctx.moveTo(-r * 0.45, 0); ctx.lineTo(r * 0.45, 0); ctx.lineTo(0, -r * 2.5); ctx.closePath();
    ctx.fill();
    ctx.fillStyle = 'rgba(250,204,21,0.26)';
    ctx.beginPath(); ctx.arc(0, 0, r + 7, 0, Math.PI * 2); ctx.fill();
    ctx.rotate(rot);
    ctx.fillStyle = '#fde047';
    ctx.beginPath();
    for (let k = 0; k < 16; k++) {
      const rad = k % 2 === 0 ? (k % 4 === 0 ? r * 1.12 : r * 0.82) : r * 0.36;
      const a = (k / 16) * Math.PI * 2;
      if (k === 0) ctx.moveTo(Math.cos(a) * rad, Math.sin(a) * rad);
      else ctx.lineTo(Math.cos(a) * rad, Math.sin(a) * rad);
    }
    ctx.closePath(); ctx.fill();
    ctx.fillStyle = '#ffffff';
    ctx.beginPath(); ctx.arc(0, 0, r * 0.32, 0, Math.PI * 2); ctx.fill();
  }

  function drawBellSprite(r, rot) {
    ctx.rotate(Math.sin(rot * 2.5) * 0.22);
    // Warm fever halo
    ctx.fillStyle = 'rgba(250,204,21,0.32)';
    ctx.beginPath(); ctx.arc(0, 0, r + 8, 0, Math.PI * 2); ctx.fill();
    // Bell body
    const bg = ctx.createLinearGradient(-r, -r, r, r);
    bg.addColorStop(0, '#fef08a'); bg.addColorStop(0.5, '#facc15'); bg.addColorStop(1, '#b45309');
    ctx.fillStyle = bg;
    ctx.beginPath();
    ctx.moveTo(0, -r * 0.78);
    ctx.bezierCurveTo(r * 0.65, -r * 0.75, r * 0.75, r * 0.15, r * 0.92, r * 0.52);
    ctx.lineTo(-r * 0.92, r * 0.52);
    ctx.bezierCurveTo(-r * 0.75, r * 0.15, -r * 0.65, -r * 0.75, 0, -r * 0.78);
    ctx.closePath();
    ctx.fill();
    // Clapper ball
    ctx.fillStyle = '#f59e0b';
    ctx.beginPath(); ctx.arc(0, r * 0.62, r * 0.26, 0, Math.PI * 2); ctx.fill();
    // Holly leaves & red berries on top
    ctx.fillStyle = '#10b981';
    ctx.beginPath(); ctx.ellipse(-7, -r * 0.78, 7, 3.5, -0.45, 0, Math.PI * 2); ctx.fill();
    ctx.beginPath(); ctx.ellipse(7, -r * 0.78, 7, 3.5, 0.45, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = '#ef4444';
    ctx.beginPath(); ctx.arc(-2.5, -r * 0.74, 3, 0, Math.PI * 2); ctx.arc(2.5, -r * 0.74, 3, 0, Math.PI * 2); ctx.fill();
  }

  function drawCoalSprite(r, rot) {
    ctx.rotate(rot * 0.7);
    // Jagged dark spiked charcoal chunk + smoldering red magma cracks
    ctx.fillStyle = 'rgba(239,68,68,0.22)';
    ctx.beginPath(); ctx.arc(0, 0, r + 4, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = '#1e293b';
    ctx.strokeStyle = '#ef4444';
    ctx.lineWidth = 2.2;
    ctx.beginPath();
    const verts = 9;
    for (let k = 0; k < verts; k++) {
      const rad = k % 2 === 0 ? r * 1.04 : r * 0.74;
      const a = (k / verts) * Math.PI * 2;
      if (k === 0) ctx.moveTo(Math.cos(a) * rad, Math.sin(a) * rad);
      else ctx.lineTo(Math.cos(a) * rad, Math.sin(a) * rad);
    }
    ctx.closePath();
    ctx.fill(); ctx.stroke();
    // Glowing magma crack lines
    ctx.strokeStyle = '#f97316';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.moveTo(-7, -5); ctx.lineTo(-1, 1); ctx.lineTo(7, -3);
    ctx.moveTo(-1, 1); ctx.lineTo(3, 8);
    ctx.stroke();
  }

  function frame(now) {
    if (!running) return;
    const dt = Math.min(0.033, Math.max(0.001, (now - lastTs) / 1000));
    lastTs = now;
    elapsed += dt;
    if (feverLeft > 0) feverLeft = Math.max(0, feverLeft - dt);
    if (shakeAmp > 0) shakeAmp = Math.max(0, shakeAmp - dt * 36);

    const timeLeft = duration - elapsed;
    const spawnInterval = feverLeft > 0 ? 0.27 : timeLeft <= 5 ? 0.30 : 0.40;
    spawnTimer += dt;
    if (spawnTimer >= spawnInterval) {
      spawnTimer -= spawnInterval;
      spawnItem();
    }

    ctx.save();
    if (shakeAmp > 0.2) {
      ctx.translate((Math.random() - 0.5) * shakeAmp, (Math.random() - 0.5) * shakeAmp);
    }

    // 1. Night Sky + Twinkling Stars + Crescent Moon + Aurora Ribbons
    ctx.fillStyle = feverLeft > 0 ? skyFever : skyNormal;
    ctx.fillRect(0, 0, W, H);

    for (let i = 0; i < stars.length; i++) {
      const st = stars[i];
      const a = 0.25 + 0.55 * (0.5 + 0.5 * Math.sin(elapsed * 2.6 + st.tw));
      ctx.fillStyle = `rgba(224,242,254,${a.toFixed(2)})`;
      ctx.fillRect(st.x, st.y, st.r * 1.8, st.r * 1.8);
    }

    // Soft crescent moon top-right
    const mx = W - 66, my = 56;
    ctx.fillStyle = 'rgba(254,249,195,0.16)';
    ctx.beginPath(); ctx.arc(mx, my, 32, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = '#fef9c3';
    ctx.beginPath(); ctx.arc(mx, my, 15, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = feverLeft > 0 ? '#0d1d30' : '#061124';
    ctx.beginPath(); ctx.arc(mx + 6, my - 3, 13, 0, Math.PI * 2); ctx.fill();

    // Flowing Northern Lights Aurora curtain
    for (let r = 0; r < 2; r++) {
      ctx.beginPath();
      const baseY = H * (0.24 + r * 0.13);
      ctx.moveTo(0, baseY);
      for (let x = 0; x <= W; x += 48) {
        const y = baseY + Math.sin(x * 0.011 + elapsed * (1.1 + r * 0.4) + r * 2) * 18;
        ctx.lineTo(x, y);
      }
      ctx.lineTo(W, baseY + 58);
      ctx.lineTo(0, baseY + 58);
      ctx.closePath();
      ctx.fillStyle = feverLeft > 0
        ? (r === 0 ? 'rgba(250,204,21,0.14)' : 'rgba(46,230,166,0.13)')
        : (r === 0 ? 'rgba(46,230,166,0.11)' : 'rgba(168,85,247,0.09)');
      ctx.fill();
    }

    // 2. Parallax Snow-Capped Pine Silhouettes & Cozy Horizon Snowdrift
    for (let i = 0; i < pines.length; i++) {
      const pn = pines[i];
      ctx.fillStyle = pn.layer === 0 ? 'rgba(7,18,34,0.72)' : 'rgba(4,12,24,0.9)';
      ctx.beginPath();
      ctx.moveTo(pn.x, H - pn.h - 14);
      ctx.lineTo(pn.x - pn.h * 0.44, H - 10);
      ctx.lineTo(pn.x + pn.h * 0.44, H - 10);
      ctx.closePath();
      ctx.fill();
    }
    // Snowy ground ridge + warm village cabin glow windows
    ctx.fillStyle = '#0c1f38';
    ctx.beginPath();
    ctx.moveTo(0, H);
    ctx.quadraticCurveTo(W * 0.25, H - 24, W * 0.5, H - 14);
    ctx.quadraticCurveTo(W * 0.78, H - 4, W, H - 22);
    ctx.lineTo(W, H);
    ctx.closePath();
    ctx.fill();
    ctx.fillStyle = 'rgba(253,224,71,0.75)';
    for (let i = 0; i < 4; i++) {
      ctx.fillRect(W * (0.16 + i * 0.22), H - 17, 5, 5);
    }

    // 3. Ambient Snowfall
    ctx.fillStyle = 'rgba(255,255,255,0.34)';
    for (let i = 0; i < bgFlakes.length; i++) {
      const fl = bgFlakes[i];
      fl.y += fl.sp * dt;
      fl.x = (fl.x + fl.drift * dt + W) % W;
      if (fl.y > H) fl.y -= H;
      ctx.beginPath(); ctx.arc(fl.x, fl.y, fl.r, 0, Math.PI * 2); ctx.fill();
    }

    // 4. Falling Interactive Sprites
    for (let i = items.length - 1; i >= 0; i--) {
      const it = items[i];
      it.y += it.speed * dt;
      it.x = Math.max(28, Math.min(W - 28, it.x + it.drift * dt));
      it.rot += it.rotSpd * dt;
      if (it.y > H + it.radius + 14) {
        if (it.kind !== 'coal') streak = 0;
        items.splice(i, 1);
        continue;
      }
      ctx.save();
      ctx.translate(it.x, it.y);
      if (it.kind === 'snow') drawSnowflakeSprite(it.radius, it.rot);
      else if (it.kind === 'gift') drawGiftSprite(it.radius, it.rot, it.variant);
      else if (it.kind === 'star') drawStarSprite(it.radius, it.rot);
      else if (it.kind === 'bell') drawBellSprite(it.radius, it.rot);
      else drawCoalSprite(it.radius, it.rot);
      ctx.restore();
    }

    // 5. Ice Blade Swipe Trail
    for (let i = bladeTrail.length - 1; i >= 0; i--) {
      bladeTrail[i].life += dt * 4.5;
      if (bladeTrail[i].life >= 1) bladeTrail.splice(i, 1);
    }
    if (bladeTrail.length >= 2) {
      ctx.lineCap = 'round';
      for (let i = 1; i < bladeTrail.length; i++) {
        const a = Math.max(0, 1 - bladeTrail[i].life);
        ctx.strokeStyle = feverLeft > 0 ? `rgba(253,224,71,${(a * 0.85).toFixed(2)})` : `rgba(125,211,252,${(a * 0.85).toFixed(2)})`;
        ctx.lineWidth = Math.max(1.5, a * 7);
        ctx.beginPath();
        ctx.moveTo(bladeTrail[i - 1].x, bladeTrail[i - 1].y);
        ctx.lineTo(bladeTrail[i].x, bladeTrail[i].y);
        ctx.stroke();
      }
    }

    // 6. Crystal Shatter Shards with Gravity
    for (let i = shards.length - 1; i >= 0; i--) {
      const sh = shards[i];
      sh.life += dt * 2.1;
      sh.x += sh.vx * dt;
      sh.y += sh.vy * dt;
      sh.vy += 320 * dt;
      if (sh.life >= 1) { shards.splice(i, 1); continue; }
      ctx.globalAlpha = 1 - sh.life;
      ctx.fillStyle = sh.col;
      ctx.save();
      ctx.translate(sh.x, sh.y);
      ctx.rotate(sh.life * 6);
      ctx.fillRect(-sh.r * 0.6, -sh.r * 0.6, sh.r * 1.2, sh.r * 1.2);
      ctx.restore();
    }
    ctx.globalAlpha = 1;

    // 7. Floating Score Popups
    ctx.font = '800 16px "Segoe UI", sans-serif';
    ctx.textAlign = 'center';
    for (let i = popups.length - 1; i >= 0; i--) {
      const po = popups[i];
      po.life += dt * 1.9;
      if (po.life >= 1) { popups.splice(i, 1); continue; }
      const alpha = 1 - po.life;
      ctx.strokeStyle = po.col;
      ctx.globalAlpha = alpha * 0.55;
      ctx.lineWidth = 2;
      ctx.beginPath(); ctx.arc(po.x, po.y, 10 + po.life * 28, 0, Math.PI * 2); ctx.stroke();
      ctx.globalAlpha = alpha;
      ctx.fillStyle = po.col;
      ctx.fillText(po.txt, po.x, po.y - po.life * 38);
    }
    ctx.globalAlpha = 1;
    ctx.restore();

    pushHud();

    if (elapsed >= duration) {
      cleanup();
      onComplete?.({ earned: Math.max(4, score), maxCombo });
      return;
    }
    rafId = requestAnimationFrame(frame);
  }

  function cleanup() {
    running = false;
    if (rafId) cancelAnimationFrame(rafId);
    canvas.removeEventListener('pointerdown', onPointerDown);
    canvas.removeEventListener('pointermove', onPointerMove);
    window.removeEventListener('pointerup', onPointerUp);
  }

  activeGameStop = cleanup;
  spawnItem();
  rafId = requestAnimationFrame(frame);
}
