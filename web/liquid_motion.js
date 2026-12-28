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
  const target = measureLocalRect(container, activeEl);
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
  navDropHandles.set(nav, { handle, onSelectTab, onScrubProgress });
  if (boundNavs.has(nav)) return;
  boundNavs.add(nav);

  let activePointerId = null;
  let dragging = false;
  let suppressNextClick = false;
  let startX = 0;
  let lastX = 0;
  let lastT = 0;
  let trailX = 0;
  let trail2X = 0;
  let phase = 0;
  let activeKey = '';

  nav.addEventListener('pointerdown', (e) => {
    if (e.button !== 0 && e.pointerType === 'mouse') return;
    activePointerId = e.pointerId;
    startX = e.clientX;
    lastX = e.clientX;
    lastT = performance.now();
    dragging = false;
    const state = navDropHandles.get(nav);
    const t = state?.handle?.target;
    trailX = t ? t.x + t.w * 0.5 : 0;
    trail2X = trailX;
    activeKey = nav.querySelector('.nav-item.active')?.dataset?.tab || '';
  }, { passive: true });

  nav.addEventListener('pointermove', (e) => {
    if (activePointerId === null || e.pointerId !== activePointerId) return;
    const state = navDropHandles.get(nav);
    if (!state?.handle?.canvas?.isConnected) return;
    const items = [...nav.querySelectorAll('.nav-item[data-tab]')];
    if (items.length < 2) return;

    const dx = e.clientX - startX;
    if (!dragging) {
      if (Math.abs(dx) < 10) return;
      dragging = true;
      suppressNextClick = true;
      try { nav.setPointerCapture(e.pointerId); } catch {}
    }
    cancelContainerAnim('bottom-nav');

    const { canvas, cssW, cssH, target, opts } = state.handle;
    const navRect = nav.getBoundingClientRect();
    const relX = Math.max(0, Math.min(navRect.width, e.clientX - navRect.left));
    const hw = target.w * 0.5;
    const hh = target.h * 0.5;
    const cx = Math.max(hw + 4, Math.min(cssW - hw - 4, relX));
    const cy = target.y + hh;

    const now = performance.now();
    const dt = Math.max(0.008, (now - lastT) / 1000);
    const vel = (e.clientX - lastX) / dt;
    lastX = e.clientX;
    lastT = now;

    trailX += (cx - trailX) * Math.min(1, dt * 11);
    trail2X += (trailX - trail2X) * Math.min(1, dt * 7);
    phase += dt * 16;

    const deform = computeLiquidDropDeform(vel, 'x', false);
    const sep1 = Math.abs(cx - trailX);
    const sep2 = Math.abs(cx - trail2X);
    drawWaterFrame(canvas, cssW, cssH, {
      cx, cy,
      hw: hw * deform.scaleX,
      hh: hh * deform.scaleY,
      d1x: trailX, d1y: cy, d1r: Math.min(16, sep1 * 0.35),
      d2x: trail2X, d2y: cy, d2r: Math.min(10.5, Math.max(0, sep2 - 10) * 0.24),
      wobble: Math.min(2.6, Math.abs(vel) * 0.0018),
      phase,
    }, opts);
    prevStates.set('bottom-nav', { cx, cy, hw, hh });

    const continuousSlot = computeContinuousNavSlot(relX, navRect.width, items.length);
    if (typeof state.onScrubProgress === 'function') {
      state.onScrubProgress(continuousSlot, true);
    }

    const idx = Math.max(0, Math.min(items.length - 1, Math.round(continuousSlot)));
    const hoveredTab = items[idx]?.dataset?.tab;
    if (hoveredTab && hoveredTab !== activeKey) {
      activeKey = hoveredTab;
      items.forEach((b) => b.classList.toggle('active', b.dataset.tab === activeKey));
    }
  }, { passive: true });

  const finishDrag = (e) => {
    if (activePointerId === null || e.pointerId !== activePointerId) return;
    const wasDragging = dragging;
    const pid = activePointerId;
    activePointerId = null;
    dragging = false;
    try { if (nav.hasPointerCapture?.(pid)) nav.releasePointerCapture(pid); } catch {}
    if (!wasDragging) return;
    const state = navDropHandles.get(nav);
    if (typeof state?.onScrubProgress === 'function') {
      state.onScrubProgress(null, false);
    }
    const current = nav.querySelector('.nav-item.active')?.dataset?.tab;
    if (current && state?.onSelectTab) state.onSelectTab(current);
  };
  nav.addEventListener('pointerup', finishDrag, { passive: true });
  nav.addEventListener('pointercancel', finishDrag, { passive: true });
  nav.addEventListener('click', (e) => {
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
      { radius: 999, mergeK: 20, solid: false, strength },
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
