// GET /v1/warnings: the IMS national warnings feed as JSON, with CORS for the web app.
// The request takes no parameters, so no user location ever reaches this service.

import { parseFeed } from './feed.js';

export const FEED_URL = 'https://ims.gov.il/sites/default/files/ims_data/rss/alert/rssAlert_general_country_he.xml';
export const FRESH_SECONDS = 5 * 60;
export const STALE_LIMIT_SECONDS = 3 * 60 * 60;
const TIMEOUT_MILLIS = 10_000;
const MAX_FEED_CHARS = 1_000_000;
const CACHE_KEY = 'https://anyweather.invalid/v1/warnings';

const SOURCE = {
  name: 'השירות המטאורולוגי הישראלי',
  url: 'https://www.ims.gov.il/he/IMSWarnings',
};

const CORS = {
  'access-control-allow-origin': '*',
  'access-control-allow-methods': 'GET, HEAD, OPTIONS',
};

function respond(status, body, extra = {}) {
  return new Response(body === null ? null : JSON.stringify(body), {
    status,
    headers: {
      ...CORS,
      'content-type': 'application/json; charset=utf-8',
      'x-content-type-options': 'nosniff',
      'cache-control': 'no-store',
      ...extra,
    },
  });
}

/**
 * @param fetchFeed the global fetch, or a fake in tests
 * @param cache a Cache API instance, or null where none exists
 * @param now epoch seconds
 */
export function createHandler({ fetchFeed, cache = null, now = () => Math.floor(Date.now() / 1000), log = () => {} }) {
  // The Cache API can be absent or ineffective, so the last good copy is also kept in memory.
  let memory = null;

  async function lastGood() {
    let shared = null;
    try {
      const hit = await cache?.match(CACHE_KEY);
      shared = hit ? await hit.json() : null;
    } catch (error) {
      log(`cache read failed: ${error.message}`);
    }
    return shared && (!memory || shared.fetchedAt > memory.fetchedAt) ? shared : memory;
  }

  async function remember(data) {
    memory = data;
    try {
      await cache?.put(
        CACHE_KEY,
        new Response(JSON.stringify(data), { headers: { 'cache-control': `max-age=${STALE_LIMIT_SECONDS}` } }),
      );
    } catch (error) {
      log(`cache write failed: ${error.message}`);
    }
  }

  async function download() {
    const response = await fetchFeed(FEED_URL, { signal: AbortSignal.timeout(TIMEOUT_MILLIS), cf: { cacheTtl: 0 } });
    if (!response.ok) throw new Error(`IMS answered HTTP ${response.status}`);
    const xml = await response.text();
    if (xml.length > MAX_FEED_CHARS) throw new Error('the feed is unexpectedly large');
    return { fetchedAt: now(), source: SOURCE, ...parseFeed(xml) };
  }

  async function warnings() {
    const saved = await lastGood();
    if (saved && now() - saved.fetchedAt < FRESH_SECONDS) return respond(200, { ...saved, stale: false });
    try {
      const fresh = await download();
      await remember(fresh);
      return respond(200, { ...fresh, stale: false });
    } catch (error) {
      // This line is the monitoring signal: it shows up in the Worker logs.
      log(`IMS feed failed: ${error.message}`);
      if (saved && now() - saved.fetchedAt <= STALE_LIMIT_SECONDS) return respond(200, { ...saved, stale: true });
      return respond(502, { error: 'warnings_unavailable' });
    }
  }

  return async function handle(request) {
    const { pathname } = new URL(request.url);
    if (pathname !== '/v1/warnings') return respond(404, { error: 'not_found' });
    if (request.method === 'OPTIONS') return new Response(null, { status: 204, headers: CORS });
    if (request.method !== 'GET' && request.method !== 'HEAD') {
      return respond(405, { error: 'method_not_allowed' }, { allow: 'GET, HEAD, OPTIONS' });
    }
    const response = await warnings();
    return request.method === 'HEAD' ? new Response(null, response) : response;
  };
}
