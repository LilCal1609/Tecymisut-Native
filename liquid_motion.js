// Real Monochrome Liquid Glass Water-Drop Engine (WebGL SDF Metaball + 3D Meniscus Optics)
// Inspired by real surface-tension water droplets: smooth-minimum liquid bridge, droplet pinch-off & merge,
// crystal-clear transparent core, 3D Fresnel water rim, specular arc & internal caustic bounce.
// Zero external dependencies; stops rAF completely when settled (0% idle CPU/GPU).

export function computeLiquidDropDeform(velocityPxPerSec, axis = 'x', lowSpec = false) {
  if (lowSpec || !Number.isFinite(velocityPxPerSec)) {
    return { scaleX: 1, scaleY: 1, trailAlpha: 0, trailScale: 0, sheenShift: 0 };
  }
  const speed = Math.abs(velocityPxPerSec);
  if (speed < 18) {
    return { scaleX: 1, scaleY: 1, trailAlpha: 0, trailScale: 0, sheenShift: 0 };
  }
  const norm = Math.min(1, speed / 1500);
  const stretch = 1 + 0.24 * norm;
  const squash = Math.max(0.84, Math.min(1, 1 / Math.sqrt(stretch)));
  const dir = velocityPxPerSec >= 0 ? 1 : -1;
  const trailAlpha = Math.max(0, Math.min(1, (norm - 0.10) / 0.90)) * 0.68;
  const trailScale = trailAlpha > 0 ? 0.44 + 0.30 * norm : 0;
  return axis === 'y'
    ? { scaleX: squash, scaleY: stretch, trailAlpha, trailScale, sheenShift: dir * norm }
    : { scaleX: stretch, scaleY: squash, trailAlpha, trailScale, sheenShift: dir * norm };
}

export function computeSpringStep(pos, vel, target, dtSec, stiffness = 420, damping = 27) {
  const dt = Math.max(0.001, Math.min(0.033, Number.isFinite(dtSec) ? dtSec : 0.016));
  const acc = (target - pos) * stiffness - vel * damping;
  const nextVel = vel + acc * dt;
  const nextPos = pos + nextVel * dt;
  return { pos: nextPos, vel: nextVel };
}

export function shouldEnableLiquidMotion({ lowSpec = false, reducedMotion = false } = {}) {
  return !lowSpec && !reducedMotion;
}

// Khi bấm nhảy xa (>= 2 trang, vd 1 -> 3), ẩn tạm các trang ở giữa để 2 trang đích nằm sát nhau trượt đúng 1 bề rộng màn hình
export function computeAdjacentSkipPlan(curIdx, nextIdx, lowSpec = false) {
  if (lowSpec || !Number.isFinite(curIdx) || !Number.isFinite(nextIdx) || Math.abs(nextIdx - curIdx) <= 1) {
    return { skip: false, hiddenIndices: [], startVisualIdx: curIdx, endVisualIdx: nextIdx };
  }
  const lo = Math.min(curIdx, nextIdx);
  const hi = Math.max(curIdx, nextIdx);
  const hiddenIndices = [];
  for (let i = lo + 1; i < hi; i++) hiddenIndices.push(i);
  const forward = nextIdx > curIdx;
  return {
    skip: true,
    hiddenIndices,
    startVisualIdx: forward ? lo : lo + 1,
    endVisualIdx: forward ? lo + 1 : lo,
  };
}

// Pure SDF smooth-minimum helper exported for Shift-Left parity testing
export function sminCubic(a, b, k) {
  if (k <= 0.0001) return Math.min(a, b);
  const h = Math.max(k - Math.abs(a - b), 0) / k;
  return Math.min(a, b) - h * h * h * k * (1 / 6);
}

const VERT_SRC = `
attribute vec2 aPos;
void main() {
  gl_Position = vec4(aPos, 0.0, 1.0);
}
`;

// Real SDF Metaball Water-Drop Fragment Shader (100% pure monochrome crystal water, zero pow(<=0))
export const WATER_DROP_FRAG_SRC = `
precision highp float;
uniform vec2 uRes;
uniform vec4 uMain;    // cx, cy, halfW, halfH
uniform float uRadius; // corner radius px
uniform vec3 uDrop1;   // cx, cy, rad
uniform vec3 uDrop2;   // cx, cy, rad
uniform float uMergeK; // smooth-min bridge radius px
uniform float uWobble; // organic landing ripple amplitude px
uniform float uPhase;  // ripple phase rad
uniform float uSolid;  // 0.0 = crystal transparent water drop, 1.0 = luminous monochrome segment drop
uniform float uStrength; // 0.65 (mono) .. 1.0 (crystal liquid26)

float sdRoundBox(vec2 p, vec2 b, float r) {
  float rr = min(r, min(b.x, b.y));
  vec2 q = abs(p) - (b - vec2(rr));
  return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - rr;
}

float smin(float a, float b, float k) {
  float kk = max(k, 0.001);
  float h = max(kk - abs(a - b), 0.0) / kk;
  return min(a, b) - h * h * h * kk * (1.0 / 6.0);
}

float mapWater(vec2 p) {
  vec2 rel = p - uMain.xy;
  float ang = atan(rel.y, rel.x);
  float rip = (sin(ang * 2.0 + uPhase) * 0.58 + cos(ang * 3.0 - uPhase * 1.25) * 0.42) * uWobble;
  float dMain = sdRoundBox(rel, max(uMain.zw, vec2(2.0)), uRadius) + rip;
  float d = dMain;
  if (uDrop1.z > 0.6) {
    float d1 = length(p - uDrop1.xy) - uDrop1.z;
    d = smin(d, d1, uMergeK);
  }
  if (uDrop2.z > 0.6) {
    float d2 = length(p - uDrop2.xy) - uDrop2.z;
    d = smin(d, d2, uMergeK * 0.82);
  }
  return d;
}

void main() {
  // Flip Y so (0, 0) is top-left matching DOM pixel coordinates
  vec2 p = vec2(gl_FragCoord.x, uRes.y - gl_FragCoord.y);
  float d = mapWater(p);

  // Soft outer contact shadow directly beneath the water rim
  if (d > 8.0) {
    gl_FragColor = vec4(0.0);
    return;
  }

  float eps = 1.25;
  float gx = mapWater(p + vec2(eps, 0.0)) - mapWater(p - vec2(eps, 0.0));
  float gy = mapWater(p + vec2(0.0, eps)) - mapWater(p - vec2(0.0, eps));
  vec2 grad = normalize(vec2(gx, gy) + vec2(1e-5, 0.0));

  float aa = smoothstep(0.9, -0.75, d);
  float outerShadow = (1.0 - aa) * exp(-max(d, 0.0) * 0.42) * (0.42 * uStrength);

  if (aa <= 0.001) {
    gl_FragColor = vec4(0.0, 0.0, 0.0, outerShadow);
    return;
  }

  float depth = max(0.0, -d);
  float rimW = mix(10.5, 6.5, uSolid);
  float t = clamp(depth / rimW, 0.0, 1.0);
  float invT = 1.0 - t;
  float slope = invT * invT;

  // 3D curved meniscus normal
  vec3 N = normalize(vec3(grad * slope * 1.55, 0.56 + 0.44 * t));
  float fresnel = (1.0 - N.z) * (1.0 - N.z);

  // Key specular light from top-left + opposite internal caustic bounce at bottom-right
  vec3 Ltop = normalize(vec3(-0.24, -0.90, 0.36));
  vec3 Lbot = normalize(vec3(0.22, 0.92, 0.32));
  float ndlTop = max(dot(N, Ltop), 0.0);
  float s2 = ndlTop * ndlTop;
  float s4 = s2 * s2;
  float s16 = s4 * s4 * s4 * s4;
  float topArc = (s4 * 0.30 + s16 * 0.78) * invT;

  float ndlBot = max(dot(N, Lbot), 0.0);
  float b2 = ndlBot * ndlBot;
  float b8 = b2 * b2 * b2 * b2;
  float botCaustic = (b2 * 0.16 + b8 * 0.48) * smoothstep(0.0, 0.85, invT);

  // Crisp bright outer water edge + subtle inner dark total-internal-reflection groove (makes it read as real water!)
  float outerRing = smoothstep(2.6, 0.0, depth);
  float darkGroove = smoothstep(0.8, 3.2, depth) * (1.0 - smoothstep(3.2, 8.2, depth)) * (1.0 - uSolid);

  if (uSolid > 0.5) {
    // Luminous monochrome solid droplet for .lib-tabs & .seg-bar (dark text on bright pill)
    float shade = clamp(0.90 + topArc * 0.12 + outerRing * 0.08 - b2 * 0.05, 0.84, 1.0);
    vec3 col = vec3(shade);
    gl_FragColor = vec4(col * aa, aa * 0.96 + outerShadow * (1.0 - aa));
    return;
  }

  // Crystal-clear transparent water center + sharp curved white Fresnel rim & specular meniscus
  float whiteEnergy = (0.025 + fresnel * 0.42 + topArc * 0.72 + botCaustic * 0.38 + outerRing * 0.42) * uStrength;
  float darkAlpha = darkGroove * 0.30 * uStrength;
  float dropAlpha = clamp(whiteEnergy + darkAlpha, 0.0, 0.88);
  vec3 col = vec3(0.98, 0.985, 1.0) * clamp(whiteEnergy / max(dropAlpha, 0.001), 0.0, 1.0);

  // Premultiplied composite over outer contact shadow
  float finalAlpha = dropAlpha * aa + outerShadow * (1.0 - aa);
  vec3 premul = col * (dropAlpha * aa);
  gl_FragColor = vec4(premul, finalAlpha);
}
`;

