// Tecymisut Windows & Web — AAA 60fps Rigged Avatar Frame (ALL 45 Art Frames), Multi-Layer Card VFX (ALL 31 Cards) & Cinematic Flex Engine (v1.2.37)
import {
  EXPANDED_FRAME_RIGS,
  EXPANDED_CARD_EFFECTS,
  drawExpandedRiggedFrame,
  drawExpandedAaaCard,
} from './vfx_aaa_expanded.js';
import { mountPeakFrameCanvases } from './peak_frames.js';

export const AAA_RIGGED_FRAMES = new Set([
  'ABYSSAL_DEMON',
  'HADES_FLAME',
  'PHANTOM_REAPER',
  'SHARK_FANG',
  'THUNDER_GOD',
  'FROST_KITSUNE',
  'NEON_NEKO',
  'RONIN_BLADE',
  'SAKURA_SHRINE',
  ...Object.keys(EXPANDED_FRAME_RIGS),
]);

export const AAA_BADGE_FRAMES = new Set([...AAA_RIGGED_FRAMES, 'ETERNAL_SOVEREIGN']);

export const AAA_CARD_EFFECTS = new Set([
  'CARD_SAKURA_STORM',
  'CARD_INFERNO_EMBERS',
  'CARD_THUNDER_STORM',
  'CARD_KATANA_SLASH',
  'CARD_FROST_BLIZZARD',
  'CARD_CYBER_MATRIX',
  ...EXPANDED_CARD_EFFECTS,
]);

const FRAME_SRC = {
  ABYSSAL_DEMON: './assets/frames/frame_abyssal_demon.webp',
  HADES_FLAME: './assets/frames/frame_hades_flame.webp',
  PHANTOM_REAPER: './assets/frames/frame_phantom_reaper.webp',
  SHARK_FANG: './assets/frames/frame_shark_fang.webp',
  THUNDER_GOD: './assets/frames/frame_thunder_god.webp',
  FROST_KITSUNE: './assets/frames/frame_frost_kitsune.webp',
  NEON_NEKO: './assets/frames/frame_v2_02_neon_neko.webp',
  RONIN_BLADE: './assets/frames/frame_v2_03_ronin_blade.webp',
  SAKURA_SHRINE: './assets/frames/frame_sakura_shrine.webp',
  SAKURA_TREE: './assets/card_vfx_sakura_tree.webp',
  ...Object.fromEntries(Object.entries(EXPANDED_FRAME_RIGS).map(([k, v]) => [k, v.src])),
};

const IMG_CACHE = new Map();
const SPLIT_CACHE = new Map();
const FLEX_STARTED = new Map(); // key "theme:nonce" -> startMs

function setBounded(map, key, val, maxEntries) {
  if (map.has(key)) map.delete(key);
  map.set(key, val);
  while (map.size > maxEntries) {
    const firstKey = map.keys().next().value;
    if (firstKey !== undefined) map.delete(firstKey); else break;
  }
}

function smoothstep(e0, e1, x) {
  const t = Math.max(0, Math.min(1, (x - e0) / (e1 - e0)));
  return t * t * (3 - 2 * t);
}

function getAssetImage(key) {
  const src = FRAME_SRC[key];
  if (!src) return null;
  let entry = IMG_CACHE.get(key);
  if (!entry) {
    const img = new Image();
    entry = { img, ready: false };
    img.onload = () => {
      entry.ready = true;
      if (key === 'ABYSSAL_DEMON' || key === 'HADES_FLAME' || key === 'PHANTOM_REAPER') {
        buildSplitFireLayers(key, img);
      }
    };
    img.src = src;
    setBounded(IMG_CACHE, key, entry, 64);
  }
  return entry.ready ? entry.img : null;
}

function buildSplitFireLayers(frameId, img) {
  if (SPLIT_CACHE.has(frameId)) return SPLIT_CACHE.get(frameId);
  const W = img.naturalWidth;
  const H = img.naturalHeight;
  if (!W || !H) return null;
  const cSrc = document.createElement('canvas');
  cSrc.width = W;
  cSrc.height = H;
  const sCtx = cSrc.getContext('2d');
  sCtx.drawImage(img, 0, 0);
  const src = sCtx.getImageData(0, 0, W, H);

  const cStatic = document.createElement('canvas');
  cStatic.width = W;
  cStatic.height = H;
  const cFire = document.createElement('canvas');
  cFire.width = W;
  cFire.height = H;
  const stCtx = cStatic.getContext('2d');
  const fiCtx = cFire.getContext('2d');
  const stData = stCtx.createImageData(W, H);
  const fiData = fiCtx.createImageData(W, H);

  // Exact 7-point horn polygon mask so both Abyssal Demon horns stay 100% rigid
  let hornData = null;
  if (frameId === 'ABYSSAL_DEMON') {
    const cHorn = document.createElement('canvas');
    cHorn.width = W;
    cHorn.height = H;
    const hCtx = cHorn.getContext('2d');
    const pts = [[0.120, 0.038], [0.048, 0.136], [0.106, 0.262], [0.224, 0.340], [0.260, 0.296], [0.168, 0.220], [0.130, 0.140]];
    hCtx.fillStyle = '#fff';
    for (const mirror of [false, true]) {
      hCtx.beginPath();
      pts.forEach(([px, py], i) => {
        const vx = (mirror ? (1 - px) : px) * W;
        const vy = py * H;
        if (i === 0) hCtx.moveTo(vx, vy); else hCtx.lineTo(vx, vy);
      });
      hCtx.closePath();
      hCtx.fill();
    }
    hornData = hCtx.getImageData(0, 0, W, H).data;
  }

  for (let y = 0; y < H; y++) {
    const ny = y / H;
    const dy = ny - 0.5;
    for (let x = 0; x < W; x++) {
      const nx = x / W;
      const dx = nx - 0.5;
      const idx = (y * W + x) * 4;
      const a = src.data[idx + 3];
      if (a === 0) continue;
      const dist = Math.hypot(dx, dy);
      let fm = smoothstep(0.338, 0.368, dist) * (1 - smoothstep(0.68, 0.76, ny));
      if (hornData && hornData[idx + 3] > 0) fm *= (1 - hornData[idx + 3] / 255);
      const inLowerJaw = (ny >= 0.924 && ny <= 0.988 && nx >= 0.456 && nx <= 0.544);
      for (let c = 0; c < 3; c++) {
        stData.data[idx + c] = src.data[idx + c];
        fiData.data[idx + c] = src.data[idx + c];
      }
      stData.data[idx + 3] = inLowerJaw ? 0 : Math.round(a * (1 - fm * 0.92));
      fiData.data[idx + 3] = Math.round(a * fm);
    }
  }
  stCtx.putImageData(stData, 0, 0);
  fiCtx.putImageData(fiData, 0, 0);
  const res = { rigid: cStatic, fire: cFire };
  setBounded(SPLIT_CACHE, frameId, res, 48);
  return res;
}

