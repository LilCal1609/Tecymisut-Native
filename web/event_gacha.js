// Tecymisut — Seasonal Christmas Event (Limit theo năm/mùa), Animated Profile Banners & Name Font/Effect Gacha Engine
import {
  AVATAR_FRAMES, NAME_EFFECTS, NAME_FONTS, PROFILE_TITLES,
  FRAME_BY_ID, NAME_EFFECT_BY_ID, NAME_FONT_BY_ID, TITLE_BY_ID, dayKeyOf,
} from './cosmetics.js';

export const SEASON_EVENT_META = {
  id: 'TET_2027',
  year: 2027,
  season: 'SPRING',
  limitTag: 'LIMIT · Xuân 2027',
  limitShort: 'LIMIT 2027',
  titleVi: 'Tết Đinh Mùi 2027',
  titleEn: 'Lunar New Year 2027',
  subtitleVi: 'Làm nhiệm vụ nhận Vé Tết · Hứng Bao Lì Xì · Đổi đồ LIMIT Xuân 2027',
  subtitleEn: 'Complete quests for Tet Tickets · Catch Lucky Envelopes · Redeem Spring 2027 LIMIT rewards',
};

export const PROFILE_BANNERS = [
  {
    id: 'BANNER_DEFAULT',
    label: 'OLED Tối Giản',
    labelEn: 'Minimal OLED',
    desc: 'Nền chuyển sắc tối giản ăn theo màu thẻ hồ sơ',
    descEn: 'Clean atmospheric gradient matching your card color',
    rarity: 'BASIC',
    colors: ['#142E27', '#0A0E14'],
    gemPrice: 0,
    snowballPrice: 0,
    isLimit: false,
    seasonTag: null,
    animated: false,
  },
  {
    id: 'BANNER_TET_2027_FIREWORKS',
    label: 'Pháo Hoa Giao Thừa 2027',
    labelEn: 'Midnight Fireworks 2027',
    desc: 'Pháo hoa vàng kim & đỏ son nở rộ trên bầu trời sơn mài đêm Giao Thừa',
    descEn: 'Gilded vermilion fireworks blooming across a matte lacquer New Year sky',
    rarity: 'MYTHIC',
    colors: ['#160B0B', '#E5B85B', '#C8281E'],
    gemPrice: 0,
    snowballPrice: 1050,
    isLimit: true,
    seasonTag: 'LIMIT · Xuân 2027',
    animated: true,
  },
  {
    id: 'BANNER_TET_2027_BLOSSOM',
    label: 'Vườn Mai Đào 2027',
    labelEn: 'Apricot & Peach Garden 2027',
    desc: 'Cành mai thủy mặc và cánh hoa vàng hồng bay nhẹ trong nắng xuân sớm',
    descEn: 'Ink-wash plum branch with drifting golden apricot & peach petals',
    rarity: 'LEGENDARY',
    colors: ['#240D10', '#E5B85B', '#FDA4AF'],
    gemPrice: 0,
    snowballPrice: 680,
    isLimit: true,
    seasonTag: 'LIMIT · Xuân 2027',
    animated: true,
  },
  {
    id: 'BANNER_TET_2027_LANTERN',
    label: 'Phố Đèn Lồng Xuân 2027',
    labelEn: 'Spring Lantern Street 2027',
    desc: 'Dãy đèn lồng lụa son đung đưa tỏa ánh vàng ấm áp đêm ba mươi Tết',
    descEn: 'Swaying crimson silk lanterns casting warm golden glow on New Year Eve',
    rarity: 'EPIC',
    colors: ['#1A090B', '#C8281E', '#E5B85B'],
    gemPrice: 0,
    snowballPrice: 400,
    isLimit: true,
    seasonTag: 'LIMIT · Xuân 2027',
    animated: true,
  },
  {
    id: 'BANNER_XMAS_2026_SNOWFALL',
    label: 'Đêm Tuyết Giáng Sinh 2026',
    labelEn: 'Christmas Snowfall 2026',
    desc: 'Rừng thông đêm đông cùng bông tuyết nhiều lớp & ánh đèn vàng bokeh ấm áp',
    descEn: 'Midnight pine silhouette with layered falling snow & warm festive bokeh',
    rarity: 'EPIC',
    colors: ['#0B1F3A', '#38BDF8', '#FEF08A'],
    gemPrice: 0,
    snowballPrice: 0,
    isLimit: true,
    seasonTag: 'LIMIT · Đông 2026',
    animated: true,
  },
  {
    id: 'BANNER_XMAS_2026_FIREPLACE',
    label: 'Lò Sưởi Đêm Noel 2026',
    labelEn: 'Cozy Noel Hearth 2026',
    desc: 'Tàn lửa hổ phách bốc lên ấm áp kết hợp ánh sáng lò sưởi nhịp nhàng',
    descEn: 'Rising warm amber embers with cozy hearth glow and winter frost edges',
    rarity: 'LEGENDARY',
    colors: ['#3B120C', '#F97316', '#FDE047'],
    gemPrice: 0,
    snowballPrice: 0,
    isLimit: true,
    seasonTag: 'LIMIT · Đông 2026',
    animated: true,
  },
  {
    id: 'BANNER_XMAS_2026_AURORA',
    label: 'Bắc Cực Quang 2026',
    labelEn: 'Polar Aurora 2026',
    desc: 'Dải cực quang xanh-tím uốn lượn trên đỉnh núi tuyết & mưa sao băng tuyết',
    descEn: 'Flowing emerald-violet northern lights over snow peaks & crystal starfall',
    rarity: 'MYTHIC',
    colors: ['#062233', '#2EE6A6', '#A855F7'],
    gemPrice: 0,
    snowballPrice: 0,
    isLimit: true,
    seasonTag: 'LIMIT · Đông 2026',
    animated: true,
  },
  {
    id: 'BANNER_CYBER_CITY',
    label: 'Phố Đêm Cyber',
    labelEn: 'Cyber Skyline',
    desc: 'Đường chân trời công nghệ neon với lưới ánh sáng chạy mượt 60fps',
    descEn: 'Neon cyberpunk skyline with sweeping cyan-magenta light beams',
    rarity: 'EPIC',
    colors: ['#0F172A', '#38F9FF', '#FF2E93'],
    gemPrice: 950,
    snowballPrice: 0,
    isLimit: false,
    seasonTag: null,
    animated: true,
  },
  {
    id: 'BANNER_SAKURA_NIGHT',
    label: 'Đêm Hoa Anh Đào',
    labelEn: 'Moonlit Sakura',
    desc: 'Trăng tròn sáng vằng vặc cùng cánh hoa anh đào bay ngang hồ sơ',
    descEn: 'Luminous full moon with soft glowing cherry petals drifting past',
    rarity: 'LEGENDARY',
    colors: ['#241029', '#FF85B3', '#FDE68A'],
    gemPrice: 1450,
    snowballPrice: 0,
    isLimit: false,
    seasonTag: null,
    animated: true,
  },
];

