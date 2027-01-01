// Tecymisut — 10 PEAK-Tier 3D Z-Depth Procedural Avatar Frames (Back behind avatar + Front in front of avatar)
// Normalized 320x320 space (R_avatar = 68 => innerRatio = 0.629 on 1.48x canvas) for 1:1 parity with Android Compose.

const TAU = Math.PI * 2;
const REF_R = 68;

function drawStar4(ctx, x, y, r, col) {
  const ir = r * 0.28;
  ctx.fillStyle = col;
  ctx.beginPath();
  ctx.moveTo(x, y - r);
  ctx.lineTo(x + ir, y - ir);
  ctx.lineTo(x + r, y);
  ctx.lineTo(x + ir, y + ir);
  ctx.lineTo(x, y + r);
  ctx.lineTo(x - ir, y + ir);
  ctx.lineTo(x - r, y);
  ctx.lineTo(x - ir, y - ir);
  ctx.closePath();
  ctx.fill();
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
      next.push([mx - (dy / len) * off, my + (dx / len) * off]);
      next.push([bx, by]);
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
  ctx.lineJoin = 'miter';
  ctx.lineCap = 'round';
  ctx.strokeStyle = col;
  ctx.lineWidth = w * 3.0;
  ctx.globalAlpha = 0.30;
  ctx.shadowColor = col;
  ctx.shadowBlur = 12;
  ctx.beginPath();
  pts.forEach(([x, y], i) => (i ? ctx.lineTo(x, y) : ctx.moveTo(x, y)));
  ctx.stroke();
  ctx.globalAlpha = 0.96;
  ctx.strokeStyle = '#ffffff';
  ctx.lineWidth = w;
  ctx.shadowBlur = 4;
  ctx.stroke();
  ctx.restore();
}

function drawRim(ctx, col, w = 2.2) {
  ctx.strokeStyle = col;
  ctx.lineWidth = w;
  ctx.beginPath();
  ctx.arc(0, 0, REF_R, 0, TAU);
  ctx.stroke();
}

// ---- 1. SOLAR SERAPHIM ----
function drawSeraphWing(ctx, side, flap, glow) {
  const feathers = [
    [102, 18, -0.62, -22], [112, 19, -0.36, -10], [104, 17, -0.10, 4],
    [90, 15, 0.16, 16], [74, 13, 0.42, 26], [56, 11, 0.68, 34],
  ];
  ctx.save();
  ctx.scale(side, 1);
  ctx.translate(46, 6);
  ctx.rotate(-0.18 + flap * 0.16);
  feathers.forEach(([len, w, a, fy], idx) => {
    ctx.save();
    ctx.translate(0, fy);
    ctx.rotate(a + flap * (0.04 + idx * 0.015));
    const g = ctx.createLinearGradient(0, 0, len, 0);
    g.addColorStop(0, '#92400e');
    g.addColorStop(0.28, '#f59e0b');
    g.addColorStop(0.72, '#fef08a');
    g.addColorStop(1, '#ffffff');
    ctx.beginPath();
    ctx.moveTo(0, 0);
    ctx.bezierCurveTo(len * 0.35, -w, len * 0.78, -w * 0.65, len, 0);
    ctx.bezierCurveTo(len * 0.72, w * 0.55, len * 0.32, w * 0.72, 0, 0);
    ctx.closePath();
    ctx.fillStyle = g;
    ctx.shadowColor = `rgba(251,191,36,${0.45 + glow * 0.35})`;
    ctx.shadowBlur = 8;
    ctx.fill();
    ctx.shadowBlur = 0;
    ctx.strokeStyle = 'rgba(255,255,255,0.85)';
    ctx.lineWidth = 1.1;
    ctx.beginPath();
    ctx.moveTo(4, 0);
    ctx.lineTo(len * 0.88, 0);
    ctx.stroke();
    ctx.restore();
  });
  ctx.restore();
}

function drawAstrolabeHalf(ctx, t, backPass, energy) {
  ctx.save();
  ctx.rotate(-0.34);
  const startA = backPass ? Math.PI : 0;
  const endA = backPass ? TAU : Math.PI;
  const rx = 128, ry = 38;
  ctx.beginPath();
  ctx.ellipse(0, 0, rx, ry, 0, startA, endA);
  ctx.strokeStyle = backPass ? 'rgba(245,158,11,0.55)' : '#fef08a';
  ctx.lineWidth = backPass ? 3.2 : 4.6;
  ctx.shadowColor = 'rgba(251,191,36,0.85)';
  ctx.shadowBlur = backPass ? 5 : 14 + energy * 8;
  ctx.stroke();
  ctx.shadowBlur = 0;
  for (let i = 0; i < 16; i++) {
    const ang = (i / 16) * TAU + t * 0.9;
    const normA = ((ang % TAU) + TAU) % TAU;
    if ((normA >= Math.PI) !== backPass) continue;
    ctx.fillStyle = i % 4 === 0 ? '#ffffff' : '#fde047';
    ctx.beginPath();
    ctx.arc(Math.cos(ang) * rx, Math.sin(ang) * ry, i % 4 === 0 ? 5.0 : 2.2, 0, TAU);
    ctx.fill();
  }
  ctx.restore();
}

function drawSolarSeraph(ctx, layer, t, surge = 0) {
  const energy = Math.pow(Math.max(0, Math.sin(t * 5.2)), 4) * 0.6 + surge;
  if (layer === 'back') {
    const flap = Math.sin(t * 2.6) * (0.55 + energy * 0.55);
    const cor = ctx.createRadialGradient(0, -4, REF_R * 0.5, 0, 0, 148);
    cor.addColorStop(0, `rgba(254,240,138,${0.32 + energy * 0.28})`);
    cor.addColorStop(0.5, `rgba(245,158,11,${0.18 + energy * 0.14})`);
    cor.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = cor;
    ctx.beginPath(); ctx.arc(0, 0, 150, 0, TAU); ctx.fill();
    drawSeraphWing(ctx, -1, flap, energy);
    drawSeraphWing(ctx, 1, flap, energy);
    drawAstrolabeHalf(ctx, t, true, energy);
    ctx.save();
    const hy = -REF_R - 26 + Math.sin(t * 3.1) * 4;
    ctx.translate(0, hy);
    ctx.strokeStyle = '#fffbeb'; ctx.lineWidth = 4.2;
    ctx.shadowColor = '#facc15'; ctx.shadowBlur = 16 + energy * 10;
    ctx.beginPath(); ctx.ellipse(0, 0, 52, 13, 0, 0, TAU); ctx.stroke();
    ctx.shadowBlur = 0;
    ctx.fillStyle = '#ffffff';
    ctx.beginPath(); ctx.moveTo(0, -18); ctx.lineTo(7, -8); ctx.lineTo(0, 2); ctx.lineTo(-7, -8); ctx.closePath(); ctx.fill();
    ctx.restore();
  } else {
    drawRim(ctx, 'rgba(254,240,138,0.85)');
    drawAstrolabeHalf(ctx, t, false, energy);
    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 14; i++) {
      const life = ((t * 0.36 + i / 14) % 1);
      const yy = 95 - life * 210;
      const xx = Math.sin(i * 7.3) * 92 + Math.sin(t * 2.5 + i) * 12;
      const a = Math.sin(life * Math.PI);
      ctx.fillStyle = `rgba(254,240,138,${a * 0.9})`;
      ctx.beginPath(); ctx.arc(xx, yy, (1.6 + (i % 3)) * (0.8 + energy * 0.4), 0, TAU); ctx.fill();
    }
    ctx.restore();
  }
}