const prevStates = new Map();
const activeRafs = new Map();
const boundNavs = new WeakSet();
const navDropHandles = new WeakMap();
const glCache = new WeakMap();

function cancelContainerAnim(key) {
  const raf = activeRafs.get(key);
  if (raf) {
    cancelAnimationFrame(raf);
    activeRafs.delete(key);
  }
}

export function clearLiquidNavState() {
  for (const key of activeRafs.keys()) cancelContainerAnim(key);
  prevStates.clear();
  if (typeof document !== 'undefined') {
    document.querySelectorAll('.lg-water-canvas').forEach((el) => el.remove());
    document.querySelectorAll('.lg-has-drop').forEach((el) => el.classList.remove('lg-has-drop'));
  }
}

function measureLocalRect(container, item) {
  if (!container || !item) return null;
  const w = item.offsetWidth;
  const h = item.offsetHeight;
  if (w <= 0 || h <= 0) return null;
  let x = 0;
  let y = 0;
  let el = item;
  while (el && el !== container) {
    x += el.offsetLeft;
    y += el.offsetTop;
    el = el.offsetParent;
  }
  if (el !== container) {
    const cr = container.getBoundingClientRect();
    const ir = item.getBoundingClientRect();
    x = ir.left - cr.left + container.scrollLeft;
    y = ir.top - cr.top + container.scrollTop;
  }
  return { x, y, w, h };
}

function initWebGLRenderer(canvas) {
  const existing = glCache.get(canvas);
  if (existing) return existing;
  try {
    const gl = canvas.getContext('webgl', {
      alpha: true,
      antialias: false,
      depth: false,
      stencil: false,
      premultipliedAlpha: true,
      preserveDrawingBuffer: true,
    });
    if (!gl) return null;

    const compile = (type, src) => {
      const sh = gl.createShader(type);
      gl.shaderSource(sh, src);
      gl.compileShader(sh);
      if (!gl.getShaderParameter(sh, gl.COMPILE_STATUS)) {
        gl.deleteShader(sh);
        return null;
      }
      return sh;
    };
    const vs = compile(gl.VERTEX_SHADER, VERT_SRC);
    const fs = compile(gl.FRAGMENT_SHADER, WATER_DROP_FRAG_SRC);
    if (!vs || !fs) return null;

    const prog = gl.createProgram();
    gl.attachShader(prog, vs);
    gl.attachShader(prog, fs);
    gl.linkProgram(prog);
    if (!gl.getProgramParameter(prog, gl.LINK_STATUS)) return null;

    const buf = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, buf);
    gl.bufferData(gl.ARRAY_BUFFER, new Float32Array([-1, -1, 1, -1, -1, 1, 1, 1]), gl.STATIC_DRAW);
    const aPos = gl.getAttribLocation(prog, 'aPos');
    gl.enableVertexAttribArray(aPos);
    gl.vertexAttribPointer(aPos, 2, gl.FLOAT, false, 0, 0);

    const uniforms = {
      uRes: gl.getUniformLocation(prog, 'uRes'),
      uMain: gl.getUniformLocation(prog, 'uMain'),
      uRadius: gl.getUniformLocation(prog, 'uRadius'),
      uDrop1: gl.getUniformLocation(prog, 'uDrop1'),
      uDrop2: gl.getUniformLocation(prog, 'uDrop2'),
      uMergeK: gl.getUniformLocation(prog, 'uMergeK'),
      uWobble: gl.getUniformLocation(prog, 'uWobble'),
      uPhase: gl.getUniformLocation(prog, 'uPhase'),
      uSolid: gl.getUniformLocation(prog, 'uSolid'),
      uStrength: gl.getUniformLocation(prog, 'uStrength'),
    };
    const ctx = { gl, prog, uniforms };
    glCache.set(canvas, ctx);
    return ctx;
  } catch {
    return null;
  }
}

function drawWaterFrame(canvas, cssW, cssH, state, opts) {
  const dpr = Math.min(window.devicePixelRatio || 1, 2);
  const pxW = Math.max(1, Math.round(cssW * dpr));
  const pxH = Math.max(1, Math.round(cssH * dpr));
  if (canvas.width !== pxW || canvas.height !== pxH) {
    canvas.width = pxW;
    canvas.height = pxH;
  }

  const renderer = initWebGLRenderer(canvas);
  if (renderer) {
    const { gl, prog, uniforms } = renderer;
    gl.viewport(0, 0, pxW, pxH);
    gl.clearColor(0, 0, 0, 0);
    gl.clear(gl.COLOR_BUFFER_BIT);
    gl.useProgram(prog);
    gl.uniform2f(uniforms.uRes, pxW, pxH);
    gl.uniform4f(
      uniforms.uMain,
      state.cx * dpr,
      state.cy * dpr,
      Math.max(4, state.hw) * dpr,
      Math.max(4, state.hh) * dpr,
    );
    gl.uniform1f(uniforms.uRadius, opts.radius * dpr);
    gl.uniform3f(uniforms.uDrop1, state.d1x * dpr, state.d1y * dpr, Math.max(0, state.d1r) * dpr);
    gl.uniform3f(uniforms.uDrop2, state.d2x * dpr, state.d2y * dpr, Math.max(0, state.d2r) * dpr);
    gl.uniform1f(uniforms.uMergeK, opts.mergeK * dpr);
    gl.uniform1f(uniforms.uWobble, state.wobble * dpr);
    gl.uniform1f(uniforms.uPhase, state.phase);
    gl.uniform1f(uniforms.uSolid, opts.solid ? 1.0 : 0.0);
    gl.uniform1f(uniforms.uStrength, opts.strength);
    gl.drawArrays(gl.TRIANGLE_STRIP, 0, 4);
    return;
  }

  // Fallback Canvas2D (if WebGL is disabled in browser)
  const ctx2d = canvas.getContext('2d');
  if (!ctx2d) return;
  ctx2d.save();
  ctx2d.scale(dpr, dpr);
  ctx2d.clearRect(0, 0, cssW, cssH);
  const drawPill = (cx, cy, hw, hh, rad) => {
    const x = cx - hw; const y = cy - hh; const w = hw * 2; const h = hh * 2;
    const r = Math.min(rad, hw, hh);
    ctx2d.beginPath();
    ctx2d.roundRect(x, y, w, h, r);
  };
  if (state.d1r > 1) {
    ctx2d.beginPath();
    ctx2d.arc(state.d1x, state.d1y, state.d1r, 0, Math.PI * 2);
    ctx2d.fillStyle = opts.solid ? 'rgba(245,245,247,0.75)' : 'rgba(255,255,255,0.12)';
    ctx2d.strokeStyle = 'rgba(255,255,255,0.45)';
    ctx2d.lineWidth = 1;
    ctx2d.fill();
    ctx2d.stroke();
  }
  drawPill(state.cx, state.cy, state.hw, state.hh, opts.radius);
  ctx2d.fillStyle = opts.solid ? '#f5f5f7' : 'rgba(255,255,255,0.06)';
  ctx2d.fill();
  ctx2d.strokeStyle = opts.solid ? '#ffffff' : 'rgba(255,255,255,0.48)';
  ctx2d.lineWidth = 1.2;
  ctx2d.stroke();
  ctx2d.restore();
}

