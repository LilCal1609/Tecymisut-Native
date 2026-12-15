// Tecymisut / TecyTest — Standalone Gacha Engine (1:1 parity with Android GachaEngine.kt)
// Pool: 50 3D PEAK frames (5 Mythical · 10 Legendary · 20 Epic · 15 Uncommon) — completely separate from Gem Shop.
import { AVATAR_FRAMES } from './cosmetics.js';

export const GACHA_CONFIG = {
  SINGLE_COST: 150,
  TEN_COST: 1350,
  PITY_MYTHIC_MAX: 60,
  PITY_LEGENDARY_MAX: 15,
  RATE_MYTHIC: 0.015,
  RATE_LEGENDARY: 0.065,
  RATE_EPIC: 0.270,
  RATE_UNCOMMON: 0.650,
  MAX_HISTORY: 100,
};

export const GACHA_POOL = AVATAR_FRAMES.filter((f) => f.peak);
export const GACHA_POOLS_BY_RARITY = {
  MYTHIC: GACHA_POOL.filter((f) => f.rarity === 'MYTHIC'),
  LEGENDARY: GACHA_POOL.filter((f) => f.rarity === 'LEGENDARY'),
  EPIC: GACHA_POOL.filter((f) => f.rarity === 'EPIC'),
  UNCOMMON: GACHA_POOL.filter((f) => f.rarity === 'UNCOMMON'),
};

export function gachaDuplicateRefund(rarity) {
  if (rarity === 'MYTHIC') return 400;
  if (rarity === 'LEGENDARY') return 180;
  if (rarity === 'EPIC') return 60;
  return 25;
}

export function defaultGachaState() {
  return {
    gems: 5000,
    pityMythic: 0,
    pityLegendary: 0,
    totalPulls: 0,
    ownedFrames: [],
    equippedFrame: 'NONE',
    history: [],
  };
}

export function runGachaPull(current, count, rng = Math.random, nowMs = Date.now()) {
  const n = count >= 10 ? 10 : 1;
  const cost = n === 10 ? GACHA_CONFIG.TEN_COST : GACHA_CONFIG.SINGLE_COST;
  if ((current.gems || 0) < cost) {
    return { success: false, state: current, results: [], costPaid: 0, totalRefund: 0, error: `Không đủ Gem (cần ${cost} Gem)` };
  }

  let gems = current.gems - cost;
  let pityMythic = current.pityMythic || 0;
  let pityLegendary = current.pityLegendary || 0;
  const ownedSet = new Set(current.ownedFrames || []);
  const results = [];
  let totalRefund = 0;
  let gotEpicOrBetter = false;

  for (let step = 0; step < n; step++) {
    pityMythic += 1;
    pityLegendary += 1;
    const isLastOfTen = n === 10 && step === 9 && !gotEpicOrBetter;
    let triggeredPity = false;
    let rarity = 'UNCOMMON';

    if (pityMythic >= GACHA_CONFIG.PITY_MYTHIC_MAX) {
      triggeredPity = true;
      rarity = 'MYTHIC';
    } else if (pityLegendary >= GACHA_CONFIG.PITY_LEGENDARY_MAX) {
      triggeredPity = true;
      rarity = rng() < GACHA_CONFIG.RATE_MYTHIC ? 'MYTHIC' : 'LEGENDARY';
    } else {
      const r = rng();
      if (r < GACHA_CONFIG.RATE_MYTHIC) rarity = 'MYTHIC';
      else if (r < GACHA_CONFIG.RATE_MYTHIC + GACHA_CONFIG.RATE_LEGENDARY) rarity = 'LEGENDARY';
      else if (r < GACHA_CONFIG.RATE_MYTHIC + GACHA_CONFIG.RATE_LEGENDARY + GACHA_CONFIG.RATE_EPIC) rarity = 'EPIC';
      else if (isLastOfTen) { triggeredPity = true; rarity = 'EPIC'; }
      else rarity = 'UNCOMMON';
    }

    if (rarity === 'MYTHIC') { pityMythic = 0; pityLegendary = 0; gotEpicOrBetter = true; }
    else if (rarity === 'LEGENDARY') { pityLegendary = 0; gotEpicOrBetter = true; }
    else if (rarity === 'EPIC') { gotEpicOrBetter = true; }

    const bucket = GACHA_POOLS_BY_RARITY[rarity] || GACHA_POOLS_BY_RARITY.UNCOMMON;
    const frame = bucket[Math.floor(rng() * bucket.length) % bucket.length];
    const isNew = !ownedSet.has(frame.id);
    ownedSet.add(frame.id);
    const refundGems = isNew ? 0 : gachaDuplicateRefund(rarity);
    if (refundGems > 0) {
      gems += refundGems;
      totalRefund += refundGems;
    }
    results.push({ frame, isNew, refundGems, triggeredPity });
  }

  const newEntries = results.slice().reverse().map((r) => ({
    frameId: r.frame.id,
    rarity: r.frame.rarity,
    isNew: r.isNew,
    refundGems: r.refundGems,
    ts: nowMs,
  }));

  const nextState = {
    ...current,
    gems,
    pityMythic,
    pityLegendary,
    totalPulls: (current.totalPulls || 0) + n,
    ownedFrames: [...ownedSet],
    history: [...newEntries, ...(current.history || [])].slice(0, GACHA_CONFIG.MAX_HISTORY),
  };

  return { success: true, state: nextState, results, costPaid: cost, totalRefund, error: null };
}