function drawTexturedTriangle(ctx, img, sx0, sy0, sx1, sy1, sx2, sy2, dx0, dy0, dx1, dy1, dx2, dy2) {
  // Expand clip vertices by 0.65px outward from centroid to prevent anti-aliased hairline seams
  const cx = (dx0 + dx1 + dx2) / 3;
  const cy = (dy0 + dy1 + dy2) / 3;
  const padPt = (x, y) => {
    const vx = x - cx;
    const vy = y - cy;
    const len = Math.hypot(vx, vy) || 1;
    return [x + (vx / len) * 0.65, y + (vy / len) * 0.65];
  };
  const [c0x, c0y] = padPt(dx0, dy0);
  const [c1x, c1y] = padPt(dx1, dy1);
  const [c2x, c2y] = padPt(dx2, dy2);

  ctx.save();
  ctx.beginPath();
  ctx.moveTo(c0x, c0y);
  ctx.lineTo(c1x, c1y);
  ctx.lineTo(c2x, c2y);
  ctx.closePath();
  ctx.clip();
  const denom = (sx0 * (sy1 - sy2) - sy0 * (sx1 - sx2) + sx1 * sy2 - sx2 * sy1);
  if (Math.abs(denom) > 1e-4) {
    const m11 = (dx0 * (sy1 - sy2) - sy0 * (dx1 - dx2) + dx1 * sy2 - dx2 * sy1) / denom;
    const m12 = (sx0 * (dx1 - dx2) - dx0 * (sx1 - sx2) + sx1 * dx2 - sx2 * dx1) / denom;
    const m21 = (dy0 * (sy1 - sy2) - sy0 * (dy1 - dy2) + dy1 * sy2 - dy2 * sy1) / denom;
    const m22 = (sx0 * (dy1 - dy2) - dy0 * (sx1 - sx2) + sx1 * dy2 - sx2 * dy1) / denom;
    const mdx = (sx0 * (sy1 * dx2 - sy2 * dx1) - sy0 * (sx1 * dx2 - sx2 * dx1) + (sx1 * sy2 - sx2 * sy1) * dx0) / denom;
    const mdy = (sx0 * (sy1 * dy2 - sy2 * dy1) - sy0 * (sx1 * dy2 - sx2 * dy1) + (sx1 * sy2 - sx2 * sy1) * dy0) / denom;
    ctx.transform(m11, m21, m12, m22, mdx, mdy);
    ctx.drawImage(img, 0, 0);
  }
  ctx.restore();
}

function drawElasticMesh(ctx, img, padX, padY, fw, fh, cols, rows, deformFn) {
  const sw = img.naturalWidth || img.width;
  const sh = img.naturalHeight || img.height;
  if (!sw || !sh) return;
  const pts = [];
  for (let r = 0; r <= rows; r++) {
    const row = [];
    const v = r / rows;
    for (let c = 0; c <= cols; c++) {
      const u = c / cols;
      const [ox, oy] = deformFn(u, v);
      row.push([u * sw, v * sh, padX + (u + ox) * fw, padY + (v + oy) * fh]);
    }
    pts.push(row);
  }
  for (let r = 0; r < rows; r++) {
    for (let c = 0; c < cols; c++) {
      const a = pts[r][c];
      const b = pts[r][c + 1];
      const d = pts[r + 1][c];
      const e = pts[r + 1][c + 1];
      drawTexturedTriangle(ctx, img, a[0], a[1], b[0], b[1], e[0], e[1], a[2], a[3], b[2], b[3], e[2], e[3]);
      drawTexturedTriangle(ctx, img, a[0], a[1], e[0], e[1], d[0], d[1], a[2], a[3], e[2], e[3], d[2], d[3]);
    }
  }
}

function drawFourStar(ctx, x, y, r, color) {
  if (r <= 0.4) return;
  ctx.save();
  ctx.fillStyle = color;
  ctx.beginPath();
  ctx.moveTo(x, y - r);
  ctx.quadraticCurveTo(x + r * 0.14, y - r * 0.14, x + r, y);
  ctx.quadraticCurveTo(x + r * 0.14, y + r * 0.14, x, y + r);
  ctx.quadraticCurveTo(x - r * 0.14, y + r * 0.14, x - r, y);
  ctx.quadraticCurveTo(x - r * 0.14, y - r * 0.14, x, y - r);
  ctx.closePath();
  ctx.fill();
  ctx.restore();
}

function drawLightningBolt(ctx, x1, y1, x2, y2, displace, depth, seed, color, width) {
  if (depth <= 0) {
    ctx.beginPath();
    ctx.moveTo(x1, y1);
    ctx.lineTo(x2, y2);
    ctx.strokeStyle = color;
    ctx.lineWidth = width;
    ctx.lineCap = 'round';
    ctx.stroke();
    return;
  }
  const j1 = Math.sin(seed * 12.9898 + depth * 78.233);
  const j2 = Math.cos(seed * 41.1357 + depth * 19.713);
  const mx = (x1 + x2) * 0.5 + j1 * displace * 0.5;
  const my = (y1 + y2) * 0.5 + j2 * displace * 0.5;
  drawLightningBolt(ctx, x1, y1, mx, my, displace * 0.56, depth - 1, seed * 3 + 1, color, width);
  drawLightningBolt(ctx, mx, my, x2, y2, displace * 0.56, depth - 1, seed * 3 + 2, color, width);
  if (depth >= 2 && Math.abs(j1) > 0.35) {
    const bx = mx + j2 * displace * 0.85;
    const by = my + Math.abs(j1) * displace * 0.72;
    drawLightningBolt(ctx, mx, my, bx, by, displace * 0.42, depth - 2, seed * 5 + 7, color, width * 0.55);
  }
}

