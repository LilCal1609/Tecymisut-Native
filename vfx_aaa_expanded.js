// Tecymisut Windows & Web — Expanded AAA Rigging for all 35 remaining Art Frames & 25 remaining Card VFX (v1.2.37)

export const EXPANDED_FRAME_RIGS = {
  // 1) WING_FLAP: outer left/right wings flex smoothly while inner metal ring stays 100% rigid
  ROYAL_DRAGON:      { src: './assets/frames/frame_royal_dragon.webp',      rig: 'WING_FLAP',      c0: '#1ed760', c1: '#ffd54f', extra: 'lightning' },
  VALKYRIE_WING:     { src: './assets/frames/frame_v2_12_valkyrie_wing.webp', rig: 'WING_FLAP',    c0: '#ffd54f', c1: '#ffffff', extra: 'feathers' },
  PHARAOH_SUN:       { src: './assets/frames/frame_v2_14_pharaoh_sun.webp', rig: 'WING_FLAP',      c0: '#ffd54f', c1: '#38bdf8', extra: 'suncrest' },
  ANGEL_SERAPH:      { src: './assets/frames/frame_v2_16_angel_seraph.webp', rig: 'WING_FLAP',     c0: '#ffffff', c1: '#bae6fd', extra: 'seraph' },
  SOLAR_PHOENIX:     { src: './assets/frames/frame_solar_phoenix.webp',     rig: 'WING_FLAP',      c0: '#ffd54f', c1: '#ff6d00', extra: 'embers' },
  MECHA_WING_ZERO:   { src: './assets/frames/frame_v2_24_mecha_wing_zero.webp', rig: 'WING_FLAP',  c0: '#38f9ff', c1: '#ffd54f', extra: 'mecha' },

  // 2) OUTER_WAVE: inner ring stays rigid, outer swirling fire/ink/water/smoke ripples organically
  HELLFIRE_VORTEX:   { src: './assets/frames/frame_hellfire_vortex.webp',   rig: 'OUTER_WAVE',     c0: '#ff2e93', c1: '#c084fc', extra: 'embers' },
  INK_ECLIPSE:       { src: './assets/frames/frame_ink_eclipse.webp',       rig: 'OUTER_WAVE',     c0: '#67e8f9', c1: '#ffffff', extra: 'ink' },
  SOUL_SYMPHONY:     { src: './assets/frames/frame_soul_symphony.webp',     rig: 'OUTER_WAVE',     c0: '#1ed760', c1: '#ff4d6d', extra: 'notes' },
  SYNTHWAVE_80S:     { src: './assets/frames/frame_v2_13_synthwave_80s.webp', rig: 'OUTER_WAVE',   c0: '#ff2e93', c1: '#00f5d4', extra: 'neon' },
  OCEAN_KOI:         { src: './assets/frames/frame_v2_09_ocean_koi.webp',   rig: 'OUTER_WAVE',     c0: '#ff8a00', c1: '#22d3ee', extra: 'bubbles' },
  MAGMA_TITAN:       { src: './assets/frames/frame_v2_20_magma_titan.webp', rig: 'OUTER_WAVE',     c0: '#ff5722', c1: '#ffc107', extra: 'magma' },
  SHADOW_NINJA:      { src: './assets/frames/frame_v2_22_shadow_ninja.webp', rig: 'OUTER_WAVE',    c0: '#818cf8', c1: '#e0e7ff', extra: 'shuriken' },

  // 3) CLOUD_SWAY: lower/outer clouds, lotus petals, coral fronds & leaves gently breathe & sway
  MOONLIGHT_CLOUD:   { src: './assets/frames/frame_moonlight_cloud.webp',   rig: 'CLOUD_SWAY',     c0: '#e0e7ff', c1: '#c4b5fd', extra: 'moon' },
  CORAL_MERMAID:     { src: './assets/frames/frame_v2_19_coral_mermaid.webp', rig: 'CLOUD_SWAY',   c0: '#2dd4bf', c1: '#f9a8d4', extra: 'bubbles' },
  LOTUS_LANTERN:     { src: './assets/frames/frame_v2_04_lotus_lantern.webp', rig: 'CLOUD_SWAY',   c0: '#ffb74d', c1: '#ff85b3', extra: 'lantern' },
  EMERALD_ELF:       { src: './assets/frames/frame_v2_11_emerald_elf.webp', rig: 'CLOUD_SWAY',     c0: '#10b981', c1: '#fde68a', extra: 'fireflies' },

  // 4) CRYSTAL_PULSE: outer diamond/gem facets breathe radially + 4-point prismatic glints
  CRYSTAL_PRISM:     { src: './assets/frames/frame_crystal_prism.webp',     rig: 'CRYSTAL_PULSE',  c0: '#38f9ff', c1: '#e879f9', extra: 'prism' },
  BUTTERFLY_FAIRY:   { src: './assets/frames/frame_v2_05_butterfly_fairy.webp', rig: 'CRYSTAL_PULSE', c0: '#38f9ff', c1: '#ff85b3', extra: 'fairy' },
  CHERRY_SODA:       { src: './assets/frames/frame_v2_21_cherry_soda.webp', rig: 'CRYSTAL_PULSE',  c0: '#ff4d8d', c1: '#ffe066', extra: 'fizzy' },
  AMETHYST_GEODE:    { src: './assets/frames/frame_v2_23_amethyst_geode.webp', rig: 'CRYSTAL_PULSE', c0: '#c084fc', c1: '#f5d0fe', extra: 'prism' },

  // 5) COSMIC_ORBIT: tilted outer orbital arcs breathe + orbiting comets/moons/solar corona
  COSMIC_NEBULA:     { src: './assets/frames/frame_cosmic_nebula.webp',     rig: 'COSMIC_ORBIT',   c0: '#c084fc', c1: '#38bdf8', extra: 'planets' },
  GALAXY_ASTRO:      { src: './assets/frames/frame_v2_10_galaxy_astro.webp', rig: 'COSMIC_ORBIT',  c0: '#60a5fa', c1: '#fde047', extra: 'planets' },
  CELESTIAL_ECLIPSE: { src: './assets/frames/frame_v2_25_celestial_eclipse.webp', rig: 'COSMIC_ORBIT', c0: '#ffd54f', c1: '#ff6d00', extra: 'eclipse' },

  // 6) MECHA_HUD: outer side thrusters/buttons pump cleanly + neon LEDs & scanner sweeps
  CYBER_MECHA:       { src: './assets/frames/frame_cyber_mecha.webp',       rig: 'MECHA_HUD',      c0: '#00f5d4', c1: '#ff30a8', extra: 'vents' },
  PIXEL_ARCADE:      { src: './assets/frames/frame_v2_15_pixel_arcade.webp', rig: 'MECHA_HUD',     c0: '#1ed760', c1: '#ffd54f', extra: 'pixel' },
  TOXIC_BIO:         { src: './assets/frames/frame_v2_17_toxic_bio.webp',   rig: 'MECHA_HUD',      c0: '#84cc16', c1: '#facc15', extra: 'toxic' },

  // 7) CLOCKWORK_ORBIT: outer filigree breathes + rotating clock/vinyl/arcane rune glow overlays
  CHRONO_MASTER:     { src: './assets/frames/frame_chrono_master.webp',     rig: 'CLOCKWORK_ORBIT', c0: '#ffd54f', c1: '#38bdf8', extra: 'chrono' },
  STEAMPUNK_GEAR:    { src: './assets/frames/frame_v2_08_steampunk_gear.webp', rig: 'CLOCKWORK_ORBIT', c0: '#f59e0b', c1: '#fde68a', extra: 'steam' },
  VINYL_DJ:          { src: './assets/frames/frame_v2_06_vinyl_dj.webp',    rig: 'CLOCKWORK_ORBIT', c0: '#ffd54f', c1: '#1ed760', extra: 'vinyl' },
  ARCANE_MAESTRO:    { src: './assets/frames/frame_arcane_maestro.webp',    rig: 'CLOCKWORK_ORBIT', c0: '#c084fc', c1: '#ffd54f', extra: 'arcane' },
  TAROT_MYSTIC:      { src: './assets/frames/frame_v2_18_tarot_mystic.webp', rig: 'CLOCKWORK_ORBIT', c0: '#eab308', c1: '#a855f7', extra: 'tarot' },

  // 8) CREATURE_BREATH: focal dragon/moon/rose crest pulses with glowing eyes/gems
  FROST_WYRM:        { src: './assets/frames/frame_v2_01_frost_wyrm.webp',  rig: 'CREATURE_BREATH', c0: '#7dd3fc', c1: '#e0f2fe', extra: 'wyrm' },
  BLOOD_MOON:        { src: './assets/frames/frame_blood_moon.webp',        rig: 'CREATURE_BREATH', c0: '#ff1744', c1: '#ff8a80', extra: 'bloodmoon' },
  VAMPIRE_ROSE:      { src: './assets/frames/frame_v2_07_vampire_rose.webp', rig: 'CREATURE_BREATH', c0: '#ff1744', c1: '#fda4af', extra: 'rose' },
};