// ---- 2. ABYSSAL VOLT ----
function drawOniHorn(ctx, side, glow) {
  ctx.save();
  ctx.scale(side, 1);
  ctx.translate(42, -52);
  const g = ctx.createLinearGradient(0, 12, 42, -56);
  g.addColorStop(0, '#09090b');
  g.addColorStop(0.45, '#1e1b4b');
  g.addColorStop(0.82, '#06b6d4');
  g.addColorStop(1, '#ecfeff');
  ctx.beginPath();
  ctx.moveTo(-6, 18);
  ctx.bezierCurveTo(22, 8, 44, -22, 34, -56);
  ctx.bezierCurveTo(22, -32, 6, -12, -16, 4);
  ctx.closePath();
  ctx.fillStyle = g;
  ctx.shadowColor = `rgba(56,249,255,${0.5 + glow * 0.4})`;
  ctx.shadowBlur = 12;
  ctx.fill();
  ctx.strokeStyle = '#67e8f9'; ctx.lineWidth = 1.4; ctx.stroke();
  ctx.restore();
}

function drawAbyssalVolt(ctx, layer, t, surge = 0) {
  const energy = Math.pow(Math.max(0, Math.sin(t * 6.5)), 4) * 0.7 + surge;
  if (layer === 'back') {
    const pg = ctx.createRadialGradient(0, 0, REF_R * 0.7, 0, 0, 146);
    pg.addColorStop(0, `rgba(139,92,246,${0.25 + energy * 0.32})`);
    pg.addColorStop(0.55, `rgba(6,182,212,${0.22 + energy * 0.22})`);
    pg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = pg;
    ctx.beginPath(); ctx.arc(0, 0, 148, 0, TAU); ctx.fill();
    drawOniHorn(ctx, -1, energy);
    drawOniHorn(ctx, 1, energy);
    for (let i = 0; i < 6; i++) {
      const ang = (i / 6) * TAU + t * 0.65;
      const rr = REF_R + 32 + Math.sin(t * 3 + i * 2) * 6 + energy * 9;
      ctx.save();
      ctx.translate(Math.cos(ang) * rr, Math.sin(ang) * rr);
      ctx.rotate(ang + 0.5);
      ctx.fillStyle = '#0f172a';
      ctx.strokeStyle = i % 2 ? '#38f9ff' : '#c084fc';
      ctx.lineWidth = 1.6;
      ctx.beginPath(); ctx.moveTo(0, -10); ctx.lineTo(5, 0); ctx.lineTo(0, 10); ctx.lineTo(-5, 0); ctx.closePath();
      ctx.fill(); ctx.stroke();
      ctx.restore();
    }
    if (energy > 0.15) {
      ctx.save();
      ctx.globalCompositeOperation = 'lighter';
      ctx.lineWidth = 3;
      ctx.strokeStyle = `rgba(255,40,120,${energy * 0.55})`;
      ctx.beginPath(); ctx.arc(-3.5 * energy, 0, REF_R + 7, 0, TAU); ctx.stroke();
      ctx.strokeStyle = `rgba(56,249,255,${energy * 0.7})`;
      ctx.beginPath(); ctx.arc(3.5 * energy, 0, REF_R + 7, 0, TAU); ctx.stroke();
      ctx.restore();
    }
  } else {
    drawRim(ctx, '#38f9ff');
    const snapTick = Math.floor(t * 16);
    const arcCount = energy > 0.35 ? 5 : 3;
    for (let k = 0; k < arcCount; k++) {
      const a1 = (snapTick * 1.7 + k * 2.1) % TAU;
      const a2 = a1 + 1.15 + (k % 2) * 0.55;
      const r1 = REF_R + 4, r2 = REF_R + 24 + (k % 2) * 14;
      const pts = makeFractalBolt(
        Math.cos(a1) * r1, Math.sin(a1) * r1,
        Math.cos(a2) * r2, Math.sin(a2) * r2,
        18 + energy * 12,
        (snapTick + 1) * 97 + k * 313
      );
      strokeBolt(ctx, pts, k % 2 === 0 ? '#38f9ff' : '#c084fc', 1.8 + energy);
      const mid = pts[Math.floor(pts.length * 0.5)];
      const branch = makeFractalBolt(
        mid[0], mid[1],
        mid[0] + Math.cos(a2 + 0.5) * 32, mid[1] + Math.sin(a2 + 0.5) * 32,
        10, (snapTick + 5) * 53 + k * 71
      );
      strokeBolt(ctx, branch, '#67e8f9', 1.1);
    }
  }
}

// ---- 3. KINTSUGI INK ----
function drawKintsugi(ctx, layer, t, surge = 0) {
  const energy = Math.pow(Math.max(0, Math.sin(t * 4.2)), 4) * 0.4 + surge;
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, REF_R * 0.8, 0, 0, 142);
    bg.addColorStop(0, `rgba(245,208,138,${0.20 + energy * 0.20})`);
    bg.addColorStop(0.6, 'rgba(180,83,9,0.09)');
    bg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 144, 0, TAU); ctx.fill();
  } else {
    drawRim(ctx, 'rgba(245,208,138,0.68)');
    const brushRot = t * 0.34;
    for (const off of [0, 3.35]) {
      const segs = 32;
      const arcTotal = off === 0 ? 3.5 : 2.3;
      for (let i = 0; i < segs; i++) {
        const f = i / segs;
        const ang0 = brushRot + off + f * arcTotal;
        const ang1 = brushRot + off + (f + 1.3 / segs) * arcTotal;
        const taper = Math.sin(f * Math.PI);
        const w = taper * (off === 0 ? 21 : 17);
        if (w < 0.8) continue;
        const rr = REF_R + 12 + Math.sin(f * Math.PI * 3) * 3.5;
        ctx.strokeStyle = '#09090b'; ctx.lineWidth = w + 3; ctx.lineCap = 'round';
        ctx.beginPath(); ctx.arc(0, 0, rr, ang0, ang1); ctx.stroke();
        const shine = 0.55 + 0.45 * Math.sin(f * 10 - t * 3.8);
        ctx.strokeStyle = `rgba(253,224,132,${taper * (0.65 + shine * 0.35)})`;
        ctx.lineWidth = Math.max(1.2, w * 0.24);
        ctx.beginPath(); ctx.arc(0, 0, rr + Math.sin(f * 14) * 2.2, ang0, ang1); ctx.stroke();
      }
    }
    for (let i = 0; i < 14; i++) {
      const ang = (i / 14) * TAU - t * (0.25 + (i % 4) * 0.08);
      const rr = REF_R + 12 + (i % 5) * 9 + Math.sin(t * 1.8 + i * 1.4) * 4 + energy * 10;
      const glint = Math.pow(Math.abs(Math.sin(t * 2.6 + i * 1.4)), 3);
      const sz = 2.2 + (i % 3) * 1.5;
      ctx.save();
      ctx.translate(Math.cos(ang) * rr, Math.sin(ang) * rr);
      ctx.rotate(t + i * 1.4);
      ctx.fillStyle = glint > 0.7 ? '#ffffff' : `rgba(251,191,36,${0.48 + glint * 0.52})`;
      ctx.fillRect(-sz, -sz * 0.45, sz * 2, sz * 0.9);
      ctx.restore();
    }
    // Swaying Crimson Hanko Seal
    ctx.save();
    ctx.translate(-REF_R * 0.82, REF_R * 0.76);
    ctx.rotate(Math.sin(t * 2.2) * 0.14);
    ctx.strokeStyle = '#ef4444'; ctx.lineWidth = 2;
    ctx.beginPath(); ctx.moveTo(0, -14); ctx.lineTo(0, 0); ctx.stroke();
    ctx.fillStyle = '#dc2626';
    ctx.shadowColor = 'rgba(220,38,38,0.65)'; ctx.shadowBlur = 10;
    ctx.beginPath();
    if (ctx.roundRect) ctx.roundRect(-13, 0, 26, 26, 5); else ctx.rect(-13, 0, 26, 26);
    ctx.fill();
    ctx.shadowBlur = 0;
    ctx.strokeStyle = '#fef08a'; ctx.lineWidth = 1.3;
    ctx.strokeRect(-9.5, 3.5, 19, 19);
    ctx.fillStyle = '#fffbeb';
    ctx.font = '700 13px serif'; ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
    ctx.fillText('音', 0, 13.5);
    ctx.strokeStyle = '#f87171'; ctx.lineWidth = 1.6;
    for (const dx of [-3, 0, 3]) {
      ctx.beginPath();
      ctx.moveTo(dx * 0.6, 26);
      ctx.quadraticCurveTo(dx + Math.sin(t * 3 + dx) * 3, 36, dx * 1.4, 44);
      ctx.stroke();
    }
    ctx.restore();
  }
}

