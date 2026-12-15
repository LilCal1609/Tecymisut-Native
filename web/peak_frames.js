// Tecymisut — 10 ULTRA-PEAK V2 + Pack 50 3D Z-Depth Procedural Avatar Frames (Back + Front)
// Normalized 320x320 space (R_avatar = 68 => innerRatio = 0.629 on 1.48x canvas) — 1:1 parity with Android Compose.
import { PACK50_DRAWERS } from './peak_frames_pack50.js';

const TAU = Math.PI * 2;
const REF_R = 68;

function drawStar4(ctx, x, y, r, col, additive = false) {
  const ir = r * 0.24;
  ctx.save();
  if (additive) ctx.globalCompositeOperation = 'lighter';
  ctx.fillStyle = col;
  ctx.beginPath();
  ctx.moveTo(x, y - r); ctx.lineTo(x + ir, y - ir);
  ctx.lineTo(x + r, y); ctx.lineTo(x + ir, y + ir);
  ctx.lineTo(x, y + r); ctx.lineTo(x - ir, y + ir);
  ctx.lineTo(x - r, y); ctx.lineTo(x - ir, y - ir);
  ctx.closePath();
  ctx.fill();
  ctx.restore();
}

function makeFractalBolt(x1, y1, x2, y2, disp, seedInit) {
  let s = Math.abs(seedInit) || 1337;
  const rand = () => { s = (s * 16807) % 2147483647; return (s - 1) / 2147483646; };
  let pts = [[x1, y1], [x2, y2]];
  let d = disp;
  for (let iter = 0; iter < 4; iter++) {
    const next = [pts[0]];
    for (let i = 0; i < pts.length - 1; i++) {
      const [ax, ay] = pts[i], [bx, by] = pts[i + 1];
      const mx = (ax + bx) * 0.5, my = (ay + by) * 0.5;
      const dx = bx - ax, dy = by - ay;
      const len = Math.hypot(dx, dy) || 1;
      const off = (rand() - 0.5) * 2 * d;
      next.push([mx - (dy / len) * off, my + (dx / len) * off], [bx, by]);
    }
    pts = next;
    d *= 0.54;
  }
  return pts;
}

function strokeBolt(ctx, pts, col, w) {
  if (pts.length < 2) return;
  ctx.save();
  ctx.globalCompositeOperation = 'lighter';
  ctx.lineJoin = 'miter'; ctx.lineCap = 'round';
  const trace = () => { ctx.beginPath(); pts.forEach(([x, y], i) => (i ? ctx.lineTo(x, y) : ctx.moveTo(x, y))); };
  ctx.strokeStyle = col; ctx.lineWidth = w * 4.8; ctx.globalAlpha = 0.22; ctx.shadowColor = col; ctx.shadowBlur = 14; trace(); ctx.stroke();
  ctx.lineWidth = w * 2.4; ctx.globalAlpha = 0.55; ctx.shadowBlur = 8; trace(); ctx.stroke();
  ctx.globalAlpha = 0.98; ctx.strokeStyle = '#ffffff'; ctx.lineWidth = w; ctx.shadowBlur = 4; trace(); ctx.stroke();
  ctx.restore();
}

function drawRim(ctx, col, w = 2.4) {
  ctx.save();
  ctx.strokeStyle = col; ctx.globalAlpha = 0.42; ctx.lineWidth = w + 2.8;
  ctx.beginPath(); ctx.arc(0, 0, REF_R + 1.4, 0, TAU); ctx.stroke();
  ctx.globalAlpha = 1; ctx.lineWidth = w;
  ctx.beginPath(); ctx.arc(0, 0, REF_R, 0, TAU); ctx.stroke();
  ctx.restore();
}

function drawTilted3DRingHalf(ctx, rx, ry, tiltRad, backPass, ringCol, coreCol, sw, t, nodeCount, nodeSpeed) {
  ctx.save();
  ctx.rotate(tiltRad);
  const startA = backPass ? Math.PI : 0;
  const endA = backPass ? TAU : Math.PI;
  ctx.beginPath();
  ctx.ellipse(0, 0, rx, ry, 0, startA, endA);
  ctx.strokeStyle = ringCol;
  ctx.globalAlpha = backPass ? 0.48 : 0.92;
  ctx.lineWidth = backPass ? sw * 0.72 : sw;
  ctx.lineCap = 'round';
  ctx.shadowColor = ringCol;
  ctx.shadowBlur = backPass ? 5 : 14;
  ctx.stroke();
  if (!backPass) {
    ctx.shadowBlur = 0;
    ctx.strokeStyle = coreCol;
    ctx.globalAlpha = 0.85;
    ctx.lineWidth = sw * 0.34;
    ctx.stroke();
  }
  ctx.shadowBlur = 0;
  ctx.globalAlpha = 1;
  for (let i = 0; i < nodeCount; i++) {
    const ang = (i / nodeCount) * TAU + t * nodeSpeed;
    const normA = ((ang % TAU) + TAU) % TAU;
    if ((normA >= Math.PI) !== backPass) continue;
    const nx = Math.cos(ang) * rx, ny = Math.sin(ang) * ry;
    if (i % 4 === 0) drawStar4(ctx, nx, ny, backPass ? 4.2 : 6.8, coreCol, !backPass);
    else {
      ctx.fillStyle = ringCol;
      ctx.beginPath(); ctx.arc(nx, ny, backPass ? 1.8 : 2.6, 0, TAU); ctx.fill();
    }
  }
  ctx.restore();
}

// ---- 1. SOLAR SERAPHIM ULTRA ----
function drawSeraphWingUltra(ctx, side, flap, glow) {
  const primaries = [
    [112, 19, -0.66, -24], [122, 20, -0.37, -10], [112, 18, -0.09, 4],
    [96, 16, 0.19, 16], [78, 14, 0.45, 27], [60, 11, 0.73, 36],
  ];
  const coverts = [
    [64, 13, -0.49, -14], [68, 13, -0.14, -2], [58, 12, 0.21, 10], [46, 10, 0.52, 22],
  ];
  ctx.save();
  ctx.scale(side, 1);
  ctx.translate(44, 5);
  ctx.rotate(-0.175 + flap * 0.165);
  primaries.forEach(([len, w, a, fy], idx) => {
    ctx.save();
    ctx.translate(0, fy);
    ctx.rotate(a + flap * (0.042 + idx * 0.016));
    const g = ctx.createLinearGradient(0, 0, len, 0);
    g.addColorStop(0, '#78350f'); g.addColorStop(0.26, '#f59e0b'); g.addColorStop(0.72, '#fef08a'); g.addColorStop(1, '#ffffff');
    ctx.beginPath();
    ctx.moveTo(0, 0);
    ctx.bezierCurveTo(len * 0.34, -w, len * 0.78, -w * 0.62, len, 0);
    ctx.bezierCurveTo(len * 0.72, w * 0.52, len * 0.32, w * 0.74, 0, 0);
    ctx.closePath();
    ctx.fillStyle = g;
    ctx.shadowColor = `rgba(251,191,36,${0.48 + glow * 0.35})`;
    ctx.shadowBlur = 9;
    ctx.fill();
    ctx.shadowBlur = 0;
    ctx.strokeStyle = 'rgba(255,251,235,0.55)'; ctx.lineWidth = 0.9; ctx.stroke();
    ctx.strokeStyle = 'rgba(255,255,255,0.9)'; ctx.lineWidth = 1.2;
    ctx.beginPath(); ctx.moveTo(4, 0); ctx.lineTo(len * 0.9, 0); ctx.stroke();
    ctx.restore();
  });
  coverts.forEach(([len, w, a, fy], idx) => {
    ctx.save();
    ctx.translate(4, fy);
    ctx.rotate(a + flap * (0.032 + idx * 0.01));
    const g = ctx.createLinearGradient(0, 0, len, 0);
    g.addColorStop(0, '#991b1b'); g.addColorStop(0.45, '#ea580c'); g.addColorStop(1, '#fde047');
    ctx.fillStyle = g;
    ctx.beginPath();
    ctx.moveTo(0, 0);
    ctx.bezierCurveTo(len * 0.35, -w, len * 0.78, -w * 0.55, len, 0);
    ctx.bezierCurveTo(len * 0.70, w * 0.55, len * 0.32, w * 0.68, 0, 0);
    ctx.closePath(); ctx.fill();
    ctx.restore();
  });
  ctx.restore();
}

