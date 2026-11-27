// Lets the installed web app open without a network. It handles this site's own files only:
// forecasts and warnings always go to the network, and the app decides what an old copy means.
const CACHE = 'anyweather-shell-v1';

// Build files with a content hash in their name never change.
const isHashed = (url) => /\/[0-9a-f]{16,}\.wasm$/.test(url.pathname);

self.addEventListener('install', () => self.skipWaiting());

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys()
      .then((names) => Promise.all(names.filter((name) => name !== CACHE).map((name) => caches.delete(name))))
      .then(() => self.clients.claim()),
  );
});

// The first visit loads its files before this worker is in control, so the page sends their list.
self.addEventListener('message', (event) => {
  const urls = (event.data?.cache ?? []).filter((url) => new URL(url).origin === self.location.origin);
  event.waitUntil(
    caches.open(CACHE).then(async (cache) => {
      await Promise.all(urls.map(async (url) => {
        if (isHashed(new URL(url)) && (await cache.match(url))) return;
        await cache.add(url).catch(() => {});
      }));
      // Drop program files of older builds once the current ones are listed.
      const current = new Set(urls);
      if (urls.some((url) => isHashed(new URL(url)))) {
        const old = (await cache.keys()).filter((r) => isHashed(new URL(r.url)) && !current.has(r.url));
        await Promise.all(old.map((request) => cache.delete(request)));
      }
    }),
  );
});

async function respond(request) {
  const cache = await caches.open(CACHE);
  if (isHashed(new URL(request.url))) {
    const saved = await cache.match(request);
    if (saved) return saved;
  }
  try {
    const response = await fetch(request);
    if (response.ok) await cache.put(request, response.clone()).catch(() => {});
    return response;
  } catch (error) {
    const saved = await cache.match(request, { ignoreSearch: request.mode === 'navigate' });
    if (saved) return saved;
    throw error;
  }
}

self.addEventListener('fetch', (event) => {
  const { request } = event;
  if (request.method !== 'GET' || new URL(request.url).origin !== self.location.origin) return;
  event.respondWith(respond(request));
});