// ---- 1. RIGGED AVATAR FRAME OVERLAY RENDERER (drawn cleanly above .af-inner at high internal res) ----
function drawRiggedFrame(ctx, W, H, frameId, tSec) {
  ctx.setTransform(1, 0, 0, 1, 0, 0);
  ctx.clearRect(0, 0, W, H);
  const img = getAssetImage(frameId);
  if (!img) return;
  const pad = W * 0.08;
  const fw = W - pad * 2;
  const fh = H - pad * 2;
  const cx = W * 0.5;
  const cy = H * 0.5;
  const pulse = 0.5 + 0.5 * Math.sin(tSec * 3.8);

  if (frameId === 'ABYSSAL_DEMON' || frameId === 'HADES_FLAME' || frameId === 'PHANTOM_REAPER') {
    const layers = SPLIT_CACHE.get(frameId) || buildSplitFireLayers(frameId, img);
    const sw = img.naturalWidth;
    const sh = img.naturalHeight;
    const isRed = frameId === 'ABYSSAL_DEMON';
    const isBlue = frameId === 'HADES_FLAME';
    const flameCore = isRed ? '#fff3b0' : isBlue ? '#e0faff' : '#f5d0fe';
    const flameMid = isRed ? '#ff5722' : isBlue ? '#00e5ff' : '#c084fc';

    const cycle = (tSec * 0.56) % 1;
    let jawOpen = 0;
    if (cycle < 0.36) jawOpen = Math.sin((cycle / 0.36) * Math.PI * 0.5);
    else if (cycle < 0.58) jawOpen = 1.0 + Math.sin(tSec * 36) * 0.04;
    else if (cycle < 0.76) jawOpen = Math.cos(((cycle - 0.58) / 0.18) * Math.PI * 0.5);
    const jawDrop = jawOpen * fh * 0.036;

    if (layers) {
      drawElasticMesh(ctx, layers.fire, pad, pad, fw, fh, 10, 10, (u, v) => {
        const d = Math.hypot(u - 0.5, v - 0.5);
        const w = smoothstep(0.35, 0.49, d) * (1 - smoothstep(0.68, 0.76, v));
        const ox = (Math.sin(v * 18 + tSec * 7.2) * 0.022 + Math.cos(v * 28 - tSec * 9.5) * 0.010) * w;
        const oy = (-0.014 - Math.sin(u * 14 - tSec * 6.4) * 0.014) * w;
        return [ox, oy];
      });
    }

    if (jawOpen > 0.02) {
      const mx0 = pad + 0.458 * fw;
      const mx1 = pad + 0.542 * fw;
      const myTop = pad + 0.905 * fh;
      const myBot = pad + 0.938 * fh + jawDrop;
      ctx.save();
      ctx.fillStyle = isRed ? '#210a08' : isBlue ? '#071724' : '#180826';
      ctx.beginPath();
      ctx.moveTo(mx0 - 1, myTop);
      ctx.lineTo(mx1 + 1, myTop);
      ctx.lineTo(mx1 - 1, myBot + 2);
      ctx.lineTo(mx0 + 1, myBot + 2);
      ctx.closePath();
      ctx.fill();
      const mg = ctx.createRadialGradient((mx0 + mx1) / 2, (myTop + myBot) / 2 + 1, 1, (mx0 + mx1) / 2, (myTop + myBot) / 2 + 1, (mx1 - mx0) * 0.65);
      mg.addColorStop(0, '#ffffff');
      mg.addColorStop(0.35, flameCore);
      mg.addColorStop(0.75, flameMid);
      mg.addColorStop(1, 'transparent');
      ctx.fillStyle = mg;
      ctx.beginPath();
      ctx.ellipse((mx0 + mx1) / 2, (myTop + myBot) / 2 + 1, (mx1 - mx0) * 0.46, (myBot - myTop) * 0.52, 0, 0, Math.PI * 2);
      ctx.fill();
      ctx.restore();
    }

    if (layers) ctx.drawImage(layers.rigid, pad, pad, fw, fh);

    ctx.drawImage(
      img,
      0.456 * sw, 0.924 * sh, 0.088 * sw, 0.062 * sh,
      pad + 0.456 * fw, pad + 0.924 * fh + jawDrop, 0.088 * fw, 0.062 * fh
    );

    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 10; i++) {
      const side = i % 2 === 0 ? -1 : 1;
      const life = ((tSec * 0.85 + i / 10) % 1);
      const a = Math.sin(life * Math.PI);
      const ang = side < 0 ? (Math.PI * 0.74 + life * 0.68) : (Math.PI * 0.26 - life * 0.68);
      const rad = fw * (0.44 + 0.04 * Math.sin(tSec * 8 + i));
      const fx = cx + Math.cos(ang) * rad;
      const fy = cy + Math.sin(ang) * rad - life * fh * 0.08;
      ctx.globalAlpha = a * 0.85;
      ctx.fillStyle = i % 2 === 0 ? flameCore : flameMid;
      ctx.beginPath();
      ctx.arc(fx, fy, fw * (0.011 + (i % 3) * 0.004) * a, 0, Math.PI * 2);
      ctx.fill();
    }
    const eyeBoost = 0.45 + 0.55 * jawOpen;
    for (const [ex, ey, er] of [[0.470, 0.852, 0.022], [0.530, 0.852, 0.022], [0.244, 0.768, 0.015], [0.756, 0.768, 0.015]]) {
      const px = pad + ex * fw;
      const py = pad + ey * fh;
      const rr = fw * er * (1 + 0.35 * eyeBoost);
      const eg = ctx.createRadialGradient(px, py, 0.5, px, py, rr);
      eg.addColorStop(0, '#ffffff');
      eg.addColorStop(0.45, flameMid);
      eg.addColorStop(1, 'transparent');
      ctx.globalAlpha = 0.62 + 0.32 * eyeBoost;
      ctx.fillStyle = eg;
      ctx.beginPath();
      ctx.arc(px, py, rr, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.restore();
  } else if (frameId === 'SHARK_FANG') {
    const cyc = (tSec * 0.70) % 1;
    let openF = 0;
    let snapFlash = 0;
    if (cyc < 0.52) openF = Math.sin((cyc / 0.52) * Math.PI * 0.5);
    else if (cyc < 0.64) openF = 1 - (cyc - 0.52) / 0.12;
    else if (cyc < 0.78) { openF = -0.14 * Math.sin(((cyc - 0.64) / 0.14) * Math.PI); snapFlash = 1 - (cyc - 0.64) / 0.14; }

    drawElasticMesh(ctx, img, pad, pad, fw, fh, 8, 10, (_u, v) => [0, Math.tanh((v - 0.5) * 9.0) * (openF * 0.052)]);

    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    const ledAlpha = Math.min(1, 0.55 + 0.45 * Math.sin(tSec * 8) + snapFlash * 0.5);
    for (const [lx, ly] of [[0.088, 0.435], [0.088, 0.565], [0.912, 0.435], [0.912, 0.565]]) {
      const sy = Math.tanh((ly - 0.5) * 9.0) * (openF * 0.052);
      const px = pad + lx * fw;
      const py = pad + (ly + sy) * fh;
      const lg = ctx.createRadialGradient(px, py, 0.5, px, py, fw * 0.042);
      lg.addColorStop(0, '#ff8a80');
      lg.addColorStop(0.5, '#ff1744');
      lg.addColorStop(1, 'transparent');
      ctx.globalAlpha = ledAlpha;
      ctx.fillStyle = lg;
      ctx.beginPath();
      ctx.arc(px, py, fw * 0.042, 0, Math.PI * 2);
      ctx.fill();
    }
    if (snapFlash > 0.05) {
      ctx.globalAlpha = snapFlash * 0.9;
      ctx.strokeStyle = '#e0f2fe';
      ctx.lineWidth = Math.max(1.5, fw * 0.014);
      ctx.beginPath();
      ctx.moveTo(pad + 0.16 * fw, cy);
      ctx.lineTo(pad + 0.84 * fw, cy);
      ctx.stroke();
      drawFourStar(ctx, pad + 0.25 * fw, cy, fw * 0.07 * snapFlash, '#ffffff');
      drawFourStar(ctx, pad + 0.75 * fw, cy, fw * 0.07 * snapFlash, '#38bdf8');
    }
    ctx.restore();
  } else if (frameId === 'THUNDER_GOD') {
    const flap = Math.sin(tSec * 3.4) * 0.040 + Math.sin(tSec * 14) * 0.009;
    const spread = (0.5 + 0.5 * Math.sin(tSec * 3.4)) * 0.022;
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 12, 10, (u, v) => {
      const dx = u - 0.5;
      const wingW = smoothstep(0.32, 0.49, Math.abs(dx));
      return [Math.sign(dx) * spread * wingW, -flap * wingW * (0.65 + 0.35 * (0.5 - v))];
    });
    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    const topGem = [cx, pad + 0.155 * fh];
    const botGem = [cx, pad + 0.845 * fh];
    const wdy = -flap * fh * 0.75;
    const tick = Math.floor(tSec * 10);
    if (Math.sin(tSec * 11) > -0.25) {
      drawLightningBolt(ctx, topGem[0], topGem[1], pad + 0.08 * fw, pad + 0.27 * fh + wdy, fw * 0.085, 3, tick * 7 + 1, 'rgba(56,249,255,0.85)', Math.max(1.6, fw * 0.016));
      drawLightningBolt(ctx, topGem[0], topGem[1], pad + 0.08 * fw, pad + 0.27 * fh + wdy, fw * 0.055, 2, tick * 7 + 1, '#ffffff', Math.max(0.8, fw * 0.007));
    }
    if (Math.cos(tSec * 9.5) > -0.25) {
      drawLightningBolt(ctx, topGem[0], topGem[1], pad + 0.92 * fw, pad + 0.27 * fh + wdy, fw * 0.085, 3, tick * 11 + 3, 'rgba(255,213,79,0.85)', Math.max(1.6, fw * 0.016));
      drawLightningBolt(ctx, topGem[0], topGem[1], pad + 0.92 * fw, pad + 0.27 * fh + wdy, fw * 0.055, 2, tick * 11 + 3, '#ffffff', Math.max(0.8, fw * 0.007));
    }
    if (Math.sin(tSec * 13 + 2) > 0.05) {
      drawLightningBolt(ctx, botGem[0], botGem[1], pad + 0.14 * fw, pad + 0.76 * fh, fw * 0.075, 2, tick * 13 + 5, 'rgba(56,249,255,0.75)', Math.max(1.2, fw * 0.012));
      drawLightningBolt(ctx, botGem[0], botGem[1], pad + 0.86 * fw, pad + 0.76 * fh, fw * 0.075, 2, tick * 17 + 9, 'rgba(255,213,79,0.75)', Math.max(1.2, fw * 0.012));
    }
    drawFourStar(ctx, topGem[0], topGem[1], fw * (0.042 + 0.024 * pulse), '#e0faff');
    drawFourStar(ctx, botGem[0], botGem[1], fw * (0.038 + 0.022 * (1 - pulse)), '#fff3b0');
    ctx.restore();
  } else if (frameId === 'FROST_KITSUNE') {
    const bob = Math.sin(tSec * 3.1) * 0.016;
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 10, 10, (u, v) => {
      const w = smoothstep(0.54, 0.72, u) * (1 - smoothstep(0.36, 0.50, v)) * smoothstep(0.32, 0.44, Math.hypot(u - 0.5, v - 0.5));
      return [Math.sin(tSec * 5.2 + v * 10) * 0.012 * w, bob * w];
    });
    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    const ex = pad + 0.75 * fw;
    const ey = pad + (0.275 + bob * 0.8) * fh;
    const eg = ctx.createRadialGradient(ex, ey, 1, ex, ey, fw * 0.068);
    eg.addColorStop(0, '#ffffff');
    eg.addColorStop(0.45, '#38f9ff');
    eg.addColorStop(1, 'transparent');
    ctx.globalAlpha = 0.55 + 0.45 * pulse;
    ctx.fillStyle = eg;
    ctx.beginPath();
    ctx.arc(ex, ey, fw * 0.068, 0, Math.PI * 2);
    ctx.fill();
    for (let i = 0; i < 6; i++) {
      const life = (tSec * 0.65 + i / 6) % 1;
      const a = Math.sin(life * Math.PI);
      const px = pad + (0.64 + 0.24 * Math.sin(i * 2.1 + tSec)) * fw;
      const py = pad + (0.38 - life * 0.34) * fh;
      ctx.globalAlpha = a * 0.9;
      drawFourStar(ctx, px, py, fw * 0.032 * a, i % 2 ? '#e0faff' : '#38f9ff');
    }
    ctx.restore();
  } else if (frameId === 'NEON_NEKO') {
    const twL = Math.pow(Math.max(0, Math.sin(tSec * 2.4)), 8) * 0.045;
    const twR = Math.pow(Math.max(0, Math.sin(tSec * 2.4 + 2.2)), 8) * 0.045;
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 12, 12, (u, v) => {
      const d = Math.hypot(u - 0.5, v - 0.5);
      const er = smoothstep(0.37, 0.48, d);
      const wL = er * (1 - smoothstep(0.36, 0.44, u)) * (1 - smoothstep(0.20, 0.27, v));
      const wR = er * smoothstep(0.56, 0.64, u) * (1 - smoothstep(0.20, 0.27, v));
      return [-twL * wL + twR * wR, (twL * 0.55) * wL + (twR * 0.55) * wR];
    });
    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    for (let b = 0; b < 4; b++) {
      const level = 0.35 + 0.65 * Math.abs(Math.sin(tSec * 6.8 + b * 1.1));
      const bw = fw * 0.055 * level;
      const by = pad + (0.445 + b * 0.036) * fh;
      ctx.fillStyle = b % 2 === 0 ? '#38f9ff' : '#ff4dca';
      ctx.fillRect(pad + 0.115 * fw - bw, by, bw, fh * 0.017);
      ctx.fillRect(pad + 0.885 * fw, by, bw, fh * 0.017);
    }
    ctx.restore();
  } else if (frameId === 'RONIN_BLADE') {
    const slashPhase = (tSec * 0.62) % 1;
    const kick = slashPhase < 0.14 ? Math.sin((slashPhase / 0.14) * Math.PI) * 0.018 : 0;
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 8, 8, (u, v) => {
      const w = (1 - smoothstep(0.14, 0.24, v)) * smoothstep(0.36, 0.48, Math.hypot(u - 0.5, v - 0.5));
      return [Math.sign(u - 0.5) * kick * w, -kick * w];
    });
    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    const mx = pad + 0.11 * fw;
    const my = pad + 0.50 * fh;
    const mg = ctx.createRadialGradient(mx, my, 1, mx, my, fw * (0.09 + 0.03 * pulse));
    mg.addColorStop(0, '#ff8a80');
    mg.addColorStop(0.5, '#ff1744aa');
    mg.addColorStop(1, 'transparent');
    ctx.fillStyle = mg;
    ctx.beginPath();
    ctx.arc(mx, my, fw * 0.12, 0, Math.PI * 2);
    ctx.fill();
    if (slashPhase < 0.38) {
      const sp = slashPhase / 0.38;
      const alpha = Math.sin(sp * Math.PI);
      ctx.strokeStyle = `rgba(255,46,76,${alpha * 0.92})`;
      ctx.lineWidth = fw * 0.035;
      ctx.lineCap = 'round';
      ctx.beginPath();
      ctx.moveTo(pad + 0.08 * fw, pad + 0.84 * fh);
      ctx.lineTo(pad + (0.08 + 0.84 * sp) * fw, pad + (0.84 - 0.72 * sp) * fh);
      ctx.stroke();
      ctx.strokeStyle = `rgba(255,255,255,${alpha})`;
      ctx.lineWidth = fw * 0.012;
      ctx.stroke();
      drawFourStar(ctx, pad + (0.08 + 0.84 * sp) * fw, pad + (0.84 - 0.72 * sp) * fh, fw * 0.075 * alpha, '#ffffff');
    }
    ctx.restore();
  } else if (frameId === 'SAKURA_SHRINE') {
    const sway = Math.sin(tSec * 2.8) * 0.032;
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 10, 10, (u, v) => {
      const w = smoothstep(0.83, 0.96, v) * (1 - smoothstep(0.08, 0.16, Math.abs(Math.abs(u - 0.5) - 0.115)));
      return [sway * w, 0];
    });
    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    drawFourStar(ctx, cx, pad + 0.165 * fh, fw * (0.032 + 0.025 * pulse), '#ffe4f0');
    ctx.restore();
    for (let i = 0; i < 8; i++) {
      const life = (tSec * 0.38 + i / 8) % 1;
      const a = Math.sin(life * Math.PI);
      const sx = pad + (0.15 + ((i * 37) % 70) / 100) * fw;
      const px = sx - life * fw * 0.25 + Math.sin(tSec * 3 + i) * 5;
      const py = pad + (0.18 + life * 0.72) * fh;
      ctx.save();
      ctx.translate(px, py);
      ctx.rotate(tSec * 2 + i);
      ctx.scale(1, Math.max(0.28, Math.abs(Math.cos(tSec * 3.5 + i))));
      ctx.fillStyle = `rgba(255,180,214,${a * 0.92})`;
      ctx.beginPath();
      ctx.ellipse(0, 0, fw * 0.026, fw * 0.015, 0, 0, Math.PI * 2);
      ctx.fill();
      ctx.restore();
    }
  } else if (EXPANDED_FRAME_RIGS[frameId]) {
    drawExpandedRiggedFrame(ctx, W, H, frameId, img, tSec, { smoothstep, drawElasticMesh, drawFourStar, drawLightningBolt });
  }
}