function drawSolarSeraph(ctx, layer, t, surge = 0) {
  const energy = Math.pow(Math.max(0, Math.sin(t * 5.2)), 4) * 0.6 + surge;
  if (layer === 'back') {
    // 12 rotating volumetric sunburst god-rays
    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    ctx.rotate(t * 0.22);
    for (let i = 0; i < 12; i++) {
      ctx.save();
      ctx.rotate((i / 12) * TAU);
      const len = i % 2 === 0 ? 146 : 118, rw = i % 2 === 0 ? 11 : 6;
      const rg = ctx.createLinearGradient(0, 0, 0, -len);
      rg.addColorStop(0, 'rgba(254,240,138,0.28)'); rg.addColorStop(0.65, 'rgba(245,158,11,0.10)'); rg.addColorStop(1, 'rgba(0,0,0,0)');
      ctx.fillStyle = rg;
      ctx.beginPath(); ctx.moveTo(0, 0); ctx.lineTo(-rw, -len); ctx.lineTo(rw, -len); ctx.closePath(); ctx.fill();
      ctx.restore();
    }
    ctx.restore();
    const cor = ctx.createRadialGradient(0, -4, REF_R * 0.5, 0, 0, 152);
    cor.addColorStop(0, `rgba(254,240,138,${0.38 + energy * 0.28})`);
    cor.addColorStop(0.55, `rgba(245,158,11,${0.20 + energy * 0.14})`);
    cor.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = cor; ctx.beginPath(); ctx.arc(0, 0, 152, 0, TAU); ctx.fill();
    const flap = Math.sin(t * 2.6) * (0.58 + energy * 0.52);
    drawSeraphWingUltra(ctx, -1, flap, energy);
    drawSeraphWingUltra(ctx, 1, flap, energy);
    drawTilted3DRingHalf(ctx, 132, 38, -0.35, true, '#f59e0b', '#ffffff', 4.6, t, 16, 0.9);
    drawTilted3DRingHalf(ctx, 114, 30, 0.31, true, '#fde047', '#ffffff', 2.8, t, 12, -1.1);
    ctx.save();
    const hy = -REF_R - 27 + Math.sin(t * 3.1) * 4;
    ctx.translate(0, hy);
    ctx.strokeStyle = '#fffbeb'; ctx.lineWidth = 4.0;
    ctx.shadowColor = '#facc15'; ctx.shadowBlur = 18 + energy * 10;
    ctx.beginPath(); ctx.ellipse(0, 0, 54, 13.5, 0, 0, TAU); ctx.stroke();
    ctx.shadowBlur = 0;
    ctx.fillStyle = '#ffffff';
    ctx.beginPath(); ctx.moveTo(0, -20); ctx.lineTo(7.5, -8); ctx.lineTo(0, 4); ctx.lineTo(-7.5, -8); ctx.closePath(); ctx.fill();
    drawStar4(ctx, 0, -8, 14, 'rgba(254,240,138,0.85)', true);
    ctx.restore();
  } else {
    drawRim(ctx, '#fef08a', 2.6);
    drawTilted3DRingHalf(ctx, 132, 38, -0.35, false, '#fef08a', '#ffffff', 4.8, t, 16, 0.9);
    drawTilted3DRingHalf(ctx, 114, 30, 0.31, false, '#fbbf24', '#ffffff', 2.8, t, 12, -1.1);
    const fAng = (-52 + Math.sin(t * 1.4) * 28) * Math.PI / 180;
    drawStar4(ctx, Math.cos(fAng) * REF_R, Math.sin(fAng) * REF_R, 13, '#ffffff', true);
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 16; i++) {
      const life = ((t * 0.36 + i / 16) % 1);
      const yy = 98 - life * 215;
      const xx = Math.sin(i * 7.3) * 96 + Math.sin(t * 2.5 + i) * 14;
      const a = Math.sin(life * Math.PI);
      ctx.fillStyle = i % 3 === 0 ? `rgba(255,255,255,${a * 0.92})` : `rgba(254,240,138,${a * 0.92})`;
      ctx.beginPath(); ctx.arc(xx, yy, (1.6 + (i % 3) * 1.1) * (0.85 + energy * 0.4), 0, TAU); ctx.fill();
    }
    ctx.restore();
  }
}

// ---- 2. ABYSSAL VOLT ULTRA ----
function drawOniHornUltra(ctx, side, glow) {
  ctx.save();
  ctx.scale(side, 1);
  ctx.translate(40, -50);
  const g = ctx.createLinearGradient(0, 14, 44, -62);
  g.addColorStop(0, '#09090b'); g.addColorStop(0.40, '#1e1b4b'); g.addColorStop(0.78, '#06b6d4'); g.addColorStop(1, '#ecfeff');
  ctx.beginPath();
  ctx.moveTo(-8, 20);
  ctx.bezierCurveTo(24, 8, 48, -24, 38, -64);
  ctx.bezierCurveTo(24, -34, 8, -12, -18, 4);
  ctx.closePath();
  ctx.fillStyle = g;
  ctx.shadowColor = `rgba(56,249,255,${0.55 + glow * 0.4})`; ctx.shadowBlur = 14;
  ctx.fill();
  ctx.strokeStyle = '#67e8f9'; ctx.lineWidth = 1.6; ctx.stroke();
  ctx.shadowBlur = 0;
  // Electro spur
  ctx.fillStyle = '#1e1b4b'; ctx.strokeStyle = '#c084fc'; ctx.lineWidth = 1.3;
  ctx.beginPath(); ctx.moveTo(12, 4); ctx.lineTo(44, -18); ctx.lineTo(24, 10); ctx.closePath(); ctx.fill(); ctx.stroke();
  // Etched cyan rune bands
  ctx.strokeStyle = `rgba(56,249,255,${0.65 + glow * 0.35})`; ctx.lineWidth = 1.6; ctx.lineCap = 'round';
  for (let r = 0; r < 3; r++) {
    const ry = -10 - r * 14, rx = 6 + r * 8;
    ctx.beginPath(); ctx.moveTo(rx - 6, ry + 3); ctx.lineTo(rx + 8, ry - 4); ctx.stroke();
  }
  ctx.restore();
}

function drawAbyssalVolt(ctx, layer, t, surge = 0) {
  const energy = Math.pow(Math.max(0, Math.sin(t * 6.5)), 4) * 0.7 + surge;
  if (layer === 'back') {
    const pg = ctx.createRadialGradient(0, 0, REF_R * 0.65, 0, 0, 152);
    pg.addColorStop(0, `rgba(139,92,246,${0.32 + energy * 0.32})`);
    pg.addColorStop(0.52, `rgba(6,182,212,${0.26 + energy * 0.22})`);
    pg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = pg; ctx.beginPath(); ctx.arc(0, 0, 152, 0, TAU); ctx.fill();
    drawOniHornUltra(ctx, -1, energy);
    drawOniHornUltra(ctx, 1, energy);
    for (let i = 0; i < 8; i++) {
      const ang = (i / 8) * TAU + t * 0.72;
      const rr = REF_R + 34 + Math.sin(t * 3 + i * 2) * 6 + energy * 9;
      const px = Math.cos(ang) * rr, py = Math.sin(ang) * rr;
      const tx = Math.cos(ang - 0.18) * rr, ty = Math.sin(ang - 0.18) * rr;
      const col = i % 2 ? '#38f9ff' : '#c084fc';
      ctx.save(); ctx.globalCompositeOperation = 'lighter';
      ctx.strokeStyle = col; ctx.globalAlpha = 0.55; ctx.lineWidth = 2.4; ctx.lineCap = 'round';
      ctx.beginPath(); ctx.moveTo(tx, ty); ctx.lineTo(px, py); ctx.stroke();
      ctx.restore();
      ctx.save(); ctx.translate(px, py); ctx.rotate(ang + 0.5);
      ctx.fillStyle = '#090d18'; ctx.strokeStyle = col; ctx.lineWidth = 1.6;
      ctx.beginPath(); ctx.moveTo(0, -11); ctx.lineTo(5.5, 0); ctx.lineTo(0, 11); ctx.lineTo(-5.5, 0); ctx.closePath();
      ctx.fill(); ctx.stroke();
      ctx.restore();
    }
    const shift = 2.5 + energy * 4.5;
    ctx.save(); ctx.globalCompositeOperation = 'lighter'; ctx.lineWidth = 2.8;
    ctx.strokeStyle = `rgba(255,40,120,${0.35 + energy * 0.45})`; ctx.beginPath(); ctx.arc(-shift, 0, REF_R + 7, 0, TAU); ctx.stroke();
    ctx.strokeStyle = `rgba(56,249,255,${0.45 + energy * 0.45})`; ctx.beginPath(); ctx.arc(shift, 0, REF_R + 7, 0, TAU); ctx.stroke();
    ctx.restore();
  } else {
    drawRim(ctx, '#38f9ff', 2.6);
    const snapTick = Math.floor(t * 16);
    // Horn-tip to horn-tip voltage crown arc
    strokeBolt(ctx, makeFractalBolt(-76, -110, 76, -110, 16 + energy * 12, (snapTick + 3) * 191), '#c084fc', 1.7 + energy * 0.9);
    const arcCount = energy > 0.30 ? 5 : 4;
    for (let k = 0; k < arcCount; k++) {
      const a1 = (snapTick * 1.7 + k * 1.65) % TAU;
      const a2 = a1 + 1.15 + (k % 2) * 0.55;
      const r1 = REF_R + 3, r2 = REF_R + 28 + (k % 2) * 16;
      const pts = makeFractalBolt(Math.cos(a1) * r1, Math.sin(a1) * r1, Math.cos(a2) * r2, Math.sin(a2) * r2, 19 + energy * 13, (snapTick + 1) * 97 + k * 313);
      strokeBolt(ctx, pts, k % 2 === 0 ? '#38f9ff' : '#c084fc', 1.9 + energy);
      const mid = pts[Math.floor(pts.length * 0.5)];
      strokeBolt(ctx, makeFractalBolt(mid[0], mid[1], mid[0] + Math.cos(a2 + 0.55) * 34, mid[1] + Math.sin(a2 + 0.55) * 34, 11, (snapTick + 5) * 53 + k * 71), '#67e8f9', 1.15);
    }
    for (let i = 0; i < 8; i++) {
      const a = (snapTick * 2.3 + i * 0.82) % TAU, r = REF_R + 12 + (i % 4) * 10;
      drawStar4(ctx, Math.cos(a) * r, Math.sin(a) * r, 4 + (i % 2) * 2.5, '#ffffff', true);
    }
  }
}