export const BANNER_BY_ID = Object.fromEntries(PROFILE_BANNERS.map((b) => [b.id, b]));

export function isBannerUnlocked(banner, eco) {
  if (!banner || banner.id === 'BANNER_DEFAULT') return true;
  return (eco?.ownedBanners || []).includes(banner.id);
}

// Cửa hàng đổi Bao Lì Xì Tết Đinh Mùi 2027 (giá chuẩn cày sự kiện theo độ hiếm, gắn nhãn LIMIT · Xuân 2027)
export const XMAS_2026_SHOP_ITEMS = [
  { id: 'tshop_frame_dragon', kind: 'frame', targetId: 'TET_2027_IMPERIAL_DRAGON', snowballCost: 1200, limitTag: 'LIMIT · Xuân 2027' },
  { id: 'tshop_banner_fireworks', kind: 'banner', targetId: 'BANNER_TET_2027_FIREWORKS', snowballCost: 1050, limitTag: 'LIMIT · Xuân 2027' },
  { id: 'tshop_name_goldleaf', kind: 'name', targetId: 'TET_2027_GOLD_LEAF', snowballCost: 900, limitTag: 'LIMIT · Xuân 2027' },
  { id: 'tshop_frame_apricot', kind: 'frame', targetId: 'TET_2027_APRICOT_BLOSSOM', snowballCost: 750, limitTag: 'LIMIT · Xuân 2027' },
  { id: 'tshop_banner_blossom', kind: 'banner', targetId: 'BANNER_TET_2027_BLOSSOM', snowballCost: 680, limitTag: 'LIMIT · Xuân 2027' },
  { id: 'tshop_title_sovereign', kind: 'title', targetId: 'tet_2027_sovereign', snowballCost: 650, limitTag: 'LIMIT · Xuân 2027' },
  { id: 'tshop_font_calli', kind: 'font', targetId: 'TET_2027_CALLIGRAPHY', snowballCost: 580, limitTag: 'LIMIT · Xuân 2027' },
  { id: 'tshop_frame_lantern', kind: 'frame', targetId: 'TET_2027_PEACH_LANTERN', snowballCost: 450, limitTag: 'LIMIT · Xuân 2027' },
  { id: 'tshop_banner_lantern', kind: 'banner', targetId: 'BANNER_TET_2027_LANTERN', snowballCost: 400, limitTag: 'LIMIT · Xuân 2027' },
  { id: 'tshop_title_charm', kind: 'title', targetId: 'tet_2027_lucky_charm', snowballCost: 350, limitTag: 'LIMIT · Xuân 2027' },
  { id: 'tshop_frame_envelope', kind: 'frame', targetId: 'TET_2027_LUCKY_ENVELOPE', snowballCost: 260, limitTag: 'LIMIT · Xuân 2027' },
  { id: 'tshop_gacha_ticket', kind: 'gacha_ticket', targetId: 'GACHA_TICKET_1', snowballCost: 180, limitTag: 'LIMIT · Xuân 2027', repeatable: true },
];

