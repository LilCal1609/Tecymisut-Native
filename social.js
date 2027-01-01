// Tecymisut Social Client for Windows Desktop & Web — 1:1 protocol parity with Android SocialClient.kt (v1.2.31)
import { argbToHex } from './cosmetics.js';

export const SOCIAL_URL = 'https://jccwgmnqvkxaxflhoihs.supabase.co';
export const SOCIAL_KEY = 'sb_publishable_7ukpwel0zi0QIkTuhj9CRQ_nUwZelWr';
export const PROFILE_SHOWCASE_RECEIVER = '__profile__';
export const PROFILE_SHOWCASE_KIND = 'profile_showcase';
export const PROFILE_LIKE_KIND = 'profile_like';

let cachedToken = null;
let cachedTokenExpSec = 0;
let tokenPromise = null;
let lastShowcaseSig = null;

export function friendCodeOf(userId) {
  return 'USR#' + String(userId || 'LOCAL').replace(/-/g, '').slice(0, 10).toUpperCase();
}

export function currentMonthKey(nowMs = Date.now()) {
  const d = new Date(nowMs);
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
}

export function isNowPlayingLive(np, nowMs = Date.now()) {
  if (!np || !np.isPlaying || !String(np.title || '').trim()) return false;
  const ts = Number(np.updatedAtMs || 0);
  if (ts <= 0) return false;
  const age = nowMs - ts;
  return age >= 0 && age <= 8 * 60_000;
}

export async function ensureSocialToken() {
  const nowSec = Math.floor(Date.now() / 1000);
  if (cachedToken && nowSec < cachedTokenExpSec - 60) return cachedToken;
  if (tokenPromise) return tokenPromise;
  tokenPromise = (async () => {
    try {
      const res = await fetch(`${SOCIAL_URL}/auth/v1/signup`, {
        method: 'POST',
        headers: { apikey: SOCIAL_KEY, 'Content-Type': 'application/json' },
        body: '{}',
      });
      if (!res.ok) return null;
      const o = await res.json();
      if (o?.access_token) {
        cachedToken = o.access_token;
        cachedTokenExpSec = Number(o.expires_at) || (Math.floor(Date.now() / 1000) + 3300);
        return cachedToken;
      }
      return null;
    } catch {
      return null;
    } finally {
      tokenPromise = null;
    }
  })();
  return tokenPromise;
}

function authHeaders(token, extra = {}) {
  const h = { apikey: SOCIAL_KEY, ...extra };
  if (token) h.Authorization = `Bearer ${token}`;
  return h;
}

// ---- 1. User Directory & Cloud Avatar ----
export async function syncDirectoryEntry(session, displayName, avatarUrl) {
  if (!session?.userId) return false;
  const token = await ensureSocialToken();
  if (!token) return false;
  const safeName = String(displayName || session.displayName || 'Member').trim().slice(0, 40) || 'Member';
  const safeAvatar = avatarUrl && /^https?:\/\//i.test(avatarUrl) ? avatarUrl : null;
  const payload = {
    user_id: session.userId,
    friend_code: friendCodeOf(session.userId),
    display_name: safeName,
    avatar_url: safeAvatar,
    updated_at: new Date().toISOString(),
  };
  try {
    const post = await fetch(`${SOCIAL_URL}/rest/v1/user_directory`, {
      method: 'POST',
      headers: authHeaders(token, { 'Content-Type': 'application/json', Prefer: 'return=minimal' }),
      body: JSON.stringify(payload),
    });
    if (post.ok) return true;
    if (post.status === 409) {
      const { user_id, ...patchBody } = payload;
      const patch = await fetch(`${SOCIAL_URL}/rest/v1/user_directory?user_id=eq.${encodeURIComponent(session.userId)}`, {
        method: 'PATCH',
        headers: authHeaders(token, { 'Content-Type': 'application/json', Prefer: 'return=minimal' }),
        body: JSON.stringify(patchBody),
      });
      return patch.ok;
    }
    return false;
  } catch {
    return false;
  }
}

export async function uploadProfileAvatar(userId, jpegBlob) {
  if (!jpegBlob || jpegBlob.size > 4 * 1024 * 1024) return null;
  const token = await ensureSocialToken();
  if (!token) return null;
  const safeUid = String(userId || 'user').replace(/[^a-zA-Z0-9_-]/g, '') || 'user';
  const storagePath = `avatars/${safeUid}_${Date.now()}.jpg`;
  try {
    const res = await fetch(`${SOCIAL_URL}/storage/v1/object/community_audio/${storagePath}`, {
      method: 'POST',
      headers: authHeaders(token, { 'Content-Type': 'image/jpeg', 'x-upsert': 'true' }),
      body: jpegBlob,
    });
    return res.ok ? `${SOCIAL_URL}/storage/v1/object/public/community_audio/${storagePath}` : null;
  } catch {
    return null;
  }
}

// ---- 2. Public Profile Showcase + Live Now Playing ----
export function mergeRankedTracks(...lists) {
  const byId = new Map();
  for (const list of lists) {
    if (!Array.isArray(list)) continue;
    for (const t of list) {
      if (!t?.trackId || !t.title) continue;
      const sec = Math.max(0, Number(t.totalSec || 0));
      if (sec < 600) continue;
      const prev = byId.get(t.trackId);
      if (!prev) {
        byId.set(t.trackId, {
          trackId: t.trackId,
          title: String(t.title || '').slice(0, 100),
          artist: String(t.artist || '').slice(0, 80),
          playCount: Math.max(0, Number(t.playCount || 0)),
          totalSec: sec,
          thumbUrl: t.thumbUrl || null,
        });
      } else {
        byId.set(t.trackId, {
          trackId: t.trackId,
          title: prev.title || String(t.title || '').slice(0, 100),
          artist: prev.artist || String(t.artist || '').slice(0, 80),
          playCount: Math.max(prev.playCount, Math.max(0, Number(t.playCount || 0))),
          totalSec: Math.max(prev.totalSec, sec),
          thumbUrl: prev.thumbUrl || t.thumbUrl || null,
        });
      }
    }
  }
  return [...byId.values()].sort((a, b) => b.totalSec - a.totalSec).slice(0, 80);
}