// ---- 4. BLOOD LYCORIS ----
function drawSpiderLily(ctx, x, y, sc, rot) {
  ctx.save();
  ctx.translate(x, y);
  ctx.rotate(rot);
  for (let i = 0; i < 7; i++) {
    ctx.save();
    ctx.rotate((i / 7) * TAU);
    const len = 34 * sc, w = 7.5 * sc;
    const g = ctx.createLinearGradient(0, 0, len, 0);
    g.addColorStop(0, '#7f1d1d');
    g.addColorStop(0.45, '#dc2626');
    g.addColorStop(0.85, '#ff4d6d');
    g.addColorStop(1, '#fecdd3');
    ctx.fillStyle = g;
    ctx.beginPath();
    ctx.moveTo(0, 0);
    ctx.bezierCurveTo(len * 0.35, -w, len * 0.78, -w * 0.9, len, -w * 0.25);
    ctx.bezierCurveTo(len * 0.72, w * 0.35, len * 0.32, w * 0.45, 0, 0);
    ctx.closePath();
    ctx.fill();
    ctx.restore();
  }
  ctx.fillStyle = '#fde047';
  ctx.beginPath(); ctx.arc(0, 0, 4.2 * sc, 0, TAU); ctx.fill();
  ctx.restore();
}

function drawLycoris(ctx, layer, t, surge = 0) {
  const pulse = 0.5 + 0.5 * Math.sin(t * 2.8) + surge * 0.6;
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(-20, -20, 20, 0, 0, 148);
    bg.addColorStop(0, `rgba(220,38,38,${0.30 + pulse * 0.16})`);
    bg.addColorStop(0.6, 'rgba(127,29,29,0.14)');
    bg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 150, 0, TAU); ctx.fill();
    // Blood crescent moon top-left
    const mx = -44, my = -52, mr = 54;
    const mg = ctx.createLinearGradient(mx - mr, my - mr, mx + mr, my + mr);
    mg.addColorStop(0, '#fca5a5'); mg.addColorStop(0.45, '#ef4444'); mg.addColorStop(1, '#7f1d1d');
    ctx.fillStyle = mg;
    ctx.shadowColor = 'rgba(239,68,68,0.65)'; ctx.shadowBlur = 14;
    ctx.beginPath();
    ctx.moveTo(mx + mr * 0.45, my - mr * 0.88);
    ctx.bezierCurveTo(mx - mr * 0.85, my - mr * 0.75, mx - mr * 0.95, my + mr * 0.72, mx + mr * 0.45, my + mr * 0.88);
    ctx.bezierCurveTo(mx - mr * 0.32, my + mr * 0.52, mx - mr * 0.32, my - mr * 0.52, mx + mr * 0.45, my - mr * 0.88);
    ctx.closePath(); ctx.fill();
    ctx.shadowBlur = 0;
    const sw = Math.sin(t * 1.8) * 0.09;
    drawSpiderLily(ctx, 68, -54, 1.05, 0.31 + sw);
    drawSpiderLily(ctx, -64, 56, 1.15, -0.42 - sw);
  } else {
    drawRim(ctx, 'rgba(239,68,68,0.88)');
    const sway = Math.sin(t * 2.6) * 7;
    for (let k = 0; k < 6; k++) {
      const fl = k < 3, idx = k % 3;
      const sx = fl ? -66 : 68, sy = fl ? 56 : -54;
      const ex = (fl ? 18 + idx * 18 : -10 - idx * 18) + sway * (idx + 1) * 0.25;
      const ey = fl ? 72 - idx * 16 : -68 + idx * 18;
      const cpx = (sx + ex) * 0.5 + (fl ? -16 : 16);
      const cpy = (sy + ey) * 0.5 + (fl ? 26 : -26);
      ctx.strokeStyle = 'rgba(252,165,165,0.85)'; ctx.lineWidth = 1.6; ctx.lineCap = 'round';
      ctx.beginPath(); ctx.moveTo(sx, sy); ctx.quadraticCurveTo(cpx, cpy, ex, ey); ctx.stroke();
      ctx.fillStyle = '#fef08a';
      ctx.beginPath(); ctx.arc(ex, ey, 3.0, 0, TAU); ctx.fill();
    }
    for (let i = 0; i < 10; i++) {
      const life = ((t * 0.24 + i / 10) % 1);
      const px = 90 - life * 190;
      const py = -70 + life * 155 + Math.sin(t * 2.4 + i * 1.7) * 16;
      const a = Math.sin(life * Math.PI);
      ctx.save(); ctx.translate(px, py); ctx.rotate(t * 1.4 + i * 0.6);
      ctx.fillStyle = `rgba(255,51,85,${a * 0.92})`;
      ctx.beginPath(); ctx.moveTo(-7, 0); ctx.quadraticCurveTo(0, -4, 7, 0); ctx.quadraticCurveTo(0, 3.5, -7, 0); ctx.closePath(); ctx.fill();
      ctx.restore();
    }
  }
}