function getContainerCanvasSize(container) {
  const w = Math.max(container.scrollWidth, container.clientWidth);
  const h = Math.max(container.scrollHeight, container.clientHeight);
  return { w, h };
}

function mountWaterCanvas(key, container, activeSelector, axis, opts, animate = true) {
  cancelContainerAnim(key);
  if (!container) return null;
  container.querySelectorAll(':scope > .lg-water-canvas').forEach((el) => el.remove());

  const activeEl = container.querySelector(activeSelector);
  const standbyEl = !activeEl && opts.keepStandbyCanvas ? container.querySelector('.nav-item[data-tab]') : null;
  const target = measureLocalRect(container, activeEl || standbyEl);
  if (!target) {
    container.classList.remove('lg-has-drop');
    return null;
  }

  const { w: cssW, h: cssH } = getContainerCanvasSize(container);
  if (cssW <= 0 || cssH <= 0) return null;

  container.classList.add('lg-has-drop');
  const canvas = document.createElement('canvas');
  canvas.className = 'lg-water-canvas';
  canvas.setAttribute('aria-hidden', 'true');
  canvas.style.width = `${cssW}px`;
  canvas.style.height = `${cssH}px`;
  if (!activeEl) {
    canvas.style.opacity = '0';
    container.insertBefore(canvas, container.firstChild);
    return { canvas, cssW, cssH, target, opts, standby: true };
  }
  container.insertBefore(canvas, container.firstChild);

  const tcx = target.x + target.w * 0.5;
  const tcy = target.y + target.h * 0.5;
  const thw = target.w * 0.5;
  const thh = target.h * 0.5;

  const prev = prevStates.get(key);
  const nextSaved = { cx: tcx, cy: tcy, hw: thw, hh: thh };
  prevStates.set(key, nextSaved);

  const dist = prev ? Math.hypot(prev.cx - tcx, prev.cy - tcy) : 0;
  const moved = animate && prev && (dist > 2 || Math.abs(prev.hw - thw) > 2);

  if (!moved) {
    drawWaterFrame(canvas, cssW, cssH, {
      cx: tcx, cy: tcy, hw: thw, hh: thh,
      d1x: tcx, d1y: tcy, d1r: 0,
      d2x: tcx, d2y: tcy, d2r: 0,
      wobble: 0, phase: 0,
    }, opts);
    return { canvas, cssW, cssH, target, opts };
  }

  // Per-tab monochrome icon micro-motion matching liquid.mp4
  const ico = activeEl.querySelector('svg.ico');
  if (ico) {
    const tabKey = activeEl.dataset?.tab || '';
    const fxClass = tabKey === 'search' ? 'lg-ico-scan' : (tabKey === 'library' ? 'lg-ico-bounce' : 'lg-ico-pop');
    ico.classList.remove('lg-ico-pop', 'lg-ico-scan', 'lg-ico-bounce');
    void ico.offsetWidth;
    ico.classList.add(fxClass);
  }

  // Coupled 3-body liquid physics: main capsule + trailing drop 1 + micro-droplet 2 + landing ripple
  let cx = prev.cx; let vx = 0;
  let cy = prev.cy; let vy = 0;
  let hw = prev.hw; let vhw = 0;
  let hh = prev.hh; let vhh = 0;

  let d1x = prev.cx; let d1vx = 0;
  let d1y = prev.cy; let d1vy = 0;
  let d2x = prev.cx; let d2vx = 0;
  let d2y = prev.cy; let d2vy = 0;

  // Give trailing drops slight initial impulse lag so they visibly stretch & pinch off on long jumps
  let wobble = Math.min(3.4, 0.8 + dist * 0.014);
  let phase = 0;
  let lastT = performance.now();

  const baseDrop1R = Math.min(16.5, Math.min(thw, thh) * 0.74);
  const baseDrop2R = Math.min(11.0, Math.min(thw, thh) * 0.50);

  const step = (now) => {
    if (!canvas.isConnected) {
      activeRafs.delete(key);
      return;
    }
    const dt = Math.max(0.001, Math.min(0.033, (now - lastT) / 1000));
    lastT = now;

    // Main water capsule (fast elastic spring)
    const sx = computeSpringStep(cx, vx, tcx, dt, 340, 22);
    const sy = computeSpringStep(cy, vy, tcy, dt, 340, 22);
    const shw = computeSpringStep(hw, vhw, thw, dt, 380, 26);
    const shh = computeSpringStep(hh, vhh, thh, dt, 380, 26);
    cx = sx.pos; vx = sx.vel;
    cy = sy.pos; vy = sy.vel;
    hw = shw.pos; vhw = shw.vel;
    hh = shh.pos; vhh = shh.vel;

    // Trailing water droplet 1 (medium viscous lag -> stretches liquid neck & pinches off!)
    const s1x = computeSpringStep(d1x, d1vx, cx, dt, 135, 16);
    const s1y = computeSpringStep(d1y, d1vy, cy, dt, 135, 16);
    d1x = s1x.pos; d1vx = s1x.vel;
    d1y = s1y.pos; d1vy = s1y.vel;

    // Micro water droplet 2 (slower surface-tension satellite drop on longer jumps!)
    const s2x = computeSpringStep(d2x, d2vx, d1x, dt, 95, 14);
    const s2y = computeSpringStep(d2y, d2vy, d1y, dt, 95, 14);
    d2x = s2x.pos; d2vx = s2x.vel;
    d2y = s2y.pos; d2vy = s2y.vel;

    const velAxis = axis === 'y' ? vy : vx;
    const deform = computeLiquidDropDeform(velAxis, axis, false);

    // Droplet radii bloom even on 1-tab hops and pinch off cleanly into round droplets on longer jumps
    const sep1 = Math.hypot(cx - d1x, cy - d1y);
    const sep2 = Math.hypot(cx - d2x, cy - d2y);
    const d1r = Math.min(baseDrop1R, sep1 * 0.34) * (sep1 > 4 ? 1 : sep1 / 4);
    const d2r = dist > 52 ? Math.min(baseDrop2R, Math.max(0, sep2 - 8) * 0.24) : 0;

    // Organic landing ripple oscillation
    phase += dt * 19.0;
    wobble *= Math.exp(-dt * 6.5);

    const frameState = {
      cx, cy,
      hw: hw * deform.scaleX,
      hh: hh * deform.scaleY,
      d1x, d1y, d1r,
      d2x, d2y, d2r,
      wobble,
      phase,
    };
    drawWaterFrame(canvas, cssW, cssH, frameState, opts);
    prevStates.set(key, { cx, cy, hw, hh });

    const settled =
      Math.abs(tcx - cx) < 0.25 && Math.abs(vx) < 0.6 &&
      Math.abs(tcy - cy) < 0.25 && Math.abs(vy) < 0.6 &&
      Math.abs(thw - hw) < 0.25 && Math.abs(thh - hh) < 0.25 &&
      sep1 < 0.8 && sep2 < 1.2 && wobble < 0.05;

    if (settled) {
      drawWaterFrame(canvas, cssW, cssH, {
        cx: tcx, cy: tcy, hw: thw, hh: thh,
        d1x: tcx, d1y: tcy, d1r: 0,
        d2x: tcx, d2y: tcy, d2r: 0,
        wobble: 0, phase: 0,
      }, opts);
      prevStates.set(key, nextSaved);
      activeRafs.delete(key);
      return;
    }
    activeRafs.set(key, requestAnimationFrame(step));
  };

  activeRafs.set(key, requestAnimationFrame(step));
  return { canvas, cssW, cssH, target, opts };
}

export function computeContinuousNavSlot(relX, navWidth, count) {
  if (!Number.isFinite(relX) || !Number.isFinite(navWidth) || navWidth <= 0 || !Number.isFinite(count) || count <= 1) {
    return 0;
  }
  const raw = (relX / navWidth) * count - 0.5;
  return Math.max(0, Math.min(count - 1, raw));
}