export function resolveXmasShopItemMeta(item, lang = 'VI') {
  const en = lang === 'EN';
  if (item.kind === 'frame') {
    const f = FRAME_BY_ID[item.targetId];
    return {
      label: en ? (f?.labelEn || item.targetId) : (f?.label || item.targetId),
      desc: en ? (f?.descEn || '') : (f?.desc || ''),
      rarity: f?.rarity || 'EPIC',
      color: f?.colors?.[0] || '#38BDF8',
      kindLabel: en ? 'Avatar Frame' : 'Khung AVT',
    };
  }
  if (item.kind === 'banner') {
    const b = BANNER_BY_ID[item.targetId];
    return {
      label: en ? (b?.labelEn || item.targetId) : (b?.label || item.targetId),
      desc: en ? (b?.descEn || '') : (b?.desc || ''),
      rarity: b?.rarity || 'EPIC',
      color: b?.colors?.[1] || '#38BDF8',
      kindLabel: en ? 'Animated Banner' : 'Nền ảnh động',
    };
  }
  if (item.kind === 'name') {
    const n = NAME_EFFECT_BY_ID[item.targetId];
    return {
      label: en ? (n?.labelEn || item.targetId) : (n?.label || item.targetId),
      desc: en ? 'Seasonal gilded lacquer name VFX' : 'Hiệu ứng tên sơn mài dát vàng Tết Đinh Mùi 2027',
      rarity: n?.rarity || 'MYTHIC',
      color: n?.colors?.[0] || '#E5B85B',
      kindLabel: en ? 'Name VFX' : 'Hiệu ứng Tên',
    };
  }
  if (item.kind === 'font') {
    const fn = NAME_FONT_BY_ID[item.targetId];
    return {
      label: en ? (fn?.labelEn || item.targetId) : (fn?.label || item.targetId),
      desc: en ? 'Seasonal calligraphy display font' : 'Phông chữ Thư Pháp Khai Xuân 2027',
      rarity: fn?.rarity || 'LEGENDARY',
      color: fn?.accent || '#E5B85B',
      kindLabel: en ? 'Name Font' : 'Font Tên',
    };
  }
  if (item.kind === 'title') {
    const tl = TITLE_BY_ID[item.targetId];
    return {
      label: en ? (tl?.badgeEn || item.targetId) : (tl?.badge || item.targetId),
      desc: en ? (tl?.reqEn || '') : (tl?.req || ''),
      rarity: tl?.category === 'MYTHIC' ? 'MYTHIC' : 'EPIC',
      color: tl?.color || '#38BDF8',
      kindLabel: en ? 'Title' : 'Danh hiệu',
    };
  }
  return {
    label: en ? 'Name Style Gacha Ticket x1' : 'Vé Quay Gacha Tên & Font ×1',
    desc: en ? 'Use 1 ticket to pull free in Name Font & Effect Gacha' : 'Dùng để quay miễn phí 1 lần trong Gacha Font & Hiệu ứng Tên',
    rarity: 'RARE',
    color: '#FACC15',
    kindLabel: en ? 'Ticket' : 'Vé quay',
  };
}

export function isXmasShopItemOwned(item, eco) {
  if (item.repeatable) return false;
  if (item.kind === 'frame') return (eco?.ownedFrames || []).includes(item.targetId);
  if (item.kind === 'banner') return (eco?.ownedBanners || []).includes(item.targetId);
  if (item.kind === 'name') return (eco?.ownedNameEffects || []).includes(item.targetId);
  if (item.kind === 'font') return (eco?.ownedNameFonts || []).includes(item.targetId);
  if (item.kind === 'title') return (eco?.claimedTitleIds || []).includes(item.targetId);
  return false;
}

export function evaluateXmasQuests(library, lang = 'VI', nowMs = Date.now()) {
  const en = lang === 'EN';
  const events = library?.listenEvents || [];
  const eco = library?.profile?.economy || {};
  const claimedSet = new Set(eco.claimedQuestKeys || []);
  const dKey = dayKeyOf(nowMs);
  const todayEv = events.filter((e) => e?.timestampMs && dayKeyOf(e.timestampMs) === dKey);
  const listenMin = Math.floor(todayEv.reduce((s, e) => s + Math.max(0, Number(e.listenedSec || 0)), 0) / 60);
  const completedToday = todayEv.filter((e) => e.completed).length;
  const sameDay = eco.dailyDateKey === dKey;
  const likesToday = sameDay ? Number(eco.dailyLikes || 0) : 0;

  const list = [
    {
      claimKey: `tet27:${dKey}:checkin`,
      icon: 'sparkles',
      title: en ? 'Daily Tet Check-in' : 'Điểm danh Khai Xuân hôm nay',
      subtitle: en ? 'Claim 1 free Tet ticket daily' : 'Nhận 1 vé chơi sự kiện Tết mỗi ngày',
      current: 1,
      target: 1,
      ticketReward: 1,
    },
    {
      claimKey: `tet27:${dKey}:listen_10`,
      icon: 'headphones',
      title: en ? 'Listen for 10 mins today' : 'Nghe nhạc 10 phút đầu xuân',
      subtitle: en ? 'Listen 10 minutes of music to earn a ticket' : 'Thưởng thức 10 phút nhạc để nhận +1 Vé Tết',
      current: Math.min(listenMin, 10),
      target: 10,
      ticketReward: 1,
    },
    {
      claimKey: `tet27:${dKey}:complete_3`,
      icon: 'music_note',
      title: en ? 'Finish 3 full songs' : 'Nghe trọn vẹn 3 bài hát',
      subtitle: en ? 'Complete 3 tracks without skipping' : 'Nghe hết 3 bài bất kỳ trong ngày',
      current: Math.min(completedToday, 3),
      target: 3,
      ticketReward: 1,
    },
    {
      claimKey: `tet27:${dKey}:like_3`,
      icon: 'heart',
      title: en ? 'Favorite 3 tracks today' : 'Thả tim 3 bài hát hôm nay',
      subtitle: en ? 'Save 3 songs to Favorites' : 'Thêm 3 bài yêu thích để nhận Vé Tết',
      current: Math.min(likesToday, 3),
      target: 3,
      ticketReward: 1,
    },
    {
      claimKey: `tet27:${dKey}:listen_30`,
      icon: 'sparkles',
      title: en ? 'Listen for 30 mins today' : 'Nghe nhạc 30 phút đón Tết',
      subtitle: en ? 'Bonus Tet festival ticket milestone' : 'Mốc thưởng chăm chỉ nhận +2 Vé Tết 2027',
      current: Math.min(listenMin, 30),
      target: 30,
      ticketReward: 2,
    },
  ];
  return list.map((q) => {
    const claimed = claimedSet.has(q.claimKey);
    const completed = q.current >= q.target;
    return { ...q, claimed, completed, canClaim: completed && !claimed };
  });
}