// ---- 5. AZURE INK DRAGON ----
function drawAzurDragon(ctx, layer, t, surge = 0) {
  const wave = Math.sin(t * 2.5) * 5;
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, 20, 0, 0, 148);
    bg.addColorStop(0, `rgba(45,212,191,${0.28 + surge * 0.25})`);
    bg.addColorStop(0.55, 'rgba(15,118,110,0.16)');
    bg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 150, 0, TAU); ctx.fill();
    ctx.save();
    ctx.lineCap = 'round';
    const traceCoil = () => {
      ctx.beginPath();
      ctx.moveTo(-105, 12 + wave);
      ctx.bezierCurveTo(-110, -88, -22, -118 - wave, 48, -86);
      ctx.bezierCurveTo(102, -62 + wave, 112, 18, 76, 56);
    };
    ctx.strokeStyle = '#064e3b'; ctx.lineWidth = 24; traceCoil(); ctx.stroke();
    const cg = ctx.createLinearGradient(-110, -100, 110, 60);
    cg.addColorStop(0, '#0d9488'); cg.addColorStop(0.5, '#2dd4bf'); cg.addColorStop(1, '#99f6e4');
    ctx.strokeStyle = cg; ctx.lineWidth = 16; traceCoil(); ctx.stroke();
    ctx.strokeStyle = '#fde047'; ctx.lineWidth = 3.2;
    for (let i = 0; i < 8; i++) {
      const rad = ((195 + i * 22) * Math.PI) / 180;
      const rr = REF_R + 34;
      ctx.beginPath();
      ctx.moveTo(Math.cos(rad) * rr, Math.sin(rad) * rr);
      ctx.lineTo(Math.cos(rad) * (rr + 16), Math.sin(rad) * (rr + 16));
      ctx.stroke();
    }
    ctx.fillStyle = 'rgba(153,246,228,0.22)';
    for (const [cx0, cy0] of [[-76, -54], [78, -46], [-66, 64]]) {
      ctx.beginPath(); ctx.ellipse(cx0 + Math.sin(t + cx0) * 4, cy0, 24, 9, 0, 0, TAU); ctx.fill();
    }
    ctx.restore();
  } else {
    drawRim(ctx, 'rgba(45,212,191,0.88)');
    const bob = Math.sin(t * 2.6) * 3.5;
    ctx.save();
    ctx.translate(52, 56 + bob);
    ctx.rotate(-0.42 + Math.sin(t * 1.4) * 0.07);
    ctx.strokeStyle = '#fde047'; ctx.lineCap = 'round';
    ctx.lineWidth = 3.5; ctx.beginPath(); ctx.moveTo(8, -8); ctx.lineTo(28, -28); ctx.stroke();
    ctx.lineWidth = 2.6; ctx.beginPath(); ctx.moveTo(14, -4); ctx.lineTo(34, -16); ctx.stroke();
    const hg = ctx.createLinearGradient(-26, 0, 24, 0);
    hg.addColorStop(0, '#99f6e4'); hg.addColorStop(0.5, '#14b8a6'); hg.addColorStop(1, '#064e3b');
    ctx.fillStyle = hg; ctx.strokeStyle = '#fde047'; ctx.lineWidth = 1.6;
    ctx.beginPath();
    ctx.moveTo(-26, 2);
    ctx.bezierCurveTo(-16, -14, 14, -14, 24, -2);
    ctx.bezierCurveTo(14, 12, -10, 14, -26, 2);
    ctx.closePath(); ctx.fill(); ctx.stroke();
    ctx.fillStyle = '#fef08a'; ctx.beginPath(); ctx.arc(-4, -3, 3.2, 0, TAU); ctx.fill();
    ctx.strokeStyle = '#fde047'; ctx.lineWidth = 2.0;
    for (const wy of [-1, 1]) {
      ctx.beginPath();
      ctx.moveTo(-22, wy * 3);
      ctx.bezierCurveTo(-42, wy * 16 + bob, -56, -wy * 12, -74, wy * 8 - bob);
      ctx.stroke();
    }
    ctx.restore();
    // Orbiting Luminous Dragon Pearl
    const pa = t * 1.3;
    const px = Math.cos(pa) * (REF_R + 20), py = Math.sin(pa) * (REF_R + 20);
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    const pg = ctx.createRadialGradient(px, py, 1, px, py, 16);
    pg.addColorStop(0, '#ffffff'); pg.addColorStop(0.35, '#fef08a');
    pg.addColorStop(0.7, 'rgba(45,212,191,0.6)'); pg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = pg; ctx.beginPath(); ctx.arc(px, py, 16, 0, TAU); ctx.fill();
    ctx.restore();
  }
}

// ---- 6. CYBER MECHA V-FIN ----
function drawMechaWing(ctx, side, thrust) {
  ctx.save();
  ctx.scale(side, 1);
  const g = ctx.createLinearGradient(52, -22, 144, -78);
  g.addColorStop(0, '#cbd5e1'); g.addColorStop(0.5, '#f8fafc'); g.addColorStop(1, '#38bdf8');
  ctx.fillStyle = g; ctx.strokeStyle = '#0f172a'; ctx.lineWidth = 1.6;
  ctx.beginPath(); ctx.moveTo(52, -22); ctx.lineTo(136, -78); ctx.lineTo(144, -54); ctx.lineTo(84, -2); ctx.closePath();
  ctx.fill(); ctx.stroke();
  ctx.fillStyle = '#1e3a8a'; ctx.strokeStyle = '#38f9ff'; ctx.lineWidth = 1.5;
  ctx.beginPath(); ctx.moveTo(58, 8); ctx.lineTo(132, 26); ctx.lineTo(118, 46); ctx.lineTo(56, 28); ctx.closePath();
  ctx.fill(); ctx.stroke();
  ctx.save(); ctx.globalCompositeOperation = 'lighter';
  const jl = 26 + thrust * 20;
  ctx.fillStyle = 'rgba(56,249,255,0.75)';
  ctx.beginPath(); ctx.moveTo(90, 32); ctx.lineTo(90 + jl * 0.55, 32 + jl); ctx.lineTo(74, 30); ctx.closePath(); ctx.fill();
  ctx.restore();
  ctx.restore();
}

function drawCyberMecha(ctx, layer, t, surge = 0) {
  const thrust = 0.5 + 0.5 * Math.sin(t * 7.2) + surge;
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, 20, 0, 0, 148);
    bg.addColorStop(0, `rgba(56,249,255,${0.24 + thrust * 0.14})`);
    bg.addColorStop(0.65, 'rgba(29,78,216,0.14)');
    bg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 150, 0, TAU); ctx.fill();
    drawMechaWing(ctx, -1, thrust);
    drawMechaWing(ctx, 1, thrust);
  } else {
    drawRim(ctx, '#e2e8f0', 2.8);
    ctx.strokeStyle = 'rgba(56,249,255,0.88)'; ctx.lineWidth = 2.8;
    for (let k = 0; k < 4; k++) {
      const a0 = t * 1.1 + (k * Math.PI) / 2;
      ctx.beginPath(); ctx.arc(0, 0, REF_R + 8, a0, a0 + 0.42); ctx.stroke();
    }
    const vy = -REF_R - 4;
    for (const side of [-1, 1]) {
      ctx.save(); ctx.translate(0, vy); ctx.scale(side, 1);
      const fg = ctx.createLinearGradient(0, 0, 74, -44);
      fg.addColorStop(0, '#b45309'); fg.addColorStop(0.45, '#facc15'); fg.addColorStop(1, '#fef9c3');
      ctx.fillStyle = fg; ctx.strokeStyle = '#0f172a'; ctx.lineWidth = 1.4;
      ctx.beginPath(); ctx.moveTo(0, 4); ctx.lineTo(74, -44); ctx.lineTo(66, -22); ctx.lineTo(6, 14); ctx.closePath();
      ctx.fill(); ctx.stroke();
      ctx.restore();
    }
    ctx.fillStyle = '#ef4444'; ctx.strokeStyle = '#fecaca'; ctx.lineWidth = 1.4;
    ctx.beginPath(); ctx.moveTo(0, vy - 12); ctx.lineTo(9, vy + 2); ctx.lineTo(0, vy + 16); ctx.lineTo(-9, vy + 2); ctx.closePath();
    ctx.fill(); ctx.stroke();
    ctx.strokeStyle = '#38f9ff'; ctx.lineWidth = 2.6; ctx.lineCap = 'round';
    ctx.beginPath(); ctx.moveTo(-22, REF_R + 10); ctx.lineTo(0, REF_R + 22); ctx.lineTo(22, REF_R + 10); ctx.stroke();
  }
}

// ---- 7. MIDNIGHT MOTH ----
function drawMothWing(ctx, side, flap) {
  ctx.save();
  ctx.scale(side * (0.94 + flap * 0.08), 1);
  ctx.rotate(flap * 0.10);
  const fg = ctx.createLinearGradient(36, 0, 146, -54);
  fg.addColorStop(0, '#1e1b4b'); fg.addColorStop(0.5, '#4338ca'); fg.addColorStop(0.85, '#a78bfa'); fg.addColorStop(1, '#e2e8f0');
  ctx.fillStyle = fg; ctx.strokeStyle = 'rgba(226,232,240,0.75)'; ctx.lineWidth = 1.6;
  ctx.beginPath();
  ctx.moveTo(36, -8);
  ctx.bezierCurveTo(78, -88, 148, -84, 146, -22);
  ctx.bezierCurveTo(142, 16, 94, 26, 42, 12);
  ctx.closePath(); ctx.fill(); ctx.stroke();
  ctx.fillStyle = '#312e81'; ctx.strokeStyle = 'rgba(196,181,253,0.7)'; ctx.lineWidth = 1.3;
  ctx.beginPath();
  ctx.moveTo(38, 12);
  ctx.bezierCurveTo(98, 22, 118, 68, 88, 114);
  ctx.bezierCurveTo(74, 84, 60, 72, 32, 46);
  ctx.closePath(); ctx.fill(); ctx.stroke();
  // Eyespot
  ctx.fillStyle = '#0f172a'; ctx.beginPath(); ctx.arc(104, -32, 14, 0, TAU); ctx.fill();
  ctx.strokeStyle = '#38f9ff'; ctx.lineWidth = 2.2; ctx.beginPath(); ctx.arc(104, -32, 9.5, 0, TAU); ctx.stroke();
  ctx.fillStyle = '#e0e7ff'; ctx.beginPath(); ctx.arc(104, -32, 4.2, 0, TAU); ctx.fill();
  ctx.restore();
}

