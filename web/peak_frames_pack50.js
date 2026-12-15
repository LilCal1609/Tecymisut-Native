// Tecymisut — Pack 50 Companion Renderer (Mythic #5 + 4 Legendary + 20 Epic + 15 Uncommon)
// Exact 1:1 parity with Android PeakFramesPack50.kt in normalized 320x320 space (R_avatar = 68).

const TAU = Math.PI * 2;
const R = 68;

function star4(ctx, x, y, r, col, add = false) {
  const ir = r * 0.24;
  ctx.save();
  if (add) ctx.globalCompositeOperation = 'lighter';
  ctx.fillStyle = col;
  ctx.beginPath();
  ctx.moveTo(x, y - r); ctx.lineTo(x + ir, y - ir);
  ctx.lineTo(x + r, y); ctx.lineTo(x + ir, y + ir);
  ctx.lineTo(x, y + r); ctx.lineTo(x - ir, y + ir);
  ctx.lineTo(x - r, y); ctx.lineTo(x - ir, y - ir);
  ctx.closePath(); ctx.fill();
  ctx.restore();
}

function rim(ctx, col, w = 2.4) {
  ctx.save();
  ctx.strokeStyle = col; ctx.globalAlpha = 0.42; ctx.lineWidth = w + 2.8;
  ctx.beginPath(); ctx.arc(0, 0, R + 1.4, 0, TAU); ctx.stroke();
  ctx.globalAlpha = 1; ctx.lineWidth = w;
  ctx.beginPath(); ctx.arc(0, 0, R, 0, TAU); ctx.stroke();
  ctx.restore();
}

function halo(ctx, c0, c1, rad = 148) {
  const g = ctx.createRadialGradient(0, 0, 18, 0, 0, rad);
  g.addColorStop(0, c0); g.addColorStop(0.55, c1); g.addColorStop(1, 'rgba(0,0,0,0)');
  ctx.fillStyle = g; ctx.beginPath(); ctx.arc(0, 0, rad, 0, TAU); ctx.fill();
}

function polyRing(ctx, r, sides, rotRad, col, sw) {
  ctx.save();
  ctx.strokeStyle = col; ctx.lineWidth = sw; ctx.lineJoin = 'miter';
  ctx.beginPath();
  for (let i = 0; i < sides; i++) {
    const a = rotRad + (i / sides) * TAU;
    const x = Math.cos(a) * r, y = Math.sin(a) * r;
    if (i === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y);
  }
  ctx.closePath(); ctx.stroke();
  ctx.restore();
}

function ring3DHalf(ctx, rx, ry, tiltRad, backPass, ringCol, coreCol, sw, t, cnt, speed) {
  ctx.save();
  ctx.rotate(tiltRad);
  const sA = backPass ? Math.PI : 0, eA = backPass ? TAU : Math.PI;
  ctx.beginPath(); ctx.ellipse(0, 0, rx, ry, 0, sA, eA);
  ctx.strokeStyle = ringCol; ctx.globalAlpha = backPass ? 0.48 : 0.92;
  ctx.lineWidth = backPass ? sw * 0.72 : sw; ctx.lineCap = 'round';
  ctx.stroke();
  if (!backPass) { ctx.strokeStyle = coreCol; ctx.globalAlpha = 0.85; ctx.lineWidth = sw * 0.34; ctx.stroke(); }
  ctx.globalAlpha = 1;
  for (let i = 0; i < cnt; i++) {
    const a = (i / cnt) * TAU + t * speed, na = ((a % TAU) + TAU) % TAU;
    if ((na >= Math.PI) !== backPass) continue;
    const nx = Math.cos(a) * rx, ny = Math.sin(a) * ry;
    if (i % 4 === 0) star4(ctx, nx, ny, backPass ? 4.2 : 6.8, coreCol, !backPass);
    else { ctx.fillStyle = ringCol; ctx.beginPath(); ctx.arc(nx, ny, backPass ? 1.8 : 2.6, 0, TAU); ctx.fill(); }
  }
  ctx.restore();
}

// ---- MYTHIC #5: PHOENIX ECLIPSE ----
function drawPhoenixEclipse(ctx, layer, t, surge = 0) {
  const energy = Math.pow(Math.max(0, Math.sin(t * 4.8)), 2) * 0.6 + surge;
  if (layer === 'back') {
    const flap = Math.sin(t * 2.6) * (0.65 + energy * 0.45);
    halo(ctx, `rgba(255,87,34,${0.42 + energy * 0.25})`, 'rgba(153,27,27,0.22)', 154);
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    ctx.fillStyle = 'rgba(255,109,0,0.52)'; ctx.beginPath(); ctx.arc(0, -68, 48, 0, TAU); ctx.fill();
    ctx.restore();
    ctx.fillStyle = '#09090b'; ctx.beginPath(); ctx.arc(0, -68, 36, 0, TAU); ctx.fill();
    ctx.strokeStyle = '#fde047'; ctx.lineWidth = 3.2; ctx.beginPath(); ctx.arc(0, -68, 37, 0, TAU); ctx.stroke();
    const fs = [[118, 20, -0.73, -20], [128, 21, -0.38, -8], [116, 19, -0.07, 6], [100, 16, 0.24, 18], [82, 14, 0.56, 28], [64, 11, 0.84, 38]];
    for (const side of [-1, 1]) {
      ctx.save(); ctx.scale(side, 1); ctx.translate(42, 4); ctx.rotate(-0.14 + flap * 0.17);
      fs.forEach(([len, w, a, fy], idx) => {
        ctx.save(); ctx.translate(0, fy); ctx.rotate(a + flap * (0.045 + idx * 0.015));
        const g = ctx.createLinearGradient(0, 0, len, 0);
        g.addColorStop(0, '#7f1d1d'); g.addColorStop(0.35, '#ff3d00'); g.addColorStop(0.75, '#ffab00'); g.addColorStop(1, '#fffbeb');
        ctx.fillStyle = g;
        ctx.beginPath(); ctx.moveTo(0, 0);
        ctx.bezierCurveTo(len * 0.32, -w * 1.1, len * 0.75, -w * 0.7, len, -w * 0.25);
        ctx.bezierCurveTo(len * 0.72, w * 0.65, len * 0.30, w * 0.70, 0, 0); ctx.closePath(); ctx.fill();
        ctx.restore();
      });
      ctx.restore();
    }
    ring3DHalf(ctx, 134, 36, 0.31, true, '#ff5722', '#fef08a', 4.2, t, 14, -1.0);
  } else {
    rim(ctx, '#ffab00', 2.8);
    ring3DHalf(ctx, 134, 36, 0.31, false, '#ff6d00', '#fffbeb', 4.4, t, 14, -1.0);
    const wag = Math.sin(t * 2.8) * 8;
    ctx.save(); ctx.globalCompositeOperation = 'lighter'; ctx.lineCap = 'round';
    const tp = () => { ctx.beginPath(); ctx.moveTo(-88, 44); ctx.bezierCurveTo(-26, 96 + wag, 44, 88 - wag, 92, 28); };
    ctx.strokeStyle = 'rgba(255,61,0,0.55)'; ctx.lineWidth = 13; tp(); ctx.stroke();
    ctx.strokeStyle = '#fde047'; ctx.lineWidth = 4.5; tp(); ctx.stroke();
    ctx.restore();
    star4(ctx, 0, -R - 20, 12, '#fffbeb', true);
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 16; i++) {
      const l = (t * 0.36 + i / 16) % 1, a = Math.sin(l * Math.PI);
      ctx.fillStyle = i % 2 === 0 ? `rgba(255,171,0,${a * 0.94})` : `rgba(255,61,0,${a * 0.94})`;
      ctx.beginPath(); ctx.arc(Math.sin(i * 6.3) * 98 + Math.sin(t * 2.6 + i) * 14, 96 - l * 214, 2 + (i % 3) * 1.1, 0, TAU); ctx.fill();
    }
    ctx.restore();
  }
}