// ---- 3. KINTSUGI INK ULTRA ----
function drawKintsugi(ctx, layer, t, surge = 0) {
  const energy = Math.pow(Math.max(0, Math.sin(t * 4.2)), 4) * 0.4 + surge;
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, REF_R * 0.75, 0, 0, 150);
    bg.addColorStop(0, `rgba(245,208,138,${0.28 + energy * 0.22})`);
    bg.addColorStop(0.58, 'rgba(180,83,9,0.16)');
    bg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 150, 0, TAU); ctx.fill();
    for (let i = 0; i < 14; i++) {
      const a = (i / 14) * TAU + t * 0.18, r = REF_R + 28 + (i % 4) * 11;
      const dx = Math.cos(a) * r, dy = Math.sin(a) * r;
      ctx.fillStyle = 'rgba(9,9,11,0.82)'; ctx.beginPath(); ctx.arc(dx, dy, 3.0 + (i % 3) * 2.4, 0, TAU); ctx.fill();
      if (i % 3 === 0) { ctx.fillStyle = 'rgba(253,224,132,0.65)'; ctx.beginPath(); ctx.arc(dx + 2, dy - 2, 1.6 + (i % 2), 0, TAU); ctx.fill(); }
    }
  } else {
    drawRim(ctx, '#f5d08a', 2.4);
    const brushRot = t * 0.34;
    for (const off of [0, 3.42]) {
      const segs = 34, arcTotal = off === 0 ? 3.6 : 2.35;
      for (let i = 0; i < segs; i++) {
        const f = i / segs;
        const ang0 = brushRot + off + f * arcTotal;
        const ang1 = brushRot + off + (f + 1.35 / segs) * arcTotal;
        const taper = Math.sin(f * Math.PI);
        const w = taper * (off === 0 ? 22 : 18);
        if (w < 0.8) continue;
        const rr = REF_R + 12 + Math.sin(f * Math.PI * 3) * 3.8;
        ctx.strokeStyle = '#09090b'; ctx.lineWidth = w + 3.5; ctx.lineCap = 'round';
        ctx.beginPath(); ctx.arc(0, 0, rr, ang0, ang1); ctx.stroke();
        const shine = 0.55 + 0.45 * Math.sin(f * 10 - t * 3.8);
        const vr = rr + Math.sin(f * 14) * 2.6;
        ctx.strokeStyle = `rgba(253,224,132,${taper * (0.72 + shine * 0.28)})`;
        ctx.lineWidth = Math.max(1.3, w * 0.26);
        ctx.beginPath(); ctx.arc(0, 0, vr, ang0, ang1); ctx.stroke();
        if (i % 5 === 2 && taper > 0.4) {
          ctx.strokeStyle = `rgba(254,249,195,${taper * 0.85})`; ctx.lineWidth = 1.2;
          ctx.beginPath(); ctx.moveTo(Math.cos(ang0) * vr, Math.sin(ang0) * vr);
          ctx.lineTo(Math.cos(ang0 + 0.11) * (vr + 8), Math.sin(ang0 + 0.11) * (vr + 8)); ctx.stroke();
        }
      }
    }
    for (let i = 0; i < 18; i++) {
      const ang = (i / 18) * TAU - t * (0.25 + (i % 4) * 0.08);
      const rr = REF_R + 12 + (i % 5) * 9.5 + Math.sin(t * 1.8 + i * 1.4) * 4.5 + energy * 10;
      const glint = Math.pow(Math.abs(Math.sin(t * 2.6 + i * 1.4)), 3);
      const sz = 2.2 + (i % 3) * 1.6;
      ctx.save(); ctx.translate(Math.cos(ang) * rr, Math.sin(ang) * rr); ctx.rotate(t + i * 1.4);
      ctx.fillStyle = glint > 0.72 ? '#ffffff' : `rgba(251,191,36,${0.50 + glint * 0.50})`;
      ctx.fillRect(-sz, -sz * 0.45, sz * 2, sz * 0.9);
      ctx.restore();
    }
    // Swaying Crimson Hanko Seal + 5 silk tassels
    ctx.save();
    ctx.translate(-REF_R * 0.82, REF_R * 0.74);
    ctx.rotate(Math.sin(t * 2.2) * 0.15);
    ctx.strokeStyle = '#ef4444'; ctx.lineWidth = 2.4; ctx.beginPath(); ctx.moveTo(0, -16); ctx.lineTo(0, 0); ctx.stroke();
    ctx.fillStyle = '#fde047'; ctx.beginPath(); ctx.arc(0, -2, 3.2, 0, TAU); ctx.fill();
    ctx.fillStyle = '#991b1b'; ctx.shadowColor = 'rgba(220,38,38,0.7)'; ctx.shadowBlur = 12;
    ctx.beginPath(); if (ctx.roundRect) ctx.roundRect(-14.5, 0, 29, 29, 5.5); else ctx.rect(-14.5, 0, 29, 29); ctx.fill();
    ctx.shadowBlur = 0;
    ctx.fillStyle = '#dc2626';
    ctx.beginPath(); if (ctx.roundRect) ctx.roundRect(-13, 1.5, 26, 26, 4.5); else ctx.rect(-13, 1.5, 26, 26); ctx.fill();
    ctx.strokeStyle = '#fef08a'; ctx.lineWidth = 1.4; ctx.strokeRect(-9.5, 5, 19, 19);
    ctx.fillStyle = '#fffbeb'; ctx.font = '700 14px serif'; ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
    ctx.fillText('音', 0, 15);
    ctx.lineWidth = 1.6; ctx.lineCap = 'round';
    for (const dx of [-5, -2.5, 0, 2.5, 5]) {
      ctx.strokeStyle = dx === 0 ? '#fde047' : '#f87171';
      ctx.beginPath(); ctx.moveTo(dx * 0.55, 29);
      ctx.quadraticCurveTo(dx + Math.sin(t * 3 + dx) * 3.5, 39, dx * 1.45, 49); ctx.stroke();
    }
    ctx.restore();
  }
}

// ---- 4. BLOOD LYCORIS ULTRA ----
function drawSpiderLilyUltra(ctx, x, y, sc, rot) {
  ctx.save(); ctx.translate(x, y); ctx.rotate(rot);
  for (let i = 0; i < 9; i++) {
    ctx.save(); ctx.rotate((i / 9) * TAU);
    const len = (36 + (i % 2) * 6) * sc, w = 7.8 * sc;
    const g = ctx.createLinearGradient(0, 0, len, 0);
    g.addColorStop(0, '#450a0a'); g.addColorStop(0.38, '#dc2626'); g.addColorStop(0.82, '#ff3355'); g.addColorStop(1, '#ffe4e6');
    ctx.fillStyle = g;
    ctx.beginPath();
    ctx.moveTo(0, 0);
    ctx.bezierCurveTo(len * 0.34, -w * 1.15, len * 0.78, -w * 0.95, len, -w * 0.35);
    ctx.bezierCurveTo(len * 0.74, w * 0.38, len * 0.32, w * 0.50, 0, 0);
    ctx.closePath(); ctx.fill();
    ctx.strokeStyle = 'rgba(254,205,211,0.55)'; ctx.lineWidth = 0.8;
    ctx.beginPath(); ctx.moveTo(3 * sc, 0); ctx.lineTo(len * 0.84, -w * 0.25); ctx.stroke();
    ctx.restore();
  }
  ctx.fillStyle = '#7f1d1d'; ctx.beginPath(); ctx.arc(0, 0, 6.5 * sc, 0, TAU); ctx.fill();
  ctx.fillStyle = '#fde047'; ctx.beginPath(); ctx.arc(0, 0, 3.8 * sc, 0, TAU); ctx.fill();
  ctx.restore();
}

