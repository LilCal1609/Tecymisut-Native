// Tecymisut Smart Lyrics Engine for Windows & Web — 1:1 parity with Android LyricsClient.kt (v1.2.32)
// Handles YouTube Vietnamese titles, [offset:±N] LRC headers, duration + timestamp-span sanity scoring,
// and preserves distinct alternate synced versions for 1-tap switching (Studio ↔ MV).

const LRC_TAG = /\[(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?\]/g;
const LRC_OFFSET_TAG = /\[offset:\s*([+-]?\d+)\s*\]/i;
const BRACKET_NOISE = /\s*[(\[【][^)\]】]*(official|m\/v|mv|music video|lyric|audio|live|visualizer|feat\.?|ft\.?|prod\.?|ver\.?|version|remix|lofi|lo-fi|4k|hd|vietsub|karaoke|speed up|slowed|color coded|full|teaser|video|acoustic|cover)[^)\]】]*[)\]】]/gi;
const TRAILING_FEAT = /\s+(?:ft\.?|feat\.?|featuring|prod\.?\s*by|with)\s+.*$/i;
const GENERIC_ARTISTS = new Set([
  '', 'youtube music', 'various artists', 'unknown', 'unknown artist',
  'music', 'official', 'lyrics', 'lyric', 'audio', 'video', 'nhac', 'topic',
]);

const lyricsCache = new Map();

export function foldAscii(input) {
  return String(input || '')
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .replace(/[đĐ]/g, 'd')
    .toLowerCase()
    .replace(/[^a-z0-9\s]+/g, ' ')
    .replace(/\s+/g, ' ')
    .trim();
}

