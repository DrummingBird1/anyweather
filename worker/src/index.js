// Cloudflare Workers entry point.
import { createHandler } from './handler.js';

let handle;

export default {
  fetch(request) {
    handle ??= createHandler({
      fetchFeed: (url, init) => fetch(url, init),
      cache: globalThis.caches?.default ?? null,
      log: (message) => console.warn(message),
    });
    return handle(request);
  },
};