export function computeDockRowContinuousSlot(xPx, rowWidthPx, homeEndPx, pillStartPx, pillEndPx, profileStartPx, profileOpenFrac) {
  if (!Number.isFinite(xPx) || !Number.isFinite(rowWidthPx) || rowWidthPx <= 1) return 0;
  const homeCenter = Math.max(1, homeEndPx * 0.5);
  const pillW = Math.max(3, pillEndPx - pillStartPx);
  const searchCenter = pillStartPx + pillW / 6;
  const libraryCenter = pillStartPx + pillW * (5 / 6);
  const orbSpan = Math.max(32, homeEndPx);
  const openFrac = Math.max(0, Math.min(1, profileOpenFrac || 0));
  const closedProfileCenter = pillEndPx;
  const openProfileCenter = profileStartPx + Math.max(orbSpan, rowWidthPx - profileStartPx) * 0.5;
  const profileCenter = Math.max(libraryCenter + 4, closedProfileCenter + (openProfileCenter - closedProfileCenter) * openFrac);
  if (xPx <= homeCenter) return 0;
  if (xPx < searchCenter) return Math.max(0, Math.min(1, (xPx - homeCenter) / Math.max(1, searchCenter - homeCenter)));
  if (xPx <= libraryCenter) return 1 + ((xPx - searchCenter) / Math.max(1, libraryCenter - searchCenter)) * 2;
  return Math.max(3, Math.min(4, 3 + (xPx - libraryCenter) / Math.max(1, profileCenter - libraryCenter)));
}

export function computePillDropVisibility(continuousPos) {
  if (!Number.isFinite(continuousPos)) return 0;
  if (continuousPos <= 1) return Math.max(0, Math.min(1, (continuousPos - 0.12) / 0.72));
  if (continuousPos >= 3) return Math.max(0, Math.min(1, (3.88 - continuousPos) / 0.72));
  return 1;
}

export function computePagerPaneVisuals(paneIndex, activeSlot, lowSpec = false) {
  if (lowSpec || !Number.isFinite(paneIndex) || !Number.isFinite(activeSlot)) {
    return { scale: 1, opacity: 1 };
  }
  const d = Math.min(1, Math.abs(paneIndex - activeSlot));
  if (d < 0.002) return { scale: 1, opacity: 1 };
  return {
    scale: Number((1 - 0.036 * d).toFixed(4)),
    opacity: Number(Math.max(0.42, 1 - 0.56 * d * d).toFixed(4)),
  };
}

function bindBottomNavScrub(nav, handle, onSelectTab, onScrubProgress) {
  if (!nav || !handle || typeof onSelectTab !== 'function') return;
  const host = nav.closest('.bottom-nav-row') || nav;
  navDropHandles.set(host, { nav, handle, onSelectTab, onScrubProgress });
  if (boundNavs.has(host)) return;
  boundNavs.add(host);

  let activePointerId = null;
  let dragging = false;
  let suppressNextClick = false;
  let startX = 0;
  let lastX = 0;
  let lastT = 0;
  let trailX = 0;
  let phase = 0;
  let activeKey = '';
  let lastContinuous = 0;
  let dragStartOpenFrac = 0;

  host.addEventListener('pointerdown', (e) => {
    if (e.button !== 0 && e.pointerType === 'mouse') return;
    if (e.target.closest?.('#nav-pop-btn')) return;
    activePointerId = e.pointerId;
    startX = e.clientX;
    lastX = e.clientX;
    lastT = performance.now();
    dragging = false;
    const state = navDropHandles.get(host);
    const t = state?.handle?.target;
    trailX = t ? t.x + t.w * 0.5 : 0;
    dragStartOpenFrac = host.classList.contains('is-popped') ? 1 : 0;
    activeKey = host.querySelector('.active[data-tab]')?.dataset?.tab || '';
  }, { passive: true });

  host.addEventListener('pointermove', (e) => {
    if (activePointerId === null || e.pointerId !== activePointerId) return;
    const state = navDropHandles.get(host);
    const pillNav = state?.nav || nav;
    if (!state?.handle?.canvas?.isConnected) return;
    const items = [...pillNav.querySelectorAll('.nav-item[data-tab]')];
    if (items.length < 2) return;

    const dx = e.clientX - startX;
    if (!dragging) {
      if (Math.abs(dx) < 10) return;
      dragging = true;
      suppressNextClick = true;
      try { host.setPointerCapture(e.pointerId); } catch {}
    }
    cancelContainerAnim('bottom-nav');

    const { canvas, cssW, cssH, target, opts } = state.handle;
    const navRect = pillNav.getBoundingClientRect();
    const isDetachedPill = items.length === 3 && items[0]?.dataset?.tab === 'search';
    let pagerSlot = 0;
    let dropVis = 1;
    let relX = Math.max(0, Math.min(navRect.width, e.clientX - navRect.left));

    if (isDetachedPill && host.classList.contains('bottom-nav-row')) {
      const rowRect = host.getBoundingClientRect();
      const homeOrb = host.querySelector('.nav-home-orb');
      const homeW = homeOrb ? homeOrb.getBoundingClientRect().width : 54;
      const pillStart = navRect.left - rowRect.left;
      const pillEnd = dragStartOpenFrac > 0.5 ? (rowRect.width - homeW - 9) : rowRect.width;
      const profileStart = Math.max(pillStart + 12, rowRect.width - homeW);
      pagerSlot = computeDockRowContinuousSlot(
        e.clientX - rowRect.left,
        rowRect.width,
        homeW,
        pillStart,
        pillEnd,
        profileStart,
        dragStartOpenFrac,
      );
      dropVis = computePillDropVisibility(pagerSlot);
      const pillFrac = Math.max(0, Math.min(items.length - 1, pagerSlot - 1));
      relX = ((pillFrac + 0.5) / items.length) * cssW;
    } else {
      const localSlot = computeContinuousNavSlot(relX, navRect.width, items.length);
      pagerSlot = localSlot;
      dropVis = 1;
    }
    lastContinuous = pagerSlot;

    const hw = target.w * 0.5;
    const hh = target.h * 0.5;
    const cx = Math.max(hw + 4, Math.min(cssW - hw - 4, relX));
    const cy = target.y + hh;

    const now = performance.now();
    const dt = Math.max(0.008, (now - lastT) / 1000);
    const vel = (e.clientX - lastX) / dt;
    lastX = e.clientX;
    lastT = now;

    trailX += (cx - trailX) * Math.min(1, dt * 15);
    const clampedTrailX = cx + Math.max(-hw * 0.9, Math.min(hw * 0.9, trailX - cx));
    phase += dt * 16;

    canvas.style.opacity = dropVis.toFixed(3);
    if (dropVis > 0.01) {
      const deform = computeLiquidDropDeform(vel, 'x', false);
      const sep1 = Math.abs(cx - clampedTrailX);
      drawWaterFrame(canvas, cssW, cssH, {
        cx, cy,
        hw: hw * deform.scaleX,
        hh: hh * deform.scaleY,
        d1x: clampedTrailX, d1y: cy, d1r: sep1 > 3 ? Math.min(hh * 0.72, sep1 * 0.36) : 0,
        d2x: clampedTrailX, d2y: cy, d2r: 0,
        wobble: Math.min(2.4, Math.abs(vel) * 0.0016),
        phase,
      }, { ...opts, strength: (opts.strength || 0.85) * dropVis });
      prevStates.set('bottom-nav', { cx, cy, hw, hh });
    }

    if (typeof state.onScrubProgress === 'function') {
      state.onScrubProgress(pagerSlot, true);
    }

    const coreOrder = ['home', 'search', 'rank', 'library', 'profile'];
    const hoveredTab = isDetachedPill
      ? coreOrder[Math.max(0, Math.min(4, Math.round(pagerSlot)))]
      : items[Math.max(0, Math.min(items.length - 1, Math.round(pagerSlot)))]?.dataset?.tab;
    if (hoveredTab && hoveredTab !== activeKey) {
      activeKey = hoveredTab;
      host.querySelectorAll('.nav-orb[data-tab], .nav-item[data-tab]').forEach((b) => b.classList.toggle('active', b.dataset.tab === activeKey));
    }
  }, { passive: true });

  const finishDrag = (e) => {
    if (activePointerId === null || e.pointerId !== activePointerId) return;
    const wasDragging = dragging;
    const pid = activePointerId;
    const finalSlot = lastContinuous;
    activePointerId = null;
    dragging = false;
    try { if (host.hasPointerCapture?.(pid)) host.releasePointerCapture(pid); } catch {}
    if (!wasDragging) return;
    const state = navDropHandles.get(host);
    if (typeof state?.onScrubProgress === 'function') {
      state.onScrubProgress(null, false);
    }
    const coreOrder = ['home', 'search', 'rank', 'library', 'profile'];
    const pillNav = state?.nav || nav;
    const items = [...pillNav.querySelectorAll('.nav-item[data-tab]')];
    const isDetachedPill = items.length === 3 && items[0]?.dataset?.tab === 'search';
    const targetTab = isDetachedPill
      ? coreOrder[Math.max(0, Math.min(4, Math.round(finalSlot)))]
      : items[Math.max(0, Math.min(items.length - 1, Math.round(finalSlot)))]?.dataset?.tab;
    if (targetTab && state?.onSelectTab) state.onSelectTab(targetTab);
  };
  host.addEventListener('pointerup', finishDrag, { passive: true });
  host.addEventListener('pointercancel', finishDrag, { passive: true });
  host.addEventListener('click', (e) => {
    if (!suppressNextClick) return;
    suppressNextClick = false;
    e.preventDefault();
    e.stopPropagation();
  }, true);
}