function drawMidnightMoth(ctx, layer, t, surge = 0) {
  const flap = Math.sin(t * 2.4) * (1 + surge * 0.5);
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, 20, 0, 0, 148);
    bg.addColorStop(0, 'rgba(167,139,250,0.28)'); bg.addColorStop(0.6, 'rgba(49,46,129,0.18)'); bg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 150, 0, TAU); ctx.fill();
    drawMothWing(ctx, -1, flap);
    drawMothWing(ctx, 1, flap);
    ctx.strokeStyle = '#e2e8f0'; ctx.lineWidth = 3.2; ctx.lineCap = 'round';
    ctx.beginPath(); ctx.ellipse(0, -REF_R - 24, 24, 18, 0, 0.44, 2.70); ctx.stroke();
  } else {
    drawRim(ctx, 'rgba(226,232,240,0.82)');
    ctx.strokeStyle = '#e2e8f0'; ctx.lineWidth = 1.8; ctx.lineCap = 'round';
    for (const side of [-1, 1]) {
      ctx.beginPath();
      ctx.moveTo(side * 12, -REF_R);
      ctx.bezierCurveTo(side * 26, -REF_R - 30, side * 46, -REF_R - 38, side * 56, -REF_R - 24);
      ctx.stroke();
    }
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 14; i++) {
      const f = ((i / 14 + t * 0.22) % 1);
      const ang = f * Math.PI;
      const rr = REF_R + 12 + Math.sin(f * Math.PI * 4) * 8;
      const sx = Math.cos(ang) * rr * 1.18;
      const sy = Math.sin(ang) * rr * 0.56 + 22;
      const a = Math.sin(f * Math.PI);
      if (i % 3 === 0) drawStar4(ctx, sx, sy, 6.2 * a, `rgba(248,250,252,${a})`);
      else { ctx.fillStyle = `rgba(196,181,253,${a * 0.85})`; ctx.beginPath(); ctx.arc(sx, sy, 2.4, 0, TAU); ctx.fill(); }
    }
    ctx.restore();
  }
}

// ---- 8. GOTHIC CRIMSON ROSE ----
function drawRose(ctx, x, y, sc) {
  const b = 18 * sc;
  for (let i = 0; i < 5; i++) {
    const r = (i * 72 * Math.PI) / 180;
    ctx.fillStyle = '#881337';
    ctx.beginPath(); ctx.arc(x + Math.cos(r) * b * 0.44, y + Math.sin(r) * b * 0.44, b * 0.62, 0, TAU); ctx.fill();
  }
  for (let i = 0; i < 5; i++) {
    const r = ((i * 72 + 36) * Math.PI) / 180;
    ctx.fillStyle = '#e11d48';
    ctx.beginPath(); ctx.arc(x + Math.cos(r) * b * 0.28, y + Math.sin(r) * b * 0.28, b * 0.46, 0, TAU); ctx.fill();
  }
  ctx.fillStyle = '#fb7185'; ctx.beginPath(); ctx.arc(x, y, b * 0.30, 0, TAU); ctx.fill();
  ctx.strokeStyle = '#ffe4e6'; ctx.lineWidth = 1.5; ctx.lineCap = 'round';
  ctx.beginPath(); ctx.arc(x, y, b * 0.20, 0.5, 4.2); ctx.stroke();
}

function drawGothicRose(ctx, layer, t, surge = 0) {
  const pulse = 0.5 + 0.5 * Math.sin(t * 2.5) + surge * 0.5;
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, 20, 0, 0, 146);
    bg.addColorStop(0, `rgba(225,29,72,${0.26 + pulse * 0.14})`);
    bg.addColorStop(0.6, 'rgba(88,28,135,0.18)');
    bg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 148, 0, TAU); ctx.fill();
    const traceArch = () => {
      ctx.beginPath();
      ctx.moveTo(-88, 72);
      ctx.bezierCurveTo(-98, -34, -54, -92, 0, -126);
      ctx.bezierCurveTo(54, -92, 98, -34, 88, 72);
    };
    ctx.lineCap = 'round';
    ctx.strokeStyle = '#18181b'; ctx.lineWidth = 9; traceArch(); ctx.stroke();
    ctx.strokeStyle = 'rgba(168,85,247,0.68)'; ctx.lineWidth = 2.2; traceArch(); ctx.stroke();
    ctx.strokeStyle = '#27272a'; ctx.lineWidth = 3.2;
    for (let i = 0; i < 8; i++) {
      const r = ((160 + i * 31) * Math.PI) / 180;
      ctx.beginPath();
      ctx.moveTo(Math.cos(r) * (REF_R + 18), Math.sin(r) * (REF_R + 18));
      ctx.lineTo(Math.cos(r + 0.12) * (REF_R + 36), Math.sin(r + 0.12) * (REF_R + 36));
      ctx.stroke();
    }
  } else {
    drawRim(ctx, 'rgba(244,63,94,0.85)');
    const traceVine = () => {
      ctx.beginPath(); ctx.moveTo(-72, 36); ctx.bezierCurveTo(-32, 88, 38, 86, 74, 32);
    };
    ctx.lineCap = 'round';
    ctx.strokeStyle = '#18181b'; ctx.lineWidth = 5.5; traceVine(); ctx.stroke();
    ctx.strokeStyle = '#9f1239'; ctx.lineWidth = 1.6; traceVine(); ctx.stroke();
    drawRose(ctx, -56, 50, 1.15);
    drawRose(ctx, -28, 68, 0.85);
    drawRose(ctx, 58, -48, 0.95);
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 10; i++) {
      const life = ((t * 0.24 + i / 10) % 1);
      const px = Math.sin(i * 4.7) * 86 + Math.sin(t * 2.2 + i) * 10;
      const py = -85 + life * 185;
      const a = Math.sin(life * Math.PI);
      ctx.fillStyle = i % 2 === 0 ? `rgba(225,29,72,${a * 0.9})` : `rgba(192,132,252,${a * 0.9})`;
      ctx.beginPath(); ctx.arc(px, py, 2.2 + (i % 3) * 0.9, 0, TAU); ctx.fill();
    }
    ctx.restore();
  }
}

// ---- 9. CYBER NEKO PRO ----
function drawCatEar(ctx, side, eq) {
  ctx.save();
  ctx.scale(side, 1);
  ctx.translate(40, -48);
  ctx.fillStyle = '#0f172a'; ctx.strokeStyle = '#38f9ff'; ctx.lineWidth = 2.0; ctx.lineJoin = 'round';
  ctx.beginPath(); ctx.moveTo(-18, 14); ctx.lineTo(24, -54); ctx.lineTo(42, 10); ctx.closePath();
  ctx.fill(); ctx.stroke();
  const ig = ctx.createLinearGradient(12, 6, 21, -36);
  ig.addColorStop(0, `rgba(255,77,157,${0.55 + eq * 0.45})`);
  ig.addColorStop(1, 'rgba(56,249,255,0.78)');
  ctx.fillStyle = ig;
  ctx.beginPath(); ctx.moveTo(-6, 6); ctx.lineTo(21, -36); ctx.lineTo(31, 4); ctx.closePath(); ctx.fill();
  ctx.strokeStyle = 'rgba(255,255,255,0.92)'; ctx.lineWidth = 2.2; ctx.lineCap = 'round';
  for (let b = 0; b < 3; b++) {
    const by = -4 - b * 8;
    const bw = (16 - b * 4) * (0.65 + eq * 0.35);
    ctx.beginPath(); ctx.moveTo(14 - bw * 0.5, by); ctx.lineTo(14 + bw * 0.5, by); ctx.stroke();
  }
  ctx.restore();
}

