// Runs the Worker on this computer with plain Node, without installing anything.
// MODE=live (default) reads IMS. MODE=sample serves made-up warnings. MODE=empty and MODE=down
// let you check how the apps show an empty feed and a failed source.
import { createServer } from 'node:http';
import { readFileSync } from 'node:fs';
import { createHandler } from './src/handler.js';

const mode = process.env.MODE ?? 'live';
const port = Number(process.env.PORT ?? 8787);

function sample(name) {
  return readFileSync(new URL(`./test/fixtures/${name}.xml`, import.meta.url), 'utf8');
}

const sources = {
  live: (url, init) => fetch(url, init),
  sample: async (url) => new Response(sample(url.endsWith('_en.xml') ? 'sample-en' : 'sample')),
  empty: async () => new Response(sample('empty')),
  down: async () => new Response('unavailable', { status: 503 }),
};

if (!sources[mode]) throw new Error(`Unknown MODE "${mode}". Use one of: ${Object.keys(sources).join(', ')}`);

const handle = createHandler({ fetchFeed: sources[mode], log: (message) => console.warn(message) });

createServer(async (incoming, outgoing) => {
  const response = await handle(new Request(`http://127.0.0.1:${port}${incoming.url}`, { method: incoming.method }));
  outgoing.writeHead(response.status, Object.fromEntries(response.headers));
  outgoing.end(Buffer.from(await response.arrayBuffer()));
}).listen(port, '127.0.0.1', () => console.log(`warnings (${mode}) on http://127.0.0.1:${port}/v1/warnings`));