// ============================================================================
// GACHA FONT TÊN & HIỆU ỨNG TÊN
// Phân cấp độ hiếm chuẩn TecyTest (Uncommon / Epic / Legendary / Mythic),
// giảm 1 nửa cả số lượng món lẫn tỉ lệ Mythic, Legendary, Epic:
// TecyTest gốc: 5M / 10L / 20E (1.5% / 6.5% / 27.0%)
// Gacha Tên & Font: 3M / 5L / 10E / 10U (0.75% / 3.25% / 13.5% / 82.5%)
// ============================================================================
export const NAME_GACHA_CONFIG = {
  SINGLE_COST: 120,
  TEN_COST: 1080,
  PITY_MYTHIC_MAX: 60,
  PITY_LEGENDARY_MAX: 20,
  RATE_MYTHIC: 0.0075,
  RATE_LEGENDARY: 0.0325,
  RATE_EPIC: 0.135,
  RATE_UNCOMMON: 0.825,
};

export function getNameGachaPool(bannerMode = 'XMAS') {
  const mapFx = (x) => ({
    id: x.id,
    kind: 'name',
    rarity: x.rarity,
    label: x.label,
    labelEn: x.labelEn,
    accent: x.colors?.[0] || '#7DD3FC',
    item: x,
  });
  const mapFont = (x) => ({
    id: x.id,
    kind: 'font',
    rarity: x.rarity,
    label: x.label,
    labelEn: x.labelEn,
    accent: x.accent || '#FACC15',
    item: x,
  });
  const xmasFx = NAME_EFFECTS.filter((x) => x.gachaPool && x.isLimit).map(mapFx);
  const xmasFonts = NAME_FONTS.filter((x) => x.gachaPool && x.isLimit).map(mapFont);
  if (bannerMode === 'XMAS') return [...xmasFx, ...xmasFonts];
  if (bannerMode === 'FX') return xmasFx;
  if (bannerMode === 'FONT') return xmasFonts;
  return [
    ...NAME_EFFECTS.filter((x) => x.gachaPool).map(mapFx),
    ...NAME_FONTS.filter((x) => x.gachaPool).map(mapFont),
  ];
}

export function nameGachaDuplicateRefund(rarity) {
  if (rarity === 'MYTHIC') return 350;
  if (rarity === 'LEGENDARY') return 150;
  if (rarity === 'EPIC') return 55;
  return 20;
}