function drawNeonNeko(ctx, layer, t, surge = 0) {
  const eq = 0.5 + 0.5 * Math.sin(t * 7.5) + surge * 0.5;
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, 20, 0, 0, 146);
    bg.addColorStop(0, `rgba(255,77,157,${0.28 + eq * 0.14})`);
    bg.addColorStop(0.55, 'rgba(56,249,255,0.20)');
    bg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 148, 0, TAU); ctx.fill();
    drawCatEar(ctx, -1, Math.min(1, eq));
    drawCatEar(ctx, 1, Math.min(1, 1 - eq * 0.45));
  } else {
    drawRim(ctx, '#ff4d9d', 2.6);
    ctx.lineCap = 'round'; ctx.lineWidth = 2.6;
    for (const side of [-1, 1]) {
      for (let i = 0; i < 3; i++) {
        const yOff = (i - 1) * 14;
        const len = 34 + (i === 1 ? 12 : 0) + eq * 7;
        ctx.strokeStyle = i % 2 === 0 ? '#38f9ff' : '#ff4d9d';
        ctx.beginPath();
        ctx.moveTo(side * (REF_R - 4), yOff);
        ctx.lineTo(side * (REF_R + len), yOff + (i - 1) * 6);
        ctx.stroke();
      }
    }
    ctx.strokeStyle = '#18181b'; ctx.lineWidth = 7; ctx.lineCap = 'round';
    ctx.beginPath(); ctx.arc(0, 0, REF_R + 4, 0.96, 2.18); ctx.stroke();
    ctx.save();
    ctx.translate(0, REF_R + 6);
    ctx.rotate(Math.sin(t * 3.0) * 0.22);
    const bg = ctx.createRadialGradient(-3, 8, 1, 0, 11, 12);
    bg.addColorStop(0, '#fef9c3'); bg.addColorStop(0.55, '#facc15'); bg.addColorStop(1, '#b45309');
    ctx.fillStyle = bg;
    ctx.beginPath(); ctx.arc(0, 11, 11, 0, TAU); ctx.fill();
    ctx.strokeStyle = '#78350f'; ctx.lineWidth = 2;
    ctx.beginPath(); ctx.moveTo(-7, 14); ctx.lineTo(7, 14); ctx.stroke();
    ctx.fillStyle = '#78350f'; ctx.beginPath(); ctx.arc(0, 14, 2.4, 0, TAU); ctx.fill();
    ctx.restore();
  }
}

// ---- 10. CHRONO ASTRAL CLOCK ----
function drawGear(ctx, x, y, r, teeth, rot, col) {
  ctx.save();
  ctx.translate(x, y);
  ctx.rotate(rot);
  ctx.strokeStyle = col;
  ctx.lineWidth = 4.2; ctx.beginPath(); ctx.arc(0, 0, r * 0.78, 0, TAU); ctx.stroke();
  ctx.lineWidth = 2.6; ctx.beginPath(); ctx.arc(0, 0, r * 0.30, 0, TAU); ctx.stroke();
  ctx.lineWidth = 2.4;
  for (let i = 0; i < 4; i++) {
    const a = (i * Math.PI) / 2;
    ctx.beginPath(); ctx.moveTo(Math.cos(a) * r * 0.30, Math.sin(a) * r * 0.30); ctx.lineTo(Math.cos(a) * r * 0.78, Math.sin(a) * r * 0.78); ctx.stroke();
  }
  ctx.lineWidth = 3.8;
  for (let i = 0; i < teeth; i++) {
    const a = (i / teeth) * TAU;
    ctx.beginPath(); ctx.moveTo(Math.cos(a) * r * 0.80, Math.sin(a) * r * 0.80); ctx.lineTo(Math.cos(a) * r, Math.sin(a) * r); ctx.stroke();
  }
  ctx.restore();
}

function drawChronoClock(ctx, layer, t, surge = 0) {
  if (layer === 'back') {
    const bg = ctx.createRadialGradient(0, 0, 20, 0, 0, 148);
    bg.addColorStop(0, `rgba(96,165,250,${0.28 + surge * 0.2})`);
    bg.addColorStop(0.55, 'rgba(253,224,71,0.16)');
    bg.addColorStop(1, 'rgba(0,0,0,0)');
    ctx.fillStyle = bg; ctx.beginPath(); ctx.arc(0, 0, 150, 0, TAU); ctx.fill();
    drawGear(ctx, -64, -52, 46, 12, t * 0.75, 'rgba(250,204,21,0.82)');
    drawGear(ctx, 68, -38, 38, 10, -t * 0.90, 'rgba(96,165,250,0.82)');
    drawGear(ctx, 58, 62, 34, 10, t * 1.45, 'rgba(253,224,71,0.82)');
  } else {
    ctx.strokeStyle = 'rgba(30,58,138,0.80)'; ctx.lineWidth = 7;
    ctx.beginPath(); ctx.arc(0, 0, REF_R + 10, 0, TAU); ctx.stroke();
    ctx.strokeStyle = '#fde047'; ctx.lineWidth = 1.8;
    ctx.beginPath(); ctx.arc(0, 0, REF_R + 13.5, 0, TAU); ctx.stroke();
    drawRim(ctx, '#fde047', 2.0);
    ctx.lineCap = 'round';
    for (let i = 0; i < 12; i++) {
      const a = (i / 12) * TAU;
      const major = i % 3 === 0;
      ctx.strokeStyle = major ? '#ffffff' : '#fde047';
      ctx.lineWidth = major ? 2.8 : 1.5;
      const r0 = REF_R + (major ? 4 : 7), r1 = REF_R + 13;
      ctx.beginPath(); ctx.moveTo(Math.cos(a) * r0, Math.sin(a) * r0); ctx.lineTo(Math.cos(a) * r1, Math.sin(a) * r1); ctx.stroke();
    }
    const py = REF_R + 10;
    const mA = -Math.PI / 2 + t * 1.1;
    const hA = -Math.PI / 2 + t * 2.2;
    ctx.strokeStyle = '#fef08a'; ctx.lineWidth = 2.4;
    ctx.beginPath(); ctx.moveTo(0, py); ctx.lineTo(Math.cos(mA) * 28, py + Math.sin(mA) * 28); ctx.stroke();
    ctx.strokeStyle = '#60a5fa'; ctx.lineWidth = 1.8;
    ctx.beginPath(); ctx.moveTo(0, py); ctx.lineTo(Math.cos(hA) * 20, py + Math.sin(hA) * 20); ctx.stroke();
    drawStar4(ctx, 0, py, 7.5, '#ffffff');
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 10; i++) {
      const life = ((t * 0.35 + i / 10) % 1);
      const a = Math.sin(life * Math.PI);
      const ang = (i / 10) * TAU + t * 0.65;
      const rr = REF_R + 18 + (i % 3) * 8;
      ctx.fillStyle = `rgba(254,240,138,${a * 0.9})`;
      ctx.beginPath(); ctx.arc(Math.cos(ang) * rr, Math.sin(ang) * rr, 2.0, 0, TAU); ctx.fill();
    }
    ctx.restore();
  }
}

// ---- CHRISTMAS 2026 LIMIT FRAMES (Procedural 3D Z-Depth) ----
function drawSnowflakeVector(ctx, x, y, r, col, rot = 0) {
  ctx.save();
  ctx.translate(x, y);
  ctx.rotate(rot);
  ctx.strokeStyle = col;
  ctx.lineWidth = Math.max(1.2, r * 0.16);
  ctx.lineCap = 'round';
  for (let i = 0; i < 6; i++) {
    ctx.rotate(Math.PI / 3);
    ctx.beginPath();
    ctx.moveTo(0, 0);
    ctx.lineTo(0, -r);
    ctx.moveTo(0, -r * 0.58);
    ctx.lineTo(r * 0.28, -r * 0.80);
    ctx.moveTo(0, -r * 0.58);
    ctx.lineTo(-r * 0.28, -r * 0.80);
    ctx.stroke();
  }
  ctx.restore();
}