export function normalizeTitleAndArtist(rawTitle, rawArtist) {
  let title = String(rawTitle || '').split('|')[0].split('｜')[0].trim();
  let artist = String(rawArtist || '')
    .replace(/ - Topic/gi, '')
    .replace(/Official/gi, '')
    .replace(/VEVO/gi, '')
    .trim();

  const extracted = new Set();
  for (const m of title.matchAll(/(?:ft\.?|feat\.?|featuring)\s+([^)\]】|]+)/gi)) {
    for (const part of m[1].split(/,|&|\s+x\s+|;/i)) {
      const clean = part.trim();
      if (clean) extracted.add(clean);
    }
  }

  const dashParts = title.split(/\s+[-–—]\s+/).map((s) => s.trim()).filter(Boolean);
  if (dashParts.length >= 2) {
    const leftNorm = foldAscii(dashParts[0]);
    const artNorm = foldAscii(artist);
    if (!artNorm || artNorm === 'youtube music' || leftNorm.includes(artNorm) || artNorm.includes(leftNorm)) {
      if (!artNorm || artNorm === 'youtube music') artist = dashParts[0];
      extracted.add(dashParts[0]);
      title = dashParts.slice(1).join(' - ');
    } else {
      const rightNorm = foldAscii(dashParts[dashParts.length - 1]);
      if (rightNorm.includes(artNorm) || artNorm.includes(rightNorm)) {
        extracted.add(dashParts[dashParts.length - 1]);
        title = dashParts.slice(0, -1).join(' - ');
      }
    }
  }

  title = title.replace(BRACKET_NOISE, ' ').replace(TRAILING_FEAT, '').replace(/\s+/g, ' ').replace(/^[\s\-–—"']+|[\s\-–—"']+$/g, '');
  if (!title) title = String(rawTitle || '').trim();

  const splitArts = (s) => String(s || '').split(/,|&|;|\s+x\s+|\s+ft\.|\s+feat\.|·|•|\|/i).map((x) => x.trim()).filter(Boolean);
  const artistParts = splitArts(artist).filter((x) => x.toLowerCase() !== 'youtube music');
  const primaryArtist = artistParts[0] || '';
  const seen = new Set();
  const allArtists = [];
  for (const a of [...artistParts, ...extracted].flatMap(splitArts)) {
    const f = foldAscii(a);
    if (!GENERIC_ARTISTS.has(f) && !seen.has(f)) {
      seen.add(f);
      allArtists.push(a);
    }
  }
  return { title, artist: primaryArtist, allArtists };
}

export function parseLrc(raw) {
  const str = String(raw || '');
  const offMatch = str.match(LRC_OFFSET_TAG);
  const offsetMs = offMatch ? Number(offMatch[1]) || 0 : 0;
  const out = [];
  for (const line of str.split(/\r?\n/)) {
    const matches = [...line.matchAll(LRC_TAG)];
    if (!matches.length) continue;
    const text = line.replace(LRC_TAG, '').trim();
    if (!text) continue;
    for (const m of matches) {
      const min = Number(m[1]);
      const sec = Number(m[2]);
      const frac = m[3] || '';
      const ms = frac.length === 1 ? Number(frac) * 100 : frac.length === 2 ? Number(frac) * 10 : frac.length === 3 ? Number(frac) : 0;
      const rawMs = (min * 60 + sec) * 1000 + ms;
      out.push({ timeMs: Math.max(0, rawMs - offsetMs), text });
    }
  }
  return out.sort((a, b) => a.timeMs - b.timeMs);
}

function parseItem(item) {
  if (!item || typeof item !== 'object') return null;
  if (item.syncedLyrics && item.syncedLyrics !== 'null') {
    const lines = parseLrc(item.syncedLyrics);
    if (lines.length) return { synced: true, lines };
  }
  if (item.plainLyrics && item.plainLyrics !== 'null') {
    const lines = String(item.plainLyrics).split(/\r?\n/).map((s) => s.trim()).filter(Boolean).map((text) => ({ timeMs: -1, text }));
    if (lines.length) return { synced: false, lines };
  }
  return null;
}

function artistMatchScore(wantArtists, candArtists) {
  if (!wantArtists.length) return 0;
  if (!candArtists.length) return -1;
  let best = -1;
  for (const wa of wantArtists) {
    const waC = wa.replace(/\s+/g, '');
    const waTok = new Set(wa.split(' ').filter((x) => x.length >= 2));
    for (const ca of candArtists) {
      const caC = ca.replace(/\s+/g, '');
      if (ca === wa || (waC.length >= 3 && caC === waC)) return 55;
      if (waC.length >= 3 && caC.length >= 3 && (caC.includes(waC) || waC.includes(caC))) {
        const ratio = Math.min(waC.length, caC.length) / Math.max(waC.length, caC.length);
        if (ratio >= 0.55) { best = Math.max(best, 38); continue; }
      }
      if (waTok.size) {
        const caTok = new Set(ca.split(' ').filter((x) => x.length >= 2));
        if (caTok.size) {
          let overlap = 0;
          for (const t of waTok) if (caTok.has(t)) overlap++;
          if ((overlap * 100) / Math.max(waTok.size, caTok.size) >= 60) best = Math.max(best, 35);
        }
      }
    }
  }
  return best;
}

export function pickBestCandidateWithScore(arr, targetTitle, targetArtist, durationSec = 0, extraArtists = []) {
  const wantTitle = foldAscii(targetTitle);
  if (!wantTitle) return null;
  const wantTokens = new Set(wantTitle.split(' ').filter(Boolean));
  const wantArtists = [...new Set(
    [targetArtist, ...extraArtists]
      .flatMap((s) => String(s || '').split(/,|&|;|\s+x\s+|·|•/i))
      .map(foldAscii)
      .filter((x) => !GENERIC_ARTISTS.has(x))
  )];

  const syncedScored = [];
  let bestPlain = null;
  let bestPlainScore = -1e9;

  for (const item of arr || []) {
    const parsed = parseItem(item);
    if (!parsed) continue;
    const candClean = normalizeTitleAndArtist(item.trackName || '', item.artistName || '');
    const candTitle = foldAscii(candClean.title);
    if (!candTitle) continue;
    const candArtists = [...new Set(
      [item.artistName, candClean.artist, ...candClean.allArtists]
        .flatMap((s) => String(s || '').split(/,|&|;|\s+x\s+|·|•/i))
        .map(foldAscii)
        .filter((x) => !GENERIC_ARTISTS.has(x))
    )];

    let titleScore = 0;
    if (candTitle === wantTitle) {
      titleScore = 100;
    } else if ((candTitle.includes(wantTitle) || wantTitle.includes(candTitle)) && (Math.min(candTitle.length, wantTitle.length) / Math.max(candTitle.length, wantTitle.length)) >= 0.65) {
      titleScore = 78;
    } else {
      const candTok = new Set(candTitle.split(' ').filter(Boolean));
      let overlap = 0;
      for (const t of wantTokens) if (candTok.has(t)) overlap++;
      const recall = wantTokens.size ? overlap / wantTokens.size : 0;
      const prec = candTok.size ? overlap / candTok.size : 0;
      if (overlap > 0 && recall >= 0.75 && prec >= 0.65) titleScore = Math.floor((recall + prec) * 35);
      else continue;
    }

    const artScore = artistMatchScore(wantArtists, candArtists);
    if (wantArtists.length && artScore < 0) continue;

    let score = titleScore + artScore;
    const dur = Math.floor(Number(item.duration || 0));
    if (durationSec > 0 && dur > 0) {
      const diff = Math.abs(dur - durationSec);
      if (diff > 35) continue;
      score += diff <= 2 ? 70 : diff <= 5 ? 50 : diff <= 10 ? 20 : diff <= 18 ? -10 : -45;
    } else if (durationSec > 0 && dur <= 0) {
      score -= 10;
    }

    if (parsed.synced) {
      if (parsed.lines.length < 4) score -= 50;
      const refDur = durationSec > 0 ? durationSec : dur;
      if (refDur >= 30 && parsed.lines.length) {
        const lastSec = Math.floor(parsed.lines[parsed.lines.length - 1].timeMs / 1000);
        const firstSec = Math.floor(parsed.lines[0].timeMs / 1000);
        if (lastSec > refDur + 8) score -= 75;
        else if (refDur - lastSec <= 18) score += 32;
        else if (refDur - lastSec <= 28) score += 8;
        else score -= 30;
        if (refDur >= 60 && (lastSec - firstSec) < Math.floor(refDur * 0.25)) score -= 40;
      }
    }

    if (score < 60) continue;
    if (parsed.synced) syncedScored.push({ data: parsed, score });
    else if (score > bestPlainScore) { bestPlainScore = score; bestPlain = parsed; }
  }

  syncedScored.sort((a, b) => b.score - a.score);
  const top = syncedScored[0];
  if (top && (!bestPlain || top.score >= bestPlainScore - 15)) {
    const alternates = [];
    const seenTiming = new Set();
    for (const c of syncedScored) {
      const fB = Math.floor((c.data.lines[0]?.timeMs || 0) / 2000);
      const lB = Math.floor((c.data.lines[c.data.lines.length - 1]?.timeMs || 0) / 2000);
      const k = `${fB}:${lB}`;
      if (!seenTiming.has(k)) {
        seenTiming.add(k);
        alternates.push(c.data.lines);
        if (alternates.length >= 4) break;
      }
    }
    return { data: { ...top.data, alternates }, score: top.score };
  }
  return bestPlain ? { data: { ...bestPlain, alternates: [] }, score: bestPlainScore } : null;
}

export function pickBestCandidate(arr, targetTitle, targetArtist, durationSec = 0, extraArtists = []) {
  return pickBestCandidateWithScore(arr, targetTitle, targetArtist, durationSec, extraArtists)?.data || null;
}

export function activeLineIndex(lines, posMs) {
  if (!lines?.length) return -1;
  const target = posMs + 120; // 120ms lookahead matching Android
  let active = -1;
  for (let i = 0; i < lines.length; i++) {
    const t = lines[i].timeMs;
    if (t >= 0 && t <= target) active = i;
    else if (t > target) break;
  }
  return active;
}

export async function fetchSmartLyrics(track, overrideDurationSec = 0) {
  const durSec = Math.floor(overrideDurationSec || track?.durationSec || 0);
  const cacheKey = `${track?.id}:${durSec}`;
  if (lyricsCache.has(cacheKey)) return lyricsCache.get(cacheKey);

  const q = normalizeTitleAndArtist(track?.title || '', track?.artist || '');
  const pooled = [];
  const seenIds = new Set();
  const merge = (items) => {
    for (const it of items || []) {
      if (!it || typeof it !== 'object') continue;
      const key = it.id ? String(it.id) : `${it.trackName}|${it.artistName}|${it.duration}|${String(it.syncedLyrics || '').slice(0, 32)}`;
      if (!seenIds.has(key)) { seenIds.add(key); pooled.push(it); }
    }
  };

  try {
    const getParams = new URLSearchParams({ track_name: q.title });
    if (q.artist) getParams.set('artist_name', q.artist);
    if (durSec > 0) getParams.set('duration', String(durSec));
    const r = await fetch(`https://lrclib.net/api/get?${getParams}`);
    if (r.ok) merge([await r.json()]);
  } catch {}

  if (q.artist) {
    try {
      const sp = new URLSearchParams({ track_name: q.title, artist_name: q.artist });
      const r = await fetch(`https://lrclib.net/api/search?${sp}`);
      if (r.ok) merge(await r.json());
    } catch {}
  }

  const early = pickBestCandidateWithScore(pooled, q.title, q.artist, durSec, q.allArtists);
  if (!early || !early.data.synced || early.score < 200) {
    const asciiTitle = foldAscii(q.title);
    const asciiArtist = foldAscii(q.artist);
    const queries = [...new Set([
      q.artist ? `${q.title} ${q.artist}` : '',
      q.title,
      asciiTitle && asciiTitle !== q.title.toLowerCase() && asciiArtist ? `${asciiTitle} ${asciiArtist}` : '',
      asciiTitle && asciiTitle !== q.title.toLowerCase() ? asciiTitle : '',
    ].filter(Boolean))];
    for (const qs of queries) {
      try {
        const r = await fetch(`https://lrclib.net/api/search?q=${encodeURIComponent(qs)}`);
        if (r.ok) merge(await r.json());
      } catch {}
      const chk = pickBestCandidateWithScore(pooled, q.title, q.artist, durSec, q.allArtists);
      if (chk && chk.data.synced && chk.score >= 200) break;
    }
  }

  // Chạy song song Apple Music TTML + NetEase/YouTube Music (Tauri) cùng LRCLIB rồi chấm điểm chọn bản khớp chuẩn nhất!
  const [appleCand, extraDesktop] = await Promise.all([
    fetchAppleTtmlCandidate(q.title, q.artist, durSec),
    fetchExtraDesktopSources(track, q, durSec),
  ]);

  const lrcPair = pickBestCandidateWithScore(pooled, q.title, q.artist, durSec, q.allArtists);
  const syncedPool = [];
  if (lrcPair && lrcPair.data.synced && isUsableSyncedLrc(lrcPair.data.lines, durSec)) {
    syncedPool.push({ lines: lrcPair.data.lines, score: lrcPair.score });
    (lrcPair.data.alternates || []).slice(1).forEach((alt, idx) => {
      if (isUsableSyncedLrc(alt, durSec)) syncedPool.push({ lines: alt, score: lrcPair.score - 6 - idx * 3 });
    });
  }
  if (appleCand) syncedPool.push(appleCand);
  for (const ne of extraDesktop.neteaseCands) syncedPool.push(ne);

  let resolved = null;
  if (syncedPool.length) {
    syncedPool.sort((a, b) => b.score - a.score);
    const distinctAlts = [];
    const seenTiming = new Set();
    for (const c of syncedPool) {
      const fB = Math.floor((c.lines[0]?.timeMs || 0) / 2000);
      const lB = Math.floor((c.lines[c.lines.length - 1]?.timeMs || 0) / 2000);
      const key = `${fB}:${lB}:${Math.floor(c.lines.length / 4)}`;
      if (!seenTiming.has(key)) {
        seenTiming.add(key);
        distinctAlts.push(c.lines);
        if (distinctAlts.length >= 6) break;
      }
    }
    resolved = { synced: true, lines: distinctAlts[0], alternates: distinctAlts };
  }

  if (!resolved) {
    const curated = lookupCuratedNewWaveLyrics(track, durSec);
    if (curated) {
      resolved = curated;
    } else if (extraDesktop.ytMusicText) {
      resolved = buildTimedLyricsFromRawText(extraDesktop.ytMusicText, durSec || track.durationSec || 0);
    }
    if (!resolved) {
      const fromYt = await fetchYouTubeCommentLyrics(track, durSec);
      if (fromYt) {
        resolved = fromYt;
      } else if (lrcPair?.data?.lines?.length) {
        const rawText = lrcPair.data.lines.map((l) => l.text).join('\n');
        resolved = buildTimedLyricsFromRawText(rawText, durSec || track.durationSec || 0) || lrcPair.data;
      }
    }
  }
  if (resolved) lyricsCache.set(cacheKey, resolved);
  return resolved;
}

const NETEASE_CREDIT_RE = /^(?:作词|作曲|编曲|制作人|混音|母带|Lyricist|Composer|Arranger|Producer)\s*[:：]/i;

export function parseTtmlTimestampMs(raw) {
  const s = String(raw || '').trim().replace(/s$/i, '');
  if (!s) return null;
  const parts = s.split(':');
  if (parts.length === 1) {
    const v = Number(parts[0]);
    return Number.isFinite(v) ? Math.max(0, Math.round(v * 1000)) : null;
  }
  if (parts.length === 2) {
    const v = Number(parts[0]) * 60 + Number(parts[1]);
    return Number.isFinite(v) ? Math.max(0, Math.round(v * 1000)) : null;
  }
  if (parts.length === 3) {
    const v = Number(parts[0]) * 3600 + Number(parts[1]) * 60 + Number(parts[2]);
    return Number.isFinite(v) ? Math.max(0, Math.round(v * 1000)) : null;
  }
  return null;
}

export function parseTtml(ttml) {
  if (!ttml) return [];
  const out = [];
  const re = /<p\b[^>]*\bbegin="([^"]+)"[^>]*>([\s\S]*?)<\/p>/gi;
  for (const m of String(ttml).matchAll(re)) {
    const ms = parseTtmlTimestampMs(m[1]);
    if (ms === null) continue;
    const text = m[2]
      .replace(/<[^>]+>/g, ' ')
      .replace(/&amp;/g, '&').replace(/&lt;/g, '<').replace(/&gt;/g, '>')
      .replace(/&quot;/g, '"').replace(/&apos;|&#39;|&#x27;/g, "'")
      .replace(/\s+/g, ' ').trim();
    if (text) out.push({ timeMs: ms, text });
  }
  return out.sort((a, b) => a.timeMs - b.timeMs);
}

