// Tecymisut Windows Desktop (Tauri v2) + Web / iOS PWA (v1.2.31)
// Đầy đủ toàn bộ tính năng Android v1.2.31: Live Now Playing Presence, Clean Profile UI,
// 52 Khung AVT AAA VFX (+ Khung 10.000h Tối Thượng), 32 Hiệu ứng Thẻ, 15 Hiệu ứng Tên,
// 8 Phông chữ, 33 Màu thẻ, 87 Danh hiệu, 6 Animation Flex, Shop Discord, Nhiệm vụ Gem,
// Bạn bè & Chat nhạc, Bảng xếp hạng, Nhạc cộng đồng & Kho Beat.

import {
  AVATAR_FRAMES, PUBLIC_AVATAR_FRAMES, CARD_EFFECTS, NAME_EFFECTS, NAME_FONTS, PROFILE_TITLES,
  FRAME_BY_ID, CARD_EFFECT_BY_ID, NAME_EFFECT_BY_ID, NAME_FONT_BY_ID, COSMETIC_COMBOS, TITLE_BY_ID,
  comboEffectivePrice, comboIsOwned, dayKeyOf, isoWeekKeyOf, evaluateUnlockedTitleIds,
  isExperimentalFrame, isFrameUnlocked, isNameEffectUnlocked, isNameFontUnlocked,
  TRACK_MASTERY_TIERS, getTrackMasteryTier, formatTrackMasteryDuration, renderValorantRankSvg, renderTrackMasterySlotHtml,
} from './cosmetics.js';
import {
  friendCodeOf, syncDirectoryEntry, uploadProfileAvatar, syncPublicProfileShowcase,
  fetchLatestOwnShowcase, fetchPublicProfileMap, fetchPublicProfile, fetchProfileLikes,
  likeUserProfile, syncListeningStats, fetchListeningLeaderboard, fetchFriends,
  searchDirectory, fetchSuggestedUsers, sendFriendRequest, acceptFriend,
  fetchMusicChat, shareMusicToFriend, fetchCommunityTracks, uploadCommunityAudio,
  incrementCommunityPlay, mergeRankedTracks, fetchArtistListenerStanding,
} from './social.js';
import {
  renderFramedAvatar, renderStyledName, renderProfileTab, renderShopTab,
  renderCustomizeTab, renderQuestsTab, renderFriendsTab, renderLeaderboardTab,
  renderCommunityTab, renderPublicProfileModal, renderAdminModal, renderEditorialRecapBookModal, renderSavedRecapTicketModal, isAdminEmail, trOf,
} from './cosmetics_ui.js';
import {
  BANNER_BY_ID, XMAS_2026_SHOP_ITEMS, isXmasShopItemOwned, isBannerUnlocked, runNameStyleGachaPull,
  mountProfileBannerCanvases,
} from './event_gacha.js';
import {
  renderChristmasEventTab, renderNameGachaTab, startSnowballMiniGame, stopSnowballMiniGame,
  mountGumballMachineCanvas, stopGumballMachineCanvas, triggerGumballSpinVisual,
} from './event_gacha_ui.js';
import { fetchSmartLyrics, activeLineIndex, formatCodingLyrics, renderCodingTokensHtml } from './lyrics.js';
import { tecyIcon } from './icons.js';
import { mountAaaVfxCanvases } from './vfx_aaa.js';
import {
  createJamController, renderJamBannerHtml, renderJamModalHtml,
  initDesktopBridge, syncDiscordPresenceDesktop, desktopBridgeState,
} from './jam_and_desktop.js';
import {
  shouldAutoResumeAfterBackgroundPause, bindMediaSessionHandlers,
  syncMediaSessionMetadata, syncMediaSessionPlaybackState, syncDesktopKeepAwake,
} from './bg_playback.js';
import {
  syncLiquidNavDrops, clearLiquidNavState, computePagerPaneVisuals, computeAdjacentSkipPlan,
  mountWavySeekbars, tickWavySeekbars, isAnyWavySeekScrubbing,
  openPlayerSheetMorph, closePlayerSheetMorph, bindMiniPlayerMorphGesture, bindFullSheetMorphDismiss,
} from './liquid_motion.js';

const SUPABASE_URL = 'https://ykekybcmliysyvqfyytx.supabase.co';
const SUPABASE_KEY = 'sb_publishable_WsvPSq1B93IpX_wMdnXKyA_ZiQ2vkqT';
const IS_TAURI = Boolean(window.__TAURI_INTERNALS__ || window.__TAURI__);
const tauriInvoke = () => window.__TAURI_INTERNALS__?.invoke || window.__TAURI__?.core?.invoke;

// ---- Unified Lucide-Style Crisp SVG Icon Library (Zero Emoji!) ----
const SVG_PATHS = {
  home: '<path d="M3 10.5L12 3l9 7.5"/><path d="M5 9.5V20a1 1 0 0 0 1 1h4v-6h4v6h4a1 1 0 0 0 1-1V9.5"/>',
  search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/>',
  library: '<path d="M9 18V5l12-2v13"/><circle cx="6" cy="18" r="3"/><circle cx="18" cy="16" r="3"/>',
  sliders: '<path d="M4 21v-7M4 10V3M12 21v-9M12 8V3M20 21v-5M20 12V3M2 14h4M10 8h4M18 16h4"/>',
  user: '<circle cx="12" cy="8" r="4"/><path d="M4 20c1.5-4 5-6 8-6s6.5 2 8 6"/>',
  play: '<polygon points="6 4 20 12 6 20 6 4" fill="currentColor" stroke="none"/>',
  pause: '<rect x="6" y="4" width="4" height="16" rx="1" fill="currentColor" stroke="none"/><rect x="14" y="4" width="4" height="16" rx="1" fill="currentColor" stroke="none"/>',
  prev: '<polygon points="19 20 9 12 19 4 19 20" fill="currentColor" stroke="none"/><line x1="5" y1="5" x2="5" y2="19" stroke-width="2.2"/>',
  next: '<polygon points="5 4 15 12 5 20 5 4" fill="currentColor" stroke="none"/><line x1="19" y1="5" x2="19" y2="19" stroke-width="2.2"/>',
  shuffle: '<path d="M16 3h5v5"/><path d="M4 20 21 3"/><path d="M21 16v5h-5"/><path d="M15 15l6 6"/><path d="M4 4l5 5"/>',
  repeat: '<path d="m17 2 4 4-4 4"/><path d="M3 11v-1a4 4 0 0 1 4-4h14"/><path d="m7 22-4-4 4-4"/><path d="M21 13v1a4 4 0 0 1-4 4H3"/>',
  repeat1: '<path d="m17 2 4 4-4 4"/><path d="M3 11v-1a4 4 0 0 1 4-4h14"/><path d="m7 22-4-4 4-4"/><path d="M21 13v1a4 4 0 0 1-4 4H3"/><path d="M11 10h1v4"/>',
  heart: '<path d="M19.5 12.5 12 20l-7.5-7.5A5 5 0 0 1 12 5.6a5 5 0 0 1 7.5 6.9Z"/>',
  heartFill: '<path d="M19.5 12.5 12 20l-7.5-7.5A5 5 0 0 1 12 5.6a5 5 0 0 1 7.5 6.9Z" fill="currentColor"/>',
  thumbsDown: '<path d="M17 14V2"/><path d="M9 18.12 10 14H4.17a2 2 0 0 1-1.92-2.56l2.33-8A2 2 0 0 1 6.5 2H20a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2h-2.76a2 2 0 0 0-1.79 1.11L12 22a3.13 3.13 0 0 1-3-3.88Z"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  disc: '<circle cx="12" cy="12" r="9"/><circle cx="12" cy="12" r="2.5"/>',
  sparkles: '<path d="m12 3 1.9 5.1L19 10l-5.1 1.9L12 17l-1.9-5.1L5 10l5.1-1.9Z"/>',
  queue: '<path d="M4 6h16M4 12h10M4 18h10"/><polygon points="18 12 22 15 18 18" fill="currentColor" stroke="none"/>',
  moon: '<path d="M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z"/>',
  volume: '<polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5"/><path d="M15.5 8.5a5 5 0 0 1 0 7"/><path d="M19 5a9 9 0 0 1 0 14"/>',
  volumeMute: '<polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5"/><path d="m22 9-6 6M16 9l6 6"/>',
  refresh: '<path d="M21 12a9 9 0 1 1-2.64-6.36"/><path d="M21 3v6h-6"/>',
  download: '<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" y1="15" x2="12" y2="3"/>',
  upload: '<path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="17 8 12 3 7 8"/><line x1="12" y1="3" x2="12" y2="15"/>',
  swap: '<path d="m16 3 4 4-4 4"/><path d="M20 7H4"/><path d="m8 21-4-4 4-4"/><path d="M4 17h16"/>',
  chevronDown: '<path d="m6 9 6 6 6-6"/>',
  close: '<path d="M18 6 6 18M6 6l12 12"/>',
  edit: '<path d="M12 20h9"/><path d="M16.5 3.5a2.1 2.1 0 0 1 3 3L7 19l-4 1 1-4Z"/>',
  music: '<path d="M9 18V5l12-2v13"/><circle cx="6" cy="18" r="3"/><circle cx="18" cy="16" r="3"/>',
  lyrics: '<path d="M4 7h12M4 12h16M4 17h9"/>',
  code: '<polyline points="16 18 22 12 16 6"/><polyline points="8 6 2 12 8 18"/>',
  video: '<rect x="2" y="6" width="14" height="12" rx="2"/><path d="m16 10 6-3v10l-6-3Z"/>',
  camera: '<path d="M14.5 4h-5L7 7H4a2 2 0 0 0-2 2v9a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2V9a2 2 0 0 0-2-2h-3Z"/><circle cx="12" cy="13" r="3.5"/>',
  store: '<path d="M3 9l2-5h14l2 5"/><path d="M5 9v11h14V9"/><path d="M9 20v-6h6v6"/>',
  users: '<circle cx="9" cy="7" r="3.5"/><path d="M2 20c1.2-3.5 4-5.5 7-5.5s5.8 2 7 5.5"/><circle cx="17" cy="8.5" r="2.5"/><path d="M17 14.5c2 0 4 1.2 5 4.5"/>',
  trophy: '<path d="M6 9H4a2 2 0 0 1-2-2V5h4"/><path d="M18 9h2a2 2 0 0 0 2-2V5h-4"/><path d="M6 4h12v6a6 6 0 0 1-12 0V4Z"/><path d="M12 16v4M8 20h8"/>',
  cloud: '<path d="M17.5 19H9a7 7 0 1 1 6.7-9h1.8a4.5 4.5 0 0 1 0 9Z"/>',
  fullscreen: '<path d="M8 3H5a2 2 0 0 0-2 2v3m18 0V5a2 2 0 0 0-2-2h-3m0 18h3a2 2 0 0 0 2-2v-3M3 16v3a2 2 0 0 0 2 2h3"/>',
  fullscreenExit: '<path d="M8 3v3a2 2 0 0 1-2 2H3m18 0h-3a2 2 0 0 1-2-2V3m0 18v-3a2 2 0 0 1 2-2h3M3 16h3a2 2 0 0 1 2 2v3"/>',
};

function ico(name, size = 18) {
  const path = SVG_PATHS[name] || SVG_PATHS.music;
  return `<svg class="ico" width="${size}" height="${size}" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.85" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">${path}</svg>`;
}

// Bộ 21 thể loại hiện đại đồng bộ 1:1 với Android Track.kt (tránh truy vấn chung dễ ra nhạc xưa/liên khúc)
const GENRE_QUERIES = {
  'V-Pop': ['Sơn Tùng M-TP SOOBIN Wren Evans', 'HIEUTHUHAI Dương Domic Quang Hùng MasterD', 'RHYDER AMEE Hoàng Dũng tlinh'],
  'R&B Việt': ['tlinh VSTRA Wren Evans R&B', 'GREY D marzuz Mỹ Anh T.R.I', 'buitruonglinh Hoàng Tôn JustaTee R&B'],
  'R&B / Soul': ['SZA Summer Walker Frank Ocean', 'Daniel Caesar Giveon Brent Faiyaz', 'The Weeknd Kali Uchis Bryson Tiller'],
  'Rap Việt': ['MCK Obito Wxrdie HIEUTHUHAI', 'Low G Dangrangto B Ray Andree Right Hand', '24k.Right Pháp Kiều HURRYKNG Double2T'],
  'Indie Việt': ['Vũ Chillies Thắng Ngọt', 'Thịnh Suy Madihu Cá Hồi Hoang', 'Trang The Flob Minh Đinh Hoàng Dũng'],
  'Ballad Việt': ['Hoàng Dũng Quân AP Anh Tú Atus', 'buitruonglinh Vũ Cát Tường Trung Quân', 'Hòa Minzy Erik Đức Phúc ballad'],
  'Nhạc Buồn': ['Vũ Thịnh Suy buitruonglinh suy', 'Obito tlinh Đạt G nhạc buồn', 'Khói Madihu Low G chill buồn'],
  'New Wave': ['Kiddi Lil Liem', 'Hoo Eren nhạc', 'BIG WIND Lil Liem Dangrangto'],
  'Cloud Rap': ['Lil Liem Kiddi cloud rap', 'Eren Hoo Dangrangto', 'Khói Obito melodic rap việt'],
  'Bolero & Trữ Tình': ['Bolero trữ tình hay nhất', 'Lệ Quyên Quang Lê Mạnh Quỳnh Như Quỳnh', 'nhạc vàng trữ tình chọn lọc'],
  'Remix / Vinahouse': ['nhạc trẻ remix TikTok 2025 hot', 'Vinahouse remix HIEUTHUHAI SOOBIN', 'EDM remix nhạc trẻ Việt sôi động'],
  'Acoustic': ['Hoàng Dũng Thịnh Suy acoustic', 'Vũ Trang Madihu guitar mộc', 'buitruonglinh GREY D acoustic live'],
  'Jazz': ['Laufey Clairo Beabadoobee jazz pop', 'Grentperez Berlioz Alfa Mist modern jazz', 'Tom Misch FKJ Robert Glasper neo soul jazz'],
  'Lo-Fi / Tập Trung': ['Nujabes J Dilla chillhop beats', 'Lofi Girl chill beats study', 'Vũ Thịnh Suy lofi chill việt'],
  'Nhạc Phim (OST)': ['K-Drama OST 2024 2025 hits', 'Anime OST YOASOBI Kenshi Yonezu Ado', 'OST phim Việt hiện đại'],
  'K-Pop': ['NewJeans aespa LE SSERAFIM', 'ILLIT BABYMONSTER KISS OF LIFE', 'Jungkook Jennie Rosé G-Dragon'],
  'US-UK Pop': ['Sabrina Carpenter Billie Eilish Chappell Roan', 'The Weeknd SZA Olivia Rodrigo', 'Bruno Mars Dua Lipa Charlie Puth'],
  'EDM': ['Fred again Illenium Gryffin', 'Martin Garrix Calvin Harris Zedd', 'Alan Walker Porter Robinson Madeon'],
  'J-Pop / City Pop': ['YOASOBI Fujii Kaze Vaundy', 'Ado Kenshi Yonezu Creepy Nuts', 'imase King Gnu Official HIGE DANDism'],
  'Rock': ['Chillies Ngọt The Flob Cá Hồi Hoang', 'RADWIMPS ONE OK ROCK Linkin Park', 'Arctic Monkeys The 1975 Maneskin'],
  'Phonk / Gym': ['Phonk drift Kordhell DVRST', 'Brazilian phonk gym bass', 'PlayaPhonk Interworld phonk'],
};

const GENRE_ALIASES = {
  'Hip-Hop': 'Rap Việt',
  'R&B': 'R&B Việt',
  'Indie': 'Indie Việt',
  'Ballad': 'Ballad Việt',
  'US-UK': 'US-UK Pop',
  'Lo-Fi': 'Lo-Fi / Tập Trung',
  'J-Pop': 'J-Pop / City Pop',
  'Phonk': 'Phonk / Gym',
};

const OLD_GENRE_SPAM_RE = /(liên\s*khúc|tuyển\s*tập|nhạc\s*xưa|nhạc\s*vàng|bolero|phòng\s*trà|karaoke|nhạc\s*sống|organ|cải\s*lương|quan\s*họ|1\s*giờ|2\s*giờ|3\s*giờ|full\s*album|nonstop\s*201|8x\s*9x|hoài\s*niệm)/i;

function resolveGenreQueries(genre) {
  const canonical = GENRE_ALIASES[genre] || genre;
  return GENRE_QUERIES[canonical] || [`${canonical} 2025`, `${canonical} modern hits`, `${canonical} top tracks`];
}

function filterGenreTracks(genre, tracks, disSet) {
  const canonical = GENRE_ALIASES[genre] || genre;
  const allowBolero = /bolero/i.test(canonical);
  const allowLong = canonical === 'Lo-Fi / Tập Trung' || canonical === 'Remix / Vinahouse';
  const cleaned = (tracks || []).filter((t) => {
    if (!t || disSet.has(t.id)) return false;
    if (!allowLong && Number(t.durationSec || 0) > 660) return false;
    if (!allowBolero && OLD_GENRE_SPAM_RE.test(`${t.title || ''} ${t.artist || ''}`)) return false;
    return true;
  });
  return cleaned.length ? cleaned : (tracks || []).filter((t) => t && !disSet.has(t.id));
}

const DEFAULT_YOUTH_SECTIONS = [
  { title: 'Thịnh hành · Rap & Nhạc trẻ Việt', queries: ['MCK B Ray Obito Wxrdie', 'tlinh Low G HIEUTHUHAI Wren Evans'] },
  { title: 'New Wave · Underground Việt', queries: ['Lil Liem Kiddi Dangrangto', 'Hoo Eren BIG WIND Lil Liem'] },
  { title: 'V-Pop & R&B nghe mãi không chán', queries: ['Sơn Tùng SOOBIN V-Pop hit mới nhất', 'R&B Việt chill VSTRA Grey D Vũ'] },
];

const MOODS = [
  { title: 'Đêm muộn', query: 'Lil Liem Kiddi chill đêm khuya', color: '#1B283A' },
  { title: 'Buồn', query: 'nhạc Việt buồn chill ballad', color: '#322036' },
  { title: 'Gaming', query: 'Phonk EDM gaming bass', color: '#1A3430' },
  { title: 'Lãng mạn', query: 'R&B Việt tình yêu chill', color: '#3F2230' },
  { title: 'Tập trung', query: 'Lo-Fi chill study beats', color: '#1F3140' },
  { title: 'Party', query: 'Vinahouse hip hop quẩy', color: '#3B2B1C' },
];

const EQ_FREQS = [60, 230, 910, 3600, 14000];
const EQ_LABELS = ['60 Hz (Sub Bass)', '230 Hz (Bass)', '910 Hz (Mid)', '3.6 kHz (Vocal)', '14 kHz (Treble)'];
const EQ_PRESETS = {
  flat: { name: 'Phẳng', bands: [0, 0, 0, 0, 0], bass: 0 },
  bass: { name: 'Siêu Bass', bands: [7, 5, 0, 1, 2], bass: 65 },
  pop: { name: 'Pop', bands: [2, 3, 1, 3, 4], bass: 25 },
  rock: { name: 'Rock', bands: [5, 2, -1, 3, 5], bass: 35 },
  vocal: { name: 'Vocal', bands: [-2, 0, 4, 5, 2], bass: 10 },
};

const PIPED_INSTANCES = ['https://api.piped.private.coffee'];

// ---- Helpers bảo mật (SHA-256 + PKCE S256) ----
const safeKey = (k) => String(k || 'guest').replace(/[^a-zA-Z0-9_-]/g, '_');
async function sha256B64Url(str) {
  const buf = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(str));
  return btoa(String.fromCharCode(...new Uint8Array(buf))).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
}
async function hashPin(pin, salt) {
  let s = `${salt}:${pin}:tecymisut`;
  for (let i = 0; i < 400; i++) s = await sha256B64Url(s);
  return s;
}
function genRandom(len = 64) {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-._~';
  const arr = new Uint8Array(len);
  crypto.getRandomValues(arr);
  return Array.from(arr, (b) => chars[b % chars.length]).join('');
}

// ---- Trạng thái ứng dụng ----
let authState = loadAuth();
let accountKey = authState.session?.userId || 'guest';
let library = loadLibrary(accountKey);
let serverRootCache = {};
let cloudPulled = false;
let unlocked = !hasPin(accountKey);
let pinBuffer = '';
let pinError = '';

const ui = {
  tab: 'home',
  libFilter: 'liked',
  showcaseTier: 'ALL',
  selectedArtist: null,
  selectedPlaylistId: null,
  recapPeriod: 'year',
  recapYear: null,
  recapPeriodInit: false,
  recapOpen: false,
  recapStoryOpen: false,
  recapStoryPage: 0,
  recapFlipDir: '',
  recapVuIdx: null,
  recapVinylSpin: true,
  recapQuizTrackPick: null,
  recapQuizHourPick: null,
  recapArtistStanding: null,
  recapArtistStandingKey: '',
  viewingSavedTicket: null,
  genrePickerOpen: false,
  dislikedOpen: false,
  playerOpen: false,
  lyricsMode: false,
  zenHidden: false,
  queueOpen: false,
  searchQuery: '',
  searchSuggestions: [],
  searchResults: [],
  searchLoading: false,
  homeSections: [],
  homeLoading: false,
  syncStatus: 'idle',
  authError: '',
  authBusy: false,
  myBuildNum: null,
  desktopUpdate: null,
  updateModalOpen: false,
  updateChecking: false,
  updateInstalling: false,
  probingStreams: false,
  streamProbes: [],
  updateMsg: '',
  exportModalOpen: false,
  exportRatio: '9:16', // '9:16' (1080x1920 TikTok/Reels) | '16:9' (1920x1080 Full HD)
  exportClipStartSec: 0,
  exportClipDurSec: 15, // Cho phép cắt tự do từ 3s -> 30s
  exportPreviewing: false,
  exportRecording: false,
  exportBusy: false,
  exportStartMs: 0,
  exportTargetDurSec: 15,
  toast: '',
  // v1.2.31 Profile, Cosmetics, Shop, Social & Live Presence UI state
  settingsOpen: false,
  fullscreen: false,
  lyricsColorOpen: false,
  adminModalOpen: false,
  flexNonce: 1,
  pubFlexNonce: 1,
  shopTab: 'combos',
  shopPreview: null,
  custTab: 'frames',
  titleCat: 'ALL',
  friendsList: [],
  suggestedUsers: [],
  friendQuery: '',
  friendSearchResults: [],
  activeChatFriend: null,
  chatMessages: [],
  socialProfileMap: {},
  lbTab: 'MONTH',
  lbRows: [],
  lbLoading: false,
  commKind: 'all',
  commTracks: [],
  commLoading: false,
  commUploadOpen: false,
  commUploading: false,
  viewingProfile: null,
  loadingProfile: false,
  viewingLikeCount: 0,
  viewingLikedByMe: false,
};

const player = {
  queue: [],
  index: -1,
  track: null,
  playing: false,
  posMs: 0,
  durMs: 0,
  volume: Number(localStorage.getItem('tecymisut_vol') ?? 85),
  prevVolume: 85,
  shuffle: false,
  shuffleBag: [],
  shuffleHistory: [],
  queueLocked: false,
  repeat: 'OFF',
  sleepUntilMs: 0,
  sleepEndOfTrack: false,
  lyrics: null,
  lyricsLoading: false,
  activeLine: -1,
  listenMs: 0,
  lastTick: 0,
  completedRun: false,
};

let ytPlayer = null;
let ytReady = false;
const ytDecks = [null, null];
const ytDecksReady = [false, false];
let activeDeckIdx = 0;
let pendingVideoId = null;
let zenIdleTimer = null;
let toastTimer = null;
let suggestTimer = null;
const localAudios = [
  document.getElementById('local-audio'),
  document.getElementById('local-audio-b') || document.getElementById('local-audio'),
];
let localAudio = localAudios[0];
const localFilesMap = new Map();
let userPaused = false;
let lastGoodTrackId = '';
let lastGoodPosMs = 0;
let ytRetryCount = 0;
let unexpectedPauseTimers = [];
function clearUnexpectedPauseTimers() {
  while (unexpectedPauseTimers.length) clearTimeout(unexpectedPauseTimers.pop());
}
const crossfadeState = {
  active: false,
  timer: null,
  preparedTrackId: '',
  preparedIndex: -1,
  outDeckIdx: -1,
  outIsDirect: false,
};

// Web Audio API EQ + DynamicsCompressor Normalization chain
let audioCtx = null;
let eqFilters = [];
let bassShelf = null;
let normCompressor = null;

function ensureWebAudioEq() {
  if (audioCtx) return;
  try {
    const Ctx = window.AudioContext || window.webkitAudioContext;
    if (!Ctx) return;
    audioCtx = new Ctx();
    bassShelf = audioCtx.createBiquadFilter();
    bassShelf.type = 'lowshelf';
    bassShelf.frequency.value = 85;
    eqFilters = EQ_FREQS.map((f, i) => {
      const b = audioCtx.createBiquadFilter();
      b.type = i === 0 ? 'lowshelf' : i === EQ_FREQS.length - 1 ? 'highshelf' : 'peaking';
      b.frequency.value = f;
      b.Q.value = 1.0;
      return b;
    });
    normCompressor = audioCtx.createDynamicsCompressor();
    // Nối cả Deck A & Deck B vào chung chuỗi EQ + Normalization để không lệch tiếng/vọt âm lượng khi crossfade
    const uniqueEls = [...new Set(localAudios.filter(Boolean))];
    for (const el of uniqueEls) {
      const src = audioCtx.createMediaElementSource(el);
      src.connect(bassShelf);
    }
    let node = bassShelf;
    for (const flt of eqFilters) { node.connect(flt); node = flt; }
    node.connect(normCompressor);
    normCompressor.connect(audioCtx.destination);
    applyAudioLabSettings();
  } catch {}
}

function applyAudioLabSettings() {
  const p = library.profile;
  const on = Boolean(p.eqEnabled);
  const bands = Array.isArray(p.eqBands) && p.eqBands.length === 5 ? p.eqBands : [0, 0, 0, 0, 0];
  if (bassShelf) bassShelf.gain.value = on ? (Number(p.bassBoost || 0) / 100) * 10 : 0;
  eqFilters.forEach((flt, idx) => { flt.gain.value = on ? Number(bands[idx] || 0) : 0; });
  if (normCompressor) {
    const normOn = p.normalizeVolume !== false;
    normCompressor.threshold.value = normOn ? -18 : 0;
    normCompressor.knee.value = normOn ? 24 : 0;
    normCompressor.ratio.value = normOn ? 4 : 1;
    normCompressor.attack.value = 0.008;
    normCompressor.release.value = 0.22;
  }
  const spd = Number(p.playbackSpeed || 1.0);
  for (const el of new Set(localAudios.filter(Boolean))) { el.playbackRate = spd; }
  for (let i = 0; i < ytDecks.length; i++) {
    if (ytDecksReady[i] && ytDecks[i]?.setPlaybackRate) {
      try { ytDecks[i].setPlaybackRate(spd); } catch {}
    }
  }
}

function showToast(msg) {
  ui.toast = msg;
  clearTimeout(toastTimer);
  const el = document.getElementById('toast-box');
  if (el) { el.textContent = msg; el.style.display = 'block'; }
  toastTimer = setTimeout(() => {
    ui.toast = '';
    const el2 = document.getElementById('toast-box');
    if (el2) el2.style.display = 'none';
  }, 2400);
}

// ---- Lưu trữ tách riêng theo tài khoản ----
function loadAuth() {
  try { return JSON.parse(localStorage.getItem('tecymisut_auth_v1') || '{}'); } catch { return {}; }
}
function saveAuth() { localStorage.setItem('tecymisut_auth_v1', JSON.stringify(authState)); }
function defaultEconomy() {
  return {
    gems: 0,
    ownedFrames: [],
    ownedNameEffects: [],
    ownedNameFonts: [],
    ownedCardEffects: [],
    ownedBanners: [],
    claimedTitleIds: [],
    notifiedTitleIds: [],
    claimedQuestKeys: [],
    dailyDateKey: '',
    dailyLikes: 0,
    dailyProfileLikes: 0,
    dailyMusicChats: 0,
    weeklyKey: '',
    weeklyLikes: 0,
    weeklyProfileLikes: 0,
    weeklyMusicChats: 0,
    likedProfileIds: [],
    totalMusicChatsSent: 0,
    communityUploadCount: 0,
    snowballs: 0,
    eventTickets: 2,
    gachaTickets: 1,
    gachaNamePityMythic: 0,
    gachaNamePityLegend: 0,
    gachaNameTotalPulls: 0,
    eventGamesPlayed: 0,
    eventBestScore: 0,
    updatedAtMs: 0,
  };
}
function defaultProfile() {
  return {
    name: 'user',
    avatarPath: null,
    selectedGenres: [],
    onboardingDone: true,
    uiStyle: 'DEFAULT',
    navBarStyle: 'LIQUID_3_1',
    language: 'VI',
    lowSpecMode: false,
    vinylMode: true,
    landscapePlayerStyle: 'STANDARD',
    landscapeLyricsOnLeft: false,
    lyricsStyle: 'CLASSIC',
    lyricsColorHex: 0xFFFFFFFF,
    crossfadeSec: 5,
    normalizeVolume: true,
    minimizeToTray: true,
    discordRpcEnabled: true,
    discordClientId: '',
    streamMode: 'AUTO_FASTEST',
    searchScope: 'ALL',
    lyricOffsetMs: 0,
    eqEnabled: true,
    eqPreset: 'flat',
    eqBands: [0, 0, 0, 0, 0],
    bassBoost: 0,
    playbackSpeed: 1.0,
    profileCardColorHex: 0xFF142E27,
    avatarFrame: 'NONE',
    nameEffect: 'DEFAULT',
    nameFont: 'DEFAULT',
    profileCardEffect: 'NONE',
    profileBanner: 'BANNER_DEFAULT',
    selectedTitleId: null,
    profileUpdatedAtMs: 0,
    nameUpdatedAtMs: 0,
    economy: defaultEconomy(),
    joinedAtMs: Date.now(),
  };
}
function defaultLibrary() {
  return { liked: [], disliked: [], recent: [], playlists: [], linkedCollections: [], searchHistory: [], listenEvents: [], lyricsOffsets: {}, savedRecapTickets: [], profile: defaultProfile() };
}
function loadLibrary(key) {
  try {
    const raw = localStorage.getItem(`tecymisut_lib_${safeKey(key)}`);
    if (!raw) return defaultLibrary();
    const parsed = JSON.parse(raw);
    return {
      ...defaultLibrary(),
      ...parsed,
      playlists: Array.isArray(parsed.playlists) ? parsed.playlists : [],
      linkedCollections: Array.isArray(parsed.linkedCollections) ? parsed.linkedCollections : [],
      lyricsOffsets: parsed.lyricsOffsets && typeof parsed.lyricsOffsets === 'object' ? parsed.lyricsOffsets : {},
      savedRecapTickets: Array.isArray(parsed.savedRecapTickets) ? parsed.savedRecapTickets.slice(0, 24) : [],
      profile: {
        ...defaultProfile(),
        ...(parsed.profile || {}),
        avatarFrame: isExperimentalFrame(FRAME_BY_ID[parsed.profile?.avatarFrame]) ? 'NONE' : (parsed.profile?.avatarFrame || 'NONE'),
        economy: { ...defaultEconomy(), ...(parsed.profile?.economy || {}) },
      },
    };
  } catch { return defaultLibrary(); }
}
let lgSheenRaf = 0;
let lgLastEl = null;
function clearLgSheen() {
  if (lgSheenRaf) { cancelAnimationFrame(lgSheenRaf); lgSheenRaf = 0; }
  if (lgLastEl) { lgLastEl.style.setProperty('--lg-glow', '0'); lgLastEl = null; }
}
function syncBodyThemeClasses() {
  clearLgSheen();
  const style = library.profile?.uiStyle || 'DEFAULT';
  const lowSpec = Boolean(library.profile?.lowSpecMode);
  if (lowSpec) clearLiquidNavState();
  document.body.classList.toggle('glass', style === 'LIQUID_GLASS' || style === 'LIQUID_GLASS_26' || style === 'MOTION_PRO' || style === 'TRANSLUCENT_GLASS');
  document.body.classList.toggle('liquid26', style === 'LIQUID_GLASS_26');
  document.body.classList.toggle('motion-pro', style === 'MOTION_PRO');
  document.body.classList.toggle('translucent-glass', style === 'TRANSLUCENT_GLASS');
  document.body.classList.toggle('classic', style === 'CLASSIC');
  document.body.classList.toggle('low-spec', lowSpec);
}

function saveLibrary(triggerCloud = true) {
  localStorage.setItem(`tecymisut_lib_${safeKey(accountKey)}`, JSON.stringify(library));
  syncBodyThemeClasses();
  applyAudioLabSettings();
  if (triggerCloud && authState.session && cloudPulled) {
    scheduleCloudUpload();
    scheduleShowcaseSync();
  }
}

// ---- PIN bảo vệ ----
function pinStoreKey(k) { return `tecymisut_pin_${safeKey(k)}`; }
function hasPin(k) { return Boolean(localStorage.getItem(pinStoreKey(k))); }
async function setAccountPin(pin) {
  const salt = genRandom(16);
  const hash = await hashPin(pin, salt);
  localStorage.setItem(pinStoreKey(accountKey), JSON.stringify({ salt, hash, fails: 0, until: 0 }));
}
function clearAccountPin() { localStorage.removeItem(pinStoreKey(accountKey)); }
async function verifyAccountPin(pin) {
  const rec = JSON.parse(localStorage.getItem(pinStoreKey(accountKey)) || 'null');
  if (!rec) return { ok: true };
  if (rec.until > Date.now()) return { ok: false, msg: `Thử lại sau ${Math.ceil((rec.until - Date.now()) / 1000)}s` };
  const h = await hashPin(pin, rec.salt);
  if (h === rec.hash) { rec.fails = 0; rec.until = 0; localStorage.setItem(pinStoreKey(accountKey), JSON.stringify(rec)); return { ok: true }; }
  rec.fails = (rec.fails || 0) + 1;
  if (rec.fails >= 5) { rec.fails = 0; rec.until = Date.now() + 30000; }
  localStorage.setItem(pinStoreKey(accountKey), JSON.stringify(rec));
  return { ok: false, msg: rec.until > Date.now() ? 'Khoá tạm 30 giây' : `Sai PIN (còn ${5 - rec.fails} lần)` };
}

// ---- Supabase Google PKCE + Cloud Sync ----
async function startGoogleLogin() {
  ui.authBusy = true; ui.authError = ''; render();
  try {
    const verifier = genRandom(64);
    const challenge = await sha256B64Url(verifier);
    sessionStorage.setItem('tecymisut_pkce_verifier', verifier);
    const redirect = IS_TAURI ? 'http://127.0.0.1:43821/auth-callback' : `${window.location.origin}${window.location.pathname}`;
    const url = `${SUPABASE_URL}/auth/v1/authorize?provider=google&redirect_to=${encodeURIComponent(redirect)}&code_challenge=${challenge}&code_challenge_method=S256`;
    if (IS_TAURI) {
      const code = await tauriInvoke()('start_google_oauth', { authUrl: url });
      await exchangeCode(code, verifier);
    } else { window.location.href = url; }
  } catch (e) {
    ui.authBusy = false;
    ui.authError = String(e?.message || e || 'Không đăng nhập được Google');
    render();
  }
}

async function exchangeCode(code, verifier) {
  const res = await fetch(`${SUPABASE_URL}/auth/v1/token?grant_type=pkce`, {
    method: 'POST',
    headers: { apikey: SUPABASE_KEY, 'Content-Type': 'application/json' },
    body: JSON.stringify({ auth_code: code, code_verifier: verifier }),
  });
  const data = await res.json();
  if (!res.ok || !data.access_token) throw new Error(data.error_description || data.msg || 'Lỗi xác thực Google');
  const u = data.user || {};
  const meta = u.user_metadata || {};
  authState = {
    guest: false,
    session: {
      userId: u.id, email: u.email || '',
      displayName: meta.full_name || meta.name || (u.email || '').split('@')[0] || 'user',
      avatarUrl: meta.avatar_url || meta.picture || null,
      accessToken: data.access_token, refreshToken: data.refresh_token,
      expiresAtSec: data.expires_at || Math.floor(Date.now() / 1000) + 3500,
    },
  };
  saveAuth();
  accountKey = authState.session.userId;
  library = loadLibrary(accountKey);
  if ((library.profile.name === 'user' || !library.profile.nameUpdatedAtMs) && library.profile.name === 'user' && authState.session.displayName) {
    library.profile.name = authState.session.displayName;
  }
  if (!library.profile.avatarPath && authState.session.avatarUrl) library.profile.avatarPath = authState.session.avatarUrl;
  unlocked = !hasPin(accountKey);
  ui.authBusy = false;
  saveLibrary(false); render();
  await pullAndSyncCloud();
  loadHomeFeed();
}

async function ensureToken() {
  const s = authState.session;
  if (!s) return null;
  if (Date.now() / 1000 < (s.expiresAtSec || 0) - 120) return s;
  const res = await fetch(`${SUPABASE_URL}/auth/v1/token?grant_type=refresh_token`, {
    method: 'POST',
    headers: { apikey: SUPABASE_KEY, 'Content-Type': 'application/json' },
    body: JSON.stringify({ refresh_token: s.refreshToken }),
  });
  if (res.status === 400 || res.status === 401 || res.status === 403) { signOut(false); return null; }
  const data = await res.json();
  if (res.ok && data.access_token) {
    s.accessToken = data.access_token;
    s.refreshToken = data.refresh_token || s.refreshToken;
    s.expiresAtSec = data.expires_at || Math.floor(Date.now() / 1000) + 3500;
    saveAuth();
  }
  return s;
}

async function pullAndSyncCloud() {
  const s = await ensureToken();
  if (!s) return;
  ui.syncStatus = 'syncing'; render();
  try {
    const [res, ownSc] = await Promise.all([
      fetch(`${SUPABASE_URL}/rest/v1/library_backups?select=data,updated_at&user_id=eq.${s.userId}`, {
        headers: { apikey: SUPABASE_KEY, Authorization: `Bearer ${s.accessToken}` },
      }),
      fetchLatestOwnShowcase(s.userId).catch(() => null),
    ]);
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const rows = await res.json();
    if (rows?.[0]?.data) { serverRootCache = rows[0].data; mergeCloudBackup(rows[0].data); }
    if (ownSc) mergeOwnShowcase(ownSc);
    cloudPulled = true;
    await uploadCloudBackup();
    syncSocialIdentityNow();
    ui.syncStatus = 'synced';
  } catch { ui.syncStatus = 'error'; }
  render();
}

function mergeEconomy(loc, cld) {
  const l = { ...defaultEconomy(), ...(loc || {}) };
  const c = { ...defaultEconomy(), ...(cld || {}) };
  const uniq = (a, b) => [...new Set([...(a || []), ...(b || [])])];
  const cloudNewer = Number(c.updatedAtMs || 0) > Number(l.updatedAtMs || 0);
  return {
    ...l,
    gems: cloudNewer ? Math.max(0, Number(c.gems || 0)) : Math.max(0, Number(l.gems || 0)),
    ownedFrames: uniq(l.ownedFrames, c.ownedFrames),
    ownedNameEffects: uniq(l.ownedNameEffects, c.ownedNameEffects),
    ownedNameFonts: uniq(l.ownedNameFonts, c.ownedNameFonts),
    ownedCardEffects: uniq(l.ownedCardEffects, c.ownedCardEffects),
    ownedBanners: uniq(l.ownedBanners, c.ownedBanners),
    claimedTitleIds: uniq(l.claimedTitleIds, c.claimedTitleIds),
    notifiedTitleIds: uniq(l.notifiedTitleIds, c.notifiedTitleIds),
    claimedQuestKeys: uniq(l.claimedQuestKeys, c.claimedQuestKeys),
    likedProfileIds: uniq(l.likedProfileIds, c.likedProfileIds),
    totalMusicChatsSent: Math.max(Number(l.totalMusicChatsSent || 0), Number(c.totalMusicChatsSent || 0)),
    communityUploadCount: Math.max(Number(l.communityUploadCount || 0), Number(c.communityUploadCount || 0)),
    snowballs: cloudNewer ? Math.max(0, Number(c.snowballs || 0)) : Math.max(0, Number(l.snowballs || 0)),
    eventTickets: cloudNewer ? Math.max(0, Number(c.eventTickets ?? 2)) : Math.max(0, Number(l.eventTickets ?? 2)),
    gachaTickets: cloudNewer ? Math.max(0, Number(c.gachaTickets ?? 1)) : Math.max(0, Number(l.gachaTickets ?? 1)),
    gachaNamePityMythic: cloudNewer ? Number(c.gachaNamePityMythic || 0) : Number(l.gachaNamePityMythic || 0),
    gachaNamePityLegend: cloudNewer ? Number(c.gachaNamePityLegend || 0) : Number(l.gachaNamePityLegend || 0),
    gachaNameTotalPulls: Math.max(Number(l.gachaNameTotalPulls || 0), Number(c.gachaNameTotalPulls || 0)),
    eventGamesPlayed: Math.max(Number(l.eventGamesPlayed || 0), Number(c.eventGamesPlayed || 0)),
    eventBestScore: Math.max(Number(l.eventBestScore || 0), Number(c.eventBestScore || 0)),
    dailyDateKey: l.dailyDateKey >= c.dailyDateKey ? l.dailyDateKey : c.dailyDateKey,
    dailyLikes: l.dailyDateKey === c.dailyDateKey ? Math.max(l.dailyLikes || 0, c.dailyLikes || 0) : (l.dailyDateKey > c.dailyDateKey ? l.dailyLikes : c.dailyLikes),
    dailyProfileLikes: l.dailyDateKey === c.dailyDateKey ? Math.max(l.dailyProfileLikes || 0, c.dailyProfileLikes || 0) : (l.dailyDateKey > c.dailyDateKey ? l.dailyProfileLikes : c.dailyProfileLikes),
    dailyMusicChats: l.dailyDateKey === c.dailyDateKey ? Math.max(l.dailyMusicChats || 0, c.dailyMusicChats || 0) : (l.dailyDateKey > c.dailyDateKey ? l.dailyMusicChats : c.dailyMusicChats),
    weeklyKey: l.weeklyKey >= c.weeklyKey ? l.weeklyKey : c.weeklyKey,
    weeklyLikes: l.weeklyKey === c.weeklyKey ? Math.max(l.weeklyLikes || 0, c.weeklyLikes || 0) : (l.weeklyKey > c.weeklyKey ? l.weeklyLikes : c.weeklyLikes),
    weeklyProfileLikes: l.weeklyKey === c.weeklyKey ? Math.max(l.weeklyProfileLikes || 0, c.weeklyProfileLikes || 0) : (l.weeklyKey > c.weeklyKey ? l.weeklyProfileLikes : c.weeklyProfileLikes),
    weeklyMusicChats: l.weeklyKey === c.weeklyKey ? Math.max(l.weeklyMusicChats || 0, c.weeklyMusicChats || 0) : (l.weeklyKey > c.weeklyKey ? l.weeklyMusicChats : c.weeklyMusicChats),
    updatedAtMs: Math.max(Number(l.updatedAtMs || 0), Number(c.updatedAtMs || 0)),
  };
}

function mergeOwnShowcase(sc) {
  if (!sc) return;
  const lp = library.profile;
  const scNewer = Number(sc.profileUpdatedAtMs || 0) > Number(lp.profileUpdatedAtMs || 0)
    || (!lp.profileUpdatedAtMs && (sc.avatarFrame !== 'NONE' || sc.profileCardEffect !== 'NONE' || sc.nameFont !== 'DEFAULT'));
  const scNameNewer = Number(sc.nameUpdatedAtMs || 0) > Number(lp.nameUpdatedAtMs || 0)
    || (!lp.nameUpdatedAtMs && lp.name === 'user' && sc.displayName);
  library.profile = {
    ...lp,
    name: scNameNewer && sc.displayName ? sc.displayName : lp.name,
    nameUpdatedAtMs: Math.max(Number(lp.nameUpdatedAtMs || 0), Number(sc.nameUpdatedAtMs || 0)),
    avatarPath: (scNewer && sc.avatarUrl) ? sc.avatarUrl : (lp.avatarPath || sc.avatarUrl || null),
    profileCardColorHex: scNewer ? (sc.cardColorHex || lp.profileCardColorHex) : lp.profileCardColorHex,
    avatarFrame: scNewer ? (sc.avatarFrame || lp.avatarFrame) : lp.avatarFrame,
    nameEffect: scNewer ? (sc.nameEffect || lp.nameEffect) : lp.nameEffect,
    nameFont: scNewer ? (sc.nameFont || lp.nameFont) : lp.nameFont,
    profileCardEffect: scNewer ? (sc.profileCardEffect || lp.profileCardEffect) : lp.profileCardEffect,
    profileBanner: scNewer ? (sc.profileBanner || lp.profileBanner || 'BANNER_DEFAULT') : (lp.profileBanner || 'BANNER_DEFAULT'),
    selectedTitleId: scNewer ? (sc.titleId ?? lp.selectedTitleId) : lp.selectedTitleId,
    profileUpdatedAtMs: Math.max(Number(lp.profileUpdatedAtMs || 0), Number(sc.profileUpdatedAtMs || 0)),
    economy: mergeEconomy(lp.economy, sc.economy),
  };
  saveLibrary(false);
}

function mergeCloudBackup(root) {
  const nat = root.native || {};
  const map = new Map();
  for (const row of root.tracks || []) {
    if (row?.[0]) map.set(row[0], { id: row[0], title: row[1] || '', artist: row[2] || '', durationSec: row[4] || 0, thumbUrl: row[5] || null, source: 'YOUTUBE' });
  }
  const zyxLiked = (root.liked || []).map((r) => map.get(r?.[0])).filter(Boolean);
  const zyxEvents = (root.history || []).map((r) => {
    const t = map.get(r?.[0]);
    if (!t) return null;
    const secs = r[6] ?? Math.max(t.durationSec || 180, 180);
    return { trackId: t.id, title: t.title, artist: t.artist, thumbUrl: t.thumbUrl, timestampMs: r[1] || 0, listenedSec: secs, completed: true };
  }).filter(Boolean);
  const uniqBy = (arr, fn) => { const s = new Set(); return arr.filter((x) => { const k = fn(x); if (!k || s.has(k)) return false; s.add(k); return true; }); };
  const disliked = uniqBy([...(library.disliked || []), ...(nat.disliked || [])], (t) => t.id);
  const disSet = new Set(disliked.map((t) => t.id));
  library.disliked = disliked;
  library.liked = uniqBy([...(library.liked || []), ...(nat.liked || []), ...zyxLiked], (t) => t.id).filter((t) => !disSet.has(t.id));
  library.recent = uniqBy([...(library.recent || []), ...(nat.recent || [])], (t) => t.id).filter((t) => !disSet.has(t.id)).slice(0, 300);
  library.playlists = uniqBy([...(library.playlists || []), ...(nat.playlists || [])], (p) => p.id);
  library.linkedCollections = uniqBy([...(library.linkedCollections || []), ...(nat.linkedCollections || [])], (c) => c.sourceUrl);
  library.listenEvents = uniqBy([...(library.listenEvents || []), ...(nat.listenEvents || []), ...zyxEvents], (e) => `${e.trackId}:${e.timestampMs}`)
    .sort((a, b) => (b.timestampMs || 0) - (a.timestampMs || 0)).slice(0, 5000);
  const mergedOffsets = {};
  for (const [k, v] of Object.entries(nat.lyricsOffsets || {})) {
    const num = Math.max(-15000, Math.min(15000, Math.round(Number(v) || 0)));
    if (k && num !== 0) mergedOffsets[k] = num;
  }
  for (const [k, v] of Object.entries(library.lyricsOffsets || {})) {
    const num = Math.max(-15000, Math.min(15000, Math.round(Number(v) || 0)));
    if (k && num !== 0) mergedOffsets[k] = num;
  }
  const offKeys = Object.keys(mergedOffsets);
  if (offKeys.length > 300) {
    for (const oldKey of offKeys.slice(0, offKeys.length - 300)) delete mergedOffsets[oldKey];
  }
  library.lyricsOffsets = mergedOffsets;
  const ticketMap = new Map();
  for (const tk of [...(nat.savedRecapTickets || []), ...(library.savedRecapTickets || [])]) {
    if (!tk?.id) continue;
    const prev = ticketMap.get(tk.id);
    if (!prev || Number(tk.savedAtMs || 0) >= Number(prev.savedAtMs || 0)) ticketMap.set(tk.id, tk);
  }
  library.savedRecapTickets = [...ticketMap.values()]
    .sort((a, b) => Number(b.savedAtMs || 0) - Number(a.savedAtMs || 0))
    .slice(0, 24);
  if (nat.profile) {
    const lp = library.profile;
    const cp = nat.profile;
    const cloudHasId = Number(cp.profileUpdatedAtMs || 0) > 0 || (cp.avatarFrame && cp.avatarFrame !== 'NONE') || (cp.nameFont && cp.nameFont !== 'DEFAULT') || (cp.profileCardEffect && cp.profileCardEffect !== 'NONE');
    const cloudNewer = Number(cp.profileUpdatedAtMs || 0) > Number(lp.profileUpdatedAtMs || 0) || (!lp.profileUpdatedAtMs && cloudHasId);
    const cloudNameNewer = Number(cp.nameUpdatedAtMs || 0) > Number(lp.nameUpdatedAtMs || 0)
      || (!lp.nameUpdatedAtMs && lp.name === 'user' && cp.name);
    library.profile = {
      ...lp,
      name: (cloudNameNewer && cp.name) ? cp.name : lp.name,
      nameUpdatedAtMs: Math.max(Number(lp.nameUpdatedAtMs || 0), Number(cp.nameUpdatedAtMs || 0)),
      avatarPath: (cloudNewer && cp.avatarPath && /^https?:\/\//i.test(cp.avatarPath)) ? cp.avatarPath : (lp.avatarPath || cp.avatarPath || authState.session?.avatarUrl || null),
      selectedGenres: uniqBy([...(lp.selectedGenres || []), ...(cp.selectedGenres || [])], (x) => x),
      uiStyle: cp.uiStyle || lp.uiStyle,
      navBarStyle: lp.navBarStyle || 'LIQUID_3_1',
      language: cloudNewer ? (cp.language || lp.language) : lp.language,
      lowSpecMode: Boolean(lp.lowSpecMode),
      vinylMode: cp.vinylMode ?? lp.vinylMode,
      landscapePlayerStyle: cp.landscapePlayerStyle || lp.landscapePlayerStyle,
      landscapeLyricsOnLeft: cp.landscapeLyricsOnLeft ?? lp.landscapeLyricsOnLeft,
      lyricsStyle: cp.lyricsStyle || lp.lyricsStyle || 'CLASSIC',
      lyricsColorHex: Number(cp.lyricsColorHex || lp.lyricsColorHex || 0xFFFFFFFF) >>> 0,
      crossfadeSec: typeof cp.crossfadeSec === 'number' ? cp.crossfadeSec : (lp.crossfadeSec ?? 5),
      normalizeVolume: typeof cp.normalizeVolume === 'boolean' ? cp.normalizeVolume : (lp.normalizeVolume ?? true),
      streamMode: cp.streamMode || lp.streamMode || 'AUTO_FASTEST',
      searchScope: cp.searchScope || lp.searchScope || 'ALL',
      profileCardColorHex: cloudNewer ? (cp.profileCardColorHex ?? lp.profileCardColorHex) : lp.profileCardColorHex,
      avatarFrame: cloudNewer ? (cp.avatarFrame || lp.avatarFrame) : lp.avatarFrame,
      nameEffect: cloudNewer ? (cp.nameEffect || lp.nameEffect) : lp.nameEffect,
      nameFont: cloudNewer ? (cp.nameFont || lp.nameFont) : lp.nameFont,
      profileCardEffect: cloudNewer ? (cp.profileCardEffect || lp.profileCardEffect) : lp.profileCardEffect,
      selectedTitleId: cloudNewer ? (cp.selectedTitleId ?? lp.selectedTitleId) : lp.selectedTitleId,
      profileUpdatedAtMs: Math.max(Number(lp.profileUpdatedAtMs || 0), Number(cp.profileUpdatedAtMs || 0)),
      economy: mergeEconomy(lp.economy, cp.economy),
    };
  }
  saveLibrary(false);
}

let showcaseTimer = null;
function buildOwnShowcasePayload() {
  const s = authState.session;
  if (!s) return null;
  const p = library.profile;
  const all = buildRecap('all');
  const mon = buildRecap('month');
  const artMap = new Map();
  for (const e of library.listenEvents || []) {
    const a = String(e.artist || '').split(',')[0].trim();
    if (!a) continue;
    const cur = artMap.get(a) || { artist: a, playCount: 0, totalSec: 0, thumbUrl: e.thumbUrl || null };
    if (e.completed) cur.playCount++;
    cur.totalSec += e.listenedSec || 0;
    artMap.set(a, cur);
  }
  const topArtists = [...artMap.values()]
    .filter((a) => a.playCount > 0)
    .sort((a, b) => (b.totalSec || 0) - (a.totalSec || 0) || b.playCount - a.playCount)
    .slice(0, 3);
  const nowPlaying = player.track ? {
    trackId: player.track.id,
    title: player.track.title,
    artist: player.track.artist,
    thumbUrl: player.track.thumbUrl || null,
    isPlaying: Boolean(player.playing),
    updatedAtMs: Date.now(),
  } : null;
  const rankedSecMap = new Map();
  const rankedMetaMap = new Map();
  const allKnownTracks = [
    ...(library.recent || []),
    ...(library.liked || []),
    ...(library.playlists || []).flatMap((pl) => pl.tracks || []),
    ...(library.linkedCollections || []).flatMap((col) => col.tracks || []),
  ];
  for (const tk of allKnownTracks) {
    if (tk?.id && !rankedMetaMap.has(tk.id)) rankedMetaMap.set(tk.id, tk);
  }
  for (const ev of (library.listenEvents || [])) {
    if (!ev?.trackId) continue;
    const prev = rankedSecMap.get(ev.trackId) || { sec: 0, plays: 0 };
    prev.sec += Math.max(0, Number(ev.listenedSec || 0));
    prev.plays += 1;
    rankedSecMap.set(ev.trackId, prev);
    if (!rankedMetaMap.has(ev.trackId)) {
      rankedMetaMap.set(ev.trackId, { id: ev.trackId, title: ev.title || 'Track', artist: ev.artist || '', thumbUrl: ev.thumbUrl || null });
    }
  }
  const rankedTracks = [...rankedSecMap.entries()]
    .filter(([, v]) => v.sec >= 600)
    .sort((a, b) => b[1].sec - a[1].sec)
    .slice(0, 80)
    .map(([tid, v]) => {
      const m = rankedMetaMap.get(tid) || {};
      return { trackId: tid, title: m.title || 'Track', artist: m.artist || '', thumbUrl: m.thumbUrl || null, playCount: v.plays, totalSec: v.sec };
    });
  const safeFrame = isExperimentalFrame(FRAME_BY_ID[p.avatarFrame]) ? 'NONE' : (p.avatarFrame || 'NONE');
  return {
    userId: s.userId,
    friendCode: friendCodeOf(s.userId),
    displayName: p.name || s.displayName || 'Member',
    avatarUrl: p.avatarPath && /^https?:\/\//i.test(p.avatarPath) ? p.avatarPath : (s.avatarUrl || null),
    cardColorHex: Number(p.profileCardColorHex || 0xFF142E27),
    avatarFrame: safeFrame,
    nameEffect: p.nameEffect || 'DEFAULT',
    nameFont: p.nameFont || 'DEFAULT',
    profileCardEffect: p.profileCardEffect || 'NONE',
    profileBanner: p.profileBanner || 'BANNER_DEFAULT',
    titleId: p.selectedTitleId || null,
    totalSeconds: all.totalSec,
    monthSeconds: mon.totalSec,
    totalPlays: all.totalPlays,
    monthPlays: mon.totalPlays,
    monthKey: `${new Date().getFullYear()}-${String(new Date().getMonth() + 1).padStart(2, '0')}`,
    topTracks: all.top.slice(0, 3),
    rankedTracks,
    topArtists,
    profileUpdatedAtMs: Number(p.profileUpdatedAtMs || 0),
    nameUpdatedAtMs: Number(p.nameUpdatedAtMs || 0),
    economy: p.economy,
    nowPlaying,
  };
}

function scheduleShowcaseSync() {
  if (!authState.session) return;
  clearTimeout(showcaseTimer);
  showcaseTimer = setTimeout(() => {
    const sc = buildOwnShowcasePayload();
    if (sc && authState.session) syncPublicProfileShowcase(authState.session, sc).catch(() => {});
  }, 900);
}

function syncSocialIdentityNow() {
  const s = authState.session;
  if (!s) return;
  const sc = buildOwnShowcasePayload();
  if (!sc) return;
  syncDirectoryEntry(s, sc.displayName, sc.avatarUrl).catch(() => {});
  syncListeningStats(s, sc.displayName, sc.avatarUrl, sc.totalSeconds, sc.monthSeconds, sc.totalPlays, sc.topArtists[0]?.artist || null).catch(() => {});
  syncPublicProfileShowcase(s, sc).catch(() => {});
}

// 4-minute presence heartbeat so live Now Playing stays fresh during long sessions
setInterval(() => {
  if (authState.session && player.playing && player.track) scheduleShowcaseSync();
}, 4 * 60_000);

let uploadTimer = null;
function scheduleCloudUpload() {
  clearTimeout(uploadTimer);
  uploadTimer = setTimeout(() => uploadCloudBackup().catch(() => {}), 10000);
}
async function uploadCloudBackup() {
  const s = await ensureToken();
  if (!s || !cloudPulled) return;
  const merged = { ...serverRootCache, native: library };
  const res = await fetch(`${SUPABASE_URL}/rest/v1/library_backups?on_conflict=user_id`, {
    method: 'POST',
    headers: { apikey: SUPABASE_KEY, Authorization: `Bearer ${s.accessToken}`, 'Content-Type': 'application/json', Prefer: 'resolution=merge-duplicates,return=minimal' },
    body: JSON.stringify({ data: merged, updated_at: new Date().toISOString() }),
  });
  if (res.ok) serverRootCache = merged;
}

async function signOut(globalAll = false) {
  const old = authState.session;
  authState = { guest: true, session: null };
  saveAuth();
  accountKey = 'guest';
  library = loadLibrary('guest');
  cloudPulled = false; serverRootCache = {};
  unlocked = !hasPin('guest');
  saveLibrary(false); render(); loadHomeFeed();
  if (old) {
    fetch(`${SUPABASE_URL}/auth/v1/logout?scope=${globalAll ? 'global' : 'local'}`, {
      method: 'POST', headers: { apikey: SUPABASE_KEY, Authorization: `Bearer ${old.accessToken}` },
    }).catch(() => {});
  }
}

// ---- Tìm kiếm & Gợi ý YouTube / YouTube Music ----
function activeSearchScope() {
  const s = library?.profile?.searchScope;
  return (s === 'YT_MUSIC' || s === 'YOUTUBE') ? s : 'ALL';
}

async function fetchPipedSearch(base, query, filter) {
  const r = await fetch(`${base}/search?q=${encodeURIComponent(query)}&filter=${filter}`);
  if (!r.ok) return [];
  const d = await r.json();
  return (d.items || []).map((x) => {
    const id = (x.url || '').split('v=')[1]?.slice(0, 11);
    if (!id) return null;
    return {
      id,
      title: x.title || '',
      artist: x.uploaderName || (filter === 'videos' ? 'YouTube' : 'YouTube Music'),
      durationSec: x.duration || 0,
      thumbUrl: x.thumbnail || `https://i.ytimg.com/vi/${id}/hqdefault.jpg`,
      source: 'YOUTUBE',
    };
  }).filter(Boolean);
}

async function searchSongs(query, scope = activeSearchScope()) {
  if (IS_TAURI) {
    try {
      const rows = await tauriInvoke()('yt_search', { query, scope });
      if (Array.isArray(rows) && rows.length) return rows;
    } catch {}
  }
  for (const base of PIPED_INSTANCES) {
    try {
      let items = [];
      if (scope === 'YOUTUBE') {
        items = await fetchPipedSearch(base, query, 'videos');
      } else if (scope === 'YT_MUSIC') {
        items = await fetchPipedSearch(base, query, 'music_songs');
      } else {
        const [ytm, yt] = await Promise.all([
          fetchPipedSearch(base, query, 'music_songs').catch(() => []),
          fetchPipedSearch(base, query, 'videos').catch(() => []),
        ]);
        items = mergeInterleaved([ytm, yt], 40);
      }
      if (items.length) return items;
    } catch {}
  }
  return [];
}

async function fetchSuggestions(query) {
  const q = query.trim();
  if (!q || !IS_TAURI) return [];
  try {
    const list = await tauriInvoke()('yt_suggest', { query: q });
    return Array.isArray(list) ? list : [];
  } catch { return []; }
}

function mergeInterleaved(batches, limit = 18) {
  const out = [];
  const seen = new Set();
  const maxLen = Math.max(0, ...batches.map((b) => b.length));
  for (let i = 0; i < maxLen && out.length < limit; i++) {
    for (const b of batches) {
      const t = b[i];
      if (t && !seen.has(t.id)) {
        seen.add(t.id);
        out.push(t);
        if (out.length >= limit) break;
      }
    }
  }
  return out;
}

async function loadHomeFeed(rotateQueries = false) {
  ui.homeLoading = true; render();
  const disSet = new Set((library.disliked || []).map((x) => x.id));
  const picked = library.profile.selectedGenres || [];
  const specs = picked.length
    ? picked.map((g) => {
      const qs = resolveGenreQueries(g);
      const ordered = rotateQueries && qs.length > 1 ? [...qs.slice(1), qs[0]] : qs;
      return { genre: g, title: `Đề xuất · ${g}`, queries: ordered.slice(0, 3) };
    })
    : DEFAULT_YOUTH_SECTIONS.map((s) => ({ genre: '', ...s }));
  const built = await Promise.all(specs.map(async (sec) => {
    const batches = await Promise.all(sec.queries.map((q) => searchSongs(q).catch(() => [])));
    const merged = mergeInterleaved(batches, 30);
    const tracks = sec.genre ? filterGenreTracks(sec.genre, merged, disSet).slice(0, 24) : merged.filter((t) => !disSet.has(t.id)).slice(0, 20);
    return tracks.length ? { title: sec.title, tracks } : null;
  }));
  let finalSections = built.filter(Boolean);
  if (!finalSections.length && picked.length) {
    const fallback = await Promise.all(DEFAULT_YOUTH_SECTIONS.map(async (sec) => {
      const batches = await Promise.all(sec.queries.map((q) => searchSongs(q).catch(() => [])));
      const tracks = mergeInterleaved(batches, 24).filter((t) => !disSet.has(t.id)).slice(0, 18);
      return tracks.length ? { title: sec.title, tracks } : null;
    }));
    finalSections = fallback.filter(Boolean);
  }
  if (finalSections.length || !ui.homeSections.length) {
    ui.homeSections = finalSections;
  }
  ui.homeLoading = false;
  render();
}

let ytAutoplayTimer = null;
let lastEndedKey = '';
let lastEndedAt = 0;
let consecutiveErrors = 0;
let lastBgPos = -1;
let stuckEndTicks = 0;
let stallTicks = 0;
let ytRetriedTrackId = null;
let lastPlaybackSaveAt = 0;
let sheetJustOpened = false;
let trackSlideDir = '';
let prevTrackThumbUrl = '';
let prevTrackSwapDir = 'next';
let prevTrackSwapAt = 0;
const PLAYBACK_STORAGE_KEY = 'tecymisut_playback_v1';
const TAB_ORDER = ['home', 'search', 'rank', 'library', 'audiolab', 'friends', 'leaderboard', 'shop', 'community', 'xmas', 'namegacha', 'profile', 'customize', 'quests'];
const CORE_PAGER_TABS = ['home', 'search', 'rank', 'library', 'profile'];
const paneScrollMap = Object.create(null);
const isDirectAudio = (t) => Boolean(t && (t.source === 'LOCAL' || t.source === 'COMMUNITY'));

function savePlaybackState(force = false) {
  if (!player.track) return;
  const now = Date.now();
  if (!force && now - lastPlaybackSaveAt < 8000) return;
  lastPlaybackSaveAt = now;
  try {
    const q = player.queue.length ? player.queue : [player.track];
    const idx = player.index >= 0 && player.index < q.length ? player.index : Math.max(0, q.findIndex((x) => x.id === player.track.id));
    const maxQ = 100;
    const start = q.length > maxQ ? Math.max(0, Math.min(idx - 50, q.length - maxQ)) : 0;
    const sliced = q.slice(start, start + maxQ).filter((x) => x && x.source !== 'LOCAL');
    const adjIdx = Math.max(0, sliced.findIndex((x) => x.id === player.track.id));
    if (player.track.source === 'LOCAL') return;
    localStorage.setItem(PLAYBACK_STORAGE_KEY, JSON.stringify({
      track: player.track,
      queue: sliced.length ? sliced : [player.track],
      index: adjIdx,
      posMs: Math.max(0, Math.round(player.posMs || 0)),
      durMs: Math.max(0, Math.round(player.durMs || (player.track.durationSec || 0) * 1000)),
      shuffle: Boolean(player.shuffle),
      repeat: player.repeat || 'OFF',
      queueLocked: Boolean(player.queueLocked),
    }));
  } catch {}
}

function restorePlaybackState() {
  try {
    const raw = localStorage.getItem(PLAYBACK_STORAGE_KEY);
    if (!raw) return;
    const s = JSON.parse(raw);
    if (!s?.track?.id) return;
    const q = Array.isArray(s.queue) && s.queue.length ? s.queue : [s.track];
    const idx = typeof s.index === 'number' && s.index >= 0 && s.index < q.length
      ? s.index
      : Math.max(0, q.findIndex((x) => x.id === s.track.id));
    player.queue = q;
    player.index = idx;
    player.track = s.track;
    player.posMs = Math.max(0, Number(s.posMs || 0));
    player.durMs = Math.max(0, Number(s.durMs || (s.track.durationSec || 0) * 1000));
    player.shuffle = Boolean(s.shuffle);
    player.repeat = ['OFF', 'ALL', 'ONE'].includes(s.repeat) ? s.repeat : 'OFF';
    player.queueLocked = Boolean(s.queueLocked);
    player.playing = false;
    player.wantPlaying = false;
    player.needsColdLoad = true;
    lastGoodTrackId = s.track.id;
    lastGoodPosMs = player.posMs;
    if (player.shuffle) resetShuffleBag(player.queue, player.track.id);
    fetchLyrics(player.track);
  } catch {}
}

window.addEventListener('beforeunload', () => savePlaybackState(true));

// ---- Trình phát nhạc 2 Deck (Crossfade chồng âm Mochy + chống dừng/reset bài) ----
function cancelWebCrossfade() {
  if (crossfadeState.timer) {
    clearInterval(crossfadeState.timer);
    crossfadeState.timer = null;
  }
  const outIdx = crossfadeState.outDeckIdx;
  if (crossfadeState.active && outIdx >= 0 && outIdx !== activeDeckIdx) {
    try {
      if (crossfadeState.outIsDirect) {
        localAudios[outIdx]?.pause();
        if (localAudios[outIdx]) localAudios[outIdx].volume = Math.max(0, Math.min(1, player.volume / 100));
      } else if (ytDecksReady[outIdx] && ytDecks[outIdx]) {
        ytDecks[outIdx].pauseVideo?.();
        ytDecks[outIdx].setVolume?.(player.volume);
      }
    } catch {}
  }
  crossfadeState.active = false;
  crossfadeState.preparedTrackId = '';
  crossfadeState.preparedIndex = -1;
  crossfadeState.outDeckIdx = -1;
  try {
    if (ytReady && ytPlayer?.setVolume) ytPlayer.setVolume(player.volume);
    if (localAudio) localAudio.volume = Math.max(0, Math.min(1, player.volume / 100));
  } catch {}
}

function peekWebNextTrack() {
  if (!player.queue.length || player.repeat === 'ONE') return null;
  if (player.shuffle && player.queue.length > 1) {
    const idToIdx = new Map();
    player.queue.forEach((t, i) => { if (t?.id && !idToIdx.has(t.id)) idToIdx.set(t.id, i); });
    const nextId = (player.shuffleBag || []).find((id) => id && id !== player.track?.id && idToIdx.has(id));
    if (nextId !== undefined) {
      const idx = idToIdx.get(nextId);
      return { idx, track: player.queue[idx] };
    }
    return null;
  }
  let idx = player.index + 1;
  if (idx >= player.queue.length) {
    if (player.queueLocked || player.repeat === 'ALL') idx = 0;
    else return null;
  }
  const track = player.queue[idx];
  return (track && track.id !== player.track?.id) ? { idx, track } : null;
}

function prepareWebCrossfadeStandby() {
  if (crossfadeState.active) return;
  const cand = peekWebNextTrack();
  if (!cand || crossfadeState.preparedTrackId === cand.track.id) return;
  const standbyIdx = 1 - activeDeckIdx;
  crossfadeState.preparedTrackId = cand.track.id;
  crossfadeState.preparedIndex = cand.idx;
  // Tải ấm ảnh bìa bài kế tiếp trước để hiệu ứng chuyển ảnh chạy 0ms không chớp đen
  if (cand.track.thumbUrl) {
    try { const preImg = new Image(); preImg.src = cand.track.thumbUrl; } catch {}
  }
  try {
    if (isDirectAudio(cand.track)) {
      const a = localAudios[standbyIdx];
      if (!a) return;
      a.pause();
      a.src = cand.track.source === 'COMMUNITY' ? (cand.track.localUri || '') : (localFilesMap.get(cand.track.id) || '');
      a.volume = 0;
      a.currentTime = 0;
      a.load();
    } else if (ytDecksReady[standbyIdx] && ytDecks[standbyIdx]?.cueVideoById) {
      ytDecks[standbyIdx].setVolume?.(0);
      ytDecks[standbyIdx].cueVideoById({ videoId: cand.track.id, startSeconds: 0 });
    }
  } catch {}
}

function startWebOverlappingCrossfade(nextIdx, nextTrack, durationMs) {
  const outIdx = activeDeckIdx;
  const inIdx = 1 - activeDeckIdx;
  const outDirect = isDirectAudio(player.track);
  const inDirect = isDirectAudio(nextTrack);
  if (!inDirect && (!ytDecksReady[inIdx] || !ytDecks[inIdx])) return false;

  const prevTrack = player.track;
  flushListenSession(true);
  if (player.shuffle && prevTrack && prevTrack.id !== nextTrack.id) {
    if (player.shuffleHistory[player.shuffleHistory.length - 1] !== prevTrack.id) {
      player.shuffleHistory.push(prevTrack.id);
      if (player.shuffleHistory.length > 200) player.shuffleHistory.shift();
    }
    player.shuffleBag = player.shuffleBag.filter((id) => id !== nextTrack.id);
  }

  // Khởi phát ngay bài mới trên deck dự phòng ở mức âm lượng 0 trong khi bài cũ vẫn đang hát!
  try {
    if (inDirect) {
      const aIn = localAudios[inIdx];
      if (!aIn) return false;
      const nextSrc = nextTrack.source === 'COMMUNITY' ? (nextTrack.localUri || '') : (localFilesMap.get(nextTrack.id) || '');
      if (crossfadeState.preparedTrackId !== nextTrack.id || !aIn.src) {
        aIn.src = nextSrc;
        aIn.load?.();
      }
      aIn.volume = 0;
      aIn.currentTime = 0;
      aIn.play().catch(() => {});
      if (nextTrack.source === 'COMMUNITY') incrementCommunityPlay(nextTrack.id);
    } else {
      ytDecks[inIdx].setVolume?.(0);
      if (crossfadeState.preparedTrackId === nextTrack.id) {
        ytDecks[inIdx].playVideo?.();
      } else {
        ytDecks[inIdx].loadVideoById?.({ videoId: nextTrack.id, startSeconds: 0 });
      }
    }
  } catch {
    return false;
  }

  // Chuyển deck chính sang bài mới ngay lập tức để UI/Lyrics/Seek bám mượt bài mới
  activeDeckIdx = inIdx;
  ytPlayer = ytDecks[activeDeckIdx];
  ytReady = ytDecksReady[activeDeckIdx];
  localAudio = localAudios[activeDeckIdx];

  if (player.track?.id && player.track.id !== nextTrack.id && player.track.thumbUrl) {
    prevTrackThumbUrl = player.track.thumbUrl;
    prevTrackSwapDir = 'next';
    prevTrackSwapAt = Date.now();
  }
  player.index = nextIdx;
  player.track = nextTrack;
  player.posMs = 0;
  player.durMs = (nextTrack.durationSec || 0) * 1000;
  player.listenMs = 0;
  player.completedRun = false;
  player.activeLine = -1;
  player.playing = true;
  player.wantPlaying = true;
  player.needsColdLoad = false;
  lastGoodTrackId = nextTrack.id;
  lastGoodPosMs = 0;
  ytRetriedTrackId = null;
  ytRetryCount = 0;
  lastEndedKey = '';
  stuckEndTicks = 0;
  stallTicks = 0;
  trackSlideDir = ui.playerOpen ? 'next' : '';

  library.recent = [nextTrack, ...(library.recent || []).filter((x) => x.id !== nextTrack.id)].slice(0, 300);
  saveLibrary(true);
  savePlaybackState(true);
  syncOsMediaAndKeepAwake();
  fetchLyrics(nextTrack);
  render();
  trackSlideDir = '';

  const safeDur = Math.max(1200, Math.min(12500, durationMs));
  const startAt = performance.now();
  crossfadeState.active = true;
  crossfadeState.preparedTrackId = '';
  crossfadeState.preparedIndex = -1;
  crossfadeState.outDeckIdx = outIdx;
  crossfadeState.outIsDirect = outDirect;

  if (crossfadeState.timer) clearInterval(crossfadeState.timer);
  crossfadeState.timer = setInterval(() => {
    const t = Math.max(0, Math.min(1, (performance.now() - startAt) / safeDur));
    // Đường cong Equal-Power + bù nhẹ headroom giữa đoạn crossfade khi bật Audio Lab để tránh cộng hưởng tiếng bị to lên
    const labActive = Boolean(library.profile.eqEnabled) && (
      Number(library.profile.bassBoost || 0) > 0 ||
      (library.profile.eqBands || []).some((b) => Number(b) > 0)
    );
    const labHeadroom = labActive ? (1 - 0.16 * Math.sin(t * Math.PI)) : 1;
    const outGain = Math.cos(t * Math.PI * 0.5) * labHeadroom;
    const inGain = Math.sin(t * Math.PI * 0.5) * labHeadroom;
    const targetVol = Math.max(0, Math.min(100, player.volume));
    try {
      if (outDirect) {
        if (localAudios[outIdx]) localAudios[outIdx].volume = Math.max(0, Math.min(1, (targetVol / 100) * outGain));
      } else if (ytDecksReady[outIdx] && ytDecks[outIdx]?.setVolume) {
        ytDecks[outIdx].setVolume(Math.round(targetVol * outGain));
      }
      if (inDirect) {
        if (localAudios[inIdx]) localAudios[inIdx].volume = Math.max(0, Math.min(1, (targetVol / 100) * inGain));
      } else if (ytDecksReady[inIdx] && ytDecks[inIdx]?.setVolume) {
        ytDecks[inIdx].setVolume(Math.round(targetVol * inGain));
      }
    } catch {}
    if (t >= 1) {
      clearInterval(crossfadeState.timer);
      crossfadeState.timer = null;
      crossfadeState.active = false;
      crossfadeState.outDeckIdx = -1;
      try {
        if (outDirect) {
          localAudios[outIdx]?.pause();
          if (localAudios[outIdx]) localAudios[outIdx].volume = targetVol / 100;
        } else if (ytDecksReady[outIdx] && ytDecks[outIdx]) {
          ytDecks[outIdx].pauseVideo?.();
          ytDecks[outIdx].setVolume?.(targetVol);
        }
      } catch {}
    }
  }, 33);
  return true;
}

function createYtDeck(deckIdx, hostId) {
  return new YT.Player(hostId, {
    height: '1', width: '1',
    playerVars: { autoplay: 1, playsinline: 1, controls: 0, rel: 0 },
    events: {
      onReady: () => {
        ytDecksReady[deckIdx] = true;
        ytDecks[deckIdx]?.setVolume?.(deckIdx === activeDeckIdx ? player.volume : 0);
        if (deckIdx === activeDeckIdx) {
          ytPlayer = ytDecks[deckIdx];
          ytReady = true;
          applyAudioLabSettings();
          if (pendingVideoId && ytPlayer?.loadVideoById) {
            const vid = pendingVideoId;
            const startSec = Math.max(0, Math.floor((player.posMs || 0) / 1000));
            pendingVideoId = null;
            player.needsColdLoad = false;
            ytPlayer.loadVideoById({ videoId: vid, startSeconds: startSec });
          }
        }
      },
      onStateChange: (e) => {
        if (deckIdx !== activeDeckIdx) return;
        if (e.data === YT.PlayerState.PLAYING) {
          clearUnexpectedPauseTimers();
          consecutiveErrors = 0;
          ytRetriedTrackId = null;
          ytRetryCount = 0;
          stuckEndTicks = 0;
          stallTicks = 0;
          userPaused = false;
          player.needsColdLoad = false;
          player.playing = true; player.wantPlaying = true; player.lastTick = performance.now(); applyAudioLabSettings(); renderMiniAndControls();
          syncOsMediaAndKeepAwake();
          scheduleShowcaseSync();
        } else if (e.data === YT.PlayerState.PAUSED) {
          flushTick();
          player.playing = false;
          if (userPaused) {
            player.wantPlaying = false;
          } else if (player.wantPlaying && !crossfadeState.active) {
            // Tự phục hồi nhiều nhịp nếu WebView2/trình duyệt tạm ngắt bất thường khi tắt màn hình không phải do người dùng bấm Pause
            scheduleBackgroundResumeAttempts();
          }
          syncOsMediaAndKeepAwake();
          savePlaybackState(true); renderMiniAndControls();
          scheduleShowcaseSync();
        } else if (e.data === YT.PlayerState.ENDED) {
          setTimeout(() => onTrackEnded(), 60);
        }
      },
      onError: () => {
        if (deckIdx !== activeDeckIdx || !player.track || isDirectAudio(player.track)) return;
        const resumeMs = Math.max(player.posMs || 0, lastGoodTrackId === player.track.id ? lastGoodPosMs : 0);
        const resumeSec = Math.max(0, Math.floor(resumeMs / 1000));
        if (ytRetriedTrackId !== player.track.id) {
          ytRetriedTrackId = player.track.id;
          ytRetryCount = 0;
        }
        if (ytRetryCount < 3 && ytReady && ytPlayer?.loadVideoById) {
          ytRetryCount += 1;
          const backoff = ytRetryCount === 1 ? 500 : ytRetryCount === 2 ? 1200 : 2500;
          const targetId = player.track.id;
          setTimeout(() => {
            if (player.track?.id !== targetId || isDirectAudio(player.track) || userPaused) return;
            try { ytPlayer.loadVideoById({ videoId: targetId, startSeconds: resumeSec }); } catch {}
          }, backoff);
          return;
        }
        consecutiveErrors += 1;
        if (consecutiveErrors <= 3) {
          showToast('Bài này không phát được, đang chuyển bài kế...');
          setTimeout(() => nextTrack(true), 450);
        } else {
          player.playing = false;
          player.wantPlaying = false;
          savePlaybackState(true);
          renderMiniAndControls();
          showToast('Không thể phát luồng nhạc — hãy kiểm tra kết nối mạng');
        }
      },
    },
  });
}

window.onYouTubeIframeAPIReady = () => {
  ytDecks[0] = createYtDeck(0, 'yt-host');
  ytPlayer = ytDecks[0];
  if (document.getElementById('yt-host-b')) {
    ytDecks[1] = createYtDeck(1, 'yt-host-b');
  }
};

// Watchdog chạy nền mỗi 250ms (kích Crossfade chồng âm + chống kẹt buffering kể cả khi cửa sổ Windows thu nhỏ)
let bgTickCounter = 0;
setInterval(() => {
  if (!player.track) return;
  bgTickCounter += 1;
  const direct = isDirectAudio(player.track);
  const cfSec = Math.max(0, Math.min(12, Number(library.profile.crossfadeSec ?? 5)));
  try {
    let cur = 0;
    let dur = 0;
    let isPlayingNow = false;
    let ytSt = -1;
    if (direct) {
      cur = localAudio?.currentTime || 0;
      dur = localAudio?.duration || player.track.durationSec || 0;
      isPlayingNow = Boolean(localAudio && !localAudio.paused && !localAudio.ended);
    } else if (ytReady && ytPlayer?.getPlayerState) {
      ytSt = ytPlayer.getPlayerState();
      cur = ytPlayer.getCurrentTime?.() || 0;
      dur = ytPlayer.getDuration?.() || 0;
      isPlayingNow = ytSt === 1;
    } else {
      return;
    }
    if (cur > 0.2) {
      player.posMs = Math.round(cur * 1000);
      lastGoodTrackId = player.track.id;
      lastGoodPosMs = player.posMs;
    }
    if (dur > 0) player.durMs = Math.round(dur * 1000);

    // Crossfade chuẩn bị (còn <= cfSec + 10s) & kích hoạt chồng âm (còn <= cfSec giây)
    const remSec = dur > 0 ? dur - cur : 999;
    if (isPlayingNow && cfSec > 0 && player.repeat !== 'ONE' && dur >= cfSec * 2 + 10 && cur > 4 && !crossfadeState.active) {
      if (remSec > 0 && remSec <= cfSec + 10) {
        prepareWebCrossfadeStandby();
      }
      if (remSec > 0 && remSec <= cfSec) {
        const cand = peekWebNextTrack();
        if (cand && startWebOverlappingCrossfade(cand.idx, cand.track, Math.round(remSec * 1000))) {
          return;
        }
      }
    }

    if (bgTickCounter % 4 === 0) syncOsMediaAndKeepAwake();
    if (bgTickCounter % 4 !== 0 || direct) return;
    if (ytSt === 1) savePlaybackState(false);
    if (ytSt === 0) {
      onTrackEnded();
      return;
    }
    if (dur > 5 && cur >= dur - 0.65 && (ytSt === 1 || ytSt === 2 || ytSt === 3)) {
      if (Math.abs(cur - lastBgPos) < 0.08) stuckEndTicks += 1;
      else stuckEndTicks = 0;
      lastBgPos = cur;
      if (stuckEndTicks >= 2) {
        stuckEndTicks = 0;
        onTrackEnded();
      }
    } else if (player.wantPlaying && !userPaused && (ytSt === 3 || ytSt === 5 || ytSt === -1) && Math.abs(cur - lastBgPos) < 0.08) {
      stallTicks += 1;
      lastBgPos = cur;
      if (stallTicks >= 10) {
        stallTicks = 0;
        const resumeMs = Math.max(player.posMs || 0, lastGoodTrackId === player.track.id ? lastGoodPosMs : 0);
        ytPlayer.loadVideoById({ videoId: player.track.id, startSeconds: Math.max(0, Math.floor(resumeMs / 1000)) });
      }
    } else {
      lastBgPos = cur;
      stuckEndTicks = 0;
      stallTicks = 0;
    }
  } catch {}
}, 250);

localAudios.forEach((aud, idx) => {
  if (!aud) return;
  aud.volume = Math.max(0, Math.min(1, player.volume / 100));
  aud.addEventListener('ended', () => { if (idx === activeDeckIdx) onTrackEnded(); });
  aud.addEventListener('play', () => {
    if (idx !== activeDeckIdx) return;
    clearUnexpectedPauseTimers();
    if (idx === 0) ensureWebAudioEq();
    if (audioCtx?.state === 'suspended') audioCtx.resume().catch(() => {});
    consecutiveErrors = 0;
    userPaused = false;
    player.playing = true; player.wantPlaying = true; player.lastTick = performance.now(); renderMiniAndControls();
    syncOsMediaAndKeepAwake();
    scheduleShowcaseSync();
  });
  aud.addEventListener('pause', () => {
    if (idx !== activeDeckIdx) return;
    flushTick(); player.playing = false;
    if (!userPaused && player.wantPlaying && !aud.ended) scheduleBackgroundResumeAttempts();
    syncOsMediaAndKeepAwake();
    renderMiniAndControls(); scheduleShowcaseSync();
  });
});

function onTrackEnded() {
  const t = player.track;
  if (!t) return;
  const now = Date.now();
  const key = `${t.id}:${player.index}`;
  if (key === lastEndedKey && now - lastEndedAt < 2500) return;
  lastEndedKey = key;
  lastEndedAt = now;

  flushListenSession(true);
  if (player.sleepEndOfTrack) {
    player.sleepEndOfTrack = false; player.playing = false;
    showToast('Đã dừng phát theo hẹn giờ hết bài'); render(); return;
  }
  if (player.repeat === 'ONE') {
    seekToMs(0);
    if (isDirectAudio(t)) localAudio.play().catch(() => {});
    else ytPlayer?.playVideo?.();
    return;
  }
  nextTrack(true);
}

function flushTick() {
  if (player.lastTick > 0) { player.listenMs += Math.min(2000, performance.now() - player.lastTick); player.lastTick = 0; }
}

function flushListenSession(endedNaturally = false) {
  flushTick();
  const t = player.track;
  const secs = Math.floor(player.listenMs / 1000);
  player.listenMs = 0;
  if (!t) return;
  const durSec = Math.floor((player.durMs || (t.durationSec || 0) * 1000) / 1000);
  const completed = !player.completedRun && (
    (endedNaturally && (durSec < 15 || secs >= Math.floor(durSec * 0.5))) ||
    (durSec >= 15 && secs >= Math.floor(durSec * 0.85))
  );
  if (completed) player.completedRun = true;
  if (completed || secs >= 5) {
    library.listenEvents.unshift({ trackId: t.id, title: t.title, artist: t.artist, thumbUrl: t.thumbUrl, timestampMs: Date.now(), listenedSec: secs, completed });
    library.listenEvents = library.listenEvents.slice(0, 5000);
    saveLibrary(true);
  }
}

function buildFallbackQueue(currentTrack) {
  const dis = new Set((library.disliked || []).map((x) => x.id));
  const pool = [
    ...ui.homeSections.flatMap((s) => s.tracks || []),
    ...(library.liked || []),
    ...(library.recent || []),
  ];
  const seen = new Set(currentTrack ? [currentTrack.id] : []);
  const extras = [];
  for (const x of pool) {
    if (x?.id && !seen.has(x.id) && !dis.has(x.id)) {
      seen.add(x.id);
      extras.push(x);
    }
  }
  return currentTrack ? [currentTrack, ...extras.slice(0, 25)] : extras.slice(0, 25);
}

function shuffleArrayInPlace(arr) {
  for (let i = arr.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [arr[i], arr[j]] = [arr[j], arr[i]];
  }
  return arr;
}

function resetShuffleBag(queue, excludeId = null) {
  const ids = [...new Set((queue || []).map((x) => x.id).filter((id) => id && id !== excludeId))];
  player.shuffleBag = shuffleArrayInPlace(ids);
}

function drawNextShuffleIndex() {
  const q = player.queue;
  if (q.length <= 1) return 0;
  const curId = player.track?.id;
  const idToIdx = new Map();
  q.forEach((t, i) => { if (t?.id && !idToIdx.has(t.id)) idToIdx.set(t.id, i); });
  while (player.shuffleBag.length) {
    const id = player.shuffleBag.shift();
    const idx = idToIdx.get(id);
    if (idx !== undefined && idx !== player.index && id !== curId) return idx;
  }
  // Đã phát trọn vẹn 100% danh sách -> xáo Fisher-Yates toàn bộ vòng mới, cấm lặp liền kề bài vừa phát
  const fresh = shuffleArrayInPlace([...idToIdx.keys()]);
  if (fresh.length > 1 && fresh[0] === curId) {
    const swapIdx = 1 + Math.floor(Math.random() * (fresh.length - 1));
    [fresh[0], fresh[swapIdx]] = [fresh[swapIdx], fresh[0]];
  }
  player.shuffleBag = fresh;
  const picked = player.shuffleBag.shift();
  const idx = idToIdx.get(picked);
  return idx !== undefined ? idx : (player.index + 1) % q.length;
}

function toggleShuffleMode() {
  player.shuffle = !player.shuffle;
  if (player.shuffle) {
    player.shuffleHistory = [];
    resetShuffleBag(player.queue, player.track?.id);
  } else {
    player.shuffleBag = [];
    player.shuffleHistory = [];
  }
  savePlaybackState(true);
  renderMiniAndControls();
}

function playTrack(track, list = [track], slideDir = '', opts = null) {
  flushListenSession(false);
  cancelWebCrossfade();
  clearTimeout(ytAutoplayTimer);
  clearUnexpectedPauseTimers();
  userPaused = false;
  const dis = new Set((library.disliked || []).map((x) => x.id));
  let queue = list.filter((x) => x.id === track.id || !dis.has(x.id));
  const sameQueue = list === player.queue && player.queue.length > 0;
  // Nếu hàng đợi chỉ có 1 bài ở chế độ tự do (không khoá Playlist/Lịch sử), tự nối thêm bài đề xuất
  if (queue.length <= 1 && !opts?.locked) queue = buildFallbackQueue(track);
  const prevId = player.track?.id;
  if (!sameQueue) {
    player.shuffleHistory = [];
    player.queueLocked = Boolean(opts?.locked);
    resetShuffleBag(queue, track.id);
  } else {
    if (opts?.pushHistory !== false && player.shuffle && prevId && prevId !== track.id) {
      if (player.shuffleHistory[player.shuffleHistory.length - 1] !== prevId) {
        player.shuffleHistory.push(prevId);
        if (player.shuffleHistory.length > 200) player.shuffleHistory.shift();
      }
    }
    player.shuffleBag = player.shuffleBag.filter((id) => id !== track.id);
  }
  if (player.track?.id && player.track.id !== track.id && player.track.thumbUrl) {
    prevTrackThumbUrl = player.track.thumbUrl;
    prevTrackSwapDir = slideDir === 'prev' ? 'prev' : 'next';
    prevTrackSwapAt = Date.now();
  }
  player.queue = queue.length ? queue : [track];
  player.index = Math.max(0, player.queue.findIndex((x) => x.id === track.id));
  player.track = track;
  player.posMs = Math.max(0, Number(opts?.startPosMs || 0));
  player.durMs = (track.durationSec || 0) * 1000;
  player.listenMs = 0;
  player.completedRun = false;
  player.activeLine = -1;
  player.wantPlaying = true;
  player.needsColdLoad = false;
  lastGoodTrackId = track.id;
  lastGoodPosMs = player.posMs;
  ytRetriedTrackId = null;
  ytRetryCount = 0;
  lastEndedKey = '';
  stuckEndTicks = 0;
  stallTicks = 0;
  trackSlideDir = ui.playerOpen ? slideDir : '';

  library.recent = [track, ...(library.recent || []).filter((x) => x.id !== track.id)].slice(0, 300);
  saveLibrary(true);
  savePlaybackState(true);
  syncOsMediaAndKeepAwake();
  fetchLyrics(track);

  const startSec = Math.max(0, Math.floor(player.posMs / 1000));
  if (isDirectAudio(track)) {
    if (ytReady && ytPlayer?.pauseVideo) ytPlayer.pauseVideo();
    localAudio.src = track.source === 'COMMUNITY' ? (track.localUri || '') : (localFilesMap.get(track.id) || '');
    localAudio.volume = Math.max(0, Math.min(1, player.volume / 100));
    if (startSec > 0) localAudio.currentTime = startSec;
    localAudio.play().catch(() => {});
    if (track.source === 'COMMUNITY') incrementCommunityPlay(track.id);
  } else {
    localAudio.pause();
    if (ytReady && ytPlayer?.loadVideoById) {
      pendingVideoId = null;
      ytPlayer.setVolume?.(player.volume);
      ytPlayer.loadVideoById({ videoId: track.id, startSeconds: startSec });
      // Watchdog: nếu WebView2 bị kẹt ở trạng thái CUED (5) hoặc UNSTARTED (-1), tự kích playVideo()
      const expectId = track.id;
      ytAutoplayTimer = setTimeout(() => {
        if (player.track?.id !== expectId || !ytReady || !ytPlayer?.getPlayerState) return;
        const st = ytPlayer.getPlayerState();
        if (st === -1 || st === 5 || st === 2) {
          try { ytPlayer.playVideo(); } catch {}
        }
      }, 1100);
    } else { pendingVideoId = track.id; }
  }
  render();
  trackSlideDir = '';
}

function togglePlay() {
  if (!player.track) return;
  if (player.needsColdLoad) {
    const resumeMs = Math.max(player.posMs || 0, lastGoodTrackId === player.track.id ? lastGoodPosMs : 0);
    playTrack(player.track, player.queue.length ? player.queue : [player.track], '', { startPosMs: resumeMs, pushHistory: false, locked: player.queueLocked });
    return;
  }
  if (isDirectAudio(player.track)) {
    if (localAudio.paused) { userPaused = false; player.wantPlaying = true; syncOsMediaAndKeepAwake(); localAudio.play().catch(() => {}); }
    else { userPaused = true; player.wantPlaying = false; clearUnexpectedPauseTimers(); cancelWebCrossfade(); localAudio.pause(); syncOsMediaAndKeepAwake(); }
  } else if (ytReady && ytPlayer) {
    if (player.playing) { userPaused = true; player.wantPlaying = false; clearUnexpectedPauseTimers(); cancelWebCrossfade(); ytPlayer.pauseVideo(); syncOsMediaAndKeepAwake(); }
    else { userPaused = false; player.wantPlaying = true; syncOsMediaAndKeepAwake(); ytPlayer.playVideo(); }
  }
}

async function nextTrack(auto = false) {
  if (!player.queue.length) {
    const fb = buildFallbackQueue(player.track);
    if (fb.length > 1) { playTrack(fb[1], fb, 'next'); }
    return;
  }
  let idx;
  if (player.shuffle && player.queue.length > 1) {
    idx = drawNextShuffleIndex();
  } else {
    idx = player.index + 1;
    if (idx >= player.queue.length) {
      if (player.queueLocked || player.repeat === 'ALL') {
        idx = 0;
      } else {
        // Hết hàng đợi: nếu Repeat OFF vẫn tự nối thêm bài liên quan hoặc quay vòng để nhạc phát liền mạch
        const curIds = new Set(player.queue.map((x) => x.id));
        const more = buildFallbackQueue(null).filter((x) => !curIds.has(x.id));
        if (more.length) {
          player.queue = [...player.queue, ...more.slice(0, 12)];
        } else if (auto && player.track?.artist) {
          const fetched = await searchSongs(`${player.track.artist} mix`).catch(() => []);
          const fresh = fetched.filter((x) => !curIds.has(x.id));
          if (fresh.length) player.queue = [...player.queue, ...fresh.slice(0, 10)];
          else idx = 0;
        } else {
          idx = 0;
        }
      }
    }
  }
  const next = player.queue[idx];
  if (next) playTrack(next, player.queue, 'next');
}

function prevTrack() {
  if (!player.queue.length) return;
  if (player.posMs > 3500) { seekToMs(0); return; }
  if (player.shuffle && player.shuffleHistory.length) {
    while (player.shuffleHistory.length) {
      const prevId = player.shuffleHistory.pop();
      const idx = player.queue.findIndex((x) => x.id === prevId);
      if (idx >= 0 && idx !== player.index) {
        const curId = player.track?.id;
        if (curId && curId !== prevId && !player.shuffleBag.includes(curId)) {
          player.shuffleBag.unshift(curId);
        }
        playTrack(player.queue[idx], player.queue, 'prev', { pushHistory: false });
        return;
      }
    }
  }
  playTrack(player.queue[(player.index - 1 + player.queue.length) % player.queue.length], player.queue, 'prev', { pushHistory: false });
}

function seekToMs(ms) {
  const safe = Math.max(0, Math.min(player.durMs || 1e9, ms));
  cancelWebCrossfade();
  player.posMs = safe;
  if (player.track) {
    lastGoodTrackId = player.track.id;
    lastGoodPosMs = safe;
  }
  if (isDirectAudio(player.track)) localAudio.currentTime = safe / 1000;
  else if (ytReady && ytPlayer?.seekTo) ytPlayer.seekTo(safe / 1000, true);
}

function setVolume(vol) {
  player.volume = Math.max(0, Math.min(100, Math.round(vol)));
  if (player.volume > 0) player.prevVolume = player.volume;
  localStorage.setItem('tecymisut_vol', String(player.volume));
  localAudio.volume = player.volume / 100;
  if (ytReady && ytPlayer?.setVolume) ytPlayer.setVolume(player.volume);
  const vEl = document.getElementById('desk-vol');
  if (vEl) {
    if (Number(vEl.value) !== player.volume) vEl.value = player.volume;
    vEl.style.setProperty('--pct', `${player.volume}%`);
  }
  const mBtn = document.getElementById('desk-mute');
  if (mBtn) mBtn.innerHTML = ico(player.volume === 0 ? 'volumeMute' : 'volume', 17);
}

function setSleepTimer(minutes) {
  player.sleepEndOfTrack = false;
  if (minutes === 0) { player.sleepUntilMs = 0; showToast('Đã tắt hẹn giờ ngủ'); }
  else if (minutes === -1) { player.sleepUntilMs = 0; player.sleepEndOfTrack = true; showToast('Sẽ dừng sau khi hết bài này'); }
  else { player.sleepUntilMs = Date.now() + minutes * 60000; showToast(`Hẹn giờ tắt sau ${minutes} phút`); }
  render();
}

let controlsHovered = false;
let zenSuppressUntil = 0;

function resetZenTimer() {
  if (Date.now() < zenSuppressUntil) return;
  clearTimeout(zenIdleTimer);
  const sheet = document.getElementById('player-sheet');
  if (ui.zenHidden) { ui.zenHidden = false; sheet?.classList.remove('zen-hidden'); }
  if (ui.playerOpen && !controlsHovered && !ui.queueOpen) {
    zenIdleTimer = setTimeout(() => {
      if (ui.playerOpen && !controlsHovered && !ui.queueOpen) {
        ui.zenHidden = true;
        document.getElementById('player-sheet')?.classList.add('zen-hidden');
      }
    }, 3000);
  }
}

// ---- LRCLIB Smart Synced Lyrics (v1.2.32: chuẩn thời lượng thật + timestamp fit + [offset] bền vững + đổi bản lời) ----
let lyricsLoadedTrackId = '';
let lyricsLoadedDurSec = -1;
let lyricsVersionIdx = 0;

function getTrackLyricOffsetMs(trackId = player.track?.id) {
  if (!trackId) return 0;
  return Number((library.lyricsOffsets && library.lyricsOffsets[trackId]) || 0);
}

function setTrackLyricOffsetMs(ms, trackId = player.track?.id) {
  if (!trackId) return;
  const clamped = Math.max(-15000, Math.min(15000, Math.round(ms)));
  if (!library.lyricsOffsets || typeof library.lyricsOffsets !== 'object') library.lyricsOffsets = {};
  if (clamped === 0) {
    delete library.lyricsOffsets[trackId];
  } else {
    delete library.lyricsOffsets[trackId];
    library.lyricsOffsets[trackId] = clamped;
    const keys = Object.keys(library.lyricsOffsets);
    if (keys.length > 300) {
      for (const oldKey of keys.slice(0, keys.length - 300)) delete library.lyricsOffsets[oldKey];
    }
  }
  saveLibrary(true);
}

const jam = createJamController({
  getPlayback: () => ({ track: player.track, playing: player.playing, posMs: player.posMs, durMs: player.durMs }),
  playSyncedTrack: (track, targetPosMs, shouldPlay) => {
    playTrack(track, [track], '', { locked: false });
    if (targetPosMs > 2000) {
      setTimeout(() => {
        if (jam.state.role === 'LISTENER' && player.track?.id === track.id) {
          seekToMs(targetPosMs);
          if (!shouldPlay && player.playing) togglePlay();
        }
      }, 1400);
    } else if (!shouldPlay && player.playing) {
      togglePlay();
    }
  },
  seekSynced: (ms) => seekToMs(ms),
  setSyncedPlaying: (shouldPlay) => {
    if (Boolean(player.playing) !== Boolean(shouldPlay)) togglePlay();
  },
  showToast,
  onChange: () => render(),
});

function movePlaylistTrack(playlistId, fromIdx, toIdx) {
  const pl = library.playlists.find((p) => p.id === playlistId);
  if (!pl || fromIdx < 0 || toIdx < 0 || fromIdx >= pl.tracks.length || toIdx >= pl.tracks.length || fromIdx === toIdx) return;
  const arr = [...pl.tracks];
  const [moved] = arr.splice(fromIdx, 1);
  arr.splice(toIdx, 0, moved);
  pl.tracks = arr;
  saveLibrary(true);
  render();
}

function playNextTrack(track) {
  if (!track) return;
  if (!player.queue.length || !player.track) { playTrack(track, [track]); return; }
  if (player.track.id === track.id) { showToast(`Đang phát "${track.title}"`); return; }
  let curIdx = player.index;
  const nextQ = [];
  player.queue.forEach((t, idx) => {
    if (t.id === track.id) { if (idx < curIdx) curIdx -= 1; }
    else nextQ.push(t);
  });
  const insertAt = Math.max(0, Math.min(nextQ.length, curIdx + 1));
  nextQ.splice(insertAt, 0, track);
  player.queue = nextQ;
  player.index = Math.max(0, Math.min(nextQ.length - 1, curIdx));
  if (player.shuffle && Array.isArray(player.shuffleBag)) {
    player.shuffleBag = [track.id, ...player.shuffleBag.filter((id) => id !== track.id)];
  }
  showToast(`Sẽ phát tiếp theo: "${track.title}"`);
  if (ui.queueOpen) render();
}

function addToQueueTrack(track) {
  if (!track) return;
  if (!player.queue.length || !player.track) { playTrack(track, [track]); return; }
  if (player.track.id === track.id) return;
  let curIdx = player.index;
  const nextQ = [];
  player.queue.forEach((t, idx) => {
    if (t.id === track.id) { if (idx < curIdx) curIdx -= 1; }
    else nextQ.push(t);
  });
  nextQ.push(track);
  player.queue = nextQ;
  player.index = Math.max(0, Math.min(nextQ.length - 1, curIdx));
  if (player.shuffle && Array.isArray(player.shuffleBag) && !player.shuffleBag.includes(track.id)) {
    player.shuffleBag.push(track.id);
  }
  showToast(`Đã thêm "${track.title}" vào hàng đợi`);
  if (ui.queueOpen) render();
}

function moveQueueItem(fromIdx, toIdx) {
  if (fromIdx < 0 || toIdx < 0 || fromIdx >= player.queue.length || toIdx >= player.queue.length || fromIdx === toIdx) return;
  const q = [...player.queue];
  const [moved] = q.splice(fromIdx, 1);
  q.splice(toIdx, 0, moved);
  let cur = player.index;
  if (cur === fromIdx) cur = toIdx;
  else if (fromIdx < cur && toIdx >= cur) cur -= 1;
  else if (fromIdx > cur && toIdx <= cur) cur += 1;
  player.queue = q;
  player.index = cur;
  render();
}

function removeQueueItem(idx) {
  if (idx < 0 || idx >= player.queue.length) return;
  const removed = player.queue[idx];
  const q = player.queue.filter((_, i) => i !== idx);
  if (idx === player.index) {
    if (!q.length) {
      player.queue = [];
      player.index = -1;
      player.track = null;
      player.playing = false;
    } else {
      const nextIdx = Math.min(idx, q.length - 1);
      playTrack(q[nextIdx], q);
      return;
    }
  } else {
    player.queue = q;
    if (idx < player.index) player.index = Math.max(0, player.index - 1);
  }
  if (removed) showToast(`Đã gỡ "${removed.title}" khỏi hàng đợi`);
  render();
}

async function fetchLyrics(track, overrideDurSec = 0, silent = false) {
  if (!track) return;
  const durSec = Math.floor(overrideDurSec || track.durationSec || 0);
  lyricsLoadedTrackId = track.id;
  lyricsLoadedDurSec = durSec;
  lyricsVersionIdx = 0;
  if (!silent) {
    player.lyrics = null;
    player.lyricsLoading = true;
    player.activeLine = -1;
    if (ui.playerOpen) render();
  }
  try {
    const best = await fetchSmartLyrics(track, durSec);
    if (player.track?.id !== track.id) return;
    if (best) {
      player.lyrics = best;
      player.activeLine = -1;
      lastCodingTypedKey = '';
    } else if (!silent) {
      player.lyrics = null;
    }
  } catch {}
  player.lyricsLoading = false;
  if (ui.playerOpen) {
    render();
    if (player.lyrics?.synced) {
      requestAnimationFrame(() => updateKaraokeDom(Math.max(0, player.posMs + getTrackLyricOffsetMs())));
    }
  }
}

function cycleLyricsVersion() {
  const alts = player.lyrics?.alternates;
  if (!Array.isArray(alts) || alts.length < 2) return;
  lyricsVersionIdx = (lyricsVersionIdx + 1) % alts.length;
  player.lyrics = { ...player.lyrics, lines: alts[lyricsVersionIdx] };
  player.activeLine = -1;
  showToast(`Đã chuyển sang Bản lời ${lyricsVersionIdx + 1}/${alts.length}`);
  render();
}

// ---- Vòng lặp 60fps cập nhật thanh tiến trình + fill gradient + Karaoke ----
function animationLoop() {
  if (player.sleepUntilMs > 0 && Date.now() >= player.sleepUntilMs) {
    player.sleepUntilMs = 0;
    if (player.playing) togglePlay();
    showToast('Đã tắt nhạc theo hẹn giờ');
  }
  if (player.playing && player.track) {
    const now = performance.now();
    if (player.lastTick > 0) player.listenMs += Math.min(250, now - player.lastTick);
    player.lastTick = now;

    if (isDirectAudio(player.track)) {
      const cSec = localAudio.currentTime || 0;
      if (cSec > 0.1 || player.posMs < 2000) player.posMs = cSec * 1000;
      player.durMs = (localAudio.duration || player.track.durationSec || 0) * 1000;
    } else if (ytReady && ytPlayer?.getCurrentTime) {
      const cSec = ytPlayer.getCurrentTime() || 0;
      if (cSec > 0.1 || player.posMs < 2000) player.posMs = cSec * 1000;
      const d = ytPlayer.getDuration?.() || 0;
      if (d > 0) player.durMs = d * 1000;
    }
    if (player.posMs > 200) {
      lastGoodTrackId = player.track.id;
      lastGoodPosMs = player.posMs;
    }

    // Khi luồng phát báo thời lượng thật khác >= 3s so với lúc mới tìm lời (vd: bản MV có intro hoặc durationSec=0), tự tải lại đúng bản lời khớp nhịp!
    const realDurSec = Math.floor((player.durMs || 0) / 1000);
    if (realDurSec >= 20 && player.track && (lyricsLoadedTrackId !== player.track.id || Math.abs(realDurSec - lyricsLoadedDurSec) >= 3)) {
      fetchLyrics(player.track, realDurSec, true);
    }

    const pct = player.durMs > 0 ? Math.min(100, (player.posMs / player.durMs) * 100) : 0;
    const bar = document.getElementById('mini-progress');
    if (bar) bar.style.width = `${pct}%`;

    const scrubbingWavy = isAnyWavySeekScrubbing();
    for (const [seekId, curId, durId] of [['full-seek', 'full-cur', 'full-dur'], ['desk-seek', 'desk-cur', 'desk-dur']]) {
      const seek = document.getElementById(seekId);
      if (seek && player.durMs > 0 && document.activeElement !== seek && !scrubbingWavy) {
        seek.max = Math.floor(player.durMs);
        seek.value = Math.floor(player.posMs);
        seek.style.setProperty('--pct', `${pct.toFixed(2)}%`);
      }
      const curEl = document.getElementById(curId);
      if (curEl && !scrubbingWavy) curEl.textContent = fmtDur(player.posMs / 1000);
      const durEl = document.getElementById(durId);
      if (durEl && player.durMs > 0) durEl.textContent = fmtDur(player.durMs / 1000);
    }

    if (ui.playerOpen && player.lyrics?.synced) {
      updateKaraokeDom(Math.max(0, player.posMs + getTrackLyricOffsetMs()));
    }
  }
  tickWavySeekbars(performance.now(), {
    playing: Boolean(player.playing && player.track),
    posMs: player.posMs || 0,
    durMs: player.durMs || 0,
    lowSpec: Boolean(library.profile?.lowSpecMode),
  });
  requestAnimationFrame(animationLoop);
}
requestAnimationFrame(animationLoop);

setInterval(() => {
  const hm = document.getElementById('lib-clock-hm');
  const sec = document.getElementById('lib-clock-s');
  if (hm && sec) {
    const d = new Date();
    hm.textContent = `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
    sec.textContent = `:${String(d.getSeconds()).padStart(2, '0')}`;
  }
}, 1000);

let cachedCodingKey = '';
let cachedCodingDoc = null;
let lastCodingTypedKey = '';

function getCodingLyricsDoc(track, lines) {
  const key = `${track?.id || ''}:${lines?.length || 0}:${lines?.[0]?.text || ''}:${lines?.[lines.length - 1]?.text || ''}`;
  if (cachedCodingKey !== key || !cachedCodingDoc) {
    cachedCodingKey = key;
    cachedCodingDoc = formatCodingLyrics(track?.title || '', track?.artist || '', lines || []);
    lastCodingTypedKey = '';
  }
  return cachedCodingDoc;
}

const LYRICS_COLOR_PALETTE = [
  [0xFFFFFFFF, 'Trắng'], [0xFF4ADE80, 'Xanh ngọc'], [0xFF38BDF8, 'Xanh băng'],
  [0xFFFACC15, 'Vàng ấm'], [0xFFFB7185, 'Hồng đào'], [0xFFC084FC, 'Tím cực quang'],
  [0xFFFB923C, 'Cam hoàng hôn'], [0xFF2DD4BF, 'Ngọc lam'], [0xFFA3E635, 'Chanh neon'], [0xFFFDE68A, 'Kem ấm'],
];

function getLyricsColorParts() {
  const raw = library?.profile?.lyricsColorHex;
  let rgb24 = 0xFFFFFF;
  if (typeof raw === 'string' && raw.startsWith('#')) {
    const parsed = parseInt(raw.slice(1), 16);
    if (Number.isFinite(parsed)) rgb24 = parsed & 0xFFFFFF;
  } else if (Number.isFinite(Number(raw)) && Number(raw) > 0) {
    rgb24 = Number(raw) & 0xFFFFFF;
  }
  const r = (rgb24 >> 16) & 255;
  const g = (rgb24 >> 8) & 255;
  const b = rgb24 & 255;
  return {
    argb: (0xFF000000 | rgb24) >>> 0,
    hex: `#${rgb24.toString(16).padStart(6, '0')}`,
    rgb: `${r},${g},${b}`,
  };
}

function setLyricsColorHex(argbOrHex) {
  let rgb24 = 0xFFFFFF;
  if (typeof argbOrHex === 'string' && argbOrHex.startsWith('#')) {
    rgb24 = parseInt(argbOrHex.slice(1), 16) & 0xFFFFFF;
  } else {
    rgb24 = Number(argbOrHex || 0xFFFFFF) & 0xFFFFFF;
  }
  library.profile.lyricsColorHex = (0xFF000000 | rgb24) >>> 0;
  saveLibrary(true);
  render();
  if (ui.playerOpen && player.lyrics?.synced) {
    requestAnimationFrame(() => updateKaraokeDom(Math.max(0, player.posMs + getTrackLyricOffsetMs())));
  }
}

function updateKaraokeDom(posMs) {
  const lines = player.lyrics.lines;
  const active = activeLineIndex(lines, posMs);
  const stage = document.getElementById('lyrics-stage');
  if (!stage) return;

  if (stage.dataset.mode === 'coding') {
    const doc = getCodingLyricsDoc(player.track, lines);
    const nodes = stage.querySelectorAll('.code-line[data-idx]');
    const domNeedsInit = active >= 0 && !stage.querySelector('.code-line.active');
    if (active !== player.activeLine || domNeedsInit) {
      const prev = player.activeLine;
      player.activeLine = active;
      lastCodingTypedKey = '';
      nodes.forEach((el, idx) => {
        el.classList.remove('active', 'past', 'future');
        if (idx === active) el.classList.add('active');
        else if (idx < active) el.classList.add('past');
        else el.classList.add('future');
        if (idx === prev && doc.rows[idx]) {
          const textEl = el.querySelector('.code-text');
          const row = doc.rows[idx];
          if (textEl) textEl.innerHTML = renderCodingTokensHtml(row.tokens, Infinity, false, row.hasWarnSquiggle && idx < active);
          const hintEl = el.querySelector('.code-hint');
          if (hintEl) hintEl.style.display = 'none';
        }
      });
      const target = nodes[active];
      if (target) smoothScrollTo(stage, Math.max(0, target.offsetTop - stage.clientHeight * 0.34), 560);
    }
    if (active >= 0 && doc.rows[active]) {
      const lineEl = nodes[active];
      const row = doc.rows[active];
      if (!lineEl) return;
      const start = lines[active].timeMs;
      const nextStart = lines[active + 1]?.timeMs ?? (start + 4200);
      const dur = Math.max(1200, Math.min(7500, nextStart - start));
      const prog = Math.max(0.05, Math.min(1, (posMs - start) / (dur * 0.84)));
      const visChars = Math.max(1, Math.min(row.plainLength || 1, Math.ceil((row.plainLength || 1) * prog)));
      const typedKey = `${cachedCodingKey}:${active}:${visChars}`;
      if (typedKey !== lastCodingTypedKey) {
        lastCodingTypedKey = typedKey;
        const textEl = lineEl.querySelector('.code-text');
        if (textEl) textEl.innerHTML = renderCodingTokensHtml(row.tokens, visChars, true, row.hasWarnSquiggle);
      }
      const hintEl = lineEl.querySelector('.code-hint');
      if (hintEl) hintEl.style.display = (row.inlineHint && prog >= 0.80) ? 'inline-block' : 'none';
    }
    return;
  }

  const fullLineMode = stage.dataset.mode === 'full-line';
  const lc = getLyricsColorParts();
  stage.style.setProperty('--lyric-hex', lc.hex);
  stage.style.setProperty('--lyric-rgb', lc.rgb);
  const domNeedsInit = active >= 0 && !stage.querySelector('.lyric-line.active');
  if (active !== player.activeLine || domNeedsInit) {
    player.activeLine = active;
    const nodes = stage.querySelectorAll('.lyric-line');
    nodes.forEach((el, idx) => {
      el.classList.remove('active', 'near', 'far', 'past');
      const d = Math.abs(idx - active);
      if (idx === active) {
        el.classList.add('active');
        if (fullLineMode) el.querySelectorAll('.lyric-word').forEach((w) => { w.style.color = lc.hex; });
      } else if (idx < active) {
        el.classList.add('past');
        // Giữ chữ vừa hát sáng đầy đủ để opacity của .past mờ dịu xuống tự nhiên, không chớp nháy
        el.querySelectorAll('.lyric-word').forEach((w) => { w.style.color = `rgba(${lc.rgb},1)`; });
      } else {
        el.classList.add(d === 1 ? 'near' : 'far');
        el.querySelectorAll('.lyric-word').forEach((w) => { w.style.color = ''; });
      }
    });
    const target = nodes[active];
    if (target) smoothScrollTo(stage, Math.max(0, target.offsetTop - stage.clientHeight * 0.34), 680);
  }
  if (active >= 0 && !fullLineMode) {
    const lineEl = stage.querySelectorAll('.lyric-line')[active];
    if (!lineEl) return;
    const start = lines[active].timeMs;
    const nextStart = lines[active + 1]?.timeMs ?? (start + 4200);
    const dur = Math.max(1200, Math.min(7500, nextStart - start));
    const prog = Math.max(0, Math.min(1, (posMs - start) / (dur * 0.88)));
    const words = lineEl.querySelectorAll('.lyric-word');
    const total = Math.max(1, words.length);
    words.forEach((w, idx) => {
      const lit = Math.max(0, Math.min(1, (prog - idx / total) / Math.max(0.14, 1.35 / total)));
      w.style.color = `rgba(${lc.rgb},${(0.36 + 0.64 * lit).toFixed(2)})`;
    });
  }
}

let scrollAnimId = 0;
function smoothScrollTo(el, targetTop, durationMs) {
  cancelAnimationFrame(scrollAnimId);
  const startTop = el.scrollTop;
  const diff = targetTop - startTop;
  if (Math.abs(diff) < 2) return;
  const t0 = performance.now();
  // Ease-out quartic (giống Apple Music: khởi đầu nhạy ngay lập tức, giảm tốc mượt như lụa)
  const ease = (t) => 1 - Math.pow(1 - t, 4);
  const step = (now) => {
    const p = Math.min(1, (now - t0) / durationMs);
    el.scrollTop = startTop + diff * ease(p);
    if (p < 1) scrollAnimId = requestAnimationFrame(step);
  };
  scrollAnimId = requestAnimationFrame(step);
}

// ---- Tiện ích ----
const fmtDur = (sec) => { const s = Math.max(0, Math.floor(sec || 0)); return `${Math.floor(s / 60)}:${String(s % 60).padStart(2, '0')}`; };
const fmtTotal = (sec) => {
  const s = Math.max(0, Math.floor(sec || 0));
  const h = Math.floor(s / 3600), m = Math.floor((s % 3600) / 60);
  return h > 0 ? `${h}g ${m}p` : m > 0 ? `${m} phút` : `${s} giây`;
};
const esc = (s) => String(s || '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
let _listenCacheEvents = null;
let _listenSecMap = new Map();
let _playCountMap = new Map();
function ensureListenMaps() {
  const evs = library.listenEvents || [];
  if (_listenCacheEvents === evs) return;
  _listenCacheEvents = evs;
  const secMap = new Map();
  const cntMap = new Map();
  for (const e of evs) {
    if (!e?.trackId) continue;
    secMap.set(e.trackId, (secMap.get(e.trackId) || 0) + Math.max(0, Number(e.listenedSec) || 0));
    if (e.completed) cntMap.set(e.trackId, (cntMap.get(e.trackId) || 0) + 1);
  }
  _listenSecMap = secMap;
  _playCountMap = cntMap;
}
const playCountOf = (id) => { ensureListenMaps(); return _playCountMap.get(id) || 0; };
const listenSecOf = (id) => { ensureListenMaps(); return _listenSecMap.get(id) || 0; };
const greetingText = () => { const h = new Date().getHours(); return h < 12 ? 'Chào buổi sáng' : h < 18 ? 'Chào buổi chiều' : 'Chào buổi tối'; };

function bumpDailyWeeklyCounter(fieldD, fieldW) {
  const eco = library.profile.economy || (library.profile.economy = defaultEconomy());
  const dKey = dayKeyOf();
  const wKey = isoWeekKeyOf();
  if (eco.dailyDateKey !== dKey) { eco.dailyDateKey = dKey; eco.dailyLikes = 0; eco.dailyProfileLikes = 0; eco.dailyMusicChats = 0; }
  if (eco.weeklyKey !== wKey) { eco.weeklyKey = wKey; eco.weeklyLikes = 0; eco.weeklyProfileLikes = 0; eco.weeklyMusicChats = 0; }
  if (fieldD) eco[fieldD] = Number(eco[fieldD] || 0) + 1;
  if (fieldW) eco[fieldW] = Number(eco[fieldW] || 0) + 1;
  eco.updatedAtMs = Date.now();
}

function syncLikeButtonsDom(trackId, liked) {
  if (player.track?.id === trackId) {
    for (const [id, sz] of [['desk-like', 17], ['full-like', 18]]) {
      const btn = document.getElementById(id);
      if (btn) {
        btn.classList.toggle('liked', liked);
        btn.innerHTML = ico(liked ? 'heartFill' : 'heart', sz);
      }
    }
  }
  document.querySelectorAll('.track-row[data-tid]').forEach((row) => {
    if (row.dataset.tid !== trackId) return;
    const btn = row.querySelector('[data-like]');
    if (btn) {
      btn.classList.toggle('liked', liked);
      btn.classList.toggle('on', liked);
      btn.innerHTML = ico(liked ? 'heartFill' : 'heart', 16);
    }
  });
}

function toggleLike(t) {
  const has = library.liked.some((x) => x.id === t.id);
  library.liked = has ? library.liked.filter((x) => x.id !== t.id) : [t, ...library.liked];
  if (!has) {
    library.disliked = library.disliked.filter((x) => x.id !== t.id);
    bumpDailyWeeklyCounter('dailyLikes', 'weeklyLikes');
  }
  saveLibrary(true);
  // Chỉ vẽ lại toàn bộ DOM nếu đang mở danh sách Yêu thích / Hồ sơ; ngược lại cập nhật trực tiếp nút Tim không mất cuộn
  if (ui.tab === 'library' && ui.libFilter === 'liked') {
    render();
  } else {
    syncLikeButtonsDom(t.id, !has);
  }
}
function dislikeTrack(t) {
  if (!library.disliked.some((x) => x.id === t.id)) library.disliked.unshift(t);
  library.liked = library.liked.filter((x) => x.id !== t.id);
  library.recent = library.recent.filter((x) => x.id !== t.id);
  saveLibrary(true);
  if (player.track?.id === t.id) nextTrack();
  render();
  // Tự nạp thêm bài mới nếu bấm dislike khiến một mục đề xuất sắp cạn (không bao giờ mất trắng phần Đề xuất)
  const disSet = new Set((library.disliked || []).map((x) => x.id));
  const needsRefill = !ui.homeLoading && ui.homeSections.some((sec) => sec.tracks.filter((x) => !disSet.has(x.id)).length <= 2);
  if (needsRefill) loadHomeFeed(true);
}
function addTrackToPlaylist(track) {
  if (!library.playlists.length) {
    const name = prompt('Tạo danh sách phát đầu tiên của bạn:', 'Nhạc yêu thích');
    if (!name?.trim()) return;
    library.playlists.unshift({ id: `pl_${Date.now()}`, name: name.trim(), tracks: [track] });
    saveLibrary(true); showToast(`Đã thêm vào "${name.trim()}"`); render(); return;
  }
  const listTxt = library.playlists.map((p, i) => `${i + 1}. ${p.name} (${p.tracks.length})`).join('\n');
  const pick = prompt(`Chọn số thứ tự danh sách phát (hoặc nhập tên mới):\n${listTxt}`, '1');
  if (!pick?.trim()) return;
  const idx = Number(pick.trim()) - 1;
  if (Number.isInteger(idx) && idx >= 0 && idx < library.playlists.length) {
    const pl = library.playlists[idx];
    if (!pl.tracks.some((x) => x.id === track.id)) pl.tracks.push(track);
    saveLibrary(true); showToast(`Đã thêm vào "${pl.name}"`);
  } else {
    library.playlists.unshift({ id: `pl_${Date.now()}`, name: pick.trim(), tracks: [track] });
    saveLibrary(true); showToast(`Đã tạo danh sách "${pick.trim()}"`);
  }
  render();
}

const MAX_RECENT_TRACKS = 300;
const AUTO_TOP_MIX_LIMIT = 50;

function indexKnownTracks(lib = library) {
  const map = new Map();
  for (const t of lib?.liked || []) if (t?.id && !map.has(t.id)) map.set(t.id, t);
  for (const pl of lib?.playlists || []) for (const t of pl?.tracks || []) if (t?.id && !map.has(t.id)) map.set(t.id, t);
  for (const col of lib?.linkedCollections || []) for (const t of col?.tracks || []) if (t?.id && !map.has(t.id)) map.set(t.id, t);
  for (const t of lib?.recent || []) if (t?.id && !map.has(t.id)) map.set(t.id, t);
  return map;
}

function trackFromListenEvent(e, known) {
  return known.get(e.trackId) || {
    id: e.trackId,
    title: e.title || 'Không rõ tên bài',
    artist: e.artist || 'Không rõ nghệ sĩ',
    thumbUrl: e.thumbUrl || null,
    durationSec: 0,
    source: String(e.trackId || '').startsWith('local:') ? 'LOCAL' : 'YOUTUBE',
  };
}

function buildFullHistory(lib = library, limit = MAX_RECENT_TRACKS) {
  const dis = new Set((lib?.disliked || []).map((x) => x.id));
  const known = indexKnownTracks(lib);
  const seen = new Set();
  const out = [];
  for (const t of lib?.recent || []) {
    if (out.length >= limit) break;
    if (t?.id && !dis.has(t.id) && !seen.has(t.id)) { seen.add(t.id); out.push(t); }
  }
  if (out.length < limit && Array.isArray(lib?.listenEvents) && lib.listenEvents.length) {
    const sorted = [...lib.listenEvents].sort((a, b) => (b.timestampMs || 0) - (a.timestampMs || 0));
    for (const e of sorted) {
      if (out.length >= limit) break;
      if (e?.trackId && !dis.has(e.trackId) && !seen.has(e.trackId)) {
        seen.add(e.trackId);
        out.push(trackFromListenEvent(e, known));
      }
    }
  }
  return out;
}

function buildAutoTopMix(lib = library, limit = AUTO_TOP_MIX_LIMIT, nowMs = Date.now()) {
  if (limit <= 0) return [];
  const dis = new Set((lib?.disliked || []).map((x) => x.id));
  const likedSet = new Set((lib?.liked || []).map((x) => x.id));
  const known = indexKnownTracks(lib);
  const byId = new Map();
  for (const e of lib?.listenEvents || []) {
    if (!e?.trackId || dis.has(e.trackId)) continue;
    let acc = byId.get(e.trackId);
    if (!acc) { acc = { sample: e, completed: 0, starts: 0, totalSec: 0, lastMs: 0 }; byId.set(e.trackId, acc); }
    if (e.completed) acc.completed += 1;
    acc.starts += 1;
    acc.totalSec += Math.max(0, Number(e.listenedSec || 0));
    const ts = Number(e.timestampMs || 0);
    if (ts >= acc.lastMs) {
      acc.lastMs = ts;
      if (e.thumbUrl || !acc.sample.thumbUrl) acc.sample = e;
    }
  }
  const dayMs = 86400000;
  const ranked = [...byId.values()].map((acc) => {
    const ageMs = Math.max(0, nowMs - acc.lastMs);
    const recencyMult = ageMs <= 7 * dayMs ? 1.25 : ageMs <= 30 * dayMs ? 1.12 : 1.0;
    const likedBonus = likedSet.has(acc.sample.trackId) ? 30 : 0;
    const score = (acc.completed * 120 + acc.totalSec / 15 + acc.starts * 15) * recencyMult + likedBonus;
    return { track: trackFromListenEvent(acc.sample, known), playCount: acc.completed, totalListenSec: acc.totalSec, lastMs: acc.lastMs, score };
  }).sort((a, b) => b.score - a.score || b.playCount - a.playCount || b.totalListenSec - a.totalListenSec || b.lastMs - a.lastMs);

  const out = [];
  const seen = new Set();
  for (const item of ranked) {
    if (out.length >= limit) break;
    if (seen.has(item.track.id)) continue;
    seen.add(item.track.id);
    out.push({ track: item.track, rank: out.length + 1, playCount: item.playCount, totalListenSec: item.totalListenSec, score: item.score });
  }
  if (out.length < limit) {
    for (const t of [...(lib?.recent || []), ...(lib?.liked || [])]) {
      if (out.length >= limit) break;
      if (t?.id && !dis.has(t.id) && !seen.has(t.id)) {
        seen.add(t.id);
        out.push({ track: t, rank: out.length + 1, playCount: 0, totalListenSec: 0, score: 0 });
      }
    }
  }
  return out;
}

function availableRecapYears(events, nowMs = Date.now()) {
  const curYear = new Date(nowMs).getFullYear();
  const years = new Set([curYear, 2026]);
  for (const e of (events || [])) {
    const ms = Number(e?.timestampMs || 0);
    if (ms > 0) {
      const y = new Date(ms).getFullYear();
      if (y >= 2020 && y <= curYear + 1) years.add(y);
    }
  }
  return [...years].sort((a, b) => b - a);
}

function resolveDefaultRecapSelection(events, nowMs = Date.now()) {
  const now = new Date(nowMs);
  const curYear = now.getFullYear();
  const curMonth = now.getMonth();
  const prevYear = curYear - 1;
  let curMonthSec = 0;
  let prevYearSec = 0;
  for (const e of (events || [])) {
    const sec = Math.max(0, Number(e?.listenedSec || 0));
    if (sec <= 0) continue;
    const d = new Date(Number(e?.timestampMs || 0));
    const y = d.getFullYear();
    if (y === curYear && d.getMonth() === curMonth) curMonthSec += sec;
    if (y === prevYear) prevYearSec += sec;
  }
  if ((curMonth === 0 || curMonthSec <= 0) && prevYearSec > 0) {
    return { period: 'year', year: prevYear };
  }
  if (curMonthSec <= 0) {
    return { period: 'year', year: curYear };
  }
  return { period: 'month', year: curYear };
}

function buildRecap(period, targetYear = null, nowMs = Date.now()) {
  const now = new Date(nowMs);
  const curYear = now.getFullYear();
  const curMonth = now.getMonth();
  const allEvents = library.listenEvents || [];
  const years = availableRecapYears(allEvents, nowMs);
  const resolvedYear = period === 'year'
    ? (Number(targetYear) || (years.includes(2026) && curMonth === 0 ? 2026 : curYear))
    : curYear;

  const events = allEvents.filter((e) => {
    if (period === 'all') return true;
    const d = new Date(Number(e?.timestampMs || 0));
    if (period === 'year') return d.getFullYear() === resolvedYear;
    return d.getFullYear() === curYear && d.getMonth() === curMonth;
  });

  const byTrack = new Map();
  const byArtist = new Map();
  const daySet = new Set();
  const hourSec = new Array(24).fill(0);
  const timeOfDaySeconds = [0, 0, 0, 0]; // Sáng 5-11, Chiều 12-17, Tối 18-21, Đêm 22-4
  const breakdownLabels = period === 'year'
    ? ['T1', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'T8', 'T9', 'T10', 'T11', 'T12']
    : period === 'month'
      ? ['Tuần 1', 'Tuần 2', 'Tuần 3', 'Tuần 4', 'Tuần 5']
      : ['T1', 'T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'T8', 'T9', 'T10', 'T11', 'T12'];
  const breakdownSeconds = new Array(breakdownLabels.length).fill(0);

  let totalSec = 0;
  let totalPlays = 0;
  for (const e of events) {
    const sec = Math.max(0, Number(e?.listenedSec || 0));
    totalSec += sec;
    if (e?.completed) totalPlays += 1;

    const tid = e?.trackId;
    if (tid) {
      const cur = byTrack.get(tid) || {
        trackId: tid,
        title: e.title || 'Unknown',
        artist: e.artist || '',
        thumbUrl: e.thumbUrl || null,
        playCount: 0,
        totalSec: 0,
      };
      if (e.completed) cur.playCount += 1;
      cur.totalSec += sec;
      if (!cur.thumbUrl && e.thumbUrl) cur.thumbUrl = e.thumbUrl;
      byTrack.set(tid, cur);
    }

    const artistName = primaryArtistOf(e?.artist);
    if (artistName) {
      const aCur = byArtist.get(artistName) || {
        name: artistName,
        totalSec: 0,
        playCount: 0,
        thumbUrl: e?.thumbUrl || null,
      };
      aCur.totalSec += sec;
      if (e?.completed) aCur.playCount += 1;
      if (!aCur.thumbUrl && e?.thumbUrl) aCur.thumbUrl = e.thumbUrl;
      byArtist.set(artistName, aCur);
    }

    const ms = Number(e?.timestampMs || 0);
    if (ms > 0) {
      const d = new Date(ms);
      const dayKey = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
      if (sec > 0) daySet.add(dayKey);
      const h = d.getHours();
      hourSec[h] += sec;
      if (h >= 5 && h <= 11) timeOfDaySeconds[0] += sec;
      else if (h >= 12 && h <= 17) timeOfDaySeconds[1] += sec;
      else if (h >= 18 && h <= 21) timeOfDaySeconds[2] += sec;
      else timeOfDaySeconds[3] += sec;

      if (period === 'month') {
        const w = Math.min(4, Math.floor((d.getDate() - 1) / 7));
        breakdownSeconds[w] += sec;
      } else {
        breakdownSeconds[d.getMonth()] += sec;
      }
    }
  }

  // Longest active streak in days
  const sortedDays = [...daySet].sort();
  let longestStreakDays = sortedDays.length ? 1 : 0;
  let curStreak = sortedDays.length ? 1 : 0;
  for (let i = 1; i < sortedDays.length; i++) {
    const prev = Date.parse(`${sortedDays[i - 1]}T00:00:00Z`);
    const cur = Date.parse(`${sortedDays[i]}T00:00:00Z`);
    if (Math.round((cur - prev) / 86400000) === 1) {
      curStreak += 1;
      if (curStreak > longestStreakDays) longestStreakDays = curStreak;
    } else {
      curStreak = 1;
    }
  }

  let peakHour = 21;
  let peakHourMax = -1;
  for (let h = 0; h < 24; h++) {
    if (hourSec[h] > peakHourMax) { peakHourMax = hourSec[h]; peakHour = h; }
  }

  const top = [...byTrack.values()]
    .filter((x) => x.totalSec > 0 || x.playCount > 0)
    .sort((a, b) => (b.totalSec || 0) - (a.totalSec || 0) || b.playCount - a.playCount)
    .slice(0, 10);

  const topArtists = [...byArtist.values()]
    .filter((x) => x.totalSec > 0 || x.playCount > 0)
    .sort((a, b) => (b.totalSec || 0) - (a.totalSec || 0) || b.playCount - a.playCount)
    .slice(0, 6)
    .map((a) => ({
      ...a,
      sharePct: totalSec > 0 ? Math.max(1, Math.round((a.totalSec / totalSec) * 100)) : 0,
    }));

  // Editorial Listening Persona (Anti-AI grounded Vietnamese copy)
  const topTrackShare = totalSec > 0 && top[0] ? top[0].totalSec / totalSec : 0;
  const nightShare = totalSec > 0 ? timeOfDaySeconds[3] / totalSec : 0;
  const morningShare = totalSec > 0 ? timeOfDaySeconds[0] / totalSec : 0;
  let personaTitle = 'Kẻ Lang Thang Giai Điệu';
  let personaDesc = 'Bạn nghe trải rộng qua nhiều nghệ sĩ, giữ nhịp thưởng thức cân bằng và tinh tế suốt năm.';
  if (totalSec <= 0) {
    personaTitle = 'Trang Giấy Trắng';
    personaDesc = 'Mở vài bản nhạc yêu thích để cuốn tập san âm nhạc của bạn bắt đầu ghi dấu.';
  } else if (nightShare >= 0.36) {
    personaTitle = 'Người Gác Đêm';
    personaDesc = 'Khi phố đã lặng sau 22:00 là lúc âm thanh lên tiếng rõ nhất — phần lớn thời lượng nghe của bạn thuộc về đêm muộn.';
  } else if (topTrackShare >= 0.22) {
    personaTitle = 'Tín Đồ Một Đĩa';
    personaDesc = 'Khi đã tìm thấy đúng giai điệu chạm gu, bạn sẵn sàng xoay lại chiếc đĩa ấy hàng chục lần không chán.';
  } else if (morningShare >= 0.34) {
    personaTitle = 'Bình Minh Đầu Ngày';
    personaDesc = 'Âm nhạc là tách cà phê đầu tiên của bạn — khởi động ngày mới với năng lượng sạch và tỉnh táo.';
  } else if (byArtist.size >= 18) {
    personaTitle = 'Nhà Sưu Tầm Đĩa Than';
    personaDesc = `Bạn đã đi qua ${byArtist.size} nghệ sĩ khác nhau, luôn tìm kiếm những lớp âm thanh mới thay vì lặp lối mòn.`;
  }

  const periodLabel = period === 'year'
    ? `Năm ${resolvedYear}`
    : period === 'month'
      ? `Tháng ${curMonth + 1} / ${curYear}`
      : 'Tất cả thời gian';

  return {
    period,
    targetYear: resolvedYear,
    editionYear: period === 'year' ? resolvedYear : curYear,
    periodLabel,
    availableYears: years,
    totalSec,
    totalPlays,
    activeDays: daySet.size,
    longestStreakDays,
    uniqueArtists: byArtist.size,
    peakHour,
    breakdownLabels,
    breakdownSeconds,
    timeOfDaySeconds,
    personaTitle,
    personaDesc,
    top,
    topArtists,
  };
}

function exportEditorialRecapPosterWeb(userName, recap) {
  const c = document.createElement('canvas');
  c.width = 1080;
  c.height = 1920;
  const ctx = c.getContext('2d');
  if (!ctx) return;

  // Archival Cream Paper background + Carbon Ink editorial frame (Zero AI gradient)
  ctx.fillStyle = '#F4EFE6';
  ctx.fillRect(0, 0, 1080, 1920);
  ctx.strokeStyle = '#111113';
  ctx.lineWidth = 3;
  ctx.strokeRect(48, 48, 984, 1824);

  const line = (y) => {
    ctx.strokeStyle = 'rgba(17,17,19,0.22)';
    ctx.lineWidth = 2;
    ctx.beginPath();
    ctx.moveTo(96, y);
    ctx.lineTo(984, y);
    ctx.stroke();
  };

  ctx.fillStyle = '#111113';
  ctx.font = '700 28px "Segoe UI", system-ui, sans-serif';
  ctx.fillText(`TECYMISUT ARCHIVE · ${String(recap.periodLabel || 'NĂM 2026').toUpperCase()}`, 96, 132);

  ctx.fillStyle = '#D9381E';
  ctx.beginPath();
  ctx.arc(964, 122, 14, 0, Math.PI * 2);
  ctx.fill();

  line(164);

  // Oversized edition year
  ctx.fillStyle = '#111113';
  ctx.font = '900 240px "Segoe UI", system-ui, sans-serif';
  ctx.fillText(String(recap.editionYear || 2026), 88, 412);

  ctx.fillStyle = '#52525B';
  ctx.font = '600 32px "Segoe UI", system-ui, sans-serif';
  ctx.fillText(`Ấn bản nghe nhạc cá nhân — ${userName || 'Tecymisut Listener'}`, 96, 476);

  line(520);

  // 3 hairline metrics
  const hrs = Math.floor((recap.totalSec || 0) / 3600);
  const mins = Math.floor(((recap.totalSec || 0) % 3600) / 60);
  const totalStr = hrs > 0 ? `${hrs}g ${mins}p` : `${mins} phút`;
  const stats = [
    ['THỜI LƯỢNG', totalStr],
    ['NGÀY NGHE', `${recap.activeDays || 0} ngày`],
    ['NGHỆ SĨ', `${recap.uniqueArtists || 0}`],
  ];
  stats.forEach(([lbl, val], i) => {
    const x = 96 + i * 308;
    ctx.fillStyle = '#71717A';
    ctx.font = '700 22px "Segoe UI", system-ui, sans-serif';
    ctx.fillText(lbl, x, 580);
    ctx.fillStyle = '#111113';
    ctx.font = '900 54px "Segoe UI", system-ui, sans-serif';
    ctx.fillText(val, x, 646);
  });

  line(696);

  // Top 5 Tracklist
  ctx.fillStyle = '#D9381E';
  ctx.font = '800 24px "Segoe UI", system-ui, sans-serif';
  ctx.fillText('SIDE A · BÀI HÁT NGHE NHIỀU NHẤT', 96, 756);

  const topTracks = (recap.top || []).slice(0, 5);
  topTracks.forEach((tr, i) => {
    const y = 838 + i * 118;
    ctx.fillStyle = '#71717A';
    ctx.font = '800 32px "Segoe UI", system-ui, sans-serif';
    ctx.fillText(String(i + 1).padStart(2, '0'), 96, y);

    ctx.fillStyle = '#111113';
    ctx.font = '800 34px "Segoe UI", system-ui, sans-serif';
    const title = String(tr.title || '').slice(0, 32);
    ctx.fillText(title, 166, y);

    ctx.fillStyle = '#52525B';
    ctx.font = '500 26px "Segoe UI", system-ui, sans-serif';
    const sub = `${String(tr.artist || '').slice(0, 30)} · ${Math.max(1, Math.round((tr.totalSec || 0) / 60))}p`;
    ctx.fillText(sub, 166, y + 38);
    line(y + 66);
  });

  // Persona & Top Artist footer
  const topArtist = recap.topArtists?.[0]?.name || '—';
  ctx.fillStyle = '#111113';
  ctx.font = '800 42px "Segoe UI", system-ui, sans-serif';
  ctx.fillText(recap.personaTitle || 'Kẻ Lang Thang Giai Điệu', 96, 1540);
  ctx.fillStyle = '#52525B';
  ctx.font = '500 28px "Segoe UI", system-ui, sans-serif';
  ctx.fillText(`Nghệ sĩ #1: ${topArtist} · Khung giờ vàng: ${String(recap.peakHour || 0).padStart(2, '0')}:00`, 96, 1560);
  const rankLine = recap.artistRankLabel || (ui.recapArtistStanding?.badge ? `${ui.recapArtistStanding.badge} (${ui.recapArtistStanding.artistName})` : '');
  if (rankLine) {
    ctx.fillStyle = '#D9381E';
    ctx.font = '800 24px monospace';
    ctx.fillText(String(rankLine).slice(0, 44), 96, 1598);
  }

  line(1610);
  // Deterministic barcode + tilted red rubber stamp on Web Poster PNG
  const seed = `${recap.editionYear || 2026}-${recap.totalSec || 0}-${recap.totalPlays || 0}-${userName || ''}`;
  let bh = 2166136261 >>> 0;
  for (let i = 0; i < seed.length; i++) bh = Math.imul((bh ^ seed.charCodeAt(i)) >>> 0, 16777619) >>> 0;
  const barWidths = Array.from({ length: 36 }, (_, idx) => {
    const v = (((bh >>> (idx % 24)) ^ ((idx * 31) >>> 0)) & 3);
    return v === 0 ? 1 : v === 1 ? 2 : v === 2 ? 3 : 1;
  });
  const totalU = barWidths.reduce((a, b) => a + b, 0) + barWidths.length;
  const uW = 888 / totalU;
  let bx = 96;
  ctx.fillStyle = '#111113';
  for (const wU of barWidths) {
    ctx.fillRect(bx, 1644, wU * uW, 86);
    bx += (wU + 1) * uW;
  }
  ctx.fillStyle = '#52525B';
  ctx.font = '700 24px monospace';
  ctx.fillText(`ADMIT ONE · TM-${String(recap.editionYear || 2026)}-${String(recap.totalPlays || 0).padStart(4, '0')}`, 96, 1784);

  // Tilted Vermilion rubber stamp (-11 deg)
  ctx.save();
  ctx.translate(820, 240);
  ctx.rotate((-11 * Math.PI) / 180);
  ctx.strokeStyle = '#D9381E';
  ctx.lineWidth = 6;
  ctx.strokeRect(-165, -42, 330, 84);
  ctx.fillStyle = '#D9381E';
  ctx.font = '900 32px monospace';
  ctx.fillText(`VERIFIED · ${recap.editionYear || 2026}`, -144, 11);
  ctx.restore();

  const a = document.createElement('a');
  a.href = c.toDataURL('image/png');
  a.download = `tecymisut-recap-${recap.editionYear || 2026}.png`;
  a.click();
  showToast(`Đã lưu Poster Recap ${recap.editionYear || 2026} (PNG)`);
}

function recapTicketIdOf(recap) {
  if (!recap) return 'YEAR_2026';
  if (recap.period === 'year') return `YEAR_${recap.targetYear || recap.editionYear || 2026}`;
  if (recap.period === 'all') return 'ALL';
  const now = new Date();
  return `MONTH_${now.getFullYear()}_${now.getMonth() + 1}`;
}

function saveCurrentRecapTicketWeb() {
  const recap = ui.recapData || buildRecap(ui.recapPeriod, ui.recapYear);
  if (!recap) return;
  const id = recapTicketIdOf(recap);
  const st = ui.recapArtistStanding;
  const rankLine = st?.badge ? `${st.badge} · ${st.artistName}` : '';
  const ticket = {
    id,
    editionYear: String(recap.editionYear || 2026),
    periodLabel: recap.periodLabel || `Năm ${recap.editionYear || 2026}`,
    userName: library.profile?.name || 'Tecymisut Listener',
    totalSeconds: Math.max(0, Math.floor(recap.totalSec || 0)),
    totalPlays: Math.max(0, Math.floor(recap.totalPlays || 0)),
    activeDays: Math.max(0, Math.floor(recap.activeDays || 0)),
    longestStreakDays: Math.max(0, Math.floor(recap.longestStreakDays || 0)),
    peakHour: Number(recap.peakHour ?? 21),
    personaTitle: recap.personaTitle || 'Kẻ Lang Thang Giai Điệu',
    topTracks: (recap.top || []).slice(0, 5).map((t) => t.title || ''),
    topArtists: (recap.topArtists || []).slice(0, 5).map((a) => a.name || ''),
    artistRankLabel: rankLine,
    savedAtMs: Date.now(),
  };
  const prev = Array.isArray(library.savedRecapTickets) ? library.savedRecapTickets : [];
  library.savedRecapTickets = [ticket, ...prev.filter((x) => x.id !== id)].slice(0, 24);
  saveLibrary(true);
  showToast(`Đã lưu Cuống Vé ${ticket.periodLabel} vào Hộp Vé!`);
  render();
}

function ensureRecapArtistStanding(recap) {
  const topA = recap?.topArtists?.[0];
  if (!topA?.name) {
    ui.recapArtistStanding = null;
    ui.recapArtistStandingKey = '';
    return;
  }
  const key = `${topA.name}:${topA.totalSec}:${authState.session?.userId || 'guest'}`;
  if (ui.recapArtistStandingKey === key) return;
  ui.recapArtistStandingKey = key;
  ui.recapArtistStanding = null;
  fetchArtistListenerStanding(topA.name, topA.totalSec, authState.session?.userId)
    .then((st) => {
      if (ui.recapArtistStandingKey !== key) return;
      ui.recapArtistStanding = st;
      if (ui.recapOpen || ui.recapStoryOpen) render();
    })
    .catch(() => {});
}

function collectArtists() {
  const map = new Map();
  for (const t of [...(library.liked || []), ...(library.recent || [])]) {
    const name = (t.artist || 'Khác').split(',')[0].trim();
    if (!name) continue;
    const list = map.get(name) || [];
    if (!list.some((x) => x.id === t.id)) list.push(t);
    map.set(name, list);
  }
  return [...map.entries()].sort((a, b) => b[1].length - a[1].length);
}

const SPOTIFY_PASTELS = ['#a9a9fa', '#9cf0df', '#d8a8fa', '#ffc1a1', '#f5e693', '#fcacc8', '#9ccefd'];

function primaryArtistOf(raw) {
  const s = String(raw || '').split(/[,&×]|\bfeat\.?\b|\bft\.?\b|\bx\b/i)[0]?.trim() || '';
  return s || String(raw || '').trim() || 'Tecymisut';
}

function buildRadioMixes(pool, autoTopMix = [], limit = 7) {
  const seen = new Set();
  const cleanPool = [];
  for (const t of pool || []) {
    if (!t?.id || !t.title || seen.has(t.id)) continue;
    seen.add(t.id);
    cleanPool.push(t);
  }
  if (!cleanPool.length || limit <= 0) return [];

  const byArtist = new Map();
  for (const t of cleanPool) {
    const key = primaryArtistOf(t.artist);
    if (/^(unknown|trên máy|khác)$/i.test(key)) continue;
    if (!byArtist.has(key)) byArtist.set(key, []);
    byArtist.get(key).push(t);
  }
  const rankedArtists = [...byArtist.entries()].sort((a, b) => b[1].length - a[1].length);
  const out = [];

  if (autoTopMix.length >= 3) {
    const topTracks = autoTopMix.map((e) => e.track).filter(Boolean);
    const thumbs = [...new Set(topTracks.map((t) => t.thumbUrl).filter(Boolean))];
    const names = [...new Set(topTracks.map((t) => primaryArtistOf(t.artist)))].slice(0, 5);
    out.push({
      id: 'radio_auto_top50',
      title: 'Top 50',
      badge: 'MIX',
      subtitle: names.join(', '),
      centerThumb: thumbs[0] || '',
      leftThumb: thumbs[1] || thumbs[0] || '',
      rightThumb: thumbs[2] || thumbs[0] || '',
      pastel: SPOTIFY_PASTELS[1],
      tracks: topTracks,
    });
  }

  rankedArtists.forEach(([artist, list], idx) => {
    if (out.length >= limit) return;
    const comps = rankedArtists.filter(([n]) => n !== artist);
    const c1 = comps.length ? comps[idx % comps.length] : null;
    const c2 = comps.length ? comps[(idx + 1) % comps.length] : null;
    const compNames = comps.slice(idx % Math.max(1, comps.length)).concat(comps).map(([n]) => n);
    const subNames = [...new Set([artist, ...compNames])].slice(0, 5);
    const qIds = new Set(list.map((t) => t.id));
    const queue = [...list];
    for (const [, cList] of comps) {
      for (const t of cList.slice(0, 2)) {
        if (queue.length >= 25) break;
        if (!qIds.has(t.id)) { qIds.add(t.id); queue.push(t); }
      }
      if (queue.length >= 25) break;
    }
    const centerThumb = list.find((t) => t.thumbUrl)?.thumbUrl || '';
    const leftThumb = c1?.[1]?.find((t) => t.thumbUrl)?.thumbUrl || list[1]?.thumbUrl || centerThumb;
    const rightThumb = c2?.[1]?.find((t) => t.thumbUrl)?.thumbUrl || list[2]?.thumbUrl || centerThumb;
    const colorIdx = out.length === 0 ? 0 : (out.length + 1) % SPOTIFY_PASTELS.length;
    out.push({
      id: `radio_art_${artist.toLowerCase()}`,
      title: artist,
      badge: 'RADIO',
      subtitle: subNames.join(', '),
      centerThumb,
      leftThumb,
      rightThumb,
      pastel: SPOTIFY_PASTELS[colorIdx],
      tracks: queue,
    });
  });
  return out;
}

const SP_BRAND_SVG = `<svg viewBox="0 0 24 24" width="18" height="18" aria-hidden="true"><circle cx="12" cy="12" r="11.2" fill="#0d0d0f"/><g fill="none" stroke="var(--sp-bg)" stroke-width="1.55" stroke-linecap="round" stroke-linejoin="round"><path d="M12 4.6v14.8M5.6 8.3l12.8 7.4M18.4 8.3L5.6 15.7"/><path d="M10.1 6.7L12 8.5l1.9-1.8M10.1 17.3L12 15.5l1.9 1.8M6.6 10.9l2.4-.7-.6-2.4M17.4 13.1l-2.4.7.6 2.4M17.4 10.9l-2.4-.7.6-2.4M6.6 13.1l2.4.7-.6 2.4"/></g></svg>`;

function renderSpotifyPosterHtml({ title, badge = 'RADIO', pastel, centerThumb, leftThumb, rightThumb }) {
  const imgTag = (u) => (u ? `<img src="${esc(u)}" alt="" loading="lazy"/>` : '');
  const longCls = String(title || '').length > 13 ? ' long' : '';
  return `
    <div class="sp-poster" style="--sp-bg:${pastel}">
      <div class="sp-circles">
        <div class="sp-circle left">${imgTag(leftThumb)}</div>
        <div class="sp-circle right">${imgTag(rightThumb)}</div>
        <div class="sp-circle center">${imgTag(centerThumb)}</div>
      </div>
      <div class="sp-top">
        <span class="sp-brand">${SP_BRAND_SVG}</span>
        <span class="sp-badge">${esc(badge)}</span>
      </div>
      <div class="sp-title${longCls}">${esc(title)}</div>
      <div class="art-play">${ico('play', 24)}</div>
    </div>`;
}

// ---- Xuất Video Full HD 1080p 60fps & Ảnh PNG Đĩa nhạc + Lyrics (Cắt đoạn 3–30s + Xem trước trực tiếp!) ----
let exportRecorder = null;
let exportChunks = [];
let exportRafId = 0;
let exportAudioCtx = null;
let exportAudioSrc = null;
let previewRafId = 0;
let previewPosMs = 0;
let previewLastMs = 0;
let previewSmoothIdx = -1;
let exportCanvas = null;
let exportCoverImg = null;
let exportCoverUrl = '';
let exportSmoothIdx = -1;
let exportAngle = 0;
let exportLastFrameMs = 0;

function getTrackTotalSec() {
  const d = Math.floor((player.durMs || (player.track?.durationSec || 180) * 1000) / 1000);
  return Math.max(10, d);
}

function clampExportSegment() {
  const total = getTrackTotalSec();
  ui.exportClipDurSec = Math.max(3, Math.min(30, Math.min(total, Math.round(ui.exportClipDurSec || 15))));
  const maxStart = Math.max(0, total - ui.exportClipDurSec);
  ui.exportClipStartSec = Math.max(0, Math.min(maxStart, Math.round(ui.exportClipStartSec || 0)));
}

function lyricAtSec(sec) {
  const lines = player.lyrics?.lines || [];
  if (!lines.length) return '';
  if (!player.lyrics?.synced) return lines[0].text;
  const pos = sec * 1000 + getTrackLyricOffsetMs();
  let active = 0;
  for (let i = 0; i < lines.length; i++) {
    if (lines[i].timeMs <= pos) active = i; else break;
  }
  return lines[active]?.text || '';
}

function stopExportPreview() {
  ui.exportPreviewing = false;
  cancelAnimationFrame(previewRafId);
  previewRafId = 0;
}

async function renderExportPreviewLoop() {
  cancelAnimationFrame(previewRafId);
  const canvas = document.getElementById('exp-preview-canvas');
  if (!canvas || !ui.exportModalOpen || !player.track) return;
  const isPort = ui.exportRatio === '9:16';
  const W = isPort ? 540 : 960;
  const H = isPort ? 960 : 540;
  if (canvas.width !== W || canvas.height !== H) { canvas.width = W; canvas.height = H; }
  const ctx = canvas.getContext('2d');
  const cover = await loadExportCoverImg(player.track.thumbUrl);
  if (!ui.exportModalOpen) return;

  clampExportSegment();
  const startMs = ui.exportClipStartSec * 1000;
  const endMs = startMs + ui.exportClipDurSec * 1000;
  if (previewPosMs < startMs || previewPosMs >= endMs) previewPosMs = startMs;
  previewSmoothIdx = -1;
  previewLastMs = performance.now();

  const step = (now) => {
    const c = document.getElementById('exp-preview-canvas');
    if (!c || !ui.exportModalOpen || !player.track) return;
    const dt = Math.min(0.1, Math.max(0, (now - previewLastMs) / 1000));
    previewLastMs = now;
    if (ui.exportPreviewing) {
      previewPosMs += dt * 1000;
      if (previewPosMs >= endMs) {
        previewPosMs = startMs;
        previewSmoothIdx = -1;
        if (player.playing) seekToMs(startMs);
      }
    } else {
      previewPosMs = startMs;
    }
    const ang = ((previewPosMs % 14000) / 14000) * Math.PI * 2;
    drawExportFrame(ctx, W, H, cover, dt, previewPosMs, ang, true);
    const pTime = document.getElementById('exp-prev-time');
    if (pTime) pTime.textContent = `${fmtDur(previewPosMs / 1000)} / ${fmtDur(endMs / 1000)}`;
    if (ui.exportPreviewing) previewRafId = requestAnimationFrame(step);
  };

  drawExportFrame(ctx, W, H, cover, 0, previewPosMs, ((previewPosMs % 14000) / 14000) * Math.PI * 2, true);
  if (ui.exportPreviewing) previewRafId = requestAnimationFrame(step);
}

async function loadExportCoverImg(url) {
  if (!url) return null;
  if (exportCoverImg && exportCoverUrl === url) return exportCoverImg;
  let src = url;
  if (IS_TAURI && url.startsWith('https://')) {
    try {
      src = await tauriInvoke()('fetch_image_data_url', { url });
    } catch {}
  }
  return new Promise((resolve) => {
    const img = new Image();
    if (!src.startsWith('data:')) img.crossOrigin = 'anonymous';
    img.onload = () => { exportCoverImg = img; exportCoverUrl = url; resolve(img); };
    img.onerror = () => resolve(null);
    img.src = src;
  });
}

function wrapCanvasText(ctx, text, maxW) {
  const words = String(text || '').split(/\s+/).filter(Boolean);
  const lines = [];
  let cur = '';
  for (const w of words) {
    const test = cur ? `${cur} ${w}` : w;
    if (ctx.measureText(test).width > maxW && cur) {
      lines.push(cur);
      cur = w;
    } else {
      cur = test;
    }
  }
  if (cur) lines.push(cur);
  return lines.length ? lines : [''];
}

function drawExportFrame(ctx, W, H, coverImg, dtSec, posMsOverride = null, angleOverride = null, isPreview = false) {
  const t = player.track;
  if (!t) return;
  const isPort = H > W;
  const sc = W / (isPort ? 1080 : 1920);
  const p = library.profile;
  if (angleOverride !== null) {
    exportAngle = angleOverride;
  } else if (player.playing) {
    exportAngle = (exportAngle + dtSec * ((Math.PI * 2) / 14)) % (Math.PI * 2);
  }

  // 1. Nền Liquid Glass xám đen mịn Full HD (không có thanh trạng thái hay viền cắt)
  const bg = ctx.createRadialGradient(W * 0.35, H * 0.30, 40 * sc, W * 0.5, H * 0.5, Math.max(W, H) * 0.85);
  bg.addColorStop(0, '#1c2430');
  bg.addColorStop(0.55, '#0d1016');
  bg.addColorStop(1, '#07080b');
  ctx.fillStyle = bg;
  ctx.fillRect(0, 0, W, H);

  if (coverImg) {
    ctx.save();
    ctx.globalAlpha = 0.16;
    ctx.filter = `blur(${Math.round(80 * sc)}px) saturate(140%)`;
    const isc = Math.max(W / coverImg.width, H / coverImg.height) * 1.15;
    const dw = coverImg.width * isc;
    const dh = coverImg.height * isc;
    ctx.drawImage(coverImg, (W - dw) / 2, (H - dh) / 2, dw, dh);
    ctx.restore();
  }

  // 2. Vị trí Đĩa nhạc & Lyrics
  let vx, vy, vr, lx, lyTop, lyBot, lMaxW;
  if (isPort) {
    vx = W * 0.5; vy = H * 0.31; vr = 268 * sc;
    lx = W * 0.5; lyTop = H * 0.56; lyBot = H * 0.90; lMaxW = W - 130 * sc;
  } else {
    const lyrLeft = Boolean(p.landscapeLyricsOnLeft);
    vx = lyrLeft ? W * 0.72 : W * 0.28;
    vy = H * 0.46;
    vr = 290 * sc;
    lx = lyrLeft ? W * 0.28 : W * 0.72;
    lyTop = H * 0.12; lyBot = H * 0.88; lMaxW = W * 0.43;
  }

  // 3. Vẽ Đĩa Vinyl xoay Full HD sắc nét
  ctx.save();
  ctx.shadowColor = 'rgba(0,0,0,0.68)';
  ctx.shadowBlur = 70 * sc;
  ctx.shadowOffsetY = 24 * sc;
  ctx.beginPath();
  ctx.arc(vx, vy, vr, 0, Math.PI * 2);
  ctx.fillStyle = '#11141a';
  ctx.fill();
  ctx.restore();

  ctx.save();
  ctx.translate(vx, vy);
  ctx.rotate(exportAngle);

  ctx.beginPath();
  ctx.arc(0, 0, vr, 0, Math.PI * 2);
  ctx.fillStyle = '#11141a';
  ctx.fill();
  for (let rr = vr * 0.62; rr < vr - 4 * sc; rr += 8 * sc) {
    ctx.beginPath();
    ctx.arc(0, 0, rr, 0, Math.PI * 2);
    ctx.strokeStyle = 'rgba(255,255,255,0.045)';
    ctx.lineWidth = Math.max(1, 1.5 * sc);
    ctx.stroke();
  }
  const sheen = ctx.createLinearGradient(-vr, -vr, vr, vr);
  sheen.addColorStop(0, 'rgba(255,255,255,0.08)');
  sheen.addColorStop(0.45, 'rgba(255,255,255,0)');
  sheen.addColorStop(0.55, 'rgba(255,255,255,0)');
  sheen.addColorStop(1, 'rgba(255,255,255,0.07)');
  ctx.beginPath();
  ctx.arc(0, 0, vr, 0, Math.PI * 2);
  ctx.fillStyle = sheen;
  ctx.fill();

  const cr = vr * 0.56;
  ctx.save();
  ctx.beginPath();
  ctx.arc(0, 0, cr, 0, Math.PI * 2);
  ctx.clip();
  if (coverImg) {
    const cs = Math.max((cr * 2) / coverImg.width, (cr * 2) / coverImg.height);
    ctx.drawImage(coverImg, -(coverImg.width * cs) / 2, -(coverImg.height * cs) / 2, coverImg.width * cs, coverImg.height * cs);
  } else {
    ctx.fillStyle = '#1b2029';
    ctx.fillRect(-cr, -cr, cr * 2, cr * 2);
  }
  ctx.restore();

  ctx.beginPath();
  ctx.arc(0, 0, cr, 0, Math.PI * 2);
  ctx.strokeStyle = 'rgba(255,255,255,0.24)';
  ctx.lineWidth = Math.max(1.5, 4 * sc);
  ctx.stroke();

  ctx.beginPath();
  ctx.arc(0, 0, vr * 0.10, 0, Math.PI * 2);
  ctx.fillStyle = '#08090c';
  ctx.fill();
  ctx.strokeStyle = 'rgba(255,255,255,0.28)';
  ctx.lineWidth = Math.max(1.5, 3 * sc);
  ctx.stroke();

  ctx.beginPath();
  ctx.arc(0, 0, vr - sc, 0, Math.PI * 2);
  ctx.strokeStyle = 'rgba(255,255,255,0.16)';
  ctx.lineWidth = Math.max(1.5, 3 * sc);
  ctx.stroke();
  ctx.restore();

  // Tên bài & Nghệ sĩ tinh gọn dưới đĩa
  ctx.save();
  ctx.textAlign = 'center';
  ctx.textBaseline = 'middle';
  const metaY = vy + vr + (isPort ? 72 : 64) * sc;
  ctx.font = `800 ${Math.round((isPort ? 36 : 30) * sc)}px "Segoe UI Variable", "Segoe UI", sans-serif`;
  ctx.fillStyle = 'rgba(244, 246, 250, 0.94)';
  const titleShow = t.title.length > 36 ? `${t.title.slice(0, 35)}…` : t.title;
  ctx.fillText(titleShow, vx, metaY);
  ctx.font = `600 ${Math.round((isPort ? 24 : 20) * sc)}px "Segoe UI Variable", "Segoe UI", sans-serif`;
  ctx.fillStyle = 'rgba(154, 162, 180, 0.85)';
  const artShow = t.artist.length > 42 ? `${t.artist.slice(0, 41)}…` : t.artist;
  ctx.fillText(artShow, vx, metaY + (isPort ? 44 : 36) * sc);
  ctx.restore();

  // 4. Vẽ Lời bài hát Karaoke đồng bộ phát sáng mượt
  const lines = player.lyrics?.lines || [];
  const offset = getTrackLyricOffsetMs(t.id);
  const posMs = (posMsOverride !== null ? posMsOverride : player.posMs) + offset;
  let active = 0;
  if (player.lyrics?.synced && lines.length) {
    active = -1;
    for (let i = 0; i < lines.length; i++) {
      if (lines[i].timeMs <= posMs) active = i; else break;
    }
    if (active < 0) active = 0;
  }
  if (isPreview) {
    if (previewSmoothIdx < 0) previewSmoothIdx = active;
    else previewSmoothIdx += (active - previewSmoothIdx) * Math.min(1, dtSec * 8.5);
  } else {
    if (exportSmoothIdx < 0) exportSmoothIdx = active;
    else exportSmoothIdx += (active - exportSmoothIdx) * Math.min(1, dtSec * 8.5);
  }
  const smoothCur = isPreview ? previewSmoothIdx : exportSmoothIdx;

  const lyrCenterY = (lyTop + lyBot) / 2;
  const lineGap = (isPort ? 112 : 108) * sc;

  ctx.save();
  ctx.beginPath();
  ctx.rect(lx - lMaxW / 2 - 40 * sc, lyTop, lMaxW + 80 * sc, lyBot - lyTop);
  ctx.clip();
  ctx.textAlign = 'center';
  ctx.textBaseline = 'middle';

  if (!lines.length) {
    ctx.font = `700 ${Math.round(32 * sc)}px "Segoe UI Variable", "Segoe UI", sans-serif`;
    ctx.fillStyle = 'rgba(154, 162, 180, 0.55)';
    ctx.fillText('Chưa có lời bài hát', lx, lyrCenterY);
  } else {
    for (let i = Math.max(0, active - 4); i <= Math.min(lines.length - 1, active + 4); i++) {
      const dist = i - smoothCur;
      const y = lyrCenterY + dist * lineGap;
      if (y < lyTop - 80 * sc || y > lyBot + 80 * sc) continue;
      const isAct = i === active;
      const alpha = isAct ? 1 : Math.max(0.14, 0.42 - Math.abs(dist) * 0.10);
      const fSize = Math.round((isAct ? (isPort ? 48 : 50) : (isPort ? 34 : 35)) * sc);
      ctx.font = `${isAct ? 800 : 700} ${fSize}px "Segoe UI Variable", "Segoe UI", sans-serif`;
      const wrapped = wrapCanvasText(ctx, lines[i].text, lMaxW).slice(0, 2);
      const lh = fSize * 1.24;
      const startY = y - ((wrapped.length - 1) * lh) / 2;
      ctx.save();
      if (isAct) {
        ctx.shadowColor = 'rgba(255, 255, 255, 0.34)';
        ctx.shadowBlur = 22 * sc;
      }
      ctx.fillStyle = `rgba(255, 255, 255, ${alpha.toFixed(2)})`;
      wrapped.forEach((wl, wi) => ctx.fillText(wl, lx, startY + wi * lh));
      ctx.restore();
    }
  }
  ctx.restore();
}

function uint8ToBase64(bytes) {
  let bin = '';
  const step = 0x8000;
  for (let i = 0; i < bytes.length; i += step) {
    bin += String.fromCharCode(...bytes.subarray(i, i + step));
  }
  return btoa(bin);
}

async function saveBlobExport(blob, filename) {
  if (IS_TAURI) {
    const buf = new Uint8Array(await blob.arrayBuffer());
    const chunkSize = 384 * 1024; // bội số của 3 để base64 sạch không pad thừa giữa chừng
    let savedPath = '';
    for (let off = 0; off < buf.length; off += chunkSize) {
      const slice = buf.subarray(off, Math.min(buf.length, off + chunkSize));
      const isFirst = off === 0;
      const isLast = off + chunkSize >= buf.length;
      savedPath = await tauriInvoke()('write_export_chunk', {
        filename,
        chunkB64: uint8ToBase64(slice),
        reset: isFirst,
        reveal: isLast,
      });
    }
    return savedPath;
  }
  const a = document.createElement('a');
  a.href = URL.createObjectURL(blob);
  a.download = filename;
  a.click();
  setTimeout(() => URL.revokeObjectURL(a.href), 5000);
  return filename;
}

function makeExportFilename(ext) {
  const slug = String(player.track?.title || 'Tecymisut')
    .normalize('NFD').replace(/[\u0300-\u036f]/g, '')
    .replace(/[^a-zA-Z0-9]+/g, '_').replace(/^_|_$/g, '').slice(0, 32) || 'Tecymisut';
  const ratioTag = ui.exportRatio === '9:16' ? '9x16' : '16x9';
  return `Tecymisut_${slug}_${ratioTag}_${Date.now().toString().slice(-5)}.${ext}`;
}

async function exportSnapshotPng() {
  if (!player.track || ui.exportBusy) return;
  stopExportPreview();
  clampExportSegment();
  ui.exportBusy = true; render();
  try {
    const W = ui.exportRatio === '9:16' ? 1080 : 1920;
    const H = ui.exportRatio === '9:16' ? 1920 : 1080;
    const canvas = document.createElement('canvas');
    canvas.width = W; canvas.height = H;
    const ctx = canvas.getContext('2d');
    const cover = await loadExportCoverImg(player.track.thumbUrl);
    const snapMs = ui.exportClipStartSec * 1000;
    exportSmoothIdx = -1;
    drawExportFrame(ctx, W, H, cover, 0, snapMs, ((snapMs % 14000) / 14000) * Math.PI * 2, false);
    const blob = await new Promise((res) => canvas.toBlob(res, 'image/png'));
    const path = await saveBlobExport(blob, makeExportFilename('png'));
    ui.exportModalOpen = false;
    showToast(`Đã lưu ảnh 1080p: ${IS_TAURI ? 'Videos\\Tecymisut' : path}`);
  } catch (e) {
    showToast(`Lỗi lưu ảnh: ${e?.message || e}`);
  } finally {
    ui.exportBusy = false; render();
  }
}

function base64ToArrayBuffer(b64) {
  const bin = atob(b64);
  const bytes = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
  return bytes.buffer;
}

async function fetchTrackAudioBuffer(track) {
  let arrBuf = null;
  if (track.source === 'LOCAL') {
    const localUrl = localFilesMap.get(track.id);
    if (localUrl) {
      const r = await fetch(localUrl);
      if (r.ok) arrBuf = await r.arrayBuffer();
    }
  } else if (IS_TAURI) {
    try {
      const b64 = await tauriInvoke()('yt_fetch_audio_b64', { videoId: track.id });
      if (b64) arrBuf = base64ToArrayBuffer(b64);
    } catch {}
  }
  if (!arrBuf) return null;
  const Ctx = window.AudioContext || window.webkitAudioContext;
  if (!Ctx) return null;
  const ctx = new Ctx();
  try {
    const decoded = await ctx.decodeAudioData(arrBuf.slice(0));
    return { ctx, buffer: decoded };
  } catch {
    ctx.close().catch(() => {});
    return null;
  }
}

async function startVideoExport() {
  if (!player.track || ui.exportRecording || ui.exportBusy) return;
  if (typeof MediaRecorder === 'undefined') {
    showToast('Trình duyệt này không hỗ trợ quay video Canvas');
    return;
  }
  stopExportPreview();
  clampExportSegment();
  ui.exportBusy = true; render();
  showToast('Đang tải âm thanh gốc để ghép vào video 1080p...');
  try {
    const W = ui.exportRatio === '9:16' ? 1080 : 1920;
    const H = ui.exportRatio === '9:16' ? 1920 : 1080;
    const clipStartMs = ui.exportClipStartSec * 1000;
    const targetMs = ui.exportClipDurSec * 1000;
    exportCanvas = document.createElement('canvas');
    exportCanvas.width = W; exportCanvas.height = H;
    const ctx = exportCanvas.getContext('2d');

    // Tải song song ảnh bìa + âm thanh gốc (AAC/M4A) để ghép trọn tiếng vào video
    const [cover, audioPack] = await Promise.all([
      loadExportCoverImg(player.track.thumbUrl),
      fetchTrackAudioBuffer(player.track),
    ]);

    exportSmoothIdx = -1;
    exportLastFrameMs = performance.now();
    drawExportFrame(ctx, W, H, cover, 0, clipStartMs, ((clipStartMs % 14000) / 14000) * Math.PI * 2, false);

    // Tạm dừng trình phát nền trong lúc xuất để không bị vọng tiếng đôi
    if (player.playing) togglePlay();

    const stream = exportCanvas.captureStream(60);
    let hasAudio = false;
    if (audioPack) {
      exportAudioCtx = audioPack.ctx;
      if (exportAudioCtx.state === 'suspended') await exportAudioCtx.resume().catch(() => {});
      const dest = exportAudioCtx.createMediaStreamDestination();
      exportAudioSrc = exportAudioCtx.createBufferSource();
      exportAudioSrc.buffer = audioPack.buffer;
      exportAudioSrc.connect(dest);
      // Cho người dùng nghe nhẹ đúng đoạn đang xuất (nếu muốn theo dõi tiến độ)
      const monitorGain = exportAudioCtx.createGain();
      monitorGain.gain.value = Math.max(0.15, (player.volume || 80) / 100);
      exportAudioSrc.connect(monitorGain);
      monitorGain.connect(exportAudioCtx.destination);
      dest.stream.getAudioTracks().forEach((tr) => stream.addTrack(tr));
      hasAudio = true;
    }

    const candidates = hasAudio
      ? [
          { mime: 'video/mp4;codecs=avc1.42E01E,mp4a.40.2', ext: 'mp4' },
          { mime: 'video/mp4;codecs=avc1,mp4a.40.2', ext: 'mp4' },
          { mime: 'video/mp4;codecs=avc1,opus', ext: 'mp4' },
          { mime: 'video/webm;codecs=vp9,opus', ext: 'webm' },
          { mime: 'video/webm;codecs=vp8,opus', ext: 'webm' },
          { mime: 'video/webm', ext: 'webm' },
        ]
      : [
          { mime: 'video/mp4;codecs=avc1', ext: 'mp4' },
          { mime: 'video/mp4', ext: 'mp4' },
          { mime: 'video/webm;codecs=vp9', ext: 'webm' },
          { mime: 'video/webm', ext: 'webm' },
        ];
    const picked = candidates.find((c) => MediaRecorder.isTypeSupported(c.mime)) || { mime: '', ext: 'webm' };
    exportChunks = [];
    exportRecorder = new MediaRecorder(stream, {
      ...(picked.mime ? { mimeType: picked.mime } : {}),
      videoBitsPerSecond: 10_000_000,
      audioBitsPerSecond: 192_000,
    });
    exportRecorder.ondataavailable = (ev) => { if (ev.data?.size) exportChunks.push(ev.data); };
    exportRecorder.onstop = async () => {
      cancelAnimationFrame(exportRafId);
      try { exportAudioSrc?.stop(); } catch {}
      exportAudioSrc = null;
      if (exportAudioCtx) { exportAudioCtx.close().catch(() => {}); exportAudioCtx = null; }
      const blob = new Blob(exportChunks, { type: picked.mime || 'video/webm' });
      exportChunks = [];
      ui.exportBusy = true; render();
      try {
        await saveBlobExport(blob, makeExportFilename(picked.ext));
        showToast(IS_TAURI
          ? `Đã lưu video ${ui.exportTargetDurSec}s 1080p${hasAudio ? ' có âm thanh' : ''} vào Videos\\Tecymisut!`
          : `Đã tải video ${ui.exportTargetDurSec}s 1080p${hasAudio ? ' có âm thanh' : ''}!`);
      } catch (e) {
        showToast(`Lỗi lưu video: ${e?.message || e}`);
      } finally {
        ui.exportBusy = false; ui.exportRecording = false; render();
      }
    };

    const startedAt = performance.now();
    const tick = (now) => {
      if (!ui.exportRecording) return;
      const elapsedMs = now - startedAt;
      const dt = Math.min(0.1, Math.max(0, (now - exportLastFrameMs) / 1000));
      exportLastFrameMs = now;
      const simPos = clipStartMs + elapsedMs;
      const ang = ((simPos % 14000) / 14000) * Math.PI * 2;
      drawExportFrame(ctx, W, H, cover, dt, simPos, ang, false);
      const lbl = document.getElementById('rec-time');
      if (lbl) lbl.textContent = `${fmtDur(elapsedMs / 1000)} / ${fmtDur(targetMs / 1000)}`;
      if (elapsedMs >= targetMs) {
        stopVideoExport();
        return;
      }
      exportRafId = requestAnimationFrame(tick);
    };

    ui.exportBusy = false;
    ui.exportModalOpen = false;
    ui.exportRecording = true;
    ui.exportStartMs = Date.now();
    ui.exportTargetDurSec = ui.exportClipDurSec;
    exportRecorder.start(400);
    if (exportAudioSrc) {
      const safeOffset = Math.min(ui.exportClipStartSec, Math.max(0, exportAudioSrc.buffer.duration - 1));
      exportAudioSrc.start(0, safeOffset, ui.exportClipDurSec + 0.15);
    }
    exportRafId = requestAnimationFrame(tick);
    showToast(`Đang xuất ${ui.exportClipDurSec}s 1080p 60fps${hasAudio ? ' kèm âm thanh gốc' : ''}...`);
    render();
  } catch (e) {
    try { exportAudioSrc?.stop(); } catch {}
    exportAudioSrc = null;
    if (exportAudioCtx) { exportAudioCtx.close().catch(() => {}); exportAudioCtx = null; }
    ui.exportBusy = false; ui.exportRecording = false;
    showToast(`Không khởi tạo được quay video: ${e?.message || e}`);
    render();
  }
}

function stopVideoExport() {
  if (!ui.exportRecording || !exportRecorder) return;
  ui.exportRecording = false;
  cancelAnimationFrame(exportRafId);
  try { exportAudioSrc?.stop(); } catch {}
  try { exportRecorder.stop(); } catch {}
}

let lastWinUpdateCheckMs = 0;

function extractLatestNotesText(raw) {
  const lines = String(raw || '').split(/\r?\n/);
  const out = [];
  let started = false;
  for (const rawLine of lines) {
    const t = rawLine.trim();
    if (t.startsWith('### ')) {
      if (started) break;
      started = true;
      const head = t.replace(/^#+\s*/, '').replace(/^Có gì mới\s*[—–:-]?\s*/i, '').trim();
      if (head && !/^Download\s+(Windows|Android)/i.test(head)) out.push(head);
    } else if (t === '---') {
      if (started) break;
    } else if (started && (t.startsWith('- ') || t.startsWith('* '))) {
      const clean = t.slice(2).replace(/\*\*/g, '').replace(/`/g, '').trim();
      if (clean) out.push(`• ${clean}`);
    }
  }
  return out.slice(0, 6).join('\n');
}

// ---- Cập nhật Windows 1 chạm (Kiểm tra + Dự phòng Atom không giới hạn API + Tải trực tiếp) ----
const WEB_WHATS_NEW = {
  sig: 'v2027_tet_dinh_mui_firework_rhythm_month_plays_v21',
  title: 'Có gì mới — Sự kiện Tết Đinh Mùi 2027, Gameplay Kích Pháo Hoa & Reset Lượt Nghe Tháng',
  bullets: [
    'Sự kiện Tết Đinh Mùi 2027 (LIMIT · Xuân 2027): Gỡ bỏ hoàn toàn Giáng Sinh 2026, đưa thẻ vuông Tết 2027 sơn mài đỏ-vàng gọn vào chung hàng Phát gần đây, kèm 4 Khung AVT Tết, 3 Nền động Tết, 14 Hiệu ứng & Font Thư Pháp trong Máy Quay Tết (đồ Giáng Sinh 2026 cũ ai đã đổi vẫn được giữ nguyên).',
    'Gameplay mới toanh — Kích Pháo Hoa Canh Nhịp Giao Thừa (25s): Bỏ kiểu hứng đồ rơi cũ, canh vòng sáng thu sát lõi để nổ pháo hoa HOÀN HẢO (+6 / +10 Lì Xì), kích Múa Lân FEVER ×2 (+3s) và tránh Pháo Xịt (-4).',
    'Sửa lỗi BXH Tháng: Khi sang tháng mới, hệ thống reset đồng bộ cả thời gian nghe lẫn lượt nghe tháng (monthPlays) về 0 thay vì giữ nguyên tổng lượt nghe cũ.',
  ],
};

async function checkWindowsUpdate(manual = false) {
  if (ui.updateChecking) return;
  lastWinUpdateCheckMs = Date.now();
  ui.updateChecking = true;
  if (manual) { ui.updateMsg = 'Đang kiểm tra bản mới trên GitHub...'; render(); }
  try {
    if (IS_TAURI && ui.myBuildNum == null) {
      ui.myBuildNum = Number(await tauriInvoke()('get_build_number')) || 0;
    }
    const myBuild = ui.myBuildNum ?? 0;
    let bestNum = 0;
    let bestRel = null;
    let latestSharedNotes = '';

    // 1. Ưu tiên GitHub Releases API; nếu bị rate-limit 403 thì tự chuyển sang Atom feed qua Tauri (0 giới hạn)
    try {
      const r = await fetch('https://api.github.com/repos/LilCal1609/Tecymisut-Native/releases?per_page=30', { cache: 'no-store' });
      if (r.ok) {
        const rels = await r.json();
        for (const x of rels || []) {
          if (!latestSharedNotes && /^native-build-\d+$/.test(x.tag_name || '') && x.body) {
            latestSharedNotes = extractLatestNotesText(x.body);
          }
          const m = /^windows-build-(\d+)$/.exec(x.tag_name || '');
          if (!m) continue;
          const num = Number(m[1]);
          const exe = (x.assets || []).find((a) => (a.name || '').endsWith('.exe'));
          if (num > bestNum && exe?.browser_download_url) {
            bestNum = num;
            bestRel = {
              tag: x.tag_name,
              num,
              sizeMb: (exe.size / (1024 * 1024)).toFixed(2),
              url: exe.browser_download_url,
              notes: extractLatestNotesText(x.body),
            };
          }
        }
      }
    } catch { /* fallback below */ }

    if (!bestRel && IS_TAURI && tauriInvoke()) {
      const atomRel = await tauriInvoke()('fetch_latest_windows_release').catch(() => null);
      if (atomRel?.num) {
        bestNum = Number(atomRel.num);
        bestRel = {
          tag: atomRel.tag,
          num: bestNum,
          sizeMb: atomRel.sizeMb || '~4.8',
          url: atomRel.url,
          notes: extractLatestNotesText(atomRel.notes || ''),
        };
      }
    }
    if (bestRel && !bestRel.notes) {
      if (!latestSharedNotes) {
        try {
          const rn = await fetch('https://raw.githubusercontent.com/LilCal1609/Tecymisut-Native/main/RELEASE_NOTES.md', { cache: 'no-store' });
          if (rn.ok) latestSharedNotes = extractLatestNotesText(await rn.text());
        } catch { /* ignore */ }
      }
      if (latestSharedNotes) bestRel.notes = latestSharedNotes;
    }

    if (bestRel && (bestNum > myBuild || myBuild === 999)) {
      ui.desktopUpdate = bestRel;
      ui.updateMsg = `Đã có bản mới ${bestRel.tag} (${bestRel.sizeMb} MB)`;
      const today = new Date().toISOString().slice(0, 10);
      const hiddenKey = localStorage.getItem('tecymisut_win_upd_hide') || '';
      const mutedForThisBuild = hiddenKey === `${today}:${bestRel.tag}`;
      if (manual || (IS_TAURI && !mutedForThisBuild && bestNum > myBuild)) {
        ui.updateModalOpen = true;
      }
    } else if (manual) {
      ui.updateMsg = bestRel
        ? `Bạn đang dùng bản mới nhất (windows-build-${myBuild || bestRel.num}).`
        : 'Chưa tìm thấy bản phát hành mới.';
      showToast(ui.updateMsg);
    }
  } catch (e) {
    if (manual) ui.updateMsg = `Không kiểm tra được cập nhật: ${e?.message || e}`;
  } finally {
    ui.updateChecking = false;
    render();
  }
}

async function runWindowsUpdateInstall() {
  const upd = ui.desktopUpdate;
  if (!upd?.url || ui.updateInstalling) return;
  ui.updateInstalling = true;
  ui.updateMsg = `Đang tải ${upd.tag} (${upd.sizeMb} MB) và mở bộ cài...`;
  render();
  try {
    if (IS_TAURI) {
      await tauriInvoke()('download_and_install_update', { url: upd.url });
      ui.updateMsg = 'Đã mở trình cài đặt — ứng dụng sẽ tự đóng để cập nhật...';
    } else {
      window.open(upd.url, '_blank');
      ui.updateInstalling = false;
      ui.updateModalOpen = false;
    }
  } catch (e) {
    ui.updateInstalling = false;
    ui.updateMsg = `Cài tự động lỗi (${String(e)}). Đang mở trình duyệt để tải thủ công...`;
    if (IS_TAURI) tauriInvoke()?.('open_url', { url: upd.url }).catch(() => {});
  }
  render();
}

// ---- Render UI ----
function renderMiniAndControls() {
  const iconHtml = ico(player.playing ? 'pause' : 'play', 18);
  const bigHtml = ico(player.playing ? 'pause' : 'play', 22);
  for (const [id, html] of [['mini-play', iconHtml], ['desk-play', iconHtml], ['full-play', bigHtml]]) {
    const btn = document.getElementById(id);
    if (btn) {
      btn.innerHTML = html;
      btn.classList.toggle('is-playing', Boolean(player.playing));
    }
  }
  document.body.classList.toggle('mp-playing', Boolean(player.playing));
  for (const id of ['desk-shuf', 'full-shuf']) {
    document.getElementById(id)?.classList.toggle('on', Boolean(player.shuffle));
  }
  for (const [id, sz] of [['desk-rep', 16], ['full-rep', 18]]) {
    const repBtn = document.getElementById(id);
    if (repBtn) {
      repBtn.classList.toggle('on', player.repeat !== 'OFF');
      repBtn.innerHTML = ico(player.repeat === 'ONE' ? 'repeat1' : 'repeat', sz);
    }
  }
  document.querySelectorAll('.vinyl-wrap, .mini-vinyl').forEach((el) => el.classList.toggle('spinning', player.playing));
}

let lastRenderedTab = null;

function render() {
  const isClassicUi = library.profile?.uiStyle === 'CLASSIC';
  syncBodyThemeClasses();
  const root = document.getElementById('app');

  // Lưu vị trí cuộn hiện tại để chọn bài / thích bài KHÔNG bao giờ bị giựt lên đầu trang
  const sameTab = ui.tab === lastRenderedTab;
  document.querySelectorAll('.pager-pane[data-pane]').forEach((pane) => {
    paneScrollMap[pane.dataset.pane] = pane.scrollTop || 0;
  });
  const prevMainScroll = sameTab ? (document.querySelector('.main-scroll')?.scrollTop || 0) : 0;
  const hadRecentStrip = sameTab && Boolean(document.querySelector('.h-scroll'));
  const prevSideScroll = document.querySelector('.sidebar')?.scrollTop || 0;
  const prevQueueScroll = document.querySelector('.queue-list')?.scrollTop || 0;
  const prevHScroll = sameTab ? (document.querySelector('.h-scroll')?.scrollLeft || 0) : 0;
  const prevLyrScroll = document.getElementById('lyrics-stage')?.scrollTop || 0;

  if (!authState.session && !authState.guest) {
    root.innerHTML = `
      <div class="gate">
        <div></div>
        <div>
          <img src="./icon.png" alt="Tecymisut" width="84" height="84" style="margin-bottom:14px;filter:drop-shadow(0 10px 24px rgba(0,0,0,0.5))" />
          <div style="font-size:12px;font-weight:800;letter-spacing:2.4px;color:var(--accent)">TECYMISUT</div>
          <h1 style="font-size:32px;letter-spacing:-0.02em;margin:10px 0">Nghe nhạc siêu mượt,<br/>đồng bộ mọi thiết bị</h1>
          <p style="color:var(--muted);font-size:14px;max-width:380px;margin:0 auto">
            Đăng nhập Google để đồng bộ bài thích, danh sách phát, lịch sử nghe & Recap giữa Android và Windows.
          </p>
        </div>
        <div style="width:100%;max-width:360px">
          ${ui.authError ? `<div style="color:#fca5a5;font-size:13px;margin-bottom:10px">${esc(ui.authError)}</div>` : ''}
          <button class="pill-btn" id="btn-gg" style="width:100%;padding:14px;background:#fff;color:#08090c;font-size:14.5px;font-weight:700">
            ${ui.authBusy ? 'Đang kết nối Google...' : 'Tiếp tục với Google'}
          </button>
          <button class="pill-btn" id="btn-guest" style="width:100%;margin-top:10px;background:transparent;border-color:var(--border);color:var(--muted)">Dùng không cần tài khoản</button>
        </div>
      </div>`;
    document.getElementById('btn-gg').onclick = startGoogleLogin;
    document.getElementById('btn-guest').onclick = () => { authState.guest = true; saveAuth(); render(); loadHomeFeed(); };
    return;
  }

  if (!unlocked) {
    root.innerHTML = `
      <div class="gate">
        <div>
          <div style="font-size:20px;font-weight:800">Mở khoá ${esc(library.profile.name)}</div>
          <div style="color:var(--muted);font-size:13px;margin-top:4px">Nhập mã PIN bảo vệ tài khoản (4–6 số)</div>
          <div class="pin-dots">${Array.from({ length: 6 }, (_, i) => `<div class="pin-dot ${i < pinBuffer.length ? 'on' : ''}"></div>`).join('')}</div>
          <div style="color:#fca5a5;font-size:13px;min-height:18px">${esc(pinError)}</div>
        </div>
        <div class="pin-pad">
          ${['1','2','3','4','5','6','7','8','9','OK','0','⌫'].map((k) => `<button class="pin-key" data-k="${k}">${k}</button>`).join('')}
        </div>
        <button class="pill-btn sm" id="btn-lock-out">Đổi tài khoản / Đăng xuất</button>
      </div>`;
    root.querySelectorAll('.pin-key').forEach((b) => {
      b.onclick = async () => {
        const k = b.dataset.k;
        if (k === '⌫') { pinBuffer = pinBuffer.slice(0, -1); pinError = ''; render(); }
        else if (k === 'OK') {
          if (pinBuffer.length < 4) return;
          const r = await verifyAccountPin(pinBuffer);
          if (r.ok) { unlocked = true; pinBuffer = ''; pinError = ''; render(); }
          else { pinBuffer = ''; pinError = r.msg; render(); }
        } else if (pinBuffer.length < 6) { pinBuffer += k; pinError = ''; render(); }
      };
    });
    document.getElementById('btn-lock-out').onclick = () => signOut(false);
    return;
  }

  const disSet = new Set((library.disliked || []).map((x) => x.id));
  const likedSet = new Set((library.liked || []).map((x) => x.id));
  const homePool = ui.homeSections.flatMap((s) => s.tracks).filter((t) => !disSet.has(t.id));
  const fullHistory = buildFullHistory(library);
  const autoTopMix = buildAutoTopMix(library);

  const buildHomePaneHtml = () => {
    const hero = player.track || homePool[0] || fullHistory[0];
    const top50Cover = autoTopMix[0]?.track?.thumbUrl || '';
    const radioMixes = buildRadioMixes([...autoTopMix.map((e) => e.track), ...fullHistory, ...(library.liked || []), ...homePool], autoTopMix, 7);
    ui.lastRadioMixes = radioMixes;
    const homeHeaderHtml = isClassicUi ? `
      <div class="hero" id="hero-card">
        ${hero?.thumbUrl ? `<img class="bg" src="${esc(hero.thumbUrl)}" alt="" />` : ''}
        <div class="shade"></div>
        <div class="row between">
          <div>
            <div style="font-size:23px;font-weight:800;letter-spacing:-0.02em">${greetingText()}</div>
            <div class="track-sub">Xin chào, ${esc(library.profile.name)} · ${IS_TAURI ? 'Tecymisut Windows' : 'Tecymisut Web'}</div>
          </div>
          <div class="row">
            <button class="icon-btn" id="btn-refresh-home" aria-label="Làm mới đề xuất" title="Làm mới đề xuất">${ico('refresh', 18)}</button>
            <div id="open-prof" style="cursor:pointer" title="Hồ sơ">
              ${renderFramedAvatar({ avatarUrl: library.profile.avatarPath, name: library.profile.name, frameId: library.profile.avatarFrame, size: 42 })}
            </div>
          </div>
        </div>
        ${hero ? `
          <div class="hero-body">
            ${hero.thumbUrl ? `<div class="hero-thumb"><img src="${esc(hero.thumbUrl)}" alt="${esc(hero.title)}" /></div>` : ''}
            <div class="grow">
              <div style="font-size:11.5px;font-weight:800;color:var(--accent);text-transform:uppercase;letter-spacing:0.08em">${player.track ? 'Đang phát' : 'Đề xuất cho bạn'}</div>
              <div style="font-size:21px;font-weight:800;letter-spacing:-0.02em;margin:4px 0" class="trunc">${esc(hero.title)}</div>
              <div class="track-sub trunc" style="margin-bottom:12px">${esc(hero.artist)}</div>
              <div class="row wrap">
                <button class="pill-btn primary" id="hero-play">${ico(player.track && player.playing ? 'pause' : 'play', 15)}<span>${player.track && player.playing ? 'Tạm dừng' : 'Phát ngay'}</span></button>
                ${player.track ? `<button class="pill-btn" id="hero-split">${ico('disc', 16)}<span>Đĩa & Lyrics</span></button>` : ''}
              </div>
            </div>
          </div>` : ''}
      </div>` : `
      <div class="home-topbar">
        <div class="grow" style="min-width:0">
          <div style="font-size:21px;font-weight:700;letter-spacing:-0.02em">${greetingText()}</div>
          <div class="track-sub trunc">${esc(library.profile.name)}</div>
        </div>
        <div class="row">
          <button class="icon-btn" id="btn-refresh-home" aria-label="Làm mới đề xuất" title="Làm mới đề xuất">${ico('refresh', 17)}</button>
          <div id="open-prof" style="cursor:pointer" title="Hồ sơ">
            ${renderFramedAvatar({ avatarUrl: library.profile.avatarPath, name: library.profile.name, frameId: library.profile.avatarFrame, size: 38 })}
          </div>
        </div>
      </div>
      ${hero ? `
        <div class="hero-strip" id="hero-card">
          <div class="row grow" style="gap:12px;min-width:0">
            <div class="hero-strip-art">${hero.thumbUrl ? `<img src="${esc(hero.thumbUrl)}" alt="${esc(hero.title)}" />` : ico('music', 22)}</div>
            <div class="grow" style="min-width:0">
              <div style="font-size:11px;font-weight:500;color:var(--muted)">${player.track ? 'Đang phát' : 'Đề xuất cho bạn'}</div>
              <div style="font-size:14.5px;font-weight:600;margin:1px 0" class="trunc">${esc(hero.title)}</div>
              <div class="track-sub trunc">${esc(hero.artist)}</div>
            </div>
          </div>
          <div class="row">
            ${player.track ? `<button class="pill-btn sm" id="hero-split">${ico('disc', 14)}<span>Lyrics</span></button>` : ''}
            <button class="play-circle ${player.track && player.playing ? 'is-playing' : ''}" id="hero-play" aria-label="${player.track && player.playing ? 'Tạm dừng' : 'Phát ngay'}">${ico(player.track && player.playing ? 'pause' : 'play', 16)}</button>
          </div>
        </div>` : ''}`;
    const ecoHome = library.profile?.economy || {};
    const homeTetCardHtml = `
      <div class="q-card" id="home-open-xmas" role="button" tabindex="0" title="Tết Đinh Mùi 2027 · Kích Pháo Hoa · Quay Tết">
        <div class="q-art tet-event-art">
          <span class="home-snow-flakes" aria-hidden="true">${Array.from({ length: 10 }, (_, i) => {
            const left = ((i * 23 + 7) % 86) + 7;
            const dur = (4.6 + (i % 4) * 1.0).toFixed(1);
            const delay = ((i * 0.65) % 4.5).toFixed(2);
            const sz = i % 3 === 0 ? 4.8 : 3.4;
            return `<i class="${i % 3 === 0 ? 'peach' : 'gold'}" style="left:${left}%;width:${sz}px;height:${(sz * 0.62).toFixed(1)}px;animation-duration:${dur}s;animation-delay:-${delay}s"></i>`;
          }).join('')}</span>
          <span class="limit-pill mini tet-art-limit">LIMIT</span>
          <span class="tet-art-emblem">
            <svg viewBox="0 0 24 24" width="26" height="26" fill="currentColor" aria-hidden="true">
              <circle cx="12" cy="5.5" r="3.4"/><circle cx="18.2" cy="10" r="3.4"/><circle cx="15.8" cy="17.2" r="3.4"/><circle cx="8.2" cy="17.2" r="3.4"/><circle cx="5.8" cy="10" r="3.4"/><circle cx="12" cy="12" r="2.2" fill="#C8281E"/>
            </svg>
          </span>
        </div>
        <div class="trunc" style="font-weight:600;font-size:13px">Tết 2027</div>
        <div class="track-sub" style="color:#E5B85B">${Number(ecoHome.snowballs || 0)} Lì Xì</div>
      </div>`;
    return `
      ${homeHeaderHtml}

      <div class="sec-title">
        <span>Phát gần đây</span>
        ${fullHistory.length ? `<button class="pill-btn sm" id="home-open-history">Lịch sử (${fullHistory.length})</button>` : ''}
      </div>
      <div class="h-scroll">
        ${homeTetCardHtml}
        ${library.liked.length ? `
          <div class="q-card" id="play-liked-card">
            <div class="q-art liked">${ico('heartFill', 32)}<div class="art-play">${ico('play', 22)}</div></div>
            <div class="trunc" style="font-weight:600;font-size:13px">Đã thích</div>
            <div class="track-sub">${library.liked.length} bài</div>
          </div>` : ''}
        ${autoTopMix.length ? `
          <div class="q-card" id="home-top50-card">
            <div class="q-art">${top50Cover ? `<img src="${esc(top50Cover)}" alt="Top 50"/>` : ico('disc', 28)}<div class="art-play">${ico('play', 22)}</div></div>
            <div class="trunc" style="font-weight:600;font-size:13px">Top 50 của bạn</div>
            <div class="track-sub">Tự động · ${autoTopMix.length} bài</div>
          </div>` : ''}
        ${fullHistory.slice(0, 18).map((t, i) => `
          <div class="q-card" data-rec="${i}">
            <div class="q-art">${t.thumbUrl ? `<img src="${esc(t.thumbUrl)}" alt="${esc(t.title)}"/>` : ico('music', 24)}<div class="art-play">${ico('play', 22)}</div></div>
            <div class="trunc" style="font-weight:600;font-size:13px;color:${t.id === player.track?.id ? 'var(--accent)' : 'var(--text)'}">${esc(t.title)}</div>
            <div class="track-sub trunc">${esc(t.artist)}</div>
          </div>`).join('')}
      </div>

      ${radioMixes.length ? `
        <div class="sec-title"><span style="font-size:19px;font-weight:800;letter-spacing:-0.02em">Radio phổ biến</span></div>
        <div class="h-scroll sp-radio-row">
          ${radioMixes.map((m, i) => `
            <div class="sp-radio-card" data-radio="${i}">
              ${renderSpotifyPosterHtml(m)}
              <div class="sp-sub">${esc(m.subtitle)}</div>
            </div>`).join('')}
        </div>` : ''}

      ${ui.homeLoading && !ui.homeSections.length ? `<div class="track-sub" style="padding:24px 0">Đang tải đề xuất...</div>` : ''}
      ${(() => {
        const rendered = ui.homeSections.map((sec, sIdx) => {
          const list = sec.tracks.filter((t) => !disSet.has(t.id));
          if (!list.length) return '';
          return `
            <div class="sec-title">
              <span>${esc(sec.title)}</span>
              <button class="pill-btn sm" data-playsec="${sIdx}">${ico('play', 12)}<span>Phát tất cả</span></button>
            </div>
            <div class="track-grid">
              ${list.map((t, i) => trackRowHtml(t, likedSet.has(t.id), `sec:${sIdx}`, i)).join('')}
            </div>`;
        }).filter(Boolean).join('');
        if (rendered || ui.homeLoading) return rendered;
        return `
          <div class="card" style="margin-top:16px">
            <div style="font-weight:700;margin-bottom:4px">Đề xuất theo gu nhạc đang trống</div>
            <div class="track-sub" style="margin-bottom:12px">Bấm tải bài mới để làm mới danh sách hoặc chọn lại thể loại bạn thích.</div>
            <div class="row wrap">
              <button class="pill-btn primary sm" id="home-refill-recs">${ico('refresh', 14)}<span>Tải bài mới</span></button>
              <button class="pill-btn sm" id="home-edit-genres">Đổi thể loại</button>
            </div>
          </div>`;
      })()}
    `;
  };

  const buildSearchPaneHtml = () => `
      <h2 class="page-title" style="margin-bottom:14px">Tìm kiếm</h2>
      <div class="search-wrap">
        <form id="search-form" class="search-field">
          <span style="color:var(--muted)">${ico('search', 18)}</span>
          <input class="search-input" id="search-box" autocomplete="off" value="${esc(ui.searchQuery)}" placeholder="Tìm bài hát, nghệ sĩ..." />
          ${ui.searchQuery ? `<button type="button" class="icon-btn" id="search-clear" aria-label="Xoá từ khoá">${ico('close', 16)}</button>` : ''}
        </form>
        <div id="suggest-container">${renderSuggestionsHtml()}</div>
      </div>

      <div class="row wrap" style="margin-top:10px;gap:6px">
        ${[
          ['ALL', 'Tất cả (YT + YT Music)'],
          ['YT_MUSIC', 'YT Music'],
          ['YOUTUBE', 'YouTube'],
        ].map(([id, lbl]) => `<button class="pill-btn sm ${activeSearchScope() === id ? 'primary' : ''}" data-search-scope="${id}">${lbl}</button>`).join('')}
      </div>

      ${!ui.searchResults.length && (library.searchHistory || []).length ? `
        <div class="row wrap" style="margin-top:12px">
          <span class="track-sub">Gần đây:</span>
          ${library.searchHistory.slice(0, 8).map((q) => `<button class="pill-btn sm" data-shist="${esc(q)}">${esc(q)}</button>`).join('')}
        </div>` : ''}

      ${ui.searchLoading ? `<div class="track-sub" style="padding:18px 0">Đang tìm kiếm...</div>` : ''}
      ${ui.searchResults.length ? `
        <div class="sec-title"><span>Kết quả (${ui.searchResults.length})</span></div>
        <div class="track-grid">
          ${ui.searchResults.filter((t) => !disSet.has(t.id)).map((t, i) => trackRowHtml(t, likedSet.has(t.id), 'search', i)).join('')}
        </div>
      ` : `
        <div class="sec-title"><span>Tâm trạng</span></div>
        <div class="mood-grid">
          ${MOODS.map((m, i) => `<div class="mood-tile" data-mood="${i}" style="--mc:${m.color}"><span class="mood-bar"></span><span class="trunc">${esc(m.title)}</span></div>`).join('')}
        </div>
        <div class="sec-title"><span>Dòng nhạc</span></div>
        <div class="mood-grid">
          ${Object.keys(GENRE_QUERIES).map((g) => `<div class="mood-tile" data-genre="${esc(g)}" style="--mc:rgba(255,255,255,0.28)"><span class="mood-bar"></span><span class="trunc">${esc(g)}</span></div>`).join('')}
        </div>
      `}
    `;

  const buildShowcaseSectionHtml = () => {
    const langLib = library.profile?.language || 'VI';
    const showcasePool = (() => {
      const byId = new Map();
      for (const t of [...fullHistory, ...(library.liked || []), ...homePool]) {
        if (t?.id && !disSet.has(t.id) && !byId.has(t.id)) byId.set(t.id, t);
      }
      const list = [...byId.values()]
        .map((t) => {
          const sec = listenSecOf(t.id);
          return { track: t, listenSec: sec, tier: getTrackMasteryTier(sec) };
        })
        .filter((x) => x.tier != null);
      list.sort((a, b) => b.listenSec - a.listenSec);
      return list;
    })();
    const showcaseRankedCount = showcasePool.length;
    ui.lastShowcaseTracks = (ui.showcaseTier === 'ALL'
      ? showcasePool
      : showcasePool.filter((x) => x.tier?.id === ui.showcaseTier)
    ).slice(0, 60);
    const counts = Object.fromEntries(TRACK_MASTERY_TIERS.map((t) => [t.id, 0]));
    for (const item of showcasePool) if (item.tier) counts[item.tier.id] += 1;
    const shown = ui.lastShowcaseTracks;
    return {
      rankedCount: showcaseRankedCount,
      html: `
        <div class="row between wrap" style="margin-bottom:8px;gap:8px">
          <div>
            <div style="font-weight:700;font-size:15px">Phòng trưng bày đĩa nhạc</div>
            <div class="track-sub">10p Sắt · 30p Đồng · 1h Bạc · 5h Vàng · 10h Bạch Kim · 25h Kim Cương</div>
          </div>
          <span class="track-sub">${showcaseRankedCount} đĩa đã có rank</span>
        </div>
        <div class="showcase-summary">
          <button class="showcase-tier-pill ${ui.showcaseTier === 'ALL' ? 'active' : ''}" data-sctier="ALL">
            <span>Tất cả</span><span class="cnt">${showcasePool.length}</span>
          </button>
          ${[...TRACK_MASTERY_TIERS].reverse().map((tier) => `
            <button class="showcase-tier-pill ${ui.showcaseTier === tier.id ? 'active' : ''}" data-sctier="${tier.id}" style="--tier-col:${tier.color}">
              ${renderValorantRankSvg(tier.id, 16)}
              <span>${tier.labelVi}</span>
              <span class="cnt">${counts[tier.id] || 0}</span>
            </button>`).join('')}
        </div>
        ${shown.length ? `
          <div class="vinyl-showcase-grid">
            ${shown.map((entry, idx) => {
              const t = entry.track;
              const tier = entry.tier;
              const col = tier ? tier.color : 'rgba(255,255,255,0.22)';
              const glow = tier ? tier.glow : 'transparent';
              const frac = Math.min(1, entry.listenSec / (10 * 60));
              const isPlayingHere = t.id === player.track?.id && player.playing;
              return `
                <div class="vinyl-shelf-card ${isPlayingHere ? 'playing' : ''}" data-showcase="${idx}" style="--tier-col:${col};--tier-glow:${glow}">
                  <div class="vinyl-disc-stage">
                    <div class="vinyl-disc-plate">
                      <div class="vinyl-disc-label">${t.thumbUrl ? `<img src="${esc(t.thumbUrl)}" alt="${esc(t.title)}"/>` : ico('music', 20)}</div>
                      <div class="vinyl-disc-hole"></div>
                    </div>
                  </div>
                  <div class="vinyl-shelf-ledge"></div>
                  <div class="vinyl-rank-pedestal">
                    <div class="vinyl-rank-emblem">${renderValorantRankSvg(tier ? tier.id : null, 44, frac)}</div>
                    <div class="vinyl-rank-name">${tier ? (langLib === 'EN' ? tier.labelEn : tier.labelVi) : 'Chưa lên hạng'}</div>
                    <div class="vinyl-rank-time">${entry.listenSec > 0 ? formatTrackMasteryDuration(entry.listenSec, langLib) : '0p / 10p'}</div>
                  </div>
                  <div class="vinyl-song-title trunc">${esc(t.title)}</div>
                  <div class="vinyl-song-artist trunc">${esc(t.artist)}</div>
                </div>`;
            }).join('')}
          </div>` : '<div class="track-sub" style="padding:24px 0">Chưa có đĩa nào đạt rank này — nghe thêm 10 phút 1 bài để lên hạng Sắt nhé.</div>'}`,
    };
  };

  const buildRankPaneHtml = () => {
    const sc = buildShowcaseSectionHtml();
    return `
      <div class="row between" style="margin-bottom:10px">
        <h2 class="page-title" style="margin:0">Rank đĩa nhạc</h2>
        <span class="badge">${sc.rankedCount} đĩa</span>
      </div>
      ${sc.html}`;
  };

  const buildLibraryPaneHtml = () => {
    const localList = [...localFilesMap.keys()].map((id) => library.recent.find((x) => x.id === id) || { id, title: id.replace('local:', ''), artist: 'Trên máy', source: 'LOCAL' });
    const artists = collectArtists();
    const scSection = buildShowcaseSectionHtml();
    const showcaseRankedCount = scSection.rankedCount;

    let bodyHtml = '';
    if (ui.libFilter === 'showcase') {
      bodyHtml = scSection.html;
    } else if (ui.libFilter === 'artists') {
      if (ui.selectedArtist) {
        const list = artists.find(([n]) => n === ui.selectedArtist)?.[1] || [];
        bodyHtml = `
          <div class="row between" style="margin-bottom:12px">
            <button class="pill-btn sm" id="art-back">← Tất cả nghệ sĩ</button>
            <div style="font-weight:700">${esc(ui.selectedArtist)} (${list.length})</div>
          </div>
          <div class="track-grid">${list.map((t, i) => trackRowHtml(t, likedSet.has(t.id), 'artist', i)).join('')}</div>`;
      } else {
        bodyHtml = artists.length
          ? `<div class="sp-radio-grid">${artists.map(([name, tracks], idx) => {
              const thumbs = [...new Set(tracks.map((t) => t.thumbUrl).filter(Boolean))];
              const pastel = SPOTIFY_PASTELS[idx % SPOTIFY_PASTELS.length];
              return `
                <div class="sp-radio-card grid" data-artist="${esc(name)}">
                  ${renderSpotifyPosterHtml({ title: name, badge: 'RADIO', pastel, centerThumb: thumbs[0] || '', leftThumb: thumbs[1] || thumbs[0] || '', rightThumb: thumbs[2] || thumbs[0] || '' })}
                  <div class="sp-sub">${tracks.length} bài hát</div>
                </div>`;
            }).join('')}</div>`
          : `<div class="track-sub" style="padding:18px 0">Nghe hoặc thích bài hát để gom theo nghệ sĩ.</div>`;
      }
    } else if (ui.libFilter === 'playlists') {
      const sel = library.playlists.find((p) => p.id === ui.selectedPlaylistId);
      if (sel) {
        bodyHtml = `
          <div class="row between" style="margin-bottom:12px">
            <button class="pill-btn sm" id="pl-back">← Danh sách phát</button>
            <div class="row">
              <strong>${esc(sel.name)} (${sel.tracks.length})</strong>
              ${sel.tracks.length ? `<button class="pill-btn primary sm" id="pl-play-all">${ico('play', 13)}<span>Phát</span></button>` : ''}
              <button class="pill-btn danger sm" id="pl-del">Xoá</button>
            </div>
          </div>
          <div class="track-grid">${sel.tracks.length ? sel.tracks.map((t, i) => `
            <div class="row" style="gap:4px;align-items:center">
              <div class="grow" style="min-width:0">${trackRowHtml(t, likedSet.has(t.id), 'playlist', i)}</div>
              <div class="row" style="gap:2px;flex-shrink:0">
                <button class="icon-btn" data-plmove="${esc(sel.id)}:${i}:${i - 1}" ${i === 0 ? 'disabled' : ''} title="Đưa lên" style="font-size:12px;width:26px;height:26px">↑</button>
                <button class="icon-btn" data-plmove="${esc(sel.id)}:${i}:${i + 1}" ${i === sel.tracks.length - 1 ? 'disabled' : ''} title="Đưa xuống" style="font-size:12px;width:26px;height:26px">↓</button>
              </div>
            </div>`).join('') : '<div class="track-sub">Danh sách trống — bấm nút + trên bài hát để thêm.</div>'}</div>`;
      } else {
        bodyHtml = `
          <div class="row between" style="margin-bottom:12px">
            <span class="track-sub">${library.playlists.length} danh sách phát</span>
            <button class="pill-btn primary sm" id="pl-new">${ico('plus', 15)}<span>Tạo danh sách mới</span></button>
          </div>
          ${library.playlists.length ? `<div class="sp-radio-grid">${library.playlists.map((p, idx) => {
            const thumbs = [...new Set((p.tracks || []).map((t) => t.thumbUrl).filter(Boolean))];
            const pastel = SPOTIFY_PASTELS[idx % SPOTIFY_PASTELS.length];
            const artNames = [...new Set((p.tracks || []).map((t) => primaryArtistOf(t.artist)))].slice(0, 4).join(', ');
            return `
              <div class="sp-radio-card grid" data-pl="${esc(p.id)}">
                ${renderSpotifyPosterHtml({ title: p.name, badge: 'MIX', pastel, centerThumb: thumbs[0] || '', leftThumb: thumbs[1] || thumbs[0] || '', rightThumb: thumbs[2] || thumbs[0] || '' })}
                <div class="sp-sub">${artNames ? `${esc(artNames)} · ` : ''}${p.tracks.length} bài hát</div>
              </div>`;
          }).join('')}</div>` : '<div class="track-sub" style="padding:12px 0">Chưa có danh sách phát nào.</div>'}`;
      }
    } else if (ui.libFilter === 'auto50') {
      bodyHtml = autoTopMix.length ? `
        <div class="row between wrap" style="margin-bottom:12px;gap:8px">
          <div>
            <div style="font-weight:600">Top 50 Nghe Nhiều (${autoTopMix.length})</div>
            <div class="track-sub">Tự động xếp hạng theo lượt nghe & thời lượng</div>
          </div>
          <div class="row">
            <button class="pill-btn primary sm" id="lib-top50-play">${ico('play', 13)}<span>Phát tất cả</span></button>
            <button class="pill-btn sm" id="lib-top50-shuf">${ico('shuffle', 13)}<span>Trộn bài</span></button>
          </div>
        </div>
        <div class="track-grid">
          ${autoTopMix.map((e, i) => {
            const rankCol = e.rank <= 3 ? 'var(--text)' : 'var(--muted)';
            const mins = Math.floor((e.totalListenSec || 0) / 60);
            const statTxt = e.playCount > 0 ? `${e.playCount} lượt${mins > 0 ? ` · ${mins}p` : ''}` : 'Gần đây';
            const t = e.track;
            return `
              <div class="track-row ${t.id === player.track?.id ? 'playing-row' : ''}" data-src="auto50" data-idx="${i}">
                <div style="width:24px;font-weight:700;font-size:12px;color:${rankCol};font-variant-numeric:tabular-nums">${e.rank}</div>
                <div class="track-art">${t.thumbUrl ? `<img src="${esc(t.thumbUrl)}" alt=""/>` : ico('music', 18)}<div class="art-play">${ico('play', 16)}</div></div>
                <div class="grow">
                  <div class="track-title trunc ${t.id === player.track?.id ? 'active' : ''}">${esc(t.title)}</div>
                  <div class="track-sub-row">
                    ${renderTrackMasterySlotHtml(listenSecOf(t.id), library.profile?.language || 'VI')}
                    <div class="track-sub trunc">${esc(t.artist)} · ${statTxt}</div>
                  </div>
                </div>
                <button class="icon-btn ${likedSet.has(t.id) ? 'on' : ''}" data-like="auto50:${i}" title="Yêu thích">${ico(likedSet.has(t.id) ? 'heartFill' : 'heart', 16)}</button>
                <button class="icon-btn" data-addpl="auto50:${i}" title="Thêm vào danh sách">${ico('plus', 16)}</button>
              </div>`;
          }).join('')}
        </div>` : '<div class="track-sub" style="padding:20px 0">Nghe vài bài hát để hệ thống tự xếp Top 50 của bạn.</div>';
    } else if (ui.libFilter === 'recent') {
      bodyHtml = fullHistory.length ? `
        <div class="row between wrap" style="margin-bottom:12px;gap:8px">
          <div style="font-weight:600">Lịch sử nghe (${fullHistory.length})</div>
          <div class="row">
            <button class="pill-btn primary sm" id="lib-hist-play">${ico('play', 13)}<span>Phát tất cả</span></button>
            <button class="pill-btn sm" id="lib-hist-shuf">${ico('shuffle', 13)}<span>Trộn bài</span></button>
          </div>
        </div>
        <div class="track-grid">${fullHistory.map((t, i) => trackRowHtml(t, likedSet.has(t.id), 'lib', i)).join('')}</div>`
        : '<div class="track-sub" style="padding:20px 0">Chưa có lịch sử nghe nhạc nào.</div>';
    } else {
      const list = ui.libFilter === 'liked' ? library.liked : localList;
      bodyHtml = list.length
        ? `<div class="track-grid">${list.map((t, i) => trackRowHtml(t, likedSet.has(t.id), 'lib', i)).join('')}</div>`
        : `<div class="track-sub" style="padding:20px 0">Chưa có bài hát nào trong mục này.</div>`;
    }

    const now = new Date();
    const hm = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
    const ss = `:${String(now.getSeconds()).padStart(2, '0')}`;
    return `
      <div class="row between" style="margin-bottom:14px">
        <h2 class="page-title">Thư viện</h2>
        <div class="row">
          <label class="pill-btn sm">${ico('plus', 14)}<span>Mở nhạc máy</span><input type="file" id="pick-local" accept="audio/*" multiple hidden /></label>
          ${isClassicUi ? `<div class="clock-pill"><div id="lib-clock-hm" style="font-size:17px;font-weight:800;line-height:1.1">${hm}</div><div id="lib-clock-s" style="font-size:11px;color:var(--accent);font-weight:700">${ss}</div></div>` : ''}
        </div>
      </div>
      ${isClassicUi ? `
        <div class="bento-grid">
          <div class="card bento ${ui.libFilter === 'showcase' ? 'active' : ''}" data-lf="showcase"><div class="track-sub">Phòng đĩa</div><div class="num">${showcaseRankedCount}</div></div>
          <div class="card bento ${ui.libFilter === 'liked' ? 'active' : ''}" data-lf="liked"><div class="track-sub">Yêu thích</div><div class="num">${library.liked.length}</div></div>
          <div class="card bento ${ui.libFilter === 'recent' ? 'active' : ''}" data-lf="recent"><div class="track-sub">Lịch sử nghe</div><div class="num">${fullHistory.length}</div></div>
          <div class="card bento ${ui.libFilter === 'auto50' ? 'active' : ''}" data-lf="auto50"><div class="track-sub">Top 50 tự động</div><div class="num">${autoTopMix.length}</div></div>
          <div class="card bento ${ui.libFilter === 'playlists' ? 'active' : ''}" data-lf="playlists"><div class="track-sub">Danh sách phát</div><div class="num">${library.playlists.length}</div></div>
          <div class="card bento ${ui.libFilter === 'artists' ? 'active' : ''}" data-lf="artists"><div class="track-sub">Nghệ sĩ</div><div class="num">${artists.length}</div></div>
          <div class="card bento ${ui.libFilter === 'local' ? 'active' : ''}" data-lf="local"><div class="track-sub">Nhạc trên máy</div><div class="num">${localList.length}</div></div>
        </div>` : `
        <div class="lib-tabs">
          <button class="lib-tab ${ui.libFilter === 'showcase' ? 'active' : ''}" data-lf="showcase"><span>Phòng đĩa</span><span class="cnt">${showcaseRankedCount}</span></button>
          <button class="lib-tab ${ui.libFilter === 'liked' ? 'active' : ''}" data-lf="liked"><span>Yêu thích</span><span class="cnt">${library.liked.length}</span></button>
          <button class="lib-tab ${ui.libFilter === 'recent' ? 'active' : ''}" data-lf="recent"><span>Lịch sử</span><span class="cnt">${fullHistory.length}</span></button>
          <button class="lib-tab ${ui.libFilter === 'auto50' ? 'active' : ''}" data-lf="auto50"><span>Top 50</span><span class="cnt">${autoTopMix.length}</span></button>
          <button class="lib-tab ${ui.libFilter === 'playlists' ? 'active' : ''}" data-lf="playlists"><span>Danh sách phát</span><span class="cnt">${library.playlists.length}</span></button>
          <button class="lib-tab ${ui.libFilter === 'artists' ? 'active' : ''}" data-lf="artists"><span>Nghệ sĩ</span><span class="cnt">${artists.length}</span></button>
          <button class="lib-tab ${ui.libFilter === 'local' ? 'active' : ''}" data-lf="local"><span>Trên máy</span><span class="cnt">${localList.length}</span></button>
        </div>`}
      ${bodyHtml}
    `;
  };

  const totalSec = (library.listenEvents || []).reduce((a, b) => a + (b.listenedSec || 0), 0);
  const totalDone = (library.listenEvents || []).filter((e) => e.completed).length;
  ui.pinOn = hasPin(accountKey);
  if (ui.recapOpen && !ui.recapPeriodInit) {
    const def = resolveDefaultRecapSelection(library.listenEvents || []);
    ui.recapPeriod = def.period;
    ui.recapYear = def.year;
    ui.recapPeriodInit = true;
  }
  ui.recapData = (ui.recapOpen || ui.recapStoryOpen) ? buildRecap(ui.recapPeriod, ui.recapYear) : null;
  if (ui.recapData) ensureRecapArtistStanding(ui.recapData);
  ui.genreKeys = Object.keys(GENRE_QUERIES);

  const isCorePager = CORE_PAGER_TABS.includes(ui.tab);
  const coreIdx = isCorePager ? CORE_PAGER_TABS.indexOf(ui.tab) : 0;

  let mainHtml = '';
  if (!isCorePager) {
    if (ui.tab === 'audiolab') {
      const p = library.profile;
      const bands = Array.isArray(p.eqBands) && p.eqBands.length === 5 ? p.eqBands : [0, 0, 0, 0, 0];
      mainHtml = `
      <div class="row between" style="margin-bottom:16px">
        <div>
          <h2 class="page-title">Audio Lab · EQ & Bass</h2>
          <div class="track-sub">Chỉnh tần số 5 băng tần, tăng Bass & tốc độ phát</div>
        </div>
        <button class="pill-btn ${p.eqEnabled ? 'primary' : ''}" id="eq-toggle">${ico('sliders', 15)}<span>${p.eqEnabled ? 'Đang bật EQ' : 'Đang tắt EQ'}</span></button>
      </div>
      <div class="card" style="margin-bottom:14px">
        <div style="font-weight:700;margin-bottom:10px">Preset nhanh</div>
        <div class="row wrap">
          ${Object.entries(EQ_PRESETS).map(([k, v]) => `<button class="pill-btn ${p.eqPreset === k ? 'primary' : ''}" data-eqpre="${k}">${v.name}</button>`).join('')}
        </div>
      </div>
      <div class="settings-grid" style="margin-bottom:14px">
        <div class="card">
          <div class="row between"><span style="font-weight:700">Tăng trầm (Bass Boost)</span><span style="color:var(--accent);font-weight:800" id="lbl-bass">${p.bassBoost || 0}%</span></div>
          <input type="range" class="seek" id="eq-bass" min="0" max="100" value="${p.bassBoost || 0}" style="--pct:${p.bassBoost || 0}%;margin-top:12px" />
        </div>
        <div class="card">
          <div class="row between"><span style="font-weight:700">Tốc độ phát nhạc</span><span style="color:var(--accent);font-weight:800">${p.playbackSpeed || 1}x</span></div>
          <div class="row wrap" style="margin-top:12px">
            ${[0.75, 1.0, 1.15, 1.25, 1.5].map((s) => `<button class="pill-btn sm ${Number(p.playbackSpeed || 1) === s ? 'primary' : ''}" data-spd="${s}">${s}x</button>`).join('')}
          </div>
        </div>
      </div>
      <div class="card">
        <div style="font-weight:700;margin-bottom:4px">Bộ cân bằng tần số 5 băng tần (dB)</div>
        <div class="track-sub">Tác dụng trực tiếp qua Web Audio API cho nhạc trên máy (tốc độ phát áp dụng cho cả YouTube & nhạc máy).</div>
        <div class="eq-grid">
          ${EQ_LABELS.map((lb, idx) => {
            const pct = ((Number(bands[idx]) + 12) / 24) * 100;
            return `
              <div class="eq-band">
                <div class="row between" style="margin-bottom:10px">
                  <span style="font-size:13px;font-weight:600">${lb}</span>
                  <span style="font-size:12px;color:var(--accent);font-weight:800" id="lbl-b${idx}">${bands[idx] > 0 ? '+' : ''}${bands[idx]} dB</span>
                </div>
                <input type="range" class="seek" data-eqband="${idx}" min="-12" max="12" step="1" value="${bands[idx]}" style="--pct:${pct}%" />
              </div>`;
          }).join('')}
        </div>
      </div>
    `;
    } else if (ui.tab === 'shop') mainHtml = renderShopTab({ library, ui });
    else if (ui.tab === 'customize') mainHtml = renderCustomizeTab({ library, ui, totalSec });
    else if (ui.tab === 'quests') mainHtml = renderQuestsTab({ library });
    else if (ui.tab === 'xmas') mainHtml = renderChristmasEventTab({ library, ui });
    else if (ui.tab === 'namegacha') mainHtml = renderNameGachaTab({ library, ui });
    else if (ui.tab === 'friends') mainHtml = renderFriendsTab({ library, authState, ui, player });
    else if (ui.tab === 'leaderboard') mainHtml = renderLeaderboardTab({ library, authState, ui });
    else if (ui.tab === 'community') mainHtml = renderCommunityTab({ library, authState, ui, player });
  }

  const viewAnim = !sameTab && lastRenderedTab
    ? (TAB_ORDER.indexOf(ui.tab) >= TAB_ORDER.indexOf(lastRenderedTab) ? 'anim-next' : 'anim-prev')
    : '';

  const mainViewportHtml = isCorePager ? `
      <main class="main-scroll pager-mode">
        <div class="pager-viewport" id="core-pager-viewport">
          <div class="pager-track" id="core-pager-track" style="transform:translate3d(-${coreIdx * 100}%,0,0)">
            <section class="pager-pane" data-pane="home">${buildHomePaneHtml()}</section>
            <section class="pager-pane" data-pane="search">${buildSearchPaneHtml()}</section>
            <section class="pager-pane" data-pane="rank">${buildRankPaneHtml()}</section>
            <section class="pager-pane" data-pane="library">${buildLibraryPaneHtml()}</section>
            <section class="pager-pane" data-pane="profile">${renderProfileTab({ library, authState, player, ui, ico, totalSec, totalDone })}</section>
          </div>
        </div>
      </main>` : `
      <main class="main-scroll"><div class="view-inner ${viewAnim}">${mainHtml}</div></main>`;

  const lang = library.profile.language || 'VI';
  const navCore = [
    ['home', 'home', trOf(lang, 'Trang chủ', 'Home')],
    ['search', 'search', trOf(lang, 'Tìm kiếm', 'Search')],
    ['rank', 'trophy', 'Rank'],
    ['library', 'library', trOf(lang, 'Thư viện', 'Library')],
  ];
  const navSocial = [
    ['community', 'cloud', trOf(lang, 'Cộng đồng', 'Community')],
    ['friends', 'users', trOf(lang, 'Bạn bè', 'Friends')],
    ['leaderboard', 'trophy', trOf(lang, 'Xếp hạng', 'Leaderboard')],
  ];
  const navTools = [
    ['xmas', 'snowflake', trOf(lang, 'Sự kiện Noel', 'Xmas Event')],
    ['shop', 'store', trOf(lang, 'Cửa hàng', 'Shop')],
    ['audiolab', 'sliders', 'Audio Lab'],
    ['profile', 'user', trOf(lang, 'Hồ sơ', 'Profile')],
  ];
  const renderNavGroup = (items) => items.map(([k, ic, lb]) => `
    <button class="side-btn ${ui.tab === k || (k === 'profile' && ['customize', 'quests'].includes(ui.tab)) ? 'active' : ''}" data-tab="${k}">
      ${ico(ic, 17)}<span>${lb}</span>
    </button>`).join('');

  root.innerHTML = `
    <div class="app-body">
      <aside class="sidebar">
        <div class="brand-row">
          <div class="brand-logo"><img src="./icon.png" alt="Tecymisut" /></div>
          <div style="font-weight:700;font-size:14.5px;letter-spacing:0.01em">Tecymisut</div>
        </div>
        ${renderNavGroup(navCore)}
        <div class="side-section-label">${trOf(lang, 'Khám phá', 'Explore')}</div>
        ${renderNavGroup(navSocial)}
        <div class="side-section-label">${trOf(lang, 'Cá nhân', 'Personal')}</div>
        ${renderNavGroup(navTools)}
        ${library.playlists.length ? `
          <div class="side-section-label">${trOf(lang, 'Danh sách phát', 'Playlists')}</div>
          ${library.playlists.slice(0, 6).map((pl) => `
            <button class="side-btn" data-sidepl="${esc(pl.id)}">
              ${ico('music', 15)}<span class="trunc">${esc(pl.name)}</span>
            </button>`).join('')}` : ''}
        <div class="side-footer">
          ${ui.desktopUpdate ? `
            <button class="upd-chip" id="side-upd-btn">
              ${ico('download', 14)}<span class="trunc">${trOf(lang, 'Cập nhật', 'Update')} ${esc(ui.desktopUpdate.tag)}</span>
            </button>` : ''}
          <button class="side-btn" data-tab="profile">
            ${renderFramedAvatar({ avatarUrl: library.profile.avatarPath, name: library.profile.name, frameId: library.profile.avatarFrame, size: 30 })}
            <div class="grow trunc">
              <div class="trunc">${renderStyledName({ text: library.profile.name, effectId: library.profile.nameEffect, fontId: library.profile.nameFont, sizePx: 13 })}</div>
              <div style="font-size:11px;color:var(--muted);display:flex;align-items:center;gap:4px">${tecyIcon('gem', 11)} <span>${Number(library.profile.economy?.gems || 0).toLocaleString()}</span></div>
            </div>
          </button>
        </div>
      </aside>
      ${mainViewportHtml}
    </div>

    ${renderDesktopBar(likedSet)}

    <div class="floating-dock">
      ${renderJamBannerHtml(jam.state, esc)}
      ${player.track ? `
        <div class="mini-player" id="mini-open">
          <div class="row" style="padding:8px 10px">
            <div class="track-art" style="width:42px;height:42px">${player.track.thumbUrl ? `<img src="${esc(player.track.thumbUrl)}" alt=""/>` : ico('music', 18)}</div>
            <div class="grow"><div class="track-title trunc" style="font-size:14px">${esc(player.track.title)}</div><div class="track-sub trunc">${esc(player.track.artist)}</div></div>
            <button class="icon-btn" id="mini-play" aria-label="Phát hoặc tạm dừng">${ico(player.playing ? 'pause' : 'play', 18)}</button>
            <button class="icon-btn" id="mini-next" aria-label="Bài tiếp theo">${ico('next', 18)}</button>
          </div>
          <div class="mini-bar"><div id="mini-progress" style="width:${player.durMs ? (player.posMs / player.durMs) * 100 : 0}%"></div></div>
        </div>` : ''}
      ${library.profile?.navBarStyle === 'CLASSIC' ? `
        <nav class="bottom-nav classic-nav" aria-label="Điều hướng chính">
          ${[['home','home','Trang chủ'],['search','search','Tìm kiếm'],['rank','trophy','Rank'],['library','library','Thư viện'],['profile','user','Hồ sơ']].map(([k, ic, lb]) =>
            `<button class="nav-item ${ui.tab === k ? 'active' : ''}" data-tab="${k}">${ico(ic, 19)}<span>${lb}</span></button>`).join('')}
        </nav>` : `
      <div class="bottom-nav-row ${(ui.navProfilePopped || ui.tab === 'profile') ? 'is-popped' : ''}">
        <button class="nav-orb nav-home-orb ${ui.tab === 'home' ? 'active' : ''}" data-tab="home" aria-label="Trang chủ">
          <span class="orb-lens"></span>
          ${ico('home', 20)}
        </button>
        <nav class="bottom-nav ${(ui.navProfilePopped || ui.tab === 'profile') ? 'is-popped' : ''}">
          ${[['search','search','Tìm kiếm'],['rank','trophy','Rank'],['library','library','Thư viện']].map(([k, ic, lb]) =>
            `<button class="nav-item ${ui.tab === k ? 'active' : ''}" data-tab="${k}">${ico(ic, 19)}<span>${lb}</span></button>`).join('')}
          <button class="nav-edge-nub ${(ui.navProfilePopped || ui.tab === 'profile') ? 'hidden-nub' : ''}" id="nav-pop-btn" type="button" aria-label="Hồ sơ">›</button>
        </nav>
        <button class="nav-orb nav-profile-orb ${(ui.navProfilePopped || ui.tab === 'profile') ? 'is-open' : ''} ${ui.tab === 'profile' ? 'active' : ''}" data-tab="profile" aria-label="Hồ sơ">
          <span class="orb-lens"></span>
          ${library.profile?.avatarPath ? `<img class="orb-avt" src="${esc(library.profile.avatarPath)}" alt=""/>` : ico('user', 20)}
        </button>
      </div>`}
    </div>

    ${ui.whatsNewOpen && !ui.updateModalOpen ? `
      <div class="modal-backdrop" id="wn-backdrop">
        <div class="modal-card">
          <div class="row between" style="margin-bottom:10px">
            <div class="row" style="gap:8px">
              <div style="color:var(--accent)">${ico('sparkles', 20)}</div>
              <div style="font-size:17px;font-weight:800">${esc(WEB_WHATS_NEW.title)}</div>
            </div>
            <button class="icon-btn" id="wn-close" aria-label="Đóng">${ico('close', 16)}</button>
          </div>
          <div style="display:flex;flex-direction:column;gap:8px;margin-bottom:16px">
            ${WEB_WHATS_NEW.bullets.map((b) => `<div style="padding:9px 11px;border-radius:11px;background:rgba(255,255,255,0.045);border:1px solid rgba(255,255,255,0.08);font-size:12.5px;line-height:1.5;color:var(--text)">• ${esc(b)}</div>`).join('')}
          </div>
          <div class="row" style="justify-content:flex-end">
            <button class="pill-btn primary sm" id="wn-ok">Đã hiểu</button>
          </div>
        </div>
      </div>` : ''}

    ${ui.updateModalOpen && ui.desktopUpdate ? `
      <div class="modal-backdrop" id="upd-backdrop">
        <div class="modal-card">
          <div class="row" style="margin-bottom:10px">
            <div style="color:var(--accent)">${ico('download', 22)}</div>
            <div style="font-size:18px;font-weight:800">Có bản cập nhật mới (${esc(ui.desktopUpdate.tag)})</div>
          </div>
          <p class="track-sub" style="margin:0 0 12px;line-height:1.55">
            ${esc(ui.updateMsg || `Dung lượng ${ui.desktopUpdate.sizeMb} MB · Tự động tải về và mở bộ cài đè trực tiếp không mất dữ liệu.`)}
          </p>
          ${ui.desktopUpdate.notes ? `
            <div style="margin:0 0 14px;padding:10px 12px;border-radius:12px;background:rgba(255,255,255,0.05);border:1px solid rgba(255,255,255,0.09);font-size:12px;line-height:1.55;white-space:pre-line;max-height:160px;overflow-y:auto;color:var(--text)">
              ${esc(ui.desktopUpdate.notes)}
            </div>` : ''}
          <div class="row wrap" style="justify-content:flex-end">
            <button class="pill-btn sm" id="upd-today" ${ui.updateInstalling ? 'disabled' : ''}>Ẩn hôm nay</button>
            <button class="pill-btn sm" id="upd-later" ${ui.updateInstalling ? 'disabled' : ''}>Để sau</button>
            <button class="pill-btn primary sm" id="upd-go" ${ui.updateInstalling ? 'disabled' : ''}>
              ${ico('download', 14)}<span>${ui.updateInstalling ? 'Đang tải & cài...' : 'Cập nhật ngay'}</span>
            </button>
          </div>
        </div>
      </div>` : ''}

    ${ui.playerOpen && player.track ? renderPlayerSheet(likedSet.has(player.track.id)) : ''}
    ${ui.queueOpen ? renderQueueDrawer() : ''}
    ${renderJamModalHtml(jam.state, esc)}
    ${ui.exportModalOpen && player.track ? renderExportStudioModal() : ''}
    ${ui.viewingProfile ? renderPublicProfileModal({ ui, authState, lang }) : ''}
    ${ui.recapStoryOpen && ui.recapData ? renderEditorialRecapBookModal({ ui, library, recap: ui.recapData, lang }) : ''}
    ${ui.viewingSavedTicket ? renderSavedRecapTicketModal({ ticket: ui.viewingSavedTicket, lang }) : ''}
    ${ui.adminModalOpen && isAdminEmail(authState.session?.email) ? renderAdminModal({ library, authState }) : ''}
    ${ui.exportRecording ? `
      <button class="rec-pill" id="rec-stop-btn" title="Bấm để dừng sớm và lưu ngay">
        <span class="rec-dot"></span>
        <span>REC <span id="rec-time">0:00 / ${fmtDur(ui.exportTargetDurSec)}</span> · Dừng sớm</span>
      </button>` : ''}
    <div id="toast-box" style="display:${ui.toast ? 'block' : 'none'};position:fixed;left:50%;bottom:100px;transform:translateX(-50%);z-index:90;background:rgba(18,21,28,0.95);border:1px solid rgba(255,255,255,0.18);padding:10px 18px;border-radius:999px;font-size:13px;font-weight:600;backdrop-filter:blur(14px);box-shadow:0 10px 30px rgba(0,0,0,0.45)">${esc(ui.toast)}</div>
  `;

  lastRenderedTab = ui.tab;
  if (IS_TAURI && tauriInvoke()) syncDiscordPresenceDesktop(tauriInvoke(), library.profile, player, false);
  const panes = document.querySelectorAll('.pager-pane[data-pane]');
  if (panes.length) {
    panes.forEach((pane) => {
      const saved = paneScrollMap[pane.dataset.pane] || 0;
      if (saved > 0) pane.scrollTop = saved;
    });
  } else {
    const mainEl = document.querySelector('.main-scroll');
    if (mainEl && prevMainScroll > 0) {
      const newRecentStrip = document.querySelector('.h-scroll');
      const addedH = !hadRecentStrip && newRecentStrip ? (newRecentStrip.offsetHeight + 56) : 0;
      mainEl.scrollTop = prevMainScroll + addedH;
    }
  }
  const sideEl = document.querySelector('.sidebar');
  if (sideEl && prevSideScroll > 0) sideEl.scrollTop = prevSideScroll;
  const qEl = document.querySelector('.queue-list');
  if (qEl && prevQueueScroll > 0) qEl.scrollTop = prevQueueScroll;
  const hEl = document.querySelector('.h-scroll');
  if (hEl && prevHScroll > 0) hEl.scrollLeft = prevHScroll;
  const lyrEl = document.getElementById('lyrics-stage');
  if (lyrEl && prevLyrScroll > 0) lyrEl.scrollTop = prevLyrScroll;

  bindEvents(disSet);
  if (isCorePager) syncCorePagerDepth(coreIdx);
  syncLiquidNavDrops({
    lowSpec: Boolean(library.profile?.lowSpecMode),
    glass: ['LIQUID_GLASS', 'LIQUID_GLASS_26', 'MOTION_PRO', 'TRANSLUCENT_GLASS'].includes(library.profile?.uiStyle),
    liquid26: library.profile?.uiStyle === 'LIQUID_GLASS_26',
    onSelectTab: switchTab,
    onScrubProgress: scrubCorePager,
  });
  mountWavySeekbars({
    lowSpec: Boolean(library.profile?.lowSpecMode),
    onScrub: (seekId, targetMs) => {
      const curId = seekId === 'desk-seek' ? 'desk-cur' : 'full-cur';
      const curEl = document.getElementById(curId);
      if (curEl) curEl.textContent = fmtDur(targetMs / 1000);
    },
    onCommit: (targetMs) => seekToMs(targetMs),
  });
  mountAaaVfxCanvases();
  mountProfileBannerCanvases();
  if (ui.tab !== 'xmas') stopSnowballMiniGame();
  if (ui.playerOpen) resetZenTimer();
  if (ui.exportModalOpen && player.track) renderExportPreviewLoop();
}

function renderExportStudioModal() {
  clampExportSegment();
  const totalSec = getTrackTotalSec();
  const maxStart = Math.max(0, totalSec - ui.exportClipDurSec);
  const startSec = ui.exportClipStartSec;
  const endSec = startSec + ui.exportClipDurSec;
  const startPct = maxStart > 0 ? (startSec / maxStart) * 100 : 0;
  const durPct = ((ui.exportClipDurSec - 3) / 27) * 100;
  const cueLine = lyricAtSec(startSec);
  return `
    <div class="modal-backdrop" id="exp-backdrop">
      <div class="modal-card export-studio">
        <div class="row between" style="margin-bottom:14px">
          <div class="row">
            <div style="color:var(--accent)">${ico('video', 20)}</div>
            <div style="font-size:17px;font-weight:800">Lưu Đĩa & Lyrics (Cắt đoạn 1080p 60fps)</div>
          </div>
          <button class="icon-btn" id="exp-close" aria-label="Đóng">${ico('close', 17)}</button>
        </div>

        <div class="export-grid">
          <div class="preview-frame-box">
            <canvas id="exp-preview-canvas" class="preview-canvas ${ui.exportRatio === '9:16' ? 'ratio-9-16' : 'ratio-16-9'}"></canvas>
            <div class="row between" style="width:100%">
              <button class="pill-btn sm ${ui.exportPreviewing ? 'primary' : ''}" id="exp-preview-btn">
                ${ico(ui.exportPreviewing ? 'pause' : 'play', 14)}<span>${ui.exportPreviewing ? 'Dừng xem trước' : 'Xem trước đoạn'}</span>
              </button>
              <span class="badge" id="exp-prev-time">${fmtDur(startSec)} / ${fmtDur(endSec)}</span>
            </div>
          </div>

          <div>
            <div class="row wrap" style="margin-bottom:12px">
              <button class="pill-btn sm ${ui.exportRatio === '9:16' ? 'primary' : ''}" data-eratio="9:16">Dọc 9:16 (TikTok)</button>
              <button class="pill-btn sm ${ui.exportRatio === '16:9' ? 'primary' : ''}" data-eratio="16:9">Ngang 16:9 (Full HD)</button>
            </div>

            <div class="trim-box">
              <div class="row between" style="margin-bottom:6px">
                <span style="font-size:13px;font-weight:700">Đoạn đã cắt</span>
                <span style="color:var(--accent);font-weight:800;font-variant-numeric:tabular-nums" id="exp-range-lbl">${fmtDur(startSec)} → ${fmtDur(endSec)} (${ui.exportClipDurSec}s)</span>
              </div>
              <div class="row between" style="margin:8px 0 4px">
                <span class="track-sub">Điểm bắt đầu</span>
                <span class="track-sub" id="exp-start-lbl">${fmtDur(startSec)}</span>
              </div>
              <input type="range" class="seek" id="exp-start" min="0" max="${maxStart}" value="${startSec}" style="--pct:${startPct.toFixed(1)}%" />
              <div class="row between" style="margin:12px 0 4px">
                <span class="track-sub">Độ dài đoạn (tối đa 30s)</span>
                <span class="track-sub" id="exp-dur-lbl">${ui.exportClipDurSec} giây</span>
              </div>
              <input type="range" class="seek" id="exp-dur" min="3" max="${Math.min(30, totalSec)}" value="${ui.exportClipDurSec}" style="--pct:${durPct.toFixed(1)}%" />
              ${cueLine ? `<div class="trim-lyric trunc" id="exp-cue-lbl">♪ ${esc(cueLine)}</div>` : `<div class="trim-lyric trunc" id="exp-cue-lbl" style="opacity:0.65">Kéo chọn đúng đoạn điệp khúc bạn muốn lưu</div>`}
            </div>

            <div class="row wrap" style="margin-bottom:10px">
              <button class="pill-btn primary grow" id="exp-vid" ${ui.exportBusy ? 'disabled' : ''}>${ico('video', 15)}<span>${ui.exportBusy ? 'Đang xuất...' : `Xuất Video ${ui.exportClipDurSec}s (1080p)`}</span></button>
              <button class="pill-btn grow" id="exp-png" ${ui.exportBusy ? 'disabled' : ''}>${ico('camera', 15)}<span>Lưu Ảnh PNG</span></button>
            </div>
            <div class="track-sub" style="font-size:11.5px;line-height:1.45;opacity:0.82">
              Xuất video <strong>1080p 60fps kèm âm thanh gốc</strong> vào <code>Videos\\Tecymisut</code>. Bấm <strong>Xem trước đoạn</strong> để duyệt khớp lời trước khi lưu.
            </div>
          </div>
        </div>
      </div>
    </div>`;
}

function renderSuggestionsHtml() {
  if (!ui.searchSuggestions.length) return '';
  return `<div class="suggest-box">${ui.searchSuggestions.map((s) => `
    <div class="suggest-item" data-sug="${esc(s)}"><span style="color:var(--muted)">${ico('search', 15)}</span><span class="trunc">${esc(s)}</span></div>`).join('')}</div>`;
}

function renderDesktopBar(likedSet) {
  const t = player.track;
  const isLiked = t ? likedSet.has(t.id) : false;
  const pct = player.durMs > 0 ? Math.min(100, (player.posMs / player.durMs) * 100) : 0;
  return `
    <footer class="desk-player">
      <div class="desk-left">
        ${t ? `
          <div class="${library.profile.vinylMode ? `mini-vinyl ${player.playing ? 'spinning' : ''}` : 'track-art'}" id="desk-open" style="cursor:pointer" title="Mở Đĩa & Lyrics">
            ${t.thumbUrl ? `<img src="${esc(t.thumbUrl)}" alt=""/>` : ico('music', 18)}
          </div>
          <div class="grow" id="desk-open-txt" style="cursor:pointer">
            <div class="track-title trunc">${esc(t.title)}</div>
            <div class="track-sub trunc">${esc(t.artist)}</div>
          </div>
          <button class="icon-btn ${isLiked ? 'liked' : ''}" id="desk-like" aria-label="Yêu thích" title="Yêu thích">${ico(isLiked ? 'heartFill' : 'heart', 18)}</button>
        ` : `<div class="track-sub">Chọn một bài hát để bắt đầu nghe nhạc...</div>`}
      </div>

      <div class="desk-center">
        <div class="row" style="gap:10px">
          <button class="icon-btn ${player.shuffle ? 'on' : ''}" id="desk-shuf" aria-label="Trộn bài" title="Trộn bài">${ico('shuffle', 16)}</button>
          <button class="icon-btn" id="desk-prev" aria-label="Bài trước" title="Bài trước">${ico('prev', 18)}</button>
          <button class="play-circle ${player.playing ? 'is-playing' : ''}" id="desk-play" aria-label="Phát hoặc tạm dừng">${ico(player.playing ? 'pause' : 'play', 18)}</button>
          <button class="icon-btn" id="desk-next" aria-label="Bài tiếp" title="Bài tiếp">${ico('next', 18)}</button>
          <button class="icon-btn ${player.repeat !== 'OFF' ? 'on' : ''}" id="desk-rep" aria-label="Lặp lại" title="Lặp: ${player.repeat}">${ico(player.repeat === 'ONE' ? 'repeat1' : 'repeat', 16)}</button>
        </div>
        <div class="desk-seek-row">
          <span class="desk-time" id="desk-cur">${fmtDur(player.posMs / 1000)}</span>
          <div class="wavy-seek-wrap" data-seek-for="desk-seek">
            <input type="range" class="seek" id="desk-seek" min="0" max="${Math.floor(player.durMs || 1000)}" value="${Math.floor(player.posMs)}" style="--pct:${pct.toFixed(2)}%" aria-label="Tiến độ bài hát" />
            <canvas class="wavy-seek-canvas" aria-hidden="true"></canvas>
          </div>
          <span class="desk-time" id="desk-dur" style="text-align:right">${fmtDur((player.durMs || 0) / 1000)}</span>
        </div>
      </div>

      <div class="desk-right">
        <button class="pill-btn sm ${jam.state.role !== 'NONE' ? 'primary' : ''}" id="desk-jam" title="Phòng nghe chung (Jam)">${jam.state.role !== 'NONE' ? `Jam · ${esc(jam.state.roomCode)}` : 'Jam'}</button>
        <button class="icon-btn ${ui.playerOpen ? 'on' : ''}" id="desk-lyrics" aria-label="Đĩa xoay và lời bài hát" title="Mở Đĩa xoay & Lyrics">${ico('disc', 18)}</button>
        <button class="icon-btn ${ui.queueOpen ? 'on' : ''}" id="desk-queue" aria-label="Hàng đợi" title="Hàng đợi (${player.queue.length})">${ico('queue', 18)}</button>
        <button class="pill-btn sm" id="desk-spd" title="Tốc độ phát">${library.profile.playbackSpeed || 1}x</button>
        <button class="icon-btn" id="desk-mute" aria-label="Tắt hoặc bật âm thanh" title="Âm lượng">${ico(player.volume === 0 ? 'volumeMute' : 'volume', 17)}</button>
        <input type="range" class="vol" id="desk-vol" min="0" max="100" value="${player.volume}" style="--pct:${player.volume}%" aria-label="Âm lượng" />
        <button class="icon-btn ${ui.fullscreen ? 'on' : ''}" id="desk-fullscreen" aria-label="Toàn màn hình" title="${ui.fullscreen ? 'Thoát toàn màn hình (F11)' : 'Toàn màn hình (F11)'}">${ico(ui.fullscreen ? 'fullscreenExit' : 'fullscreen', 17)}</button>
      </div>
    </footer>`;
}

function trackRowHtml(t, liked, src, idx) {
  const c = playCountOf(t.id);
  const active = t.id === player.track?.id;
  return `
    <div class="track-row ${active ? 'playing-row' : ''}" data-tid="${esc(t.id)}" data-src="${src}" data-idx="${idx}">
      <div class="track-art">
        ${t.thumbUrl ? `<img src="${esc(t.thumbUrl)}" alt=""/>` : ico('music', 18)}
        <div class="art-play">${ico(active && player.playing ? 'pause' : 'play', 16)}</div>
      </div>
      <div class="grow">
        <div class="track-title trunc ${active ? 'active' : ''}">${esc(t.title)}</div>
        <div class="track-sub-row">
          ${renderTrackMasterySlotHtml(listenSecOf(t.id), library.profile?.language || 'VI')}
          <div class="track-sub trunc">${esc(t.artist)}${t.durationSec ? ` · ${fmtDur(t.durationSec)}` : ''}${c ? ` · ${c} lượt` : ''}</div>
        </div>
      </div>
      <div class="track-actions">
        <button class="icon-btn" data-playnext="${src}:${idx}" aria-label="Phát tiếp theo" title="Phát tiếp theo">${ico('next', 15)}</button>
        <button class="icon-btn" data-addqueue="${src}:${idx}" aria-label="Thêm vào hàng đợi" title="Thêm vào hàng đợi">${ico('queue', 15)}</button>
        <button class="icon-btn" data-addpl="${src}:${idx}" aria-label="Thêm vào danh sách phát" title="Thêm vào danh sách phát">${ico('plus', 16)}</button>
        <button class="icon-btn" data-dis="${src}:${idx}" aria-label="Không thích" title="Không thích">${ico('thumbsDown', 15)}</button>
        <button class="icon-btn ${liked ? 'liked' : ''}" data-like="${src}:${idx}" aria-label="Yêu thích" title="Yêu thích">${ico(liked ? 'heartFill' : 'heart', 16)}</button>
      </div>
    </div>`;
}

function renderPlayerSheet(isLiked) {
  const t = player.track;
  const p = library.profile;
  const lines = player.lyrics?.lines || [];
  const isWide = window.innerWidth >= 820;
  const showVinyl = isWide || !ui.lyricsMode;
  const showLyrics = isWide || ui.lyricsMode;
  const offset = getTrackLyricOffsetMs(t.id);
  const altCount = player.lyrics?.alternates?.length || 0;
  const lyricsStyle = p.lyricsStyle || 'CLASSIC';
  const isCodingLyrics = lyricsStyle === 'CODING';
  const isFullLineLyrics = lyricsStyle === 'FULL_LINE';
  const lc = getLyricsColorParts();
  const codingDoc = (isCodingLyrics && lines.length) ? getCodingLyricsDoc(t, lines) : null;
  const sleepActive = player.sleepUntilMs > 0 || player.sleepEndOfTrack;
  const pct = player.durMs > 0 ? Math.min(100, (player.posMs / player.durMs) * 100) : 0;

  const enterCls = sheetJustOpened ? 'sheet-enter' : '';
  const trackCls = trackSlideDir === 'next' ? 'track-anim-next' : trackSlideDir === 'prev' ? 'track-anim-prev' : '';
  sheetJustOpened = false;

  return `
    <div class="sheet ${enterCls} ${ui.zenHidden ? 'zen-hidden' : ''}" id="player-sheet">
      <div class="row between sheet-top sheet-chrome" style="flex-wrap:wrap;gap:8px">
        <div class="row">
          <button class="icon-btn" id="sheet-close" aria-label="Thu nhỏ" title="Thu nhỏ (Esc)">${ico('chevronDown', 22)}</button>
          <div>
            <div style="font-weight:700;font-size:15px" class="trunc">${esc(t.title)}</div>
            <div class="track-sub trunc">${esc(t.artist)}</div>
          </div>
        </div>
        <div class="row wrap">
          ${!isWide ? `<button class="pill-btn sm" id="toggle-lyrics">${ico(ui.lyricsMode ? 'disc' : 'lyrics', 15)}<span>${ui.lyricsMode ? 'Đĩa nhạc' : 'Lời bài hát'}</span></button>` : ''}
          ${isWide ? `<button class="pill-btn sm" id="sheet-swap" title="Đổi vị trí Đĩa & Lyrics">${ico('swap', 14)}<span>Đổi vị trí</span></button>` : ''}
          <button class="pill-btn sm ${lyricsStyle !== 'CLASSIC' ? 'primary' : ''}" id="sheet-lyrics-style" title="Chuyển kiểu lời: Từng chữ → Cả dòng → Coding IDE">${ico(isCodingLyrics ? 'code' : 'lyrics', 14)}<span>${isCodingLyrics ? 'Coding' : isFullLineLyrics ? 'Cả dòng' : 'Từng chữ'}</span></button>
          <button class="pill-btn sm ${ui.lyricsColorOpen ? 'primary' : ''}" id="sheet-lyrics-color-btn" title="Bảng chỉnh màu chữ lời bài hát"><span style="width:11px;height:11px;border-radius:50%;background:${lc.hex};border:1px solid rgba(255,255,255,0.65);display:inline-block"></span><span>Màu lời</span></button>
          <button class="pill-btn sm ${p.vinylMode ? 'primary' : ''}" id="sheet-vinyl">${ico('disc', 14)}<span>Đĩa xoay</span></button>
          <button class="pill-btn sm" id="sheet-zen" title="Ẩn nhanh thanh công cụ ngay">${ico('sparkles', 14)}<span>Ẩn công cụ</span></button>
          <button class="pill-btn sm" id="lyr-minus" title="Lùi lời 250ms">-0.25s</button>
          <button class="pill-btn sm" id="lyr-reset" title="Đặt lại nhịp lời bài này">${offset === 0 ? 'Nhịp chuẩn' : `${offset > 0 ? '+' : ''}${(offset / 1000).toFixed(2)}s`}</button>
          <button class="pill-btn sm" id="lyr-plus" title="Tới lời 250ms">+0.25s</button>
          ${altCount > 1 ? `<button class="pill-btn primary sm" id="lyr-ver" title="Chuyển sang bản lời đồng bộ khác (Studio / MV)">Bản ${lyricsVersionIdx + 1}/${altCount}</button>` : ''}
          <button class="pill-btn sm ${sleepActive ? 'primary' : ''}" id="sheet-sleep">${ico('moon', 14)}<span>Hẹn giờ</span></button>
          <button class="pill-btn sm" id="sheet-queue">${ico('queue', 14)}<span>Hàng đợi</span></button>
          <button class="icon-btn" id="sheet-export" aria-label="Tải Đĩa & Lyrics" title="Tải Đĩa & Lyrics (1080p)">${ico('download', 18)}</button>
          <button class="icon-btn ${ui.fullscreen ? 'on' : ''}" id="sheet-fullscreen" aria-label="Toàn màn hình" title="${ui.fullscreen ? 'Thoát toàn màn hình (F11)' : 'Toàn màn hình (F11)'}">${ico(ui.fullscreen ? 'fullscreenExit' : 'fullscreen', 18)}</button>
        </div>
      </div>
      ${ui.lyricsColorOpen ? `
        <div class="row wrap sheet-chrome" style="justify-content:flex-end;gap:8px;padding:4px 0 8px">
          <div class="lyric-color-row" style="background:rgba(13,20,30,0.82);border:1px solid rgba(255,255,255,0.16);border-radius:999px;padding:6px 12px">
            ${LYRICS_COLOR_PALETTE.map(([v, name]) => {
              const hex = `#${(v & 0xFFFFFF).toString(16).padStart(6, '0')}`;
              return `<button class="lyric-swatch ${(v >>> 0) === lc.argb ? 'active' : ''}" data-lyric-color="${v >>> 0}" style="background:${hex}" title="${esc(name)}" aria-label="${esc(name)}"></button>`;
            }).join('')}
            <input type="color" class="lyric-color-picker" id="sheet-lyrics-color-custom" value="${lc.hex}" title="Chọn màu tuỳ ý" aria-label="Chọn màu tuỳ ý" />
          </div>
        </div>` : ''}

      <div class="player-split ${isWide ? 'split-on' : ''} ${p.landscapeLyricsOnLeft ? 'lyrics-left' : ''}">
        ${showVinyl ? (() => {
          const morphActive = !!(prevTrackThumbUrl && prevTrackThumbUrl !== t.thumbUrl && (Date.now() - prevTrackSwapAt) < 750);
          const dirTag = prevTrackSwapDir === 'prev' ? 'prev' : 'next';
          const renderStageVisual = (thumb, altTitle, isGhost) => p.vinylMode
            ? `<div class="vinyl-wrap ${!isGhost && player.playing ? 'spinning' : ''}">
                <div class="vinyl-art">${thumb ? `<img src="${esc(thumb)}" alt="${esc(altTitle)}"/>` : ''}</div>
                <div class="vinyl-hole"></div>
              </div>`
            : `<div class="cover-big">${thumb ? `<img src="${esc(thumb)}" alt="${esc(altTitle)}"/>` : ''}</div>`;
          return `
          <div class="vinyl-pane ${morphActive ? '' : trackCls}">
            ${morphActive ? `<div class="stage-ghost-out ${dirTag}" aria-hidden="true">${renderStageVisual(prevTrackThumbUrl, '', true)}</div>` : ''}
            <div class="${morphActive ? `stage-slide-in ${dirTag}` : 'stage-idle'}">${renderStageVisual(t.thumbUrl, t.title, false)}</div>
          </div>`;
        })() : ''}

        ${showLyrics ? `
          <div class="lyrics-pane ${isCodingLyrics ? 'coding-ide' : ''}">
            ${isCodingLyrics && codingDoc ? `
              <div class="ide-tabs">
                <div class="ide-tab active">
                  <span class="ide-ts">TS</span>
                  <span class="trunc">${esc(codingDoc.fileName)}</span>
                  <span class="ide-dot"></span>
                </div>
                <div class="ide-tab muted trunc">${esc(codingDoc.secondaryTab)}</div>
              </div>
              <div class="ide-crumb">
                <span>${esc(codingDoc.folderName)}</span>
                <span class="ide-sep">›</span>
                <span>${esc(codingDoc.fileName)}</span>
                <span class="ide-sep">›</span>
                <span class="ck-kw">fn</span>
                <span class="ck-fn trunc">${esc(codingDoc.fnName)}</span>
              </div>
              <div class="lyrics-stage coding-stage" id="lyrics-stage" data-mode="coding">
                <div class="code-line code-hdr">
                  <span class="code-num">01</span>
                  <span class="code-text">${renderCodingTokensHtml(codingDoc.headerTokens)}</span>
                </div>
                ${codingDoc.rows.map((r, idx) => {
                  const isAct = !player.lyrics?.synced || idx === player.activeLine;
                  const isPast = player.lyrics?.synced && player.activeLine >= 0 && idx < player.activeLine;
                  const cls = isAct ? 'active' : isPast ? 'past' : 'future';
                  const guides = '<span class="code-guide"></span>'.repeat(r.indentLevel);
                  return `
                    <div class="code-line ${cls}" data-idx="${idx}" data-seek="${lines[idx].timeMs}">
                      <span class="code-num">${String(r.lineNumber).padStart(2, '0')}</span>
                      <span class="code-guides">${guides}</span>
                      <span class="code-body">
                        <span class="code-text">${renderCodingTokensHtml(r.tokens, Infinity, player.lyrics?.synced && isAct, r.hasWarnSquiggle && (isPast || isAct))}</span>
                        ${r.inlineHint ? `<span class="code-hint" style="display:none">${esc(r.inlineHint)}</span>` : ''}
                      </span>
                    </div>`;
                }).join('')}
                <div class="code-line code-hdr">
                  <span class="code-num">${String(codingDoc.closingLineNumber).padStart(2, '0')}</span>
                  <span class="code-text"><span class="ck-brk">}</span></span>
                </div>
              </div>` : `
              <div class="lyrics-stage" id="lyrics-stage" data-mode="${isFullLineLyrics ? 'full-line' : 'classic'}" style="--lyric-hex:${lc.hex};--lyric-rgb:${lc.rgb}">
                ${player.lyricsLoading
                  ? '<div class="track-sub" style="text-align:center">Đang tải lời bài hát đồng bộ...</div>'
                  : !lines.length
                    ? '<div class="track-sub" style="text-align:center">Chưa tìm thấy lời cho bài hát này</div>'
                    : lines.map((l, idx) => `
                      <div class="lyric-line ${idx === player.activeLine ? 'active' : idx < player.activeLine ? 'past' : 'near'}" data-seek="${l.timeMs}">
                        ${l.text.split(' ').map((w) => `<span class="lyric-word">${esc(w)} </span>`).join('')}
                      </div>`).join('')}
              </div>`}
          </div>` : ''}
      </div>

      <div class="sheet-controls sheet-chrome">
        <div class="row between" style="margin-bottom:6px">
          <span class="track-sub" id="full-cur" style="font-variant-numeric:tabular-nums">${fmtDur(player.posMs / 1000)}</span>
          <div class="row">
            <button class="icon-btn" id="full-addpl" aria-label="Thêm vào danh sách" title="Thêm vào danh sách">${ico('plus', 17)}</button>
            <button class="icon-btn" id="full-dis" aria-label="Không thích" title="Không thích">${ico('thumbsDown', 16)}</button>
            <button class="icon-btn ${isLiked ? 'liked' : ''}" id="full-like" aria-label="Yêu thích" title="Yêu thích">${ico(isLiked ? 'heartFill' : 'heart', 18)}</button>
          </div>
          <span class="track-sub" id="full-dur" style="font-variant-numeric:tabular-nums">${fmtDur((player.durMs || 0) / 1000)}</span>
        </div>
        <div class="wavy-seek-wrap full" data-seek-for="full-seek">
          <input type="range" class="seek" id="full-seek" min="0" max="${Math.floor(player.durMs || 1000)}" value="${Math.floor(player.posMs)}" style="--pct:${pct.toFixed(2)}%" aria-label="Tiến độ phát" />
          <canvas class="wavy-seek-canvas" aria-hidden="true"></canvas>
        </div>
        <div class="row" style="justify-content:center;gap:20px;margin-top:12px">
          <button class="icon-btn ${player.shuffle ? 'on' : ''}" id="full-shuf" aria-label="Trộn bài" title="Trộn bài">${ico('shuffle', 18)}</button>
          <button class="icon-btn" id="full-prev" aria-label="Bài trước">${ico('prev', 22)}</button>
          <button class="play-circle lg ${player.playing ? 'is-playing' : ''}" id="full-play" aria-label="Phát hoặc tạm dừng">${ico(player.playing ? 'pause' : 'play', 22)}</button>
          <button class="icon-btn" id="full-next" aria-label="Bài tiếp">${ico('next', 22)}</button>
          <button class="icon-btn ${player.repeat !== 'OFF' ? 'on' : ''}" id="full-rep" aria-label="Lặp lại" title="Lặp lại">${ico(player.repeat === 'ONE' ? 'repeat1' : 'repeat', 18)}</button>
        </div>
      </div>
    </div>`;
}

function renderQueueDrawer() {
  return `
    <div class="queue-backdrop" id="q-backdrop">
      <div class="queue-drawer" id="q-drawer">
        <div class="row between">
          <div style="font-size:16px;font-weight:800">Hàng đợi (${player.queue.length})</div>
          <button class="icon-btn" id="q-close" aria-label="Đóng hàng đợi">${ico('close', 18)}</button>
        </div>
        <div class="queue-list">
          ${player.queue.length ? player.queue.map((t, i) => `
            <div class="track-row ${i === player.index ? 'playing-row' : ''}" data-qidx="${i}">
              <div style="width:22px;font-size:12px;color:${i === player.index ? 'var(--accent)' : 'var(--muted)'};font-weight:800;font-variant-numeric:tabular-nums">${i === player.index ? ico('play', 12) : i + 1}</div>
              <div class="track-art" style="width:40px;height:40px;flex:0 0 40px">${t.thumbUrl ? `<img src="${esc(t.thumbUrl)}" alt=""/>` : ico('music', 15)}</div>
              <div class="grow">
                <div class="track-title trunc ${i === player.index ? 'active' : ''}" style="font-size:13.5px">${esc(t.title)}</div>
                <div class="track-sub trunc">${esc(t.artist)}</div>
              </div>
              <div class="row" style="gap:2px;flex-shrink:0">
                <button class="icon-btn" data-qmove="${i}:${i - 1}" ${i === 0 ? 'disabled' : ''} title="Đưa lên" aria-label="Đưa lên" style="font-size:12px;width:26px;height:26px">↑</button>
                <button class="icon-btn" data-qmove="${i}:${i + 1}" ${i === player.queue.length - 1 ? 'disabled' : ''} title="Đưa xuống" aria-label="Đưa xuống" style="font-size:12px;width:26px;height:26px">↓</button>
                <button class="icon-btn" data-qrm="${i}" title="Gỡ khỏi hàng đợi" aria-label="Gỡ khỏi hàng đợi" style="width:26px;height:26px;color:#ff8a80">${ico('close', 13)}</button>
              </div>
            </div>`).join('') : '<div class="track-sub" style="padding:18px 0">Hàng đợi đang trống.</div>'}
        </div>
      </div>
    </div>`;
}

function syncCorePagerDepth(activeSlot) {
  const lowSpec = Boolean(library.profile?.lowSpecMode);
  const track = document.getElementById('core-pager-track');
  if (!track) return;
  const clamped = Math.max(0, Math.min(CORE_PAGER_TABS.length - 1, Number.isFinite(activeSlot) ? activeSlot : 0));
  track.querySelectorAll('.pager-pane').forEach((pane, idx) => {
    const vis = computePagerPaneVisuals(idx, clamped, lowSpec);
    pane.style.opacity = String(vis.opacity);
    pane.style.transform = vis.scale === 1 ? 'scale(1)' : `scale(${vis.scale})`;
  });
  const amb = document.getElementById('ambient-bg');
  if (amb && !lowSpec) {
    amb.style.transform = `translate3d(${(-(clamped - 1.5) * 1.8).toFixed(2)}%, 0, 0) scale(1.06)`;
  }
}

let pagerSkipTimer = 0;
let pagerSkipCleanupFn = null;
function clearPagerSkipState(snapToTabIdx = null) {
  if (pagerSkipTimer) { clearTimeout(pagerSkipTimer); pagerSkipTimer = 0; }
  if (pagerSkipCleanupFn) {
    const fn = pagerSkipCleanupFn;
    pagerSkipCleanupFn = null;
    fn(snapToTabIdx);
  }
}

function scrubCorePager(continuousSlot, scrubbing) {
  const track = document.getElementById('core-pager-track');
  if (!track) return;
  if (scrubbing && Number.isFinite(continuousSlot)) {
    clearPagerSkipState(null);
    const clamped = Math.max(0, Math.min(CORE_PAGER_TABS.length - 1, continuousSlot));
    track.classList.add('scrubbing');
    track.style.transform = `translate3d(${(-clamped * 100).toFixed(3)}%, 0, 0)`;
    syncCorePagerDepth(clamped);
  } else {
    track.classList.remove('scrubbing');
  }
}

function switchTab(nextTab) {
  const coreNextIdx = CORE_PAGER_TABS.indexOf(nextTab);
  const track = document.getElementById('core-pager-track');
  if (track && CORE_PAGER_TABS.includes(ui.tab) && coreNextIdx >= 0) {
    const curIdx = CORE_PAGER_TABS.indexOf(ui.tab);
    const lowSpec = Boolean(library.profile?.lowSpecMode);
    clearPagerSkipState(curIdx);
    ui.tab = nextTab;
    lastRenderedTab = nextTab;
    const plan = computeAdjacentSkipPlan(curIdx, coreNextIdx, lowSpec);
    if (plan.skip) {
      const panes = [...track.querySelectorAll('.pager-pane')];
      const restore = (finalIdx) => {
        track.removeEventListener('transitionend', onEnd);
        track.classList.add('scrubbing');
        panes.forEach((p) => p.classList.remove('pager-skip-hidden'));
        if (Number.isFinite(finalIdx)) {
          track.style.transform = `translate3d(-${finalIdx * 100}%, 0, 0)`;
          syncCorePagerDepth(finalIdx);
        }
        void track.offsetWidth;
        track.classList.remove('scrubbing');
      };
      const onEnd = (e) => {
        if (e.target !== track || e.propertyName !== 'transform') return;
        clearPagerSkipState(coreNextIdx);
      };
      pagerSkipCleanupFn = restore;
      track.classList.add('scrubbing');
      plan.hiddenIndices.forEach((hi) => panes[hi]?.classList.add('pager-skip-hidden'));
      track.style.transform = `translate3d(-${plan.startVisualIdx * 100}%, 0, 0)`;
      if (panes[curIdx]) { panes[curIdx].style.opacity = '1'; panes[curIdx].style.transform = 'scale(1)'; }
      if (panes[coreNextIdx]) { panes[coreNextIdx].style.opacity = '0.92'; panes[coreNextIdx].style.transform = 'scale(0.985)'; }
      void track.offsetWidth;
      track.classList.remove('scrubbing');
      track.addEventListener('transitionend', onEnd);
      track.style.transform = `translate3d(-${plan.endVisualIdx * 100}%, 0, 0)`;
      if (panes[curIdx]) { panes[curIdx].style.opacity = '0.86'; panes[curIdx].style.transform = 'scale(0.98)'; }
      if (panes[coreNextIdx]) { panes[coreNextIdx].style.opacity = '1'; panes[coreNextIdx].style.transform = 'scale(1)'; }
      pagerSkipTimer = setTimeout(() => clearPagerSkipState(coreNextIdx), 480);
    } else {
      track.classList.remove('scrubbing');
      track.style.transform = `translate3d(-${coreNextIdx * 100}%, 0, 0)`;
      syncCorePagerDepth(coreNextIdx);
    }
    if (nextTab === 'profile') ui.navProfilePopped = true;
    else if (nextTab === 'home' || (ui.navProfilePopped && nextTab === 'search')) ui.navProfilePopped = false;
    const isPopped = Boolean(ui.navProfilePopped || nextTab === 'profile');
    document.querySelector('.bottom-nav-row')?.classList.toggle('is-popped', isPopped);
    document.querySelector('.bottom-nav')?.classList.toggle('is-popped', isPopped);
    document.getElementById('nav-pop-btn')?.classList.toggle('hidden-nub', isPopped);
    document.querySelector('.nav-profile-orb')?.classList.toggle('is-open', isPopped);
    document.querySelectorAll('.nav-orb[data-tab], .bottom-nav .nav-item[data-tab], .sidebar .side-btn[data-tab]').forEach((b) => {
      const active = b.dataset.tab === nextTab;
      b.classList.toggle('active', active);
      if (active && !lowSpec && library.profile?.navBarStyle !== 'CLASSIC' && (b.classList.contains('nav-orb') || b.classList.contains('nav-item'))) {
        b.classList.remove('lg-jelly-bounce');
        void b.offsetWidth;
        b.classList.add('lg-jelly-bounce');
      }
    });
    syncLiquidNavDrops({
      lowSpec,
      glass: ['LIQUID_GLASS', 'LIQUID_GLASS_26', 'MOTION_PRO', 'TRANSLUCENT_GLASS'].includes(library.profile?.uiStyle),
      liquid26: library.profile?.uiStyle === 'LIQUID_GLASS_26',
      onSelectTab: switchTab,
      onScrubProgress: scrubCorePager,
    });
    return;
  }
  clearPagerSkipState(null);
  ui.tab = nextTab;
  if (nextTab === 'profile' || nextTab === 'customize' || nextTab === 'shop') ui.flexNonce += 1;
  if (nextTab === 'friends') loadFriendsData();
  else if (nextTab === 'leaderboard') loadLeaderboardData();
  else if (nextTab === 'community') loadCommunityData();
  render();
}

async function probeStreamRoutesWeb(autoApplyFastest = false) {
  if (ui.probingStreams) return;
  ui.probingStreams = true;
  render();
  try {
    let results = [];
    const vid = player.track && !isDirectAudio(player.track) ? player.track.id : null;
    if (IS_TAURI && tauriInvoke()) {
      results = await tauriInvoke()('yt_probe_streams', { videoId: vid });
    } else {
      const endpoints = [
        { mode: 'OPUS_HQ', codec: 'OPUS', bitrateKbps: 160, url: 'https://music.youtube.com/generate_204' },
        { mode: 'AAC_STUDIO', codec: 'AAC', bitrateKbps: 128, url: 'https://www.youtube.com/generate_204' },
        { mode: 'ANDROID_DIRECT', codec: 'AAC', bitrateKbps: 96, url: 'https://m.youtube.com/generate_204' },
        { mode: 'HLS_ADAPTIVE', codec: 'HLS', bitrateKbps: 128, url: 'https://i.ytimg.com/generate_204' },
      ];
      results = await Promise.all(endpoints.map(async (ep) => {
        const t0 = performance.now();
        try {
          await fetch(`${ep.url}?_t=${Date.now()}`, { mode: 'no-cors', cache: 'no-store' });
          const pingMs = Math.max(1, Math.round(performance.now() - t0));
          return { mode: ep.mode, codec: ep.codec, bitrateKbps: ep.bitrateKbps, pingMs, reachable: true, detail: `${ep.codec} ${ep.bitrateKbps}k` };
        } catch {
          return { mode: ep.mode, codec: ep.codec, bitrateKbps: 0, pingMs: null, reachable: false, detail: 'Lỗi mạng' };
        }
      }));
      results.sort((a, b) => {
        const sa = a.reachable && a.pingMs != null ? a.pingMs - Math.min(256, a.bitrateKbps) * 0.28 : 1e9;
        const sb = b.reachable && b.pingMs != null ? b.pingMs - Math.min(256, b.bitrateKbps) * 0.28 : 1e9;
        return sa - sb;
      });
    }
    ui.streamProbes = Array.isArray(results) ? results : [];
    if (autoApplyFastest) {
      const best = ui.streamProbes.find((x) => x.reachable && x.pingMs != null);
      if (best) {
        library.profile.streamMode = best.mode;
        saveLibrary(true);
        showToast(`Đã chọn luồng nhanh nhất: ${best.codec} (${best.pingMs} ms)`);
      }
    }
  } catch (e) {
    showToast(`Không đo được ping: ${e?.message || e}`);
  } finally {
    ui.probingStreams = false;
    render();
  }
}

function bindEvents(disSet) {
  document.querySelectorAll('[data-tab]').forEach((b) => { b.onclick = () => switchTab(b.dataset.tab); });
  document.getElementById('nav-pop-btn')?.addEventListener('click', (e) => {
    e.stopPropagation();
    ui.navProfilePopped = true;
    switchTab('profile');
  });
  document.querySelectorAll('[data-sidepl]').forEach((b) => {
    b.onclick = () => { ui.tab = 'library'; ui.libFilter = 'playlists'; ui.selectedPlaylistId = b.dataset.sidepl; render(); };
  });
  document.getElementById('side-upd-btn')?.addEventListener('click', () => { ui.updateModalOpen = true; render(); });

  const srcList = (src) => {
    if (src.startsWith('sec:')) { const sec = ui.homeSections[Number(src.split(':')[1])]; return (sec?.tracks || []).filter((t) => !disSet.has(t.id)); }
    if (src === 'search') return ui.searchResults.filter((t) => !disSet.has(t.id));
    if (src === 'artist') return collectArtists().find(([n]) => n === ui.selectedArtist)?.[1] || [];
    if (src === 'playlist') return library.playlists.find((p) => p.id === ui.selectedPlaylistId)?.tracks || [];
    if (src === 'auto50') return buildAutoTopMix(library).map((e) => e.track);
    if (ui.libFilter === 'liked') return library.liked;
    if (ui.libFilter === 'recent') return buildFullHistory(library);
    return [...localFilesMap.keys()].map((id) => library.recent.find((x) => x.id === id) || { id, title: id.replace('local:', ''), artist: 'Trên máy', source: 'LOCAL' });
  };
  const parseSrcIdx = (val) => { const pos = val.lastIndexOf(':'); return [val.slice(0, pos), Number(val.slice(pos + 1))]; };

  document.querySelectorAll('.track-row[data-src]').forEach((el) => {
    el.onclick = (e) => {
      if (e.target.closest('button')) return;
      const src = el.dataset.src;
      const list = srcList(src);
      const t = list[Number(el.dataset.idx)];
      const locked = src === 'playlist' || src === 'artist' || src === 'auto50' || (src === 'lib' && (ui.libFilter === 'liked' || ui.libFilter === 'recent'));
      if (t) playTrack(t, list, '', { locked });
    };
  });
  document.querySelectorAll('[data-like]').forEach((b) => { b.onclick = (e) => { e.stopPropagation(); const [s, i] = parseSrcIdx(b.dataset.like); const t = srcList(s)[i]; if (t) toggleLike(t); }; });
  document.querySelectorAll('[data-dis]').forEach((b) => { b.onclick = (e) => { e.stopPropagation(); const [s, i] = parseSrcIdx(b.dataset.dis); const t = srcList(s)[i]; if (t) dislikeTrack(t); }; });
  document.querySelectorAll('[data-addpl]').forEach((b) => { b.onclick = (e) => { e.stopPropagation(); const [s, i] = parseSrcIdx(b.dataset.addpl); const t = srcList(s)[i]; if (t) addTrackToPlaylist(t); }; });
  document.querySelectorAll('[data-playnext]').forEach((b) => { b.onclick = (e) => { e.stopPropagation(); const [s, i] = parseSrcIdx(b.dataset.playnext); const t = srcList(s)[i]; if (t) playNextTrack(t); }; });
  document.querySelectorAll('[data-addqueue]').forEach((b) => { b.onclick = (e) => { e.stopPropagation(); const [s, i] = parseSrcIdx(b.dataset.addqueue); const t = srcList(s)[i]; if (t) addToQueueTrack(t); }; });
  document.querySelectorAll('[data-playsec]').forEach((b) => { b.onclick = () => { const list = srcList(`sec:${b.dataset.playsec}`); if (list.length) playTrack(list[0], list); }; });
  document.querySelectorAll('[data-rec]').forEach((el) => {
    el.onclick = () => {
      const hist = buildFullHistory(library);
      const t = hist[Number(el.dataset.rec)];
      if (t) playTrack(t, hist, '', { locked: true });
    };
  });
  document.querySelectorAll('[data-radio]').forEach((el) => {
    el.onclick = () => {
      const mix = (ui.lastRadioMixes || [])[Number(el.dataset.radio)];
      if (!mix) return;
      if (mix.id === 'radio_auto_top50') { ui.tab = 'library'; ui.libFilter = 'auto50'; render(); return; }
      if (mix.tracks?.length) playTrack(mix.tracks[0], mix.tracks, '', { locked: true });
    };
  });
  document.getElementById('home-open-history')?.addEventListener('click', () => { ui.tab = 'library'; ui.libFilter = 'recent'; render(); });
  document.getElementById('home-open-top50')?.addEventListener('click', () => { ui.tab = 'library'; ui.libFilter = 'auto50'; render(); });
  document.getElementById('home-top50-card')?.addEventListener('click', (e) => { if (!e.target.closest('button')) { ui.tab = 'library'; ui.libFilter = 'auto50'; render(); } });
  const playAuto50 = (shuffled) => {
    const list = buildAutoTopMix(library).map((e) => e.track);
    if (!list.length) return;
    const q = shuffled ? shuffleArrayInPlace([...list]) : list;
    playTrack(q[0], q, '', { locked: true });
  };
  document.getElementById('home-top50-play')?.addEventListener('click', (e) => { e.stopPropagation(); playAuto50(false); });
  document.getElementById('home-top50-shuf')?.addEventListener('click', (e) => { e.stopPropagation(); playAuto50(true); });
  document.getElementById('lib-top50-play')?.addEventListener('click', () => playAuto50(false));
  document.getElementById('lib-top50-shuf')?.addEventListener('click', () => playAuto50(true));
  document.getElementById('lib-hist-play')?.addEventListener('click', () => { const h = buildFullHistory(library); if (h.length) playTrack(h[0], h, '', { locked: true }); });
  document.getElementById('lib-hist-shuf')?.addEventListener('click', () => { const h = buildFullHistory(library); if (h.length) { const q = shuffleArrayInPlace([...h]); playTrack(q[0], q, '', { locked: true }); } });
  document.querySelectorAll('[data-top]').forEach((el) => {
    const allTop = buildRecap('all').top.map((s) => ({ id: s.trackId, title: s.title, artist: s.artist, thumbUrl: s.thumbUrl, source: 'YOUTUBE' }));
    const s = allTop[Number(el.dataset.top)];
    el.onclick = () => s && playTrack(s, allTop, '', { locked: true });
  });
  document.getElementById('play-liked-card')?.addEventListener('click', () => playTrack(library.liked[0], library.liked, '', { locked: true }));
  document.getElementById('open-prof')?.addEventListener('click', (e) => { e.stopPropagation(); switchTab('profile'); });
  document.getElementById('btn-refresh-home')?.addEventListener('click', (e) => { e.stopPropagation(); loadHomeFeed(true); });
  document.getElementById('home-refill-recs')?.addEventListener('click', () => loadHomeFeed(true));
  document.getElementById('home-edit-genres')?.addEventListener('click', () => { ui.genrePickerOpen = true; switchTab('profile'); render(); });
  document.getElementById('hero-play')?.addEventListener('click', (e) => {
    e.stopPropagation();
    if (player.track) togglePlay();
    else { const list = srcList('sec:0'); if (list[0]) playTrack(list[0], list); }
  });
  document.getElementById('hero-split')?.addEventListener('click', (e) => { e.stopPropagation(); sheetJustOpened = true; ui.playerOpen = true; render(); });
  document.getElementById('hero-card')?.addEventListener('click', () => { if (player.track) { sheetJustOpened = true; ui.playerOpen = true; render(); } });

  // Search + Autocomplete
  const runSearch = async (q) => {
    const clean = q.trim();
    ui.searchQuery = clean; ui.searchSuggestions = [];
    if (!clean) { ui.searchResults = []; render(); return; }
    library.searchHistory = [clean, ...(library.searchHistory || []).filter((x) => x.toLowerCase() !== clean.toLowerCase())].slice(0, 12);
    saveLibrary(false);
    ui.searchLoading = true; render();
    ui.searchResults = await searchSongs(clean);
    ui.searchLoading = false; render();
  };
  document.getElementById('search-form')?.addEventListener('submit', (e) => { e.preventDefault(); runSearch(document.getElementById('search-box').value); });
  document.getElementById('search-clear')?.addEventListener('click', () => { ui.searchQuery = ''; ui.searchResults = []; ui.searchSuggestions = []; render(); });
  document.getElementById('search-box')?.addEventListener('input', (e) => {
    const val = e.target.value; ui.searchQuery = val;
    clearTimeout(suggestTimer);
    if (!val.trim()) { ui.searchSuggestions = []; const box = document.getElementById('suggest-container'); if (box) box.innerHTML = ''; return; }
    suggestTimer = setTimeout(async () => {
      const list = await fetchSuggestions(val);
      if (ui.searchQuery !== val) return;
      ui.searchSuggestions = list;
      const box = document.getElementById('suggest-container');
      if (box) { box.innerHTML = renderSuggestionsHtml(); box.querySelectorAll('[data-sug]').forEach((el) => { el.onclick = () => runSearch(el.dataset.sug); }); }
    }, 240);
  });
  document.querySelectorAll('[data-sug]').forEach((el) => { el.onclick = () => runSearch(el.dataset.sug); });
  document.querySelectorAll('[data-shist]').forEach((el) => { el.onclick = () => runSearch(el.dataset.shist); });
  document.querySelectorAll('[data-mood]').forEach((el) => { el.onclick = () => runSearch(MOODS[Number(el.dataset.mood)].query); });
  document.querySelectorAll('[data-genre]').forEach((el) => { el.onclick = () => runSearch(GENRE_QUERIES[el.dataset.genre][0]); });

  // Library
  document.querySelectorAll('[data-lf]').forEach((el) => { el.onclick = () => { ui.libFilter = el.dataset.lf; ui.selectedArtist = null; ui.selectedPlaylistId = null; render(); }; });
  document.querySelectorAll('[data-sctier]').forEach((b) => { b.onclick = () => { ui.showcaseTier = b.dataset.sctier || 'ALL'; render(); }; });
  document.querySelectorAll('[data-showcase]').forEach((el) => {
    el.onclick = () => {
      const list = (ui.lastShowcaseTracks || []).map((x) => x.track);
      const t = list[Number(el.dataset.showcase)];
      if (t) playTrack(t, list, '', { locked: true });
    };
  });
  document.getElementById('menu-showcase')?.addEventListener('click', () => switchTab('rank'));
  document.querySelectorAll('[data-artist]').forEach((el) => { el.onclick = () => { ui.selectedArtist = el.dataset.artist; render(); }; });
  document.getElementById('art-back')?.addEventListener('click', () => { ui.selectedArtist = null; render(); });
  document.querySelectorAll('[data-pl]').forEach((el) => { el.onclick = () => { ui.selectedPlaylistId = el.dataset.pl; render(); }; });
  document.getElementById('pl-back')?.addEventListener('click', () => { ui.selectedPlaylistId = null; render(); });
  document.getElementById('pl-new')?.addEventListener('click', () => {
    const name = prompt('Tên danh sách phát mới:');
    if (!name?.trim()) return;
    library.playlists.unshift({ id: `pl_${Date.now()}`, name: name.trim(), tracks: [] });
    saveLibrary(true); render();
  });
  document.getElementById('pl-play-all')?.addEventListener('click', () => {
    const pl = library.playlists.find((p) => p.id === ui.selectedPlaylistId);
    if (pl?.tracks.length) playTrack(pl.tracks[0], pl.tracks, '', { locked: true });
  });
  document.getElementById('pl-del')?.addEventListener('click', () => {
    const pl = library.playlists.find((p) => p.id === ui.selectedPlaylistId);
    if (!pl || !confirm(`Xoá danh sách "${pl.name}"?`)) return;
    library.playlists = library.playlists.filter((p) => p.id !== pl.id);
    ui.selectedPlaylistId = null; saveLibrary(true); render();
  });
  document.querySelectorAll('[data-plmove]').forEach((b) => {
    b.onclick = (e) => {
      e.stopPropagation();
      const parts = String(b.dataset.plmove || '').split(':');
      if (parts.length === 3) movePlaylistTrack(parts[0], Number(parts[1]), Number(parts[2]));
    };
  });
  document.getElementById('pick-local')?.addEventListener('change', (e) => {
    const tracks = [...(e.target.files || [])].map((f) => {
      const id = `local:${f.name}`;
      localFilesMap.set(id, URL.createObjectURL(f));
      return { id, title: f.name.replace(/\.[^.]+$/, ''), artist: 'Trên máy', durationSec: 0, thumbUrl: null, source: 'LOCAL' };
    });
    if (tracks.length) playTrack(tracks[0], tracks);
  });

  // Audio Lab
  document.getElementById('eq-toggle')?.addEventListener('click', () => { library.profile.eqEnabled = !library.profile.eqEnabled; saveLibrary(true); render(); });
  document.querySelectorAll('[data-eqpre]').forEach((b) => {
    b.onclick = () => {
      const pre = EQ_PRESETS[b.dataset.eqpre];
      if (!pre) return;
      library.profile.eqPreset = b.dataset.eqpre; library.profile.eqBands = [...pre.bands]; library.profile.bassBoost = pre.bass; library.profile.eqEnabled = true;
      saveLibrary(true); render();
    };
  });
  document.getElementById('eq-bass')?.addEventListener('input', (e) => {
    library.profile.bassBoost = Number(e.target.value);
    e.target.style.setProperty('--pct', `${library.profile.bassBoost}%`);
    const lb = document.getElementById('lbl-bass');
    if (lb) lb.textContent = `${library.profile.bassBoost}%`;
    applyAudioLabSettings();
  });
  document.getElementById('eq-bass')?.addEventListener('change', () => saveLibrary(true));
  document.querySelectorAll('[data-eqband]').forEach((inp) => {
    const idx = Number(inp.dataset.eqband);
    inp.addEventListener('input', (e) => {
      const val = Number(e.target.value);
      library.profile.eqBands[idx] = val; library.profile.eqPreset = 'custom';
      e.target.style.setProperty('--pct', `${((val + 12) / 24) * 100}%`);
      const lb = document.getElementById(`lbl-b${idx}`);
      if (lb) lb.textContent = `${val > 0 ? '+' : ''}${val} dB`;
      applyAudioLabSettings();
    });
    inp.addEventListener('change', () => saveLibrary(true));
  });
  document.querySelectorAll('[data-spd]').forEach((b) => { b.onclick = () => { library.profile.playbackSpeed = Number(b.dataset.spd); saveLibrary(true); render(); }; });

  // Settings & Updater
  document.getElementById('btn-rename')?.addEventListener('click', () => { const n = prompt('Nhập tên hiển thị mới:', library.profile.name); if (n?.trim()) { library.profile.name = n.trim(); saveLibrary(true); render(); } });
  document.getElementById('ui-oled')?.addEventListener('click', () => { library.profile.uiStyle = 'DEFAULT'; saveLibrary(true); render(); });
  document.getElementById('ui-classic')?.addEventListener('click', () => { library.profile.uiStyle = 'CLASSIC'; saveLibrary(true); render(); });
  document.getElementById('ui-glass')?.addEventListener('click', () => { library.profile.uiStyle = 'LIQUID_GLASS'; saveLibrary(true); render(); });
  document.getElementById('ui-liquid26')?.addEventListener('click', () => { library.profile.uiStyle = 'LIQUID_GLASS_26'; saveLibrary(true); showToast('Đã bật Liquid Glass 26'); render(); });
  document.getElementById('ui-motionpro')?.addEventListener('click', () => { library.profile.uiStyle = 'MOTION_PRO'; saveLibrary(true); showToast('Đã bật Motion Pro (Fluid Mesh)'); render(); });
  document.getElementById('ui-translucent')?.addEventListener('click', () => { library.profile.uiStyle = 'TRANSLUCENT_GLASS'; saveLibrary(true); showToast('Đã bật Kính Xuyên Thấu'); render(); });
  document.getElementById('nav-style-liquid')?.addEventListener('click', () => { library.profile.navBarStyle = 'LIQUID_3_1'; saveLibrary(true); showToast('Đã chuyển sang thanh Liquid 3+1'); render(); });
  document.getElementById('nav-style-classic')?.addEventListener('click', () => { library.profile.navBarStyle = 'CLASSIC'; saveLibrary(true); showToast('Đã chuyển sang thanh công cụ cũ (5 mục)'); render(); });
  document.getElementById('set-lowspec')?.addEventListener('click', () => {
    library.profile.lowSpecMode = !library.profile.lowSpecMode;
    saveLibrary(true);
    showToast(library.profile.lowSpecMode ? 'Đã bật Chế độ máy yếu (Animation nhẹ)' : 'Đã tắt Chế độ máy yếu (Full Liquid Motion)');
    render();
  });
  document.getElementById('set-vinyl')?.addEventListener('click', () => { library.profile.vinylMode = !library.profile.vinylMode; saveLibrary(true); render(); });
  document.getElementById('set-std')?.addEventListener('click', () => { library.profile.landscapePlayerStyle = 'STANDARD'; saveLibrary(true); render(); });
  document.getElementById('set-zen')?.addEventListener('click', () => { library.profile.landscapePlayerStyle = 'MINIMAL_ZEN'; saveLibrary(true); render(); });
  document.getElementById('set-pos-r')?.addEventListener('click', () => { library.profile.landscapeLyricsOnLeft = false; saveLibrary(true); render(); });
  document.getElementById('set-pos-l')?.addEventListener('click', () => { library.profile.landscapeLyricsOnLeft = true; saveLibrary(true); render(); });
  document.getElementById('set-lyr-classic')?.addEventListener('click', () => { library.profile.lyricsStyle = 'CLASSIC'; saveLibrary(true); render(); });
  document.getElementById('set-lyr-fullline')?.addEventListener('click', () => { library.profile.lyricsStyle = 'FULL_LINE'; saveLibrary(true); render(); });
  document.getElementById('set-lyr-coding')?.addEventListener('click', () => { library.profile.lyricsStyle = 'CODING'; saveLibrary(true); render(); });
  document.querySelectorAll('[data-cf]').forEach((b) => {
    b.onclick = () => {
      const sec = Math.max(0, Math.min(12, Number(b.dataset.cf || 0)));
      library.profile.crossfadeSec = sec;
      library.profile.smoothEndFade = sec > 0;
      saveLibrary(true);
      render();
    };
  });
  document.getElementById('set-normalize-vol')?.addEventListener('click', () => {
    library.profile.normalizeVolume = library.profile.normalizeVolume === false;
    applyAudioLabSettings();
    saveLibrary(true);
    render();
  });
  document.getElementById('set-tray-toggle')?.addEventListener('click', () => {
    const next = library.profile.minimizeToTray === false;
    library.profile.minimizeToTray = next;
    saveLibrary(false);
    if (IS_TAURI && tauriInvoke()) tauriInvoke()('set_minimize_to_tray', { enabled: next }).catch(() => {});
    render();
  });
  document.getElementById('set-discord-toggle')?.addEventListener('click', () => {
    library.profile.discordRpcEnabled = library.profile.discordRpcEnabled === false;
    saveLibrary(false);
    if (IS_TAURI && tauriInvoke()) syncDiscordPresenceDesktop(tauriInvoke(), library.profile, player, true);
    render();
  });
  document.getElementById('set-discord-cid-save')?.addEventListener('click', () => {
    const inp = document.getElementById('set-discord-cid');
    const clean = String(inp?.value || '').replace(/[^0-9]/g, '').slice(0, 24);
    library.profile.discordClientId = clean;
    saveLibrary(false);
    if (IS_TAURI && tauriInvoke()) syncDiscordPresenceDesktop(tauriInvoke(), library.profile, player, true);
    showToast(clean ? 'Đã lưu Discord Client ID!' : 'Đã đặt về Discord Client ID mặc định');
    render();
  });

  // Phòng nghe chung (Jam)
  document.getElementById('desk-jam')?.addEventListener('click', () => jam.openModal());
  document.getElementById('btn-open-jam')?.addEventListener('click', () => jam.openModal());
  document.getElementById('jam-active-banner')?.addEventListener('click', (e) => {
    if (!e.target.closest('#jam-banner-leave')) jam.openModal();
  });
  document.getElementById('jam-banner-leave')?.addEventListener('click', (e) => { e.stopPropagation(); jam.leaveRoom(); });
  document.getElementById('jam-backdrop')?.addEventListener('click', (e) => { if (e.target.id === 'jam-backdrop') jam.closeModal(); });
  document.getElementById('jam-close')?.addEventListener('click', () => jam.closeModal());
  document.getElementById('jam-host-btn')?.addEventListener('click', () => {
    jam.hostRoom(authState.session?.userId || `web_${Date.now()}`, library.profile.name || 'Host');
  });
  document.getElementById('jam-join-btn')?.addEventListener('click', () => {
    const v = document.getElementById('jam-code-input')?.value || '';
    jam.joinRoom(v);
  });
  document.getElementById('jam-copy-code')?.addEventListener('click', () => {
    if (jam.state.roomCode) {
      navigator.clipboard?.writeText(jam.state.roomCode).catch(() => {});
      showToast(`Đã sao chép mã phòng ${jam.state.roomCode}`);
    }
  });
  document.getElementById('jam-leave-btn')?.addEventListener('click', () => jam.leaveRoom());
  document.getElementById('btn-probe-streams')?.addEventListener('click', () => probeStreamRoutesWeb(false));
  document.getElementById('btn-pick-fastest-stream')?.addEventListener('click', () => probeStreamRoutesWeb(true));
  document.querySelectorAll('[data-stream-mode]').forEach((b) => {
    b.onclick = () => {
      const m = b.dataset.streamMode || 'AUTO_FASTEST';
      library.profile.streamMode = m;
      saveLibrary(true);
      showToast('Đã chuyển luồng nghe!');
      render();
    };
  });
  document.querySelectorAll('[data-search-scope]').forEach((b) => {
    b.onclick = () => {
      const next = b.dataset.searchScope || 'ALL';
      if (activeSearchScope() === next) return;
      library.profile.searchScope = next;
      saveLibrary(true);
      const lbl = next === 'YT_MUSIC' ? 'YT Music' : next === 'YOUTUBE' ? 'YouTube' : 'Tất cả (YT + YT Music)';
      showToast(`Nguồn nhạc: ${lbl}`);
      render();
      loadHomeFeed();
      if (ui.searchQuery.trim()) runSearch(ui.searchQuery);
    };
  });
  document.getElementById('btn-check-upd')?.addEventListener('click', () => checkWindowsUpdate(true));
  document.getElementById('btn-install-upd')?.addEventListener('click', runWindowsUpdateInstall);
  document.getElementById('btn-toggle-genres')?.addEventListener('click', () => { ui.genrePickerOpen = !ui.genrePickerOpen; render(); });
  document.querySelectorAll('[data-pickg]').forEach((b) => {
    b.onclick = () => {
      const cur = new Set(library.profile.selectedGenres || []);
      if (cur.has(b.dataset.pickg)) cur.delete(b.dataset.pickg); else cur.add(b.dataset.pickg);
      library.profile.selectedGenres = [...cur]; saveLibrary(true); render(); loadHomeFeed();
    };
  });
  document.getElementById('btn-clear-genres')?.addEventListener('click', () => { library.profile.selectedGenres = []; saveLibrary(true); render(); loadHomeFeed(); });
  document.getElementById('btn-recap')?.addEventListener('click', () => {
    ui.recapOpen = !ui.recapOpen;
    if (ui.recapOpen && !ui.recapPeriodInit) {
      const def = resolveDefaultRecapSelection(library.listenEvents || []);
      ui.recapPeriod = def.period;
      ui.recapYear = def.year;
      ui.recapPeriodInit = true;
    }
    render();
  });
  document.querySelectorAll('[data-rp]').forEach((b) => {
    b.onclick = () => {
      ui.recapPeriod = b.dataset.rp;
      ui.recapPeriodInit = true;
      render();
    };
  });
  document.querySelectorAll('[data-ry]').forEach((b) => {
    b.onclick = () => {
      ui.recapPeriod = 'year';
      ui.recapYear = Number(b.dataset.ry) || 2026;
      ui.recapPeriodInit = true;
      render();
    };
  });
  document.querySelectorAll('[data-recap-play-idx]').forEach((el) => {
    el.onclick = () => {
      const idx = Number(el.dataset.recapPlayIdx);
      const item = ui.recapData?.top?.[idx];
      if (!item) return;
      playTrack({ id: item.trackId, title: item.title, artist: item.artist, thumbUrl: item.thumbUrl, source: 'YOUTUBE' },
        (ui.recapData.top || []).map((s) => ({ id: s.trackId, title: s.title, artist: s.artist, thumbUrl: s.thumbUrl, source: 'YOUTUBE' })));
    };
  });
  document.getElementById('btn-open-recap-book')?.addEventListener('click', () => {
    ui.recapStoryOpen = true;
    ui.recapStoryPage = 0;
    ui.recapFlipDir = '';
    ui.recapVuIdx = null;
    ui.recapVinylSpin = true;
    ui.recapQuizTrackPick = null;
    ui.recapQuizHourPick = null;
    render();
  });
  document.getElementById('btn-save-recap-ticket')?.addEventListener('click', saveCurrentRecapTicketWeb);
  document.getElementById('recap-book-save-ticket')?.addEventListener('click', saveCurrentRecapTicketWeb);
  document.querySelectorAll('[data-open-saved-ticket]').forEach((el) => {
    el.onclick = () => {
      const tk = (library.savedRecapTickets || []).find((x) => x.id === el.dataset.openSavedTicket);
      if (tk) { ui.viewingSavedTicket = tk; render(); }
    };
  });
  document.getElementById('saved-ticket-close')?.addEventListener('click', () => { ui.viewingSavedTicket = null; render(); });
  document.getElementById('saved-ticket-backdrop')?.addEventListener('click', (e) => {
    if (e.target.id === 'saved-ticket-backdrop') { ui.viewingSavedTicket = null; render(); }
  });
  document.getElementById('saved-ticket-export-png')?.addEventListener('click', () => {
    const tk = ui.viewingSavedTicket;
    if (!tk) return;
    exportEditorialRecapPosterWeb(tk.userName, {
      editionYear: tk.editionYear,
      periodLabel: tk.periodLabel,
      totalSec: tk.totalSeconds,
      totalPlays: tk.totalPlays,
      activeDays: tk.activeDays,
      uniqueArtists: (tk.topArtists || []).length,
      peakHour: tk.peakHour,
      personaTitle: tk.personaTitle,
      artistRankLabel: tk.artistRankLabel,
      top: (tk.topTracks || []).map((title) => ({ title, artist: '', totalSec: 0 })),
      topArtists: (tk.topArtists || []).map((name) => ({ name })),
    });
  });
  document.querySelectorAll('[data-recap-quiz-track]').forEach((btn) => {
    btn.onclick = (e) => {
      e.stopPropagation();
      ui.recapQuizTrackPick = btn.dataset.recapQuizTrack;
      ui.recapFlipDir = '';
      render();
    };
  });
  document.getElementById('recap-quiz-track-skip')?.addEventListener('click', (e) => {
    e.stopPropagation();
    ui.recapQuizTrackPick = '__skip__';
    ui.recapFlipDir = '';
    render();
  });
  document.querySelectorAll('[data-recap-quiz-hour]').forEach((btn) => {
    btn.onclick = (e) => {
      e.stopPropagation();
      ui.recapQuizHourPick = Number(btn.dataset.recapQuizHour);
      ui.recapFlipDir = '';
      render();
    };
  });
  document.getElementById('recap-quiz-hour-skip')?.addEventListener('click', (e) => {
    e.stopPropagation();
    ui.recapQuizHourPick = -1;
    ui.recapFlipDir = '';
    render();
  });
  const flipRecapBook = (nextPage) => {
    const clamped = Math.max(0, Math.min(5, nextPage));
    if (clamped === ui.recapStoryPage) return;
    ui.recapFlipDir = clamped > ui.recapStoryPage ? 'next' : 'prev';
    ui.recapStoryPage = clamped;
    render();
  };
  document.getElementById('recap-book-close')?.addEventListener('click', () => { ui.recapStoryOpen = false; ui.recapFlipDir = ''; render(); });
  document.getElementById('recap-book-backdrop')?.addEventListener('click', (e) => {
    if (e.target.id === 'recap-book-backdrop') { ui.recapStoryOpen = false; ui.recapFlipDir = ''; render(); }
  });
  document.getElementById('recap-flip-prev')?.addEventListener('click', () => flipRecapBook((ui.recapStoryPage || 0) - 1));
  document.getElementById('recap-flip-next')?.addEventListener('click', () => flipRecapBook((ui.recapStoryPage || 0) + 1));
  document.querySelectorAll('[data-recap-dot]').forEach((btn) => {
    btn.onclick = () => flipRecapBook(Number(btn.dataset.recapDot));
  });
  document.querySelectorAll('[data-recap-vu]').forEach((col) => {
    col.onclick = (e) => {
      e.stopPropagation();
      ui.recapVuIdx = Number(col.dataset.recapVu);
      ui.recapFlipDir = '';
      render();
    };
  });
  document.getElementById('recap-turntable-stage')?.addEventListener('click', (e) => {
    e.stopPropagation();
    ui.recapVinylSpin = !ui.recapVinylSpin;
    ui.recapFlipDir = '';
    render();
  });
  document.getElementById('recap-book-play-top')?.addEventListener('click', () => {
    const top = ui.recapData?.top?.[0];
    if (!top) return;
    playTrack({ id: top.trackId, title: top.title, artist: top.artist, thumbUrl: top.thumbUrl, source: 'YOUTUBE' });
  });
  document.getElementById('recap-book-share-png')?.addEventListener('click', () => {
    if (ui.recapData) exportEditorialRecapPosterWeb(library.profile?.name, ui.recapData);
  });
  const bookStage = document.getElementById('recap-book-stage');
  if (bookStage) {
    let startX = null;
    bookStage.onpointerdown = (e) => {
      if (e.target.closest('button')) return;
      startX = e.clientX;
    };
    bookStage.onpointerup = (e) => {
      if (startX == null) return;
      const dx = e.clientX - startX;
      startX = null;
      if (Math.abs(dx) >= 42) {
        flipRecapBook((ui.recapStoryPage || 0) + (dx < 0 ? 1 : -1));
      }
    };
  }
  document.getElementById('btn-sync')?.addEventListener('click', () => pullAndSyncCloud());
  document.getElementById('btn-out')?.addEventListener('click', () => { if (confirm('Đăng xuất khỏi tài khoản Google? Bạn có thể đăng nhập lại bất cứ lúc nào.')) signOut(false); });
  document.getElementById('btn-out-all')?.addEventListener('click', () => { if (confirm('Đăng xuất tất cả thiết bị?')) signOut(true); });
  document.getElementById('btn-prof-gg')?.addEventListener('click', startGoogleLogin);
  document.querySelectorAll('[data-gg-login]').forEach((b) => { if (b.id !== 'btn-prof-gg') b.onclick = startGoogleLogin; });
  document.getElementById('btn-disliked')?.addEventListener('click', () => { ui.dislikedOpen = !ui.dislikedOpen; render(); });
  document.querySelectorAll('[data-undis]').forEach((b) => { b.onclick = () => { library.disliked.splice(Number(b.dataset.undis), 1); saveLibrary(true); render(); }; });
  document.getElementById('btn-export')?.addEventListener('click', () => {
    const a = document.createElement('a');
    a.href = URL.createObjectURL(new Blob([JSON.stringify(library, null, 2)], { type: 'application/json' }));
    a.download = `tecymisut-backup-${new Date().toISOString().slice(0, 10)}.json`;
    a.click();
  });
  document.getElementById('inp-import')?.addEventListener('change', async (e) => {
    const f = e.target.files?.[0];
    if (!f) return;
    try {
      const parsed = JSON.parse(await f.text());
      library = { ...defaultLibrary(), ...parsed, profile: { ...defaultProfile(), ...(parsed.profile || {}) } };
      saveLibrary(true); showToast('Đã khôi phục sao lưu!'); render(); loadHomeFeed();
    } catch { alert('Tệp JSON không hợp lệ'); }
  });
  document.getElementById('btn-pin-toggle')?.addEventListener('click', async () => {
    if (hasPin(accountKey)) {
      const cur = prompt('Nhập mã PIN hiện tại để tắt:');
      if (!cur) return;
      const r = await verifyAccountPin(cur);
      if (r.ok) { clearAccountPin(); showToast('Đã tắt khoá PIN'); render(); } else alert(r.msg);
    } else {
      const p = prompt('Đặt mã PIN mới (4–6 chữ số):');
      if (!p || !/^\d{4,6}$/.test(p)) { alert('PIN phải gồm 4–6 chữ số'); return; }
      await setAccountPin(p); showToast('Đã bật khoá PIN'); render();
    }
  });

  // Desktop Player Bar & Full Sheet (Container Transform morph 1:1 từ Mini-Player lên Full-Player)
  const lowSpecMode = Boolean(library.profile?.lowSpecMode);
  const mountSheetForMorph = () => {
    if (!player.track || document.getElementById('player-sheet')) return;
    const liked = new Set(library.liked.map((t) => t.id)).has(player.track.id);
    sheetJustOpened = false;
    document.getElementById('app')?.insertAdjacentHTML('beforeend', renderPlayerSheet(liked));
  };
  const onSheetSettledOpen = () => {
    sheetJustOpened = false;
    if (!ui.playerOpen) {
      ui.playerOpen = true;
      render();
    }
  };
  const onSheetSettledClose = () => {
    controlsHovered = false;
    clearTimeout(zenIdleTimer);
    ui.playerOpen = false;
    ui.zenHidden = false;
    render();
  };
  const openSheet = () => {
    if (!player.track) return;
    if (lowSpecMode) {
      sheetJustOpened = true;
      ui.playerOpen = true;
      render();
      return;
    }
    openPlayerSheetMorph({
      mountSheet: mountSheetForMorph,
      onSettledOpen: onSheetSettledOpen,
      onSettledClose: onSheetSettledClose,
      lowSpec: lowSpecMode,
    });
  };
  const closeSheetSmooth = () => {
    controlsHovered = false;
    clearTimeout(zenIdleTimer);
    closePlayerSheetMorph({
      onSettledOpen: onSheetSettledOpen,
      onSettledClose: onSheetSettledClose,
      lowSpec: lowSpecMode,
    });
  };
  const closeQueueSmooth = () => {
    const el = document.getElementById('q-backdrop');
    if (el && !el.classList.contains('closing')) {
      el.classList.add('closing');
      setTimeout(() => { ui.queueOpen = false; render(); }, 220);
    } else { ui.queueOpen = false; render(); }
  };
  const cycleRepeat = () => {
    player.repeat = player.repeat === 'OFF' ? 'ALL' : player.repeat === 'ALL' ? 'ONE' : 'OFF';
    savePlaybackState(true);
    showToast(player.repeat === 'ONE' ? 'Lặp lại 1 bài' : player.repeat === 'ALL' ? 'Lặp toàn bộ danh sách' : 'Tắt lặp lại');
    renderMiniAndControls();
  };
  document.getElementById('desk-open')?.addEventListener('click', openSheet);
  document.getElementById('desk-open-txt')?.addEventListener('click', openSheet);
  document.getElementById('desk-lyrics')?.addEventListener('click', openSheet);
  document.getElementById('desk-like')?.addEventListener('click', () => player.track && toggleLike(player.track));
  document.getElementById('desk-play')?.addEventListener('click', togglePlay);
  document.getElementById('desk-prev')?.addEventListener('click', prevTrack);
  document.getElementById('desk-next')?.addEventListener('click', () => nextTrack(false));
  document.getElementById('desk-shuf')?.addEventListener('click', toggleShuffleMode);
  document.getElementById('desk-rep')?.addEventListener('click', cycleRepeat);
  document.getElementById('desk-seek')?.addEventListener('change', (e) => seekToMs(Number(e.target.value)));
  document.getElementById('desk-vol')?.addEventListener('input', (e) => setVolume(Number(e.target.value)));
  document.getElementById('desk-mute')?.addEventListener('click', () => setVolume(player.volume > 0 ? 0 : (player.prevVolume || 80)));
  document.getElementById('desk-queue')?.addEventListener('click', () => { ui.queueOpen = !ui.queueOpen; render(); });
  document.getElementById('desk-fullscreen')?.addEventListener('click', () => toggleFullscreen());
  document.getElementById('sheet-fullscreen')?.addEventListener('click', () => toggleFullscreen());
  document.getElementById('sheet-lyrics-color-btn')?.addEventListener('click', () => { ui.lyricsColorOpen = !ui.lyricsColorOpen; render(); });
  document.querySelectorAll('[data-lyric-color]').forEach((b) => {
    b.onclick = () => {
      ui.lyricsColorOpen = false;
      setLyricsColorHex(Number(b.dataset.lyricColor));
    };
  });
  document.getElementById('set-lyrics-color-custom')?.addEventListener('change', (e) => setLyricsColorHex(e.target.value));
  document.getElementById('sheet-lyrics-color-custom')?.addEventListener('change', (e) => setLyricsColorHex(e.target.value));
  document.getElementById('desk-spd')?.addEventListener('click', () => {
    const spds = [0.75, 1.0, 1.15, 1.25, 1.5];
    const next = spds[(spds.indexOf(Number(library.profile.playbackSpeed || 1)) + 1) % spds.length];
    library.profile.playbackSpeed = next; saveLibrary(true); showToast(`Tốc độ ${next}x`); render();
  });

  const miniOpenEl = document.getElementById('mini-open');
  if (miniOpenEl) {
    bindMiniPlayerMorphGesture({
      miniEl: miniOpenEl,
      mountSheet: mountSheetForMorph,
      onSettledOpen: onSheetSettledOpen,
      onSettledClose: onSheetSettledClose,
      lowSpec: lowSpecMode,
    });
    miniOpenEl.addEventListener('click', (e) => {
      if (miniOpenEl.dataset.suppressClick === '1' || e.target.closest('button')) return;
      openSheet();
    });
  }
  document.getElementById('mini-play')?.addEventListener('click', (e) => { e.stopPropagation(); togglePlay(); });
  document.getElementById('mini-next')?.addEventListener('click', (e) => { e.stopPropagation(); nextTrack(false); });

  const sheetEl = document.getElementById('player-sheet');
  if (sheetEl) {
    sheetEl.addEventListener('mousemove', resetZenTimer);
    sheetEl.addEventListener('mousedown', resetZenTimer);
    sheetEl.querySelectorAll('.sheet-top, .sheet-controls').forEach((bar) => {
      bar.addEventListener('mouseenter', () => { controlsHovered = true; clearTimeout(zenIdleTimer); });
      bar.addEventListener('mouseleave', () => { controlsHovered = false; resetZenTimer(); });
    });
    // Cử chỉ vuốt bám tay 1:1 cho Web/Desktop (kéo xuống thu gọn morph mượt về Mini-Player, vuốt ngang đĩa chuyển bài)
    if (!lowSpecMode) {
      bindFullSheetMorphDismiss({
        sheetEl,
        onSettledOpen: onSheetSettledOpen,
        onSettledClose: onSheetSettledClose,
        lowSpec: lowSpecMode,
      });
      const vinylPane = sheetEl.querySelector('.vinyl-pane');
      if (vinylPane) {
        let startX = 0; let swiping = false; let dx = 0; let pidX = null;
        const finishSwipeX = (ev) => {
          if (!swiping) return;
          swiping = false;
          if (pidX != null) { try { vinylPane.releasePointerCapture(pidX); } catch {} pidX = null; }
          const finalDx = dx; dx = 0;
          vinylPane.style.transition = 'transform 0.38s cubic-bezier(0.34,1.56,0.64,1)';
          vinylPane.style.transform = '';
          if (ev?.type === 'pointerup') {
            if (finalDx < -85) nextTrack(false);
            else if (finalDx > 85) prevTrack();
          }
        };
        vinylPane.addEventListener('pointerdown', (ev) => {
          if (ev.button !== 0 || ev.target.closest('button, input')) return;
          startX = ev.clientX; swiping = true; dx = 0; pidX = ev.pointerId;
          try { vinylPane.setPointerCapture(ev.pointerId); } catch {}
        });
        vinylPane.addEventListener('pointermove', (ev) => {
          if (!swiping) return;
          const rawDx = ev.clientX - startX;
          if (Math.abs(rawDx) <= 6) return;
          dx = Math.max(-220, Math.min(220, rawDx * 0.85));
          vinylPane.style.transition = 'none';
          vinylPane.style.transform = `translateX(${dx}px) rotate(${(dx / 32).toFixed(2)}deg)`;
        });
        vinylPane.addEventListener('pointerup', finishSwipeX);
        vinylPane.addEventListener('pointercancel', finishSwipeX);
      }
    }
  }
  document.getElementById('sheet-close')?.addEventListener('click', closeSheetSmooth);
  document.getElementById('toggle-lyrics')?.addEventListener('click', () => { ui.lyricsMode = !ui.lyricsMode; render(); });
  document.getElementById('sheet-swap')?.addEventListener('click', () => { library.profile.landscapeLyricsOnLeft = !library.profile.landscapeLyricsOnLeft; saveLibrary(true); render(); });
  document.getElementById('sheet-lyrics-style')?.addEventListener('click', () => {
    const order = ['CLASSIC', 'FULL_LINE', 'CODING'];
    const nextIdx = (order.indexOf(library.profile.lyricsStyle || 'CLASSIC') + 1) % order.length;
    library.profile.lyricsStyle = order[nextIdx];
    lastCodingTypedKey = '';
    player.activeLine = -1;
    if (window.innerWidth < 820) ui.lyricsMode = true;
    saveLibrary(true);
    render();
  });
  document.getElementById('sheet-vinyl')?.addEventListener('click', () => { library.profile.vinylMode = !library.profile.vinylMode; saveLibrary(true); render(); });
  document.getElementById('sheet-zen')?.addEventListener('click', (e) => {
    e.stopPropagation();
    controlsHovered = false;
    zenSuppressUntil = Date.now() + 600;
    clearTimeout(zenIdleTimer);
    ui.zenHidden = true;
    document.getElementById('player-sheet')?.classList.add('zen-hidden');
  });
  document.getElementById('lyr-minus')?.addEventListener('click', () => { setTrackLyricOffsetMs(getTrackLyricOffsetMs() - 250); render(); });
  document.getElementById('lyr-reset')?.addEventListener('click', () => { if (getTrackLyricOffsetMs() !== 0) { setTrackLyricOffsetMs(0); render(); } });
  document.getElementById('lyr-plus')?.addEventListener('click', () => { setTrackLyricOffsetMs(getTrackLyricOffsetMs() + 250); render(); });
  document.getElementById('lyr-ver')?.addEventListener('click', cycleLyricsVersion);
  document.getElementById('sheet-sleep')?.addEventListener('click', () => {
    const pick = prompt('Hẹn giờ tắt nhạc:\n0 = Tắt hẹn giờ\n-1 = Hết bài này\nHoặc nhập số phút (15, 30, 45, 60):', '30');
    if (pick !== null && !Number.isNaN(Number(pick.trim()))) setSleepTimer(Number(pick.trim()));
  });
  document.getElementById('sheet-queue')?.addEventListener('click', () => { ui.queueOpen = true; render(); });
  document.getElementById('sheet-export')?.addEventListener('click', () => {
    if (ui.exportRecording) { stopVideoExport(); return; }
    ui.exportClipStartSec = Math.floor((player.posMs || 0) / 1000);
    clampExportSegment();
    previewPosMs = ui.exportClipStartSec * 1000;
    ui.exportPreviewing = false;
    ui.exportModalOpen = true;
    render();
  });
  const closeExportModal = () => { stopExportPreview(); ui.exportModalOpen = false; render(); };
  document.getElementById('exp-close')?.addEventListener('click', closeExportModal);
  document.getElementById('exp-backdrop')?.addEventListener('click', (e) => { if (e.target.id === 'exp-backdrop') closeExportModal(); });
  document.querySelectorAll('[data-eratio]').forEach((b) => {
    b.onclick = () => { ui.exportRatio = b.dataset.eratio; render(); };
  });
  document.getElementById('exp-preview-btn')?.addEventListener('click', () => {
    ui.exportPreviewing = !ui.exportPreviewing;
    if (ui.exportPreviewing) {
      previewPosMs = ui.exportClipStartSec * 1000;
      seekToMs(previewPosMs);
      if (!player.playing) togglePlay();
    } else {
      stopExportPreview();
      if (player.playing) togglePlay();
    }
    render();
  });
  const syncTrimUi = () => {
    clampExportSegment();
    const total = getTrackTotalSec();
    const maxStart = Math.max(0, total - ui.exportClipDurSec);
    const sEl = document.getElementById('exp-start');
    const dEl = document.getElementById('exp-dur');
    if (sEl) { sEl.max = maxStart; sEl.value = ui.exportClipStartSec; sEl.style.setProperty('--pct', `${maxStart > 0 ? (ui.exportClipStartSec / maxStart) * 100 : 0}%`); }
    if (dEl) { dEl.value = ui.exportClipDurSec; dEl.style.setProperty('--pct', `${((ui.exportClipDurSec - 3) / 27) * 100}%`); }
    const endSec = ui.exportClipStartSec + ui.exportClipDurSec;
    const rl = document.getElementById('exp-range-lbl');
    if (rl) rl.textContent = `${fmtDur(ui.exportClipStartSec)} → ${fmtDur(endSec)} (${ui.exportClipDurSec}s)`;
    const sl = document.getElementById('exp-start-lbl');
    if (sl) sl.textContent = fmtDur(ui.exportClipStartSec);
    const dl = document.getElementById('exp-dur-lbl');
    if (dl) dl.textContent = `${ui.exportClipDurSec} giây`;
    const vb = document.getElementById('exp-vid');
    if (vb && !ui.exportBusy) vb.innerHTML = `${ico('video', 15)}<span>Xuất Video ${ui.exportClipDurSec}s (1080p)</span>`;
    const cl = document.getElementById('exp-cue-lbl');
    const cue = lyricAtSec(ui.exportClipStartSec);
    if (cl && cue) cl.textContent = `♪ ${cue}`;
    previewPosMs = ui.exportClipStartSec * 1000;
    if (ui.exportPreviewing) seekToMs(previewPosMs);
    renderExportPreviewLoop();
  };
  document.getElementById('exp-start')?.addEventListener('input', (e) => {
    ui.exportClipStartSec = Number(e.target.value);
    syncTrimUi();
  });
  document.getElementById('exp-dur')?.addEventListener('input', (e) => {
    ui.exportClipDurSec = Number(e.target.value);
    syncTrimUi();
  });
  document.getElementById('exp-png')?.addEventListener('click', exportSnapshotPng);
  document.getElementById('exp-vid')?.addEventListener('click', startVideoExport);
  document.getElementById('rec-stop-btn')?.addEventListener('click', stopVideoExport);
  document.getElementById('full-play')?.addEventListener('click', (e) => { e.stopPropagation(); togglePlay(); });
  document.getElementById('full-prev')?.addEventListener('click', prevTrack);
  document.getElementById('full-next')?.addEventListener('click', () => nextTrack(false));
  document.getElementById('full-shuf')?.addEventListener('click', toggleShuffleMode);
  document.getElementById('full-rep')?.addEventListener('click', cycleRepeat);
  document.getElementById('full-like')?.addEventListener('click', () => player.track && toggleLike(player.track));
  document.getElementById('full-dis')?.addEventListener('click', () => player.track && dislikeTrack(player.track));
  document.getElementById('full-addpl')?.addEventListener('click', () => player.track && addTrackToPlaylist(player.track));
  document.getElementById('full-seek')?.addEventListener('change', (e) => seekToMs(Number(e.target.value)));
  document.querySelectorAll('.lyric-line[data-seek], .code-line[data-seek]').forEach((el) => { el.onclick = () => { const ms = Number(el.dataset.seek); if (ms >= 0) seekToMs(ms); }; });

  // Queue drawer
  document.getElementById('q-backdrop')?.addEventListener('click', (e) => { if (e.target.id === 'q-backdrop') closeQueueSmooth(); });
  document.getElementById('q-close')?.addEventListener('click', closeQueueSmooth);
  document.querySelectorAll('[data-qidx]').forEach((el) => { el.onclick = () => { const t = player.queue[Number(el.dataset.qidx)]; if (t) playTrack(t, player.queue); }; });
  document.querySelectorAll('[data-qmove]').forEach((b) => {
    b.onclick = (e) => {
      e.stopPropagation();
      const [from, to] = String(b.dataset.qmove || '').split(':').map(Number);
      if (Number.isFinite(from) && Number.isFinite(to)) moveQueueItem(from, to);
    };
  });
  document.querySelectorAll('[data-qrm]').forEach((b) => {
    b.onclick = (e) => {
      e.stopPropagation();
      const idx = Number(b.dataset.qrm);
      if (Number.isFinite(idx)) removeQueueItem(idx);
    };
  });

  // What's New modal (once per release)
  const dismissWhatsNew = () => {
    localStorage.setItem('tecymisut_seen_whats_new', WEB_WHATS_NEW.sig);
    ui.whatsNewOpen = false;
    render();
  };
  document.getElementById('wn-ok')?.addEventListener('click', dismissWhatsNew);
  document.getElementById('wn-close')?.addEventListener('click', dismissWhatsNew);
  document.getElementById('wn-backdrop')?.addEventListener('click', (e) => {
    if (e.target.id === 'wn-backdrop') dismissWhatsNew();
  });

  // Update modal
  document.getElementById('upd-go')?.addEventListener('click', runWindowsUpdateInstall);
  document.getElementById('upd-later')?.addEventListener('click', () => { ui.updateModalOpen = false; render(); });
  document.getElementById('upd-today')?.addEventListener('click', () => {
    const today = new Date().toISOString().slice(0, 10);
    const tag = ui.desktopUpdate?.tag || '';
    localStorage.setItem('tecymisut_win_upd_hide', tag ? `${today}:${tag}` : today);
    ui.updateModalOpen = false; render();
  });

  const pagerViewport = document.getElementById('core-pager-viewport');
  if (pagerViewport && !library.profile?.lowSpecMode) {
    let swipePid = null;
    let swipeStartX = 0;
    let swipeStartY = 0;
    let swipeBaseIdx = 0;
    let swipeLocked = false;
    let swipeCanceled = false;
    let swipeLastSlot = 0;
    pagerViewport.addEventListener('pointerdown', (ev) => {
      if (ev.pointerType !== 'touch' || ev.target.closest('.h-scroll, .sp-radio-row, input, textarea, select')) return;
      swipePid = ev.pointerId;
      swipeStartX = ev.clientX;
      swipeStartY = ev.clientY;
      swipeBaseIdx = Math.max(0, CORE_PAGER_TABS.indexOf(ui.tab));
      swipeLocked = false;
      swipeCanceled = false;
      swipeLastSlot = swipeBaseIdx;
    }, { passive: true });
    pagerViewport.addEventListener('pointermove', (ev) => {
      if (swipePid === null || ev.pointerId !== swipePid || swipeCanceled) return;
      const dx = ev.clientX - swipeStartX;
      const dy = ev.clientY - swipeStartY;
      if (!swipeLocked) {
        if (Math.abs(dy) > 12 && Math.abs(dy) >= Math.abs(dx)) { swipeCanceled = true; return; }
        if (Math.abs(dx) < 16 || Math.abs(dx) < Math.abs(dy) * 1.3) return;
        swipeLocked = true;
      }
      const w = Math.max(1, pagerViewport.clientWidth);
      swipeLastSlot = Math.max(0, Math.min(CORE_PAGER_TABS.length - 1, swipeBaseIdx - dx / w));
      scrubCorePager(swipeLastSlot, true);
    }, { passive: true });
    const endViewportSwipe = (ev) => {
      if (swipePid === null || ev.pointerId !== swipePid) return;
      const wasLocked = swipeLocked;
      swipePid = null;
      swipeLocked = false;
      swipeCanceled = false;
      if (!wasLocked) return;
      scrubCorePager(null, false);
      const targetIdx = Math.max(0, Math.min(CORE_PAGER_TABS.length - 1, Math.round(swipeLastSlot)));
      switchTab(CORE_PAGER_TABS[targetIdx]);
    };
    pagerViewport.addEventListener('pointerup', endViewportSwipe, { passive: true });
    pagerViewport.addEventListener('pointercancel', endViewportSwipe, { passive: true });
  }

  bindCosmeticsAndSocialEvents();
}

// ---- v1.2.31 Cosmetics, Shop, Quests, Friends, Leaderboard, Community & Live Public Profile Actions ----
async function loadFriendsData() {
  const s = authState.session;
  if (!s) return;
  try {
    const [friends, pMap, suggested] = await Promise.all([
      fetchFriends(s),
      fetchPublicProfileMap(150),
      fetchSuggestedUsers(s, 12),
    ]);
    ui.friendsList = friends;
    ui.socialProfileMap = pMap;
    const exist = new Set(friends.map((x) => x.userId));
    ui.suggestedUsers = suggested.filter((u) => !exist.has(u.userId));
    if (ui.activeChatFriend) {
      ui.chatMessages = await fetchMusicChat(s, ui.activeChatFriend.userId);
    }
    render();
  } catch {}
}

async function loadLeaderboardData() {
  ui.lbLoading = true;
  render();
  try {
    const s = authState.session;
    if (s) syncSocialIdentityNow();
    const [remote, pMap, friends] = await Promise.all([
      fetchListeningLeaderboard(ui.lbTab || 'MONTH', 50),
      fetchPublicProfileMap(150),
      s ? fetchFriends(s) : Promise.resolve([]),
    ]);
    ui.socialProfileMap = pMap;
    ui.friendsList = friends;
    const curMonth = `${new Date().getFullYear()}-${String(new Date().getMonth() + 1).padStart(2, '0')}`;
    const byId = new Map();
    for (const r of remote) {
      const sc = pMap[r.userId];
      const mSec = r.monthKey === curMonth ? Number(r.monthSeconds || 0) : 0;
      const mPlays = (mSec > 0 && sc?.monthKey === curMonth) ? Math.max(0, Number(sc?.monthPlays || 0)) : 0;
      byId.set(r.userId, {
        ...r,
        monthSeconds: mSec,
        monthPlays: mPlays,
        displayName: sc?.displayName || r.displayName,
        avatarUrl: sc?.avatarUrl || r.avatarUrl,
        avatarFrame: sc?.avatarFrame || 'NONE',
        nameEffect: sc?.nameEffect || 'DEFAULT',
        nameFont: sc?.nameFont || 'DEFAULT',
        profileCardEffect: sc?.profileCardEffect || 'NONE',
        titleId: sc?.titleId || null,
        cardColorHex: sc?.cardColorHex || 0xFF142E27,
        nowPlaying: sc?.nowPlaying || null,
      });
    }
    if (s) {
      const own = buildOwnShowcasePayload();
      const prev = byId.get(s.userId);
      const mergedMonthSec = Math.max(prev?.monthSeconds || 0, own.monthSeconds);
      byId.set(s.userId, {
        userId: s.userId,
        friendCode: own.friendCode,
        displayName: own.displayName,
        avatarUrl: own.avatarUrl,
        totalSeconds: Math.max(prev?.totalSeconds || 0, own.totalSeconds),
        monthSeconds: mergedMonthSec,
        totalPlays: Math.max(prev?.totalPlays || 0, own.totalPlays),
        monthPlays: mergedMonthSec > 0 ? Math.max(prev?.monthPlays || 0, own.monthPlays || 0) : 0,
        topArtist: own.topArtists[0]?.artist || prev?.topArtist || null,
        avatarFrame: own.avatarFrame,
        nameEffect: own.nameEffect,
        nameFont: own.nameFont,
        profileCardEffect: own.profileCardEffect,
        titleId: own.titleId,
        cardColorHex: own.cardColorHex,
        nowPlaying: own.nowPlaying,
      });
    }
    const accepted = new Set(friends.filter((f) => f.status === 'accepted').map((f) => f.userId));
    if (s) accepted.add(s.userId);
    let rows = [...byId.values()];
    if (ui.lbTab === 'FRIENDS') rows = rows.filter((x) => accepted.has(x.userId));
    rows.sort((a, b) => (
      ui.lbTab === 'MONTH'
        ? ((b.monthSeconds - a.monthSeconds) || ((b.monthPlays || 0) - (a.monthPlays || 0)))
        : ((b.totalSeconds - a.totalSeconds) || ((b.totalPlays || 0) - (a.totalPlays || 0)))
    ));
    ui.lbRows = rows;
  } catch {} finally {
    ui.lbLoading = false;
    render();
  }
}

async function loadCommunityData() {
  ui.commLoading = true;
  render();
  try {
    ui.commTracks = await fetchCommunityTracks(null, 50);
  } catch {} finally {
    ui.commLoading = false;
    render();
  }
}

async function openPublicProfileById(userId) {
  if (!userId) return;
  const cached = ui.socialProfileMap?.[userId] || (userId === authState.session?.userId ? buildOwnShowcasePayload() : null);
  const lbMatch = (ui.lbRows || []).find((x) => x.userId === userId);
  const frMatch = (ui.friendsList || []).find((x) => x.userId === userId)
    || (ui.suggestedUsers || []).find((x) => x.userId === userId)
    || (ui.friendSearchResults || []).find((x) => x.userId === userId);
  ui.viewingProfile = cached || {
    userId,
    friendCode: lbMatch?.friendCode || frMatch?.friendCode || friendCodeOf(userId),
    displayName: lbMatch?.displayName || frMatch?.displayName || 'Member',
    avatarUrl: lbMatch?.avatarUrl || frMatch?.avatarUrl || null,
    cardColorHex: lbMatch?.cardColorHex || 0xFF142E27,
    avatarFrame: lbMatch?.avatarFrame || 'NONE',
    nameEffect: lbMatch?.nameEffect || 'DEFAULT',
    nameFont: lbMatch?.nameFont || 'DEFAULT',
    profileCardEffect: lbMatch?.profileCardEffect || 'NONE',
    titleId: lbMatch?.titleId || null,
    totalSeconds: lbMatch?.totalSeconds || 0,
    monthSeconds: lbMatch?.monthSeconds || 0,
    totalPlays: lbMatch?.totalPlays || 0,
    topTracks: [],
    topArtists: [],
    nowPlaying: lbMatch?.nowPlaying || null,
  };
  ui.pubFlexNonce += 1;
  ui.loadingProfile = true;
  ui.viewingLikeCount = 0;
  ui.viewingLikedByMe = (library.profile.economy?.likedProfileIds || []).includes(userId);
  render();
  try {
    const [fresh, likes] = await Promise.all([
      userId === authState.session?.userId ? Promise.resolve(buildOwnShowcasePayload()) : fetchPublicProfile(userId, lbMatch || frMatch || {}),
      fetchProfileLikes(userId, authState.session?.userId),
    ]);
    if (ui.viewingProfile?.userId === userId) {
      ui.viewingProfile = fresh;
      ui.viewingLikeCount = likes.count;
      ui.viewingLikedByMe = likes.liked || (library.profile.economy?.likedProfileIds || []).includes(userId);
    }
  } catch {} finally {
    ui.loadingProfile = false;
    render();
  }
}

async function compressAndUploadAvatar(file) {
  if (!file) return;
  try {
    const img = await new Promise((res, rej) => {
      const i = new Image();
      i.onload = () => res(i);
      i.onerror = rej;
      i.src = URL.createObjectURL(file);
    });
    const sz = 360;
    const c = document.createElement('canvas');
    c.width = sz; c.height = sz;
    const ctx = c.getContext('2d');
    const sc = Math.max(sz / img.width, sz / img.height);
    ctx.drawImage(img, (sz - img.width * sc) / 2, (sz - img.height * sc) / 2, img.width * sc, img.height * sc);
    const blob = await new Promise((res) => c.toBlob(res, 'image/jpeg', 0.86));
    let url = null;
    if (authState.session && blob) url = await uploadProfileAvatar(authState.session.userId, blob);
    if (!url) url = c.toDataURL('image/jpeg', 0.82);
    library.profile.avatarPath = url;
    library.profile.profileUpdatedAtMs = Date.now();
    saveLibrary(true);
    syncSocialIdentityNow();
    showToast('Đã cập nhật ảnh đại diện!');
    render();
  } catch {
    showToast('Không xử lý được ảnh đại diện');
  }
}

function bindCosmeticsAndSocialEvents() {
  const eco = library.profile.economy || (library.profile.economy = defaultEconomy());
  const touchProfile = () => { library.profile.profileUpdatedAtMs = Date.now(); saveLibrary(true); render(); };
  const touchEco = () => { eco.updatedAtMs = Date.now(); library.profile.profileUpdatedAtMs = Date.now(); saveLibrary(true); render(); };

  // Profile Hub navigation
  document.getElementById('prof-open-store')?.addEventListener('click', () => switchTab('shop'));
  document.getElementById('prof-open-store-2')?.addEventListener('click', () => switchTab('shop'));
  document.getElementById('prof-open-cust')?.addEventListener('click', () => { ui.custTab = 'frames'; switchTab('customize'); });
  document.getElementById('prof-edit-banner')?.addEventListener('click', () => { ui.custTab = 'banners'; switchTab('customize'); });
  document.getElementById('prof-open-xmas')?.addEventListener('click', () => switchTab('xmas'));
  document.getElementById('home-open-xmas')?.addEventListener('click', () => switchTab('xmas'));
  document.getElementById('prof-open-xmas-pill')?.addEventListener('click', () => switchTab('xmas'));
  document.getElementById('menu-xmas')?.addEventListener('click', () => switchTab('xmas'));
  document.getElementById('goto-xmas-from-cust')?.addEventListener('click', () => { ui.xmasTab = 'shop'; switchTab('xmas'); });
  document.getElementById('prof-open-gacha')?.addEventListener('click', () => { ui.xmasTab = 'gacha'; switchTab('xmas'); });
  document.getElementById('menu-name-gacha')?.addEventListener('click', () => { ui.xmasTab = 'gacha'; switchTab('xmas'); });
  document.getElementById('ach-open-showcase')?.addEventListener('click', () => switchTab('rank'));
  document.querySelectorAll('[data-own-ranked]').forEach((el) => {
    el.onclick = () => {
      const secMap = new Map();
      const metaMap = new Map();
      for (const tk of [...(library.recent || []), ...(library.liked || [])]) {
        if (tk?.id && !metaMap.has(tk.id)) metaMap.set(tk.id, tk);
      }
      for (const ev of (library.listenEvents || [])) {
        if (!ev?.trackId) continue;
        secMap.set(ev.trackId, (secMap.get(ev.trackId) || 0) + Math.max(0, Number(ev.listenedSec || 0)));
        if (!metaMap.has(ev.trackId)) {
          metaMap.set(ev.trackId, { id: ev.trackId, title: ev.title || 'Track', artist: ev.artist || '', thumbUrl: ev.thumbUrl || null, source: 'YOUTUBE' });
        }
      }
      const list = [...secMap.entries()]
        .filter(([, s]) => getTrackMasteryTier(s) != null)
        .sort((a, b) => b[1] - a[1])
        .map(([tid]) => metaMap.get(tid))
        .filter(Boolean);
      const tk = list[Number(el.dataset.ownRanked)];
      if (tk) playTrack(tk, list);
    };
  });
  document.querySelectorAll('[data-achtab]').forEach((b) => { b.onclick = () => { ui.profAchTab = b.dataset.achtab; render(); }; });
  document.getElementById('prof-avatar-edit')?.addEventListener('click', () => { ui.custTab = 'info'; switchTab('customize'); });
  document.getElementById('prof-toggle-settings')?.addEventListener('click', () => { ui.settingsOpen = !ui.settingsOpen; render(); });
  document.getElementById('prof-open-np')?.addEventListener('click', () => { if (player.track) { sheetJustOpened = true; ui.playerOpen = true; render(); } });
  document.getElementById('hub-quests')?.addEventListener('click', () => switchTab('quests'));
  document.getElementById('hub-titles')?.addEventListener('click', () => { ui.custTab = 'titles'; switchTab('customize'); });
  document.getElementById('hub-friends')?.addEventListener('click', () => switchTab('friends'));
  document.getElementById('hub-lb')?.addEventListener('click', () => switchTab('leaderboard'));
  document.getElementById('menu-community')?.addEventListener('click', () => switchTab('community'));
  document.getElementById('menu-audiolab')?.addEventListener('click', () => switchTab('audiolab'));
  document.getElementById('set-lang-vi')?.addEventListener('click', () => { library.profile.language = 'VI'; touchProfile(); });
  document.getElementById('set-lang-en')?.addEventListener('click', () => { library.profile.language = 'EN'; touchProfile(); });

  // Back buttons
  for (const id of ['shop-back', 'cust-back', 'quests-back', 'fr-back', 'lb-back', 'comm-back', 'xmas-back', 'ngacha-back']) {
    document.getElementById(id)?.addEventListener('click', () => { stopSnowballMiniGame(); stopGumballMachineCanvas(); switchTab('profile'); });
  }

  // Christmas 2026 Event handlers
  document.querySelectorAll('[data-xmastab]').forEach((b) => {
    b.onclick = () => { stopSnowballMiniGame(); stopGumballMachineCanvas(); ui.xmasTab = b.dataset.xmastab; render(); };
  });
  const gumballCanvas = document.getElementById('gumball-machine-canvas');
  if (gumballCanvas) mountGumballMachineCanvas(gumballCanvas);
  else stopGumballMachineCanvas();
  document.getElementById('xmas-start-game')?.addEventListener('click', () => {
    const tix = Number(eco.eventTickets ?? 2);
    if (tix < 1) { showToast('Hết Vé sự kiện — làm nhiệm vụ để nhận thêm!'); return; }
    eco.eventTickets = tix - 1;
    eco.eventGamesPlayed = Number(eco.eventGamesPlayed || 0) + 1;
    eco.updatedAtMs = Date.now();
    saveLibrary(false);
    const overlay = document.getElementById('xmas-game-overlay');
    if (overlay) overlay.classList.add('hidden');
    const canvas = document.getElementById('xmas-game-canvas');
    const timeEl = document.getElementById('xmas-g-time');
    const scoreEl = document.getElementById('xmas-g-score');
    const comboEl = document.getElementById('xmas-g-combo');
    startSnowballMiniGame({
      canvas,
      onHud: ({ timeLeft, score, combo, comboLabel }) => {
        if (timeEl) timeEl.textContent = `${timeLeft}s`;
        if (scoreEl) scoreEl.textContent = `${score} Lì Xì`;
        if (comboEl) comboEl.textContent = comboLabel || `×${combo}`;
      },
      onComplete: ({ earned, maxCombo }) => {
        eco.snowballs = Number(eco.snowballs || 0) + earned;
        eco.eventBestScore = Math.max(Number(eco.eventBestScore || 0), earned);
        ui.xmasLastRun = { earned, maxCombo };
        showToast(`Hoàn thành! Nhận +${earned} Bao Lì Xì Tết!`);
        touchEco();
      },
    });
  });
  document.querySelectorAll('[data-claim-xquest]').forEach((b) => {
    b.onclick = () => {
      const idx = b.dataset.claimXquest.lastIndexOf(':');
      const key = b.dataset.claimXquest.slice(0, idx);
      const reward = Number(b.dataset.claimXquest.slice(idx + 1) || 2);
      if ((eco.claimedQuestKeys || []).includes(key)) return;
      eco.claimedQuestKeys = [...new Set([...(eco.claimedQuestKeys || []), key])];
      eco.eventTickets = Number(eco.eventTickets ?? 2) + reward;
      showToast(`Đã nhận +${reward} Vé Sự Kiện Tết 2027!`);
      touchEco();
    };
  });
  document.querySelectorAll('[data-xmas-redeem]').forEach((b) => {
    b.onclick = () => {
      const item = XMAS_2026_SHOP_ITEMS.find((x) => x.id === b.dataset.xmasRedeem);
      if (!item) return;
      if (isXmasShopItemOwned(item, eco)) { showToast('Bạn đã sở hữu món đồ này!'); return; }
      const balls = Number(eco.snowballs || 0);
      if (balls < item.snowballCost) { showToast(`Cần ${item.snowballCost} Bao Lì Xì (hiện có ${balls})`); return; }
      eco.snowballs = balls - item.snowballCost;
      if (item.kind === 'frame') { eco.ownedFrames = [...new Set([...(eco.ownedFrames || []), item.targetId])]; library.profile.avatarFrame = item.targetId; }
      else if (item.kind === 'banner') { eco.ownedBanners = [...new Set([...(eco.ownedBanners || []), item.targetId])]; library.profile.profileBanner = item.targetId; }
      else if (item.kind === 'name') { eco.ownedNameEffects = [...new Set([...(eco.ownedNameEffects || []), item.targetId])]; library.profile.nameEffect = item.targetId; }
      else if (item.kind === 'font') { eco.ownedNameFonts = [...new Set([...(eco.ownedNameFonts || []), item.targetId])]; library.profile.nameFont = item.targetId; }
      else if (item.kind === 'title') { eco.claimedTitleIds = [...new Set([...(eco.claimedTitleIds || []), item.targetId])]; library.profile.selectedTitleId = item.targetId; }
      else if (item.kind === 'gacha_ticket') { eco.gachaTickets = Number(eco.gachaTickets ?? 1) + 1; }
      ui.flexNonce += 1;
      showToast('Đã đổi thành công đồ LIMIT Tết Đinh Mùi 2027!');
      touchEco();
    };
  });
  document.querySelectorAll('[data-xmas-equip]').forEach((b) => {
    b.onclick = () => {
      const [kind, id] = b.dataset.xmasEquip.split(':');
      if (kind === 'frame') library.profile.avatarFrame = id;
      else if (kind === 'banner') library.profile.profileBanner = id;
      else if (kind === 'name') library.profile.nameEffect = id;
      else if (kind === 'font') library.profile.nameFont = id;
      else if (kind === 'title') library.profile.selectedTitleId = id;
      ui.flexNonce += 1;
      showToast('Đã trang bị lên Hồ sơ Discord!');
      touchProfile();
    };
  });

  // Christmas Gumball Machine Gacha handlers (with interactive crank twist & capsule drop animation)
  document.querySelectorAll('[data-ngmode]').forEach((b) => {
    b.onclick = () => { ui.nameGachaMode = b.dataset.ngmode; render(); };
  });
  const doNameGacha = (count, useTicket = false) => {
    const res = runNameStyleGachaPull(eco, count, ui.nameGachaMode || 'XMAS', useTicket);
    if (!res.success) { showToast(res.error || 'Không thể quay Gacha'); return; }
    const best = res.results.find((r) => r.rarity === 'MYTHIC') || res.results.find((r) => r.rarity === 'LEGENDARY') || res.results[0];
    const rCol = { MYTHIC: '#ff4d6d', LEGENDARY: '#facc15', EPIC: '#c084fc', UNCOMMON: '#34d399' }[best?.rarity] || '#38bdf8';
    const commitPull = () => {
      Object.assign(eco, res.patch);
      ui.nameGachaLastResults = res.results;
      showToast(`Rớt bóng ${best.label}${res.totalRefund > 0 ? ` (+${res.totalRefund} Gem hoàn trùng)` : ''}!`);
      touchEco();
    };
    const animated = triggerGumballSpinVisual(rCol, commitPull);
    if (!animated) commitPull();
  };
  document.getElementById('gumball-crank-btn')?.addEventListener('click', () => {
    const hasTix = Number(eco.gachaTickets || 0) > 0;
    doNameGacha(1, hasTix);
  });
  document.getElementById('ngacha-pull-ticket')?.addEventListener('click', () => doNameGacha(1, true));
  document.getElementById('ngacha-pull-1')?.addEventListener('click', () => doNameGacha(1, false));
  document.getElementById('ngacha-pull-10')?.addEventListener('click', () => doNameGacha(10, false));
  document.getElementById('shop-goto-quests')?.addEventListener('click', () => switchTab('quests'));
  document.getElementById('cust-open-store')?.addEventListener('click', () => switchTab('shop'));
  document.getElementById('cust-replay-flex')?.addEventListener('click', () => { ui.flexNonce += 1; render(); });
  document.getElementById('shop-reset-pv')?.addEventListener('click', () => { ui.shopPreview = null; render(); });

  // Owner-Only Admin Panel (SHA-256 email gated both at render & execution boundary)
  document.getElementById('prof-open-admin')?.addEventListener('click', () => {
    if (!isAdminEmail(authState.session?.email)) return;
    ui.adminModalOpen = true;
    render();
  });
  document.getElementById('admin-close')?.addEventListener('click', () => { ui.adminModalOpen = false; render(); });
  document.getElementById('admin-backdrop')?.addEventListener('click', (e) => {
    if (e.target.id === 'admin-backdrop') { ui.adminModalOpen = false; render(); }
  });
  document.getElementById('admin-unlock-all')?.addEventListener('click', () => {
    if (!isAdminEmail(authState.session?.email)) return;
    eco.gems = Math.max(Number(eco.gems || 0), 999999);
    eco.ownedFrames = [...new Set([...(eco.ownedFrames || []), ...PUBLIC_AVATAR_FRAMES.filter((f) => f.id !== 'NONE').map((f) => f.id)])];
    eco.ownedCardEffects = [...new Set([...(eco.ownedCardEffects || []), ...CARD_EFFECTS.filter((c) => c.id !== 'NONE').map((c) => c.id)])];
    eco.ownedNameEffects = [...new Set([...(eco.ownedNameEffects || []), ...NAME_EFFECTS.filter((n) => n.id !== 'DEFAULT').map((n) => n.id)])];
    eco.ownedNameFonts = [...new Set([...(eco.ownedNameFonts || []), ...NAME_FONTS.filter((f) => f.id !== 'DEFAULT').map((f) => f.id)])];
    eco.claimedTitleIds = [...new Set([...(eco.claimedTitleIds || []), ...PROFILE_TITLES.map((t) => t.id)])];
    eco.notifiedTitleIds = [...new Set([...(eco.notifiedTitleIds || []), ...PROFILE_TITLES.map((t) => t.id)])];
    showToast('Admin: Đã mở khóa TẤT CẢ (52 khung · 32 thẻ · 87 DH + 999K Gem)!');
    touchEco();
  });
  document.querySelectorAll('[data-admin-cat]').forEach((b) => {
    b.onclick = () => {
      if (!isAdminEmail(authState.session?.email)) return;
      const cat = b.dataset.adminCat;
      if (cat === 'frames') eco.ownedFrames = [...new Set([...(eco.ownedFrames || []), ...PUBLIC_AVATAR_FRAMES.filter((f) => f.id !== 'NONE').map((f) => f.id)])];
      else if (cat === 'cards') eco.ownedCardEffects = [...new Set([...(eco.ownedCardEffects || []), ...CARD_EFFECTS.filter((c) => c.id !== 'NONE').map((c) => c.id)])];
      else if (cat === 'names') eco.ownedNameEffects = [...new Set([...(eco.ownedNameEffects || []), ...NAME_EFFECTS.filter((n) => n.id !== 'DEFAULT').map((n) => n.id)])];
      else if (cat === 'fonts') eco.ownedNameFonts = [...new Set([...(eco.ownedNameFonts || []), ...NAME_FONTS.filter((f) => f.id !== 'DEFAULT').map((f) => f.id)])];
      else if (cat === 'titles') {
        const ids = PROFILE_TITLES.map((t) => t.id);
        eco.claimedTitleIds = [...new Set([...(eco.claimedTitleIds || []), ...ids])];
        eco.notifiedTitleIds = [...new Set([...(eco.notifiedTitleIds || []), ...ids])];
      }
      showToast(`Admin: Đã mở khóa mục ${cat}!`);
      touchEco();
    };
  });
  document.querySelectorAll('[data-admin-gems]').forEach((b) => {
    b.onclick = () => {
      if (!isAdminEmail(authState.session?.email)) return;
      const amt = Number(b.dataset.adminGems || 0);
      if (amt <= 0) return;
      eco.gems = Math.min(9999999, Number(eco.gems || 0) + amt);
      showToast(`Admin: +${amt.toLocaleString()} Gem!`);
      touchEco();
    };
  });
  document.querySelectorAll('[data-admin-equip]').forEach((b) => {
    b.onclick = () => {
      if (!isAdminEmail(authState.session?.email)) return;
      const [fr, ce, ne, tid] = b.dataset.adminEquip.split(':');
      eco.ownedFrames = [...new Set([...(eco.ownedFrames || []), fr])];
      eco.ownedCardEffects = [...new Set([...(eco.ownedCardEffects || []), ce])];
      eco.ownedNameEffects = [...new Set([...(eco.ownedNameEffects || []), ne])];
      if (tid) eco.claimedTitleIds = [...new Set([...(eco.claimedTitleIds || []), tid])];
      library.profile.avatarFrame = fr;
      library.profile.profileCardEffect = ce;
      library.profile.nameEffect = ne;
      library.profile.selectedTitleId = tid || null;
      ui.adminModalOpen = false;
      ui.flexNonce += 1;
      showToast('Admin: Đã trang bị ngay bộ VIP!');
      touchEco();
    };
  });
  document.getElementById('admin-sync-now')?.addEventListener('click', () => {
    if (!isAdminEmail(authState.session?.email)) return;
    pullAndSyncCloud();
    showToast('Đang đồng bộ lên Cloud...');
  });

  // Tabs inside Shop & Customize
  document.querySelectorAll('[data-shoptab]').forEach((b) => { b.onclick = () => { ui.shopTab = b.dataset.shoptab; render(); }; });
  document.querySelectorAll('[data-custtab]').forEach((b) => { b.onclick = () => { ui.custTab = b.dataset.custtab; render(); }; });
  document.querySelectorAll('[data-tcat]').forEach((b) => { b.onclick = () => { ui.titleCat = b.dataset.tcat; render(); }; });

  // Try-On in Shop
  document.querySelectorAll('[data-try]').forEach((b) => {
    b.onclick = () => {
      const [kind, id] = b.dataset.try.split(':');
      ui.shopPreview = {
        frame: library.profile.avatarFrame,
        cardEffect: library.profile.profileCardEffect,
        nameEffect: library.profile.nameEffect,
        nameFont: library.profile.nameFont,
        ...(ui.shopPreview || {}),
      };
      if (kind === 'frame') ui.shopPreview.frame = id;
      else if (kind === 'card') ui.shopPreview.cardEffect = id;
      else if (kind === 'name') ui.shopPreview.nameEffect = id;
      else if (kind === 'font') ui.shopPreview.nameFont = id;
      ui.flexNonce += 1;
      render();
    };
  });
  document.querySelectorAll('[data-try-combo]').forEach((b) => {
    b.onclick = () => {
      const c = COSMETIC_COMBOS.find((x) => x.id === b.dataset.tryCombo);
      if (!c) return;
      ui.shopPreview = { frame: c.frame, cardEffect: c.cardEffect, nameEffect: c.nameEffect, nameFont: library.profile.nameFont };
      ui.flexNonce += 1;
      render();
    };
  });

  // Buy Single Cosmetic
  document.querySelectorAll('[data-buy]').forEach((b) => {
    b.onclick = () => {
      const [kind, id] = b.dataset.buy.split(':');
      const item = kind === 'frame' ? FRAME_BY_ID[id] : kind === 'card' ? CARD_EFFECT_BY_ID[id] : kind === 'banner' ? BANNER_BY_ID[id] : kind === 'name' ? NAME_EFFECT_BY_ID[id] : NAME_FONT_BY_ID[id];
      if (!item || !item.gemPrice || item.gachaPool || item.eventOnly) return;
      if (Number(eco.gems || 0) < item.gemPrice) { showToast(`Cần ${item.gemPrice.toLocaleString()} Gem (bạn đang có ${Number(eco.gems || 0).toLocaleString()} Gem)`); return; }
      eco.gems -= item.gemPrice;
      if (kind === 'frame') { eco.ownedFrames = [...new Set([...(eco.ownedFrames || []), id])]; library.profile.avatarFrame = id; }
      else if (kind === 'card') { eco.ownedCardEffects = [...new Set([...(eco.ownedCardEffects || []), id])]; library.profile.profileCardEffect = id; }
      else if (kind === 'banner') { eco.ownedBanners = [...new Set([...(eco.ownedBanners || []), id])]; library.profile.profileBanner = id; }
      else if (kind === 'name') { eco.ownedNameEffects = [...new Set([...(eco.ownedNameEffects || []), id])]; library.profile.nameEffect = id; }
      else if (kind === 'font') { eco.ownedNameFonts = [...new Set([...(eco.ownedNameFonts || []), id])]; library.profile.nameFont = id; }
      ui.flexNonce += 1;
      showToast(`Đã mua & trang bị ${item.label}!`);
      touchEco();
    };
  });

  // Buy / Equip Combo Bundle (auto-deducts owned items)
  document.querySelectorAll('[data-buy-combo]').forEach((b) => {
    b.onclick = () => {
      const c = COSMETIC_COMBOS.find((x) => x.id === b.dataset.buyCombo);
      if (!c) return;
      const price = comboEffectivePrice(c, eco);
      if (Number(eco.gems || 0) < price) { showToast(`Cần ${price.toLocaleString()} Gem để mua trọn bộ!`); return; }
      eco.gems -= price;
      eco.ownedFrames = [...new Set([...(eco.ownedFrames || []), c.frame])];
      eco.ownedCardEffects = [...new Set([...(eco.ownedCardEffects || []), c.cardEffect])];
      eco.ownedNameEffects = [...new Set([...(eco.ownedNameEffects || []), c.nameEffect])];
      library.profile.avatarFrame = c.frame;
      library.profile.profileCardEffect = c.cardEffect;
      library.profile.nameEffect = c.nameEffect;
      ui.flexNonce += 1;
      showToast(`Đã sở hữu & đeo trọn bộ ${c.label}!`);
      touchEco();
    };
  });
  document.querySelectorAll('[data-equip-combo]').forEach((b) => {
    b.onclick = () => {
      const c = COSMETIC_COMBOS.find((x) => x.id === b.dataset.equipCombo);
      if (!c || !comboIsOwned(c, eco)) return;
      library.profile.avatarFrame = c.frame;
      library.profile.profileCardEffect = c.cardEffect;
      library.profile.nameEffect = c.nameEffect;
      ui.flexNonce += 1;
      showToast(`Đã đeo trọn bộ ${c.label}!`);
      touchProfile();
    };
  });

  // Equip Cosmetics & Titles (ownership-guarded)
  document.querySelectorAll('[data-equip]').forEach((b) => {
    b.onclick = () => {
      const [kind, id] = b.dataset.equip.split(':');
      const totalSec = totalListenSecondsOf(library);
      if (kind === 'frame') {
        const f = FRAME_BY_ID[id];
        if (!f || !isFrameUnlocked(f, totalSec, eco)) { showToast('Bạn chưa sở hữu khung này!'); return; }
        library.profile.avatarFrame = id;
      } else if (kind === 'card') {
        if (id !== 'NONE' && !(eco.ownedCardEffects || []).includes(id)) { showToast('Bạn chưa sở hữu hiệu ứng thẻ này!'); return; }
        library.profile.profileCardEffect = id;
      } else if (kind === 'banner') {
        const bn = BANNER_BY_ID[id];
        if (!bn || !isBannerUnlocked(bn, eco)) { showToast('Bạn chưa sở hữu nền ảnh động này!'); return; }
        library.profile.profileBanner = id;
      } else if (kind === 'name') {
        const fx = NAME_EFFECT_BY_ID[id];
        if (!fx || !isNameEffectUnlocked(fx, totalSec, eco)) { showToast('Hiệu ứng tên này chưa mở khóa (quay tại Máy Gacha Giáng Sinh)!'); return; }
        library.profile.nameEffect = id;
      } else if (kind === 'font') {
        const fn = NAME_FONT_BY_ID[id];
        if (!fn || !isNameFontUnlocked(fn, eco)) { showToast('Phông chữ này chưa mở khóa (quay tại Máy Gacha Giáng Sinh)!'); return; }
        library.profile.nameFont = id;
      } else if (kind === 'title') {
        library.profile.selectedTitleId = id || null;
      }
      ui.flexNonce += 1;
      showToast('Đã áp dụng lên Hồ sơ!');
      touchProfile();
    };
  });

  // Claim Title (+Gem & Reward Frame)
  document.querySelectorAll('[data-claim-title]').forEach((b) => {
    b.onclick = () => {
      const tl = TITLE_BY_ID[b.dataset.claimTitle];
      if (!tl) return;
      const eligible = evaluateUnlockedTitleIds(library);
      if (!eligible.has(tl.id) || (eco.claimedTitleIds || []).includes(tl.id)) return;
      eco.claimedTitleIds = [...new Set([...(eco.claimedTitleIds || []), tl.id])];
      eco.gems = Number(eco.gems || 0) + Number(tl.gemReward || 0);
      if (tl.rewardFrame) eco.ownedFrames = [...new Set([...(eco.ownedFrames || []), tl.rewardFrame])];
      library.profile.selectedTitleId = tl.id;
      showToast(`Nhận danh hiệu "${tl.badge}" (+${tl.gemReward} Gem)!`);
      touchEco();
    };
  });

  // Claim Quest (+Gem)
  document.querySelectorAll('[data-claim-quest]').forEach((b) => {
    b.onclick = () => {
      const idx = b.dataset.claimQuest.lastIndexOf(':');
      const key = b.dataset.claimQuest.slice(0, idx);
      const reward = Number(b.dataset.claimQuest.slice(idx + 1));
      if (!key || (eco.claimedQuestKeys || []).includes(key)) return;
      eco.claimedQuestKeys = [...new Set([...(eco.claimedQuestKeys || []), key])];
      eco.gems = Number(eco.gems || 0) + reward;
      showToast(`+${reward} Gem vào ví!`);
      touchEco();
    };
  });

  // Profile Name (with nameUpdatedAtMs protection!), Avatar Upload & 33 OLED Card Colors
  document.getElementById('cust-save-name')?.addEventListener('click', () => {
    const val = document.getElementById('cust-name-input')?.value?.trim();
    if (!val) return;
    library.profile.name = val.slice(0, 40);
    library.profile.nameUpdatedAtMs = Date.now();
    library.profile.profileUpdatedAtMs = Date.now();
    saveLibrary(true);
    syncSocialIdentityNow();
    showToast(`Đã đổi tên thành "${library.profile.name}"`);
    render();
  });
  document.getElementById('cust-pick-avatar')?.addEventListener('change', (e) => {
    const f = e.target.files?.[0];
    if (f) compressAndUploadAvatar(f);
  });
  document.querySelectorAll('[data-cardcol]').forEach((b) => {
    b.onclick = () => { library.profile.profileCardColorHex = Number(b.dataset.cardcol); touchProfile(); };
  });

  // Friends, Search, Chat & Public Profile Open
  document.getElementById('fr-copy-code')?.addEventListener('click', () => {
    const code = friendCodeOf(authState.session?.userId);
    navigator.clipboard?.writeText(code).catch(() => {});
    showToast(`Đã chép mã ${code}`);
  });
  document.getElementById('fr-refresh')?.addEventListener('click', loadFriendsData);
  document.getElementById('fr-search-form')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    ui.friendQuery = document.getElementById('fr-search-inp')?.value || '';
    if (!ui.friendQuery.trim()) { ui.friendSearchResults = []; render(); return; }
    ui.friendSearchResults = await searchDirectory(authState.session, ui.friendQuery);
    render();
  });
  document.querySelectorAll('[data-add-fr]').forEach((b) => {
    b.onclick = async () => {
      const r = await sendFriendRequest(authState.session, b.dataset.addFr);
      showToast(r.msg);
      loadFriendsData();
    };
  });
  document.querySelectorAll('[data-acc-fr]').forEach((b) => {
    b.onclick = async () => {
      await acceptFriend(authState.session, b.dataset.accFr);
      showToast('Đã chấp nhận kết bạn!');
      loadFriendsData();
    };
  });
  document.querySelectorAll('[data-open-chat]').forEach((b) => {
    b.onclick = async () => {
      const fr = (ui.friendsList || []).find((x) => x.userId === b.dataset.openChat);
      if (!fr) return;
      ui.activeChatFriend = fr;
      ui.chatMessages = await fetchMusicChat(authState.session, fr.userId);
      render();
    };
  });
  document.getElementById('chat-reload')?.addEventListener('click', async () => {
    if (ui.activeChatFriend && authState.session) {
      ui.chatMessages = await fetchMusicChat(authState.session, ui.activeChatFriend.userId);
      render();
    }
  });
  document.getElementById('chat-send-cur')?.addEventListener('click', async () => {
    if (!player.track || !ui.activeChatFriend || !authState.session) return;
    const note = document.getElementById('chat-note-inp')?.value?.trim() || '';
    const ok = await shareMusicToFriend(
      authState.session, ui.activeChatFriend.userId, library.profile.name,
      'bài hát', player.track.title, player.track.artist, note, [player.track],
    );
    if (ok) {
      eco.totalMusicChatsSent = Number(eco.totalMusicChatsSent || 0) + 1;
      bumpDailyWeeklyCounter('dailyMusicChats', 'weeklyMusicChats');
      saveLibrary(true);
      showToast(`Đã gửi "${player.track.title}" cho ${ui.activeChatFriend.displayName}!`);
      ui.chatMessages = await fetchMusicChat(authState.session, ui.activeChatFriend.userId);
      render();
    } else showToast('Gửi bài hát thất bại');
  });
  document.querySelectorAll('[data-play-chat]').forEach((b) => {
    b.onclick = () => {
      const m = ui.chatMessages?.[Number(b.dataset.playChat)];
      if (m?.tracks?.length) playTrack(m.tracks[0], m.tracks);
    };
  });

  // Leaderboard
  document.querySelectorAll('[data-lbtab]').forEach((b) => { b.onclick = () => { ui.lbTab = b.dataset.lbtab; loadLeaderboardData(); }; });
  document.getElementById('lb-refresh')?.addEventListener('click', loadLeaderboardData);

  // Community Music & Beat Store
  document.querySelectorAll('[data-commk]').forEach((b) => { b.onclick = () => { ui.commKind = b.dataset.commk; render(); }; });
  document.getElementById('comm-refresh')?.addEventListener('click', loadCommunityData);
  document.getElementById('comm-toggle-up')?.addEventListener('click', () => { ui.commUploadOpen = !ui.commUploadOpen; render(); });
  document.querySelectorAll('[data-play-comm]').forEach((el) => {
    el.onclick = () => {
      const list = (ui.commTracks || []).filter((x) => ui.commKind === 'all' || x.kind === ui.commKind);
      const tracks = list.map((c) => ({
        id: `comm:${c.id}`,
        title: c.kind === 'beat' && c.bpm ? `${c.title} (${c.bpm} BPM)` : c.title,
        artist: `${c.artist} · ${c.kind === 'beat' ? 'Beat' : c.uploaderName}`,
        thumbUrl: c.coverUrl,
        source: 'COMMUNITY',
        localUri: c.audioUrl,
      }));
      const picked = tracks[Number(el.dataset.playComm)];
      if (picked) playTrack(picked, tracks);
    };
  });
  document.getElementById('comm-upload-form')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    if (!authState.session || ui.commUploading) return;
    const file = document.getElementById('cu-file')?.files?.[0];
    const title = document.getElementById('cu-title')?.value?.trim();
    const artist = document.getElementById('cu-artist')?.value?.trim();
    const kind = document.getElementById('cu-kind')?.value || 'song';
    const bpm = document.getElementById('cu-bpm')?.value?.trim();
    if (!file || !title || !artist) return;
    ui.commUploading = true; render();
    try {
      await uploadCommunityAudio(authState.session, file, { kind, title, artist, genre: 'New Wave', bpm: bpm ? Number(bpm) : null, uploaderName: library.profile.name });
      eco.communityUploadCount = Number(eco.communityUploadCount || 0) + 1;
      eco.updatedAtMs = Date.now();
      saveLibrary(true);
      ui.commUploadOpen = false;
      showToast('Đã đăng lên cộng đồng thành công!');
      await loadCommunityData();
    } catch (err) {
      showToast(String(err?.message || err));
    } finally {
      ui.commUploading = false; render();
    }
  });

  // Open Public Profile Modal from Friends / Leaderboard
  document.querySelectorAll('[data-view-prof]').forEach((el) => {
    el.onclick = () => openPublicProfileById(el.dataset.viewProf);
  });
  document.getElementById('pub-prof-close')?.addEventListener('click', () => { ui.viewingProfile = null; render(); });
  document.getElementById('pub-prof-backdrop')?.addEventListener('click', (e) => { if (e.target.id === 'pub-prof-backdrop') { ui.viewingProfile = null; render(); } });
  document.getElementById('pub-listen-along')?.addEventListener('click', () => {
    const np = ui.viewingProfile?.nowPlaying;
    if (!np?.trackId) return;
    const tk = { id: np.trackId, title: np.title, artist: np.artist, thumbUrl: np.thumbUrl, source: 'YOUTUBE' };
    ui.viewingProfile = null;
    playTrack(tk, [tk]);
  });
  document.querySelectorAll('[data-pub-achtab]').forEach((b) => {
    b.onclick = () => { ui.pubAchTab = b.dataset.pubAchtab; render(); };
  });
  document.querySelectorAll('[data-pub-ranked]').forEach((el) => {
    el.onclick = () => {
      const sc = ui.viewingProfile;
      const src = mergeRankedTracks(sc?.rankedTracks, sc?.topTracks);
      const list = src.map((s) => ({ id: s.trackId, title: s.title, artist: s.artist, thumbUrl: s.thumbUrl, source: 'YOUTUBE' }));
      const tk = list[Number(el.dataset.pubRanked)];
      if (tk) { ui.viewingProfile = null; playTrack(tk, list); }
    };
  });
  document.querySelectorAll('[data-pub-track]').forEach((el) => {
    el.onclick = () => {
      const list = (ui.viewingProfile?.topTracks || []).map((s) => ({ id: s.trackId, title: s.title, artist: s.artist, thumbUrl: s.thumbUrl, source: 'YOUTUBE' }));
      const tk = list[Number(el.dataset.pubTrack)];
      if (tk) { ui.viewingProfile = null; playTrack(tk, list); }
    };
  });
  document.getElementById('pub-like-btn')?.addEventListener('click', async () => {
    const target = ui.viewingProfile?.userId;
    if (!target || !authState.session || ui.viewingLikedByMe) return;
    const ok = await likeUserProfile(authState.session, target, library.profile.name);
    if (ok) {
      ui.viewingLikedByMe = true;
      ui.viewingLikeCount += 1;
      eco.likedProfileIds = [...new Set([...(eco.likedProfileIds || []), target])];
      bumpDailyWeeklyCounter('dailyProfileLikes', 'weeklyProfileLikes');
      saveLibrary(true);
      showToast('Đã thích hồ sơ!');
      render();
    }
  });
  document.getElementById('pub-add-friend')?.addEventListener('click', async () => {
    const target = ui.viewingProfile?.userId;
    if (!target || !authState.session) return;
    const r = await sendFriendRequest(authState.session, target);
    showToast(r.msg);
    loadFriendsData();
  });
  document.getElementById('pub-open-chat')?.addEventListener('click', async () => {
    const sc = ui.viewingProfile;
    if (!sc || !authState.session) return;
    ui.viewingProfile = null;
    ui.activeChatFriend = { userId: sc.userId, friendCode: sc.friendCode, displayName: sc.displayName, avatarUrl: sc.avatarUrl, status: 'accepted', incoming: false };
    ui.tab = 'friends';
    render();
    ui.chatMessages = await fetchMusicChat(authState.session, sc.userId);
    render();
  });
}

async function toggleFullscreen() {
  try {
    if (IS_TAURI && tauriInvoke()) {
      const next = await tauriInvoke()('toggle_fullscreen');
      ui.fullscreen = Boolean(next);
      render();
      return;
    }
    if (document.fullscreenElement) {
      await document.exitFullscreen();
    } else if (document.documentElement?.requestFullscreen) {
      await document.documentElement.requestFullscreen();
    }
  } catch {}
}

document.addEventListener('fullscreenchange', () => {
  if (!IS_TAURI) {
    ui.fullscreen = Boolean(document.fullscreenElement);
    render();
  }
});

// Ánh sáng specular bám con trỏ chuột (throttled rAF) chỉ chạy ở Liquid Glass 26 khi không bật máy yếu
window.addEventListener('pointermove', (e) => {
  if (library.profile?.uiStyle !== 'LIQUID_GLASS_26' || library.profile?.lowSpecMode) {
    clearLgSheen();
    return;
  }
  if (lgSheenRaf) return;
  const cx = e.clientX; const cy = e.clientY; const target = e.target;
  lgSheenRaf = requestAnimationFrame(() => {
    lgSheenRaf = 0;
    const hit = target?.closest?.('.card, .set-group, .modal-card, .desk-player') || null;
    if (lgLastEl && lgLastEl !== hit) {
      lgLastEl.style.setProperty('--lg-glow', '0');
    }
    lgLastEl = hit;
    if (hit) {
      const rect = hit.getBoundingClientRect();
      hit.style.setProperty('--mx', `${Math.round(cx - rect.left)}px`);
      hit.style.setProperty('--my', `${Math.round(cy - rect.top)}px`);
      hit.style.setProperty('--lg-glow', '1');
    }
  });
}, { passive: true });
document.documentElement.addEventListener('pointerleave', clearLgSheen);

// ---- Phím tắt Desktop ----
window.addEventListener('keydown', (e) => {
  if (e.code === 'F11' || e.key === 'F11') {
    e.preventDefault();
    toggleFullscreen();
    return;
  }
  if (e.target && ['INPUT', 'TEXTAREA'].includes(e.target.tagName)) return;
  if (ui.recapStoryOpen) {
    if (e.code === 'ArrowRight') {
      e.preventDefault();
      if ((ui.recapStoryPage || 0) < 5) { ui.recapFlipDir = 'next'; ui.recapStoryPage = (ui.recapStoryPage || 0) + 1; render(); }
      return;
    }
    if (e.code === 'ArrowLeft') {
      e.preventDefault();
      if ((ui.recapStoryPage || 0) > 0) { ui.recapFlipDir = 'prev'; ui.recapStoryPage = (ui.recapStoryPage || 0) - 1; render(); }
      return;
    }
    if (e.code === 'Escape') {
      e.preventDefault();
      ui.recapStoryOpen = false;
      ui.recapFlipDir = '';
      render();
      return;
    }
  }
  if (e.code === 'Space' && player.track) { e.preventDefault(); togglePlay(); }
  else if (e.code === 'ArrowRight' && player.track) { e.preventDefault(); seekToMs(player.posMs + 5000); }
  else if (e.code === 'ArrowLeft' && player.track) { e.preventDefault(); seekToMs(player.posMs - 5000); }
  else if (e.code === 'ArrowUp') { e.preventDefault(); setVolume(player.volume + 5); }
  else if (e.code === 'ArrowDown') { e.preventDefault(); setVolume(player.volume - 5); }
  else if (e.code === 'Escape') {
    if (ui.viewingProfile) { ui.viewingProfile = null; render(); }
    else if (ui.queueOpen) {
      const q = document.getElementById('q-backdrop');
      if (q && !q.classList.contains('closing')) { q.classList.add('closing'); setTimeout(() => { ui.queueOpen = false; render(); }, 220); }
      else { ui.queueOpen = false; render(); }
    }
    else if (ui.updateModalOpen && !ui.updateInstalling) { ui.updateModalOpen = false; render(); }
    else if (ui.playerOpen) {
      const s = document.getElementById('player-sheet');
      if (s && !s.classList.contains('closing')) { s.classList.add('closing'); setTimeout(() => { ui.playerOpen = false; ui.zenHidden = false; render(); }, 250); }
      else { ui.playerOpen = false; ui.zenHidden = false; render(); }
    }
  }
});

let resizeTimer = null;
let lastDesktopBp = window.innerWidth >= 820;
window.addEventListener('resize', () => {
  clearTimeout(resizeTimer);
  resizeTimer = setTimeout(() => {
    const nowDesktopBp = window.innerWidth >= 820;
    const crossedBp = nowDesktopBp !== lastDesktopBp;
    lastDesktopBp = nowDesktopBp;
    if (ui.playerOpen || crossedBp) {
      render();
    } else {
      syncLiquidNavDrops({
        lowSpec: Boolean(library.profile?.lowSpecMode),
        glass: ['LIQUID_GLASS', 'LIQUID_GLASS_26', 'MOTION_PRO', 'TRANSLUCENT_GLASS'].includes(library.profile?.uiStyle),
        liquid26: library.profile?.uiStyle === 'LIQUID_GLASS_26',
        onSelectTab: switchTab,
        onScrubProgress: scrubCorePager,
        animate: false,
      });
    }
  }, 120);
});

function syncOsMediaAndKeepAwake() {
  syncMediaSessionMetadata(navigator, window.MediaMetadata, player.track);
  syncMediaSessionPlaybackState(
    navigator,
    Boolean(player.playing),
    player.posMs || 0,
    player.durMs || ((player.track?.durationSec || 0) * 1000),
    Number(library?.profile?.playbackSpeed || 1.0),
  );
  if (IS_TAURI) {
    syncDesktopKeepAwake(tauriInvoke(), Boolean(player.playing || (player.wantPlaying && !userPaused)));
  }
}

function scheduleBackgroundResumeAttempts() {
  if (!player.wantPlaying || userPaused || !player.track) return;
  const expectId = player.track.id;
  clearUnexpectedPauseTimers();
  for (const delayMs of [180, 850, 2100]) {
    unexpectedPauseTimers.push(setTimeout(() => {
      if (userPaused || !player.wantPlaying || player.track?.id !== expectId || crossfadeState.active) return;
      if (audioCtx?.state === 'suspended') audioCtx.resume().catch(() => {});
      if (isDirectAudio(player.track)) {
        const d = localAudio?.duration || 0;
        const c = localAudio?.currentTime || 0;
        if (localAudio?.paused && shouldAutoResumeAfterBackgroundPause({
          wantPlaying: player.wantPlaying, userPaused, crossfadeActive: crossfadeState.active, durationSec: d, currentSec: c,
        })) {
          localAudio.play().catch(() => {});
        }
      } else if (ytReady && ytPlayer?.getPlayerState) {
        const stNow = ytPlayer.getPlayerState();
        const d = ytPlayer.getDuration?.() || 0;
        const c = ytPlayer.getCurrentTime?.() || 0;
        if (stNow === 2 && shouldAutoResumeAfterBackgroundPause({
          wantPlaying: player.wantPlaying, userPaused, crossfadeActive: crossfadeState.active, durationSec: d, currentSec: c,
        })) {
          try { ytPlayer.playVideo(); } catch {}
        }
      }
    }, delayMs));
  }
}

document.addEventListener('visibilitychange', () => {
  if (player.wantPlaying && !userPaused) {
    if (audioCtx?.state === 'suspended') audioCtx.resume().catch(() => {});
    scheduleBackgroundResumeAttempts();
  }
});

// ---- Khởi động ----
async function boot() {
  restorePlaybackState();
  bindMediaSessionHandlers(navigator, {
    onPlay: () => { if (!player.playing) togglePlay(); },
    onPause: () => { if (player.playing) togglePlay(); },
    onPrev: () => prevTrack(),
    onNext: () => nextTrack(false),
    onSeekMs: (ms) => seekToMs(ms),
    onSeekRelativeMs: (deltaMs) => seekToMs((player.posMs || 0) + deltaMs),
  });
  if (IS_TAURI && tauriInvoke()) {
    initDesktopBridge(tauriInvoke(), {
      onTogglePlay: () => togglePlay(),
      onNext: () => nextTrack(false),
      onPrev: () => prevTrack(),
      getMinimizeToTray: () => library.profile.minimizeToTray !== false,
    });
    setInterval(() => {
      syncDiscordPresenceDesktop(tauriInvoke(), library.profile, player, false);
    }, 5000);
  }
  if ('serviceWorker' in navigator && !IS_TAURI) {
    navigator.serviceWorker.register('./sw.js').catch(() => {});
  }
  if (localStorage.getItem('tecymisut_seen_whats_new') !== WEB_WHATS_NEW.sig) {
    ui.whatsNewOpen = true;
  }
  checkWindowsUpdate(false);
  if (IS_TAURI) {
    const checkWinUpdateIfStale = () => {
      if (document.visibilityState === 'hidden' || ui.updateModalOpen || ui.updateInstalling) return;
      if (Date.now() - lastWinUpdateCheckMs > 60_000) checkWindowsUpdate(false);
    };
    window.addEventListener('focus', checkWinUpdateIfStale);
    document.addEventListener('visibilitychange', checkWinUpdateIfStale);
  }
  const params = new URLSearchParams(window.location.search);
  const code = params.get('code');
  const verifier = sessionStorage.getItem('tecymisut_pkce_verifier');
  if (code && verifier) {
    history.replaceState({}, '', window.location.pathname);
    try { await exchangeCode(code, verifier); } catch (e) { ui.authError = String(e.message || e); }
  }
  render();
  if (authState.session) pullAndSyncCloud();
  await loadHomeFeed();
}
boot();