function drawXmasFrostCrown(ctx, layer, t) {
  const pulse = 0.5 + 0.5 * Math.sin(t * 3.4);
  if (layer === 'back') {
    const aura = ctx.createRadialGradient(0, -8, REF_R * 0.65, 0, 0, 146);
    aura.addColorStop(0, `rgba(186,230,253,${0.32 + pulse * 0.16})`);
    aura.addColorStop(0.55, 'rgba(168,85,247,0.16)');
    aura.addColorStop(1, 'transparent');
    ctx.fillStyle = aura;
    ctx.beginPath(); ctx.arc(0, 0, 148, 0, TAU); ctx.fill();
    // 5 Crystal Ice Crown Spikes behind top
    for (let i = -2; i <= 2; i++) {
      const ang = -Math.PI * 0.5 + i * 0.26;
      const len = i === 0 ? 52 : Math.abs(i) === 1 ? 40 : 30;
      const bx = Math.cos(ang) * (REF_R + 4);
      const by = Math.sin(ang) * (REF_R + 4);
      ctx.save();
      ctx.translate(bx, by);
      ctx.rotate(ang + Math.PI * 0.5);
      const g = ctx.createLinearGradient(0, 0, 0, -len);
      g.addColorStop(0, '#0284C7');
      g.addColorStop(0.55, '#BAE6FD');
      g.addColorStop(1, '#FFFFFF');
      ctx.fillStyle = g;
      ctx.shadowColor = '#38BDF8';
      ctx.shadowBlur = 12;
      ctx.beginPath();
      ctx.moveTo(-9, 6);
      ctx.lineTo(0, -len);
      ctx.lineTo(9, 6);
      ctx.closePath();
      ctx.fill();
      ctx.restore();
    }
  } else {
    drawRim(ctx, '#BAE6FD', 3.0);
    // Orbiting faceted snowflakes in front
    for (let i = 0; i < 6; i++) {
      const a = (i / 6) * TAU + t * 0.55;
      const rr = REF_R + 18 + Math.sin(t * 2 + i) * 5;
      drawSnowflakeVector(ctx, Math.cos(a) * rr, Math.sin(a) * rr, i % 2 === 0 ? 10 : 7, '#E0F2FE', t * 0.9 + i);
    }
    drawStar4(ctx, 0, -REF_R - 46, 9 + pulse * 3, '#FFFFFF');
  }
}

function drawXmasAuroraWreath(ctx, layer, t) {
  if (layer === 'back') {
    const aura = ctx.createRadialGradient(0, 0, REF_R * 0.7, 0, 0, 142);
    aura.addColorStop(0, 'rgba(46,230,166,0.28)');
    aura.addColorStop(0.6, 'rgba(250,204,21,0.14)');
    aura.addColorStop(1, 'transparent');
    ctx.fillStyle = aura;
    ctx.beginPath(); ctx.arc(0, 0, 142, 0, TAU); ctx.fill();
    // Pine needles ring
    for (let i = 0; i < 24; i++) {
      const a = (i / 24) * TAU;
      ctx.save();
      ctx.rotate(a);
      ctx.translate(REF_R + 8, 0);
      ctx.rotate(0.45 + Math.sin(t * 2 + i) * 0.06);
      ctx.fillStyle = i % 2 === 0 ? '#059669' : '#2EE6A6';
      ctx.beginPath();
      ctx.ellipse(0, 0, 16, 6, 0, 0, TAU);
      ctx.fill();
      ctx.restore();
    }
  } else {
    drawRim(ctx, '#2EE6A6', 2.4);
    // Red berries & twinkling fairy lights around rim
    for (let i = 0; i < 12; i++) {
      const a = (i / 12) * TAU + 0.15;
      const rr = REF_R + 10;
      const tw = 0.5 + 0.5 * Math.sin(t * 4.5 + i * 1.4);
      ctx.fillStyle = i % 2 === 0 ? '#EF4444' : `rgba(254,240,138,${0.55 + tw * 0.45})`;
      ctx.shadowColor = i % 2 === 0 ? '#EF4444' : '#FACC15';
      ctx.shadowBlur = 8;
      ctx.beginPath();
      ctx.arc(Math.cos(a) * rr, Math.sin(a) * rr, i % 2 === 0 ? 4.8 : 3.6, 0, TAU);
      ctx.fill();
    }
    ctx.shadowBlur = 0;
    // Top festive crimson bow
    ctx.fillStyle = '#EF4444';
    ctx.beginPath();
    ctx.moveTo(0, -REF_R - 10);
    ctx.lineTo(-22, -REF_R - 24);
    ctx.lineTo(-16, -REF_R - 2);
    ctx.closePath();
    ctx.moveTo(0, -REF_R - 10);
    ctx.lineTo(22, -REF_R - 24);
    ctx.lineTo(16, -REF_R - 2);
    ctx.closePath();
    ctx.fill();
    drawStar4(ctx, 0, -REF_R - 12, 7, '#FDE047');
  }
}

function drawXmasCandyBell(ctx, layer, t) {
  const sway = Math.sin(t * 3.2) * 0.18;
  if (layer === 'back') {
    const aura = ctx.createRadialGradient(0, 0, REF_R * 0.72, 0, 0, 134);
    aura.addColorStop(0, 'rgba(250,204,21,0.26)');
    aura.addColorStop(0.6, 'rgba(239,68,68,0.14)');
    aura.addColorStop(1, 'transparent');
    ctx.fillStyle = aura;
    ctx.beginPath(); ctx.arc(0, 0, 134, 0, TAU); ctx.fill();
  } else {
    // Candy-cane striped gold/red rim
    for (let i = 0; i < 16; i++) {
      const a0 = (i / 16) * TAU + t * 0.35;
      const a1 = ((i + 0.5) / 16) * TAU + t * 0.35;
      ctx.strokeStyle = i % 2 === 0 ? '#EF4444' : '#FEF08A';
      ctx.lineWidth = 4.2;
      ctx.beginPath();
      ctx.arc(0, 0, REF_R + 3, a0, a1);
      ctx.stroke();
    }
    // Swaying golden bell at bottom-right
    ctx.save();
    ctx.translate(REF_R * 0.72, REF_R * 0.72);
    ctx.rotate(sway);
    const bg = ctx.createLinearGradient(-12, -12, 12, 16);
    bg.addColorStop(0, '#FEF08A');
    bg.addColorStop(0.55, '#F59E0B');
    bg.addColorStop(1, '#B45309');
    ctx.fillStyle = bg;
    ctx.beginPath();
    ctx.moveTo(0, -14);
    ctx.quadraticCurveTo(13, -10, 15, 10);
    ctx.lineTo(-15, 10);
    ctx.quadraticCurveTo(-13, -10, 0, -14);
    ctx.closePath();
    ctx.fill();
    ctx.fillStyle = '#FFFFFF';
    ctx.beginPath(); ctx.arc(0, 13, 3.6, 0, TAU); ctx.fill();
    ctx.restore();
    drawStar4(ctx, -REF_R * 0.78, -REF_R * 0.62, 7.5, '#FEF08A');
  }
}