export const EXPANDED_CARD_EFFECTS = new Set([
  'CARD_STARFALL_AURORA',
  'CARD_ICE_SHARDS',
  'CARD_NEON_PAWS',
  'CARD_FLOATING_LANTERNS',
  'CARD_FAIRY_POLLEN',
  'CARD_SOUND_WAVES',
  'CARD_ROSE_PETALS',
  'CARD_STEAM_SPARKS',
  'CARD_WATER_RIPPLES',
  'CARD_WARP_STARS',
  'CARD_FIREFLY_GLADE',
  'CARD_GOLDEN_FEATHERS',
  'CARD_RETRO_GRID',
  'CARD_DESERT_GOLD',
  'CARD_PIXEL_RAIN',
  'CARD_HEAVEN_RAYS',
  'CARD_ACID_BUBBLES',
  'CARD_TAROT_RUNES',
  'CARD_OCEAN_BUBBLES',
  'CARD_LAVA_FLOW',
  'CARD_FIZZY_SPARKLE',
  'CARD_SHADOW_SMOKE',
  'CARD_CRYSTAL_SHIMMER',
  'CARD_HUD_RADAR',
  'CARD_ECLIPSE_CORONA',
]);

function drawGlowingDot(ctx, x, y, r, core, mid, alpha = 1) {
  if (r <= 0.4 || alpha <= 0.01) return;
  const g = ctx.createRadialGradient(x, y, 0.3, x, y, r);
  g.addColorStop(0, core);
  g.addColorStop(0.45, mid);
  g.addColorStop(1, 'transparent');
  ctx.save();
  ctx.globalAlpha = Math.max(0, Math.min(1, alpha));
  ctx.fillStyle = g;
  ctx.beginPath();
  ctx.arc(x, y, r, 0, Math.PI * 2);
  ctx.fill();
  ctx.restore();
}

function drawPetalShape(ctx, x, y, r, rot, flipY, color) {
  ctx.save();
  ctx.translate(x, y);
  ctx.rotate(rot);
  ctx.scale(1, Math.max(0.28, Math.abs(flipY)));
  ctx.fillStyle = color;
  ctx.beginPath();
  ctx.moveTo(-r, 0);
  ctx.quadraticCurveTo(-r * 0.35, -r * 0.72, r * 0.82, -r * 0.42);
  ctx.lineTo(r * 0.54, 0);
  ctx.lineTo(r * 0.82, r * 0.42);
  ctx.quadraticCurveTo(-r * 0.35, r * 0.72, -r, 0);
  ctx.closePath();
  ctx.fill();
  ctx.restore();
}