// ---- 4 NEW LEGENDARY ----
function drawCyberKitsune(ctx, layer, t, surge = 0) {
  if (layer === 'back') {
    halo(ctx, `rgba(56,249,255,${0.34 + surge * 0.22})`, 'rgba(255,77,109,0.16)', 152);
    for (let i = 0; i < 6; i++) {
      const side = i < 3 ? -1 : 1, idx = i % 3;
      const deg = (side * (32 + idx * 34) + Math.sin(t * 2.4 + i * 1.1) * 7) * Math.PI / 180;
      const len = 118 - idx * 10, w = 22;
      ctx.save(); ctx.translate(0, 14); ctx.rotate(deg);
      const g = ctx.createLinearGradient(0, -len, 0, 0);
      g.addColorStop(0, '#ff4d6d'); g.addColorStop(0.32, '#f8fafc'); g.addColorStop(0.82, '#38f9ff'); g.addColorStop(1, '#0f172a');
      ctx.fillStyle = g; ctx.strokeStyle = 'rgba(56,249,255,0.55)'; ctx.lineWidth = 1.4;
      ctx.beginPath(); ctx.moveTo(0, 0);
      ctx.bezierCurveTo(side * w, -len * 0.35, side * w * 1.25, -len * 0.78, 0, -len);
      ctx.bezierCurveTo(-side * w * 0.6, -len * 0.75, -side * w * 0.5, -len * 0.32, 0, 0);
      ctx.closePath(); ctx.fill(); ctx.stroke(); ctx.restore();
    }
    for (const side of [-1, 1]) {
      ctx.save(); ctx.scale(side, 1);
      ctx.fillStyle = '#f8fafc'; ctx.strokeStyle = '#ff4d6d'; ctx.lineWidth = 2;
      ctx.beginPath(); ctx.moveTo(22, -54); ctx.lineTo(66, -124); ctx.lineTo(78, -42); ctx.closePath(); ctx.fill(); ctx.stroke();
      ctx.fillStyle = 'rgba(255,77,109,0.85)';
      ctx.beginPath(); ctx.moveTo(34, -58); ctx.lineTo(62, -106); ctx.lineTo(68, -50); ctx.closePath(); ctx.fill();
      ctx.restore();
    }
  } else {
    rim(ctx, '#38f9ff', 2.6);
    star4(ctx, 0, -R, 9, '#ff4d6d');
    ctx.save(); ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 5; i++) {
      const a = (i / 5) * TAU + t * 0.9, rr = R + 20 + Math.sin(t * 2.8 + i * 2) * 6;
      const fx = Math.cos(a) * rr, fy = Math.sin(a) * rr;
      ctx.fillStyle = 'rgba(56,249,255,0.42)'; ctx.beginPath(); ctx.arc(fx, fy, 13, 0, TAU); ctx.fill();
      ctx.fillStyle = '#e0f2fe';
      ctx.beginPath(); ctx.moveTo(fx, fy - 12); ctx.quadraticCurveTo(fx + 7, fy, fx, fy + 6); ctx.quadraticCurveTo(fx - 7, fy, fx, fy - 12); ctx.closePath(); ctx.fill();
    }
    ctx.restore();
  }
}

function drawFrostValkyrie(ctx, layer, t, surge = 0) {
  if (layer === 'back') {
    halo(ctx, `rgba(56,189,248,${0.38 + surge * 0.22})`, 'rgba(29,78,216,0.18)', 152);
    const fl = Math.sin(t * 2.4) * 0.08;
    const shs = [[46, -18, 142, -84, 126, -44], [54, -4, 148, -34, 134, -4], [54, 12, 138, 14, 114, 34], [46, 26, 112, 52, 84, 64]];
    for (const side of [-1, 1]) {
      ctx.save(); ctx.scale(side, 1); ctx.rotate(fl);
      shs.forEach(([x0, y0, x1, y1, x2, y2]) => {
        const g = ctx.createLinearGradient(x0, y0, x1, y1);
        g.addColorStop(0, '#1e40af'); g.addColorStop(0.5, '#38bdf8'); g.addColorStop(1, '#f0f9ff');
        ctx.fillStyle = g; ctx.strokeStyle = 'rgba(255,255,255,0.85)'; ctx.lineWidth = 1.4;
        ctx.beginPath(); ctx.moveTo(x0, y0); ctx.lineTo(x1, y1); ctx.lineTo(x2, y2); ctx.closePath(); ctx.fill(); ctx.stroke();
      });
      ctx.restore();
    }
    ring3DHalf(ctx, 126, 34, -0.28, true, '#7dd3fc', '#ffffff', 3.2, t, 12, 0.85);
  } else {
    rim(ctx, '#e0f2fe', 2.6);
    ring3DHalf(ctx, 126, 34, -0.28, false, '#7dd3fc', '#ffffff', 3.4, t, 12, 0.85);
    const ty = -R - 4;
    const tg = ctx.createLinearGradient(0, ty - 34, 0, ty + 14);
    tg.addColorStop(0, '#ffffff'); tg.addColorStop(1, '#0284c7');
    ctx.fillStyle = tg; ctx.strokeStyle = '#ffffff'; ctx.lineWidth = 1.6;
    ctx.beginPath(); ctx.moveTo(-42, ty + 14); ctx.lineTo(-24, ty - 18); ctx.lineTo(-10, ty - 2); ctx.lineTo(0, ty - 34); ctx.lineTo(10, ty - 2); ctx.lineTo(24, ty - 18); ctx.lineTo(42, ty + 14); ctx.closePath();
    ctx.fill(); ctx.stroke();
    star4(ctx, 0, ty - 16, 9, '#ffffff', true);
    for (let i = 0; i < 8; i++) {
      const a = (i / 8) * TAU - t * 0.7, rr = R + 22 + (i % 3) * 8;
      star4(ctx, Math.cos(a) * rr, Math.sin(a) * rr, 4.5 + (i % 2) * 2.5, '#e0f2fe', true);
    }
  }
}

