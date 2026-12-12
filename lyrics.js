// Tecymisut Smart Lyrics Engine for Windows & Web — 1:1 parity with Android LyricsClient.kt (v1.2.32)
// Handles YouTube Vietnamese titles, [offset:±N] LRC headers, duration + timestamp-span sanity scoring,
// and preserves distinct alternate synced versions for 1-tap switching (Studio ↔ MV).

const LRC_TAG = /\[(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?\]/g;
const LRC_OFFSET_TAG = /\[offset:\s*([+-]?\d+)\s*\]/i;
const BRACKET_NOISE = /\s*[(\[【][^)\]】]*(official|m\/v|mv|music video|lyric|audio|live|visualizer|feat\.?|ft\.?|cùng với|cung voi|kết hợp|ket hop|hợp tác|hop tac|prod\.?|ver\.?|version|remix|lofi|lo-fi|4k|hd|vietsub|karaoke|speed up|sped up|slowed|nightcore|color coded|full|teaser|video|acoustic|cover|beat|instrumental)[^)\]】]*[)\]】]/gi;
const TRAILING_FEAT = /\s+(?:ft\.?|feat\.?|featuring|cùng với|cung voi|kết hợp|ket hop|prod\.?\s*by|with)\s+.*$/i;
const ARTIST_SPLIT_RE = /(?:,|&|;|\s+x\s+|\s+ft\.?\s+|\s+feat\.?\s+|\s+featuring\s+|\s+cùng với\s+|\s+cung voi\s+|\s+và\s+|\s+and\s+|·|•|\|)/i;
const ARTIST_CREDIT_HINT_RE = /(?:\bft\.?\b|\bfeat\.?\b|\bfeaturing\b|cùng với|cung voi|\s+x\s+|@\w|\bprod\.?\b)/i;
const BROKEN_VI_ACCENT_RE = /[\u0300-\u036f]'|\b(?:la|va|co|ma|vi|thi|nha|cho|do|nho|se)'(?:\s|$|[.,!?])/i;
const GENERIC_ARTISTS = new Set([
  '', 'youtube music', 'various artists', 'unknown', 'unknown artist',
  'music', 'official', 'lyrics', 'lyric', 'audio', 'video', 'nhac', 'topic',
  'va', 'and',
]);

const MAX_LYRICS_CACHE = 120;
const lyricsCache = new Map();
function putLyricsCache(key, val) {
  if (lyricsCache.has(key)) lyricsCache.delete(key);
  lyricsCache.set(key, val);
  while (lyricsCache.size > MAX_LYRICS_CACHE) {
    const oldest = lyricsCache.keys().next().value;
    if (oldest !== undefined) lyricsCache.delete(oldest); else break;
  }
}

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

export function detectVariantTag(rawTitle) {
  const f = foldAscii(rawTitle);
  if (!f) return null;
  if (/\b(speed up|sped up|nightcore)\b/.test(f)) return 'speed_up';
  if (/\b(slowed|reverb)\b/.test(f)) return 'slowed';
  if (/\b(remix|vinahouse|mashup|bootleg|club mix)\b/.test(f)) return 'remix';
  if (/\b(lofi|lo fi)\b/.test(f)) return 'lofi';
  if (/\b(karaoke|instrumental|beat)\b/.test(f)) return 'karaoke';
  if (/\b(acoustic|unplugged|piano ver|guitar ver)\b/.test(f)) return 'acoustic';
  if (/\b(live|concert|stage)\b/.test(f)) return 'live';
  if (/\bcover\b/.test(f)) return 'cover';
  return null;
}

function cleanArtistToken(raw) {
  let s = String(raw || '').trim();
  if (s.startsWith('@')) {
    s = s.slice(1).replace(/[_.-]?official$/i, '').replace(/_/g, ' ').trim();
  }
  return s
    .replace(/ - Topic/gi, '')
    .replace(/\bofficial\b/gi, '')
    .replace(/VEVO/gi, '')
    .replace(/\s+/g, ' ')
    .replace(/^[\s\-_,&]+|[\s\-_,&]+$/g, '');
}