export function runNameStyleGachaPull(eco, count = 1, bannerMode = 'XMAS', useTicket = false, rng = Math.random) {
  const n = count >= 10 ? 10 : 1;
  const pool = getNameGachaPool(bannerMode);
  if (!pool.length) return { success: false, error: 'Bể Gacha trống', results: [] };

  const curGems = Math.max(0, Number(eco.gems || 0));
  const curTickets = Math.max(0, Number(eco.gachaTickets || 0));
  let gems = curGems;
  let tickets = curTickets;
  let costGems = 0;
  let costTickets = 0;

  if (useTicket && n === 1) {
    if (tickets < 1) return { success: false, error: 'Chưa đủ Vé Quay (đổi bằng Bao Lì Xì ở Sự kiện Tết 2027)', results: [] };
    tickets -= 1;
    costTickets = 1;
  } else {
    const cost = n === 10 ? NAME_GACHA_CONFIG.TEN_COST : NAME_GACHA_CONFIG.SINGLE_COST;
    if (gems < cost) return { success: false, error: `Cần ${cost.toLocaleString()} Gem (hiện có ${gems.toLocaleString()})`, results: [] };
    gems -= cost;
    costGems = cost;
  }

  const byRarity = {
    MYTHIC: pool.filter((x) => x.rarity === 'MYTHIC'),
    LEGENDARY: pool.filter((x) => x.rarity === 'LEGENDARY'),
    EPIC: pool.filter((x) => x.rarity === 'EPIC'),
    UNCOMMON: pool.filter((x) => x.rarity === 'UNCOMMON'),
  };

  let pityMythic = Number(eco.gachaNamePityMythic || 0);
  let pityLegend = Number(eco.gachaNamePityLegend || 0);
  const ownedFx = new Set(eco.ownedNameEffects || []);
  const ownedFonts = new Set(eco.ownedNameFonts || []);
  const results = [];
  let totalRefund = 0;
  let gotEpicOrBetter = false;

  for (let step = 0; step < n; step++) {
    pityMythic += 1;
    pityLegend += 1;
    const isLastOfTen = n === 10 && step === 9 && !gotEpicOrBetter;
    let rarity = 'UNCOMMON';
    let triggeredPity = false;

    if (pityMythic >= NAME_GACHA_CONFIG.PITY_MYTHIC_MAX) {
      rarity = 'MYTHIC';
      triggeredPity = true;
    } else if (pityLegend >= NAME_GACHA_CONFIG.PITY_LEGENDARY_MAX) {
      rarity = rng() < NAME_GACHA_CONFIG.RATE_MYTHIC ? 'MYTHIC' : 'LEGENDARY';
      triggeredPity = true;
    } else {
      const r = rng();
      if (r < NAME_GACHA_CONFIG.RATE_MYTHIC) rarity = 'MYTHIC';
      else if (r < NAME_GACHA_CONFIG.RATE_MYTHIC + NAME_GACHA_CONFIG.RATE_LEGENDARY) rarity = 'LEGENDARY';
      else if (r < NAME_GACHA_CONFIG.RATE_MYTHIC + NAME_GACHA_CONFIG.RATE_LEGENDARY + NAME_GACHA_CONFIG.RATE_EPIC) rarity = 'EPIC';
      else if (isLastOfTen) { rarity = 'EPIC'; triggeredPity = true; }
      else rarity = 'UNCOMMON';
    }

    if (rarity === 'MYTHIC') { pityMythic = 0; pityLegend = 0; gotEpicOrBetter = true; }
    else if (rarity === 'LEGENDARY') { pityLegend = 0; gotEpicOrBetter = true; }
    else if (rarity === 'EPIC') { gotEpicOrBetter = true; }

    const bucket = (byRarity[rarity]?.length ? byRarity[rarity] : pool);
    const pick = bucket[Math.floor(rng() * bucket.length) % bucket.length];
    const targetSet = pick.kind === 'font' ? ownedFonts : ownedFx;
    const isNew = !targetSet.has(pick.id);
    targetSet.add(pick.id);
    const refundGems = isNew ? 0 : nameGachaDuplicateRefund(pick.rarity);
    if (refundGems > 0) {
      gems += refundGems;
      totalRefund += refundGems;
    }
    results.push({ ...pick, isNew, refundGems, triggeredPity });
  }

  return {
    success: true,
    results,
    costGems,
    costTickets,
    totalRefund,
    patch: {
      gems,
      gachaTickets: tickets,
      gachaNamePityMythic: pityMythic,
      gachaNamePityLegend: pityLegend,
      gachaNameTotalPulls: Number(eco.gachaNameTotalPulls || 0) + n,
      ownedNameEffects: [...ownedFx],
      ownedNameFonts: [...ownedFonts],
    },
  };
}

