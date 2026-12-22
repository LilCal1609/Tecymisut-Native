// Monochrome Liquid Glass Water-Drop Physics & Optical Motion Engine (Desktop Tauri + Web/PWA)
// Zero external dependencies; pure physics helpers exported for Shift-Left unit tests.

export function computeLiquidDropDeform(velocityPxPerSec, axis = 'x', lowSpec = false) {
  if (lowSpec || !Number.isFinite(velocityPxPerSec)) {
    return { scaleX: 1, scaleY: 1, trailAlpha: 0, trailScale: 0, sheenShift: 0 };
  }
  const speed = Math.abs(velocityPxPerSec);
  if (speed < 18) {
    return { scaleX: 1, scaleY: 1, trailAlpha: 0, trailScale: 0, sheenShift: 0 };
  }
  const norm = Math.min(1, speed / 1500);
  // Volume-preserving viscous droplet squash-and-stretch along travel axis
  const stretch = 1 + 0.24 * norm;
  const squash = Math.max(0.84, Math.min(1, 1 / Math.sqrt(stretch)));
  const dir = velocityPxPerSec >= 0 ? 1 : -1;
  const trailAlpha = Math.max(0, Math.min(1, (norm - 0.10) / 0.90)) * 0.68;
  const trailScale = trailAlpha > 0 ? 0.44 + 0.30 * norm : 0;
  return axis === 'y'
    ? { scaleX: squash, scaleY: stretch, trailAlpha, trailScale, sheenShift: dir * norm }
    : { scaleX: stretch, scaleY: squash, trailAlpha, trailScale, sheenShift: dir * norm };
}

export function computeSpringStep(pos, vel, target, dtSec, stiffness = 380, damping = 26) {
  const dt = Math.max(0.001, Math.min(0.033, Number.isFinite(dtSec) ? dtSec : 0.016));
  const acc = (target - pos) * stiffness - vel * damping;
  const nextVel = vel + acc * dt;
  const nextPos = pos + nextVel * dt;
  return { pos: nextPos, vel: nextVel };
}

export function shouldEnableLiquidMotion({ lowSpec = false, reducedMotion = false } = {}) {
  return !lowSpec && !reducedMotion;
}

const prevRects = new Map();
const activeRafs = new Map();

function cancelContainerAnim(key) {
  const raf = activeRafs.get(key);
  if (raf) {
    cancelAnimationFrame(raf);
    activeRafs.delete(key);
  }
}

export function clearLiquidNavState() {
  for (const key of activeRafs.keys()) cancelContainerAnim(key);
  prevRects.clear();
}