function drawLycoris(ctx, layer, t, surge = 0) {
  const pulse = 0.5 + 0.5 * Math.sin(t * 2.8) + surge * 0.6;
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(-18, -22, 20, 0, 0, 154);
    bg.addColorStop(0, `rgba(239,68,68,${0.36 + pulse * 0.18})`);
    bg.addColorStop(0.55, 'rgba(127,29,29,0.18)');
    bg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 154, 0, TAU); ctx.fill();
    const mx = -42, my = -48, mr = 58;
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    ctx.strokeStyle = 'rgba(239,68,68,0.32)'; ctx.lineWidth = 3.5;
    ctx.beginPath(); ctx.arc(mx, my, mr * 1.12, 0, TAU); ctx.stroke();
    ctx.restore();
    const mg = ctx.createLinearGradient(mx - mr, my - mr, mx + mr, my + mr);
    mg.addColorStop(0, '#fecaca'); mg.addColorStop(0.40, '#ef4444'); mg.addColorStop(1, '#7f1d1d');
    ctx.fillStyle = mg; ctx.shadowColor = 'rgba(239,68,68,0.75)'; ctx.shadowBlur = 16;
    ctx.beginPath();
    ctx.moveTo(mx + mr * 0.48, my - mr * 0.88);
    ctx.bezierCurveTo(mx - mr * 0.86, my - mr * 0.76, mx - mr * 0.96, my + mr * 0.74, mx + mr * 0.48, my + mr * 0.88);
    ctx.bezierCurveTo(mx - mr * 0.28, my + mr * 0.50, mx - mr * 0.28, my - mr * 0.50, mx + mr * 0.48, my - mr * 0.88);
    ctx.closePath(); ctx.fill(); ctx.shadowBlur = 0;
    const sw = Math.sin(t * 1.8) * 0.095;
    drawSpiderLilyUltra(ctx, 68, -54, 1.08, 0.31 + sw);
    drawSpiderLilyUltra(ctx, -66, 54, 1.22, -0.42 - sw);
    drawSpiderLilyUltra(ctx, 62, 62, 0.82, 0.76 + sw * 0.7);
  } else {
    drawRim(ctx, '#ff4d6d', 2.6);
    const sway = Math.sin(t * 2.6) * 8;
    for (let k = 0; k < 10; k++) {
      const fl = k < 5, idx = k % 5;
      const sx = fl ? -66 : 68, sy = fl ? 54 : -54;
      const ex = (fl ? -6 + idx * 18 : 10 - idx * 18) + sway * (idx + 1) * 0.18;
      const ey = fl ? 80 - idx * 15 : -76 + idx * 16;
      const cpx = (sx + ex) * 0.5 + (fl ? -18 : 18), cpy = (sy + ey) * 0.5 + (fl ? 30 : -30);
      ctx.strokeStyle = 'rgba(251,113,133,0.88)'; ctx.lineWidth = 1.7; ctx.lineCap = 'round';
      ctx.beginPath(); ctx.moveTo(sx, sy); ctx.quadraticCurveTo(cpx, cpy, ex, ey); ctx.stroke();
      ctx.save(); ctx.globalCompositeOperation = 'lighter';
      ctx.fillStyle = '#fef08a'; ctx.beginPath(); ctx.arc(ex, ey, 3.2, 0, TAU); ctx.fill();
      ctx.restore();
    }
    for (let i = 0; i < 14; i++) {
      const life = ((t * 0.24 + i / 14) % 1);
      const px = 96 - life * 204, py = -76 + life * 168 + Math.sin(t * 2.4 + i * 1.7) * 18;
      const a = Math.sin(life * Math.PI);
      ctx.save(); ctx.translate(px, py); ctx.rotate(t * 1.4 + i * 0.55);
      ctx.fillStyle = i % 3 === 0 ? `rgba(252,165,165,${a * 0.94})` : `rgba(255,46,85,${a * 0.94})`;
      ctx.beginPath(); ctx.moveTo(-8, 0); ctx.quadraticCurveTo(0, -4.6, 8, 0); ctx.quadraticCurveTo(0, 3.8, -8, 0); ctx.closePath(); ctx.fill();
      ctx.restore();
    }
  }
}

// ---- 5. AZURE INK DRAGON ULTRA ----
function drawCloudScroll(ctx, x, y, sc) {
  ctx.fillStyle = 'rgba(153,246,228,0.32)';
  ctx.beginPath(); ctx.ellipse(x, y, 26 * sc, 9 * sc, 0, 0, TAU); ctx.fill();
  ctx.beginPath(); ctx.arc(x - 10 * sc, y - 6 * sc, 11 * sc, 0, TAU); ctx.fill();
  ctx.beginPath(); ctx.arc(x + 8 * sc, y - 7 * sc, 13 * sc, 0, TAU); ctx.fill();
  ctx.strokeStyle = 'rgba(204,251,241,0.55)'; ctx.lineWidth = 1.6; ctx.lineCap = 'round';
  ctx.beginPath(); ctx.ellipse(x - 8 * sc, y - 3 * sc, 10 * sc, 7 * sc, 0, Math.PI, Math.PI * 2.15); ctx.stroke();
}

function drawAzurDragon(ctx, layer, t, surge = 0) {
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, 20, 0, 0, 152);
    bg.addColorStop(0, `rgba(45,212,191,${0.34 + surge * 0.25})`);
    bg.addColorStop(0.55, 'rgba(15,118,110,0.18)');
    bg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 152, 0, TAU); ctx.fill();
    const drift = Math.sin(t * 1.4) * 5;
    drawCloudScroll(ctx, -82 + drift, -52, 1.05);
    drawCloudScroll(ctx, 84 - drift, -46, 0.95);
    drawCloudScroll(ctx, -72 - drift, 64, 0.90);
    // 18 Overlapping Scalloped Jade Dragon Scales!
    ctx.lineCap = 'round';
    for (let i = 0; i < 18; i++) {
      const f = i / 17;
      const rad = ((175 + f * 215) * Math.PI) / 180;
      const rr = REF_R + 30 + Math.sin(f * Math.PI * 3 + t * 2.6) * 7;
      const sx = Math.cos(rad) * rr, sy = Math.sin(rad) * rr;
      const sr = 10 + Math.sin(f * Math.PI) * 6.5;
      if (i % 2 === 0) {
        ctx.strokeStyle = '#fde047'; ctx.lineWidth = 3.2;
        ctx.beginPath(); ctx.moveTo(sx, sy); ctx.lineTo(Math.cos(rad) * (rr + sr + 11), Math.sin(rad) * (rr + sr + 11)); ctx.stroke();
      }
      ctx.fillStyle = '#064e3b'; ctx.beginPath(); ctx.arc(sx, sy, sr + 2.2, 0, TAU); ctx.fill();
      const sg = ctx.createRadialGradient(sx - sr * 0.25, sy - sr * 0.25, 1, sx, sy, sr);
      sg.addColorStop(0, '#99f6e4'); sg.addColorStop(0.55, '#14b8a6'); sg.addColorStop(1, '#0f766e');
      ctx.fillStyle = sg; ctx.beginPath(); ctx.arc(sx, sy, sr, 0, TAU); ctx.fill();
      ctx.strokeStyle = 'rgba(253,224,71,0.6)'; ctx.lineWidth = 1.1; ctx.beginPath(); ctx.arc(sx, sy, sr * 0.72, 0, TAU); ctx.stroke();
    }
  } else {
    drawRim(ctx, '#2dd4bf', 2.6);
    const wag = Math.sin(t * 2.6) * 6;
    const traceTail = () => { ctx.beginPath(); ctx.moveTo(-84, 36); ctx.bezierCurveTo(-72, 78 + wag, -34, 92, -10, 78 - wag * 0.5); };
    ctx.lineCap = 'round';
    ctx.strokeStyle = '#064e3b'; ctx.lineWidth = 11; traceTail(); ctx.stroke();
    ctx.strokeStyle = '#2dd4bf'; ctx.lineWidth = 6.5; traceTail(); ctx.stroke();
    ctx.strokeStyle = '#fde047'; ctx.lineWidth = 1.8; traceTail(); ctx.stroke();
    // Fierce Sculpted Dragon Head + Branching 24K Antlers
    const bob = Math.sin(t * 2.6) * 3.8;
    ctx.save(); ctx.translate(52, 54 + bob); ctx.rotate(-0.42 + Math.sin(t * 1.4) * 0.08);
    ctx.strokeStyle = '#fde047'; ctx.lineCap = 'round';
    ctx.lineWidth = 3.8; ctx.beginPath(); ctx.moveTo(6, -9); ctx.lineTo(32, -34); ctx.stroke();
    ctx.strokeStyle = '#fef9c3'; ctx.lineWidth = 2.4; ctx.beginPath(); ctx.moveTo(18, -20); ctx.lineTo(16, -36); ctx.stroke();
    ctx.strokeStyle = '#fde047'; ctx.lineWidth = 2.8; ctx.beginPath(); ctx.moveTo(14, -4); ctx.lineTo(38, -18); ctx.stroke();
    ctx.fillStyle = '#0d9488'; ctx.beginPath(); ctx.moveTo(12, 6); ctx.bezierCurveTo(34, 14, 44, 2, 32, -10); ctx.closePath(); ctx.fill();
    const hg = ctx.createLinearGradient(-30, 0, 26, 0);
    hg.addColorStop(0, '#ccfbf1'); hg.addColorStop(0.45, '#14b8a6'); hg.addColorStop(1, '#064e3b');
    ctx.fillStyle = hg; ctx.strokeStyle = '#fde047'; ctx.lineWidth = 1.8;
    ctx.beginPath(); ctx.moveTo(-30, 2); ctx.bezierCurveTo(-18, -15, 14, -15, 26, -2); ctx.bezierCurveTo(16, 13, -12, 15, -30, 2); ctx.closePath();
    ctx.fill(); ctx.stroke();
    ctx.fillStyle = '#f59e0b'; ctx.beginPath(); ctx.arc(-4, -3, 4.5, 0, TAU); ctx.fill();
    ctx.fillStyle = '#ffffff'; ctx.beginPath(); ctx.arc(-4.5, -3.5, 2.1, 0, TAU); ctx.fill();
    ctx.strokeStyle = '#fde047'; ctx.lineWidth = 2.2;
    for (const wy of [-1, 1]) {
      ctx.beginPath(); ctx.moveTo(-25, wy * 3.5); ctx.bezierCurveTo(-46, wy * 18 + bob, -62, -wy * 14, -82, wy * 9 - bob); ctx.stroke();
    }
    ctx.restore();
    // Orbiting Blazing Dragon Pearl + comet tail
    for (let tr = 5; tr >= 0; tr--) {
      const pa = t * 1.3 - tr * 0.16;
      const px = Math.cos(pa) * (REF_R + 20), py = Math.sin(pa) * (REF_R + 20);
      ctx.save(); ctx.globalCompositeOperation = 'lighter';
      if (tr === 0) {
        const pg = ctx.createRadialGradient(px, py, 1, px, py, 18);
        pg.addColorStop(0, '#ffffff'); pg.addColorStop(0.32, '#fef08a'); pg.addColorStop(0.68, 'rgba(45,212,191,0.65)'); pg.addColorStop(1, 'transparent');
        ctx.fillStyle = pg; ctx.beginPath(); ctx.arc(px, py, 18, 0, TAU); ctx.fill();
        drawStar4(ctx, px, py, 11, '#ffffff', true);
      } else {
        ctx.fillStyle = `rgba(94,234,212,${(1 - tr / 6) * 0.55})`;
        ctx.beginPath(); ctx.arc(px, py, 7 - tr, 0, TAU); ctx.fill();
      }
      ctx.restore();
    }
  }
}