// ============================================================================
// 60FPS ANIMATED PROFILE BANNER CANVAS ENGINE (Nền ảnh động cho Discord Profile)
// ============================================================================
export function drawProfileBanner(ctx, W, H, bannerId, tSec, cardHex = '#142E27') {
  ctx.clearRect(0, 0, W, H);
  const s = Math.max(0.65, Math.min(1.6, H / 150));

  if (bannerId === 'BANNER_TET_2027_FIREWORKS') {
    const bg = ctx.createLinearGradient(0, 0, 0, H);
    bg.addColorStop(0, '#12080A');
    bg.addColorStop(0.55, '#240D10');
    bg.addColorStop(1, '#331112');
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, W, H);

    const bursts = [
      [W * 0.24, H * 0.34, '#E5B85B'],
      [W * 0.56, H * 0.28, '#C8281E'],
      [W * 0.80, H * 0.42, '#FDF3D7'],
    ];
    bursts.forEach(([bx, by, col], bIdx) => {
      const life = ((tSec * 0.48 + bIdx * 0.34) % 1);
      const maxR = (28 + bIdx * 6) * s;
      const alpha = Math.max(0, 1 - life);
      ctx.save();
      ctx.globalAlpha = alpha * 0.22;
      ctx.fillStyle = col;
      ctx.beginPath(); ctx.arc(bx, by, maxR * life * 0.72, 0, Math.PI * 2); ctx.fill();
      ctx.globalAlpha = alpha * 0.92;
      ctx.strokeStyle = col;
      ctx.lineWidth = 1.6 * s;
      ctx.lineCap = 'round';
      for (let k = 0; k < 12; k++) {
        const a = (k / 12) * Math.PI * 2;
        ctx.beginPath();
        ctx.moveTo(bx + Math.cos(a) * maxR * life * 0.35, by + Math.sin(a) * maxR * life * 0.35);
        ctx.lineTo(bx + Math.cos(a) * maxR * life, by + Math.sin(a) * maxR * life);
        ctx.stroke();
      }
      ctx.restore();
    });
    for (let i = 0; i < 20; i++) {
      const life = (tSec * (0.14 + (i % 3) * 0.04) + i * 0.17) % 1;
      const x = ((i * 53.7 + Math.sin(tSec + i) * 12) % W + W) % W;
      ctx.fillStyle = `rgba(229,184,91,${(0.25 + (1 - life) * 0.45).toFixed(2)})`;
      ctx.beginPath(); ctx.arc(x, life * H, (1.1 + (i % 2)) * s, 0, Math.PI * 2); ctx.fill();
    }
    return;
  }

  if (bannerId === 'BANNER_TET_2027_BLOSSOM') {
    const bg = ctx.createLinearGradient(0, 0, W, H);
    bg.addColorStop(0, '#1A090C');
    bg.addColorStop(0.55, '#3A1216');
    bg.addColorStop(1, '#281012');
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, W, H);

    const glow = ctx.createRadialGradient(W * 0.78, H * 0.34, 4, W * 0.78, H * 0.34, 68 * s);
    glow.addColorStop(0, 'rgba(229,184,91,0.34)');
    glow.addColorStop(0.5, 'rgba(200,40,30,0.14)');
    glow.addColorStop(1, 'transparent');
    ctx.fillStyle = glow;
    ctx.fillRect(0, 0, W, H);

    ctx.strokeStyle = '#120608';
    ctx.lineWidth = 3.2 * s;
    ctx.lineCap = 'round';
    ctx.beginPath();
    ctx.moveTo(0, H * 0.22); ctx.lineTo(W * 0.46, H * 0.44);
    ctx.moveTo(W * 0.22, H * 0.33); ctx.lineTo(W * 0.36, H * 0.18);
    ctx.stroke();

    for (let i = 0; i < 24; i++) {
      const life = (tSec * (0.14 + (i % 3) * 0.04) + i * 0.19) % 1;
      const x = W - life * (W + 30) + Math.sin(tSec * 1.2 + i) * 14;
      const y = ((i * 27.3 + life * H * 0.85) % H);
      ctx.save();
      ctx.translate(x, y);
      ctx.rotate(tSec + i);
      ctx.fillStyle = i % 2 === 0 ? 'rgba(229,184,91,0.88)' : 'rgba(253,164,175,0.80)';
      ctx.beginPath(); ctx.ellipse(0, 0, 4.2 * s, 2.2 * s, 0, 0, Math.PI * 2); ctx.fill();
      ctx.restore();
    }
    return;
  }

  if (bannerId === 'BANNER_TET_2027_LANTERN') {
    const bg = ctx.createLinearGradient(0, 0, 0, H);
    bg.addColorStop(0, '#140709');
    bg.addColorStop(0.55, '#2B0E11');
    bg.addColorStop(1, '#18080A');
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, W, H);

    ctx.strokeStyle = 'rgba(229,184,91,0.34)';
    ctx.lineWidth = 1.2 * s;
    ctx.beginPath(); ctx.moveTo(0, H * 0.16); ctx.lineTo(W, H * 0.16); ctx.stroke();

    for (let i = 0; i < 5; i++) {
      const lx = W * (0.14 + i * 0.18);
      const sway = Math.sin(tSec * 1.5 + i * 1.3) * 4.5 * s;
      const ly = H * (0.40 + (i % 2) * 0.12);
      ctx.strokeStyle = 'rgba(229,184,91,0.6)';
      ctx.beginPath(); ctx.moveTo(lx, H * 0.16); ctx.lineTo(lx + sway, ly - 12 * s); ctx.stroke();
      const lg = ctx.createRadialGradient(lx + sway, ly, 2, lx + sway, ly, 28 * s);
      lg.addColorStop(0, 'rgba(229,184,91,0.36)');
      lg.addColorStop(0.5, 'rgba(200,40,30,0.18)');
      lg.addColorStop(1, 'transparent');
      ctx.fillStyle = lg;
      ctx.beginPath(); ctx.arc(lx + sway, ly, 28 * s, 0, Math.PI * 2); ctx.fill();
      ctx.fillStyle = '#C8281E';
      ctx.beginPath(); ctx.ellipse(lx + sway, ly, 9 * s, 12 * s, 0, 0, Math.PI * 2); ctx.fill();
      ctx.fillStyle = '#E5B85B';
      ctx.fillRect(lx + sway - 5 * s, ly - 13 * s, 10 * s, 2.5 * s);
      ctx.fillRect(lx + sway - 5 * s, ly + 11 * s, 10 * s, 2.5 * s);
      ctx.strokeStyle = '#E5B85B';
      ctx.beginPath(); ctx.moveTo(lx + sway, ly + 13.5 * s); ctx.lineTo(lx + sway * 1.2, ly + 23 * s); ctx.stroke();
    }
    return;
  }

  if (bannerId === 'BANNER_XMAS_2026_AURORA') {
    const sky = ctx.createLinearGradient(0, 0, 0, H);
    sky.addColorStop(0, '#040B1A');
    sky.addColorStop(0.55, '#09223B');
    sky.addColorStop(1, '#0F1B33');
    ctx.fillStyle = sky;
    ctx.fillRect(0, 0, W, H);

    // Flowing Northern Lights Aurora ribbons
    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    for (let r = 0; r < 3; r++) {
      ctx.beginPath();
      const baseY = H * (0.28 + r * 0.14);
      ctx.moveTo(0, H);
      for (let x = 0; x <= W; x += Math.max(10, W / 28)) {
        const wave = Math.sin(x * 0.012 + tSec * (0.9 + r * 0.35) + r * 2.1) * (18 * s)
          + Math.cos(x * 0.024 - tSec * 0.65 + r) * (9 * s);
        ctx.lineTo(x, baseY + wave);
      }
      ctx.lineTo(W, H);
      ctx.closePath();
      const g = ctx.createLinearGradient(0, baseY - 26 * s, 0, H);
      const col = r === 0 ? 'rgba(46,230,166,0.34)' : r === 1 ? 'rgba(56,249,255,0.28)' : 'rgba(192,132,252,0.26)';
      g.addColorStop(0, col);
      g.addColorStop(0.6, 'rgba(14,165,233,0.06)');
      g.addColorStop(1, 'transparent');
      ctx.fillStyle = g;
      ctx.fill();
    }
    ctx.restore();

    // Distant snowy peaks silhouette
    ctx.fillStyle = '#071326';
    ctx.beginPath();
    ctx.moveTo(0, H);
    ctx.lineTo(W * 0.16, H * 0.62);
    ctx.lineTo(W * 0.34, H * 0.84);
    ctx.lineTo(W * 0.56, H * 0.54);
    ctx.lineTo(W * 0.78, H * 0.82);
    ctx.lineTo(W * 0.94, H * 0.60);
    ctx.lineTo(W, H * 0.74);
    ctx.lineTo(W, H);
    ctx.closePath();
    ctx.fill();

    // Snow sparkles & shooting star
    for (let i = 0; i < 36; i++) {
      const life = (tSec * (0.14 + (i % 4) * 0.05) + i * 0.19) % 1;
      const x = ((i * 73.1 + Math.sin(tSec * 1.1 + i) * 18) % W + W) % W;
      const y = life * H;
      const rad = (1.1 + (i % 3) * 0.95) * s;
      ctx.fillStyle = `rgba(224,242,254,${0.32 + (i % 3) * 0.22})`;
      ctx.beginPath();
      ctx.arc(x, y, rad, 0, Math.PI * 2);
      ctx.fill();
    }
    return;
  }

  if (bannerId === 'BANNER_XMAS_2026_SNOWFALL') {
    const bg = ctx.createLinearGradient(0, 0, W, H);
    bg.addColorStop(0, '#091930');
    bg.addColorStop(0.55, '#123154');
    bg.addColorStop(1, '#1B2848');
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, W, H);

    // Warm festive bokeh orbs
    for (let i = 0; i < 9; i++) {
      const bx = ((i * 0.13 + 0.07) * W) + Math.sin(tSec * 0.7 + i) * 10 * s;
      const by = H * (0.28 + (i % 3) * 0.22);
      const r = (14 + (i % 4) * 8) * s;
      const pulse = 0.18 + 0.12 * Math.sin(tSec * 2.1 + i * 1.7);
      const rg = ctx.createRadialGradient(bx, by, 0, bx, by, r);
      rg.addColorStop(0, i % 2 === 0 ? `rgba(254,240,138,${pulse})` : `rgba(248,113,113,${pulse * 0.85})`);
      rg.addColorStop(1, 'transparent');
      ctx.fillStyle = rg;
      ctx.beginPath();
      ctx.arc(bx, by, r, 0, Math.PI * 2);
      ctx.fill();
    }

    // Pine tree silhouettes along bottom
    ctx.fillStyle = 'rgba(5,16,32,0.82)';
    const trees = 11;
    for (let i = 0; i < trees; i++) {
      const tx = (i / (trees - 1)) * W;
      const th = (28 + (i % 3) * 16) * s;
      ctx.beginPath();
      ctx.moveTo(tx, H - th);
      ctx.lineTo(tx - th * 0.45, H);
      ctx.lineTo(tx + th * 0.45, H);
      ctx.closePath();
      ctx.fill();
    }

    // Multi-depth falling snow
    for (let i = 0; i < 42; i++) {
      const speed = 0.12 + (i % 5) * 0.045;
      const life = (tSec * speed + i * 0.23) % 1;
      const x = ((i * 47.7 + Math.sin(tSec * 1.3 + i) * 14 * s) % W + W) % W;
      const y = life * H;
      const r = (1.1 + (i % 4) * 0.7) * s;
      ctx.fillStyle = `rgba(255,255,255,${0.30 + (i % 4) * 0.16})`;
      ctx.beginPath();
      ctx.arc(x, y, r, 0, Math.PI * 2);
      ctx.fill();
    }
    return;
  }

  if (bannerId === 'BANNER_XMAS_2026_FIREPLACE') {
    const bg = ctx.createLinearGradient(0, 0, 0, H);
    bg.addColorStop(0, '#1B090B');
    bg.addColorStop(0.55, '#3F140E');
    bg.addColorStop(1, '#6C220F');
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, W, H);

    const pulse = 0.5 + 0.5 * Math.sin(tSec * 3.4);
    const glow = ctx.createRadialGradient(W * 0.5, H * 1.05, 8, W * 0.5, H * 0.95, W * 0.65);
    glow.addColorStop(0, `rgba(253,224,71,${0.44 + pulse * 0.14})`);
    glow.addColorStop(0.45, `rgba(249,115,22,${0.32 + pulse * 0.10})`);
    glow.addColorStop(1, 'transparent');
    ctx.fillStyle = glow;
    ctx.fillRect(0, 0, W, H);

    // Rising cozy embers
    ctx.save();
    ctx.globalCompositeOperation = 'lighter';
    for (let i = 0; i < 34; i++) {
      const life = (tSec * (0.24 + (i % 4) * 0.07) + i * 0.17) % 1;
      const x = ((i * 59.3 + Math.sin(tSec * 2.1 + i) * 18 * s) % W + W) % W;
      const y = H - life * (H * 1.08);
      const a = Math.sin(life * Math.PI);
      const rad = (1.3 + (i % 3) * 0.85) * s;
      ctx.fillStyle = i % 2 === 0 ? `rgba(254,240,138,${a * 0.9})` : `rgba(251,146,60,${a * 0.85})`;
      ctx.beginPath();
      ctx.arc(x, y, rad, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.restore();
    return;
  }

  if (bannerId === 'BANNER_CYBER_CITY') {
    const bg = ctx.createLinearGradient(0, 0, W, H);
    bg.addColorStop(0, '#070B19');
    bg.addColorStop(0.55, '#131636');
    bg.addColorStop(1, '#26103B');
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, W, H);

    // Sweeping neon beams & perspective grid
    ctx.strokeStyle = 'rgba(56,249,255,0.22)';
    ctx.lineWidth = 1;
    const horizon = H * 0.62;
    for (let i = 0; i < 6; i++) {
      const y = horizon + ((i / 6 + (tSec * 0.35) % (1 / 6)) * (H - horizon));
      ctx.beginPath();
      ctx.moveTo(0, y);
      ctx.lineTo(W, y);
      ctx.stroke();
    }
    for (let i = -5; i <= 5; i++) {
      ctx.beginPath();
      ctx.moveTo(W * 0.5 + i * 24 * s, horizon);
      ctx.lineTo(W * 0.5 + i * 115 * s, H);
      ctx.stroke();
    }
    const scanX = ((tSec * 0.28) % 1) * W;
    const beam = ctx.createLinearGradient(scanX - 55, 0, scanX + 55, 0);
    beam.addColorStop(0, 'transparent');
    beam.addColorStop(0.5, 'rgba(255,46,147,0.26)');
    beam.addColorStop(1, 'transparent');
    ctx.fillStyle = beam;
    ctx.fillRect(0, 0, W, H);
    return;
  }

  if (bannerId === 'BANNER_SAKURA_NIGHT') {
    const bg = ctx.createLinearGradient(0, 0, W, H);
    bg.addColorStop(0, '#160B24');
    bg.addColorStop(0.6, '#2E1438');
    bg.addColorStop(1, '#3D1935');
    ctx.fillStyle = bg;
    ctx.fillRect(0, 0, W, H);

    const mx = W * 0.80, my = H * 0.34, mr = 24 * s;
    const mg = ctx.createRadialGradient(mx, my, mr * 0.2, mx, my, mr * 2.5);
    mg.addColorStop(0, 'rgba(254,243,199,0.92)');
    mg.addColorStop(0.35, 'rgba(255,182,213,0.34)');
    mg.addColorStop(1, 'transparent');
    ctx.fillStyle = mg;
    ctx.beginPath();
    ctx.arc(mx, my, mr * 2.5, 0, Math.PI * 2);
    ctx.fill();

    for (let i = 0; i < 24; i++) {
      const life = (tSec * (0.16 + (i % 4) * 0.04) + i * 0.21) % 1;
      const x = W - life * (W + 40) + Math.sin(tSec * 1.4 + i) * 16;
      const y = ((i * 29.3 + life * H * 0.85) % H);
      ctx.save();
      ctx.translate(x, y);
      ctx.rotate(tSec * 1.5 + i);
      ctx.fillStyle = i % 2 === 0 ? 'rgba(255,182,213,0.85)' : 'rgba(255,133,179,0.75)';
      ctx.beginPath();
      ctx.ellipse(0, 0, 4.5 * s, 2.3 * s, 0, 0, Math.PI * 2);
      ctx.fill();
      ctx.restore();
    }
    return;
  }

  // BANNER_DEFAULT: clean matte dark Discord charcoal (no flashy AI glow/orb)
  const def = ctx.createLinearGradient(0, 0, 0, H);
  def.addColorStop(0, '#1D1E23');
  def.addColorStop(1, '#111214');
  ctx.fillStyle = def;
  ctx.fillRect(0, 0, W, H);
}