function drawAbyssLeviathan(ctx, layer, t, surge = 0) {
  if (layer === 'back') {
    halo(ctx, `rgba(6,182,212,${0.36 + surge * 0.22})`, 'rgba(12,74,110,0.24)', 152);
    ctx.lineCap = 'round';
    ctx.strokeStyle = '#0e7490'; ctx.lineWidth = 5.5; ctx.beginPath(); ctx.moveTo(0, 124); ctx.lineTo(0, -134); ctx.stroke();
    ctx.strokeStyle = '#2ee6a6'; ctx.lineWidth = 2.0; ctx.beginPath(); ctx.moveTo(0, 120); ctx.lineTo(0, -132); ctx.stroke();
    for (const side of [-1, 1]) {
      ctx.strokeStyle = '#2ee6a6'; ctx.lineWidth = 4.2;
      ctx.beginPath(); ctx.moveTo(0, -86); ctx.bezierCurveTo(side * 34, -86, side * 38, -114, side * 26, -134); ctx.stroke();
      ctx.save(); ctx.scale(side, 1); ctx.rotate(Math.sin(t * 2.4) * 0.10);
      const fg = ctx.createLinearGradient(54, 0, 136, 0);
      fg.addColorStop(0, '#0c4a6e'); fg.addColorStop(0.6, '#06b6d4'); fg.addColorStop(1, '#2ee6a6');
      ctx.fillStyle = fg; ctx.strokeStyle = '#67e8f9'; ctx.lineWidth = 1.5;
      ctx.beginPath(); ctx.moveTo(56, -32); ctx.bezierCurveTo(118, -64, 142, -12, 128, 24); ctx.bezierCurveTo(106, 52, 72, 44, 54, 26); ctx.closePath(); ctx.fill(); ctx.stroke();
      ctx.restore();
    }
    ring3DHalf(ctx, 130, 36, 0.35, true, '#06b6d4', '#2ee6a6', 4.0, t, 14, 0.9);
  } else {
    rim(ctx, '#2ee6a6', 2.6);
    ring3DHalf(ctx, 130, 36, 0.35, false, '#2ee6a6', '#ffffff', 4.2, t, 14, 0.9);
    for (let i = 0; i < 12; i++) {
      const l = (t * 0.32 + i / 12) % 1, a = Math.sin(l * Math.PI);
      const bx = Math.sin(i * 5.1) * 92 + Math.sin(t * 2.4 + i) * 10, by = 96 - l * 206, r = 2.8 + (i % 3) * 1.8;
      ctx.strokeStyle = `rgba(103,232,249,${a * 0.85})`; ctx.lineWidth = 1.4; ctx.beginPath(); ctx.arc(bx, by, r, 0, TAU); ctx.stroke();
      ctx.fillStyle = `rgba(255,255,255,${a * 0.8})`; ctx.beginPath(); ctx.arc(bx - r * 0.3, by - r * 0.3, r * 0.3, 0, TAU); ctx.fill();
    }
  }
}

function drawSakugaShogun(ctx, layer, t, surge = 0) {
  if (layer === 'back') {
    halo(ctx, `rgba(255,46,85,${0.36 + surge * 0.25})`, 'rgba(9,9,11,0.25)', 152);
    const ty = -92; ctx.lineCap = 'round';
    ctx.strokeStyle = '#dc2626'; ctx.lineWidth = 9; ctx.beginPath(); ctx.moveTo(-78, ty - 14); ctx.lineTo(78, ty - 14); ctx.stroke();
    ctx.strokeStyle = '#991b1b'; ctx.lineWidth = 5.5; ctx.beginPath(); ctx.moveTo(-64, ty + 4); ctx.lineTo(64, ty + 4); ctx.stroke();
    ctx.strokeStyle = '#dc2626'; ctx.lineWidth = 7;
    ctx.beginPath(); ctx.moveTo(-48, ty - 10); ctx.lineTo(-56, 44); ctx.moveTo(48, ty - 10); ctx.lineTo(56, 44); ctx.stroke();
    for (const deg of [-0.73, 0.73]) {
      ctx.save(); ctx.rotate(deg);
      const bg = ctx.createLinearGradient(0, -138, 0, 108);
      bg.addColorStop(0, '#ffffff'); bg.addColorStop(0.45, '#cbd5e1'); bg.addColorStop(1, '#09090b');
      ctx.fillStyle = bg; ctx.beginPath(); ctx.moveTo(-4, 108); ctx.lineTo(-4, -124); ctx.lineTo(5, -138); ctx.lineTo(5, 108); ctx.closePath(); ctx.fill();
      ctx.save(); ctx.globalCompositeOperation = 'lighter';
      ctx.strokeStyle = '#ff2e55'; ctx.lineWidth = 2.0; ctx.beginPath(); ctx.moveTo(4.5, -134); ctx.lineTo(4.5, 88); ctx.stroke(); ctx.restore();
      ctx.strokeStyle = '#facc15'; ctx.lineWidth = 4.5; ctx.beginPath(); ctx.moveTo(-14, 92); ctx.lineTo(14, 92); ctx.stroke();
      ctx.restore();
    }
  } else {
    rim(ctx, '#ff2e55', 2.6);
    const sp = (t * 0.65) % 1, sa = Math.sin(sp * Math.PI);
    const a0 = -0.6 + sp * 0.7;
    ctx.save(); ctx.globalCompositeOperation = 'lighter'; ctx.lineCap = 'round';
    ctx.strokeStyle = `rgba(255,46,85,${sa * 0.85})`; ctx.lineWidth = 10 * sa;
    ctx.beginPath(); ctx.arc(0, 0, R + 18, a0, a0 + 2.5); ctx.stroke();
    ctx.strokeStyle = `rgba(255,255,255,${sa})`; ctx.lineWidth = 3.2 * sa;
    ctx.beginPath(); ctx.arc(0, 0, R + 18, a0 + 0.25, a0 + 2.15); ctx.stroke();
    ctx.restore();
    for (let i = 0; i < 10; i++) {
      const l = (t * 0.25 + i / 10) % 1, a = Math.sin(l * Math.PI);
      ctx.save(); ctx.translate(90 - l * 192, -72 + l * 164 + Math.sin(t * 2.4 + i) * 14); ctx.rotate(t * 1.4 + i);
      ctx.fillStyle = `rgba(255,179,198,${a * 0.92})`; ctx.beginPath(); ctx.ellipse(0, 0, 6, 3.2, 0, 0, TAU); ctx.fill(); ctx.restore();
    }
  }
}

// ---- 20 EPIC FRAMES ----
function sakura5(ctx, x, y, r, rot) {
  ctx.save(); ctx.translate(x, y); ctx.rotate(rot);
  ctx.fillStyle = '#ffb3c6';
  for (let i = 0; i < 5; i++) {
    ctx.save(); ctx.rotate((i / 5) * TAU);
    ctx.beginPath(); ctx.moveTo(0, 0); ctx.bezierCurveTo(-r * 0.55, -r * 0.5, -r * 0.35, -r, 0, -r * 0.85);
    ctx.bezierCurveTo(r * 0.35, -r, r * 0.55, -r * 0.5, 0, 0); ctx.closePath(); ctx.fill(); ctx.restore();
  }
  ctx.fillStyle = '#fde047'; ctx.beginPath(); ctx.arc(0, 0, r * 0.22, 0, TAU); ctx.fill(); ctx.restore();
}