// ---- 2. 6 MULTI-LAYER AAA PROFILE CARD VFX (logical CSS px, DPI-independent & aspect-safe) ----
function drawAaaCard(ctx, W, H, effectId, tSec) {
  ctx.clearRect(0, 0, W, H);
  ctx.save();
  const s = Math.max(0.75, Math.min(1.45, H / 196));
  const pulse = 0.5 + 0.5 * Math.sin(tSec * 3.6);

  if (effectId === 'CARD_INFERNO_EMBERS') {
    // Deep warm magma atmosphere so flames pop vibrantly on any card tint
    const atmo = ctx.createRadialGradient(W * 0.5, H * 0.92, 6, W * 0.5, H * 0.92, Math.max(W * 0.72, H * 1.1));
    atmo.addColorStop(0, `rgba(255,61,0,${0.34 + 0.12 * pulse})`);
    atmo.addColorStop(0.55, `rgba(180,28,12,${0.22 + 0.08 * pulse})`);
    atmo.addColorStop(1, 'transparent');
    ctx.fillStyle = atmo;
    ctx.fillRect(0, 0, W, H);

    const g = ctx.createLinearGradient(0, H * 0.28, 0, H);
    g.addColorStop(0, 'transparent');
    g.addColorStop(0.55, `rgba(255,61,0,${0.24 + 0.10 * Math.sin(tSec * 4)})`);
    g.addColorStop(1, `rgba(255,145,0,${0.54 + 0.14 * Math.sin(tSec * 5.2)})`);
    ctx.fillStyle = g;
    ctx.fillRect(0, 0, W, H);

    ctx.globalCompositeOperation = 'lighter';
    const step = Math.max(6, W / 56);
    for (let layer = 0; layer < 2; layer++) {
      ctx.beginPath();
      ctx.moveTo(0, H);
      for (let x = 0; x <= W + step; x += step) {
        const cx = Math.min(x, W);
        const nx = cx / W;
        const w1 = Math.sin(nx * 14 + tSec * (5.5 + layer * 2)) * (H * 0.095);
        const w2 = Math.cos(nx * 31 - tSec * (8.2 + layer * 3)) * (H * 0.058);
        const fh = (layer === 0 ? H * 0.27 : H * 0.16) + w1 + w2;
        ctx.lineTo(cx, H - Math.max(6 * s, fh));
      }
      ctx.lineTo(W, H);
      ctx.closePath();
      const fg = ctx.createLinearGradient(0, H * 0.52, 0, H);
      fg.addColorStop(0, 'transparent');
      fg.addColorStop(0.45, layer === 0 ? 'rgba(255,61,0,0.56)' : 'rgba(255,213,79,0.62)');
      fg.addColorStop(1, layer === 0 ? 'rgba(255,23,68,0.72)' : 'rgba(255,248,220,0.74)');
      ctx.fillStyle = fg;
      ctx.fill();
    }
    for (let i = 0; i < 30; i++) {
      const life = (tSec * (0.38 + (i % 4) * 0.12) + i * 0.13) % 1;
      const a = Math.sin(life * Math.PI);
      const bx = ((i * 53 + 11) % 100) / 100 * W;
      const x = bx + Math.sin(life * 7 + i) * 20 * s;
      const y = H + 8 * s - life * (H + 24 * s);
      ctx.strokeStyle = i % 3 === 0 ? `rgba(255,243,176,${a})` : `rgba(255,109,0,${a * 0.95})`;
      ctx.lineWidth = (1.8 + (i % 3) * 0.85) * s;
      ctx.lineCap = 'round';
      ctx.beginPath();
      ctx.moveTo(x, y);
      ctx.lineTo(x - Math.cos(life * 7 + i) * 6 * s, y + 12 * s);
      ctx.stroke();
    }
  } else if (effectId === 'CARD_THUNDER_STORM') {
    const atmo = ctx.createRadialGradient(W * 0.68, H * 0.22, 6, W * 0.68, H * 0.22, Math.max(W * 0.65, H));
    atmo.addColorStop(0, `rgba(56,189,248,${0.26 + 0.12 * pulse})`);
    atmo.addColorStop(0.6, 'rgba(14,42,82,0.22)');
    atmo.addColorStop(1, 'transparent');
    ctx.fillStyle = atmo;
    ctx.fillRect(0, 0, W, H);

    const stormFlash = Math.pow(Math.max(0, Math.sin(tSec * 4.3)), 8);
    if (stormFlash > 0.04) {
      ctx.fillStyle = `rgba(125,211,252,${stormFlash * 0.30})`;
      ctx.fillRect(0, 0, W, H);
    }
    ctx.globalCompositeOperation = 'lighter';
    const tick = Math.floor(tSec * 12);
    for (let b = 0; b < 3; b++) {
      const p = (tSec * 1.15 + b * 0.34) % 1;
      if (p < 0.42) {
        const bx = W * (0.20 + b * 0.30);
        const endX = bx + (b - 1) * 68 * s;
        const col = b % 2 === 0 ? '#38f9ff' : '#ffd54f';
        const glowCol = b % 2 === 0 ? 'rgba(56,249,255,0.34)' : 'rgba(255,213,79,0.34)';
        drawLightningBolt(ctx, bx, 0, endX, H, 54 * s, 3, tick * 5 + b * 17, glowCol, 7.2 * s);
        drawLightningBolt(ctx, bx, 0, endX, H, 48 * s, 3, tick * 5 + b * 17, col, 3.0 * s);
        drawLightningBolt(ctx, bx, 0, endX, H, 32 * s, 2, tick * 5 + b * 17, '#ffffff', 1.3 * s);
      }
    }
    const perim = (tSec * 0.65) % 1;
    const rx = perim < 0.5 ? (perim * 2) * W : (1 - (perim - 0.5) * 2) * W;
    const ry = perim < 0.5 ? 2 : H - 2;
    const rad = 62 * s;
    const rg = ctx.createRadialGradient(rx, ry, 1, rx, ry, rad);
    rg.addColorStop(0, '#ffffff');
    rg.addColorStop(0.35, 'rgba(56,249,255,0.80)');
    rg.addColorStop(1, 'transparent');
    ctx.fillStyle = rg;
    ctx.fillRect(rx - rad, ry - 28 * s, rad * 2, 56 * s);
  } else if (effectId === 'CARD_KATANA_SLASH') {
    const bg = ctx.createRadialGradient(W * 0.84, H * 0.28, 4, W * 0.84, H * 0.28, Math.max(H * 0.72, W * 0.32));
    bg.addColorStop(0, `rgba(255,23,68,${0.44 + 0.10 * pulse})`);
    bg.addColorStop(0.55, 'rgba(136,19,55,0.22)');
    bg.addColorStop(1, 'transparent');
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, W, H);

    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 3; i++) {
      const p = (tSec * 0.72 + i * 0.33) % 1;
      if (p < 0.48) {
        const sp = p / 0.48;
        const a = Math.sin(sp * Math.PI);
        const y0 = H * (0.26 + i * 0.26);
        const dySpan = H * 0.32;
        const ex = W * (0.04 + 0.92 * sp);
        const ey = y0 + dySpan * 0.45 - dySpan * sp;
        ctx.strokeStyle = `rgba(255,46,76,${a * 0.92})`;
        ctx.lineWidth = 7.0 * s;
        ctx.lineCap = 'round';
        ctx.beginPath();
        ctx.moveTo(W * 0.04, y0 + dySpan * 0.45);
        ctx.lineTo(ex, ey);
        ctx.stroke();
        ctx.strokeStyle = `rgba(255,255,255,${a})`;
        ctx.lineWidth = 2.4 * s;
        ctx.stroke();
        drawFourStar(ctx, ex, ey, 13 * s * a, '#ffffff');
      }
    }
    for (let i = 0; i < 20; i++) {
      const life = (tSec * 0.65 + i * 0.19) % 1;
      const a = Math.sin(life * Math.PI);
      const x = W * (0.1 + ((i * 31) % 85) / 100) + life * 40 * s;
      const y = H * (0.15 + ((i * 57) % 75) / 100) - life * 24 * s;
      ctx.fillStyle = i % 2 === 0 ? `rgba(255,213,79,${a})` : `rgba(255,46,76,${a})`;
      ctx.beginPath();
      ctx.arc(x, y, 2.6 * s * a, 0, Math.PI * 2);
      ctx.fill();
    }
  } else if (effectId === 'CARD_FROST_BLIZZARD') {
    const cg = ctx.createRadialGradient(W * 0.86, H * 0.16, 4, W * 0.86, H * 0.16, Math.max(W * 0.56, H * 0.95));
    cg.addColorStop(0, `rgba(103,232,249,${0.38 + 0.10 * pulse})`);
    cg.addColorStop(0.55, 'rgba(14,116,144,0.22)');
    cg.addColorStop(1, 'transparent');
    ctx.fillStyle = cg;
    ctx.fillRect(0, 0, W, H);

    const cg2 = ctx.createRadialGradient(W * 0.14, H * 0.86, 4, W * 0.14, H * 0.86, Math.max(W * 0.44, H * 0.75));
    cg2.addColorStop(0, 'rgba(56,189,248,0.24)');
    cg2.addColorStop(1, 'transparent');
    ctx.fillStyle = cg2;
    ctx.fillRect(0, 0, W, H);

    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 24; i++) {
      const life = (tSec * 0.28 + i / 24) % 1;
      const a = Math.sin(life * Math.PI);
      const x = (((i * 67) % 100) / 100 * W + life * W * 0.24) % W;
      const y = -8 * s + life * (H + 16 * s);
      const sz = (3.6 + (i % 4) * 2.2) * s * a;
      if (i % 2 === 0) {
        drawFourStar(ctx, x, y, sz * 1.45, `rgba(224,250,255,${a * 0.95})`);
      } else {
        ctx.save();
        ctx.translate(x, y);
        ctx.rotate(tSec * 1.6 + i);
        ctx.strokeStyle = `rgba(56,189,248,${a * 0.9})`;
        ctx.lineWidth = 1.6 * s;
        ctx.lineCap = 'round';
        for (let arm = 0; arm < 3; arm++) {
          const rad = (arm * Math.PI) / 3;
          ctx.beginPath();
          ctx.moveTo(-Math.cos(rad) * sz, -Math.sin(rad) * sz);
          ctx.lineTo(Math.cos(rad) * sz, Math.sin(rad) * sz);
          ctx.stroke();
        }
        ctx.restore();
      }
    }
  } else if (effectId === 'CARD_SAKURA_STORM') {
    const sg = ctx.createRadialGradient(W * 0.78, H * 0.24, 4, W * 0.78, H * 0.24, Math.max(W * 0.62, H * 1.1));
    sg.addColorStop(0, `rgba(255,140,192,${0.44 + 0.10 * pulse})`);
    sg.addColorStop(0.55, 'rgba(131,24,67,0.22)');
    sg.addColorStop(1, 'transparent');
    ctx.fillStyle = sg;
    ctx.fillRect(0, 0, W, H);

    // Anchor painted 16:9 sakura tree at bottom-right keeping natural aspect ratio (never squished on wide PC cards!)
    const treeImg = getAssetImage('SAKURA_TREE');
    const treeH = H * 1.04;
    const treeW = Math.min(W, Math.max(W * 0.62, treeH * (16 / 9)));
    const treeX = W - treeW;
    const treeY = H - treeH;
    if (treeImg) {
      drawElasticMesh(ctx, treeImg, treeX, treeY, treeW, treeH, 10, 6, (u, v) => {
        const sw = Math.pow(Math.max(0, Math.min(1, (1 - v) * 0.75 + (1 - u) * 0.55)), 1.35);
        return [
          (Math.sin(tSec * 2.1) * 0.012 + Math.sin(tSec * 4.2 + 0.8) * 0.003) * sw,
          (Math.sin(tSec * 2.1 - 0.5) * 0.014 + Math.cos(tSec * 4.2) * 0.004) * sw,
        ];
      });
    }
    const spawns = [[0.56, 0.16], [0.50, 0.30], [0.76, 0.08], [0.83, 0.35], [0.75, 0.44], [0.85, 0.60], [0.94, 0.14], [0.60, 0.22]];
    for (let i = 0; i < 28; i++) {
      const life = (tSec * 0.25 + i / 28) % 1;
      const a = Math.sin(life * Math.PI);
      const sp = spawns[i % spawns.length];
      const sx = treeX + sp[0] * treeW + Math.sin(i * 4.1) * 10 * s;
      const sy = treeY + sp[1] * treeH + Math.cos(i * 3.3) * 8 * s;
      const px = sx - life * W * (0.58 + (i % 3) * 0.12) + Math.sin(tSec * 2.4 + i) * 14 * s;
      const py = sy + life * H * (0.76 + (i % 4) * 0.08);
      const ps = s * (1.05 + (i % 3) * 0.18);
      ctx.save();
      ctx.translate(px, py);
      ctx.rotate(tSec * 1.9 + i);
      ctx.scale(1, Math.max(0.28, Math.abs(Math.cos(tSec * 3.2 + i))));
      ctx.fillStyle = i % 3 === 0 ? `rgba(255,236,246,${a * 0.96})` : `rgba(244,114,182,${a * 0.92})`;
      ctx.beginPath();
      ctx.moveTo(-5.8 * ps, 0);
      ctx.quadraticCurveTo(-2 * ps, -4.2 * ps, 4.8 * ps, -2.6 * ps);
      ctx.lineTo(3.1 * ps, 0);
      ctx.lineTo(4.8 * ps, 2.6 * ps);
      ctx.quadraticCurveTo(-2 * ps, 4.2 * ps, -5.8 * ps, 0);
      ctx.closePath();
      ctx.fill();
      ctx.restore();
    }
  } else if (effectId === 'CARD_CYBER_MATRIX') {
    const bg = ctx.createRadialGradient(W * 0.82, H * 0.50, 4, W * 0.82, H * 0.50, Math.max(W * 0.55, H * 0.9));
    bg.addColorStop(0, `rgba(0,245,212,${0.26 + 0.08 * pulse})`);
    bg.addColorStop(0.6, 'rgba(8,36,56,0.20)');
    bg.addColorStop(1, 'transparent');
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, W, H);

    ctx.globalCompositeOperation = 'lighter';
    const scanY = (tSec * 0.42 % 1) * H;
    const scanHalf = 20 * s;
    const lg = ctx.createLinearGradient(0, scanY - scanHalf, 0, scanY + scanHalf);
    lg.addColorStop(0, 'transparent');
    lg.addColorStop(0.5, 'rgba(0,245,212,0.42)');
    lg.addColorStop(1, 'transparent');
    ctx.fillStyle = lg;
    ctx.fillRect(0, scanY - scanHalf, W, scanHalf * 2);

    const cols = W > 480 ? 22 : 16;
    const streamLen = Math.max(32 * s, H * 0.24);
    for (let i = 0; i < cols; i++) {
      const life = (tSec * 0.55 + i * 0.17) % 1;
      const x = (i + 0.5) * (W / cols);
      const y = -streamLen + life * (H + streamLen * 2);
      const mg = ctx.createLinearGradient(x, y - streamLen, x, y);
      mg.addColorStop(0, 'transparent');
      mg.addColorStop(0.78, 'rgba(0,245,212,0.68)');
      mg.addColorStop(1, '#ffffff');
      ctx.strokeStyle = mg;
      ctx.lineWidth = 2.3 * s;
      ctx.lineCap = 'round';
      ctx.beginPath();
      ctx.moveTo(x, y - streamLen);
      ctx.lineTo(x, y);
      ctx.stroke();
    }
    const rx = W * 0.86;
    const ry = H * 0.50;
    const rr = H * 0.36;
    ctx.strokeStyle = 'rgba(56,249,255,0.32)';
    ctx.lineWidth = 1.4 * s;
    ctx.beginPath();
    ctx.arc(rx, ry, rr, 0, Math.PI * 2);
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(rx, ry, rr * 0.58, 0, Math.PI * 2);
    ctx.stroke();
    const ang = tSec * 2.8;
    ctx.strokeStyle = 'rgba(56,249,255,0.92)';
    ctx.lineWidth = 2.6 * s;
    ctx.beginPath();
    ctx.moveTo(rx, ry);
    ctx.lineTo(rx + Math.cos(ang) * rr, ry + Math.sin(ang) * rr);
    ctx.stroke();
  } else if (EXPANDED_CARD_EFFECTS.has(effectId)) {
    ctx.restore();
    drawExpandedAaaCard(ctx, W, H, effectId, tSec, { drawFourStar });
    return;
  }
  ctx.restore();
}