// ---- 6. CYBER MECHA ULTRA ----
function drawMechaWingUltra(ctx, side, thrust) {
  ctx.save(); ctx.scale(side, 1);
  const g = ctx.createLinearGradient(50, -22, 150, -86);
  g.addColorStop(0, '#94a3b8'); g.addColorStop(0.45, '#f8fafc'); g.addColorStop(1, '#38bdf8');
  ctx.fillStyle = g; ctx.strokeStyle = '#0f172a'; ctx.lineWidth = 1.6;
  ctx.beginPath(); ctx.moveTo(50, -22); ctx.lineTo(142, -86); ctx.lineTo(150, -58); ctx.lineTo(82, 2); ctx.closePath(); ctx.fill(); ctx.stroke();
  ctx.save(); ctx.globalCompositeOperation = 'lighter';
  ctx.strokeStyle = '#38f9ff'; ctx.lineWidth = 3.2; ctx.lineCap = 'round'; ctx.shadowColor = '#38f9ff'; ctx.shadowBlur = 10;
  ctx.beginPath(); ctx.moveTo(72, -22); ctx.lineTo(138, -68); ctx.stroke();
  ctx.restore();
  ctx.fillStyle = '#1e3a8a'; ctx.strokeStyle = '#38f9ff'; ctx.lineWidth = 1.5;
  ctx.beginPath(); ctx.moveTo(60, -2); ctx.lineTo(146, -22); ctx.lineTo(138, 4); ctx.lineTo(64, 14); ctx.closePath(); ctx.fill(); ctx.stroke();
  ctx.fillStyle = '#0f172a'; ctx.strokeStyle = '#facc15'; ctx.lineWidth = 1.4;
  ctx.beginPath(); ctx.moveTo(56, 16); ctx.lineTo(128, 32); ctx.lineTo(114, 54); ctx.lineTo(54, 34); ctx.closePath(); ctx.fill(); ctx.stroke();
  ctx.save(); ctx.globalCompositeOperation = 'lighter';
  const jl = 32 + thrust * 26;
  ctx.fillStyle = 'rgba(56,249,255,0.72)'; ctx.beginPath(); ctx.moveTo(96, 38); ctx.lineTo(96 + jl * 0.58, 38 + jl); ctx.lineTo(74, 35); ctx.closePath(); ctx.fill();
  ctx.fillStyle = 'rgba(255,255,255,0.92)'; ctx.beginPath(); ctx.moveTo(90, 37); ctx.lineTo(90 + jl * 0.36, 37 + jl * 0.65); ctx.lineTo(80, 36); ctx.closePath(); ctx.fill();
  ctx.restore();
  ctx.restore();
}

function drawCyberMecha(ctx, layer, t, surge = 0) {
  const thrust = 0.5 + 0.5 * Math.sin(t * 7.2) + surge;
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, 20, 0, 0, 152);
    bg.addColorStop(0, `rgba(56,249,255,${0.30 + thrust * 0.16})`);
    bg.addColorStop(0.62, 'rgba(29,78,216,0.18)'); bg.addColorStop(1, 'transparent');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 152, 0, TAU); ctx.fill();
    drawMechaWingUltra(ctx, -1, thrust);
    drawMechaWingUltra(ctx, 1, thrust);
  } else {
    drawRim(ctx, '#f8fafc', 2.8);
    for (let k = 0; k < 4; k++) {
      const a0 = t * 1.1 + (k * Math.PI) / 2;
      ctx.strokeStyle = 'rgba(56,249,255,0.90)'; ctx.lineWidth = 3.2;
      ctx.beginPath(); ctx.arc(0, 0, REF_R + 9, a0, a0 + 0.48); ctx.stroke();
      const ta = a0 + 0.78;
      ctx.strokeStyle = '#facc15'; ctx.lineWidth = 2.2;
      ctx.beginPath(); ctx.moveTo(Math.cos(ta) * (REF_R + 5), Math.sin(ta) * (REF_R + 5));
      ctx.lineTo(Math.cos(ta) * (REF_R + 14), Math.sin(ta) * (REF_R + 14)); ctx.stroke();
    }
    const vy = -REF_R - 4;
    for (const side of [-1, 1]) {
      ctx.save(); ctx.translate(0, vy); ctx.scale(side, 1);
      ctx.fillStyle = '#f8fafc'; ctx.strokeStyle = '#0f172a'; ctx.lineWidth = 1.2;
      ctx.beginPath(); ctx.moveTo(4, -4); ctx.lineTo(54, -54); ctx.lineTo(48, -36); ctx.lineTo(10, 4); ctx.closePath(); ctx.fill(); ctx.stroke();
      const fg = ctx.createLinearGradient(0, 0, 82, -44);
      fg.addColorStop(0, '#92400e'); fg.addColorStop(0.45, '#facc15'); fg.addColorStop(1, '#fef9c3');
      ctx.fillStyle = fg; ctx.lineWidth = 1.5;
      ctx.beginPath(); ctx.moveTo(0, 4); ctx.lineTo(82, -44); ctx.lineTo(72, -20); ctx.lineTo(6, 16); ctx.closePath(); ctx.fill(); ctx.stroke();
      ctx.strokeStyle = 'rgba(255,255,255,0.85)'; ctx.lineWidth = 1.2;
      ctx.beginPath(); ctx.moveTo(6, 6); ctx.lineTo(72, -34); ctx.stroke();
      ctx.restore();
    }
    ctx.fillStyle = '#dc2626'; ctx.strokeStyle = '#fecaca'; ctx.lineWidth = 1.4;
    ctx.beginPath(); ctx.moveTo(0, vy - 15); ctx.lineTo(11, vy + 2); ctx.lineTo(0, vy + 18); ctx.lineTo(-11, vy + 2); ctx.closePath(); ctx.fill(); ctx.stroke();
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    ctx.fillStyle = '#4ade80'; ctx.beginPath(); ctx.arc(0, vy + 2, 3.5, 0, TAU); ctx.fill();
    ctx.restore();
    ctx.strokeStyle = '#38f9ff'; ctx.lineWidth = 2.8; ctx.lineCap = 'round';
    ctx.beginPath(); ctx.moveTo(-26, REF_R + 10); ctx.lineTo(0, REF_R + 24); ctx.lineTo(26, REF_R + 10); ctx.stroke();
  }
}