function scoreExternalSynced(source, lines, targetDurSec, candDurSec, baseBonus) {
  let score = baseBonus;
  const refDur = targetDurSec > 0 ? targetDurSec : candDurSec;
  if (refDur >= 30 && lines.length) {
    const firstSec = Math.floor(lines[0].timeMs / 1000);
    const lastSec = Math.floor(lines[lines.length - 1].timeMs / 1000);
    if (lastSec > refDur + 8) score -= 80;
    else if (refDur - lastSec >= 0 && refDur - lastSec <= 18) score += 34;
    else if (refDur - lastSec <= 28) score += 10;
    else score -= 28;
    if (refDur >= 60 && (lastSec - firstSec) < Math.floor(refDur * 0.25)) score -= 40;
  }
  if (source === 'Apple' && lines.length >= 8) score += 10;
  return score;
}

async function fetchAppleTtmlCandidate(title, artist, durSec) {
  if (!title) return null;
  try {
    const sp = new URLSearchParams({ s: title });
    if (artist) sp.set('a', artist);
    if (durSec > 0) sp.set('d', String(durSec));
    const r = await fetch(`https://lyrics-api.boidu.dev/getLyrics?${sp}`, { signal: AbortSignal.timeout?.(4500) });
    if (!r.ok) return null;
    const j = await r.json();
    const lines = parseTtml(j?.ttml || '');
    if (!isUsableSyncedLrc(lines, durSec)) return null;
    return { lines, score: scoreExternalSynced('Apple', lines, durSec, durSec, 228) };
  } catch {
    return null;
  }
}

async function fetchExtraDesktopSources(track, q, durSec) {
  const empty = { neteaseCands: [], ytMusicText: '' };
  try {
    const inv = typeof window !== 'undefined' ? window.__TAURI__?.core?.invoke : null;
    if (!inv) return empty;
    const res = await inv('fetch_extra_lyrics_sources', {
      videoId: String(track?.id || ''),
      title: String(q.title || ''),
      artist: String(q.artist || ''),
    });
    if (!res) return empty;
    const wantTitle = foldAscii(q.title);
    const wantArtists = [...new Set([q.artist, ...(q.allArtists || [])].map(foldAscii).filter(Boolean))];
    const neteaseCands = [];
    for (const s of res.netease || []) {
      const candName = foldAscii(s.name);
      if (!candName) continue;
      const titleOk = candName === wantTitle ||
        ((candName.includes(wantTitle) || wantTitle.includes(candName)) &&
          Math.min(candName.length, wantTitle.length) / Math.max(candName.length, wantTitle.length) >= 0.62);
      if (!titleOk) continue;
      const candArts = (s.artists || []).map(foldAscii).filter(Boolean);
      const artOk = !wantArtists.length || wantArtists.some((wa) => candArts.some((ca) => ca === wa || ca.includes(wa) || wa.includes(ca)));
      if (!artOk) continue;
      const candDur = Number(s.durationSec || 0);
      if (durSec > 0 && candDur > 0 && Math.abs(candDur - durSec) > 32) continue;
      const lines = parseLrc(s.lrc || '').filter((l) => !NETEASE_CREDIT_RE.test(l.text));
      if (!isUsableSyncedLrc(lines, durSec)) continue;
      let ms = candName === wantTitle ? 110 : 80;
      if (durSec > 0 && candDur > 0) {
        const diff = Math.abs(candDur - durSec);
        ms += diff <= 2 ? 75 : diff <= 5 ? 55 : diff <= 12 ? 25 : -15;
      }
      neteaseCands.push({ lines, score: scoreExternalSynced('NetEase', lines, durSec, candDur, ms + 48) });
    }
    return { neteaseCands, ytMusicText: String(res.ytMusicText || '') };
  } catch {
    return empty;
  }
}