export function syncLiquidNavDrops({ lowSpec = false, glass = false, liquid26 = false, onSelectTab = null, onScrubProgress = null, animate = true } = {}) {
  if (typeof document === 'undefined' || typeof window === 'undefined') return;
  const reducedMotion = Boolean(window.matchMedia?.('(prefers-reduced-motion: reduce)')?.matches);
  if (!shouldEnableLiquidMotion({ lowSpec, reducedMotion })) {
    clearLiquidNavState();
    return;
  }

  const strength = liquid26 ? 1.0 : (glass ? 0.84 : 0.62);

  const bottomNav = document.querySelector('.bottom-nav');
  if (bottomNav) {
    const handle = mountWaterCanvas(
      'bottom-nav', bottomNav, '.nav-item.active', 'x',
      { radius: 999, mergeK: 20, solid: false, strength, keepStandbyCanvas: Boolean(bottomNav.closest('.bottom-nav-row')) },
      animate,
    );
    bindBottomNavScrub(bottomNav, handle, onSelectTab, onScrubProgress);
  }

  const sidebar = document.querySelector('.sidebar');
  if (sidebar) {
    mountWaterCanvas(
      'sidebar', sidebar, '.side-btn.active', 'y',
      { radius: 999, mergeK: 17, solid: false, strength },
      animate,
    );
  }

  const libTabs = document.querySelector('.lib-tabs');
  if (libTabs) {
    mountWaterCanvas(
      'lib-tabs', libTabs, '.lib-tab.active', 'x',
      { radius: 999, mergeK: 16, solid: true, strength: 1.0 },
      animate,
    );
  }

  document.querySelectorAll('.seg-bar').forEach((bar, i) => {
    const sig = [...bar.querySelectorAll('.seg-btn')].map((b) => b.id || b.textContent?.trim() || '').join('|');
    mountWaterCanvas(
      `seg-bar:${sig || i}`, bar, '.seg-btn.active', 'x',
      { radius: 999, mergeK: 15, solid: true, strength: 1.0 },
      animate,
    );
  });
}

// ---- M3 Expressive / PixelPlayer Wavy Seekbar Engine (Web & Windows Desktop) ----
// Smooth sine wave while playing, instant flatten + elastic thickness & vertical pill thumb expansion while scrubbing.
const wavySeekStates = new Map();
const boundSeekWraps = new WeakSet();

export function computeWavySeekTargets({ playing = false, scrubbing = false, lowSpec = false } = {}) {
  if (lowSpec) return { amp: 0, thickness: 3.6, thumbW: 4.5, thumbH: 15 };
  return {
    amp: playing && !scrubbing ? 3.8 : 0,
    thickness: scrubbing ? 6.5 : 3.6,
    thumbW: scrubbing ? 6.0 : 4.5,
    thumbH: scrubbing ? 20.5 : 15.0,
  };
}

function getSeekState(id) {
  let s = wavySeekStates.get(id);
  if (!s) {
    s = {
      amp: 0,
      thickness: 3.6,
      thickVel: 0,
      thumbW: 4.5,
      thumbWVel: 0,
      thumbH: 15.0,
      thumbHVel: 0,
      scrubbing: false,
      scrubFrac: 0,
      lastFrac: -1,
      lastW: 0,
      lastH: 0,
      settled: false,
      lastDrawMs: 0,
      wrap: null,
      input: null,
      canvas: null,
      onScrub: null,
      onCommit: null,
    };
    wavySeekStates.set(id, s);
  }
  return s;
}

function renderWavySeekCanvas(s, nowMs, playing, externalFrac, durMs, lowSpec) {
  const { canvas, wrap } = s;
  if (!canvas || !wrap || !wrap.isConnected) return false;
  const rect = wrap.getBoundingClientRect();
  if (rect.width < 16 || rect.height < 8) return false;

  const w = Math.max(1, Math.round(rect.width));
  const h = Math.max(1, Math.round(rect.height));
  const targetFrac = Math.max(0, Math.min(1, s.scrubbing ? s.scrubFrac : externalFrac));
  if (s.settled && !playing && !s.scrubbing && Math.abs(targetFrac - s.lastFrac) < 0.0002 && w === s.lastW && h === s.lastH) {
    return false;
  }

  const dpr = Math.min(2, window.devicePixelRatio || 1);
  const cw = Math.round(w * dpr);
  const ch = Math.round(h * dpr);
  if (canvas.width !== cw || canvas.height !== ch) {
    canvas.width = cw;
    canvas.height = ch;
  }
  s.lastW = w;
  s.lastH = h;

  const dt = s.lastDrawMs > 0 ? Math.min(0.033, Math.max(0.004, (nowMs - s.lastDrawMs) / 1000)) : 0.016;
  s.lastDrawMs = nowMs;

  const targets = computeWavySeekTargets({ playing, scrubbing: s.scrubbing, lowSpec });
  s.amp += (targets.amp - s.amp) * Math.min(1, dt * (s.scrubbing ? 18 : 10));

  const thStep = computeSpringStep(s.thickness, s.thickVel, targets.thickness, dt, 520, 26);
  s.thickness = Math.max(2.6, thStep.pos);
  s.thickVel = thStep.vel;

  const twStep = computeSpringStep(s.thumbW, s.thumbWVel, targets.thumbW, dt, 500, 24);
  s.thumbW = Math.max(3.2, twStep.pos);
  s.thumbWVel = twStep.vel;

  const thhStep = computeSpringStep(s.thumbH, s.thumbHVel, targets.thumbH, dt, 500, 24);
  s.thumbH = Math.max(11, thhStep.pos);
  s.thumbHVel = thhStep.vel;

  const frac = targetFrac;
  s.lastFrac = frac;

  const ctx = canvas.getContext('2d');
  if (!ctx) return false;
  ctx.save();
  ctx.scale(dpr, dpr);
  ctx.clearRect(0, 0, w, h);

  const cy = h * 0.5;
  const pad = 8;
  const usable = Math.max(1, w - pad * 2);
  const xEnd = pad + usable * frac;
  const gap = s.thumbW * 0.5 + 4.5;

  // Inactive straight rail (breathing gap after vertical pill thumb)
  if (xEnd + gap < w - pad) {
    ctx.beginPath();
    ctx.moveTo(xEnd + gap, cy);
    ctx.lineTo(w - pad, cy);
    ctx.strokeStyle = 'rgba(255, 255, 255, 0.22)';
    ctx.lineWidth = 3.2;
    ctx.lineCap = 'round';
    ctx.stroke();
  }

  // Active track (smooth sine wave when playing, elastically thick & straight when scrubbing)
  if (xEnd > pad + 0.5) {
    ctx.beginPath();
    if (s.amp < 0.08) {
      ctx.moveTo(pad, cy);
      ctx.lineTo(xEnd, cy);
    } else {
      const tSec = nowMs * 0.001;
      for (let x = pad; x <= xEnd; x += 2) {
        const edgeFade = Math.min(1, (x - pad) / 14, Math.max(0, (xEnd - x) / 12));
        const y = cy + Math.sin(x * 0.24 - tSec * 6.2) * s.amp * edgeFade;
        if (x === pad) ctx.moveTo(x, y);
        else ctx.lineTo(x, y);
      }
      if ((xEnd - pad) % 2 !== 0) {
        ctx.lineTo(xEnd, cy);
      }
    }
    ctx.strokeStyle = '#ffffff';
    ctx.lineWidth = s.thickness;
    ctx.lineCap = 'round';
    ctx.stroke();
  }

  // Expressive vertical pill thumb
  ctx.fillStyle = '#ffffff';
  const tw = s.thumbW;
  const th = s.thumbH;
  const rx = tw * 0.5;
  ctx.beginPath();
  if (typeof ctx.roundRect === 'function') {
    ctx.roundRect(xEnd - tw * 0.5, cy - th * 0.5, tw, th, rx);
  } else {
    ctx.rect(xEnd - tw * 0.5, cy - th * 0.5, tw, th);
  }
  ctx.fill();
  ctx.restore();

  const settled = !playing
    && !s.scrubbing
    && Math.abs(s.amp - targets.amp) < 0.04
    && Math.abs(s.thickness - targets.thickness) < 0.04
    && Math.abs(s.thickVel) < 0.05
    && Math.abs(s.thumbW - targets.thumbW) < 0.04
    && Math.abs(s.thumbH - targets.thumbH) < 0.05;
  s.settled = settled;
  return !settled;
}