// ---- 7. MIDNIGHT MOTH ULTRA ----
function drawMothWingUltra(ctx, side, flap) {
  ctx.save();
  ctx.scale(side * (0.94 + flap * 0.08), 1);
  ctx.rotate(flap * 0.11);
  const fg = ctx.createLinearGradient(34, 0, 150, -56);
  fg.addColorStop(0, '#1e1b4b'); fg.addColorStop(0.45, '#4338ca'); fg.addColorStop(0.82, '#a78bfa'); fg.addColorStop(1, '#f1f5f9');
  ctx.fillStyle = fg; ctx.strokeStyle = 'rgba(226,232,240,0.85)'; ctx.lineWidth = 1.8;
  ctx.beginPath();
  ctx.moveTo(34, -8); ctx.bezierCurveTo(78, -94, 152, -88, 150, -22); ctx.bezierCurveTo(144, 18, 96, 28, 40, 12); ctx.closePath();
  ctx.fill(); ctx.stroke();
  ctx.strokeStyle = 'rgba(224,231,255,0.40)'; ctx.lineWidth = 1.1;
  for (const vy of [-54, -34, -14, 4]) {
    ctx.beginPath(); ctx.moveTo(42, 0); ctx.quadraticCurveTo(90, vy * 0.6, 138, vy); ctx.stroke();
  }
  const hg = ctx.createLinearGradient(36, 12, 94, 122);
  hg.addColorStop(0, '#1e1b4b'); hg.addColorStop(0.65, '#4c1d95'); hg.addColorStop(1, '#c4b5fd');
  ctx.fillStyle = hg; ctx.strokeStyle = 'rgba(196,181,253,0.8)'; ctx.lineWidth = 1.4;
  ctx.beginPath();
  ctx.moveTo(36, 12); ctx.bezierCurveTo(100, 20, 122, 68, 94, 122); ctx.bezierCurveTo(78, 92, 62, 74, 30, 46); ctx.closePath();
  ctx.fill(); ctx.stroke();
  // Primary + secondary iridescent eyespots
  ctx.fillStyle = '#090d18'; ctx.beginPath(); ctx.arc(104, -34, 15.5, 0, TAU); ctx.fill();
  ctx.strokeStyle = '#38f9ff'; ctx.lineWidth = 2.4; ctx.beginPath(); ctx.arc(104, -34, 11, 0, TAU); ctx.stroke();
  ctx.strokeStyle = '#c084fc'; ctx.lineWidth = 1.6; ctx.beginPath(); ctx.arc(104, -34, 7, 0, TAU); ctx.stroke();
  ctx.fillStyle = '#f8fafc'; ctx.beginPath(); ctx.arc(102, -36, 4.2, 0, TAU); ctx.fill();
  ctx.fillStyle = '#090d18'; ctx.beginPath(); ctx.arc(78, 50, 8.5, 0, TAU); ctx.fill();
  ctx.strokeStyle = '#a78bfa'; ctx.lineWidth = 1.6; ctx.beginPath(); ctx.arc(78, 50, 5.5, 0, TAU); ctx.stroke();
  ctx.fillStyle = '#ffffff'; ctx.beginPath(); ctx.arc(78, 50, 2.2, 0, TAU); ctx.fill();
  ctx.restore();
}

function drawMidnightMoth(ctx, layer, t, surge = 0) {
  const flap = Math.sin(t * 2.4) * (1 + surge * 0.45);
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, 20, 0, 0, 152);
    bg.addColorStop(0, 'rgba(167,139,250,0.34)'); bg.addColorStop(0.6, 'rgba(49,46,129,0.22)'); bg.addColorStop(1, 'transparent');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 152, 0, TAU); ctx.fill();
    drawMothWingUltra(ctx, -1, flap);
    drawMothWingUltra(ctx, 1, flap);
    drawTilted3DRingHalf(ctx, 126, 34, 0.24, true, '#c4b5fd', '#ffffff', 2.8, t, 14, 0.8);
    // Triple-Moon Goddess silver crest
    const my = -REF_R - 26 + Math.sin(t * 2.6) * 3;
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    ctx.fillStyle = 'rgba(167,139,250,0.45)'; ctx.beginPath(); ctx.arc(0, my, 14, 0, TAU); ctx.fill();
    ctx.restore();
    ctx.fillStyle = '#f8fafc'; ctx.beginPath(); ctx.arc(0, my, 8.5, 0, TAU); ctx.fill();
    ctx.strokeStyle = '#e2e8f0'; ctx.lineWidth = 2.6; ctx.lineCap = 'round';
    ctx.beginPath(); ctx.arc(-22, my, 10, 2.0, 4.28); ctx.stroke();
    ctx.beginPath(); ctx.arc(22, my, 10, -1.14, 1.14); ctx.stroke();
  } else {
    drawRim(ctx, '#e2e8f0', 2.4);
    drawTilted3DRingHalf(ctx, 126, 34, 0.24, false, '#c4b5fd', '#ffffff', 3.0, t, 14, 0.8);
    ctx.strokeStyle = '#f1f5f9'; ctx.lineWidth = 2.0; ctx.lineCap = 'round';
    for (const side of [-1, 1]) {
      ctx.beginPath(); ctx.moveTo(side * 12, -REF_R);
      ctx.bezierCurveTo(side * 28, -REF_R - 34, side * 50, -REF_R - 42, side * 60, -REF_R - 26); ctx.stroke();
    }
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 14; i++) {
      const f = ((i / 14 + t * 0.22) % 1), ang = f * Math.PI, rr = REF_R + 12 + Math.sin(f * Math.PI * 4) * 8;
      const sx = Math.cos(ang) * rr * 1.18, sy = Math.sin(ang) * rr * 0.54 + 22, a = Math.sin(f * Math.PI);
      if (i % 3 === 0) drawStar4(ctx, sx, sy, 7.2 * a, `rgba(255,255,255,${a})`, true);
      else { ctx.fillStyle = `rgba(196,181,253,${a * 0.88})`; ctx.beginPath(); ctx.arc(sx, sy, 2.5, 0, TAU); ctx.fill(); }
    }
    ctx.restore();
  }
}

// ---- 8. GOTHIC CRIMSON ROSE ULTRA ----
function drawVelvetRoseUltra(ctx, x, y, sc) {
  const b = 22 * sc;
  // Emerald leaves beneath rose
  for (const deg of [-145, -35, 85]) {
    ctx.save(); ctx.translate(x, y); ctx.rotate((deg * Math.PI) / 180);
    ctx.fillStyle = '#064e3b'; ctx.strokeStyle = 'rgba(52,211,153,0.45)'; ctx.lineWidth = 0.9;
    ctx.beginPath(); ctx.moveTo(0, 0); ctx.bezierCurveTo(b * 0.55, -b * 0.45, b * 1.15, -b * 0.30, b * 1.45, 0);
    ctx.bezierCurveTo(b * 1.15, b * 0.30, b * 0.55, b * 0.45, 0, 0); ctx.closePath(); ctx.fill(); ctx.stroke();
    ctx.restore();
  }
  const tiers = [
    [5, b * 0.95, '#4c0519', '#9f1239'],
    [5, b * 0.66, '#881337', '#e11d48'],
    [4, b * 0.40, '#be123c', '#fb7185'],
  ];
  tiers.forEach(([cnt, rad, c0, c1], ti) => {
    const bo = (ti * 34 * Math.PI) / 180;
    for (let i = 0; i < cnt; i++) {
      ctx.save(); ctx.translate(x, y); ctx.rotate(bo + (i / cnt) * TAU);
      const g = ctx.createLinearGradient(0, -rad, 0, 0);
      g.addColorStop(0, c1); g.addColorStop(1, c0);
      ctx.fillStyle = g; ctx.strokeStyle = 'rgba(255,228,230,0.42)'; ctx.lineWidth = 0.85;
      ctx.beginPath();
      ctx.moveTo(-rad * 0.42, -rad * 0.15);
      ctx.bezierCurveTo(-rad * 0.65, -rad * 0.98, rad * 0.65, -rad * 0.98, rad * 0.42, -rad * 0.15);
      ctx.bezierCurveTo(rad * 0.22, -rad * 0.38, -rad * 0.22, -rad * 0.38, -rad * 0.42, -rad * 0.15);
      ctx.closePath(); ctx.fill(); ctx.stroke();
      ctx.restore();
    }
  });
  ctx.strokeStyle = '#ffe4e6'; ctx.lineWidth = 1.6; ctx.lineCap = 'round';
  ctx.beginPath(); ctx.arc(x, y, b * 0.18, 0.45, 4.4); ctx.stroke();
}