export function isUsableSyncedLrc(lines, durationSec = 0) {
  if (!Array.isArray(lines) || lines.length < 3) return false;
  const valid = lines.filter((l) => Number(l?.timeMs) >= 0);
  if (valid.length < 3) return false;
  const distinctBuckets = new Set(valid.map((l) => Math.floor(l.timeMs / 500))).size;
  if (distinctBuckets < 3) return false;
  const firstMs = valid[0].timeMs;
  const lastMs = valid[valid.length - 1].timeMs;
  const spanMs = lastMs - firstMs;
  if (spanMs < 8000) return false;
  if (durationSec >= 45) {
    const durMs = durationSec * 1000;
    if (firstMs > durMs - 5000) return false;
    if (spanMs < durMs * 0.14) return false;
  }
  return true;
}

// ---- Kho lời New Wave tuyển chọn + Trích xuất & canh nhịp tự động từ bình luận/mô tả YouTube ----
const NW_LYRIC_HEADER_RE = /^\s*(?:[▶►•*\-—~]+\s*)?(?:lyrics?|lời(?:\s+bài\s+hát)?)\s*[:：\-]?\s*$/i;
const NW_INLINE_TS_RE = /^\s*(?:\[)?(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?(?:])?\s*[-–|:]?\s*(.+)$/;
const NW_SECTION_TAG_RE = /^\s*[\[(\{]?\s*(?:intro|outro|verse|chorus|pre-?chorus|hook|bridge|ver|điệp khúc|melody|rap|x\d+)[^\])}]*[\])}]?\s*:?\s*$/i;
const NW_CREDIT_NOISE_RE = /(?:https?:\/\/|www\.|@\w+|©|\(c\)|copyright|do not reup|theo dõi|contact|booking|facebook|instagram|tiktok|spotify|soundcloud|stream\s*:|prod\.?\s*by|produce\s*by|producer\s*:|mix(?:ing)?\s*(?:&|and)?\s*master|mastering\s*by|director\s*:|camera|editor|colorist|artwork|compose\s*by|video\s*by|writer\s*:|vocal\s*artist|===)/i;
const NW_MULTI_HASHTAG_RE = /(?:^|\s)#\S+\s+#\S+/;