function ensureLiquidSvgFilter() {
  if (typeof document === 'undefined' || document.getElementById('lg-optical-defs')) return;
  const ns = 'http://www.w3.org/2000/svg';
  const svg = document.createElementNS(ns, 'svg');
  svg.id = 'lg-optical-defs';
  svg.setAttribute('aria-hidden', 'true');
  svg.style.cssText = 'position:fixed;width:0;height:0;pointer-events:none;opacity:0';
  svg.innerHTML = `
    <defs>
      <filter id="lg-water-drop-refract" x="-8%" y="-8%" width="116%" height="116%" color-interpolation-filters="sRGB">
        <feGaussianBlur in="SourceGraphic" stdDeviation="0.35" result="soft"/>
        <feSpecularLighting in="soft" surfaceScale="1.6" specularConstant="0.42" specularExponent="26" lighting-color="#ffffff" result="spec">
          <fePointLight x="-40" y="-60" z="140"/>
        </feSpecularLighting>
        <feComposite in="spec" in2="SourceAlpha" operator="in" result="specMask"/>
        <feComposite in="SourceGraphic" in2="specMask" operator="arithmetic" k1="0" k2="1" k3="0.32" k4="0"/>
      </filter>
    </defs>`;
  document.body.appendChild(svg);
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

function applyDropTransform(el, x, y, w, h, scaleX, scaleY, sheenShift) {
  el.style.width = `${w.toFixed(1)}px`;
  el.style.height = `${h.toFixed(1)}px`;
  el.style.transform = `translate3d(${x.toFixed(2)}px, ${y.toFixed(2)}px, 0) scale(${scaleX.toFixed(4)}, ${scaleY.toFixed(4)})`;
  el.style.setProperty('--lg-sheen', `${(50 + sheenShift * 24).toFixed(1)}%`);
}

function mountDropOnContainer(key, container, activeSelector, axis, variant) {
  cancelContainerAnim(key);
  if (!container) return null;
  const activeEl = container.querySelector(activeSelector);
  const target = measureLocalRect(container, activeEl);
  if (!target) return null;

  container.classList.add('lg-has-drop');
  const main = document.createElement('div');
  main.className = `lg-drop-main lg-drop-${variant}`;
  main.setAttribute('aria-hidden', 'true');

  const trail = document.createElement('div');
  trail.className = `lg-drop-trail lg-drop-${variant}`;
  trail.setAttribute('aria-hidden', 'true');

  container.insertBefore(trail, container.firstChild);
  container.insertBefore(main, container.firstChild);

  const prev = prevRects.get(key);
  prevRects.set(key, target);

  const moved = prev && (
    Math.abs(prev.x - target.x) > 1.5 ||
    Math.abs(prev.y - target.y) > 1.5 ||
    Math.abs(prev.w - target.w) > 1.5
  );

  if (!moved) {
    applyDropTransform(main, target.x, target.y, target.w, target.h, 1, 1, 0);
    trail.style.opacity = '0';
    return { main, trail, target };
  }

  // Subtle monochrome micro-pop on the newly activated icon
  const ico = activeEl.querySelector('svg.ico');
  if (ico) {
    ico.classList.remove('lg-ico-pop');
    void ico.offsetWidth;
    ico.classList.add('lg-ico-pop');
  }

  let mx = prev.x; let vx = 0;
  let my = prev.y; let vy = 0;
  let mw = prev.w; let vw = 0;
  let mh = prev.h; let vh = 0;
  let tx = prev.x; let tvx = 0;
  let ty = prev.y; let tvy = 0;
  let lastT = performance.now();

  applyDropTransform(main, mx, my, mw, mh, 1, 1, 0);

  const step = (now) => {
    if (!main.isConnected) {
      activeRafs.delete(key);
      return;
    }
    const dt = (now - lastT) / 1000;
    lastT = now;

    const sx = computeSpringStep(mx, vx, target.x, dt, 380, 26);
    const sy = computeSpringStep(my, vy, target.y, dt, 380, 26);
    const sw = computeSpringStep(mw, vw, target.w, dt, 400, 28);
    const sh = computeSpringStep(mh, vh, target.h, dt, 400, 28);
    mx = sx.pos; vx = sx.vel;
    my = sy.pos; vy = sy.vel;
    mw = sw.pos; vw = sw.vel;
    mh = sh.pos; vh = sh.vel;

    const stx = computeSpringStep(tx, tvx, target.x, dt, 190, 21);
    const sty = computeSpringStep(ty, tvy, target.y, dt, 190, 21);
    tx = stx.pos; tvx = stx.vel;
    ty = sty.pos; tvy = sty.vel;

    const velAxis = axis === 'y' ? vy : vx;
    const deform = computeLiquidDropDeform(velAxis, axis, false);
    applyDropTransform(main, mx, my, Math.max(8, mw), Math.max(8, mh), deform.scaleX, deform.scaleY, deform.sheenShift);

    if (deform.trailAlpha > 0.02) {
      const td = Math.min(20, Math.min(mw, mh) * 0.52);
      const tcx = tx + (mw - td) * 0.5;
      const tcy = ty + (mh - td) * 0.5;
      trail.style.width = `${td.toFixed(1)}px`;
      trail.style.height = `${td.toFixed(1)}px`;
      trail.style.opacity = deform.trailAlpha.toFixed(3);
      trail.style.transform = `translate3d(${tcx.toFixed(2)}px, ${tcy.toFixed(2)}px, 0) scale(${(deform.trailScale * (axis === 'x' ? 1.18 : 0.88)).toFixed(3)}, ${(deform.trailScale * (axis === 'y' ? 1.18 : 0.88)).toFixed(3)})`;
    } else {
      trail.style.opacity = '0';
    }

    prevRects.set(key, { x: mx, y: my, w: mw, h: mh });

    const settled =
      Math.abs(target.x - mx) < 0.25 && Math.abs(vx) < 0.6 &&
      Math.abs(target.y - my) < 0.25 && Math.abs(vy) < 0.6 &&
      Math.abs(target.w - mw) < 0.25 && Math.abs(target.h - mh) < 0.25 &&
      Math.abs(target.x - tx) < 0.4 && Math.abs(target.y - ty) < 0.4;

    if (settled) {
      applyDropTransform(main, target.x, target.y, target.w, target.h, 1, 1, 0);
      trail.style.opacity = '0';
      prevRects.set(key, target);
      activeRafs.delete(key);
      return;
    }
    activeRafs.set(key, requestAnimationFrame(step));
  };

  activeRafs.set(key, requestAnimationFrame(step));
  return { main, trail, target };
}

function bindBottomNavScrub(nav, dropHandle, onSelectTab) {
  if (!nav || !dropHandle || typeof onSelectTab !== 'function') return;
  const items = [...nav.querySelectorAll('.nav-item[data-tab]')];
  if (items.length < 2) return;

  let dragging = false;
  let startX = 0;
  let lastX = 0;
  let lastT = 0;
  let activeKey = nav.querySelector('.nav-item.active')?.dataset?.tab || '';

  nav.addEventListener('pointerdown', (e) => {
    if (e.button !== 0 && e.pointerType === 'mouse') return;
    startX = e.clientX;
    lastX = e.clientX;
    lastT = performance.now();
    dragging = false;
  }, { passive: true });

  nav.addEventListener('pointermove', (e) => {
    if (!(e.buttons & 1) && e.pointerType === 'mouse') return;
    const dx = e.clientX - startX;
    if (!dragging && Math.abs(dx) < 10) return;
    dragging = true;
    cancelContainerAnim('bottom-nav');

    const navRect = nav.getBoundingClientRect();
    const relX = Math.max(0, Math.min(navRect.width, e.clientX - navRect.left));
    const slotW = dropHandle.target.w;
    const slotH = dropHandle.target.h;
    const dropX = Math.max(4, Math.min(navRect.width - slotW - 4, relX - slotW * 0.5));
    const now = performance.now();
    const dt = Math.max(0.008, (now - lastT) / 1000);
    const vel = (e.clientX - lastX) / dt;
    lastX = e.clientX;
    lastT = now;

    const deform = computeLiquidDropDeform(vel, 'x', false);
    applyDropTransform(dropHandle.main, dropX, dropHandle.target.y, slotW, slotH, deform.scaleX, deform.scaleY, deform.sheenShift);
    prevRects.set('bottom-nav', { x: dropX, y: dropHandle.target.y, w: slotW, h: slotH });

    const idx = Math.max(0, Math.min(items.length - 1, Math.floor((relX / Math.max(1, navRect.width)) * items.length)));
    const hoveredTab = items[idx]?.dataset?.tab;
    if (hoveredTab && hoveredTab !== activeKey) {
      activeKey = hoveredTab;
      items.forEach((b) => b.classList.toggle('active', b.dataset.tab === activeKey));
    }
  }, { passive: true });

  const finishDrag = () => {
    if (!dragging) return;
    dragging = false;
    const current = nav.querySelector('.nav-item.active')?.dataset?.tab;
    if (current) onSelectTab(current);
  };
  nav.addEventListener('pointerup', finishDrag, { passive: true });
  nav.addEventListener('pointercancel', finishDrag, { passive: true });
}

export function syncLiquidNavDrops({ lowSpec = false, glass = false, liquid26 = false, onSelectTab = null } = {}) {
  if (typeof document === 'undefined' || typeof window === 'undefined') return;
  const reducedMotion = Boolean(window.matchMedia?.('(prefers-reduced-motion: reduce)')?.matches);
  if (!shouldEnableLiquidMotion({ lowSpec, reducedMotion })) {
    clearLiquidNavState();
    return;
  }
  ensureLiquidSvgFilter();

  const navVariant = liquid26 ? 'crystal' : (glass ? 'glass' : 'mono');
  const segVariant = (liquid26 || glass) ? 'seg-glass' : 'seg-solid';

  const bottomNav = document.querySelector('.bottom-nav');
  if (bottomNav) {
    const handle = mountDropOnContainer('bottom-nav', bottomNav, '.nav-item.active', 'x', navVariant);
    bindBottomNavScrub(bottomNav, handle, onSelectTab);
  }

  const sidebar = document.querySelector('.sidebar');
  if (sidebar) {
    mountDropOnContainer('sidebar', sidebar, '.side-btn.active', 'y', navVariant);
  }

  const libTabs = document.querySelector('.lib-tabs');
  if (libTabs) {
    mountDropOnContainer('lib-tabs', libTabs, '.lib-tab.active', 'x', segVariant);
  }

  document.querySelectorAll('.seg-bar').forEach((bar, i) => {
    const sig = [...bar.querySelectorAll('.seg-btn')].map((b) => b.id || b.textContent?.trim() || '').join('|');
    mountDropOnContainer(`seg-bar:${sig || i}`, bar, '.seg-btn.active', 'x', segVariant);
  });
}
