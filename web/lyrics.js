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

  const best = pickBestCandidate(pooled, q.title, q.artist, durSec, q.allArtists);
  if (best) lyricsCache.set(cacheKey, best);
  return best;
}