const CURATED_NEW_WAVE_SONGS = [
  {
    ids: ['KR-N6YTciKc'],
    titles: ['in another life', 'kitty im sorry'],
    artists: ['lil liem', 'kiddi'],
    dur: 207, intro: 14, outro: 12,
    raw: `Anh đã phải cố để quên đi tình cảm ngày hôm ấy
Cô đơn kia anh lại viết vào trang giấy
Anh bỏ quên bản thân anh bên trong đấy

Em nói em không muốn yêu nên là quên đi anh nhé
Anh chẳng hiểu sao em quay đi nhanh thế
Anh nghĩ em không muốn anh ở ngay kế

She said I love KIDDI
I just want to hear your voice my sweetie
Yeah my heart em lấy đi
Sâu trong đôi mắt anh baby em nghĩ gì?

Nhắm đôi mắt để thấy em đi
Cô ấy nói nhắm mắt để thấy em đi
Nhưng có ai đã đến và cướp em đi
Shawty anh cũng đâu muốn phải chia ly

Em nói sâu trong em anh thấy được gì?
Bae anh cũng chẳng nhìn thấy được gì
Cơ hội thật tuyệt để thấy em đi
Giọt mưa rơi xuống làm ướt đôi mi

Anh đã phải cố để quên đi tình cảm ngày hôm ấy
Cô đơn kia anh lại viết vào trang giấy
Anh bỏ quên bản thân anh bên trong đấy

Em nói em không muốn yêu nên là quên đi anh nhé
Anh chẳng hiểu sao em quay đi nhanh thế
Anh nghĩ em không muốn anh ở ngay kế

She said I love KIDDI
I just want to hear your voice my sweetie
Yeah my heart em lấy đi
Sâu trong đôi mắt anh baby em nghĩ gì?

Yeah
Nhìn vào sâu trong đôi mắt anh baby ơi em nghĩ gì?
Tại sao em lại bước đi khiến con tim anh lại nghĩ suy?
Vì anh không giỏi nói yêu nên em rất ghét người như mình
Em vẫn quay lưng đi về phía kia mặc cho anh mong cầu
Em, em, em ở lại đây (ở lại đây)
Sao em lại xa rồi (sao em lại xa rồi)
Em, em nói em xin lỗi (em nói em xin lỗi)
Em nói em xin lỗi

Kitty, I'm sorry
Anh đã bảo nỗi nhớ biến đi
Dù em ở phía đâu
Thì sẽ mãi có anh ở phía sau
Em có thể ra đi
Hoặc ở lại vì có nhau
Anh biết đó cũng chỉ là cảm xúc của em mà
Anh biết sau tất cả ta là người nhà

Nên anh không giận em đâu
Anh nguyện trò chuyện đêm thâu
Anh muốn gặp nàng nhiều hơn vì chỉ muốn được nhìn thấy nàng được thêm lâu
Hy vọng thời gian đừng trôi mau
Mình vẫn nói chuyện dù chỉ vài ba câu
Mong em đừng gây đớn đau
Anh cũng đã chịu đớn đau quá nhiều rồi

Đau, yeah
Đau, yeah
Đau, yeah
So I'm fucking đau, yeah
Đau, yeah
Đau, yeah
I'm so fucking đau, yeah
Đau, yeah
Đau, yeah
I'm so fucking đau, yeah
Đau, yeah
Đau, yeah`,
  },
  {
    ids: ['M1BSlH9Prvc'],
    titles: ['i knew'],
    artists: ['lil liem'],
    dur: 147, intro: 13, outro: 11,
    raw: `burnin' in my mind
em đang yêu ai
sao buông câu chia tay
em chẳng yêu thương ai

em bảo là em muốn quay trở lại về tuổi thanh xuân
em không muốn bản thân bám víu vào những trạng thái mông lung
anh hỏi em suy nghĩ vạn lần là em yêu anh là đúng ?
em bảo anh ơi đừng suy nghĩ nhiều mà, đừng suy nghĩ lung tung

em hỏi anh đang ở chốn nào? anh có biết đâu
vô vàn câu hỏi, tại sao ta đánh mất nhau
nếu mà ngay từ không yêu tại sao lại đến với nhau
em ơi đừng đùa nghịch anh mà trái tim của anh cũng biết đau

quên đi tất cả, anh cho cuộc đời hối hả
anh đang sống cho tương lai, để bản thân không vất vả

quên đi ngày tháng anh và em tay nắm tay
bụi tháng 8 gió khẽ bay, tình yêu năm ấy đắm say

anh chỉ biết ngày hôm đó anh yêu rất nhiều và xém nữa đã để cho con tim của mình ở lại
trông thật khờ dại, như kẻ lãng du đi tìm tình
trông thật thảm hại

burnin' in my mind
em đang yêu ai
sao buông câu chia tay
em chẳng yêu thương ai

cô ấy gọi, cô ấy nói: cô ấy nhớ tao
cô ấy lộng lẫy, cô ấy đẹp như là ánh sao
cô ấy nói rằng em thật sự rất là nhớ anh
oh fuck that shit, tao tỉnh dậy từ trong giấc mơ`,
  },
  {
    ids: ['idrRk4Kzcjo', 'PBXUtMTSbcI'],
    titles: ['mong huyen'],
    artists: ['eren'],
    dur: 188, intro: 18, outro: 16,
    raw: `Những hạt mưa chôn giấu
Tiếng nói của em tưởng chừng đâu đây
Đưa vội tay nắm lấy
Nụ cười của em từng làm anh say
Anh đã mất em
Chợt nhận ra mọi thứ
Đã qua lâu rồi
Chìm vào bóng đêm
Lòng cảm thấy nhói nhen
Vì những lầm lỗi

Thế giới này quá rộng lớn
Biết đi đến đâu tìm em
Vì con tim này đã tổn thương
Chơi vơi giữa một cuộc đời
Anh biết mình đã từng sai
Mênh mông giữa cả vùng trời
Khi em đi rồi chẳng còn ai
Chôn vùi tại đây những mơ màng
Kỉ niệm hoá đống tro tàn
Anh nhận ra mình chẳng thể
Quên em trong mơ dù chỉ một lần
Một lần thôi
Dù chỉ một lần bên người nữa thôi`,
  },
  {
    ids: ['v_RyiN3nEC0'],
    titles: ['anh se'],
    artists: ['eren'],
    dur: 164, intro: 14, outro: 12,
    raw: `Dù chỉ một đêm nữa thôi
Được ở bên người
Lặng nhìn giọt lệ ở trên khóe môi
Không nói nên lời
Cuộc tình mình đành phải như thế thôi
Nắng ấm xa rời
Dù chỉ còn lại một đêm cuối thôi
Anh vẫn yêu người
Chờ người trở về cùng tia nắng mai
Em đã bên ai
Vụn vỡ hết bao nhiêu ký ức xưa
Về anh với em
Tìm kiếm mãi chẳng thấy cơn mưa kia rơi khi mùa đông
Để khúc ca này cất lên con tim em có buồn không

Anh sẽ mãi
Chờ đợi ngày em đến mãi
Dù cuộc tình đầy chông gai
Liệu rằng người ở bên ai
Bầu trời nay mưa vẫn rơi
Khi nào thì em đến nơi
Cuộc gọi chẳng ai cất lời
Con tim này như chết rồi
Lần này thì
Anh sẽ mãi
Liệu rằng người có bên ai
Chờ đợi ngày em đến mãi
Anh nghĩ mình cũng đã sai
Khi nào thì em đến nơi
Bầu trời này mưa vẫn rơi
Cuộc gọi chẳng ai cất lời
Con tim này như chết rồi

Nói đi em
Cho lòng nhẹ vơi
Đi từng cơn sầu
Nói đi em
Khi nhìn mưa rơi
Cùng chờ đợi ngày người về như tháng năm xưa ta bên cạnh nhau
Đừng để giọt buồn ở trên khóe mi con tim anh rất đau`,
  },
  {
    ids: ['SjX9Qf3CC4w'],
    titles: ['wave'],
    artists: ['hoo', 'thanhluan'],
    dur: 133, intro: 11, outro: 9,
    raw: `Anh muốn ánh mắt hai ta chạm nhau
Anh muốn đôi tay anh trên đôi môi em
Khiêu vũ cùng nhau trong màn đêm
Khoảnh khắc này em chẳng thể quên
Nụ hôn dưới ánh đèn, thành phố này có em
Chạm lấy đôi tay mềm, chỉ có
Một điệu nhạc thâu đêm
Đôi môi của anh hòa quyện với em
Giữa tiếng sóng bên lấp lánh những ánh sao
Chỉ có em, anh chỉ có em babi
Họa lên ngàn bức tranh, đôi mắt của em là đại dương xanh
Sâu thẳm vào tâm trí, hàng ngàn nỗi buồn anh muốn xóa tan

Tình yêu anh là sóng biển vỗ về trái tim em
Dữ dội sao thật mãnh liệt diving in your heart
Nhẹ nhàng hương thật say nồng
Anh muốn bên em được không
Diving in your soul, sâu thật sâu vào tâm hồn
Anh như là sóng biển, sóng biển, sóng biển trôi em vào tim em
Em như là bờ cát trắng khiến anh muốn vỗ về mỗi đêm
Anh như là sóng biển, sóng biển, sóng biển trôi em vào tim em
Em như là một ngôi sao lấp lánh giữa những ánh đèn

So baby tell me, hương hoa hay là em khiến anh phải say mềm
Giữa ánh sáng và đêm đen, tia nắng của hoàng hôn khiến cho anh lại càng nhớ em
Mắt em anh muốn giữ lại những thước phim giữa những tiếng sóng biển
Nói anh nghe điều gì là đẹp nhất, chính em chính là em

Tình yêu anh là sóng biển vỗ về trái tim em
Dữ dội sao thật mãnh liệt diving in your heart
Nhẹ nhàng hương thật say nồng
Anh muốn bên em được không
Diving in your soul, sâu thật sâu vào tâm hồn
Anh như là sóng biển, sóng biển, sóng biển trôi em vào tim em
Em như là bờ cát trắng khiến anh muốn vỗ về mỗi đêm
Anh như là sóng biển, sóng biển, sóng biển trôi em vào tim em
Em như là một ngôi sao lấp lánh giữa những ánh đèn`,
  },
  {
    ids: ['eFn9WqEZC8E'],
    titles: ['giac ngu la thien duong'],
    artists: ['hoo', 'kewwi'],
    dur: 184, intro: 14, outro: 12,
    raw: `Mở tung cánh cửa em lại chợt bật khóc
Nụ cười thật giản đơn sao em lại thấy khó
Giữ ánh nắng vào tim, cứu lấy bản thân trong màn đêm
"Ngày bé trông thật vui", "em muốn quay trở về ngày còn thơ"
Giấc ngủ là thiên đường, em sẽ mơ điều em ước
Những nỗi đau này ai hiểu được, ánh bình minh ở phía trước
Cá bơi bơi giữa đại dương, liệu có thể yên bình giữa những tổn thương
Vết thương ngay ở trước gương
Thời gian có thể lành đi nhưng tại sao em vẫn còn suy nghĩ
Gói ghém những giấc mơ vào bầu trời bao la
Vậy phải mất thêm bao lâu tìm một nơi để gọi là nhà
Tự nhủ với bản thân rồi sẽ ổn hơn thôi
Giọt nước mắt cũng sẽ lăn theo dòng thời gian trôi

Giấc ngủ là thiên đường, em sẽ mơ điều em ước
Những nỗi đau này ai hiểu được, ánh bình minh ở phía trước
Giấc ngủ là thiên đường, yên bình ngay khi em nhắm mặt
Triệu hạt mưa này càng thắt chặt, tinh thần em liệu ổn hơn chắc?

Chẳng muốn thấy thêm những vết sẹo nổi trên da, em biết mà
Chỉ vì tá vết thương cứ dày vò đôi ta, ôi xót xa
Bỏ đi hết đống thuốc lá ấy cùng với cả dao tem
Anh nào muốn cô gái anh mến sẽ phải chịu đau thêm
Từng kí ức với những đứa khốn cứ tìm nàng bao đêm
Hãy yên giấc mà ngủ ngon nhé anh vẫn đằng sau em
Đừng khóc vì những điều xui
Mà khóc vì những niềm vui
Tạm ta bỏ qua phiền lo
Giờ phải ôm và yêu chiều tôi
Đừng đắm chìm trong làn khói
Mỗi khi mà em lẻ loi
Cần chi người cứ việc order
Tiền phí là môi kề môi
Baby chỉ cần mình cùng fly to the moon
Ta sẽ bay lên khi hoàng hôn xuống
Baby chỉ cần mình cùng fly to the moon
Anh sẽ dắt em qua khỏi nỗi buồn`,
  },
  {
    ids: ['1S6WOGt3A4c'],
    titles: ['lunaria'],
    artists: ['hoo', 'kewwi'],
    dur: 147, intro: 11, outro: 9,
    raw: `Chìm sâu trong bóng tối em ơi là vì sao
Mặt trăng hòa vào máu em ơi là tại sao?
Liệu những nỗi đau ấy sẽ khắc lên những ngôi sao
Em đau thế nào
Baby ơi tại sao, tại sao

Nơi con tim buốt sương phòng lạnh giá cô đơn quạnh vắng không em
Màu hoa này trắng tựa như là khi con tim anh mất em babi
Ở trong lâu đài lạnh giá cô đơn, chẳng có ai chẳng có ai
Anh là bá tước mang theo cả ngàn giọt máu
Nguyện để ánh nắng mặt trời này đốt cháy cả da
Cô đơn, ngàn lá thư
Ác mộng chỉ khi anh không cạnh em

Babi tell me I'm the reason
Khiến cả trăm lá thư rơi trên mắt em
So baby tell me I am something
Baby

Chìm sâu trong bóng tối đôi mắt này vì sao
Mặt trăng hoà vào máu em ơi là tại sao
Liệu những nỗi đau ấy sẽ khắc lên những ngôi sao
Anh đau thế nào
Baby ơi tại sao, tại sao

Ánh trăng phản chiếu xuống phía góc phòng
4-5 hôm đã khóc ròng
Nuối tiếc cứ trách lòng
Vì đã chẳng thể níu giữ lấy khát vọng
Tình ta sẽ ươm mầm
Nằm nghe tiếng dương cầm
Giờ xa khuất gương mặt
Một người anh đã thương thầm

Lết đôi chân đi anh chẳng cần che giấu hình hài kẻ xấu
Ghét anh đi anh chỉ là kẻ khát máu, người cũng hiểu thấu
Vậy mà cớ sao em lại nguyện ôm lấy anh khi gặp vào đêm ấy
Người khiến cho tâm hồn anh nở hoa mà giờ này tìm không thấy em

Chìm sâu trong bóng tối đôi mắt này vì sao
Đâu còn cạnh anh, bên anh
Em đã quay lưng ra đi với khuôn mặt lạnh tanh, đành hanh
Có lẽ đối với em xúc cảm chỉ mong manh, em quên nhanh
Tâm tư anh treo ngược, con dơi này gãy cánh

Mặt trăng hoà vào máu em ơi là tại sao
Baby tại sao
Em không yêu anh tin anh thêm được gì sao
Anh đau thế nào
Con tim thét gào
Baby tại sao`,
  },
];