// ---- 3. CINEMATIC PROFILE FLEX BURST (1.8s — logical CSS px scaled by card height) ----
function drawAaaFlex(ctx, W, H, theme, b) {
  ctx.clearRect(0, 0, W, H);
  if (b >= 1 || b < 0) return;
  const s = Math.max(0.8, Math.min(1.45, H / 196));
  const fade = Math.max(0, 1 - b);
  const bell = Math.sin(b * Math.PI);
  ctx.save();
  ctx.globalCompositeOperation = 'lighter';

  if (b < 0.22) {
    ctx.fillStyle = `rgba(255,255,255,${(1 - b / 0.22) * 0.44})`;
    ctx.fillRect(0, 0, W, H);
  }
  const sr = Math.max(W, H) * (0.08 + 1.15 * b);
  ctx.strokeStyle = theme === 'THUNDER_STRIKE' ? `rgba(56,249,255,${fade * 0.92})`
    : theme === 'BLADE_SLASH' ? `rgba(255,46,76,${fade * 0.96})`
    : theme === 'COSMIC_WARP' ? `rgba(192,132,252,${fade * 0.96})`
    : theme === 'SUPREME' || theme === 'CELESTIAL_BLOOM' ? `rgba(255,229,127,${fade * 0.96})`
    : `rgba(255,87,34,${fade * 0.96})`;
  ctx.lineWidth = 5.5 * s * fade;
  ctx.beginPath();
  ctx.arc(W * 0.22, H * 0.48, sr, 0, Math.PI * 2);
  ctx.stroke();

  if (theme === 'INFERNO_BURST') {
    const g = ctx.createLinearGradient(0, H * (1 - b * 1.4), 0, H);
    g.addColorStop(0, 'transparent');
    g.addColorStop(0.5, `rgba(255,87,34,${fade * 0.78})`);
    g.addColorStop(1, `rgba(255,213,79,${fade * 0.90})`);
    ctx.fillStyle = g;
    ctx.fillRect(0, 0, W, H);
    for (let i = 0; i < 36; i++) {
      const ang = (-165 + i * (150 / 35)) * Math.PI / 180;
      const d = Math.max(W, H) * (0.08 + 0.95 * b) * (0.65 + (i % 3) * 0.2);
      ctx.fillStyle = i % 2 === 0 ? `rgba(255,243,176,${fade})` : `rgba(255,61,0,${fade})`;
      ctx.beginPath();
      ctx.arc(W * 0.30 + Math.cos(ang) * d, H * 0.92 + Math.sin(ang) * d, (4.5 + (i % 3) * 2.2) * s * fade, 0, Math.PI * 2);
      ctx.fill();
    }
  } else if (theme === 'THUNDER_STRIKE') {
    const tick = Math.floor(b * 24);
    for (const [idx, bx] of [W * 0.16, W * 0.38, W * 0.74].entries()) {
      drawLightningBolt(ctx, bx, 0, bx + 20 * s, H, 46 * s, 4, tick * 7 + idx * 13, `rgba(56,249,255,${bell})`, 4.8 * s);
      drawLightningBolt(ctx, bx, 0, bx + 20 * s, H, 28 * s, 3, tick * 7 + idx * 13, `rgba(255,255,255,${bell})`, 2.2 * s);
    }
  } else if (theme === 'BLADE_SLASH') {
    const p1 = Math.min(1, b * 1.8);
    const a1 = Math.sin(p1 * Math.PI);
    ctx.strokeStyle = `rgba(255,46,76,${a1})`;
    ctx.lineWidth = 12.5 * s;
    ctx.lineCap = 'round';
    ctx.beginPath();
    ctx.moveTo(0, H * 0.9);
    ctx.lineTo(W * p1, H * (0.9 - 0.82 * p1));
    ctx.stroke();
    ctx.strokeStyle = `rgba(255,255,255,${a1})`;
    ctx.lineWidth = 4.2 * s;
    ctx.stroke();
    const p2 = Math.max(0, Math.min(1, (b - 0.14) * 1.8));
    if (p2 > 0) {
      const a2 = Math.sin(p2 * Math.PI);
      ctx.strokeStyle = `rgba(255,213,79,${a2})`;
      ctx.lineWidth = 11.5 * s;
      ctx.beginPath();
      ctx.moveTo(W, H * 0.88);
      ctx.lineTo(W * (1 - p2), H * (0.88 - 0.78 * p2));
      ctx.stroke();
      ctx.strokeStyle = `rgba(255,255,255,${a2})`;
      ctx.lineWidth = 3.8 * s;
      ctx.stroke();
    }
  } else if (theme === 'COSMIC_WARP') {
    const rg = ctx.createRadialGradient(W * 0.22, H * 0.5, 4, W * 0.22, H * 0.5, sr);
    rg.addColorStop(0, `rgba(192,132,252,${fade * 0.75})`);
    rg.addColorStop(0.5, `rgba(126,34,206,${fade * 0.50})`);
    rg.addColorStop(1, 'transparent');
    ctx.fillStyle = rg;
    ctx.fillRect(0, 0, W, H);
    for (let i = 0; i < 18; i++) {
      const a = (i / 18) * Math.PI * 2 + b * 3.2;
      const r = 18 * s + b * W * 0.55;
      drawFourStar(ctx, W * 0.22 + Math.cos(a) * r, H * 0.5 + Math.sin(a) * r, 9.5 * s * fade, '#e9d5ff');
    }
  } else {
    const pillar = ctx.createLinearGradient(W * 0.08, 0, W * 0.44, 0);
    pillar.addColorStop(0, 'transparent');
    pillar.addColorStop(0.5, `rgba(255,229,127,${bell * 0.72})`);
    pillar.addColorStop(1, 'transparent');
    ctx.fillStyle = pillar;
    ctx.fillRect(0, 0, W, H);
    const sx = -W * 0.2 + b * W * 1.5;
    ctx.strokeStyle = `rgba(255,248,220,${fade * 0.80})`;
    ctx.lineWidth = 28 * s;
    ctx.beginPath();
    ctx.moveTo(sx - 40 * s, 0);
    ctx.lineTo(sx + 40 * s, H);
    ctx.stroke();
    for (let i = 0; i < 18; i++) {
      const ang = (i / 18) * Math.PI * 2;
      const d = b * W * 0.62;
      drawFourStar(ctx, W * 0.24 + Math.cos(ang) * d, H * 0.48 + Math.sin(ang) * d, 10 * s * fade, i % 2 ? '#ffe57f' : '#67e8f9');
    }
  }
  ctx.restore();
}