// ---- EXPANDED 35 RIGGED AVATAR FRAMES ----
export function drawExpandedRiggedFrame(ctx, W, H, frameId, img, tSec, helpers) {
  const cfg = EXPANDED_FRAME_RIGS[frameId];
  if (!cfg || !img) return;
  const { smoothstep, drawElasticMesh, drawFourStar, drawLightningBolt } = helpers;
  const pad = W * 0.08;
  const fw = W - pad * 2;
  const fh = H - pad * 2;
  const cx = W * 0.5;
  const cy = H * 0.5;
  const pulse = 0.5 + 0.5 * Math.sin(tSec * 3.6);
  const { rig, c0, c1, extra } = cfg;

  // 1) Continuous Elastic Mesh Deformation — inner circle (dist <= 0.34) ALWAYS stays 100% rigid!
  if (rig === 'WING_FLAP') {
    const flap = Math.sin(tSec * 3.2) * 0.036 + Math.sin(tSec * 11) * 0.006;
    const spread = (0.5 + 0.5 * Math.sin(tSec * 3.2)) * 0.022;
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 10, 10, (u, v) => {
      const dx = u - 0.5;
      const w = smoothstep(0.34, 0.49, Math.abs(dx));
      return [Math.sign(dx) * spread * w, -flap * w * (0.65 + 0.35 * (0.5 - v))];
    });
  } else if (rig === 'OUTER_WAVE') {
    const isMagma = extra === 'magma';
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 10, 10, (u, v) => {
      const dx = u - 0.5;
      const dy = v - 0.5;
      const d = Math.hypot(dx, dy);
      let w = smoothstep(0.36, 0.49, d);
      if (isMagma && v < 0.25) w *= 0.25; // keep magma horns crisp
      const ox = (Math.sin(v * 16 + tSec * 6.4) * 0.018 + Math.cos(u * 14 - tSec * 4.8) * 0.008) * w;
      const oy = (Math.cos(u * 15 - tSec * 5.8) * 0.016 - 0.008) * w;
      return [ox, oy];
    });
  } else if (rig === 'CLOUD_SWAY') {
    const sway = Math.sin(tSec * 2.4) * 0.022;
    const lift = Math.cos(tSec * 2.4) * 0.014;
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 10, 10, (u, v) => {
      const d = Math.hypot(u - 0.5, v - 0.5);
      const w = smoothstep(0.35, 0.49, d) * (extra === 'moon' ? smoothstep(0.45, 0.65, v) : 1);
      return [sway * Math.sin(v * 6 + 0.5) * w, lift * w];
    });
  } else if (rig === 'CRYSTAL_PULSE') {
    const breathe = Math.sin(tSec * 3.4) * 0.024;
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 10, 10, (u, v) => {
      const dx = u - 0.5;
      const dy = v - 0.5;
      const d = Math.hypot(dx, dy) || 1;
      const w = smoothstep(0.37, 0.50, d);
      return [(dx / d) * breathe * w, (dy / d) * breathe * w];
    });
  } else if (rig === 'COSMIC_ORBIT') {
    const rock = Math.sin(tSec * 2.6) * 0.018;
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 10, 10, (u, v) => {
      const dx = u - 0.5;
      const dy = v - 0.5;
      const d = Math.hypot(dx, dy);
      const w = smoothstep(0.37, 0.50, d);
      return [-dy * rock * w * 1.4, dx * rock * w * 1.4];
    });
  } else if (rig === 'MECHA_HUD') {
    const pump = Math.pow(0.5 + 0.5 * Math.sin(tSec * 4.2), 2) * 0.024;
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 10, 10, (u, v) => {
      const dx = u - 0.5;
      const dy = v - 0.5;
      const wSide = smoothstep(0.37, 0.49, Math.abs(dx)) * (1 - smoothstep(0.26, 0.42, Math.abs(dy)));
      const wTopBot = extra === 'pixel' ? smoothstep(0.37, 0.49, Math.abs(dy)) * (1 - smoothstep(0.22, 0.36, Math.abs(dx))) : 0;
      return [Math.sign(dx) * pump * wSide, Math.sign(dy) * pump * wTopBot];
    });
  } else if (rig === 'CLOCKWORK_ORBIT') {
    const tick = Math.sin(tSec * 3.0) * 0.014;
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 10, 10, (u, v) => {
      const dx = u - 0.5;
      const dy = v - 0.5;
      const d = Math.hypot(dx, dy) || 1;
      const w = smoothstep(0.38, 0.50, d);
      return [(dx / d) * tick * w, (dy / d) * tick * w];
    });
  } else {
    // CREATURE_BREATH: frost wyrm head (top-right) or blood moon / vampire rose crest pulse
    const bob = Math.sin(tSec * 3.1) * 0.020;
    drawElasticMesh(ctx, img, pad, pad, fw, fh, 10, 10, (u, v) => {
      const d = Math.hypot(u - 0.5, v - 0.5);
      if (extra === 'wyrm') {
        const w = smoothstep(0.52, 0.70, u) * (1 - smoothstep(0.34, 0.50, v)) * smoothstep(0.32, 0.44, d);
        return [Math.sin(tSec * 5 + v * 8) * 0.014 * w, bob * w];
      }
      const w = smoothstep(0.37, 0.49, d);
      return [Math.sign(u - 0.5) * bob * 0.5 * w, bob * 0.6 * w];
    });
  }

  // 2) Additive Signature Focal VFX Overlay
  ctx.save();
  ctx.globalCompositeOperation = 'lighter';

  if (extra === 'lightning' || extra === 'mecha') {
    const tick = Math.floor(tSec * 10);
    if (Math.sin(tSec * 9) > -0.15) {
      drawLightningBolt(ctx, cx, pad + 0.12 * fh, pad + 0.12 * fw, pad + 0.34 * fh, fw * 0.07, 2, tick * 7 + 1, c0, Math.max(1.5, fw * 0.014));
      drawLightningBolt(ctx, cx, pad + 0.12 * fh, pad + 0.88 * fw, pad + 0.34 * fh, fw * 0.07, 2, tick * 11 + 3, c1, Math.max(1.5, fw * 0.014));
    }
    drawFourStar(ctx, cx, pad + 0.12 * fh, fw * (0.045 + 0.025 * pulse), '#ffffff');
    drawFourStar(ctx, cx, pad + 0.88 * fh, fw * (0.040 + 0.020 * (1 - pulse)), c0);
  } else if (extra === 'suncrest' || extra === 'seraph' || extra === 'eclipse' || extra === 'moon') {
    const gy = pad + 0.11 * fh;
    drawGlowingDot(ctx, cx, gy, fw * (0.08 + 0.03 * pulse), '#ffffff', c0, 0.78 + 0.2 * pulse);
    drawFourStar(ctx, cx, gy, fw * (0.055 + 0.030 * pulse), '#ffffff');
    for (let i = 0; i < 6; i++) {
      const ang = tSec * 0.9 + (i * Math.PI) / 3;
      const rad = fw * (0.45 + 0.03 * Math.sin(tSec * 4 + i));
      const a = 0.5 + 0.5 * Math.sin(tSec * 5 + i * 1.4);
      drawFourStar(ctx, cx + Math.cos(ang) * rad, cy + Math.sin(ang) * rad, fw * 0.028 * a, i % 2 ? c1 : c0);
    }
  } else if (extra === 'feathers' || extra === 'rose' || extra === 'bloodmoon') {
    if (extra === 'bloodmoon' || extra === 'rose') {
      drawGlowingDot(ctx, cx, pad + 0.11 * fh, fw * (0.075 + 0.025 * pulse), '#ffffff', c0, 0.72 + 0.22 * pulse);
    }
    for (let i = 0; i < 7; i++) {
      const life = (tSec * 0.42 + i / 7) % 1;
      const a = Math.sin(life * Math.PI);
      const side = i % 2 === 0 ? -1 : 1;
      const px = cx + side * fw * (0.38 + 0.10 * Math.sin(tSec * 2 + i)) - life * fw * 0.10;
      const py = pad + (0.16 + life * 0.74) * fh;
      drawPetalShape(ctx, px, py, fw * 0.030, tSec * 2 + i, Math.cos(tSec * 3.2 + i), i % 2 ? c0 : c1);
      ctx.globalAlpha = a * 0.9;
    }
  } else if (extra === 'prism' || extra === 'fairy' || extra === 'fizzy') {
    const pts = [[0.5, 0.08], [0.92, 0.5], [0.5, 0.92], [0.08, 0.5]];
    pts.forEach(([px, py], idx) => {
      const p = 0.4 + 0.6 * Math.sin(tSec * 4.5 + idx * 1.57);
      drawFourStar(ctx, pad + px * fw, pad + py * fh, fw * (0.038 + 0.028 * p), idx % 2 ? c1 : '#ffffff');
    });
    for (let i = 0; i < 8; i++) {
      const life = (tSec * 0.75 + i / 8) % 1;
      const a = Math.sin(life * Math.PI);
      const ang = (i / 8) * Math.PI * 2 + tSec * 0.8;
      const rad = fw * (0.43 + life * 0.09);
      ctx.globalAlpha = a * 0.85;
      ctx.fillStyle = i % 2 ? c0 : c1;
      ctx.beginPath();
      ctx.arc(cx + Math.cos(ang) * rad, cy + Math.sin(ang) * rad - (extra === 'fizzy' ? life * fh * 0.10 : 0), fw * 0.015 * a, 0, Math.PI * 2);
      ctx.fill();
    }
  } else if (extra === 'planets' || extra === 'chrono' || extra === 'vinyl' || extra === 'arcane' || extra === 'tarot') {
    // Twin orbiting celestial/arcane comets along outer rim
    for (let k = 0; k < 2; k++) {
      const ang = tSec * (k === 0 ? 2.1 : -1.5) + k * Math.PI;
      const rx = fw * 0.47;
      const ry = fh * (extra === 'planets' ? 0.41 : 0.47);
      const ox = cx + Math.cos(ang) * rx;
      const oy = cy + Math.sin(ang) * ry;
      drawGlowingDot(ctx, ox, oy, fw * 0.055, '#ffffff', k === 0 ? c0 : c1, 0.9);
      drawFourStar(ctx, ox, oy, fw * 0.045, '#ffffff');
    }
    if (extra === 'chrono') {
      drawGlowingDot(ctx, cx, pad + 0.11 * fh, fw * (0.065 + 0.02 * pulse), '#ffffff', c1, 0.85);
    }
  } else if (extra === 'vents' || extra === 'pixel' || extra === 'toxic') {
    const a = 0.55 + 0.45 * Math.sin(tSec * 7.5);
    for (const [lx, ly, col] of [[0.08, 0.5, c0], [0.92, 0.5, c1], [0.5, 0.08, c0], [0.5, 0.92, c1]]) {
      drawGlowingDot(ctx, pad + lx * fw, pad + ly * fh, fw * 0.055, '#ffffff', col, a * 0.85);
    }
    // Scanning neon arc
    ctx.strokeStyle = c0;
    ctx.lineWidth = Math.max(1.5, fw * 0.016);
    ctx.globalAlpha = 0.72;
    ctx.beginPath();
    ctx.arc(cx, cy, fw * 0.46, tSec * 2.4, tSec * 2.4 + 0.85);
    ctx.stroke();
  } else if (extra === 'wyrm') {
    const ex = pad + 0.76 * fw;
    const ey = pad + 0.25 * fh;
    drawGlowingDot(ctx, ex, ey, fw * (0.075 + 0.025 * pulse), '#ffffff', '#38f9ff', 0.9);
    for (let i = 0; i < 6; i++) {
      const life = (tSec * 0.7 + i / 6) % 1;
      const a = Math.sin(life * Math.PI);
      const px = pad + (0.60 + 0.28 * Math.sin(i * 2.3 + tSec)) * fw;
      const py = pad + (0.42 - life * 0.36) * fh;
      drawFourStar(ctx, px, py, fw * 0.032 * a, i % 2 ? '#ffffff' : c0);
    }
  } else {
    // Rising embers / bubbles / fireflies / ink / notes / shurikens / steam around outer perimeter
    for (let i = 0; i < 10; i++) {
      const life = (tSec * 0.75 + i / 10) % 1;
      const a = Math.sin(life * Math.PI);
      const ang = (i / 10) * Math.PI * 2 + tSec * 0.55;
      const rad = fw * (0.44 + 0.04 * Math.sin(tSec * 5 + i));
      const fx = cx + Math.cos(ang) * rad;
      const fy = cy + Math.sin(ang) * rad - life * fh * 0.09;
      if (extra === 'shuriken' || extra === 'notes' || extra === 'fireflies') {
        drawFourStar(ctx, fx, fy, fw * 0.032 * a, i % 2 ? c0 : c1);
      } else {
        ctx.globalAlpha = a * 0.88;
        ctx.fillStyle = i % 2 === 0 ? c0 : c1;
        ctx.beginPath();
        ctx.arc(fx, fy, fw * (0.014 + (i % 3) * 0.005) * a, 0, Math.PI * 2);
        ctx.fill();
      }
    }
  }

  ctx.restore();
}

