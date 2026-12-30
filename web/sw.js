// Keeps the whole game on the device, so it opens with no connection (WB-11).
// The version is filled in when the site is published. Each version has its own store, so files never mix.
const VERSION = 'development';
const STORE = `2048-${VERSION}`;
const FILES = ['./', 'styles.css', 'game.js', 'intro.js', 'engine.js', 'tiles.js', 'sounds.js', 'fonts/anek-latin.woff2', 'manifest.webmanifest', 'icons/icon.svg', 'icons/192.png', 'icons/512.png', 'icons/apple-180.png'];

self.addEventListener('install', e => {
  e.waitUntil(caches.open(STORE).then(store => store.addAll(FILES.map(file => new Request(file, { cache: 'reload' })))));
});

self.addEventListener('activate', e => {
  e.waitUntil(caches.keys().then(names => Promise.all(names.filter(name => name !== STORE).map(name => caches.delete(name)))));
});

self.addEventListener('fetch', e => {
  const url = new URL(e.request.url);
  if (e.request.method !== 'GET' || url.origin !== location.origin) return;
  const wanted = e.request.mode === 'navigate' && url.pathname === new URL('./', location).pathname ? './' : e.request;
  e.respondWith(caches.open(STORE).then(store => store.match(wanted, { ignoreSearch: true })).then(kept => kept ?? fetch(e.request)));
});