// ---- SINGLE SHARED 60FPS LOOP (AUTO-PAUSES WHEN NO AAA CANVASES ARE VISIBLE!) ----
let rafId = 0;
let activeFrames = [];
let activeCards = [];
let activeFlexes = [];

function syncCanvasResolution(canvas, minBackPx = 0) {
  const rect = canvas.getBoundingClientRect();
  if (rect.width < 2 || rect.height < 2) return null;
  // Viewport culling: skip drawing off-screen grid canvases so 44 frames / 31 cards stay buttery 60fps!
  const vh = window.innerHeight || 1200;
  const vw = window.innerWidth || 1600;
  if (rect.bottom < -60 || rect.top > vh + 60 || rect.right < -60 || rect.left > vw + 60) return null;
  const dpr = Math.min(2, window.devicePixelRatio || 1);
  let tw = Math.round(rect.width * dpr);
  let th = Math.round(rect.height * dpr);
  if (minBackPx > 0 && Math.min(tw, th) < minBackPx) {
    const boost = minBackPx / Math.max(1, Math.min(tw, th));
    tw = Math.round(tw * boost);
    th = Math.round(th * boost);
  }
  if (canvas.width !== tw || canvas.height !== th) {
    canvas.width = tw;
    canvas.height = th;
  }
  return { w: rect.width, h: rect.height, dpr: tw / rect.width };
}