function drawGothicRose(ctx, layer, t, surge = 0) {
  const pulse = 0.5 + 0.5 * Math.sin(t * 2.5) + surge * 0.5;
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, 20, 0, 0, 152);
    bg.addColorStop(0, `rgba(225,29,72,${0.32 + pulse * 0.16})`);
    bg.addColorStop(0.58, 'rgba(88,28,135,0.24)'); bg.addColorStop(1, 'transparent');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 152, 0, TAU); ctx.fill();
    // Stained-glass rose window spokes
    ctx.strokeStyle = 'rgba(192,132,252,0.34)'; ctx.lineWidth = 1.8;
    for (let i = 0; i < 8; i++) {
      const r = ((-165 + i * 21.4) * Math.PI) / 180;
      ctx.beginPath(); ctx.moveTo(Math.cos(r) * REF_R, Math.sin(r) * REF_R); ctx.lineTo(Math.cos(r) * 116, Math.sin(r) * 116); ctx.stroke();
    }
    const arch = () => {
      ctx.beginPath(); ctx.moveTo(-94, 74); ctx.bezierCurveTo(-104, -36, -58, -96, 0, -134); ctx.bezierCurveTo(58, -96, 104, -36, 94, 74);
    };
    ctx.lineCap = 'round';
    ctx.strokeStyle = '#09090b'; ctx.lineWidth = 10; arch(); ctx.stroke();
    ctx.strokeStyle = 'rgba(168,85,247,0.80)'; ctx.lineWidth = 2.4; arch(); ctx.stroke();
    ctx.strokeStyle = '#e9d5ff'; ctx.lineWidth = 2.5;
    ctx.beginPath(); ctx.moveTo(0, -146); ctx.lineTo(0, -122); ctx.moveTo(-8, -137); ctx.lineTo(8, -137); ctx.stroke();
    // Twin flickering gothic candle flames
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    for (const side of [-1, 1]) {
      const fx = side * 86, fy = -42 + Math.sin(t * 4.2 + side) * 3;
      ctx.fillStyle = 'rgba(192,132,252,0.42)'; ctx.beginPath(); ctx.arc(fx, fy, 14, 0, TAU); ctx.fill();
      ctx.fillStyle = '#f5d0fe';
      ctx.beginPath(); ctx.moveTo(fx, fy - 14); ctx.quadraticCurveTo(fx + 6, fy, fx, fy + 6); ctx.quadraticCurveTo(fx - 6, fy, fx, fy - 14); ctx.closePath(); ctx.fill();
    }
    ctx.restore();
  } else {
    drawRim(ctx, '#f43f5e', 2.5);
    const vine = () => { ctx.beginPath(); ctx.moveTo(-76, 32); ctx.bezierCurveTo(-34, 92, 40, 90, 78, 30); };
    ctx.lineCap = 'round';
    ctx.strokeStyle = '#09090b'; ctx.lineWidth = 6.2; vine(); ctx.stroke();
    ctx.strokeStyle = '#be123c'; ctx.lineWidth = 1.8; vine(); ctx.stroke();
    drawVelvetRoseUltra(ctx, -56, 50, 1.15);
    drawVelvetRoseUltra(ctx, -24, 72, 0.82);
    drawVelvetRoseUltra(ctx, 58, -48, 0.96);
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 12; i++) {
      const life = ((t * 0.24 + i / 12) % 1), a = Math.sin(life * Math.PI);
      ctx.fillStyle = i % 2 === 0 ? `rgba(225,29,72,${a * 0.92})` : `rgba(192,132,252,${a * 0.92})`;
      ctx.beginPath(); ctx.arc(Math.sin(i * 4.7) * 90 + Math.sin(t * 2.2 + i) * 12, -88 + life * 190, 2.3 + (i % 3), 0, TAU); ctx.fill();
    }
    ctx.restore();
  }
}

// ---- 9. CYBER NEKO PRO ULTRA ----
function drawCatEarUltra(ctx, side, eq, ph) {
  ctx.save(); ctx.scale(side, 1); ctx.translate(38, -48);
  const og = ctx.createLinearGradient(-16, 16, 30, -60);
  og.addColorStop(0, '#090d16'); og.addColorStop(0.65, '#1e293b'); og.addColorStop(1, '#0f172a');
  ctx.fillStyle = og; ctx.strokeStyle = '#38f9ff'; ctx.lineWidth = 2.2; ctx.lineJoin = 'round';
  ctx.beginPath(); ctx.moveTo(-20, 16); ctx.lineTo(26, -62); ctx.lineTo(46, 12); ctx.closePath(); ctx.fill(); ctx.stroke();
  const ig = ctx.createLinearGradient(14, 8, 22, -42);
  ig.addColorStop(0, `rgba(255,77,157,${0.65 + eq * 0.35})`); ig.addColorStop(1, 'rgba(56,249,255,0.88)');
  ctx.fillStyle = ig;
  ctx.beginPath(); ctx.moveTo(-6, 8); ctx.lineTo(22, -42); ctx.lineTo(34, 6); ctx.closePath(); ctx.fill();
  ctx.lineWidth = 2.2; ctx.lineCap = 'round';
  for (let b = 0; b < 5; b++) {
    const by = 2 - b * 7.2, lv = 0.55 + 0.45 * Math.sin(ph + b * 1.1), bw = (20 - b * 3.2) * lv;
    ctx.strokeStyle = b >= 3 ? '#fef08a' : '#ffffff';
    ctx.beginPath(); ctx.moveTo(16 - bw * 0.5, by); ctx.lineTo(16 + bw * 0.5, by); ctx.stroke();
  }
  if (side < 0) {
    ctx.strokeStyle = '#f8fafc'; ctx.lineWidth = 1.9;
    for (const ry of [-26, -15]) { ctx.beginPath(); ctx.arc(36, ry, 4.6, 0, TAU); ctx.stroke(); }
  }
  ctx.restore();
}

function drawNeonNeko(ctx, layer, t, surge = 0) {
  const eq = Math.min(1, 0.5 + 0.5 * Math.sin(t * 7.5) + surge * 0.5);
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, 20, 0, 0, 152);
    bg.addColorStop(0, `rgba(255,77,157,${0.34 + eq * 0.18})`);
    bg.addColorStop(0.55, 'rgba(56,249,255,0.24)'); bg.addColorStop(1, 'transparent');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 152, 0, TAU); ctx.fill();
    drawCatEarUltra(ctx, -1, eq, t * 7.5);
    drawCatEarUltra(ctx, 1, Math.min(1, 1 - eq * 0.45), t * 7.5 + 1.6);
  } else {
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    ctx.strokeStyle = 'rgba(56,249,255,0.55)'; ctx.lineWidth = 2.4; ctx.beginPath(); ctx.arc(2, 0, REF_R + 2, 0, TAU); ctx.stroke();
    ctx.restore();
    drawRim(ctx, '#ff4d9d', 2.8);
    ctx.lineCap = 'round';
    for (const side of [-1, 1]) {
      for (let i = 0; i < 3; i++) {
        const yOff = (i - 1) * 14, wp = 0.5 + 0.5 * Math.sin(t * 7.5 + i * 1.4);
        const len = 36 + (i === 1 ? 14 : 0) + wp * 11;
        const col = i % 2 === 0 ? '#38f9ff' : '#ff4d9d';
        ctx.save(); ctx.globalCompositeOperation = 'lighter';
        ctx.strokeStyle = col; ctx.globalAlpha = 0.45; ctx.lineWidth = 5.5;
        ctx.beginPath(); ctx.moveTo(side * (REF_R - 4), yOff); ctx.lineTo(side * (REF_R + len), yOff + (i - 1) * 6); ctx.stroke();
        ctx.restore();
        ctx.strokeStyle = '#ffffff'; ctx.lineWidth = 1.9;
        ctx.beginPath(); ctx.moveTo(side * (REF_R - 4), yOff); ctx.lineTo(side * (REF_R + len), yOff + (i - 1) * 6); ctx.stroke();
      }
    }
    ctx.strokeStyle = '#09090b'; ctx.lineWidth = 8; ctx.beginPath(); ctx.arc(0, 0, REF_R + 5, 0.91, 2.23); ctx.stroke();
    const by = REF_R + 10;
    for (const side of [-1, 1]) {
      ctx.strokeStyle = side < 0 ? '#ff4d9d' : '#38f9ff'; ctx.lineWidth = 3.2;
      ctx.beginPath(); ctx.moveTo(0, by - 2); ctx.quadraticCurveTo(side * 24, by + 12 + Math.sin(t * 3 + side) * 6, side * 36, by + 28); ctx.stroke();
    }
    ctx.save(); ctx.translate(0, by); ctx.rotate(Math.sin(t * 3.0) * 0.23);
    const bg2 = ctx.createRadialGradient(-3.5, 2, 1, 0, 6, 13);
    bg2.addColorStop(0, '#ffffff'); bg2.addColorStop(0.35, '#fef08a'); bg2.addColorStop(0.72, '#facc15'); bg2.addColorStop(1, '#b45309');
    ctx.fillStyle = bg2; ctx.beginPath(); ctx.arc(0, 6, 12, 0, TAU); ctx.fill();
    ctx.strokeStyle = '#78350f'; ctx.lineWidth = 2.2; ctx.beginPath(); ctx.moveTo(-8, 10); ctx.lineTo(8, 10); ctx.stroke();
    ctx.fillStyle = '#78350f'; ctx.beginPath(); ctx.arc(0, 10, 2.6, 0, TAU); ctx.fill();
    ctx.restore();
  }
}

