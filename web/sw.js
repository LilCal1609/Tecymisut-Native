const CACHE = 'tecymisut-pwa-v49';
const ASSETS = ['./', './index.html', './styles.css', './vendor/lottie.min.js', './assets/lottie/lottie_platinum_orbit.json', './assets/lottie/lottie_prism_halo.json', './assets/lottie/lottie_sakura_vector.json', './assets/lottie/lottie_cyber_hud.json', './app.js', './bg_playback.js', './liquid_motion.js', './jam_and_desktop.js', './lyrics.js', './data/curated_newwave_lyrics.json', './icons.js', './vfx_aaa.js', './vfx_aaa_expanded.js', './peak_frames.js', './cosmetics.js', './event_gacha.js', './event_gacha_ui.js', './social.js', './cosmetics_ui.js', './assets/card_vfx_sakura_tree.webp', './manifest.json', './icon.png'];

self.addEventListener('install', (e) => {
  e.waitUntil(caches.open(CACHE).then((c) => c.addAll(ASSETS)).then(() => self.skipWaiting()));
});

self.addEventListener('activate', (e) => {
  e.waitUntil(
    caches.keys().then((keys) => Promise.all(keys.filter((k) => k !== CACHE).map((k) => caches.delete(k)))).then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (e) => {
  if (e.request.method !== 'GET') return;
  const url = new URL(e.request.url);
  if (url.origin !== self.location.origin) return;
  e.respondWith(
    fetch(e.request)
      .then((res) => {
        // Chỉ lưu cache các phản hồi 200 OK cùng origin (tránh ghi đè lỗi 4xx/5xx hoặc văng TypeError với 206 Partial Content)
        if (res.ok && res.status === 200 && res.type === 'basic') {
          const clone = res.clone();
          caches.open(CACHE).then((c) => c.put(e.request, clone)).catch(() => {});
        }
        return res;
      })
      .catch(() => caches.match(e.request))
  );
});
