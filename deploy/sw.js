// Offline cache and updates (as in smkfree): network first, without network the last loaded version.
// Bump VERSION on EVERY change to shipped files – that is how the app detects the update.
const VERSION = 188;
const CACHE = 'jetzt-v' + VERSION;
const ASSETS = ['./', 'index.html', 'manifest.webmanifest', 'install.webmanifest', 'de/', 'privacy/', 'support/', 'licenses/', 'icons/home-180.png', 'icons/home-192.png', 'icons/home-512.png', 'icons/home-maskable-512.png', 'icons/icon-192.png', 'icons/favicon-32.png', 'icons/favicon-32-dark.png', 'share-en.png',
  'fonts/fraunces.woff2', 'fonts/instrument-serif.woff2', 'fonts/instrument-serif-italic.woff2', 'fonts/space-grotesk.woff2',
  'fonts/syne.woff2', 'fonts/space-mono.woff2', 'fonts/space-mono-bold.woff2', 'fonts/basteleur-bold.woff2',
  'fonts/inter-tight.woff2', 'fonts/nunito.woff2', 'fonts/oswald.woff2', 'fonts/bitter.woff2', 'fonts/caveat.woff2',
  'fonts/atkinson-next.woff2', 'fonts/lexend.woff2', 'fonts/opendyslexic.woff2', 'fonts/opendyslexic-bold.woff2'];

self.addEventListener('install', e => {
  e.waitUntil(caches.open(CACHE)
    .then(c => c.addAll(ASSETS.map(u => new Request(u, { cache: 'reload' }))))
    .then(() => self.skipWaiting()));
});
self.addEventListener('activate', e => {
  e.waitUntil(caches.keys()
    .then(keys => Promise.all(keys.filter(k => k.startsWith('jetzt-') && k !== CACHE).map(k => caches.delete(k))))
    .then(() => self.clients.claim()));
});
self.addEventListener('fetch', e => {
  const req = e.request;
  if (req.method !== 'GET' || new URL(req.url).origin !== location.origin) return;
  e.respondWith(
    fetch(req, { cache: 'no-cache' }).then(res => {
      if (res.ok) { const copy = res.clone(); caches.open(CACHE).then(c => c.put(req, copy)); }
      return res;
    }).catch(() => caches.match(req).then(hit => hit || (req.mode === 'navigate' ? caches.match('index.html') : undefined)))
  );
});
// Notification from the server (iPhone: the app sleeps in the background). Safari demands that every push shows something.
self.addEventListener('push', e => {
  let d = {}; try { d = e.data.json(); } catch {}
  e.waitUntil(self.registration.showNotification(d.title || 'Mono', { body: d.body || '', tag: d.tag || 'jetzt-timer', renotify: true, icon: 'icons/home-192.png', badge: 'icons/home-192.png' }));
});
// Click on a notification: bring an open window to the front, otherwise open the app
self.addEventListener('notificationclick', e => {
  e.notification.close();
  e.waitUntil(self.clients.matchAll({ type: 'window', includeUncontrolled: true }).then(list => {
    const c = list.find(w => new URL(w.url).origin === location.origin);
    return c ? c.focus() : self.clients.openWindow('./');
  }));
});
// The page asks for the version number via MessagePort
self.addEventListener('message', e => {
  if (e.data === 'version' && e.ports[0]) e.ports[0].postMessage(VERSION);
  if (e.data === 'skipWaiting') self.skipWaiting();
});