export function encodePublicProfileShowcase(sc) {
  const out = {
    displayName: String(sc.displayName || 'Member').slice(0, 40),
    avatarUrl: sc.avatarUrl || null,
    cardColorHex: Number(sc.cardColorHex || 0xFF142E27),
    avatarFrame: sc.avatarFrame || 'NONE',
    nameEffect: sc.nameEffect || 'DEFAULT',
    nameFont: sc.nameFont || 'DEFAULT',
    profileCardEffect: sc.profileCardEffect || 'NONE',
    profileBanner: sc.profileBanner || 'BANNER_DEFAULT',
    titleId: sc.titleId || null,
    totalSeconds: Math.max(0, Math.floor(sc.totalSeconds || 0)),
    monthSeconds: Math.max(0, Math.floor(sc.monthSeconds || 0)),
    totalPlays: Math.max(0, Math.floor(sc.totalPlays || 0)),
    monthPlays: Math.max(0, Math.floor(sc.monthPlays || 0)),
    monthKey: sc.monthKey || currentMonthKey(),
    topTracks: (sc.topTracks || []).slice(0, 3).map((t) => ({
      trackId: t.trackId, title: String(t.title || '').slice(0, 100), artist: String(t.artist || '').slice(0, 80),
      playCount: Number(t.playCount || 0), totalSec: Number(t.totalSec || 0), thumbUrl: t.thumbUrl || null,
    })),
    rankedTracks: (sc.rankedTracks || []).filter((t) => Number(t.totalSec || 0) >= 600).slice(0, 80).map((t) => ({
      trackId: t.trackId, title: String(t.title || '').slice(0, 100), artist: String(t.artist || '').slice(0, 80),
      playCount: Number(t.playCount || 0), totalSec: Number(t.totalSec || 0), thumbUrl: t.thumbUrl || null,
    })),
    topArtists: (sc.topArtists || []).slice(0, 3).map((a) => ({
      artist: String(a.artist || '').slice(0, 80), playCount: Number(a.playCount || 0),
      totalSec: Number(a.totalSec || 0), thumbUrl: a.thumbUrl || null,
    })),
    profileUpdatedAtMs: Number(sc.profileUpdatedAtMs || 0),
    nameUpdatedAtMs: Number(sc.nameUpdatedAtMs || 0),
  };
  if (sc.economy) out.economy = sc.economy;
  if (sc.nowPlaying) {
    out.nowPlaying = {
      trackId: String(sc.nowPlaying.trackId || '').slice(0, 64),
      title: String(sc.nowPlaying.title || '').slice(0, 100),
      artist: String(sc.nowPlaying.artist || '').slice(0, 80),
      thumbUrl: sc.nowPlaying.thumbUrl || null,
      isPlaying: Boolean(sc.nowPlaying.isPlaying),
      updatedAtMs: Number(sc.nowPlaying.updatedAtMs || 0),
    };
  }
  return out;
}

export function decodePublicProfileShowcase(userId, friendCode, displayName, avatarUrl, payload, fb = {}) {
  const base = {
    userId,
    friendCode: friendCode || friendCodeOf(userId),
    displayName: displayName || 'Member',
    avatarUrl: avatarUrl || null,
    cardColorHex: 0xFF142E27,
    cardColorCss: '#142E27',
    avatarFrame: 'NONE',
    nameEffect: 'DEFAULT',
    nameFont: 'DEFAULT',
    profileCardEffect: 'NONE',
    profileBanner: 'BANNER_DEFAULT',
    titleId: null,
    totalSeconds: Number(fb.totalSeconds || 0),
    monthSeconds: Number(fb.monthSeconds || 0),
    totalPlays: Number(fb.totalPlays || 0),
    monthPlays: Number(fb.monthPlays || 0),
    monthKey: currentMonthKey(),
    topTracks: [],
    rankedTracks: [],
    topArtists: [],
    profileUpdatedAtMs: 0,
    nameUpdatedAtMs: 0,
    economy: null,
    nowPlaying: null,
  };
  if (!payload || typeof payload !== 'object') return base;
  const np = payload.nowPlaying && payload.nowPlaying.title ? {
    trackId: String(payload.nowPlaying.trackId || ''),
    title: String(payload.nowPlaying.title || ''),
    artist: String(payload.nowPlaying.artist || ''),
    thumbUrl: payload.nowPlaying.thumbUrl || null,
    isPlaying: Boolean(payload.nowPlaying.isPlaying),
    updatedAtMs: Math.max(0, Number(payload.nowPlaying.updatedAtMs || 0)),
  } : null;
  const colHex = Number(payload.cardColorHex || 0xFF142E27);
  const curMonth = currentMonthKey();
  const isSameMonth = payload.monthKey === curMonth;
  const resolvedMonthSec = isSameMonth ? Math.max(Number(payload.monthSeconds || 0), base.monthSeconds) : base.monthSeconds;
  const resolvedMonthPlays = (isSameMonth && resolvedMonthSec > 0) ? Math.max(0, Number(payload.monthPlays || 0)) : 0;
  return {
    ...base,
    displayName: payload.displayName || base.displayName,
    avatarUrl: payload.avatarUrl || base.avatarUrl,
    cardColorHex: colHex,
    cardColorCss: argbToHex(colHex, '#142E27'),
    avatarFrame: payload.avatarFrame || 'NONE',
    nameEffect: payload.nameEffect || 'DEFAULT',
    nameFont: payload.nameFont || 'DEFAULT',
    profileCardEffect: payload.profileCardEffect || 'NONE',
    profileBanner: payload.profileBanner || 'BANNER_DEFAULT',
    titleId: payload.titleId || null,
    totalSeconds: Math.max(Number(payload.totalSeconds || 0), base.totalSeconds),
    monthSeconds: resolvedMonthSec,
    totalPlays: Math.max(Number(payload.totalPlays || 0), base.totalPlays),
    monthPlays: resolvedMonthPlays,
    monthKey: curMonth,
    topTracks: Array.isArray(payload.topTracks) ? payload.topTracks.slice(0, 3) : [],
    rankedTracks: Array.isArray(payload.rankedTracks) ? payload.rankedTracks.slice(0, 80) : [],
    topArtists: Array.isArray(payload.topArtists) ? payload.topArtists.slice(0, 3) : [],
    profileUpdatedAtMs: Math.max(0, Number(payload.profileUpdatedAtMs || 0)),
    nameUpdatedAtMs: Math.max(0, Number(payload.nameUpdatedAtMs || 0)),
    economy: payload.economy || null,
    nowPlaying: np,
  };
}