export function normalizeTitleAndArtist(rawTitle, rawArtist) {
  const variant = detectVariantTag(rawTitle);
  let title = String(rawTitle || '').split('|')[0].split('｜')[0].trim();
  let artist = String(rawArtist || '')
    .replace(/ - Topic/gi, '')
    .replace(/Official/gi, '')
    .replace(/VEVO/gi, '')
    .trim();

  const splitArts = (s) => String(s || '').split(ARTIST_SPLIT_RE).map(cleanArtistToken).filter(Boolean);

  const extracted = new Set();
  for (const m of title.matchAll(/(?:ft\.?|feat\.?|featuring|cùng với|cung voi|kết hợp|ket hop)\s+([^)\]】|]+)/gi)) {
    for (const part of splitArts(m[1])) {
      extracted.add(part);
    }
  }

  const dashParts = title.split(/\s+[-–—]\s+/).map((s) => s.trim()).filter(Boolean);
  if (dashParts.length >= 2) {
    const leftNorm = foldAscii(dashParts[0]);
    const artNorm = foldAscii(artist);
    const rightNorm = foldAscii(dashParts[dashParts.length - 1]);
    if (!artNorm || artNorm === 'youtube music' || leftNorm.includes(artNorm) || artNorm.includes(leftNorm)) {
      if (!artNorm || artNorm === 'youtube music') artist = dashParts[0];
      for (const a of splitArts(dashParts[0])) extracted.add(a);
      title = dashParts.slice(1).join(' - ');
    } else if (rightNorm.includes(artNorm) || artNorm.includes(rightNorm)) {
      for (const a of splitArts(dashParts[dashParts.length - 1])) extracted.add(a);
      title = dashParts.slice(0, -1).join(' - ');
    } else if (ARTIST_CREDIT_HINT_RE.test(dashParts[dashParts.length - 1])) {
      const rightArts = splitArts(dashParts[dashParts.length - 1]).filter((x) => !GENERIC_ARTISTS.has(foldAscii(x)));
      if (rightArts.length) {
        for (const a of rightArts) extracted.add(a);
        artist = [...rightArts, artist].filter(Boolean).join(', ');
        title = dashParts.slice(0, -1).join(' - ');
      }
    }
  }

  title = title.replace(BRACKET_NOISE, ' ').replace(TRAILING_FEAT, '').replace(/\s+/g, ' ').replace(/^[\s\-–—"']+|[\s\-–—"']+$/g, '');
  if (!title) title = String(rawTitle || '').trim();

  const artistParts = splitArts(artist).filter((x) => !GENERIC_ARTISTS.has(foldAscii(x)));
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
  return { title, artist: primaryArtist, allArtists, variant };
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

export function lrcQualityPenalty(lines) {
  if (!Array.isArray(lines) || lines.length < 4) return 0;
  let burstCount = 0;
  let garbledCount = 0;
  for (let i = 0; i < lines.length; i++) {
    const cur = lines[i];
    if (BROKEN_VI_ACCENT_RE.test(cur.text || '')) garbledCount++;
    if (i > 0) {
      const prev = lines[i - 1];
      const dt = Number(cur.timeMs) - Number(prev.timeMs);
      if ((prev.text || '').length >= 18 && dt >= 1 && dt <= 650) burstCount++;
    }
  }
  let penalty = Math.min(48, burstCount * 8);
  if (garbledCount >= 3 && (garbledCount * 100) / lines.length >= 15) penalty += 45;
  return penalty;
}

export function pickBestCandidateWithScore(arr, targetTitle, targetArtist, durationSec = 0, extraArtists = [], targetVariant = null) {
  const wantTitle = foldAscii(targetTitle);
  if (!wantTitle) return null;
  const wantVariant = targetVariant ?? detectVariantTag(targetTitle);
  const wantTokens = new Set(wantTitle.split(' ').filter(Boolean));
  const wantArtists = [...new Set(
    [targetArtist, ...extraArtists]
      .flatMap((s) => String(s || '').split(ARTIST_SPLIT_RE))
      .map((s) => foldAscii(cleanArtistToken(s)))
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
        .flatMap((s) => String(s || '').split(ARTIST_SPLIT_RE))
        .map((s) => foldAscii(cleanArtistToken(s)))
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
    const variantMismatch = wantVariant !== candClean.variant;
    if (!variantMismatch && wantVariant) score += 25;
    else if (variantMismatch) score -= parsed.synced ? 90 : 10;

    const dur = Math.floor(Number(item.duration || 0));
    if (durationSec > 0 && dur > 0) {
      const diff = Math.abs(dur - durationSec);
      const maxAllowedDiff = (parsed.synced && variantMismatch) ? 8 : 35;
      if (diff > maxAllowedDiff) continue;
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
        const outroGap = refDur - lastSec;
        if (lastSec > refDur + 8) score -= 75;
        else if (outroGap <= 20) score += 34;
        else if (outroGap <= 35) score += 16;
        else if (outroGap <= 48) score += 0;
        else if (outroGap <= 65) score -= 30;
        else score -= 55;
        if (refDur >= 60 && (lastSec - firstSec) < Math.floor(refDur * 0.25)) score -= 40;
      }
      score -= lrcQualityPenalty(parsed.lines);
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

export function pickBestCandidate(arr, targetTitle, targetArtist, durationSec = 0, extraArtists = [], targetVariant = null) {
  return pickBestCandidateWithScore(arr, targetTitle, targetArtist, durationSec, extraArtists, targetVariant)?.data || null;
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

  const early = pickBestCandidateWithScore(pooled, q.title, q.artist, durSec, q.allArtists, q.variant);
  if (!early || !early.data.synced || early.score < 235) {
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
      const chk = pickBestCandidateWithScore(pooled, q.title, q.artist, durSec, q.allArtists, q.variant);
      if (chk && chk.data.synced && chk.score >= 235) break;
    }
  }

  // Chạy song song Apple Music TTML + NetEase/YouTube Music (Tauri) cùng LRCLIB rồi chấm điểm chọn bản khớp chuẩn nhất!
  const [appleCand, extraDesktop] = await Promise.all([
    q.variant ? Promise.resolve(null) : fetchAppleTtmlCandidate(q.title, q.artist, durSec),
    fetchExtraDesktopSources(track, q, durSec),
  ]);

  const lrcPair = pickBestCandidateWithScore(pooled, q.title, q.artist, durSec, q.allArtists, q.variant);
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
    await ensureCuratedNewWaveSongs();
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
  if (resolved) putLyricsCache(cacheKey, resolved);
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
    const outroGap = refDur - lastSec;
    if (lastSec > refDur + 8) score -= 80;
    else if (outroGap >= 0 && outroGap <= 20) score += 34;
    else if (outroGap <= 35) score += 16;
    else if (outroGap <= 48) score += 0;
    else if (outroGap <= 65) score -= 30;
    else score -= 55;
    if (refDur >= 60 && (lastSec - firstSec) < Math.floor(refDur * 0.25)) score -= 40;
    score -= lrcQualityPenalty(lines);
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
    const retTitle = j?.trackName || j?.title || '';
    if (retTitle) {
      const wantF = foldAscii(title);
      const gotF = foldAscii(normalizeTitleAndArtist(retTitle, '').title);
      if (gotF && wantF && !gotF.includes(wantF) && !wantF.includes(gotF)) return null;
    }
    return { lines, score: scoreExternalSynced('Apple', lines, durSec, durSec, 195) };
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
    const wantVariant = q.variant ?? null;
    const wantArtists = [...new Set([q.artist, ...(q.allArtists || [])].map(foldAscii).filter(Boolean))];
    const neteaseCands = [];
    for (const s of res.netease || []) {
      const candVariant = detectVariantTag(s.name || '');
      if (wantVariant !== candVariant) continue;
      const candClean = normalizeTitleAndArtist(s.name || '', '');
      const candName = foldAscii(candClean.title);
      if (!candName) continue;
      const titleOk = candName === wantTitle ||
        ((candName.includes(wantTitle) || wantTitle.includes(candName)) &&
          Math.min(candName.length, wantTitle.length) / Math.max(candName.length, wantTitle.length) >= 0.62);
      if (!titleOk) continue;
      const candArts = [...(s.artists || []), ...candClean.allArtists].map(foldAscii).filter(Boolean);
      const artOk = !wantArtists.length || wantArtists.some((wa) => candArts.some((ca) => ca === wa || (wa.length >= 3 && ca.length >= 3 && (ca.includes(wa) || wa.includes(ca)))));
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

let curatedNewWaveSongs = null;
let curatedLoadPromise = null;

export async function ensureCuratedNewWaveSongs() {
  if (Array.isArray(curatedNewWaveSongs)) return curatedNewWaveSongs;
  if (!curatedLoadPromise) {
    curatedLoadPromise = (async () => {
      try {
        if (typeof fetch === 'function' && typeof window !== 'undefined') {
          const r = await fetch('./data/curated_newwave_lyrics.json');
          if (r.ok) {
            const arr = await r.json();
            if (Array.isArray(arr)) { curatedNewWaveSongs = arr; return arr; }
          }
        } else if (typeof process !== 'undefined' && process.versions?.node) {
          const { readFileSync } = await import('node:fs');
          const arr = JSON.parse(readFileSync(new URL('./data/curated_newwave_lyrics.json', import.meta.url), 'utf8'));
          if (Array.isArray(arr)) { curatedNewWaveSongs = arr; return arr; }
        }
      } catch {}
      curatedNewWaveSongs = [];
      return curatedNewWaveSongs;
    })();
  }
  return curatedLoadPromise;
}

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
  if (!track || !Array.isArray(curatedNewWaveSongs) || !curatedNewWaveSongs.length) return null;
  let match = curatedNewWaveSongs.find((s) => s.ids.includes(track.id));
  if (!match) {
    const ft = foldAscii(track.title);
    const fa = foldAscii(track.artist);
    match = curatedNewWaveSongs.find((s) =>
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
