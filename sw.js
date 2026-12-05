// Service worker di Conti Partita IVA: funziona offline e si aggiorna da solo.
// A ogni nuova versione dell'app cambia VERSION: il telefono scarica i file nuovi
// e mostra "C'è una nuova versione dell'app" con il pulsante Aggiorna.
const VERSION = '2026-12-05-1';
const CACHE = 'conti-piva-' + VERSION;
const CORE = [
  './',
  'index.html',
  'ateco.json',
  'manifest.webmanifest',
  'icons/icon-192.png',
  'icons/icon-512.png',
  'icons/maskable-192.png',
  'icons/maskable-512.png',
  'icons/apple-touch-icon.png'
];
const LIBS = ['cdnjs.cloudflare.com', 'fonts.googleapis.com', 'fonts.gstatic.com'];

self.addEventListener('install', (e) => {
  e.waitUntil(caches.open(CACHE).then((c) => c.addAll(CORE)));
});

self.addEventListener('message', (e) => {
  if (e.data === 'skip') self.skipWaiting();
});

self.addEventListener('activate', (e) => {
  e.waitUntil(
    caches.keys()
      .then((keys) => Promise.all(keys.filter((k) => k.startsWith('conti-piva-') && k !== CACHE).map((k) => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (e) => {
  const req = e.request;
  if (req.method !== 'GET') return;
  const url = new URL(req.url);

  // Librerie e font da CDN: dalla cache se ci sono, altrimenti dalla rete.
  if (LIBS.includes(url.hostname)) {
    e.respondWith(
      caches.open(CACHE).then((c) => c.match(req).then((hit) => hit || fetch(req).then((res) => {
        if (res.ok || res.type === 'opaque') c.put(req, res.clone());
        return res;
      })))
    );
    return;
  }

  if (url.origin !== location.origin) return;

  // File dell'app: prima la cache (si apre subito, anche offline), poi aggiorna in background.
  e.respondWith(
    caches.open(CACHE).then((c) => c.match(req, { ignoreSearch: true }).then((hit) => {
      const net = fetch(req).then((res) => {
        if (res.ok) c.put(req, res.clone());
        return res;
      }).catch(() => hit || (req.mode === 'navigate' ? c.match('index.html') : undefined));
      return hit || net;
    }))
  );
});