function showcaseSig(userId, sc) {
  const npPart = sc.nowPlaying
    ? `${sc.nowPlaying.trackId}:${sc.nowPlaying.isPlaying}:${Math.floor((sc.nowPlaying.updatedAtMs || 0) / 240_000)}`
    : '';
  const eco = sc.economy || {};
  const rankedList = sc.rankedTracks || [];
  const rankedBucket = rankedList.reduce((acc, t) => acc + Math.floor(Number(t.totalSec || 0) / 600), 0);
  const raw = [
    sc.displayName, sc.avatarUrl || '', sc.cardColorHex, sc.avatarFrame, sc.nameEffect,
    sc.nameFont, sc.profileCardEffect, sc.profileBanner || 'BANNER_DEFAULT', sc.titleId || '', Math.floor((sc.totalSeconds || 0) / 60),
    sc.totalPlays || 0, sc.monthPlays || 0, sc.monthKey || '', rankedList.length, rankedBucket, sc.profileUpdatedAtMs || 0, sc.nameUpdatedAtMs || 0,
    eco.gems || 0, (eco.ownedFrames || []).length, (eco.ownedCardEffects || []).length,
    (eco.ownedNameEffects || []).length, (eco.ownedNameFonts || []).length,
    (eco.claimedTitleIds || []).length, (eco.claimedQuestKeys || []).length, npPart,
  ].join('|');
  let h = 0;
  for (let i = 0; i < raw.length; i++) h = ((h << 5) - h + raw.charCodeAt(i)) | 0;
  return `${userId}:fp_${(h >>> 0).toString(16)}`;
}

export async function syncPublicProfileShowcase(session, showcase) {
  if (!session?.userId) return false;
  const sig = showcaseSig(session.userId, showcase);
  if (lastShowcaseSig === sig) return true;
  const token = await ensureSocialToken();
  if (!token) return false;
  try {
    const encMe = encodeURIComponent(session.userId);
    const check = await fetch(
      `${SOCIAL_URL}/rest/v1/shared_music?select=note,payload&sender_id=eq.${encMe}&receiver_id=eq.${PROFILE_SHOWCASE_RECEIVER}&item_kind=eq.${PROFILE_SHOWCASE_KIND}&order=created_at.desc&limit=1`,
      { headers: authHeaders(token) },
    );
    const remoteRow = check.ok ? (await check.json())?.[0] : null;
    if (remoteRow?.note === sig) {
      lastShowcaseSig = sig;
      return true;
    }
    const rp = remoteRow?.payload;
    let effective = showcase;
    if (rp) {
      const mergedRanked = mergeRankedTracks(showcase.rankedTracks, rp.rankedTracks, showcase.topTracks, rp.topTracks);
      effective = { ...showcase, rankedTracks: mergedRanked };
      const rProfTs = Number(rp.profileUpdatedAtMs || 0);
      const rNameTs = Number(rp.nameUpdatedAtMs || 0);
      const rEcoTs = Number(rp.economy?.updatedAtMs || 0);
      const lEcoTs = Number(showcase.economy?.updatedAtMs || 0);
      const rNpTs = Number(rp.nowPlaying?.updatedAtMs || 0);
      const rRankedList = Array.isArray(rp.rankedTracks) ? rp.rankedTracks : [];
      const rRankedBucket = rRankedList.reduce((acc, t) => acc + Math.floor(Number(t?.totalSec || 0) / 600), 0);
      const mRankedBucket = mergedRanked.reduce((acc, t) => acc + Math.floor(Number(t?.totalSec || 0) / 600), 0);
      const localMoreRanked = mergedRanked.length > rRankedList.length || mRankedBucket > rRankedBucket;
      const localNewerName = Number(showcase.nameUpdatedAtMs || 0) > rNameTs;
      const localNewerNp = Number(showcase.nowPlaying?.updatedAtMs || 0) > rNpTs;
      if (!localNewerName && !localNewerNp && !localMoreRanked && rProfTs > Number(showcase.profileUpdatedAtMs || 0) && rEcoTs >= lEcoTs) return false;
      if (!localNewerName && !localNewerNp && !localMoreRanked && rEcoTs > lEcoTs && rProfTs >= Number(showcase.profileUpdatedAtMs || 0)) return false;
    }
    const effectiveSig = showcaseSig(session.userId, effective);
    if (remoteRow?.note === effectiveSig) {
      lastShowcaseSig = sig;
      return true;
    }
    const post = await fetch(`${SOCIAL_URL}/rest/v1/shared_music`, {
      method: 'POST',
      headers: authHeaders(token, { 'Content-Type': 'application/json', Prefer: 'return=minimal' }),
      body: JSON.stringify({
        sender_id: session.userId,
        sender_name: String(effective.displayName || 'Member').slice(0, 40),
        receiver_id: PROFILE_SHOWCASE_RECEIVER,
        item_kind: PROFILE_SHOWCASE_KIND,
        title: String(effective.displayName || 'Member').slice(0, 120),
        subtitle: `${effective.avatarFrame || 'NONE'}|${effective.nameEffect || 'DEFAULT'}|${effective.titleId || ''}`,
        note: effectiveSig.slice(0, 240),
        payload: encodePublicProfileShowcase(effective),
      }),
    });
    if (post.ok) lastShowcaseSig = sig;
    return post.ok;
  } catch {
    return false;
  }
}