function tickAaa(now) {
  const tSec = now / 1000;
  let anyAlive = false;

  for (const c of activeFrames) {
    if (!c.isConnected) continue;
    anyAlive = true;
    const sz = syncCanvasResolution(c, 288);
    if (!sz) continue;
    const ctx = c.getContext('2d');
    if (ctx) drawRiggedFrame(ctx, c.width, c.height, c.dataset.aaaFrame, tSec);
  }
  for (const c of activeCards) {
    if (!c.isConnected) continue;
    anyAlive = true;
    const sz = syncCanvasResolution(c, 0);
    if (!sz) continue;
    const ctx = c.getContext('2d');
    if (ctx) {
      ctx.setTransform(sz.dpr, 0, 0, sz.dpr, 0, 0);
      drawAaaCard(ctx, sz.w, sz.h, c.dataset.aaaCard, tSec);
    }
  }
  for (const c of activeFlexes) {
    if (!c.isConnected) continue;
    const key = `${c.dataset.aaaFlex}:${c.dataset.nonce || '0'}`;
    const start = FLEX_STARTED.get(key);
    if (!start) continue;
    const b = (now - start) / 1800;
    if (b < 1) {
      anyAlive = true;
      const sz = syncCanvasResolution(c, 0);
      if (sz) {
        const ctx = c.getContext('2d');
        if (ctx) {
          ctx.setTransform(sz.dpr, 0, 0, sz.dpr, 0, 0);
          drawAaaFlex(ctx, sz.w, sz.h, c.dataset.aaaFlex, b);
        }
      }
    } else if (!c.dataset.flexDone) {
      c.dataset.flexDone = '1';
      const ctx = c.getContext('2d');
      if (ctx) {
        ctx.setTransform(1, 0, 0, 1, 0, 0);
        ctx.clearRect(0, 0, c.width, c.height);
      }
    }
  }

  if (anyAlive) {
    rafId = requestAnimationFrame(tickAaa);
  } else {
    rafId = 0;
  }
}