let activeBannerCanvases = [];
let bannerRaf = 0;

function tickBanners(now) {
  const tSec = now / 1000;
  const lowSpec = document.body.classList.contains('low-spec');
  let alive = false;
  for (const c of activeBannerCanvases) {
    if (!c.isConnected) continue;
    alive = true;
    const rect = c.getBoundingClientRect();
    if (rect.width < 4 || rect.height < 4) continue;
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const tw = Math.max(120, Math.round(rect.width * dpr));
    const th = Math.max(60, Math.round(rect.height * dpr));
    if (c.width !== tw || c.height !== th) { c.width = tw; c.height = th; }
    const ctx = c.getContext('2d');
    if (ctx) drawProfileBanner(ctx, c.width, c.height, c.dataset.bannerId || 'BANNER_DEFAULT', lowSpec ? 1.0 : tSec, c.dataset.bannerTint || '#142E27');
  }
  if (alive && !lowSpec) {
    bannerRaf = requestAnimationFrame(tickBanners);
  } else {
    bannerRaf = 0;
  }
}

export function mountProfileBannerCanvases() {
  if (typeof document === 'undefined') return;
  activeBannerCanvases = [...document.querySelectorAll('canvas.profile-banner-canvas[data-banner-id]')];
  if (activeBannerCanvases.length && !bannerRaf) {
    bannerRaf = requestAnimationFrame(tickBanners);
  }
}