export async function fetchLatestOwnShowcase(userId) {
  if (!userId) return null;
  const token = await ensureSocialToken();
  if (!token) return null;
  try {
    const res = await fetch(
      `${SOCIAL_URL}/rest/v1/shared_music?select=payload,sender_name&sender_id=eq.${encodeURIComponent(userId)}&receiver_id=eq.${PROFILE_SHOWCASE_RECEIVER}&item_kind=eq.${PROFILE_SHOWCASE_KIND}&order=created_at.desc&limit=1`,
      { headers: authHeaders(token) },
    );
    if (!res.ok) return null;
    const row = (await res.json())?.[0];
    if (!row?.payload) return null;
    return decodePublicProfileShowcase(userId, friendCodeOf(userId), row.sender_name, null, row.payload);
  } catch {
    return null;
  }
}

export async function fetchPublicProfileMap(limit = 150) {
  const token = await ensureSocialToken();
  if (!token) return {};
  try {
    const res = await fetch(
      `${SOCIAL_URL}/rest/v1/shared_music?select=sender_id,sender_name,payload,created_at&receiver_id=eq.${PROFILE_SHOWCASE_RECEIVER}&item_kind=eq.${PROFILE_SHOWCASE_KIND}&order=created_at.desc&limit=${limit}`,
      { headers: authHeaders(token) },
    );
    if (!res.ok) return {};
    const arr = await res.json();
    const map = {};
    for (const o of arr || []) {
      const uid = o?.sender_id;
      if (!uid) continue;
      const decoded = decodePublicProfileShowcase(uid, friendCodeOf(uid), o.sender_name, null, o.payload);
      if (!map[uid]) {
        map[uid] = { ...decoded, rankedTracks: mergeRankedTracks(decoded.rankedTracks, decoded.topTracks) };
      } else if ((decoded.rankedTracks && decoded.rankedTracks.length) || (decoded.topTracks && decoded.topTracks.length)) {
        map[uid] = {
          ...map[uid],
          rankedTracks: mergeRankedTracks(map[uid].rankedTracks, decoded.rankedTracks, decoded.topTracks),
        };
      }
    }
    return map;
  } catch {
    return {};
  }
}

export async function fetchPublicProfile(userId, fallback = {}) {
  const token = await ensureSocialToken();
  const encUid = encodeURIComponent(userId);
  let lb = { ...fallback };
  if (!fallback.totalSeconds && !fallback.totalPlays) {
    try {
      const r = await fetch(`${SOCIAL_URL}/rest/v1/listening_leaderboard?select=*&user_id=eq.${encUid}&limit=1`, { headers: { apikey: SOCIAL_KEY } });
      if (r.ok) {
        const o = (await r.json())?.[0];
        if (o) {
          lb = {
            ...lb,
            displayName: o.display_name || lb.displayName,
            avatarUrl: o.avatar_url || lb.avatarUrl,
            totalSeconds: Number(o.total_seconds || 0),
            monthSeconds: o.month_key === currentMonthKey() ? Number(o.month_seconds || 0) : 0,
            totalPlays: Number(o.total_plays || 0),
            topArtist: o.top_artist || lb.topArtist,
          };
        }
      }
    } catch {}
  }
  let payloads = [];
  if (token) {
    try {
      // Đọc 8 bản ghi mới nhất (shared_music append-only) để khôi phục đủ rankedTracks nếu bản ghi mới nhất bị ghi thiếu
      const r = await fetch(
        `${SOCIAL_URL}/rest/v1/shared_music?select=payload,sender_name&sender_id=eq.${encUid}&receiver_id=eq.${PROFILE_SHOWCASE_RECEIVER}&item_kind=eq.${PROFILE_SHOWCASE_KIND}&order=created_at.desc&limit=8`,
        { headers: authHeaders(token) },
      );
      if (r.ok) {
        const rows = await r.json();
        payloads = (rows || []).map((x) => x?.payload).filter(Boolean);
      }
    } catch {}
  }
  const decoded = decodePublicProfileShowcase(userId, lb.friendCode || friendCodeOf(userId), lb.displayName || 'Member', lb.avatarUrl || null, payloads[0] || null, lb);
  decoded.rankedTracks = mergeRankedTracks(
    decoded.rankedTracks,
    decoded.topTracks,
    ...payloads.flatMap((p) => [p?.rankedTracks, p?.topTracks]),
  );
  if (!decoded.topArtists.length && lb.topArtist) {
    decoded.topArtists = [{ artist: lb.topArtist, playCount: Math.max(1, decoded.totalPlays), totalSec: decoded.totalSeconds }];
  }
  return decoded;
}