export function isAnyWavySeekScrubbing() {
  for (const s of wavySeekStates.values()) {
    if (s.scrubbing) return true;
  }
  return false;
}

export function mountWavySeekbars({ lowSpec = false, onScrub = null, onCommit = null } = {}) {
  if (typeof document === 'undefined' || typeof window === 'undefined') return;
  const reducedMotion = Boolean(window.matchMedia?.('(prefers-reduced-motion: reduce)')?.matches);
  const enabled = shouldEnableLiquidMotion({ lowSpec, reducedMotion });

  document.querySelectorAll('.wavy-seek-wrap').forEach((wrap) => {
    const input = wrap.querySelector('input[type="range"].seek');
    const canvas = wrap.querySelector('.wavy-seek-canvas');
    if (!input || !canvas) return;
    wrap.classList.toggle('is-wavy-active', enabled);
    if (!enabled) return;

    const id = input.id || wrap.dataset.seekFor || 'seek';
    const state = getSeekState(id);
    state.wrap = wrap;
    state.input = input;
    state.canvas = canvas;
    state.onScrub = onScrub;
    state.onCommit = onCommit;
    state.settled = false;

    if (!boundSeekWraps.has(wrap)) {
      boundSeekWraps.add(wrap);
      let activePid = null;

      const fracFromClientX = (clientX) => {
        const rect = wrap.getBoundingClientRect();
        const pad = 8;
        const usable = Math.max(1, rect.width - pad * 2);
        return Math.max(0, Math.min(1, (clientX - rect.left - pad) / usable));
      };

      const applyScrub = (clientX) => {
        const f = fracFromClientX(clientX);
        state.scrubFrac = f;
        const dur = Math.max(0, Number(input.max) || 0);
        const targetMs = Math.round(f * dur);
        input.value = String(targetMs);
        input.style.setProperty('--pct', `${(f * 100).toFixed(2)}%`);
        if (typeof state.onScrub === 'function') state.onScrub(id, targetMs, dur);
        return targetMs;
      };

      wrap.addEventListener('pointerdown', (e) => {
        if (e.pointerType === 'mouse' && e.button !== 0) return;
        activePid = e.pointerId;
        state.scrubbing = true;
        try { wrap.setPointerCapture(e.pointerId); } catch {}
        applyScrub(e.clientX);
      });

      wrap.addEventListener('pointermove', (e) => {
        if (!state.scrubbing || activePid !== e.pointerId) return;
        applyScrub(e.clientX);
      });

      const finish = (e) => {
        if (!state.scrubbing || activePid !== e.pointerId) return;
        const targetMs = applyScrub(e.clientX);
        state.scrubbing = false;
        activePid = null;
        try { if (wrap.hasPointerCapture?.(e.pointerId)) wrap.releasePointerCapture(e.pointerId); } catch {}
        if (typeof state.onCommit === 'function') state.onCommit(targetMs);
      };

      wrap.addEventListener('pointerup', finish);
      wrap.addEventListener('pointercancel', finish);
    }

    const maxV = Math.max(1, Number(input.max) || 1);
    const curV = Number(input.value) || 0;
    renderWavySeekCanvas(state, performance.now(), document.body.classList.contains('mp-playing'), curV / maxV, maxV, false);
  });
}

export function tickWavySeekbars(nowMs, { playing = false, posMs = 0, durMs = 0, lowSpec = false } = {}) {
  if (typeof document === 'undefined' || lowSpec) return;
  const frac = durMs > 0 ? Math.max(0, Math.min(1, posMs / durMs)) : 0;
  for (const state of wavySeekStates.values()) {
    if (!state.wrap?.isConnected || !state.wrap.classList.contains('is-wavy-active')) continue;
    renderWavySeekCanvas(state, nowMs, playing, frac, durMs, lowSpec);
  }
}

// ---- 1:1 Mini-Player <-> Full-Player Container Transform Morph (Apple Music / PixelPlayer) ----
// Drags directly up from #mini-open (or down from #player-sheet) with rubber-band resistance,
// velocity-aware spring snap, flying shared cover art, background depth scale-back, and bottom-nav glide.
export function computePlayerSheetMorphVisuals(rawP, lowSpec = false, translucent = false) {
  const p = Number.isFinite(rawP) ? Math.max(-0.05, Math.min(1.05, rawP)) : 0;
  const pc = Math.max(0, Math.min(1, p));
  if (lowSpec) {
    return { p: pc, pc, bgScale: 1, bgAlpha: 1, navOffsetY: 0, navAlpha: pc > 0.5 ? 0 : 1, miniAlpha: pc > 0.5 ? 0 : 1, fullChromeAlpha: pc };
  }
  return {
    p,
    pc,
    bgScale: translucent ? (1 - 0.03 * pc) : (1 - 0.06 * pc),
    bgAlpha: translucent ? (1 - 0.12 * pc) : (1 - 0.52 * pc),
    navOffsetY: pc * 92,
    navAlpha: Math.max(0, Math.min(1, 1 - pc * 1.85)),
    miniAlpha: Math.max(0, Math.min(1, 1 - pc * 2.5)),
    fullChromeAlpha: Math.max(0, Math.min(1, (pc - 0.14) / 0.54)),
  };
}

const sheetMorph = {
  p: 0,
  vel: 0,
  target: 0,
  dragging: false,
  animating: false,
  raf: 0,
  lastMs: 0,
  miniRect: null,
  miniArtRect: null,
  targetArtRect: null,
  targetArtIsVinyl: false,
  ghostEl: null,
  onSettledOpen: null,
  onSettledClose: null,
};

function clearMorphInlineStyles() {
  const appBody = document.querySelector('.app-body');
  if (appBody) {
    appBody.style.transform = '';
    appBody.style.opacity = '';
    appBody.style.borderRadius = '';
    appBody.style.willChange = '';
  }
  const navRow = document.querySelector('.bottom-nav-row, .bottom-nav.classic-nav');
  if (navRow) {
    navRow.style.transform = '';
    navRow.style.opacity = '';
  }
  const mini = document.getElementById('mini-open');
  if (mini) {
    mini.style.transform = '';
    mini.style.opacity = '';
    const mArt = mini.querySelector('.track-art');
    if (mArt) mArt.style.visibility = '';
  }
  const sheet = document.getElementById('player-sheet');
  if (sheet) {
    sheet.classList.remove('sheet-morphing');
    sheet.style.clipPath = '';
    sheet.style.transform = '';
    sheet.style.opacity = '';
    sheet.querySelectorAll('.sheet-chrome, .lyrics-pane').forEach((el) => {
      el.style.opacity = '';
      el.style.transform = '';
    });
    const artEl = sheet.querySelector('.vinyl-wrap, .cover-big');
    if (artEl) artEl.style.visibility = '';
  }
  if (sheetMorph.ghostEl) {
    sheetMorph.ghostEl.remove();
    sheetMorph.ghostEl = null;
  }
}