const EPIC_DRAWERS = {
  PEAK_E01_SOLAR_PHARAOH(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(250,204,21,0.34)', 'rgba(29,78,216,0.16)');
      for (const s of [-1, 1]) {
        ctx.save(); ctx.translate(0, -92); ctx.scale(s, 1);
        const g = ctx.createLinearGradient(0, 0, 92, 0); g.addColorStop(0, '#facc15'); g.addColorStop(1, '#2563eb');
        ctx.fillStyle = g; ctx.beginPath(); ctx.moveTo(16, 0); ctx.lineTo(92, -18); ctx.lineTo(82, 8); ctx.lineTo(20, 14); ctx.closePath(); ctx.fill(); ctx.restore();
      }
      ctx.fillStyle = '#facc15'; ctx.beginPath(); ctx.arc(0, -92, 20, 0, TAU); ctx.fill();
      ctx.fillStyle = '#fef08a'; ctx.beginPath(); ctx.arc(0, -92, 14, 0, TAU); ctx.fill();
    } else {
      rim(ctx, '#facc15', 3);
      ctx.strokeStyle = '#1d4ed8'; ctx.lineWidth = 4.2; ctx.beginPath(); ctx.arc(0, 0, R + 7, 0, TAU); ctx.stroke();
      star4(ctx, 0, R + 8, 9, '#38bdf8', true);
      for (let i = 0; i < 8; i++) { const a = (i / 8) * TAU + t * 0.8; ctx.fillStyle = '#fef08a'; ctx.beginPath(); ctx.arc(Math.cos(a) * (R + 16), Math.sin(a) * (R + 16), 2.4, 0, TAU); ctx.fill(); }
    }
  },
  PEAK_E02_SAKURA_SHRINE(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(255,143,171,0.32)', 'rgba(220,38,38,0.14)');
      ctx.strokeStyle = '#dc2626'; ctx.lineCap = 'round';
      ctx.lineWidth = 8; ctx.beginPath(); ctx.moveTo(-72, -90); ctx.lineTo(72, -90); ctx.stroke();
      ctx.lineWidth = 6; ctx.beginPath(); ctx.moveTo(-46, -90); ctx.lineTo(-46, 40); ctx.moveTo(46, -90); ctx.lineTo(46, 40); ctx.stroke();
    } else {
      rim(ctx, '#ff8fab', 2.4);
      const sw = Math.sin(t * 2) * 0.14; sakura5(ctx, -58, 48, 20, sw); sakura5(ctx, 58, -48, 17, -sw);
      for (let i = 0; i < 8; i++) { const l = (t * 0.25 + i / 8) % 1; ctx.fillStyle = `rgba(255,209,232,${Math.sin(l * Math.PI)})`; ctx.beginPath(); ctx.ellipse(80 - l * 170, -70 + l * 150, 4.5, 2.5, t + i, 0, TAU); ctx.fill(); }
    }
  },
  PEAK_E03_ARCANE_HEX(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(192,132,252,0.34)', 'rgba(88,28,135,0.18)');
      polyRing(ctx, 110, 3, t * 0.65, 'rgba(253,224,71,0.82)', 2.4);
      polyRing(ctx, 110, 3, t * 0.65 + Math.PI / 3, 'rgba(192,132,252,0.82)', 2.4);
      ctx.strokeStyle = 'rgba(192,132,252,0.55)'; ctx.lineWidth = 2; ctx.beginPath(); ctx.arc(0, 0, 110, 0, TAU); ctx.stroke();
    } else {
      rim(ctx, '#c084fc', 2.4);
      for (let i = 0; i < 6; i++) { const a = (i / 6) * TAU - t * 0.8; star4(ctx, Math.cos(a) * (R + 18), Math.sin(a) * (R + 18), 7, '#fef08a', true); }
    }
  },
  PEAK_E04_SYNTH_HORIZON(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(255,46,147,0.34)', 'rgba(0,245,212,0.16)');
      const sy = -42, sr = 66, g = ctx.createLinearGradient(0, sy - sr, 0, sy + sr);
      g.addColorStop(0, '#ffe066'); g.addColorStop(0.55, '#ff2e93'); g.addColorStop(1, '#7e22ce');
      ctx.fillStyle = g; ctx.beginPath(); ctx.arc(0, sy, sr, 0, TAU); ctx.fill();
      ctx.strokeStyle = '#09090b';
      for (let st = 0; st < 4; st++) { ctx.lineWidth = 3 + st * 1.2; ctx.beginPath(); ctx.moveTo(-sr, sy + 12 + st * 13); ctx.lineTo(sr, sy + 12 + st * 13); ctx.stroke(); }
    } else {
      rim(ctx, '#00f5d4', 2.6);
      polyRing(ctx, R + 18, 3, -Math.PI / 2 + Math.sin(t * 1.6) * 0.14, '#ff2e93', 2.6);
      ctx.strokeStyle = '#00f5d4'; ctx.lineWidth = 3.2; ctx.lineCap = 'round';
      for (let i = 0; i < 7; i++) { const bh = 6 + (0.5 + 0.5 * Math.sin(t * 6.5 + i * 0.9)) * 14, bx = (i - 3) * 11; ctx.beginPath(); ctx.moveTo(bx, R + 12); ctx.lineTo(bx, R + 12 + bh); ctx.stroke(); }
    }
  },
  PEAK_E05_AMETHYST_GEODE(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(168,85,247,0.34)', 'rgba(88,28,135,0.20)');
      for (let i = 0; i < 10; i++) {
        const len = 36 + (i % 3) * 14;
        ctx.save(); ctx.rotate(((i * 36 + 12) * Math.PI) / 180);
        const g = ctx.createLinearGradient(0, -(R + len), 0, -R); g.addColorStop(0, '#f3e8ff'); g.addColorStop(0.45, '#a855f7'); g.addColorStop(1, '#3b0764');
        ctx.fillStyle = g; ctx.strokeStyle = '#e9d5ff'; ctx.lineWidth = 1.2;
        ctx.beginPath(); ctx.moveTo(-9, -R); ctx.lineTo(0, -(R + len)); ctx.lineTo(9, -R); ctx.closePath(); ctx.fill(); ctx.stroke(); ctx.restore();
      }
    } else {
      rim(ctx, '#e9d5ff', 2.4);
      for (let i = 0; i < 5; i++) { const a = (i / 5) * TAU + t * 0.7; star4(ctx, Math.cos(a) * (R + 22), Math.sin(a) * (R + 22), 7.5, '#ffffff', true); }
    }
  },
  PEAK_E06_OCEAN_KOI(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(45,212,191,0.30)', 'rgba(14,116,144,0.16)');
      const lp = (t * 0.45) % 1;
      ctx.strokeStyle = `rgba(94,234,212,${(1 - lp) * 0.65})`; ctx.lineWidth = 2; ctx.beginPath(); ctx.arc(0, 0, R + 18 + lp * 32, 0, TAU); ctx.stroke();
    } else {
      rim(ctx, '#5eead4', 2.4);
      const koi = (a, bc, fc) => {
        ctx.save(); ctx.translate(Math.cos(a) * (R + 18), Math.sin(a) * (R + 18)); ctx.rotate(a + Math.PI / 2);
        ctx.fillStyle = bc; ctx.strokeStyle = fc; ctx.lineWidth = 1.2;
        ctx.beginPath(); ctx.moveTo(0, -18); ctx.bezierCurveTo(11, -8, 8, 10, 0, 22); ctx.bezierCurveTo(-8, 10, -11, -8, 0, -18); ctx.closePath(); ctx.fill(); ctx.stroke();
        ctx.fillStyle = fc; ctx.beginPath(); ctx.moveTo(0, 20); ctx.lineTo(-10, 32); ctx.lineTo(10, 32); ctx.closePath(); ctx.fill(); ctx.restore();
      };
      koi(t * 0.9, '#ff5722', '#fde047'); koi(t * 0.9 + Math.PI, '#f8fafc', '#ff5722');
    }
  },
  PEAK_E07_ROYAL_CROWN(ctx, layer, t) {
    if (layer === 'back') { halo(ctx, 'rgba(250,204,21,0.36)', 'rgba(180,83,9,0.16)'); }
    else {
      rim(ctx, '#facc15', 3);
      const ty = -R - 4, g = ctx.createLinearGradient(0, ty - 38, 0, ty + 14);
      g.addColorStop(0, '#fef9c3'); g.addColorStop(0.55, '#facc15'); g.addColorStop(1, '#b45309');
      ctx.fillStyle = g; ctx.strokeStyle = '#78350f'; ctx.lineWidth = 1.5;
      ctx.beginPath(); ctx.moveTo(-46, ty + 14); ctx.lineTo(-52, ty - 24); ctx.lineTo(-24, ty - 4); ctx.lineTo(0, ty - 38); ctx.lineTo(24, ty - 4); ctx.lineTo(52, ty - 24); ctx.lineTo(46, ty + 14); ctx.closePath(); ctx.fill(); ctx.stroke();
      ctx.fillStyle = '#e11d48'; ctx.beginPath(); ctx.arc(0, ty - 4, 5.5, 0, TAU); ctx.fill();
      ctx.fillStyle = '#10b981'; ctx.beginPath(); ctx.arc(-24, ty + 2, 4, 0, TAU); ctx.arc(24, ty + 2, 4, 0, TAU); ctx.fill();
      star4(ctx, 0, ty - 38, 9 + Math.sin(t * 4) * 2, '#ffffff', true);
    }
  },
  PEAK_E08_SHADOW_SHINOBI(ctx, layer, t) {
    if (layer === 'back') halo(ctx, 'rgba(99,102,241,0.34)', 'rgba(30,27,75,0.24)');
    else {
      rim(ctx, '#818cf8', 2.4);
      for (let i = 0; i < 4; i++) {
        const a = (i / 4) * TAU + t * 0.9;
        ctx.save(); ctx.translate(Math.cos(a) * (R + 24), Math.sin(a) * (R + 24)); ctx.rotate(t * 5.2 + i);
        star4(ctx, 0, 0, 15, '#1e1b4b'); star4(ctx, 0, 0, 11, '#c7d2fe');
        ctx.fillStyle = '#09090b'; ctx.beginPath(); ctx.arc(0, 0, 3.2, 0, TAU); ctx.fill(); ctx.restore();
      }
    }
  },
  PEAK_E09_EMERALD_ELF(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(16,185,129,0.32)', 'rgba(6,78,59,0.18)');
      for (let i = 0; i < 12; i++) {
        const a = (i / 12) * TAU;
        ctx.save(); ctx.translate(Math.cos(a) * (R + 16), Math.sin(a) * (R + 16)); ctx.rotate(a + 0.78 + Math.sin(t * 2.4 + i) * 0.08);
        ctx.fillStyle = '#10b981'; ctx.strokeStyle = '#6ee7b7'; ctx.lineWidth = 1.1;
        ctx.beginPath(); ctx.ellipse(0, 0, 11, 4.5, 0, 0, TAU); ctx.fill(); ctx.stroke(); ctx.restore();
      }
    } else {
      rim(ctx, '#6ee7b7', 2.4);
      ctx.save(); ctx.globalCompositeOperation = 'lighter';
      for (let i = 0; i < 8; i++) { const a = (i / 8) * TAU + t * 0.7, rr = R + 16 + Math.sin(t * 3 + i * 2) * 8; ctx.fillStyle = '#fde68a'; ctx.beginPath(); ctx.arc(Math.cos(a) * rr, Math.sin(a) * rr, 2.8, 0, TAU); ctx.fill(); }
      ctx.restore();
    }
  },
  PEAK_E10_MAGMA_TITAN(ctx, layer, t) {
    const p = 0.5 + 0.5 * Math.sin(t * 3.2);
    if (layer === 'back') {
      halo(ctx, `rgba(255,87,34,${0.36 + p * 0.18})`, 'rgba(69,26,3,0.25)');
      for (let i = 0; i < 8; i++) {
        ctx.save(); ctx.rotate((i / 8) * TAU);
        ctx.fillStyle = '#1c1917'; ctx.strokeStyle = `rgba(255,87,34,${0.7 + p * 0.3})`; ctx.lineWidth = 2.2;
        ctx.beginPath(); ctx.moveTo(-18, -(R + 2)); ctx.lineTo(-12, -(R + 24)); ctx.lineTo(12, -(R + 20)); ctx.lineTo(18, -(R + 2)); ctx.closePath(); ctx.fill(); ctx.stroke(); ctx.restore();
      }
    } else {
      rim(ctx, '#ff6d00', 2.8);
      ctx.save(); ctx.globalCompositeOperation = 'lighter';
      for (let i = 0; i < 10; i++) { const l = (t * 0.36 + i / 10) % 1; ctx.fillStyle = `rgba(255,193,7,${Math.sin(l * Math.PI)})`; ctx.beginPath(); ctx.arc(Math.sin(i * 6.1) * 84, 84 - l * 184, 2.5, 0, TAU); ctx.fill(); }
      ctx.restore();
    }
  },
  PEAK_E11_PLASMA_REACTOR(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(0,245,212,0.32)', 'rgba(6,95,70,0.18)');
      polyRing(ctx, R + 28, 6, t * 0.8, '#00f5d4', 2.8);
      polyRing(ctx, R + 18, 6, -t * 0.8, '#22c55e', 2.2);
    } else {
      rim(ctx, '#00f5d4', 2.4);
      for (let i = 0; i < 6; i++) { const a = (i / 6) * TAU + t * 0.8; ctx.fillStyle = '#ffffff'; ctx.beginPath(); ctx.arc(Math.cos(a) * (R + 28), Math.sin(a) * (R + 28), 3.5, 0, TAU); ctx.fill(); }
    }
  },
  PEAK_E12_STARLIGHT_HARP(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(253,224,71,0.30)', 'rgba(59,130,246,0.18)');
      for (const s of [-1, 1]) {
        ctx.save(); ctx.scale(s, 1);
        ctx.strokeStyle = '#facc15'; ctx.lineWidth = 5.5; ctx.lineCap = 'round';
        ctx.beginPath(); ctx.moveTo(32, 62); ctx.bezierCurveTo(106, 44, 118, -48, 72, -94); ctx.bezierCurveTo(54, -108, 44, -84, 58, -72); ctx.stroke();
        ctx.strokeStyle = 'rgba(147,197,253,0.6)'; ctx.lineWidth = 1.2;
        for (let st = 0; st < 3; st++) { ctx.beginPath(); ctx.moveTo(64 + st * 12, -64); ctx.lineTo(54 + st * 12, 44); ctx.stroke(); }
        ctx.restore();
      }
    } else {
      rim(ctx, '#fde047', 2.4);
      for (let i = 0; i < 6; i++) { const a = (i / 6) * TAU + t * 0.7; star4(ctx, Math.cos(a) * (R + 18), Math.sin(a) * (R + 18), 7, '#ffffff', true); }
    }
  },
  PEAK_E13_CRIMSON_ONI(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(220,38,38,0.34)', 'rgba(24,24,27,0.22)');
      for (const s of [-1, 1]) {
        ctx.save(); ctx.scale(s, 1);
        const g = ctx.createLinearGradient(24, -50, 62, -124); g.addColorStop(0, '#7f1d1d'); g.addColorStop(0.7, '#ef4444'); g.addColorStop(1, '#facc15');
        ctx.fillStyle = g; ctx.strokeStyle = '#facc15'; ctx.lineWidth = 1.4;
        ctx.beginPath(); ctx.moveTo(32, -46); ctx.bezierCurveTo(62, -66, 78, -96, 58, -124); ctx.bezierCurveTo(54, -96, 34, -72, 16, -54); ctx.closePath(); ctx.fill(); ctx.stroke(); ctx.restore();
      }
    } else {
      rim(ctx, '#ef4444', 2.6);
      ctx.strokeStyle = '#facc15'; ctx.lineWidth = 6.5; ctx.lineCap = 'round';
      ctx.beginPath(); ctx.arc(0, 0, R + 9, 0.7, 2.44); ctx.stroke();
      for (let i = 0; i < 8; i++) { const l = (t * 0.36 + i / 8) % 1; ctx.fillStyle = `rgba(255,171,0,${Math.sin(l * Math.PI)})`; ctx.beginPath(); ctx.arc(Math.sin(i * 5.7) * 86, 84 - l * 180, 2.4, 0, TAU); ctx.fill(); }
    }
  },
  PEAK_E14_JADE_LOTUS(ctx, layer, t) {
    if (layer === 'back') halo(ctx, 'rgba(45,212,191,0.32)', 'rgba(15,118,110,0.16)');
    else {
      rim(ctx, '#99f6e4', 2.4);
      const br = Math.sin(t * 2.4) * 0.07;
      for (let i = -3; i <= 3; i++) {
        const len = 36 - Math.abs(i) * 4;
        ctx.save(); ctx.translate(0, R + 4); ctx.rotate(i * 0.38 + br * (i < 0 ? -1 : 1));
        const g = ctx.createLinearGradient(0, -len, 0, 0); g.addColorStop(0, '#ffffff'); g.addColorStop(0.55, '#5eead4'); g.addColorStop(1, '#0f766e');
        ctx.fillStyle = g; ctx.strokeStyle = '#f0fdfa'; ctx.lineWidth = 1.1;
        ctx.beginPath(); ctx.moveTo(0, 0); ctx.bezierCurveTo(-14, -len * 0.45, -10, -len, 0, -len * 1.08); ctx.bezierCurveTo(10, -len, 14, -len * 0.45, 0, 0); ctx.closePath(); ctx.fill(); ctx.stroke(); ctx.restore();
      }
    }
  },
  PEAK_E15_ANGEL_DOVE(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(255,255,255,0.30)', 'rgba(186,230,253,0.16)');
      const fl = Math.sin(t * 2.4) * 0.12;
      for (const s of [-1, 1]) {
        ctx.save(); ctx.scale(s, 1); ctx.rotate(fl);
        for (let idx = 0; idx < 4; idx++) {
          const len = 96 - idx * 14;
          ctx.save(); ctx.translate(44, 0); ctx.rotate(-0.45 + idx * 0.31);
          const g = ctx.createLinearGradient(0, 0, len, 0); g.addColorStop(0, '#bae6fd'); g.addColorStop(0.55, '#ffffff'); g.addColorStop(1, '#fffbeb');
          ctx.fillStyle = g; ctx.beginPath(); ctx.moveTo(0, 0); ctx.bezierCurveTo(len * 0.4, -16, len * 0.8, -10, len, 0); ctx.bezierCurveTo(len * 0.7, 10, len * 0.35, 12, 0, 0); ctx.closePath(); ctx.fill(); ctx.restore();
        }
        ctx.restore();
      }
      ctx.strokeStyle = '#fffbeb'; ctx.lineWidth = 3.2; ctx.beginPath(); ctx.ellipse(0, -R - 21, 42, 9, 0, 0, TAU); ctx.stroke();
    } else { rim(ctx, '#ffffff', 2.4); star4(ctx, 0, -R - 21, 8, '#fef08a', true); }
  },
  PEAK_E16_VINYL_GOLD(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(250,204,21,0.28)', 'rgba(24,24,27,0.25)');
      const vx = 26;
      ctx.fillStyle = '#09090b'; ctx.beginPath(); ctx.arc(vx, 0, 84, 0, TAU); ctx.fill();
      ctx.strokeStyle = 'rgba(250,204,21,0.34)'; ctx.lineWidth = 1.2;
      for (let gr = 0; gr < 4; gr++) { ctx.beginPath(); ctx.arc(vx, 0, 58 + gr * 7, 0, TAU); ctx.stroke(); }
      ctx.strokeStyle = 'rgba(254,240,138,0.55)'; ctx.lineWidth = 4.5; ctx.lineCap = 'round';
      ctx.beginPath(); ctx.arc(vx, 0, 74, t * 1.6, t * 1.6 + 0.96); ctx.stroke();
    } else {
      rim(ctx, '#facc15', 2.6);
      ctx.strokeStyle = '#e2e8f0'; ctx.lineWidth = 3.2; ctx.lineCap = 'round';
      ctx.beginPath(); ctx.moveTo(88, -72); ctx.lineTo(58, 16); ctx.stroke();
      ctx.fillStyle = '#facc15'; ctx.beginPath(); ctx.arc(88, -72, 7, 0, TAU); ctx.fill();
    }
  },
  PEAK_E17_TAROT_ECLIPSE(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(168,85,247,0.30)', 'rgba(234,179,8,0.16)');
      polyRing(ctx, R + 38, 4, 0, '#eab308', 2.6);
      polyRing(ctx, R + 30, 4, Math.PI / 4, 'rgba(192,132,252,0.65)', 1.8);
    } else {
      rim(ctx, '#eab308', 2.4);
      const ey = R + 14;
      ctx.fillStyle = '#1e1b4b'; ctx.strokeStyle = '#fef08a'; ctx.lineWidth = 1.8;
      ctx.beginPath(); ctx.moveTo(-22, ey); ctx.quadraticCurveTo(0, ey - 14, 22, ey); ctx.quadraticCurveTo(0, ey + 14, -22, ey); ctx.closePath(); ctx.fill(); ctx.stroke();
      ctx.fillStyle = '#c084fc'; ctx.beginPath(); ctx.arc(0, ey, 5, 0, TAU); ctx.fill();
      ctx.fillStyle = '#ffffff'; ctx.beginPath(); ctx.arc(0, ey, 2, 0, TAU); ctx.fill();
    }
  },
  PEAK_E18_BUTTERFLY_PRISM(ctx, layer, t) {
    if (layer === 'back') halo(ctx, 'rgba(244,114,182,0.28)', 'rgba(56,189,248,0.18)');
    else {
      rim(ctx, '#f9a8d4', 2.4);
      const cs = [['#f472b6', '#c084fc'], ['#38bdf8', '#818cf8']];
      for (let i = 0; i < 4; i++) {
        const a = (i / 4) * TAU + t * 0.75, rr = R + 22 + Math.sin(t * 3 + i * 2) * 6, fl = 0.65 + (0.5 + 0.5 * Math.sin(t * 7 + i)) * 0.35;
        const [c0, c1] = cs[i % 2];
        ctx.save(); ctx.translate(Math.cos(a) * rr, Math.sin(a) * rr);
        for (const s of [-1, 1]) {
          ctx.save(); ctx.scale(s * fl, 1);
          ctx.fillStyle = c0; ctx.beginPath(); ctx.ellipse(8, -5, 8, 6, 0, 0, TAU); ctx.fill();
          ctx.fillStyle = c1; ctx.beginPath(); ctx.ellipse(6, 5, 6, 5, 0, 0, TAU); ctx.fill(); ctx.restore();
        }
        ctx.restore();
      }
    }
  },
  PEAK_E19_VOLT_STRIKER(ctx, layer, t) {
    if (layer === 'back') {
      halo(ctx, 'rgba(250,204,21,0.34)', 'rgba(56,189,248,0.18)');
      for (const s of [-1, 1]) {
        ctx.save(); ctx.scale(s, 1);
        const g = ctx.createLinearGradient(54, 0, 136, -40); g.addColorStop(0, '#f59e0b'); g.addColorStop(0.7, '#fef08a'); g.addColorStop(1, '#ffffff');
        ctx.fillStyle = g; ctx.beginPath(); ctx.moveTo(54, -22); ctx.lineTo(128, -58); ctx.lineTo(98, -10); ctx.lineTo(136, -4); ctx.lineTo(62, 42); ctx.lineTo(82, 6); ctx.closePath(); ctx.fill(); ctx.restore();
      }
    } else {
      rim(ctx, '#facc15', 2.6);
      for (let i = 0; i < 6; i++) { const a = (i / 6) * TAU + t * 1.9; star4(ctx, Math.cos(a) * (R + 16), Math.sin(a) * (R + 16), 6.5, '#ffffff', true); }
    }
  },
  PEAK_E20_FROST_CROWN(ctx, layer, t) {
    if (layer === 'back') { halo(ctx, 'rgba(125,211,252,0.34)', 'rgba(2,132,199,0.16)'); polyRing(ctx, R + 24, 6, t * 0.45, 'rgba(186,230,253,0.65)', 2); }
    else {
      rim(ctx, '#bae6fd', 2.6);
      const ty = -R - 4;
      for (let i = -2; i <= 2; i++) {
        const h = 32 - Math.abs(i) * 7, bx = i * 16;
        ctx.fillStyle = '#e0f2fe'; ctx.strokeStyle = '#38bdf8'; ctx.lineWidth = 1.2;
        ctx.beginPath(); ctx.moveTo(bx - 6, ty + 8); ctx.lineTo(bx, ty - h); ctx.lineTo(bx + 6, ty + 8); ctx.closePath(); ctx.fill(); ctx.stroke();
      }
      for (let i = 0; i < 6; i++) { const a = (i / 6) * TAU + t * 0.7; star4(ctx, Math.cos(a) * (R + 20), Math.sin(a) * (R + 20), 6.5, '#ffffff', true); }
    }
  },
};