// ---- 3. Profile Likes ----
export async function fetchProfileLikes(targetUserId, myUserId) {
  const token = await ensureSocialToken();
  if (!token || !targetUserId) return { count: 0, liked: false };
  try {
    const res = await fetch(
      `${SOCIAL_URL}/rest/v1/shared_music?select=sender_id&receiver_id=eq.${encodeURIComponent(targetUserId)}&item_kind=eq.${PROFILE_LIKE_KIND}&limit=500`,
      { headers: authHeaders(token) },
    );
    if (!res.ok) return { count: 0, liked: false };
    const arr = await res.json();
    const set = new Set((arr || []).map((x) => x.sender_id).filter(Boolean));
    return { count: set.size, liked: Boolean(myUserId && set.has(myUserId)) };
  } catch {
    return { count: 0, liked: false };
  }
}

export async function likeUserProfile(session, targetUserId, senderName) {
  if (!session?.userId || !targetUserId || targetUserId === session.userId) return false;
  const token = await ensureSocialToken();
  if (!token) return false;
  try {
    const chk = await fetch(
      `${SOCIAL_URL}/rest/v1/shared_music?select=id&sender_id=eq.${encodeURIComponent(session.userId)}&receiver_id=eq.${encodeURIComponent(targetUserId)}&item_kind=eq.${PROFILE_LIKE_KIND}&limit=1`,
      { headers: authHeaders(token) },
    );
    if (chk.ok && (await chk.json())?.length > 0) return true;
    const post = await fetch(`${SOCIAL_URL}/rest/v1/shared_music`, {
      method: 'POST',
      headers: authHeaders(token, { 'Content-Type': 'application/json', Prefer: 'return=minimal' }),
      body: JSON.stringify({
        sender_id: session.userId,
        sender_name: String(senderName || session.displayName || 'Member').slice(0, 40),
        receiver_id: targetUserId,
        item_kind: PROFILE_LIKE_KIND,
        title: 'like', subtitle: '', note: '', payload: { like: true },
      }),
    });
    return post.ok;
  } catch {
    return false;
  }
}

// ---- 4. Leaderboard ----
export async function syncListeningStats(session, displayName, avatarUrl, totalSec, monthSec, totalPlays, topArtist) {
  if (!session?.userId) return false;
  const token = await ensureSocialToken();
  if (!token) return false;
  const payload = {
    user_id: session.userId,
    friend_code: friendCodeOf(session.userId),
    display_name: String(displayName || session.displayName || 'Member').slice(0, 40),
    avatar_url: avatarUrl && /^https?:\/\//i.test(avatarUrl) ? avatarUrl : null,
    total_seconds: Math.max(0, Math.floor(totalSec || 0)),
    month_seconds: Math.max(0, Math.floor(monthSec || 0)),
    month_key: currentMonthKey(),
    total_plays: Math.max(0, Math.floor(totalPlays || 0)),
    top_artist: topArtist ? String(topArtist).slice(0, 60) : null,
    updated_at: new Date().toISOString(),
  };
  try {
    const post = await fetch(`${SOCIAL_URL}/rest/v1/listening_leaderboard`, {
      method: 'POST',
      headers: authHeaders(token, { 'Content-Type': 'application/json', Prefer: 'return=minimal' }),
      body: JSON.stringify(payload),
    });
    if (post.ok) return true;
    if (post.status === 409) {
      const { user_id, ...patchBody } = payload;
      const patch = await fetch(`${SOCIAL_URL}/rest/v1/listening_leaderboard?user_id=eq.${encodeURIComponent(session.userId)}`, {
        method: 'PATCH',
        headers: authHeaders(token, { 'Content-Type': 'application/json', Prefer: 'return=minimal' }),
        body: JSON.stringify(patchBody),
      });
      return patch.ok;
    }
    return false;
  } catch {
    return false;
  }
}

export async function fetchListeningLeaderboard(tab = 'MONTH', limit = 50) {
  const mKey = currentMonthKey();
  const query = tab === 'MONTH'
    ? `select=*&month_key=eq.${mKey}&order=month_seconds.desc,total_plays.desc&limit=${limit}`
    : `select=*&order=total_seconds.desc,total_plays.desc&limit=${limit}`;
  const byId = new Map();
  try {
    const [rLb, rDir] = await Promise.all([
      fetch(`${SOCIAL_URL}/rest/v1/listening_leaderboard?${query}`, { headers: { apikey: SOCIAL_KEY } }),
      fetch(`${SOCIAL_URL}/rest/v1/user_directory?select=*&order=updated_at.desc&limit=${limit}`, { headers: { apikey: SOCIAL_KEY } }),
    ]);
    if (rLb.ok) {
      for (const o of (await rLb.json()) || []) {
        if (!o?.user_id) continue;
        byId.set(o.user_id, {
          userId: o.user_id,
          friendCode: o.friend_code || friendCodeOf(o.user_id),
          displayName: o.display_name || 'Member',
          avatarUrl: o.avatar_url || null,
          totalSeconds: Math.max(0, Number(o.total_seconds || 0)),
          monthSeconds: o.month_key === mKey ? Math.max(0, Number(o.month_seconds || 0)) : 0,
          monthKey: o.month_key || mKey,
          totalPlays: Math.max(0, Number(o.total_plays || 0)),
          topArtist: o.top_artist || null,
        });
      }
    }
    if (rDir.ok) {
      for (const o of (await rDir.json()) || []) {
        if (!o?.user_id || byId.has(o.user_id)) continue;
        byId.set(o.user_id, {
          userId: o.user_id,
          friendCode: o.friend_code || friendCodeOf(o.user_id),
          displayName: o.display_name || 'Member',
          avatarUrl: o.avatar_url || null,
          totalSeconds: 0, monthSeconds: 0, monthKey: mKey, totalPlays: 0, topArtist: null,
        });
      }
    }
  } catch {}
  return [...byId.values()];
}