function drawXmasSnowGlobe(ctx, layer, t) {
  if (layer === 'back') {
    const g = ctx.createRadialGradient(0, 0, REF_R * 0.75, 0, 0, 126);
    g.addColorStop(0, 'rgba(186,230,253,0.22)');
    g.addColorStop(1, 'transparent');
    ctx.fillStyle = g;
    ctx.beginPath(); ctx.arc(0, 0, 126, 0, TAU); ctx.fill();
  } else {
    drawRim(ctx, 'rgba(224,242,254,0.9)', 2.8);
    ctx.strokeStyle = 'rgba(56,189,248,0.45)';
    ctx.lineWidth = 5.5;
    ctx.beginPath(); ctx.arc(0, 0, REF_R + 6, 0, TAU); ctx.stroke();
    for (let i = 0; i < 10; i++) {
      const life = (t * 0.26 + i * 0.17) % 1;
      const x = Math.sin(i * 4.2 + t) * (REF_R * 0.85);
      const y = -REF_R + life * (REF_R * 2);
      if (x * x + y * y < (REF_R + 10) * (REF_R + 10)) {
        ctx.fillStyle = `rgba(255,255,255,${Math.sin(life * Math.PI) * 0.9})`;
        ctx.beginPath(); ctx.arc(x, y, 2.2 + (i % 2), 0, TAU); ctx.fill();
      }
    }
  }
}

function drawTetBlossom5(ctx, x, y, r, color) {
  ctx.fillStyle = color;
  for (let i = 0; i < 5; i++) {
    const a = (i * 72 - 90) * Math.PI / 180;
    ctx.beginPath();
    ctx.arc(x + Math.cos(a) * r * 0.56, y + Math.sin(a) * r * 0.56, r * 0.38, 0, TAU);
    ctx.fill();
  }
  ctx.fillStyle = '#C8281E';
  ctx.beginPath();
  ctx.arc(x, y, r * 0.24, 0, TAU);
  ctx.fill();
}

function drawTetDragon(ctx, layer, t) {
  if (layer === 'back') {
    const g = ctx.createRadialGradient(0, 0, REF_R * 0.72, 0, 0, 146);
    g.addColorStop(0, 'rgba(200,40,30,0.34)');
    g.addColorStop(0.55, 'rgba(229,184,91,0.22)');
    g.addColorStop(1, 'transparent');
    ctx.fillStyle = g;
    ctx.beginPath(); ctx.arc(0, 0, 146, 0, TAU); ctx.fill();
  } else {
    drawRim(ctx, '#C8281E', 5.4);
    drawRim(ctx, '#E5B85B', 2.2);
    for (let i = 0; i < 12; i++) {
      const a = (i / 12) * TAU + t * 0.4;
      const rx = Math.cos(a) * (REF_R + 7);
      const ry = Math.sin(a) * (REF_R + 7);
      ctx.fillStyle = i % 2 === 0 ? '#E5B85B' : '#FDF3D7';
      ctx.beginPath(); ctx.arc(rx, ry, i % 2 === 0 ? 3.2 : 1.9, 0, TAU); ctx.fill();
    }
    // Golden apricot imperial crest at top
    drawTetBlossom5(ctx, 0, -REF_R - 8, 12, '#E5B85B');
    drawTetBlossom5(ctx, -18, -REF_R - 2, 7.5, '#FDE047');
    drawTetBlossom5(ctx, 18, -REF_R - 2, 7.5, '#FDE047');
  }
}

function drawTetApricot(ctx, layer, t) {
  if (layer === 'back') {
    const g = ctx.createRadialGradient(0, 0, REF_R * 0.75, 0, 0, 134);
    g.addColorStop(0, 'rgba(245,158,11,0.26)');
    g.addColorStop(1, 'transparent');
    ctx.fillStyle = g;
    ctx.beginPath(); ctx.arc(0, 0, 134, 0, TAU); ctx.fill();
  } else {
    drawRim(ctx, '#3A1D12', 4.6);
    drawRim(ctx, '#E5B85B', 1.8);
    const pts = [-145, -105, -60, -25, 35, 135];
    pts.forEach((deg, idx) => {
      const a = deg * Math.PI / 180;
      const r = REF_R + 5 + Math.sin(t * 2 + idx) * 1.4;
      drawTetBlossom5(ctx, Math.cos(a) * r, Math.sin(a) * r, idx % 2 === 0 ? 9.5 : 7, '#FDE047');
    });
  }
}

function drawTetLantern(ctx, layer, t) {
  const sway = Math.sin(t * 2.2) * 0.14;
  if (layer === 'back') {
    const g = ctx.createRadialGradient(0, 0, REF_R * 0.75, 0, 0, 132);
    g.addColorStop(0, 'rgba(253,164,175,0.24)');
    g.addColorStop(0.6, 'rgba(200,40,30,0.16)');
    g.addColorStop(1, 'transparent');
    ctx.fillStyle = g;
    ctx.beginPath(); ctx.arc(0, 0, 132, 0, TAU); ctx.fill();
  } else {
    drawRim(ctx, '#C8281E', 3.4);
    drawRim(ctx, '#FDA4AF', 1.4);
    [-1, 1].forEach((side) => {
      ctx.save();
      ctx.translate(side * (REF_R + 4), 10);
      ctx.rotate(sway * side);
      ctx.fillStyle = '#C8281E';
      ctx.beginPath(); ctx.ellipse(0, 0, 8.5, 12.5, 0, 0, TAU); ctx.fill();
      ctx.fillStyle = '#E5B85B';
      ctx.fillRect(-5, -13.5, 10, 2.6);
      ctx.fillRect(-5, 11, 10, 2.6);
      ctx.strokeStyle = '#E5B85B';
      ctx.lineWidth = 1.6;
      ctx.beginPath(); ctx.moveTo(0, 13.5); ctx.lineTo(0, 22); ctx.stroke();
      ctx.restore();
    });
    drawTetBlossom5(ctx, -REF_R * 0.65, -REF_R * 0.72, 8.5, '#FDA4AF');
    drawTetBlossom5(ctx, REF_R * 0.65, -REF_R * 0.72, 7.5, '#FDA4AF');
  }
}

function drawTetEnvelope(ctx, layer, t) {
  if (layer === 'back') {
    const g = ctx.createRadialGradient(0, 0, REF_R * 0.76, 0, 0, 124);
    g.addColorStop(0, 'rgba(229,184,91,0.22)');
    g.addColorStop(1, 'transparent');
    ctx.fillStyle = g;
    ctx.beginPath(); ctx.arc(0, 0, 124, 0, TAU); ctx.fill();
  } else {
    drawRim(ctx, '#C8281E', 4.0);
    ctx.strokeStyle = '#E5B85B';
    ctx.lineWidth = 1.8;
    ctx.setLineDash([8, 6]);
    ctx.beginPath(); ctx.arc(0, 0, REF_R + 5.5, t * 0.3, t * 0.3 + TAU); ctx.stroke();
    ctx.setLineDash([]);
    // Lucky coin charm at bottom-right
    const cx = REF_R * 0.74, cy = REF_R * 0.72;
    ctx.fillStyle = '#E5B85B';
    ctx.beginPath(); ctx.arc(cx, cy, 10, 0, TAU); ctx.fill();
    ctx.fillStyle = '#18080A';
    ctx.fillRect(cx - 3.2, cy - 3.2, 6.4, 6.4);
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
  XMAS_2026_FROST_CROWN: drawXmasFrostCrown,
  XMAS_2026_AURORA_WREATH: drawXmasAuroraWreath,
  XMAS_2026_CANDY_BELL: drawXmasCandyBell,
  XMAS_2026_SNOW_GLOBE: drawXmasSnowGlobe,
  TET_2027_IMPERIAL_DRAGON: drawTetDragon,
  TET_2027_APRICOT_BLOSSOM: drawTetApricot,
  TET_2027_PEACH_LANTERN: drawTetLantern,
  TET_2027_LUCKY_ENVELOPE: drawTetEnvelope,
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
  const tw = Math.max(160, Math.round(rect.width * dpr));
  const th = Math.max(160, Math.round(rect.height * dpr));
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