// ---- 10. CHRONO ASTRAL CLOCK ULTRA ----
function drawTourbillonGear(ctx, x, y, r, teeth, rot, col) {
  ctx.save(); ctx.translate(x, y); ctx.rotate(rot);
  ctx.fillStyle = col; ctx.globalAlpha = 0.18; ctx.beginPath(); ctx.arc(0, 0, r * 0.78, 0, TAU); ctx.fill();
  ctx.globalAlpha = 1; ctx.strokeStyle = col;
  ctx.lineWidth = 4.6; ctx.beginPath(); ctx.arc(0, 0, r * 0.78, 0, TAU); ctx.stroke();
  ctx.lineWidth = 2.6; ctx.beginPath(); ctx.arc(0, 0, r * 0.34, 0, TAU); ctx.stroke();
  ctx.lineWidth = 2.5;
  for (let i = 0; i < 5; i++) {
    const a = (i * 72 * Math.PI) / 180;
    ctx.beginPath(); ctx.moveTo(Math.cos(a) * r * 0.34, Math.sin(a) * r * 0.34); ctx.lineTo(Math.cos(a) * r * 0.78, Math.sin(a) * r * 0.78); ctx.stroke();
  }
  ctx.lineWidth = 4.2;
  for (let i = 0; i < teeth; i++) {
    const a = (i / teeth) * TAU;
    ctx.beginPath(); ctx.moveTo(Math.cos(a) * r * 0.80, Math.sin(a) * r * 0.80); ctx.lineTo(Math.cos(a) * r * 1.02, Math.sin(a) * r * 1.02); ctx.stroke();
  }
  ctx.fillStyle = '#be123c'; ctx.beginPath(); ctx.arc(0, 0, r * 0.18, 0, TAU); ctx.fill();
  ctx.fillStyle = '#fda4af'; ctx.beginPath(); ctx.arc(-r * 0.05, -r * 0.05, r * 0.08, 0, TAU); ctx.fill();
  ctx.restore();
}

function drawChronoClock(ctx, layer, t, surge = 0) {
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, 20, 0, 0, 152);
    bg.addColorStop(0, `rgba(96,165,250,${0.34 + surge * 0.22})`);
    bg.addColorStop(0.55, 'rgba(253,224,71,0.20)'); bg.addColorStop(1, 'transparent');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 152, 0, TAU); ctx.fill();
    drawTourbillonGear(ctx, -66, -52, 48, 14, t * 0.72, 'rgba(250,204,21,0.88)');
    drawTourbillonGear(ctx, 70, -40, 40, 12, -t * 0.88, 'rgba(96,165,250,0.88)');
    drawTourbillonGear(ctx, 60, 62, 36, 10, t * 1.44, 'rgba(253,224,71,0.88)');
    drawTourbillonGear(ctx, -64, 56, 30, 10, -t * 1.44, 'rgba(245,158,11,0.88)');
    drawTilted3DRingHalf(ctx, 134, 36, -0.28, true, '#60a5fa', '#fef08a', 3.6, t, 16, 0.85);
  } else {
    ctx.strokeStyle = 'rgba(30,58,138,0.82)'; ctx.lineWidth = 8; ctx.beginPath(); ctx.arc(0, 0, REF_R + 10.5, 0, TAU); ctx.stroke();
    ctx.strokeStyle = '#fde047'; ctx.lineWidth = 2.0; ctx.beginPath(); ctx.arc(0, 0, REF_R + 14.5, 0, TAU); ctx.stroke();
    drawRim(ctx, '#fde047', 2.2);
    ctx.lineCap = 'round';
    for (let i = 0; i < 12; i++) {
      const a = (i / 12) * TAU;
      if (i % 3 === 0) drawStar4(ctx, Math.cos(a) * (REF_R + 10.5), Math.sin(a) * (REF_R + 10.5), 6.5, '#ffffff', true);
      else {
        ctx.strokeStyle = '#fde047'; ctx.lineWidth = 1.7;
        ctx.beginPath(); ctx.moveTo(Math.cos(a) * (REF_R + 7), Math.sin(a) * (REF_R + 7));
        ctx.lineTo(Math.cos(a) * (REF_R + 13.5), Math.sin(a) * (REF_R + 13.5)); ctx.stroke();
      }
    }
    drawTilted3DRingHalf(ctx, 134, 36, -0.28, false, '#60a5fa', '#fef08a', 3.8, t, 16, 0.85);
    const py = REF_R + 10.5, mA = -Math.PI / 2 + t * 1.1, hA = -Math.PI / 2 + t * 2.2;
    ctx.strokeStyle = '#fef08a'; ctx.lineWidth = 2.6;
    ctx.beginPath(); ctx.moveTo(0, py); ctx.lineTo(Math.cos(mA) * 32, py + Math.sin(mA) * 32); ctx.stroke();
    ctx.lineWidth = 1.5; ctx.beginPath(); ctx.arc(Math.cos(mA) * 20, py + Math.sin(mA) * 20, 3.5, 0, TAU); ctx.stroke();
    ctx.strokeStyle = '#60a5fa'; ctx.lineWidth = 2.0;
    ctx.beginPath(); ctx.moveTo(0, py); ctx.lineTo(Math.cos(hA) * 22, py + Math.sin(hA) * 22); ctx.stroke();
    ctx.fillStyle = '#be123c'; ctx.beginPath(); ctx.arc(0, py, 4.2, 0, TAU); ctx.fill();
    drawStar4(ctx, 0, py, 9, '#ffffff', true);
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 12; i++) {
      const life = ((t * 0.35 + i / 12) % 1), a = Math.sin(life * Math.PI);
      const ang = (i / 12) * TAU + t * 0.65, rr = REF_R + 19 + (i % 3) * 8.5;
      ctx.fillStyle = i % 2 === 0 ? `rgba(254,240,138,${a * 0.92})` : `rgba(147,197,253,${a * 0.92})`;
      ctx.beginPath(); ctx.arc(Math.cos(ang) * rr, Math.sin(ang) * rr, 2.1, 0, TAU); ctx.fill();
    }
    ctx.restore();
  }
}

const PEAK_DRAWERS = {
  PEAK_SOLAR_SERAPH: drawSolarSeraph,
  PEAK_ABYSSAL_VOLT: drawAbyssalVolt,
  PEAK_KINTSUGI_INK: drawKintsugi,
  PEAK_LYCORIS_BLOOD: drawLycoris,
  PEAK_AZUR_DRAGON: drawAzurDragon,
  PEAK_CYBER_MECHA: drawCyberMecha,
  PEAK_MIDNIGHT_MOTH: drawMidnightMoth,
  PEAK_GOTHIC_ROSE: drawGothicRose,
  PEAK_NEON_NEKO_3D: drawNeonNeko,
  PEAK_CHRONO_CLOCK: drawChronoClock,
  ...PACK50_DRAWERS,
};

export function drawPeakFrame(ctx, W, H, frameId, layer, tSec, surge = 0) {
  const fn = PEAK_DRAWERS[frameId];
  if (!fn) return;
  ctx.clearRect(0, 0, W, H);
  const s = Math.min(W, H) / 320;
  if (s <= 0.04) return;
  ctx.save();
  ctx.translate(W * 0.5, H * 0.5);
  ctx.scale(s, s);
  fn(ctx, layer, tSec, surge);
  ctx.restore();
}

let activePeakCanvases = [];
let peakRaf = 0;

function syncPeakCanvas(c) {
  const rect = c.getBoundingClientRect();
  if (rect.width < 2 || rect.height < 2) return false;
  const dpr = Math.min(window.devicePixelRatio || 1, 2);
  const tw = Math.max(192, Math.round(rect.width * dpr));
  const th = Math.max(192, Math.round(rect.height * dpr));
  if (c.width !== tw || c.height !== th) {
    c.width = tw;
    c.height = th;
  }
  return true;
}

function tickPeak(now) {
  const tSec = now / 1000;
  const lowSpec = document.body.classList.contains('low-spec');
  let alive = false;
  for (const c of activePeakCanvases) {
    if (!c.isConnected) continue;
    alive = true;
    if (!syncPeakCanvas(c)) continue;
    const ctx = c.getContext('2d');
    if (ctx) drawPeakFrame(ctx, c.width, c.height, c.dataset.peakFrame, c.dataset.peakLayer || 'front', lowSpec ? 1.2 : tSec);
  }
  if (alive && !lowSpec) {
    peakRaf = requestAnimationFrame(tickPeak);
  } else {
    peakRaf = 0;
  }
}

export function mountPeakFrameCanvases() {
  if (typeof document === 'undefined') return;
  activePeakCanvases = [...document.querySelectorAll('canvas.peak-frame-canvas[data-peak-frame]')];
  if (activePeakCanvases.length && !peakRaf) {
    peakRaf = requestAnimationFrame(tickPeak);
  }
}