// ---- 5. Friends & Music Chat ----
export async function fetchFriends(session) {
  if (!session?.userId) return [];
  const token = await ensureSocialToken();
  if (!token) return [];
  try {
    const encMe = encodeURIComponent(session.userId);
    const res = await fetch(
      `${SOCIAL_URL}/rest/v1/friendships?select=*&or=(requester_id.eq.${encMe},addressee_id.eq.${encMe})`,
      { headers: authHeaders(token) },
    );
    if (!res.ok) return [];
    const rows = await res.json();
    const pairs = (rows || []).map((o) => {
      const otherId = o.requester_id === session.userId ? o.addressee_id : o.requester_id;
      return { otherId, status: o.status, incoming: o.addressee_id === session.userId };
    }).filter((x) => x.otherId);
    if (!pairs.length) return [];
    const idsParam = pairs.map((x) => encodeURIComponent(x.otherId)).join(',');
    const dirRes = await fetch(`${SOCIAL_URL}/rest/v1/user_directory?select=*&user_id=in.(${idsParam})`, { headers: { apikey: SOCIAL_KEY } });
    const dirMap = {};
    if (dirRes.ok) {
      for (const o of (await dirRes.json()) || []) dirMap[o.user_id] = o;
    }
    return pairs.map((p) => {
      const d = dirMap[p.otherId];
      return {
        userId: p.otherId,
        friendCode: d?.friend_code || friendCodeOf(p.otherId),
        displayName: d?.display_name || 'Bạn bè',
        avatarUrl: d?.avatar_url || null,
        status: p.status,
        incoming: p.incoming,
      };
    });
  } catch {
    return [];
  }
}