// ---- 15 UNCOMMON FRAMES ----
const UNCOMMON_PAL = {
  PEAK_U01_MINT_ORBIT: ['#2ee6a6', '#6ee7b7'],
  PEAK_U02_ROSE_QUARTZ: ['#f9a8d4', '#fda4af'],
  PEAK_U03_COBALT_HUD: ['#38bdf8', '#818cf8'],
  PEAK_U04_AMBER_PULSE: ['#f59e0b', '#fde68a'],
  PEAK_U05_SILVER_CRESCENT: ['#e2e8f0', '#94a3b8'],
  PEAK_U06_MINI_EQUALIZER: ['#38f9ff', '#c084fc'],
  PEAK_U07_SAKURA_MIST: ['#ffb3c6', '#ffe5ec'],
  PEAK_U08_OBSIDIAN_GOLD: ['#fde047', '#18181b'],
  PEAK_U09_AURORA_THREAD: ['#2ee6a6', '#38bdf8'],
  PEAK_U10_CORAL_WAVE: ['#fb7185', '#fdba74'],
  PEAK_U11_CYBER_GRID: ['#14b8a6', '#5eead4'],
  PEAK_U12_LAVENDER_STAR: ['#c4b5fd', '#f5d0fe'],
  PEAK_U13_RUBY_SPARK: ['#e11d48', '#fda4af'],
  PEAK_U14_FOREST_DEW: ['#34d399', '#a7f3d0'],
  PEAK_U15_PLATINUM_WIRE: ['#f8fafc', '#94a3b8'],
};

