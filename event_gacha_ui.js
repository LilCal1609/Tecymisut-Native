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
            ['XMAS', t(`Tết 2027 (${xmasCount})`, `Tet 2027 (${xmasCount})`)],
            ['FX', t(`Hiệu ứng Tết (${fxCount})`, `Tet VFX (${fxCount})`)],
            ['FONT', t(`Font Tết (${fontCount})`, `Tet Fonts (${fontCount})`)],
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
            <div class="gumball-showcase-lbl">${t('ĐỘC QUYỀN TẾT ĐINH MÙI 2027 · LIMIT', 'TET 2027 EXCLUSIVE · LIMIT')}</div>
            <div style="margin:6px 0 4px">${renderStyledName({ text: p.name, effectId: 'TET_GACHA_FX_FIREWORK_KING', fontId: 'TET_GACHA_FONT_ONG_DO', sizePx: 25 })}</div>
            <div>${renderStyledName({ text: p.name, effectId: 'TET_GACHA_FX_IMPERIAL_LACQUER', fontId: 'TET_GACHA_FONT_AN_TRIEN', sizePx: 20 })}</div>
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
          <span class="xmas-hud-center"><strong id="xmas-g-score">0 Lì Xì</strong> <em id="xmas-g-combo" class="xmas-hud-combo">×1</em></span>
          <span class="xmas-hud-item"><em class="xmas-hud-lbl">${t('Kỷ lục', 'Best')}</em> <strong>${Number(eco.eventBestScore || 0)} Lì Xì</strong></span>
        </div>
        <div class="xmas-canvas-wrap">
          <canvas id="xmas-game-canvas" class="xmas-game-canvas" width="760" height="390"></canvas>
          <div class="xmas-game-overlay" id="xmas-game-overlay">
            <div class="xmas-start-clean">
              <div class="xmas-start-ico" style="color:#E5B85B">
                <svg viewBox="0 0 24 24" width="30" height="30" fill="currentColor" aria-hidden="true">
                  <circle cx="12" cy="5.5" r="3.4"/><circle cx="18.2" cy="10" r="3.4"/><circle cx="15.8" cy="17.2" r="3.4"/><circle cx="8.2" cy="17.2" r="3.4"/><circle cx="5.8" cy="10" r="3.4"/><circle cx="12" cy="12" r="2.2" fill="#C8281E"/>
                </svg>
              </div>
              <div class="xmas-start-title">${t('Đêm Giao Thừa · Kích Pháo Hoa', 'Lunar Eve · Firework Rhythm')}</div>
              <div class="xmas-start-legend">${t('Canh vòng vàng thu sát lõi rồi chạm đúng nhịp để nổ pháo hoa HOÀN HẢO!', 'Tap when the golden timing ring kisses the core for a PERFECT firework bloom!')}</div>
              <div class="track-sub" style="font-size:11.5px;margin-top:4px;color:#E5B85B">${t('Pháo Đỏ +6 · Lồng Đèn Vàng +10 · Pháo Fever ×2 (+3s) · Tránh dấu × (-4)', 'Crimson Orb +6 · Gold Lantern +10 · Fever ×2 (+3s) · Avoid × (-4)')}</div>
              ${lastRun ? `
                <div class="xmas-last-inline">
                  ${t(`Ván trước: +${lastRun.earned} Bao Lì Xì (Combo ×${lastRun.maxCombo})`, `Last run: +${lastRun.earned} Envelopes (Max ×${lastRun.maxCombo})`)}
                </div>` : ''}
              <div class="row" style="justify-content:center;gap:8px;margin-top:14px">
                <button class="pill-btn primary" id="xmas-start-game" ${tickets < 1 ? 'disabled' : ''}>
                  ${tickets >= 1
                    ? t('Bắt đầu · -1 Vé', 'Start · -1 Ticket')
                    : t('Hết Vé Tết', 'No Tickets Left')}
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
                : `<button class="pill-btn sm ${snowballs >= item.snowballCost ? 'primary' : ''}" style="width:100%;justify-content:center" data-xmas-redeem="${esc(item.id)}">${item.snowballCost} Lì Xì</button>`}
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
              <h2 style="margin:0;font-size:19px;font-weight:700;letter-spacing:-0.02em;color:#F4ECE0">${t('Tết Đinh Mùi 2027', 'Tet 2027')}</h2>
              <span class="limit-pill mini">LIMIT</span>
            </div>
          </div>
        </div>
        <div class="xmas-wallet">
          <span style="color:#E5B85B"><strong>${snowballs.toLocaleString()}</strong> Lì Xì</span>
          <span class="xmas-wallet-sep">·</span>
          <span>${t('Vé', 'Tickets')} <strong>${tickets}</strong></span>
        </div>
      </div>

      <div class="xmas-tabs">
        <button class="xmas-tab ${sub === 'game' ? 'active' : ''}" data-xmastab="game">${t('Kích Pháo Hoa', 'Firework Rhythm')}</button>
        <button class="xmas-tab ${sub === 'gacha' ? 'active' : ''}" data-xmastab="gacha">${t('Máy Quay Tết', 'Lucky Gacha')}</button>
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
  const capsulePalette = ['#C8281E', '#E5B85B', '#FDA4AF', '#10B981', '#D97706', '#FDF3D7', '#DC2626', '#F59E0B'];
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

    // Subtle warm lacquer radial backdrop behind machine
    const bg = ctx.createRadialGradient(domeCx, 175, 20, domeCx, 185, 190);
    bg.addColorStop(0, 'rgba(229, 184, 91, 0.16)');
    bg.addColorStop(0.65, 'rgba(200, 40, 30, 0.10)');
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

    // Subtle drifting golden apricot petals inside glass
    ctx.fillStyle = 'rgba(229,184,91,0.62)';
    for (let i = 0; i < 10; i++) {
      const fx = domeCx - 64 + ((i * 37) % 128);
      const fy = domeCy - 72 + ((t * 18 + i * 21) % 70);
      ctx.beginPath(); ctx.ellipse(fx, fy, 2.4, 1.4, i, 0, Math.PI * 2); ctx.fill();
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
// BRAND-NEW 60FPS TET 2027 SPATIAL TIMING-RING FIREWORK RHYTHM MINI-GAME
// (Shrinking Golden Approach Rings · PERFECT Chrysanthemum Firework Blooms
//  Múa Lân FEVER ×2 (+3s) · Zero Falling-Sprite Cliché)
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
  skyNormal.addColorStop(0, '#100608');
  skyNormal.addColorStop(0.55, '#1E0B0E');
  skyNormal.addColorStop(1, '#2A1012');

  const skyFever = ctx.createLinearGradient(0, 0, 0, H);
  skyFever.addColorStop(0, '#280B0D');
  skyFever.addColorStop(0.5, '#471612');
  skyFever.addColorStop(1, '#3E2610');

  let duration = 25;
  let score = 0;
  let streak = 0;
  let maxCombo = 1;
  let elapsed = 0;
  let feverLeft = 0;
  let shakeAmp = 0;
  let spawnTimer = 0.65;
  let running = true;
  let lastTs = performance.now();
  let rafId = 0;
  let hudTime = -1, hudScore = -1, hudCombo = '';

  const targets = [];
  const popups = [];
  const shards = [];

  function currentMult() {
    if (feverLeft > 0) return 2;
    return streak >= 6 ? 2 : 1;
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

  function spawnTarget() {
    if (targets.length >= 6) return;
    const r = Math.random();
    const isFever = feverLeft > 0;
    let kind = 'normal', dur = 1.48;
    if (r < 0.11 && !isFever) { kind = 'fever'; dur = 1.35; }
    else if (r < 0.34) { kind = 'gold'; dur = 1.28; }
    else if (r < 0.52 && !isFever) { kind = 'dud'; dur = 1.55; }

    let x = W * (0.14 + Math.random() * 0.72);
    let y = H * (0.20 + Math.random() * 0.56);
    for (let a = 0; a < 6; a++) {
      const cx = W * (0.14 + Math.random() * 0.72);
      const cy = H * (0.20 + Math.random() * 0.56);
      if (targets.every((t) => Math.hypot(t.x - cx, t.y - cy) > 96)) { x = cx; y = cy; break; }
    }
    targets.push({ kind, x, y, age: 0, duration: dur, pulse: 0 });
  }

  function spawnBloom(x, y, colors, count = 14, boost = 1) {
    for (let i = 0; i < count; i++) {
      const a = (i / count) * Math.PI * 2 + Math.random() * 0.25;
      const spd = (80 + Math.random() * 145) * boost;
      shards.push({
        x, y,
        vx: Math.cos(a) * spd,
        vy: Math.sin(a) * spd - 25,
        r: 2.8 + Math.random() * 3.2,
        col: colors[i % colors.length],
        life: 0,
      });
    }
  }

  function onPointerDown(e) {
    if (!running) return;
    const rect = canvas.getBoundingClientRect();
    const px = ((e.clientX - rect.left) / rect.width) * W;
    const py = ((e.clientY - rect.top) / rect.height) * H;
    let bestIdx = -1, bestDist = 56;
    for (let i = targets.length - 1; i >= 0; i--) {
      const d = Math.hypot(px - targets[i].x, py - targets[i].y);
      if (d <= bestDist) { bestDist = d; bestIdx = i; }
    }
    if (bestIdx < 0) return;
    const it = targets.splice(bestIdx, 1)[0];
    const p = it.age / it.duration;
    if (it.kind === 'dud') {
      score = Math.max(0, score - 4);
      streak = 0;
      shakeAmp = 8;
      spawnBloom(it.x, it.y, ['#EF4444', '#475569', '#F97316'], 10, 0.8);
      popups.push({ x: it.x, y: it.y, txt: 'PHÁO XỊT -4', col: '#F87171', life: 0, big: false });
    } else if (it.kind === 'fever') {
      feverLeft = 4.6;
      duration += 3;
      streak += 2;
      score += 10;
      maxCombo = 2;
      shakeAmp = 6;
      spawnBloom(it.x, it.y, ['#FDF3D7', '#E5B85B', '#C8281E', '#F59E0B'], 22, 1.25);
      popups.push({ x: it.x, y: it.y, txt: 'FEVER ×2! +3s', col: '#FDF3D7', life: 0, big: true });
    } else {
      const isPerfect = p >= 0.70 && p <= 0.98;
      const isGood = p >= 0.45 && p <= 1.05;
      const base = it.kind === 'gold' ? (isPerfect ? 10 : isGood ? 5 : 2) : (isPerfect ? 6 : isGood ? 3 : 1);
      const mult = currentMult();
      const gain = base * mult;
      score += gain;
      if (isGood) { streak += 1; if (mult > maxCombo) maxCombo = mult; } else { streak = 0; }
      const pal = it.kind === 'gold' ? ['#FDF3D7', '#E5B85B', '#F59E0B'] : ['#C8281E', '#E5B85B', '#FDA4AF', '#FDF3D7'];
      spawnBloom(it.x, it.y, pal, isPerfect ? 18 : 10, isPerfect ? 1.15 : 0.85);
      popups.push({
        x: it.x, y: it.y,
        txt: isPerfect ? `HOÀN HẢO +${gain}` : isGood ? `CHUẨN +${gain}` : `SỚM +${gain}`,
        col: isPerfect ? '#FDF3D7' : isGood ? '#E5B85B' : '#D6C7B2',
        life: 0,
        big: isPerfect,
      });
    }
    pushHud();
  }

  canvas.addEventListener('pointerdown', onPointerDown, { passive: true });
  pushHud(true);

  function frame(now) {
    if (!running) return;
    const dt = Math.min(0.033, Math.max(0.001, (now - lastTs) / 1000));
    lastTs = now;
    elapsed += dt;
    if (feverLeft > 0) feverLeft = Math.max(0, feverLeft - dt);
    if (shakeAmp > 0) shakeAmp = Math.max(0, shakeAmp - dt * 36);

    const timeLeft = duration - elapsed;
    const interval = feverLeft > 0 ? 0.44 : timeLeft <= 6 ? 0.50 : 0.66;
    spawnTimer += dt;
    if (spawnTimer >= interval) { spawnTimer = 0; spawnTarget(); }

    ctx.save();
    if (shakeAmp > 0.2) ctx.translate((Math.random() - 0.5) * shakeAmp, (Math.random() - 0.5) * shakeAmp);

    ctx.fillStyle = feverLeft > 0 ? skyFever : skyNormal;
    ctx.fillRect(0, 0, W, H);

    // Warm horizon glow + Pagoda rooftop silhouette
    const hg = ctx.createRadialGradient(W * 0.5, H * 0.9, 10, W * 0.5, H * 0.9, W * 0.55);
    hg.addColorStop(0, 'rgba(229,184,91,0.18)'); hg.addColorStop(1, 'transparent');
    ctx.fillStyle = hg; ctx.fillRect(0, 0, W, H);
    ctx.fillStyle = 'rgba(11,4,5,0.88)';
    ctx.beginPath();
    ctx.moveTo(0, H); ctx.lineTo(0, H - 22); ctx.lineTo(W * 0.22, H - 36); ctx.lineTo(W * 0.42, H - 20);
    ctx.lineTo(W * 0.66, H - 44); ctx.lineTo(W * 0.86, H - 22); ctx.lineTo(W, H - 28); ctx.lineTo(W, H);
    ctx.closePath(); ctx.fill();

    // Update & Draw Timing-Ring Firework Orbs
    const coreR = 23;
    for (let i = targets.length - 1; i >= 0; i--) {
      const it = targets[i];
      it.age += dt;
      it.pulse += dt * 4;
      if (it.age >= it.duration * 1.08) {
        if (it.kind !== 'dud') streak = 0;
        targets.splice(i, 1);
        continue;
      }
      const p = Math.min(1.08, it.age / it.duration);
      const ringR = coreR * (2.65 - 1.65 * Math.min(1, p));
      const sweet = p >= 0.70 && p <= 0.98;
      ctx.save();
      ctx.translate(it.x, it.y);
      if (it.kind === 'normal') {
        ctx.strokeStyle = sweet ? '#FDF3D7' : 'rgba(229,184,91,0.75)';
        ctx.lineWidth = sweet ? 3.4 : 2.2;
        ctx.beginPath(); ctx.arc(0, 0, ringR, 0, Math.PI * 2); ctx.stroke();
        ctx.fillStyle = 'rgba(200,40,30,0.22)'; ctx.beginPath(); ctx.arc(0, 0, coreR + 6, 0, Math.PI * 2); ctx.fill();
        ctx.fillStyle = '#C8281E'; ctx.beginPath(); ctx.arc(0, 0, coreR, 0, Math.PI * 2); ctx.fill();
        ctx.strokeStyle = '#E5B85B'; ctx.lineWidth = 2; ctx.stroke();
        ctx.fillStyle = '#FDF3D7'; ctx.beginPath(); ctx.arc(0, 0, 4.5, 0, Math.PI * 2); ctx.fill();
      } else if (it.kind === 'gold') {
        ctx.strokeStyle = sweet ? '#FFFFFF' : 'rgba(250,204,21,0.85)';
        ctx.lineWidth = sweet ? 3.8 : 2.4;
        ctx.beginPath(); ctx.arc(0, 0, ringR, 0, Math.PI * 2); ctx.stroke();
        const gg = ctx.createRadialGradient(-4, -4, 2, 0, 0, coreR);
        gg.addColorStop(0, '#FDF3D7'); gg.addColorStop(0.55, '#E5B85B'); gg.addColorStop(1, '#B45309');
        ctx.fillStyle = gg; ctx.beginPath(); ctx.arc(0, 0, coreR, 0, Math.PI * 2); ctx.fill();
        ctx.fillStyle = '#C8281E'; ctx.beginPath(); ctx.arc(0, 0, 6, 0, Math.PI * 2); ctx.fill();
      } else if (it.kind === 'fever') {
        ctx.strokeStyle = '#FDF3D7'; ctx.lineWidth = 3.5;
        ctx.beginPath(); ctx.arc(0, 0, ringR, 0, Math.PI * 2); ctx.stroke();
        ctx.fillStyle = 'rgba(229,184,91,0.28)'; ctx.beginPath(); ctx.arc(0, 0, coreR + 9, 0, Math.PI * 2); ctx.fill();
        ctx.rotate(it.pulse * 0.8);
        ctx.strokeStyle = '#E5B85B'; ctx.lineWidth = 2.8; ctx.lineCap = 'round';
        for (let k = 0; k < 8; k++) {
          const a = (k * Math.PI) / 4;
          ctx.beginPath(); ctx.moveTo(0, 0); ctx.lineTo(Math.cos(a) * coreR, Math.sin(a) * coreR); ctx.stroke();
        }
        ctx.fillStyle = '#C8281E'; ctx.beginPath(); ctx.arc(0, 0, coreR * 0.45, 0, Math.PI * 2); ctx.fill();
      } else {
        ctx.strokeStyle = 'rgba(239,68,68,0.65)'; ctx.lineWidth = 2;
        ctx.beginPath(); ctx.arc(0, 0, ringR, 0, Math.PI * 2); ctx.stroke();
        ctx.fillStyle = '#1F242D'; ctx.beginPath(); ctx.arc(0, 0, coreR, 0, Math.PI * 2); ctx.fill();
        ctx.strokeStyle = '#EF4444'; ctx.lineWidth = 2.2; ctx.stroke();
        ctx.lineWidth = 2.6; ctx.lineCap = 'round';
        ctx.beginPath(); ctx.moveTo(-8, -8); ctx.lineTo(8, 8); ctx.moveTo(8, -8); ctx.lineTo(-8, 8); ctx.stroke();
      }
      ctx.restore();
    }

    // Chrysanthemum Firework Bloom Sparks
    for (let i = shards.length - 1; i >= 0; i--) {
      const sh = shards[i];
      sh.life += dt * 1.85;
      sh.x += sh.vx * dt;
      sh.y += sh.vy * dt;
      sh.vy += 200 * dt;
      if (sh.life >= 1) { shards.splice(i, 1); continue; }
      ctx.globalAlpha = 1 - sh.life;
      ctx.fillStyle = sh.col;
      ctx.beginPath(); ctx.arc(sh.x, sh.y, sh.r * (1 - sh.life * 0.4), 0, Math.PI * 2); ctx.fill();
    }
    ctx.globalAlpha = 1;

    // Popups + Shockwave rings
    ctx.font = '800 15px "Segoe UI", sans-serif';
    ctx.textAlign = 'center';
    for (let i = popups.length - 1; i >= 0; i--) {
      const po = popups[i];
      po.life += dt * 1.85;
      if (po.life >= 1) { popups.splice(i, 1); continue; }
      const alpha = 1 - po.life;
      ctx.strokeStyle = po.col;
      ctx.globalAlpha = alpha * 0.65;
      ctx.lineWidth = po.big ? 2.8 : 2;
      ctx.beginPath(); ctx.arc(po.x, po.y, 12 + po.life * (po.big ? 48 : 30), 0, Math.PI * 2); ctx.stroke();
      ctx.globalAlpha = alpha;
      ctx.fillStyle = po.col;
      ctx.fillText(po.txt, po.x, po.y - 16 - po.life * 30);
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
  }

  activeGameStop = cleanup;
  spawnTarget();
  rafId = requestAnimationFrame(frame);
}
