import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { test } from 'node:test';
import { FeedError, parseFeed } from '../src/feed.js';
import { createHandler, FRESH_SECONDS, STALE_LIMIT_SECONDS } from '../src/handler.js';

const fixture = (name) => readFileSync(new URL(`./fixtures/${name}.xml`, import.meta.url), 'utf8');

test('reads titles, text, level, time and link', () => {
  const { publishedAt, warnings } = parseFeed(fixture('sample'));
  assert.equal(publishedAt, '2026-11-27T21:05:00.000Z');
  assert.deepEqual(warnings.map((w) => w.level), ['yellow', 'orange', 'unknown']);
  assert.equal(warnings[0].text, 'אזהרה צהובה על ראות לקויה. נוסח לבדיקה בלבד, זו לא אזהרה אמיתית.');
  assert.equal(warnings[1].title, 'דוגמה: שיטפונות');
  assert.equal(warnings[1].text, 'אזהרה כתומה על שיטפונות במדבר יהודה.\nנוסח לבדיקה בלבד, זו לא אזהרה אמיתית. & סוף');
  assert.equal(warnings[2].text, 'נוסח לבדיקה בלבד.\nשורה שנייה.');
  assert.equal(warnings[2].publishedAt, null);
});

test('reads the English feed with its own levels and links', () => {
  const { warnings } = parseFeed(fixture('sample-en'), 'en');
  assert.deepEqual(warnings.map((w) => w.level), ['yellow', 'orange', 'unknown']);
  assert.deepEqual(new Set(warnings.map((w) => w.link)), new Set(['https://www.ims.gov.il/en/IMSWarnings']));
});

test('each language has its own route, feed and saved copy', async () => {
  const asked = [];
  let englishWorks = true;
  const handle = createHandler({
    fetchFeed: async (url) => {
      asked.push(url.slice(-6));
      if (url.endsWith('_en.xml')) return englishWorks ? new Response(fixture('sample-en')) : new Response('', { status: 503 });
      return new Response(fixture('sample'));
    },
    now: () => 1000,
  });
  const get = async (path) => (await handle(new Request(`http://127.0.0.1${path}`))).json();

  assert.equal((await get('/v1/warnings')).warnings[0].id, 'sample-1');
  englishWorks = false;
  // A saved Hebrew copy never stands in for the English one.
  assert.deepEqual(await get('/v1/warnings/en'), { error: 'warnings_unavailable' });
  englishWorks = true;
  assert.equal((await get('/v1/warnings/en')).warnings[0].id, 'sample-en-1');
  assert.deepEqual(asked, ['he.xml', 'en.xml', 'en.xml']);
  assert.equal((await get('/v1/warnings/fr')).error, 'not_found');
  assert.equal((await get('/constructor')).error, 'not_found');
});

test('replaces links that do not point to IMS over https', () => {
  const links = parseFeed(fixture('sample')).warnings.map((w) => w.link);
  assert.deepEqual(new Set(links), new Set(['https://www.ims.gov.il/he/IMSWarnings']));
});

test('an empty feed is valid and has no warnings', () => {
  assert.deepEqual(parseFeed(fixture('empty')).warnings, []);
});

test('anything else throws instead of reading as no warnings', () => {
  const sample = fixture('sample');
  const broken = [
    '',
    '<html><body>Access denied</body></html>',
    sample.slice(0, sample.length / 2),
    sample.replace('</item></channel>', '</channel>'),
    '<rss version="2.0"><channel><item></item></channel></rss>',
    '<rss version="2.0"><channel><item/></channel></rss>',
  ];
  for (const xml of broken) assert.throws(() => parseFeed(xml), FeedError);
});

/** A handler with a clock and an upstream the test controls. */
function setup() {
  const state = { time: 1000, reply: () => new Response(fixture('sample')), calls: 0 };
  const handle = createHandler({
    fetchFeed: async () => {
      state.calls++;
      return state.reply();
    },
    now: () => state.time,
  });
  state.get = async (path = '/v1/warnings', method = 'GET') => {
    const response = await handle(new Request(`http://127.0.0.1${path}`, { method }));
    const text = await response.text();
    return { status: response.status, headers: response.headers, body: text ? JSON.parse(text) : null };
  };
  return state;
}

test('serves JSON with CORS and attribution, and caches for a few minutes', async () => {
  const state = setup();
  const first = await state.get();
  assert.equal(first.status, 200);
  assert.equal(first.headers.get('access-control-allow-origin'), '*');
  assert.equal(first.body.stale, false);
  assert.equal(first.body.fetchedAt, 1000);
  assert.equal(first.body.warnings.length, 3);
  assert.ok(first.body.source.name);

  state.time += FRESH_SECONDS - 1;
  await state.get();
  assert.equal(state.calls, 1);
  state.time += 1;
  await state.get();
  assert.equal(state.calls, 2);
});

test('marks the old copy as stale when IMS fails, then gives up', async () => {
  const state = setup();
  await state.get();
  state.reply = () => new Response('<html>blocked</html>');

  state.time += STALE_LIMIT_SECONDS;
  const stale = await state.get();
  assert.equal(stale.status, 200);
  assert.equal(stale.body.stale, true);
  assert.equal(stale.body.fetchedAt, 1000);

  state.time += 1;
  const gone = await state.get();
  assert.equal(gone.status, 502);
  assert.deepEqual(gone.body, { error: 'warnings_unavailable' });
});

test('reports unavailable when IMS fails and nothing is saved', async () => {
  const state = setup();
  state.reply = () => {
    throw new TypeError('network down');
  };
  assert.equal((await state.get()).status, 502);
});

test('uses a shared cache when one exists and survives a broken one', async () => {
  let stored = null;
  const working = {
    match: async () => (stored ? new Response(stored) : undefined),
    put: async (_key, response) => {
      stored = await response.text();
    },
  };
  const request = () => new Request('http://127.0.0.1/v1/warnings');
  const upstream = async () => new Response(fixture('sample'));
  await createHandler({ fetchFeed: upstream, cache: working, now: () => 50 })(request());

  const second = createHandler({
    fetchFeed: async () => assert.fail('the cached copy should be used'),
    cache: working,
    now: () => 60,
  });
  assert.equal((await (await second(request())).json()).fetchedAt, 50);

  const failing = {
    match: async () => {
      throw new Error('no cache');
    },
    put: async () => {
      throw new Error('no cache');
    },
  };
  const third = createHandler({ fetchFeed: upstream, cache: failing, now: () => 70 });
  assert.equal((await third(request())).status, 200);
});

test('answers only the one route and only reads', async () => {
  const state = setup();
  assert.equal((await state.get('/')).status, 404);
  assert.equal((await state.get('/v1/warnings', 'POST')).status, 405);
  assert.equal((await state.get('/v1/warnings', 'OPTIONS')).status, 204);
  const head = await state.get('/v1/warnings', 'HEAD');
  assert.equal(head.status, 200);
  assert.equal(head.body, null);
});