function drawUncommon(id, ctx, layer, t) {
  const [c0, c1] = UNCOMMON_PAL[id] || ['#2ee6a6', '#ffffff'];
  if (layer === 'back') {
    const p = 0.5 + 0.5 * Math.sin(t * 2.4);
    halo(ctx, c0 + (p > 0.5 ? '40' : '30'), 'rgba(0,0,0,0)', 124);
    return;
  }
  rim(ctx, c0, 2.2);
  ctx.lineCap = 'round';
  if (id === 'PEAK_U01_MINT_ORBIT') {
    ctx.strokeStyle = c1; ctx.lineWidth = 2.6; ctx.beginPath(); ctx.arc(0, 0, R + 9, t, t + 1.9); ctx.stroke();
    ctx.strokeStyle = c0; ctx.beginPath(); ctx.arc(0, 0, R + 9, t + Math.PI, t + Math.PI + 1.9); ctx.stroke();
    ctx.fillStyle = '#fff'; ctx.beginPath(); ctx.arc(Math.cos(t) * (R + 9), Math.sin(t) * (R + 9), 4, 0, TAU); ctx.fill();
  } else if (id === 'PEAK_U02_ROSE_QUARTZ') {
    polyRing(ctx, R + 10, 8, Math.PI / 8, c1, 2);
    star4(ctx, 56, -52, 8, '#fff', true); star4(ctx, -56, 52, 6, c0, true);
  } else if (id === 'PEAK_U03_COBALT_HUD') {
    ctx.strokeStyle = c0; ctx.lineWidth = 3.2; ctx.lineCap = 'butt';
    for (let k = 0; k < 4; k++) { const a = t * 0.9 + k * Math.PI / 2; ctx.beginPath(); ctx.arc(0, 0, R + 10, a, a + 0.56); ctx.stroke(); }
  } else if (id === 'PEAK_U04_AMBER_PULSE') {
    ctx.strokeStyle = c1; ctx.lineWidth = 2 + Math.sin(t * 2.8) * 1.2; ctx.beginPath(); ctx.arc(0, 0, R + 10, 0, TAU); ctx.stroke();
  } else if (id === 'PEAK_U05_SILVER_CRESCENT') {
    ctx.strokeStyle = '#fff'; ctx.lineWidth = 3.2; ctx.beginPath(); ctx.arc(52, -52, 12, 2.2, 6.0); ctx.stroke();
    star4(ctx, 44, -60, 5.5, c0, true);
  } else if (id === 'PEAK_U06_MINI_EQUALIZER') {
    ctx.lineWidth = 2.4;
    for (let i = 0; i < 16; i++) {
      const a = (i / 16) * TAU, h = 5 + (0.5 + 0.5 * Math.sin(t * 6.5 + i * 0.9)) * 10;
      ctx.strokeStyle = i % 2 === 0 ? c0 : c1;
      ctx.beginPath(); ctx.moveTo(Math.cos(a) * (R + 5), Math.sin(a) * (R + 5)); ctx.lineTo(Math.cos(a) * (R + 5 + h), Math.sin(a) * (R + 5 + h)); ctx.stroke();
    }
  } else if (id === 'PEAK_U07_SAKURA_MIST') {
    for (let i = 0; i < 4; i++) {
      const a = (i / 4) * TAU + t * 0.7;
      ctx.save(); ctx.translate(Math.cos(a) * (R + 12), Math.sin(a) * (R + 12)); ctx.rotate(t + i);
      ctx.fillStyle = c0; ctx.beginPath(); ctx.ellipse(0, 0, 6, 3.2, 0, 0, TAU); ctx.fill(); ctx.restore();
    }
  } else if (id === 'PEAK_U08_OBSIDIAN_GOLD') {
    ctx.strokeStyle = '#18181b'; ctx.lineWidth = 7; ctx.beginPath(); ctx.arc(0, 0, R + 6, 0, TAU); ctx.stroke();
    ctx.strokeStyle = c0; ctx.lineWidth = 1.6; ctx.beginPath(); ctx.arc(0, 0, R + 10, 0, TAU); ctx.stroke();
    ctx.strokeStyle = '#fff'; ctx.lineWidth = 2.4; ctx.beginPath(); ctx.arc(0, 0, R + 10, t * 1.2, t * 1.2 + 0.62); ctx.stroke();
  } else if (id === 'PEAK_U09_AURORA_THREAD') {
    ring3DHalf(ctx, 96, 24, -0.31, false, c0, '#ffffff', 2.6, t, 8, 0.9);
  } else if (id === 'PEAK_U10_CORAL_WAVE') {
    ctx.strokeStyle = c0; ctx.lineWidth = 3; ctx.beginPath(); ctx.arc(0, 0, R + 8, t, t + 2.2); ctx.stroke();
    ctx.strokeStyle = c1; ctx.lineWidth = 2.2; ctx.beginPath(); ctx.arc(0, 0, R + 14, -t, -t + 2.2); ctx.stroke();
  } else if (id === 'PEAK_U11_CYBER_GRID') {
    polyRing(ctx, R + 13, 8, 0, c0, 2.2);
    for (let i = 0; i < 4; i++) { const a = i * Math.PI / 2; ctx.fillStyle = c1; ctx.globalAlpha = 0.45 + 0.55 * Math.sin(t * 5 + i); ctx.beginPath(); ctx.arc(Math.cos(a) * (R + 13), Math.sin(a) * (R + 13), 3.5, 0, TAU); ctx.fill(); }
    ctx.globalAlpha = 1;
  } else if (id === 'PEAK_U12_LAVENDER_STAR') {
    for (let i = 0; i < 4; i++) { const a = (i / 4 + 0.125) * TAU; star4(ctx, Math.cos(a) * (R + 12), Math.sin(a) * (R + 12), 8 * (0.65 + 0.45 * Math.sin(t * 3 + i * 1.5)), '#fff', true); }
  } else if (id === 'PEAK_U13_RUBY_SPARK') {
    const a = t * 1.3;
    ctx.strokeStyle = c0; ctx.lineWidth = 3.5; ctx.beginPath(); ctx.arc(0, 0, R + 8, a - 0.85, a); ctx.stroke();
    ctx.fillStyle = '#fff'; ctx.beginPath(); ctx.arc(Math.cos(a) * (R + 8), Math.sin(a) * (R + 8), 4.2, 0, TAU); ctx.fill();
  } else if (id === 'PEAK_U14_FOREST_DEW') {
    ctx.strokeStyle = c0; ctx.lineWidth = 3.2; ctx.beginPath(); ctx.arc(0, 0, R + 8, 0.6, 2.52); ctx.stroke();
    for (const s of [-1, 1]) { ctx.save(); ctx.translate(s * 46, 56); ctx.rotate(s * -0.52); ctx.fillStyle = c1; ctx.beginPath(); ctx.ellipse(0, 0, 9, 4, 0, 0, TAU); ctx.fill(); ctx.restore(); }
    ctx.fillStyle = '#fff'; ctx.beginPath(); ctx.arc(0, R + 8, 3.5, 0, TAU); ctx.fill();
  } else if (id === 'PEAK_U15_PLATINUM_WIRE') {
    ctx.strokeStyle = c1; ctx.lineWidth = 1.6; ctx.beginPath(); ctx.arc(0, 0, R + 9, 0, TAU); ctx.stroke();
    ctx.strokeStyle = '#fff'; ctx.lineWidth = 2.6; ctx.beginPath(); ctx.arc(0, 0, R + 9, t * 1.1, t * 1.1 + 0.76); ctx.stroke();
  }
}

export const PACK50_DRAWERS = {
  PEAK_PHOENIX_ECLIPSE: drawPhoenixEclipse,
  PEAK_CYBER_KITSUNE: drawCyberKitsune,
  PEAK_FROST_VALKYRIE: drawFrostValkyrie,
  PEAK_ABYSS_LEVIATHAN: drawAbyssLeviathan,
  PEAK_SAKUGA_SHOGUN: drawSakugaShogun,
  ...EPIC_DRAWERS,
  ...Object.fromEntries(Object.keys(UNCOMMON_PAL).map((id) => [id, (ctx, layer, t) => drawUncommon(id, ctx, layer, t)])),
};