function measureMiniAndTargetRects() {
  const vw = window.innerWidth || 390;
  const vh = window.innerHeight || 844;
  const mini = document.getElementById('mini-open');
  const mRect = mini?.getBoundingClientRect();
  if (mRect && mRect.width > 40 && mRect.height > 20) {
    sheetMorph.miniRect = {
      top: mRect.top,
      left: mRect.left,
      right: mRect.right,
      bottom: mRect.bottom,
      width: mRect.width,
      height: mRect.height,
    };
  } else {
    sheetMorph.miniRect = {
      top: vh - 134,
      left: 14,
      right: vw - 14,
      bottom: vh - 72,
      width: Math.max(200, vw - 28),
      height: 62,
    };
  }
  const mArt = mini?.querySelector('.track-art')?.getBoundingClientRect();
  sheetMorph.miniArtRect = (mArt && mArt.width > 12)
    ? { left: mArt.left, top: mArt.top, width: mArt.width, height: mArt.height }
    : null;

  const sheet = document.getElementById('player-sheet');
  const artEl = sheet?.querySelector('.vinyl-wrap, .cover-big');
  const tArt = artEl?.getBoundingClientRect();
  if (tArt && tArt.width > 40) {
    sheetMorph.targetArtRect = { left: tArt.left, top: tArt.top, width: tArt.width, height: tArt.height };
    sheetMorph.targetArtIsVinyl = artEl.classList.contains('vinyl-wrap');
  } else {
    sheetMorph.targetArtRect = null;
  }
}

function ensureSharedCoverGhost() {
  if (!sheetMorph.miniArtRect || !sheetMorph.targetArtRect) return null;
  const src = document.querySelector('#mini-open .track-art img')?.getAttribute('src')
    || document.querySelector('#player-sheet .vinyl-art img, #player-sheet .cover-big img')?.getAttribute('src');
  if (!src) return null;
  if (!sheetMorph.ghostEl || !sheetMorph.ghostEl.isConnected) {
    const img = document.createElement('img');
    img.className = 'lg-shared-cover';
    img.alt = '';
    img.src = src;
    document.body.appendChild(img);
    sheetMorph.ghostEl = img;
  }
  return sheetMorph.ghostEl;
}

function applyPlayerSheetMorph(rawP) {
  const translucent = typeof document !== 'undefined' && document.body.classList.contains('translucent-glass');
  const vis = computePlayerSheetMorphVisuals(rawP, false, translucent);
  const { p, pc } = vis;
  const vw = window.innerWidth || 390;
  const vh = window.innerHeight || 844;
  const m = sheetMorph.miniRect || { top: vh - 134, left: 14, right: vw - 14, bottom: vh - 72 };

  const appBody = document.querySelector('.app-body');
  if (appBody) {
    appBody.style.willChange = 'transform, opacity';
    appBody.style.transform = `scale(${vis.bgScale.toFixed(4)})`;
    appBody.style.opacity = vis.bgAlpha.toFixed(3);
    appBody.style.borderRadius = `${(pc * 22).toFixed(1)}px`;
  }

  const navRow = document.querySelector('.bottom-nav-row, .bottom-nav.classic-nav');
  if (navRow) {
    navRow.style.transform = `translate3d(0, ${vis.navOffsetY.toFixed(1)}px, 0)`;
    navRow.style.opacity = vis.navAlpha.toFixed(3);
  }

  const mini = document.getElementById('mini-open');
  if (mini) {
    mini.style.opacity = vis.miniAlpha.toFixed(3);
    mini.style.transform = p < 0 ? `translate3d(0, ${(-p * 90).toFixed(1)}px, 0)` : '';
  }

  const sheet = document.getElementById('player-sheet');
  if (sheet) {
    sheet.classList.add('sheet-morphing');
    const topInset = Math.max(0, m.top * (1 - pc));
    const leftInset = Math.max(0, m.left * (1 - pc));
    const rightInset = Math.max(0, (vw - m.right) * (1 - pc));
    const bottomInset = Math.max(0, (vh - m.bottom) * (1 - pc));
    const rad = Math.max(0, 22 * (1 - pc));
    sheet.style.clipPath = `inset(${topInset.toFixed(1)}px ${rightInset.toFixed(1)}px ${bottomInset.toFixed(1)}px ${leftInset.toFixed(1)}px round ${rad.toFixed(1)}px)`;
    const rubberY = p > 1 ? -(p - 1) * 42 : (p < 0 ? -p * 72 : 0);
    sheet.style.transform = Math.abs(rubberY) > 0.1 ? `translate3d(0, ${rubberY.toFixed(1)}px, 0)` : '';
    sheet.style.opacity = String(Math.max(0.01, Math.min(1, pc * 4.5 + 0.12)));

    sheet.querySelectorAll('.sheet-chrome, .lyrics-pane').forEach((el) => {
      el.style.opacity = vis.fullChromeAlpha.toFixed(3);
    });
  }

  // Shared-element cover art flies smoothly between Mini thumbnail and Full cover/vinyl
  const ghost = ensureSharedCoverGhost();
  const realArt = sheet?.querySelector('.vinyl-wrap, .cover-big');
  const miniArt = mini?.querySelector('.track-art');
  if (ghost && sheetMorph.miniArtRect && sheetMorph.targetArtRect && pc > 0.008 && pc < 0.992) {
    const a0 = sheetMorph.miniArtRect;
    const a1 = sheetMorph.targetArtRect;
    const x = a0.left + (a1.left - a0.left) * pc;
    const y = a0.top + (a1.top - a0.top) * pc;
    const w = a0.width + (a1.width - a0.width) * pc;
    const h = a0.height + (a1.height - a0.height) * pc;
    const endRad = sheetMorph.targetArtIsVinyl ? Math.min(w, h) * 0.5 : 22;
    const r = 10 + (endRad - 10) * pc;
    ghost.style.left = `${x.toFixed(1)}px`;
    ghost.style.top = `${y.toFixed(1)}px`;
    ghost.style.width = `${w.toFixed(1)}px`;
    ghost.style.height = `${h.toFixed(1)}px`;
    ghost.style.borderRadius = `${r.toFixed(1)}px`;
    ghost.style.boxShadow = `0 ${(4 + 18 * pc).toFixed(1)}px ${(10 + 34 * pc).toFixed(1)}px rgba(0, 0, 0, ${(0.30 + 0.24 * pc).toFixed(2)})`;
    ghost.style.display = 'block';
    if (realArt) realArt.style.visibility = 'hidden';
    if (miniArt) miniArt.style.visibility = 'hidden';
  } else {
    if (ghost) ghost.style.display = 'none';
    if (realArt) realArt.style.visibility = '';
    if (miniArt) miniArt.style.visibility = '';
  }
}

function runSheetMorphSpring() {
  if (sheetMorph.raf) cancelAnimationFrame(sheetMorph.raf);
  sheetMorph.animating = true;
  sheetMorph.lastMs = performance.now();

  const step = (now) => {
    if (sheetMorph.dragging) {
      sheetMorph.animating = false;
      sheetMorph.raf = 0;
      return;
    }
    const dt = Math.min(0.033, Math.max(0.004, (now - sheetMorph.lastMs) / 1000));
    sheetMorph.lastMs = now;
    const res = computeSpringStep(sheetMorph.p, sheetMorph.vel, sheetMorph.target, dt, 260, 26);
    sheetMorph.p = res.pos;
    sheetMorph.vel = res.vel;
    applyPlayerSheetMorph(sheetMorph.p);

    if (Math.abs(sheetMorph.p - sheetMorph.target) < 0.003 && Math.abs(sheetMorph.vel) < 0.012) {
      sheetMorph.p = sheetMorph.target;
      sheetMorph.vel = 0;
      sheetMorph.animating = false;
      sheetMorph.raf = 0;
      const landedOpen = sheetMorph.target >= 0.5;
      clearMorphInlineStyles();
      if (landedOpen && typeof sheetMorph.onSettledOpen === 'function') sheetMorph.onSettledOpen();
      if (!landedOpen && typeof sheetMorph.onSettledClose === 'function') sheetMorph.onSettledClose();
      return;
    }
    sheetMorph.raf = requestAnimationFrame(step);
  };
  sheetMorph.raf = requestAnimationFrame(step);
}