export function normalizeLookalikes(text) {
  return String(text || '')
    .replace(/Ɲ/g, 'N').replace(/ɲ/g, 'n')
    .replace(/Ϲ/g, 'C').replace(/ϲ/g, 'c')
    .replace(/Ɓ/g, 'B').replace(/ɓ/g, 'b')
    .replace(/Ɗ/g, 'D').replace(/ɗ/g, 'd')
    .replace(/у/g, 'y').replace(/У/g, 'Y')
    .replace(/а/g, 'a').replace(/е/g, 'e').replace(/о/g, 'o')
    .replace(/\u00A0/g, ' ');
}

export function extractLyricsFromDescription(desc) {
  if (!desc) return null;
  const rawLines = normalizeLookalikes(desc).replace(/\r\n/g, '\n').split('\n');
  const startIdx = rawLines.findIndex((l) => NW_LYRIC_HEADER_RE.test(l));
  if (startIdx < 0) return null;
  const collected = [];
  let nonEmpty = 0;
  for (let i = startIdx + 1; i < rawLines.length; i++) {
    const line = rawLines[i].trim();
    if (!line) {
      if (collected.length && collected[collected.length - 1] !== '') collected.push('');
      continue;
    }
    if (nonEmpty >= 5 && (NW_CREDIT_NOISE_RE.test(line) || NW_MULTI_HASHTAG_RE.test(line))) break;
    if (NW_CREDIT_NOISE_RE.test(line) || NW_MULTI_HASHTAG_RE.test(line)) continue;
    collected.push(line);
    nonEmpty++;
  }
  return nonEmpty >= 6 ? collected.join('\n').trim() : null;
}