// ---- EXPANDED 25 AAA MULTI-LAYER PROFILE CARD VFX (logical CSS px, DPI-independent!) ----
export function drawExpandedAaaCard(ctx, W, H, effectId, tSec, helpers) {
  const { drawFourStar } = helpers;
  ctx.clearRect(0, 0, W, H);
  ctx.save();
  const s = Math.max(0.75, Math.min(1.45, H / 196));
  const pulse = 0.5 + 0.5 * Math.sin(tSec * 3.4);

  const fillRadial = (rx, ry, rad, cInner, cMid) => {
    const g = ctx.createRadialGradient(rx, ry, 4, rx, ry, rad);
    g.addColorStop(0, cInner);
    if (cMid) g.addColorStop(0.55, cMid);
    g.addColorStop(1, 'transparent');
    ctx.fillStyle = g;
    ctx.fillRect(0, 0, W, H);
  };

  if (effectId === 'CARD_STARFALL_AURORA') {
    fillRadial(W * 0.75, H * 0.18, Math.max(W * 0.7, H), `rgba(56,249,255,${0.26 + 0.08 * pulse})`, 'rgba(139,92,246,0.20)');
    ctx.globalCompositeOperation = 'lighter';
    // 2 flowing northern lights ribbons
    for (let r = 0; r < 2; r++) {
      ctx.beginPath();
      const baseY = H * (0.28 + r * 0.24);
      ctx.moveTo(0, baseY);
      for (let x = 0; x <= W; x += Math.max(10, W / 28)) {
        const nx = x / W;
        const y = baseY + Math.sin(nx * 6 + tSec * (1.8 + r * 0.6) + r) * H * 0.14;
        ctx.lineTo(x, y);
      }
      ctx.strokeStyle = r === 0 ? 'rgba(56,249,255,0.34)' : 'rgba(192,132,252,0.32)';
      ctx.lineWidth = 26 * s;
      ctx.lineCap = 'round';
      ctx.stroke();
    }
    // 7 diagonal shooting stars
    for (let i = 0; i < 7; i++) {
      const life = (tSec * 0.52 + i * 0.19) % 1;
      const a = Math.sin(life * Math.PI);
      const sx = W * (0.25 + ((i * 37) % 75) / 100);
      const sy = -10 * s;
      const px = sx - life * W * 0.42;
      const py = sy + life * H * 1.15;
      const grad = ctx.createLinearGradient(px + 42 * s, py - 24 * s, px, py);
      grad.addColorStop(0, 'transparent');
      grad.addColorStop(0.7, i % 2 ? `rgba(56,249,255,${a * 0.85})` : `rgba(192,132,252,${a * 0.85})`);
      grad.addColorStop(1, `rgba(255,255,255,${a})`);
      ctx.strokeStyle = grad;
      ctx.lineWidth = 2.4 * s;
      ctx.beginPath();
      ctx.moveTo(px + 42 * s, py - 24 * s);
      ctx.lineTo(px, py);
      ctx.stroke();
      drawFourStar(ctx, px, py, 6.5 * s * a, '#ffffff');
    }
  } else if (effectId === 'CARD_ICE_SHARDS') {
    fillRadial(W * 0.82, H * 0.22, Math.max(W * 0.65, H), `rgba(125,211,252,${0.34 + 0.08 * pulse})`, 'rgba(14,165,233,0.18)');
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 18; i++) {
      const life = (tSec * 0.45 + i / 18) % 1;
      const a = Math.sin(life * Math.PI);
      const x = W * (0.1 + ((i * 47) % 90) / 100) - life * W * 0.25;
      const y = -12 * s + life * (H + 24 * s);
      const len = (14 + (i % 4) * 6) * s;
      ctx.save();
      ctx.translate(x, y);
      ctx.rotate(-0.45 + Math.sin(tSec + i) * 0.15);
      ctx.fillStyle = i % 2 ? `rgba(224,242,254,${a * 0.88})` : `rgba(56,189,248,${a * 0.82})`;
      ctx.beginPath();
      ctx.moveTo(0, -len * 0.5);
      ctx.lineTo(len * 0.22, 0);
      ctx.lineTo(0, len * 0.5);
      ctx.lineTo(-len * 0.22, 0);
      ctx.closePath();
      ctx.fill();
      ctx.restore();
    }
  } else if (effectId === 'CARD_NEON_PAWS') {
    fillRadial(W * 0.8, H * 0.3, Math.max(W * 0.6, H), `rgba(255,77,202,${0.30 + 0.08 * pulse})`, 'rgba(0,245,212,0.16)');
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 10; i++) {
      const life = (tSec * 0.34 + i / 10) % 1;
      const a = Math.sin(life * Math.PI);
      const px = W * (0.12 + ((i * 23) % 78) / 100);
      const py = H * (0.20 + ((i * 37) % 64) / 100);
      const col = i % 2 === 0 ? `rgba(255,77,202,${a * 0.85})` : `rgba(0,245,212,${a * 0.85})`;
      const r = 7.5 * s;
      ctx.save();
      ctx.translate(px, py);
      ctx.rotate((i % 2 ? -0.35 : 0.35));
      ctx.fillStyle = col;
      // Main pad
      ctx.beginPath();
      ctx.ellipse(0, r * 0.45, r * 0.95, r * 0.72, 0, 0, Math.PI * 2);
      ctx.fill();
      // 4 toe beans
      for (const [tx, ty] of [[-0.95, -0.3], [-0.35, -0.78], [0.35, -0.78], [0.95, -0.3]]) {
        ctx.beginPath();
        ctx.ellipse(tx * r, ty * r, r * 0.34, r * 0.42, 0, 0, Math.PI * 2);
        ctx.fill();
      }
      ctx.restore();
    }
  } else if (effectId === 'CARD_FLOATING_LANTERNS') {
    fillRadial(W * 0.78, H * 0.75, Math.max(W * 0.65, H), `rgba(255,183,77,${0.34 + 0.1 * pulse})`, 'rgba(180,83,9,0.20)');
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 14; i++) {
      const life = (tSec * 0.22 + i / 14) % 1;
      const a = Math.sin(life * Math.PI);
      const x = W * (0.08 + ((i * 41) % 86) / 100) + Math.sin(tSec * 1.6 + i) * 14 * s;
      const y = H + 16 * s - life * (H + 34 * s);
      const lw = (9 + (i % 3) * 3) * s;
      const lh = lw * 1.25;
      drawGlowingDot(ctx, x, y, lw * 2.2, `rgba(255,235,170,${a * 0.65})`, `rgba(255,138,0,${a * 0.35})`, 1);
      ctx.fillStyle = `rgba(255,176,64,${a * 0.92})`;
      ctx.beginPath();
      ctx.moveTo(x - lw * 0.5, y - lh * 0.5);
      ctx.lineTo(x + lw * 0.5, y - lh * 0.5);
      ctx.lineTo(x + lw * 0.36, y + lh * 0.5);
      ctx.lineTo(x - lw * 0.36, y + lh * 0.5);
      ctx.closePath();
      ctx.fill();
      ctx.fillStyle = `rgba(255,250,220,${a})`;
      ctx.beginPath();
      ctx.arc(x, y + lh * 0.2, lw * 0.22, 0, Math.PI * 2);
      ctx.fill();
    }
  } else if (effectId === 'CARD_FAIRY_POLLEN') {
    fillRadial(W * 0.72, H * 0.35, Math.max(W * 0.65, H), `rgba(232,121,249,${0.30 + 0.08 * pulse})`, 'rgba(56,249,255,0.18)');
    ctx.globalCompositeOperation = 'lighter';
    // Glowing fairy ribbon wave
    ctx.beginPath();
    for (let x = 0; x <= W; x += 12) {
      const y = H * 0.52 + Math.sin((x / W) * 9 - tSec * 2.4) * H * 0.24;
      if (x === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y);
    }
    ctx.strokeStyle = 'rgba(232,121,249,0.28)';
    ctx.lineWidth = 14 * s;
    ctx.stroke();
    // 22 glowing pollen motes + 5 mini fluttering butterflies
    for (let i = 0; i < 22; i++) {
      const life = (tSec * 0.32 + i / 22) % 1;
      const a = Math.sin(life * Math.PI);
      const x = (life * W * 1.1 - W * 0.05 + (i * 53) % W) % W;
      const y = H * 0.5 + Math.sin((x / W) * 9 - tSec * 2.4 + i * 0.3) * H * 0.28 + Math.cos(tSec * 3 + i) * 10 * s;
      drawFourStar(ctx, x, y, (4 + (i % 3) * 2.2) * s * a, i % 3 === 0 ? '#ffe082' : i % 2 ? '#38f9ff' : '#e879f9');
    }
  } else if (effectId === 'CARD_SOUND_WAVES') {
    fillRadial(W * 0.5, H * 0.95, Math.max(W * 0.65, H), `rgba(30,215,96,${0.28 + 0.08 * pulse})`, 'rgba(56,189,248,0.18)');
    ctx.globalCompositeOperation = 'lighter';
    const bars = W > 460 ? 32 : 20;
    const bw = (W / bars) * 0.62;
    const gap = W / bars;
    for (let i = 0; i < bars; i++) {
      const lvl = 0.20 + 0.75 * Math.pow(0.5 + 0.5 * Math.sin(tSec * 5.2 + i * 0.55) * Math.cos(tSec * 3.1 - i * 0.28), 1.2);
      const bh = Math.max(8 * s, H * 0.56 * lvl);
      const x = i * gap + (gap - bw) * 0.5;
      const g = ctx.createLinearGradient(0, H - bh, 0, H);
      g.addColorStop(0, i % 3 === 0 ? '#ffd54f' : i % 2 ? '#38bdf8' : '#1ed760');
      g.addColorStop(1, 'rgba(30,215,96,0.22)');
      ctx.fillStyle = g;
      ctx.fillRect(x, H - bh, bw, bh);
      // Peak cap
      ctx.fillStyle = '#ffffff';
      ctx.fillRect(x, H - bh - 3.5 * s, bw, 2.2 * s);
    }
  } else if (effectId === 'CARD_ROSE_PETALS') {
    fillRadial(W * 0.80, H * 0.26, Math.max(W * 0.65, H), `rgba(255,23,68,${0.36 + 0.08 * pulse})`, 'rgba(136,19,55,0.24)');
    for (let i = 0; i < 24; i++) {
      const life = (tSec * 0.26 + i / 24) % 1;
      const a = Math.sin(life * Math.PI);
      const sx = W * (0.15 + ((i * 43) % 90) / 100);
      const px = sx - life * W * 0.36 + Math.sin(tSec * 2.2 + i) * 14 * s;
      const py = -10 * s + life * (H + 20 * s);
      const col = i % 3 === 0 ? `rgba(253,164,175,${a * 0.92})` : `rgba(225,29,72,${a * 0.95})`;
      drawPetalShape(ctx, px, py, (6.5 + (i % 3) * 1.8) * s, tSec * 2.1 + i, Math.cos(tSec * 3 + i), col);
    }
  } else if (effectId === 'CARD_STEAM_SPARKS') {
    fillRadial(W * 0.72, H * 0.85, Math.max(W * 0.65, H), `rgba(245,158,11,${0.32 + 0.08 * pulse})`, 'rgba(120,53,15,0.22)');
    // Warm rising steam clouds
    for (let i = 0; i < 8; i++) {
      const life = (tSec * 0.24 + i / 8) % 1;
      const a = Math.sin(life * Math.PI) * 0.22;
      const x = W * (0.12 + ((i * 29) % 78) / 100) + Math.sin(tSec + i) * 16 * s;
      const y = H + 20 * s - life * (H + 40 * s);
      drawGlowingDot(ctx, x, y, (34 + (i % 3) * 14) * s, `rgba(226,232,240,${a})`, `rgba(148,163,184,${a * 0.5})`, 1);
    }
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 24; i++) {
      const life = (tSec * 0.62 + i * 0.13) % 1;
      const a = Math.sin(life * Math.PI);
      const x = W * (0.08 + ((i * 53) % 86) / 100) + Math.sin(life * 9 + i) * 20 * s;
      const y = H - life * H * 1.05;
      ctx.strokeStyle = i % 2 ? `rgba(253,230,138,${a})` : `rgba(245,158,11,${a * 0.9})`;
      ctx.lineWidth = 2.0 * s;
      ctx.beginPath();
      ctx.moveTo(x, y);
      ctx.lineTo(x - 5 * s, y + 9 * s);
      ctx.stroke();
    }
  } else if (effectId === 'CARD_WATER_RIPPLES') {
    fillRadial(W * 0.75, H * 0.45, Math.max(W * 0.68, H), `rgba(34,211,238,${0.30 + 0.08 * pulse})`, 'rgba(14,116,144,0.20)');
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 6; i++) {
      const life = (tSec * 0.34 + i / 6) % 1;
      const a = (1 - life) * Math.min(1, life * 4);
      const rx = W * (0.20 + ((i * 31) % 68) / 100);
      const ry = H * (0.28 + ((i * 23) % 52) / 100);
      const rad = (12 + life * 74) * s;
      ctx.strokeStyle = `rgba(103,232,249,${a * 0.65})`;
      ctx.lineWidth = (2.4 * (1 - life * 0.5)) * s;
      ctx.beginPath();
      ctx.ellipse(rx, ry, rad, rad * 0.52, 0, 0, Math.PI * 2);
      ctx.stroke();
    }
    for (let i = 0; i < 10; i++) {
      const life = (tSec * 0.22 + i / 10) % 1;
      const a = Math.sin(life * Math.PI);
      drawPetalShape(ctx, W * (0.1 + ((i * 43) % 82) / 100) + life * 32 * s, H * (0.2 + ((i * 29) % 66) / 100), 5.5 * s, tSec + i, 0.85, i % 2 ? `rgba(255,183,77,${a * 0.9})` : `rgba(255,214,230,${a * 0.9})`);
    }
  } else if (effectId === 'CARD_WARP_STARS') {
    fillRadial(W * 0.5, H * 0.5, Math.max(W * 0.65, H), `rgba(96,165,250,${0.26 + 0.08 * pulse})`, 'rgba(126,34,206,0.22)');
    ctx.globalCompositeOperation = 'lighter';
    const cx = W * 0.58;
    const cy = H * 0.5;
    const maxR = Math.hypot(W, H) * 0.65;
    for (let i = 0; i < 34; i++) {
      const life = (tSec * 0.72 + i / 34) % 1;
      const ang = (i * 2.39996) + (i % 3) * 0.1;
      const r0 = Math.pow(life, 2.2) * maxR;
      const r1 = Math.pow(Math.min(1, life + 0.14), 2.2) * maxR;
      const a = Math.sin(life * Math.PI);
      ctx.strokeStyle = i % 3 === 0 ? `rgba(255,255,255,${a})` : i % 2 ? `rgba(96,165,250,${a * 0.9})` : `rgba(192,132,252,${a * 0.9})`;
      ctx.lineWidth = (1.2 + life * 2.2) * s;
      ctx.lineCap = 'round';
      ctx.beginPath();
      ctx.moveTo(cx + Math.cos(ang) * r0, cy + Math.sin(ang) * r0);
      ctx.lineTo(cx + Math.cos(ang) * r1, cy + Math.sin(ang) * r1);
      ctx.stroke();
    }
  } else if (effectId === 'CARD_FIREFLY_GLADE') {
    fillRadial(W * 0.78, H * 0.68, Math.max(W * 0.68, H), `rgba(16,185,129,${0.32 + 0.08 * pulse})`, 'rgba(6,78,59,0.22)');
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 22; i++) {
      const phase = tSec * (0.9 + (i % 4) * 0.25) + i * 1.7;
      const blink = Math.pow(0.5 + 0.5 * Math.sin(phase * 1.9), 2.0);
      const bx = W * (0.06 + ((i * 47) % 88) / 100);
      const by = H * (0.14 + ((i * 31) % 74) / 100);
      const x = bx + Math.sin(phase) * 24 * s;
      const y = by + Math.sin(phase * 2) * 12 * s;
      const rad = (9 + (i % 3) * 5) * s * (0.5 + 0.6 * blink);
      drawGlowingDot(ctx, x, y, rad, '#ffffff', i % 2 ? '#fde047' : '#6ee7b7', 0.25 + 0.75 * blink);
    }
  } else if (effectId === 'CARD_GOLDEN_FEATHERS') {
    fillRadial(W * 0.78, H * 0.16, Math.max(W * 0.68, H), `rgba(255,213,79,${0.34 + 0.10 * pulse})`, 'rgba(180,83,9,0.20)');
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 16; i++) {
      const life = (tSec * 0.24 + i / 16) % 1;
      const a = Math.sin(life * Math.PI);
      const x = W * (0.10 + ((i * 41) % 86) / 100) + Math.sin(tSec * 2 + i) * 22 * s;
      const y = -12 * s + life * (H + 24 * s);
      const fl = (13 + (i % 3) * 4) * s;
      ctx.save();
      ctx.translate(x, y);
      ctx.rotate(-0.4 + Math.sin(tSec * 2.2 + i) * 0.45);
      ctx.fillStyle = i % 2 ? `rgba(255,248,220,${a * 0.92})` : `rgba(255,213,79,${a * 0.90})`;
      ctx.beginPath();
      ctx.ellipse(0, 0, fl, fl * 0.28, 0, 0, Math.PI * 2);
      ctx.fill();
      ctx.strokeStyle = `rgba(255,255,255,${a * 0.85})`;
      ctx.lineWidth = 1.1 * s;
      ctx.beginPath();
      ctx.moveTo(-fl * 0.95, 0);
      ctx.lineTo(fl * 0.95, 0);
      ctx.stroke();
      ctx.restore();
    }
  } else if (effectId === 'CARD_RETRO_GRID') {
    fillRadial(W * 0.78, H * 0.36, Math.max(W * 0.55, H), 'rgba(255,46,147,0.34)', 'rgba(123,44,191,0.22)');
    // Striped 80s sunset sun on right
    const sunX = W * 0.80;
    const sunY = H * 0.44;
    const sunR = H * 0.32;
    ctx.save();
    ctx.beginPath();
    ctx.arc(sunX, sunY, sunR, 0, Math.PI * 2);
    ctx.clip();
    const sg = ctx.createLinearGradient(0, sunY - sunR, 0, sunY + sunR);
    sg.addColorStop(0, '#ffe066');
    sg.addColorStop(0.5, '#ff4d8d');
    sg.addColorStop(1, '#7b2cbf');
    ctx.fillStyle = sg;
    ctx.fillRect(sunX - sunR, sunY - sunR, sunR * 2, sunR * 2);
    ctx.fillStyle = 'rgba(12,10,22,0.72)';
    for (let k = 0; k < 5; k++) {
      const sy = sunY + sunR * (0.1 + k * 0.19);
      ctx.fillRect(sunX - sunR, sy, sunR * 2, (2 + k * 1.2) * s);
    }
    ctx.restore();

    ctx.globalCompositeOperation = 'lighter';
    const horiz = H * 0.54;
    ctx.strokeStyle = 'rgba(0,245,212,0.55)';
    ctx.lineWidth = 1.4 * s;
    // Perspective horizontal scrolling lines
    for (let r = 0; r < 7; r++) {
      const p = ((r / 7) + (tSec * 0.35)) % 1;
      const y = horiz + Math.pow(p, 1.8) * (H - horiz);
      ctx.globalAlpha = 0.25 + 0.65 * p;
      ctx.beginPath();
      ctx.moveTo(0, y);
      ctx.lineTo(W, y);
      ctx.stroke();
    }
    // Perspective vanishing lines
    ctx.strokeStyle = 'rgba(255,46,147,0.48)';
    ctx.globalAlpha = 0.7;
    for (let c = -6; c <= 6; c++) {
      ctx.beginPath();
      ctx.moveTo(W * 0.5 + c * W * 0.06, horiz);
      ctx.lineTo(W * 0.5 + c * W * 0.22, H);
      ctx.stroke();
    }
  } else if (effectId === 'CARD_DESERT_GOLD') {
    fillRadial(W * 0.78, H * 0.5, Math.max(W * 0.7, H), `rgba(255,213,79,${0.30 + 0.08 * pulse})`, 'rgba(180,83,9,0.24)');
    ctx.globalCompositeOperation = 'lighter';
    // Sweeping sand ribbons
    for (let r = 0; r < 3; r++) {
      ctx.beginPath();
      const yBase = H * (0.26 + r * 0.26);
      for (let x = 0; x <= W; x += 14) {
        const y = yBase + Math.sin((x / W) * 8 - tSec * (3.2 + r * 0.7) + r) * 14 * s;
        if (x === 0) ctx.moveTo(x, y); else ctx.lineTo(x, y);
      }
      ctx.strokeStyle = r === 1 ? 'rgba(255,248,220,0.22)' : 'rgba(255,213,79,0.24)';
      ctx.lineWidth = 10 * s;
      ctx.stroke();
    }
    for (let i = 0; i < 28; i++) {
      const life = (tSec * 0.55 + i / 28) % 1;
      const a = Math.sin(life * Math.PI);
      const x = -10 * s + life * (W + 20 * s);
      const y = H * (0.08 + ((i * 37) % 86) / 100) + Math.sin(tSec * 4 + i) * 8 * s;
      ctx.fillStyle = i % 3 === 0 ? `rgba(255,248,220,${a})` : `rgba(255,213,79,${a * 0.9})`;
      ctx.beginPath();
      ctx.arc(x, y, (1.8 + (i % 3) * 1.1) * s, 0, Math.PI * 2);
      ctx.fill();
    }
  } else if (effectId === 'CARD_PIXEL_RAIN') {
    fillRadial(W * 0.80, H * 0.25, Math.max(W * 0.65, H), `rgba(30,215,96,${0.26 + 0.08 * pulse})`, 'rgba(56,189,248,0.16)');
    ctx.globalCompositeOperation = 'lighter';
    const palette = ['#1ed760', '#ffd54f', '#38bdf8', '#ff4d6d'];
    for (let i = 0; i < 26; i++) {
      const life = (tSec * (0.36 + (i % 3) * 0.12) + i / 26) % 1;
      const a = Math.sin(life * Math.PI);
      const sz = (6 + (i % 3) * 3) * s;
      const x = Math.floor((((i * 43) % 94) / 100 * W) / sz) * sz;
      const y = Math.floor((-sz + life * (H + sz * 2)) / (sz * 0.5)) * (sz * 0.5);
      ctx.globalAlpha = a * 0.92;
      ctx.fillStyle = palette[i % palette.length];
      ctx.fillRect(x, y, sz, sz);
      if (i % 4 === 0) {
        ctx.fillStyle = '#ffffff';
        ctx.fillRect(x + sz * 0.25, y + sz * 0.25, sz * 0.5, sz * 0.5);
      }
    }
  } else if (effectId === 'CARD_HEAVEN_RAYS') {
    fillRadial(W * 0.82, H * 0.06, Math.max(W * 0.72, H * 1.1), `rgba(255,248,220,${0.36 + 0.10 * pulse})`, 'rgba(186,230,253,0.20)');
    ctx.globalCompositeOperation = 'lighter';
    for (let r = 0; r < 4; r++) {
      const sway = Math.sin(tSec * 1.4 + r * 1.1) * 18 * s;
      const topX = W * (0.48 + r * 0.16) + sway;
      const botX = topX - H * 0.68;
      const rg = ctx.createLinearGradient(topX, 0, botX, H);
      rg.addColorStop(0, `rgba(255,250,230,${0.26 + 0.08 * Math.sin(tSec * 2 + r)})`);
      rg.addColorStop(1, 'transparent');
      ctx.fillStyle = rg;
      ctx.beginPath();
      ctx.moveTo(topX - 18 * s, 0);
      ctx.lineTo(topX + 18 * s, 0);
      ctx.lineTo(botX + 42 * s, H);
      ctx.lineTo(botX - 42 * s, H);
      ctx.closePath();
      ctx.fill();
    }
    for (let i = 0; i < 20; i++) {
      const life = (tSec * 0.30 + i / 20) % 1;
      const a = Math.sin(life * Math.PI);
      const x = W * (0.12 + ((i * 47) % 82) / 100) + Math.sin(tSec * 2 + i) * 10 * s;
      const y = H + 8 * s - life * (H + 16 * s);
      drawFourStar(ctx, x, y, (4 + (i % 3) * 2.2) * s * a, i % 2 ? '#fff59d' : '#ffffff');
    }
  } else if (effectId === 'CARD_ACID_BUBBLES') {
    const g = ctx.createLinearGradient(0, H * 0.4, 0, H);
    g.addColorStop(0, 'transparent');
    g.addColorStop(1, `rgba(132,204,22,${0.38 + 0.10 * pulse})`);
    ctx.fillStyle = g;
    ctx.fillRect(0, 0, W, H);
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 20; i++) {
      const life = (tSec * (0.32 + (i % 3) * 0.10) + i / 20) % 1;
      const a = Math.sin(life * Math.PI);
      const x = W * (0.06 + ((i * 53) % 88) / 100) + Math.sin(tSec * 3 + i) * 10 * s;
      const y = H + 10 * s - life * (H + 22 * s);
      const r = (5 + (i % 4) * 3.2) * s * (0.65 + 0.45 * life);
      ctx.strokeStyle = i % 3 === 0 ? `rgba(250,204,21,${a * 0.9})` : `rgba(132,204,22,${a * 0.92})`;
      ctx.lineWidth = 1.8 * s;
      ctx.beginPath();
      ctx.arc(x, y, r, 0, Math.PI * 2);
      ctx.stroke();
      ctx.fillStyle = `rgba(163,230,53,${a * 0.24})`;
      ctx.fill();
      ctx.fillStyle = `rgba(255,255,255,${a * 0.8})`;
      ctx.beginPath();
      ctx.arc(x - r * 0.32, y - r * 0.32, r * 0.22, 0, Math.PI * 2);
      ctx.fill();
    }
  } else if (effectId === 'CARD_TAROT_RUNES') {
    fillRadial(W * 0.80, H * 0.48, Math.max(W * 0.62, H), `rgba(168,85,247,${0.32 + 0.08 * pulse})`, 'rgba(234,179,8,0.18)');
    ctx.globalCompositeOperation = 'lighter';
    const rx = W * 0.82;
    const ry = H * 0.50;
    const rr = H * 0.38;
    ctx.save();
    ctx.translate(rx, ry);
    ctx.rotate(tSec * 0.65);
    ctx.strokeStyle = 'rgba(234,179,8,0.52)';
    ctx.lineWidth = 1.6 * s;
    ctx.beginPath();
    ctx.arc(0, 0, rr, 0, Math.PI * 2);
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(0, 0, rr * 0.68, 0, Math.PI * 2);
    ctx.stroke();
    // 6-point mystic hexagram
    for (let k = 0; k < 2; k++) {
      ctx.beginPath();
      for (let v = 0; v < 3; v++) {
        const a = (v * 2 * Math.PI) / 3 + (k * Math.PI) / 3;
        const vx = Math.cos(a) * rr * 0.96;
        const vy = Math.sin(a) * rr * 0.96;
        if (v === 0) ctx.moveTo(vx, vy); else ctx.lineTo(vx, vy);
      }
      ctx.closePath();
      ctx.strokeStyle = k === 0 ? 'rgba(254,240,138,0.48)' : 'rgba(192,132,252,0.45)';
      ctx.stroke();
    }
    ctx.restore();
    for (let i = 0; i < 14; i++) {
      const life = (tSec * 0.28 + i / 14) % 1;
      const a = Math.sin(life * Math.PI);
      drawFourStar(ctx, W * (0.12 + ((i * 59) % 82) / 100), H * (0.15 + ((i * 37) % 72) / 100), (5 + (i % 3) * 2.5) * s * a, i % 2 ? '#fef08a' : '#c084fc');
    }
  } else if (effectId === 'CARD_OCEAN_BUBBLES') {
    fillRadial(W * 0.78, H * 0.18, Math.max(W * 0.68, H), `rgba(45,212,191,${0.32 + 0.08 * pulse})`, 'rgba(14,116,144,0.22)');
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 22; i++) {
      const life = (tSec * (0.24 + (i % 4) * 0.06) + i / 22) % 1;
      const a = Math.sin(life * Math.PI);
      const x = W * (0.06 + ((i * 47) % 88) / 100) + Math.sin(tSec * 2.4 + i) * 14 * s;
      const y = H + 12 * s - life * (H + 24 * s);
      const r = (4.5 + (i % 4) * 3.0) * s;
      ctx.strokeStyle = i % 3 === 0 ? `rgba(249,168,212,${a * 0.85})` : `rgba(186,230,253,${a * 0.90})`;
      ctx.lineWidth = 1.6 * s;
      ctx.beginPath();
      ctx.arc(x, y, r, 0, Math.PI * 2);
      ctx.stroke();
      ctx.fillStyle = `rgba(45,212,191,${a * 0.18})`;
      ctx.fill();
      ctx.fillStyle = `rgba(255,255,255,${a * 0.85})`;
      ctx.beginPath();
      ctx.arc(x - r * 0.3, y - r * 0.3, r * 0.24, 0, Math.PI * 2);
      ctx.fill();
    }
  } else if (effectId === 'CARD_LAVA_FLOW') {
    const g = ctx.createLinearGradient(0, H * 0.35, 0, H);
    g.addColorStop(0, 'transparent');
    g.addColorStop(0.6, `rgba(213,0,0,${0.28 + 0.10 * pulse})`);
    g.addColorStop(1, `rgba(255,109,0,${0.60 + 0.14 * pulse})`);
    ctx.fillStyle = g;
    ctx.fillRect(0, 0, W, H);
    ctx.globalCompositeOperation = 'lighter';
    // Molten lava wave river at bottom
    ctx.beginPath();
    ctx.moveTo(0, H);
    for (let x = 0; x <= W; x += Math.max(8, W / 40)) {
      const nx = x / W;
      const fh = H * 0.20 + Math.sin(nx * 10 + tSec * 3.0) * H * 0.06 + Math.cos(nx * 21 - tSec * 4.5) * H * 0.035;
      ctx.lineTo(x, H - fh);
    }
    ctx.lineTo(W, H);
    ctx.closePath();
    const lg = ctx.createLinearGradient(0, H * 0.65, 0, H);
    lg.addColorStop(0, 'rgba(255,171,0,0.72)');
    lg.addColorStop(1, 'rgba(213,0,0,0.85)');
    ctx.fillStyle = lg;
    ctx.fill();
    for (let i = 0; i < 20; i++) {
      const life = (tSec * 0.55 + i / 20) % 1;
      const a = Math.sin(life * Math.PI);
      const x = W * (0.08 + ((i * 53) % 86) / 100) + Math.sin(life * 6 + i) * 12 * s;
      const y = H - Math.sin(life * Math.PI) * H * (0.35 + (i % 3) * 0.20);
      drawGlowingDot(ctx, x, y, (5 + (i % 3) * 2.5) * s * a, '#fff8dc', '#ff5722', a);
    }
  } else if (effectId === 'CARD_FIZZY_SPARKLE') {
    fillRadial(W * 0.80, H * 0.24, Math.max(W * 0.65, H), `rgba(255,77,141,${0.36 + 0.08 * pulse})`, 'rgba(255,224,102,0.18)');
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 30; i++) {
      const life = (tSec * (0.58 + (i % 4) * 0.14) + i / 30) % 1;
      const a = Math.sin(life * Math.PI);
      const x = W * (0.06 + ((i * 37) % 88) / 100) + Math.sin(tSec * 5 + i) * 8 * s;
      const y = H + 8 * s - life * (H + 16 * s);
      if (i % 4 === 0) {
        drawFourStar(ctx, x, y, (6 + (i % 3) * 2.4) * s * a, i % 8 === 0 ? '#ffffff' : '#ffe066');
      } else {
        ctx.strokeStyle = i % 2 ? `rgba(255,224,102,${a * 0.9})` : `rgba(255,77,141,${a * 0.9})`;
        ctx.lineWidth = 1.6 * s;
        ctx.beginPath();
        ctx.arc(x, y, (3.2 + (i % 3) * 2.2) * s * a, 0, Math.PI * 2);
        ctx.stroke();
      }
    }
  } else if (effectId === 'CARD_SHADOW_SMOKE') {
    fillRadial(W * 0.78, H * 0.45, Math.max(W * 0.68, H), `rgba(129,140,248,${0.30 + 0.08 * pulse})`, 'rgba(49,46,129,0.26)');
    for (let i = 0; i < 7; i++) {
      const life = (tSec * 0.22 + i / 7) % 1;
      const a = Math.sin(life * Math.PI) * 0.34;
      const x = W * (0.1 + ((i * 31) % 84) / 100) - life * 36 * s;
      const y = H * (0.3 + ((i * 23) % 52) / 100);
      drawGlowingDot(ctx, x, y, (46 + (i % 3) * 16) * s, `rgba(79,70,229,${a})`, `rgba(30,27,75,${a * 0.5})`, 1);
    }
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 4; i++) {
      const p = (tSec * 0.95 + i * 0.25) % 1;
      if (p < 0.36) {
        const sp = p / 0.36;
        const a = Math.sin(sp * Math.PI);
        const y0 = H * (0.20 + i * 0.20);
        const ex = W * (0.06 + 0.88 * sp);
        ctx.strokeStyle = `rgba(165,180,252,${a * 0.9})`;
        ctx.lineWidth = 3.2 * s;
        ctx.beginPath();
        ctx.moveTo(ex - 48 * s, y0 + 16 * s);
        ctx.lineTo(ex, y0 - 8 * s);
        ctx.stroke();
        drawFourStar(ctx, ex, y0 - 8 * s, 9.5 * s * a, '#ffffff');
      }
    }
  } else if (effectId === 'CARD_CRYSTAL_SHIMMER') {
    fillRadial(W * 0.80, H * 0.28, Math.max(W * 0.65, H), `rgba(192,132,252,${0.36 + 0.08 * pulse})`, 'rgba(147,51,234,0.22)');
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 16; i++) {
      const life = (tSec * 0.26 + i / 16) % 1;
      const a = Math.sin(life * Math.PI);
      const x = W * (0.08 + ((i * 43) % 86) / 100);
      const y = H + 12 * s - life * (H + 24 * s);
      const sz = (7 + (i % 4) * 3.0) * s;
      ctx.save();
      ctx.translate(x, y);
      ctx.rotate(tSec * 1.4 + i);
      ctx.fillStyle = i % 2 ? `rgba(245,208,254,${a * 0.78})` : `rgba(192,132,252,${a * 0.82})`;
      ctx.beginPath();
      ctx.moveTo(0, -sz);
      ctx.lineTo(sz * 0.58, 0);
      ctx.lineTo(0, sz);
      ctx.lineTo(-sz * 0.58, 0);
      ctx.closePath();
      ctx.fill();
      ctx.strokeStyle = `rgba(255,255,255,${a * 0.85})`;
      ctx.lineWidth = 1.2 * s;
      ctx.stroke();
      ctx.restore();
    }
  } else if (effectId === 'CARD_HUD_RADAR') {
    fillRadial(W * 0.84, H * 0.50, Math.max(W * 0.58, H), `rgba(56,249,255,${0.28 + 0.08 * pulse})`, 'rgba(14,165,233,0.18)');
    ctx.globalCompositeOperation = 'lighter';
    // Corner tactical Gundam brackets
    const bLen = 18 * s;
    const pad = 10 * s;
    ctx.strokeStyle = 'rgba(56,249,255,0.68)';
    ctx.lineWidth = 2.0 * s;
    for (const [bx, by, dx, dy] of [[pad, pad, 1, 1], [W - pad, pad, -1, 1], [pad, H - pad, 1, -1], [W - pad, H - pad, -1, -1]]) {
      ctx.beginPath();
      ctx.moveTo(bx + dx * bLen, by);
      ctx.lineTo(bx, by);
      ctx.lineTo(bx, by + dy * bLen);
      ctx.stroke();
    }
    const rx = W * 0.84;
    const ry = H * 0.50;
    const rr = H * 0.36;
    ctx.strokeStyle = 'rgba(56,249,255,0.34)';
    ctx.lineWidth = 1.4 * s;
    ctx.beginPath();
    ctx.arc(rx, ry, rr, 0, Math.PI * 2);
    ctx.stroke();
    ctx.beginPath();
    ctx.arc(rx, ry, rr * 0.58, 0, Math.PI * 2);
    ctx.stroke();
    const ang = tSec * 2.6;
    ctx.strokeStyle = 'rgba(255,213,79,0.92)';
    ctx.lineWidth = 2.5 * s;
    ctx.beginPath();
    ctx.moveTo(rx, ry);
    ctx.lineTo(rx + Math.cos(ang) * rr, ry + Math.sin(ang) * rr);
    ctx.stroke();
    drawGlowingDot(ctx, rx + Math.cos(ang - 0.5) * rr * 0.65, ry + Math.sin(ang - 0.5) * rr * 0.65, 9 * s, '#ffffff', '#ffd54f', 0.85);
  } else if (effectId === 'CARD_ECLIPSE_CORONA') {
    const ex = W * 0.82;
    const ey = H * 0.48;
    const er = H * 0.27;
    fillRadial(ex, ey, Math.max(W * 0.55, H), `rgba(255,109,0,${0.40 + 0.10 * pulse})`, 'rgba(124,45,18,0.22)');
    ctx.globalCompositeOperation = 'lighter';
    // Blazing solar corona ring + radial flares
    drawGlowingDot(ctx, ex, ey, er * 2.1, `rgba(255,248,220,${0.48 + 0.14 * pulse})`, `rgba(255,109,0,${0.42 + 0.10 * pulse})`, 1);
    for (let i = 0; i < 12; i++) {
      const ang = (i / 12) * Math.PI * 2 + tSec * 0.45;
      const len = er * (1.28 + 0.28 * Math.sin(tSec * 4 + i * 1.7));
      ctx.strokeStyle = i % 2 ? 'rgba(255,213,79,0.72)' : 'rgba(255,109,0,0.68)';
      ctx.lineWidth = 2.4 * s;
      ctx.beginPath();
      ctx.moveTo(ex + Math.cos(ang) * er * 0.96, ey + Math.sin(ang) * er * 0.96);
      ctx.lineTo(ex + Math.cos(ang) * len, ey + Math.sin(ang) * len);
      ctx.stroke();
    }
    // Crisp black eclipse core disc
    ctx.globalCompositeOperation = 'source-over';
    ctx.fillStyle = '#07070b';
    ctx.beginPath();
    ctx.arc(ex, ey, er * 0.92, 0, Math.PI * 2);
    ctx.fill();
    ctx.strokeStyle = '#fff59d';
    ctx.lineWidth = 2.2 * s;
    ctx.stroke();
  }

  ctx.restore();
}
