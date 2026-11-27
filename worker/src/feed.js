// Parses the IMS warnings RSS feed. Workers have no XML parser, and the feed is small and flat.
// The rule here: anything unexpected throws. A broken feed must never read as "no warnings".

const SITE_LINK = 'https://www.ims.gov.il/he/IMSWarnings';
const NAMED = { amp: '&', lt: '<', gt: '>', quot: '"', apos: "'", nbsp: ' ' };
const LEVELS = { 'אדומה': 'red', 'כתומה': 'orange', 'צהובה': 'yellow' };
const LEVEL_RANK = ['red', 'orange', 'yellow'];

export class FeedError extends Error {}

function decodeEntities(text) {
  return text.replace(/&(#x[0-9a-f]+|#\d+|[a-z]+);/gi, (whole, name) => {
    if (name[0] !== '#') return NAMED[name.toLowerCase()] ?? whole;
    const code = name[1] === 'x' || name[1] === 'X' ? parseInt(name.slice(2), 16) : Number(name.slice(1));
    return code <= 0x10ffff ? String.fromCodePoint(code) : whole;
  });
}

/** The raw XML text of the first <name> element, or '' when it is missing. */
function element(xml, name) {
  const match = xml.match(new RegExp(`<${name}(?:\\s[^>]*)?>([\\s\\S]*?)</${name}>`));
  if (!match) return '';
  const cdata = match[1].match(/^\s*<!\[CDATA\[([\s\S]*?)\]\]>\s*$/);
  return cdata ? cdata[1] : decodeEntities(match[1]);
}

/** The descriptions carry HTML. The apps show plain text only. */
function plainText(html) {
  return decodeEntities(html.replace(/<(br|\/p|\/div|\/li)\b[^>]*>/gi, '\n').replace(/<[^>]*>/g, ' '))
    .split('\n')
    .map((line) => line.replace(/\s+/g, ' ').trim())
    .filter(Boolean)
    .join('\n');
}

/** The colour appears only inside the free text. The most severe one mentioned wins. */
function levelOf(text) {
  const found = [...text.matchAll(/(?:אזהרה|בדרגה|ברמה|דרגה|רמה)\s+(אדומה|כתומה|צהובה)/g)].map((m) => LEVELS[m[1]]);
  return LEVEL_RANK.find((level) => found.includes(level)) ?? 'unknown';
}

function isoTime(text) {
  const millis = Date.parse(text);
  return Number.isNaN(millis) ? null : new Date(millis).toISOString();
}

function safeLink(link) {
  try {
    const url = new URL(link);
    const ims = url.hostname === 'ims.gov.il' || url.hostname.endsWith('.ims.gov.il');
    return url.protocol === 'https:' && ims ? url.href : SITE_LINK;
  } catch {
    return SITE_LINK;
  }
}

export function parseFeed(xml) {
  if (!/<rss[\s>]/.test(xml) || !xml.includes('<channel>') || !/<\/channel>\s*<\/rss>\s*$/.test(xml)) {
    throw new FeedError('not a complete RSS feed');
  }
  const blocks = xml.match(/<item(?:\s[^>]*)?>[\s\S]*?<\/item>/g) ?? [];
  const opened = xml.match(/<item[\s/>]/g)?.length ?? 0;
  if (blocks.length !== opened) throw new FeedError('an item could not be read');

  const warnings = blocks.map((block) => {
    const title = plainText(element(block, 'title'));
    const text = plainText(element(block, 'description'));
    if (!title && !text) throw new FeedError('an item has no text');
    const publishedAt = isoTime(element(block, 'pubDate'));
    return {
      id: element(block, 'guid').trim() || `${publishedAt}|${title}`,
      title,
      text,
      level: levelOf(`${title}\n${text}`),
      publishedAt,
      link: safeLink(element(block, 'link').trim()),
    };
  });

  const head = xml.slice(0, xml.search(/<item[\s/>]|<\/channel>/));
  return { publishedAt: isoTime(element(head, 'lastBuildDate')), warnings };
}