export function openPlayerSheetMorph({ mountSheet, onSettledOpen, onSettledClose, lowSpec = false } = {}) {
  const reducedMotion = Boolean(window.matchMedia?.('(prefers-reduced-motion: reduce)')?.matches);
  if (lowSpec || reducedMotion) {
    onSettledOpen?.();
    return;
  }
  sheetMorph.onSettledOpen = onSettledOpen;
  sheetMorph.onSettledClose = onSettledClose;
  if (!document.getElementById('player-sheet')) mountSheet?.();
  measureMiniAndTargetRects();
  sheetMorph.p = 0.01;
  sheetMorph.vel = 0.4;
  sheetMorph.target = 1;
  sheetMorph.dragging = false;
  applyPlayerSheetMorph(sheetMorph.p);
  runSheetMorphSpring();
}

export function closePlayerSheetMorph({ onSettledOpen, onSettledClose, lowSpec = false, initialVel = 0 } = {}) {
  const reducedMotion = Boolean(window.matchMedia?.('(prefers-reduced-motion: reduce)')?.matches);
  if (lowSpec || reducedMotion || !document.getElementById('player-sheet')) {
    clearMorphInlineStyles();
    onSettledClose?.();
    return;
  }
  sheetMorph.onSettledOpen = onSettledOpen;
  sheetMorph.onSettledClose = onSettledClose;
  measureMiniAndTargetRects();
  if (!sheetMorph.dragging && !sheetMorph.animating) {
    sheetMorph.p = 0.99;
    sheetMorph.vel = initialVel;
  }
  sheetMorph.target = 0;
  sheetMorph.dragging = false;
  applyPlayerSheetMorph(sheetMorph.p);
  runSheetMorphSpring();
}

export function bindMiniPlayerMorphGesture({ miniEl, mountSheet, onSettledOpen, onSettledClose, lowSpec = false } = {}) {
  if (!miniEl || miniEl.dataset.morphBound === '1') return;
  miniEl.dataset.morphBound = '1';
  const reducedMotion = Boolean(window.matchMedia?.('(prefers-reduced-motion: reduce)')?.matches);

  miniEl.addEventListener('pointerdown', (e) => {
    if ((e.pointerType === 'mouse' && e.button !== 0) || e.target.closest('button')) return;
    if (lowSpec || reducedMotion) return;

    const pid = e.pointerId;
    const startX = e.clientX;
    const startY = e.clientY;
    let lastY = startY;
    let lastT = performance.now();
    let velY = 0;
    let startedDrag = false;

    const onMove = (ev) => {
      if (ev.pointerId !== pid) return;
      const now = performance.now();
      const dt = Math.max(8, now - lastT);
      velY = (ev.clientY - lastY) / dt;
      lastY = ev.clientY;
      lastT = now;

      const dx = ev.clientX - startX;
      const dy = startY - ev.clientY; // positive when dragging UP
      if (!startedDrag) {
        if (Math.abs(dx) > 16 && Math.abs(dx) > Math.abs(dy) * 1.3) {
          cleanup();
          return;
        }
        if (dy > 6) {
          startedDrag = true;
          sheetMorph.dragging = true;
          sheetMorph.onSettledOpen = onSettledOpen;
          sheetMorph.onSettledClose = onSettledClose;
          if (sheetMorph.raf) { cancelAnimationFrame(sheetMorph.raf); sheetMorph.raf = 0; }
          if (!document.getElementById('player-sheet')) mountSheet?.();
          measureMiniAndTargetRects();
        } else {
          return;
        }
      }
      const span = Math.max(280, (window.innerHeight || 720) * 0.66);
      let raw = dy / span;
      if (raw < 0) raw *= 0.22;
      if (raw > 1) raw = 1 + (raw - 1) * 0.16;
      sheetMorph.p = raw;
      applyPlayerSheetMorph(raw);
    };

    const cleanup = () => {
      window.removeEventListener('pointermove', onMove);
      window.removeEventListener('pointerup', onEnd);
      window.removeEventListener('pointercancel', onEnd);
    };

    const onEnd = (ev) => {
      if (ev.pointerId !== pid) return;
      cleanup();
      if (!startedDrag) return;
      sheetMorph.dragging = false;
      miniEl.dataset.suppressClick = '1';
      setTimeout(() => { delete miniEl.dataset.suppressClick; }, 60);
      if (velY < -0.32) sheetMorph.target = 1;
      else if (velY > 0.32) sheetMorph.target = 0;
      else sheetMorph.target = sheetMorph.p > 0.30 ? 1 : 0;
      sheetMorph.vel = Math.max(-5.5, Math.min(5.5, -velY * 1.8));
      runSheetMorphSpring();
    };

    window.addEventListener('pointermove', onMove, { passive: true });
    window.addEventListener('pointerup', onEnd, { passive: true });
    window.addEventListener('pointercancel', onEnd, { passive: true });
  });
}

export function bindFullSheetMorphDismiss({ sheetEl, onSettledOpen, onSettledClose, lowSpec = false } = {}) {
  if (!sheetEl || sheetEl.dataset.morphDismissBound === '1') return;
  sheetEl.dataset.morphDismissBound = '1';
  const reducedMotion = Boolean(window.matchMedia?.('(prefers-reduced-motion: reduce)')?.matches);
  if (lowSpec || reducedMotion) return;

  sheetEl.addEventListener('pointerdown', (e) => {
    if (e.pointerType === 'mouse' && e.button !== 0) return;
    if (e.target.closest('button, input, a, .wavy-seek-wrap, .lyrics-pane, .queue-list, .lyric-color-row')) return;

    const pid = e.pointerId;
    const startX = e.clientX;
    const startY = e.clientY;
    let lastY = startY;
    let lastT = performance.now();
    let velY = 0;
    let startedDrag = false;

    const onMove = (ev) => {
      if (ev.pointerId !== pid) return;
      const now = performance.now();
      const dt = Math.max(8, now - lastT);
      velY = (ev.clientY - lastY) / dt;
      lastY = ev.clientY;
      lastT = now;

      const dx = ev.clientX - startX;
      const dy = ev.clientY - startY; // positive when dragging DOWN
      if (!startedDrag) {
        if (Math.abs(dx) > 14 && Math.abs(dx) > Math.abs(dy) * 1.25) {
          cleanup();
          return;
        }
        if (dy > 8) {
          startedDrag = true;
          sheetMorph.dragging = true;
          sheetMorph.onSettledOpen = onSettledOpen;
          sheetMorph.onSettledClose = onSettledClose;
          if (sheetMorph.raf) { cancelAnimationFrame(sheetMorph.raf); sheetMorph.raf = 0; }
          measureMiniAndTargetRects();
        } else {
          return;
        }
      }
      const span = Math.max(280, (window.innerHeight || 720) * 0.64);
      let raw = 1 - dy / span;
      if (raw < 0) raw *= 0.22;
      if (raw > 1) raw = 1 + (raw - 1) * 0.16;
      sheetMorph.p = raw;
      applyPlayerSheetMorph(raw);
    };

    const cleanup = () => {
      window.removeEventListener('pointermove', onMove);
      window.removeEventListener('pointerup', onEnd);
      window.removeEventListener('pointercancel', onEnd);
    };

    const onEnd = (ev) => {
      if (ev.pointerId !== pid) return;
      cleanup();
      if (!startedDrag) return;
      sheetMorph.dragging = false;
      if (velY > 0.32) sheetMorph.target = 0;
      else if (velY < -0.32) sheetMorph.target = 1;
      else sheetMorph.target = sheetMorph.p < 0.68 ? 0 : 1;
      sheetMorph.vel = Math.max(-5.5, Math.min(5.5, -velY * 1.8));
      runSheetMorphSpring();
    };

    window.addEventListener('pointermove', onMove, { passive: true });
    window.addEventListener('pointerup', onEnd, { passive: true });
    window.addEventListener('pointercancel', onEnd, { passive: true });
  });
}