export async function searchDirectory(session, query) {
  const q = String(query || '').trim().replace(/^@/, '').replace(/[(),*"']/g, ' ').replace(/\s+/g, ' ').trim().slice(0, 48);
  if (!q) return [];
  try {
    const enc = encodeURIComponent(`*${q}*`);
    const res = await fetch(
      `${SOCIAL_URL}/rest/v1/user_directory?select=*&or=(friend_code.ilike.${enc},display_name.ilike.${enc})&limit=25`,
      { headers: { apikey: SOCIAL_KEY } },
    );
    if (!res.ok) return [];
    const arr = await res.json();
    return (arr || [])
      .filter((o) => o?.user_id && o.user_id !== session?.userId)
      .map((o) => ({
        userId: o.user_id, friendCode: o.friend_code || friendCodeOf(o.user_id),
        displayName: o.display_name || 'Member', avatarUrl: o.avatar_url || null,
        status: 'none', incoming: false,
      }));
  } catch {
    return [];
  }
}

export async function fetchSuggestedUsers(session, limit = 12) {
  try {
    const res = await fetch(`${SOCIAL_URL}/rest/v1/user_directory?select=*&order=updated_at.desc&limit=${limit + 2}`, { headers: { apikey: SOCIAL_KEY } });
    if (!res.ok) return [];
    const arr = await res.json();
    return (arr || [])
      .filter((o) => o?.user_id && o.user_id !== session?.userId)
      .slice(0, limit)
      .map((o) => ({
        userId: o.user_id, friendCode: o.friend_code || friendCodeOf(o.user_id),
        displayName: o.display_name || 'Member', avatarUrl: o.avatar_url || null,
        status: 'none', incoming: false,
      }));
  } catch {
    return [];
  }
}

export async function sendFriendRequest(session, addresseeId) {
  if (!session?.userId || !addresseeId || addresseeId === session.userId) return { ok: false, msg: 'Không hợp lệ' };
  const token = await ensureSocialToken();
  if (!token) return { ok: false, msg: 'Mất kết nối máy chủ bạn bè' };
  try {
    const encMe = encodeURIComponent(session.userId);
    const encOther = encodeURIComponent(addresseeId);
    const chk = await fetch(
      `${SOCIAL_URL}/rest/v1/friendships?select=status&requester_id=eq.${encOther}&addressee_id=eq.${encMe}&limit=1`,
      { headers: authHeaders(token) },
    );
    const rev = chk.ok ? (await chk.json())?.[0]?.status : null;
    if (rev === 'accepted') return { ok: true, msg: 'Hai bạn đã là bạn bè' };
    if (rev === 'pending') {
      await acceptFriend(session, addresseeId);
      return { ok: true, msg: 'Đã chấp nhận và trở thành bạn bè!' };
    }
    const post = await fetch(`${SOCIAL_URL}/rest/v1/friendships`, {
      method: 'POST',
      headers: authHeaders(token, { 'Content-Type': 'application/json', Prefer: 'return=minimal' }),
      body: JSON.stringify({ requester_id: session.userId, addressee_id: addresseeId }),
    });
    if (post.status === 409) return { ok: true, msg: 'Đã gửi lời mời trước đó' };
    return post.ok ? { ok: true, msg: 'Đã gửi lời mời kết bạn!' } : { ok: false, msg: `Lỗi (${post.status})` };
  } catch {
    return { ok: false, msg: 'Lỗi mạng' };
  }
}

export async function acceptFriend(session, requesterId) {
  if (!session?.userId || !requesterId) return false;
  const token = await ensureSocialToken();
  if (!token) return false;
  try {
    const res = await fetch(
      `${SOCIAL_URL}/rest/v1/friendships?requester_id=eq.${encodeURIComponent(requesterId)}&addressee_id=eq.${encodeURIComponent(session.userId)}`,
      {
        method: 'PATCH',
        headers: authHeaders(token, { 'Content-Type': 'application/json', Prefer: 'return=minimal' }),
        body: JSON.stringify({ status: 'accepted' }),
      },
    );
    return res.ok;
  } catch {
    return false;
  }
}

export async function fetchMusicChat(session, friendUserId, limit = 60) {
  if (!session?.userId || !friendUserId) return [];
  const token = await ensureSocialToken();
  if (!token) return [];
  try {
    const encMe = encodeURIComponent(session.userId);
    const encFr = encodeURIComponent(friendUserId);
    const filter = `or=(and(sender_id.eq.${encMe},receiver_id.eq.${encFr}),and(sender_id.eq.${encFr},receiver_id.eq.${encMe}))`;
    const res = await fetch(
      `${SOCIAL_URL}/rest/v1/shared_music?select=*&${filter}&item_kind=not.in.(${PROFILE_SHOWCASE_KIND},${PROFILE_LIKE_KIND})&order=created_at.asc&limit=${limit}`,
      { headers: authHeaders(token) },
    );
    if (!res.ok) return [];
    const arr = await res.json();
    return (arr || [])
      .filter((o) => Array.isArray(o?.payload?.tracks) && o.payload.tracks.length > 0)
      .map((o) => ({
        id: o.id || `${o.sender_id}:${o.created_at}`,
        senderId: o.sender_id,
        receiverId: o.receiver_id,
        senderName: o.sender_name || 'Member',
        itemKind: o.item_kind || 'bài hát',
        title: o.title || '',
        subtitle: o.subtitle || '',
        note: o.note || '',
        tracks: o.payload.tracks,
        createdAtMs: o.created_at ? Date.parse(o.created_at) || 0 : 0,
      }));
  } catch {
    return [];
  }
}

export async function shareMusicToFriend(session, receiverId, senderName, itemKind, title, subtitle, note, tracks) {
  if (!session?.userId || !receiverId || !tracks?.length) return false;
  const token = await ensureSocialToken();
  if (!token) return false;
  try {
    const res = await fetch(`${SOCIAL_URL}/rest/v1/shared_music`, {
      method: 'POST',
      headers: authHeaders(token, { 'Content-Type': 'application/json', Prefer: 'return=minimal' }),
      body: JSON.stringify({
        sender_id: session.userId,
        sender_name: String(senderName || session.displayName || 'Member').slice(0, 40),
        receiver_id: receiverId,
        item_kind: itemKind || 'bài hát',
        title: String(title || '').slice(0, 120),
        subtitle: String(subtitle || '').slice(0, 120),
        note: String(note || '').slice(0, 240),
        payload: {
          tracks: tracks.slice(0, 30).map((t) => ({
            id: t.id, title: t.title, artist: t.artist, durationSec: t.durationSec || 0,
            thumbUrl: t.thumbUrl || null, source: t.source || 'YOUTUBE', localUri: t.localUri || null,
          })),
        },
      }),
    });
    return res.ok;
  } catch {
    return false;
  }
}

// ---- 6. Community Music & Beat Store ----
export async function fetchCommunityTracks(kind = null, limit = 40) {
  try {
    const filter = kind ? `&kind=eq.${kind}` : '';
    const res = await fetch(
      `${SOCIAL_URL}/rest/v1/community_tracks?select=*${filter}&order=play_count.desc,created_at.desc&limit=${limit}`,
      { headers: { apikey: SOCIAL_KEY } },
    );
    if (!res.ok) return [];
    const arr = await res.json();
    return (arr || []).map((o) => ({
      id: o.id,
      kind: o.kind === 'beat' ? 'beat' : 'song',
      title: o.title || '',
      artist: o.artist || 'Member',
      genre: o.genre || 'New Wave',
      bpm: o.bpm != null ? Number(o.bpm) : null,
      audioUrl: o.audio_url || '',
      coverUrl: o.cover_url || null,
      playCount: Number(o.play_count || 0),
      uploaderName: o.uploader_name || 'Member',
    })).filter((x) => x.audioUrl);
  } catch {
    return [];
  }
}

export async function uploadCommunityAudio(session, file, { kind, title, artist, genre, bpm, uploaderName }) {
  if (!session?.userId || !file) throw new Error('Thiếu thông tin tệp hoặc tài khoản');
  if (file.size > 24 * 1024 * 1024) throw new Error('Tệp âm thanh tối đa 24 MB');
  const token = await ensureSocialToken();
  if (!token) throw new Error('Không kết nối được máy chủ cộng đồng');
  const ext = (file.name.split('.').pop() || 'mp3').toLowerCase().replace(/[^a-z0-9]/g, '') || 'mp3';
  const safeUid = session.userId.replace(/[^a-zA-Z0-9_-]/g, '');
  const path = `${safeUid}/${kind}_${Date.now()}.${ext}`;
  const up = await fetch(`${SOCIAL_URL}/storage/v1/object/community_audio/${path}`, {
    method: 'POST',
    headers: authHeaders(token, { 'Content-Type': file.type || 'audio/mpeg', 'x-upsert': 'true' }),
    body: file,
  });
  if (!up.ok) throw new Error(`Tải tệp lên lỗi (${up.status})`);
  const audioUrl = `${SOCIAL_URL}/storage/v1/object/public/community_audio/${path}`;
  const ins = await fetch(`${SOCIAL_URL}/rest/v1/community_tracks`, {
    method: 'POST',
    headers: authHeaders(token, { 'Content-Type': 'application/json', Prefer: 'return=representation' }),
    body: JSON.stringify({
      owner_uid: session.userId,
      uploader_name: String(uploaderName || session.displayName || 'Member').slice(0, 40),
      kind: kind === 'beat' ? 'beat' : 'song',
      title: String(title || '').trim().slice(0, 120),
      artist: String(artist || '').trim().slice(0, 80),
      genre: genre || 'New Wave',
      bpm: bpm ? Number(bpm) : null,
      audio_url: audioUrl,
      cover_url: session.avatarUrl || null,
    }),
  });
  if (!ins.ok) throw new Error(`Lưu thông tin lỗi (${ins.status})`);
  return (await ins.json())?.[0];
}

export function incrementCommunityPlay(communityTrackId) {
  const rawUuid = String(communityTrackId || '').replace(/^comm:/, '');
  if (rawUuid.length < 20) return;
  fetch(`${SOCIAL_URL}/rest/v1/rpc/increment_community_play`, {
    method: 'POST',
    headers: { apikey: SOCIAL_KEY, 'Content-Type': 'application/json' },
    body: JSON.stringify({ p_id: rawUuid }),
  }).catch(() => {});
}

export function formatArtistStandingBadge(st) {
  if (!st) return '';
  if ((st.totalListeners || 1) <= 1) return 'NGƯỜI NGHE #1 TIÊN PHONG · TOP 1%';
  if (st.rank === 1) return `NGƯỜI NGHE NHIỀU NHẤT #1 / ${st.totalListeners} · TOP 1%`;
  return `NGƯỜI NGHE NHIỀU THỨ #${st.rank} / ${st.totalListeners} · TOP ${Math.max(1, Math.min(99, st.topPercent || 1))}%`;
}

export function computeArtistListenerStanding(artistName, mySeconds, myUserId, showcasesMap = {}, leaderboard = []) {
  const normTarget = String(artistName || '').trim().toLowerCase();
  const mySec = Math.max(0, Math.floor(Number(mySeconds || 0)));
  const selfKey = myUserId ? String(myUserId) : '__self__';
  if (!normTarget) {
    return { artistName: '', rank: 1, totalListeners: 1, topPercent: 1, mySeconds: mySec, isCommunityVerified: false, badge: 'NGƯỜI NGHE #1 TIÊN PHONG · TOP 1%' };
  }
  const matches = (raw) => {
    const s = String(raw || '').trim().toLowerCase();
    return Boolean(s && (s === normTarget || s.includes(normTarget) || normTarget.includes(s)));
  };
  const byUser = new Map();
  const entries = showcasesMap instanceof Map ? showcasesMap.entries() : Object.entries(showcasesMap || {});
  for (const [uid, sc] of entries) {
    if (!uid || !sc) continue;
    const fromTop = (sc.topArtists || []).filter((a) => matches(a?.artist)).reduce((acc, a) => acc + Math.max(0, Number(a?.totalSec || 0)), 0);
    const fromRanked = (sc.rankedTracks || []).filter((t) => matches(t?.artist)).reduce((acc, t) => acc + Math.max(0, Number(t?.totalSec || 0)), 0);
    const sec = Math.max(fromTop, fromRanked);
    if (sec > 0) byUser.set(uid, Math.max(byUser.get(uid) || 0, sec));
  }
  for (const lb of (leaderboard || [])) {
    if (lb?.userId && matches(lb.topArtist) && !byUser.has(lb.userId)) {
      byUser.set(lb.userId, Math.max(60, Math.floor(Number(lb.totalSeconds || 0) / 4)));
    }
  }
  byUser.set(selfKey, Math.max(mySec, byUser.get(selfKey) || 0));
  const sorted = [...byUser.entries()].sort((a, b) => b[1] - a[1]);
  const rank = Math.max(1, sorted.findIndex(([k]) => k === selfKey) + 1);
  const totalListeners = Math.max(1, sorted.length);
  const topPercent = rank === 1 ? 1 : Math.max(1, Math.min(99, Math.ceil((rank * 100) / totalListeners)));
  const out = { artistName, rank, totalListeners, topPercent, mySeconds: mySec, isCommunityVerified: totalListeners > 1 };
  out.badge = formatArtistStandingBadge(out);
  return out;
}

export async function fetchArtistListenerStanding(artistName, mySeconds, myUserId) {
  if (!artistName) return computeArtistListenerStanding('', mySeconds, myUserId, {}, []);
  const [showcases, lb] = await Promise.all([
    fetchPublicProfileMap(200).catch(() => ({})),
    fetchListeningLeaderboard('ALL', 100).catch(() => []),
  ]);
  return computeArtistListenerStanding(artistName, mySeconds, myUserId, showcases, lb);
}