export function extractLyricsFromComments(comments) {
  let bestText = null;
  let bestScore = 0;
  for (const item of comments || []) {
    const rawComment = typeof item === 'string' ? item : String(item?.text || '');
    const isPinned = Boolean(item?.pinned);
    if (rawComment.length < 120 || rawComment.length > 9000) continue;
    if (/https?:\/\//i.test(rawComment)) continue;
    const lines = normalizeLookalikes(rawComment).replace(/\r\n/g, '\n').split('\n').map((l) => l.trim());
    const hasHeader = lines.slice(0, 2).some((l) => NW_LYRIC_HEADER_RE.test(l));
    const cleaned = [];
    let nonEmpty = 0;
    let blanks = 0;
    let totalChars = 0;
    lines.forEach((ln, idx) => {
      if (idx <= 1 && NW_LYRIC_HEADER_RE.test(ln)) return;
      if (!ln) {
        if (cleaned.length && cleaned[cleaned.length - 1] !== '') { cleaned.push(''); blanks++; }
        return;
      }
      if (NW_CREDIT_NOISE_RE.test(ln) || NW_MULTI_HASHTAG_RE.test(ln)) return;
      cleaned.push(ln);
      nonEmpty++;
      totalChars += ln.length;
    });
    if (nonEmpty < 6) continue;
    const avgLen = totalChars / nonEmpty;
    if (avgLen > 92 || avgLen < 6) continue;
    let score = Math.min(nonEmpty, 64) * 3;
    if (hasHeader) score += 28;
    if (isPinned) score += 12;
    if (avgLen >= 14 && avgLen <= 58) score += 16;
    if (blanks >= 1 && blanks <= 16) score += 10;
    if (score > bestScore) {
      bestScore = score;
      bestText = cleaned.join('\n').trim();
    }
  }
  return bestScore >= 32 ? bestText : null;
}

export function buildTimedLyricsFromRawText(rawText, durationSec = 0, introHintSec = -1, outroHintSec = -1) {
  const rawLines = normalizeLookalikes(rawText).replace(/\r\n/g, '\n').split('\n');
  const stamped = [];
  for (const ln of rawLines) {
    const m = ln.trim().match(NW_INLINE_TS_RE);
    if (!m) continue;
    const min = Number(m[1]), sec = Number(m[2]);
    const frac = m[3] || '';
    const ms = frac.length === 1 ? Number(frac) * 100 : frac.length === 2 ? Number(frac) * 10 : frac.length === 3 ? Number(frac) : 0;
    const body = m[4].trim();
    if (body && !NW_SECTION_TAG_RE.test(body)) {
      stamped.push({ timeMs: (min * 60 + sec) * 1000 + ms, text: body });
    }
  }
  if (stamped.length >= 4) {
    return { synced: true, lines: stamped.sort((a, b) => a.timeMs - b.timeMs) };
  }

  const entries = [];
  for (const raw of rawLines) {
    const t = raw.trim();
    if (!t || NW_SECTION_TAG_RE.test(t)) {
      if (entries.length) entries[entries.length - 1].breakAfter = true;
      continue;
    }
    if (NW_LYRIC_HEADER_RE.test(t)) continue;
    entries.push({ text: t, breakAfter: false });
  }
  if (entries.length < 4) return null;

  const estDurSec = durationSec >= 45 ? durationSec : Math.max(60, Math.round(entries.length * 3.4));
  const totalMs = estDurSec * 1000;
  const introMs = introHintSec >= 0
    ? Math.max(3000, Math.min(totalMs * 0.24, introHintSec * 1000))
    : Math.min(totalMs * 0.20, Math.max(8000, Math.min(22000, totalMs * 0.095)));
  const outroMs = outroHintSec >= 0
    ? Math.max(3000, Math.min(totalMs * 0.20, outroHintSec * 1000))
    : Math.min(totalMs * 0.18, Math.max(6000, Math.min(18000, totalMs * 0.085)));
  const vocalSpanMs = Math.max(entries.length * 1400, totalMs - introMs - outroMs);

  const weights = entries.map((e) => {
    const words = Math.max(1, Math.min(20, e.text.split(/\s+/).length));
    return 0.60 + words * 0.26 + (e.breakAfter ? 1.35 : 0);
  });
  const totalW = Math.max(1, weights.reduce((a, b) => a + b, 0));
  let cursor = introMs;
  const lines = entries.map((e, idx) => {
    const item = { timeMs: Math.round(cursor), text: e.text };
    cursor += vocalSpanMs * (weights[idx] / totalW);
    return item;
  });
  return { synced: true, lines };
}

export function lookupCuratedNewWaveLyrics(track, overrideDurSec = 0) {
  if (!track) return null;
  let match = CURATED_NEW_WAVE_SONGS.find((s) => s.ids.includes(track.id));
  if (!match) {
    const ft = foldAscii(track.title);
    const fa = foldAscii(track.artist);
    match = CURATED_NEW_WAVE_SONGS.find((s) =>
      s.titles.some((k) => ft === k || ft.includes(k)) &&
      s.artists.some((a) => fa.includes(a) || ft.includes(a))
    );
  }
  if (!match) return null;
  const dur = overrideDurSec >= 45 ? overrideDurSec : (track.durationSec >= 45 ? track.durationSec : match.dur);
  return buildTimedLyricsFromRawText(match.raw, dur, match.intro, match.outro);
}

async function fetchYouTubeCommentLyrics(track, durSec) {
  try {
    const inv = typeof window !== 'undefined' ? window.__TAURI__?.core?.invoke : null;
    if (!inv || !track?.id || String(track.id).length !== 11) return null;
    const src = await inv('yt_fetch_lyrics_sources', { videoId: String(track.id) });
    if (!src) return null;
    const fromDesc = extractLyricsFromDescription(src.description || '');
    if (fromDesc) {
      const timed = buildTimedLyricsFromRawText(fromDesc, durSec || track.durationSec || 0);
      if (timed) return timed;
    }
    const fromComments = extractLyricsFromComments(src.comments || []);
    if (fromComments) {
      return buildTimedLyricsFromRawText(fromComments, durSec || track.durationSec || 0);
    }
  } catch {}
  return null;
}

// ---- Coding IDE Lyrics Formatter (1:1 parity với Android CodingLyricsFormatter.kt) ----
const ADLIB_PREFIXES = new Set([
  'oh', 'ooh', 'oooh', 'ah', 'aah', 'uh', 'uhh', 'woah', 'whoa', 'yeah', 'yea',
  'hey', 'la', 'na', 'da', 'hmm', 'mm', 'mmm', 'o', 'a', 'ơ', 'à', 'ừ', 'ồ', 'ô',
]);
const NON_LATIN_RE = /[^\p{Script=Latin}\p{Nd}\s\p{P}]/u;
const IDENT_STRIP_RE = /[^\p{L}\p{N}]/gu;

function escCodeHtml(s) {
  return String(s || '').replace(/[&<>"']/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

function escapeCodeStr(s) {
  return String(s || '').replace(/\\/g, '').replace(/"/g, "'");
}

function toAsciiCamel(input, fallback, maxLen = 20) {
  const parts = foldAscii(input).split(' ').filter(Boolean);
  if (!parts.length) return fallback;
  let joined = parts.map((p, i) => (i === 0 ? p : p[0].toUpperCase() + p.slice(1))).join('');
  if (/^\d/.test(joined)) joined = 't' + joined;
  return joined.slice(0, maxLen) || fallback;
}

function toReadableCamel(words) {
  const cleaned = words.map((w) => String(w || '').replace(IDENT_STRIP_RE, '')).filter(Boolean);
  if (!cleaned.length) return 'line';
  return cleaned.map((part, idx) => {
    const low = part.toLowerCase();
    return idx === 0 ? low : low.charAt(0).toUpperCase() + low.slice(1);
  }).join('');
}

function isAdlibOrComment(raw, words) {
  if (!raw) return true;
  if ((raw.startsWith('(') && raw.endsWith(')')) || (raw.startsWith('[') && raw.endsWith(']'))) return true;
  if (raw.includes('♪') || raw.includes('♫')) return true;
  const firstClean = (words[0] || '').toLowerCase().replace(/[^\p{L}]/gu, '');
  if (words.length <= 2 && (ADLIB_PREFIXES.has(firstClean) || raw.endsWith('...'))) return true;
  return false;
}

export function formatCodingLyrics(trackTitle, trackArtist, lines) {
  const cleanTitle = String(trackTitle || '').split('|')[0].split('｜')[0].trim() || 'lyrics';
  const cleanArtist = String(trackArtist || '')
    .replace(/ - Topic/gi, '')
    .split(/[,&·•]/)[0]
    .trim() || 'tecymisut';

  const fnName = toAsciiCamel(cleanTitle, 'playTrack', 20);
  const fileName = `${fnName}.ts`;
  const artistIdent = toAsciiCamel(cleanArtist, 'you', 14);
  const secondaryTab = `${artistIdent}.ts`;

  const headerTokens = [
    { text: 'async function ', kind: 'kw' },
    { text: fnName, kind: 'fn' },
    { text: '(', kind: 'brk' },
    { text: artistIdent, kind: 'var' },
    { text: ') ', kind: 'brk' },
    { text: '{', kind: 'brk' },
  ];

  let inBlock = false;
  let blockLines = 0;
  const rows = (lines || []).map((line, idx) => {
    const raw = String(line?.text || '').replace(/\s+/g, ' ').trim();
    const words = raw.split(' ').filter(Boolean);
    const lineNumber = idx + 2;
    const isComment = isAdlibOrComment(raw, words);
    const isNonLatin = NON_LATIN_RE.test(raw);

    let tokens;
    let indentLevel;
    let hasWarnSquiggle = false;
    let inlineHint = null;

    if (isComment) {
      indentLevel = inBlock ? 2 : 1;
      tokens = [{ text: `// ${raw}`, kind: 'cmt' }];
    } else if (isNonLatin || words.length < 3) {
      const pattern = idx % 4;
      if (pattern === 0 && !inBlock) {
        indentLevel = 1;
        tokens = [
          { text: 'if ', kind: 'kw' },
          { text: '(', kind: 'brk' },
          { text: 'feel', kind: 'fn' },
          { text: '(', kind: 'brk' },
          { text: `"${escapeCodeStr(raw)}"`, kind: 'str' },
          { text: ')) ', kind: 'brk' },
          { text: '{', kind: 'brk' },
        ];
        inBlock = true;
        blockLines = 0;
      } else if (inBlock && (blockLines >= 2 || pattern === 3)) {
        indentLevel = 2;
        tokens = [
          { text: 'return ', kind: 'kw' },
          { text: 'play', kind: 'fn' },
          { text: '(', kind: 'brk' },
          { text: `"${escapeCodeStr(raw)}"`, kind: 'str' },
          { text: ');', kind: 'brk' },
        ];
        inBlock = false;
        blockLines = 0;
      } else {
        indentLevel = inBlock ? 2 : 1;
        tokens = [];
        if (pattern === 1) tokens.push({ text: 'await ', kind: 'kw' });
        tokens.push(
          { text: pattern === 1 ? 'sing' : 'echo', kind: 'fn' },
          { text: '(', kind: 'brk' },
          { text: `"${escapeCodeStr(raw)}"`, kind: 'str' },
          { text: ');', kind: 'brk' },
        );
        if (inBlock) blockLines++;
      }
    } else {
      const pattern = idx % 6;
      const splitAt = words.length <= 3 ? 1 : words.length <= 5 ? 2 : 3;
      const headWords = words.slice(0, splitAt);
      const tailText = words.slice(splitAt).join(' ');
      const lowRaw = raw.toLowerCase();

      if (!inBlock && (pattern === 2 || lowRaw.startsWith('if ') || lowRaw.startsWith('nếu '))) {
        indentLevel = 1;
        tokens = [
          { text: 'if ', kind: 'kw' },
          { text: '(', kind: 'brk' },
          { text: toReadableCamel(headWords), kind: 'fn' },
          { text: '(', kind: 'brk' },
          { text: `"${escapeCodeStr(tailText)}"`, kind: 'str' },
          { text: ')) ', kind: 'brk' },
          { text: '{', kind: 'brk' },
        ];
        inBlock = true;
        blockLines = 0;
      } else if (inBlock && (blockLines >= 2 || pattern === 5)) {
        indentLevel = 2;
        tokens = [
          { text: 'return ', kind: 'kw' },
          { text: toReadableCamel(headWords), kind: 'var' },
          { text: '(', kind: 'brk' },
          { text: `"${escapeCodeStr(tailText)}"`, kind: 'str' },
          { text: ');', kind: 'brk' },
        ];
        inBlock = false;
        blockLines = 0;
      } else if (headWords.length >= 2 && pattern % 2 === 0) {
        indentLevel = inBlock ? 2 : 1;
        hasWarnSquiggle = idx % 7 === 3;
        inlineHint = hasWarnSquiggle ? '! feels' : null;
        tokens = [
          { text: toReadableCamel(headWords.slice(0, 1)), kind: 'var' },
          { text: '.', kind: 'pnc' },
          { text: toReadableCamel(headWords.slice(1)), kind: 'fn' },
          { text: '(', kind: 'brk' },
          { text: `"${escapeCodeStr(tailText)}"`, kind: 'str' },
          { text: ');', kind: 'brk' },
        ];
        if (inBlock) blockLines++;
      } else if (headWords.length >= 2 && pattern === 3) {
        indentLevel = inBlock ? 2 : 1;
        tokens = [
          { text: toReadableCamel(headWords.slice(0, 1)), kind: 'fn' },
          { text: '(', kind: 'brk' },
          { text: toReadableCamel(headWords.slice(1)), kind: 'var' },
          { text: '(', kind: 'brk' },
          { text: `"${escapeCodeStr(tailText)}"`, kind: 'str' },
          { text: '));', kind: 'brk' },
        ];
        if (inBlock) blockLines++;
      } else {
        indentLevel = inBlock ? 2 : 1;
        const ident = toReadableCamel(headWords);
        tokens = pattern === 1
          ? [
              { text: 'await ', kind: 'kw' },
              { text: ident, kind: 'fn' },
              { text: '(', kind: 'brk' },
              { text: `"${escapeCodeStr(tailText)}"`, kind: 'str' },
              { text: ');', kind: 'brk' },
            ]
          : [
              { text: 'const ', kind: 'kw' },
              { text: ident, kind: 'var' },
              { text: ' = ', kind: 'pnc' },
              { text: `"${escapeCodeStr(tailText)}"`, kind: 'str' },
              { text: ';', kind: 'pnc' },
            ];
        if (inBlock) blockLines++;
      }
    }

    const plainLength = tokens.reduce((sum, t) => sum + t.text.length, 0);
    return { lineNumber, indentLevel, tokens, plainLength, hasWarnSquiggle, inlineHint };
  });

  return {
    fileName,
    secondaryTab,
    folderName: 'src',
    fnName,
    headerTokens,
    rows,
    closingLineNumber: rows.length + 2,
  };
}

export function renderCodingTokensHtml(tokens, visibleChars = Infinity, showCaret = false, warnSquiggle = false) {
  let rem = visibleChars;
  let out = '';
  for (const tok of tokens) {
    if (rem <= 0) break;
    const slice = tok.text.length <= rem ? tok.text : tok.text.slice(0, rem);
    rem -= slice.length;
    const cls = `ck-${tok.kind}${warnSquiggle && tok.kind === 'fn' ? ' ck-warn' : ''}`;
    out += `<span class="${cls}">${escCodeHtml(slice)}</span>`;
  }
  if (showCaret) out += '<span class="code-caret" aria-hidden="true"></span>';
  return out;
}