const LOTTIE_JSON_CACHE = new Map();
let activeLottieInstances = [];

async function loadLottieDataCached(src) {
  if (LOTTIE_JSON_CACHE.has(src)) return LOTTIE_JSON_CACHE.get(src);
  const p = fetch(src).then((r) => (r.ok ? r.json() : null)).catch(() => null);
  LOTTIE_JSON_CACHE.set(src, p);
  return p;
}

function mountLottieAvatarHosts() {
  if (typeof document === 'undefined') return;
  for (const inst of activeLottieInstances) {
    try { inst.destroy(); } catch {}
  }
  activeLottieInstances = [];
  const lottieLib = window.lottie;
  if (!lottieLib) return;
  const hosts = [...document.querySelectorAll('.af-lottie-host[data-lottie-src]')];
  const lowSpec = document.body.classList.contains('low-spec');
  for (const host of hosts) {
    const src = host.dataset.lottieSrc;
    if (!src) continue;
    loadLottieDataCached(src).then((jsonData) => {
      if (!jsonData || !host.isConnected) return;
      host.innerHTML = '';
      const anim = lottieLib.loadAnimation({
        container: host,
        renderer: 'svg',
        loop: true,
        autoplay: !lowSpec,
        animationData: structuredClone(jsonData),
      });
      if (lowSpec) anim.goToAndStop(45, true);
      activeLottieInstances.push(anim);
    });
  }
}

export function mountAaaVfxCanvases() {
  if (typeof document === 'undefined') return;
  mountLottieAvatarHosts();
  mountPeakFrameCanvases();
  activeFrames = [...document.querySelectorAll('canvas.aaa-frame-canvas[data-aaa-frame]')];
  activeCards = [...document.querySelectorAll('canvas.aaa-card-canvas[data-aaa-card]')];
  activeFlexes = [...document.querySelectorAll('canvas.aaa-flex-canvas[data-aaa-flex]')];

  // Kick off image preloads for any visible rigged frames or sakura card VFX
  for (const c of activeFrames) getAssetImage(c.dataset.aaaFrame);
  for (const c of activeCards) {
    if (c.dataset.aaaCard === 'CARD_SAKURA_STORM') getAssetImage('SAKURA_TREE');
  }

  // Trigger impact shake once per new flex nonce
  const now = performance.now();
  for (const c of activeFlexes) {
    const key = `${c.dataset.aaaFlex}:${c.dataset.nonce || '0'}`;
    if (!FLEX_STARTED.has(key)) {
      setBounded(FLEX_STARTED, key, now, 48);
      const card = c.closest('.vip-hero-card');
      if (card) {
        card.classList.remove('shaking');
        void card.offsetWidth;
        card.classList.add('shaking');
      }
    }
  }
  if (FLEX_STARTED.size > 40) {
    const oldest = [...FLEX_STARTED.keys()].slice(0, 20);
    oldest.forEach((k) => FLEX_STARTED.delete(k));
  }

  if ((activeFrames.length || activeCards.length || activeFlexes.length) && !rafId) {
    rafId = requestAnimationFrame(tickAaa);
  }
}
