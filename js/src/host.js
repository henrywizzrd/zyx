// What a browser has and QuickJS does not: only the parts youtubei.js and music.ts use.
// Everything that leaves the engine goes through __host, which Js.kt defines.
const g = globalThis;
const H = g.__host;
const def = (name, value) => { if (typeof g[name] === 'undefined') g[name] = value; };

// ---- text and base64
const B64 = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/';
export function toBase64(bytes) {
  let out = '';
  for (let i = 0; i < bytes.length; i += 3) {
    const a = bytes[i], b = bytes[i + 1], c = bytes[i + 2];
    out += B64[a >> 2] + B64[((a & 3) << 4) | ((b ?? 0) >> 4)] + (b === undefined ? '=' : B64[((b & 15) << 2) | ((c ?? 0) >> 6)]) + (c === undefined ? '=' : B64[c & 63]);
  }
  return out;
}
export function fromBase64(text) {
  const s = String(text).replace(/[\s=]/g, '');
  const out = new Uint8Array((s.length * 3) >> 2);
  let n = 0, buf = 0, bits = 0;
  for (const ch of s) {
    const v = B64.indexOf(ch);
    if (v < 0) throw new Error('Invalid base64');
    buf = ((buf << 6) | v) & 0xffffff;
    bits += 6;
    if (bits >= 8) out[n++] = (buf >> (bits -= 8)) & 255;
  }
  return out;
}
export function encodeUtf8(text) {
  const s = String(text);
  const out = [];
  for (let i = 0; i < s.length; i++) {
    let c = s.codePointAt(i);
    if (c > 0xffff) i++;
    else if (c >= 0xd800 && c <= 0xdfff) c = 0xfffd;
    if (c < 0x80) out.push(c);
    else if (c < 0x800) out.push(0xc0 | (c >> 6), 0x80 | (c & 63));
    else if (c < 0x10000) out.push(0xe0 | (c >> 12), 0x80 | ((c >> 6) & 63), 0x80 | (c & 63));
    else out.push(0xf0 | (c >> 18), 0x80 | ((c >> 12) & 63), 0x80 | ((c >> 6) & 63), 0x80 | (c & 63));
  }
  return new Uint8Array(out);
}
export function decodeUtf8(bytes) {
  const parts = [];
  let run = [];
  for (let i = 0; i < bytes.length; ) {
    const a = bytes[i++];
    let c = a;
    if (a >= 0x80) {
      const n = a >= 0xf0 ? 3 : a >= 0xe0 ? 2 : a >= 0xc0 ? 1 : -1;
      if (n < 0 || i + n > bytes.length) c = 0xfffd;
      else {
        c = a & (0x3f >> n);
        for (let k = 0; k < n; k++) c = (c << 6) | (bytes[i++] & 63);
        if (c > 0x10ffff) c = 0xfffd;
      }
    }
    run.push(c);
    if (run.length > 4096) { parts.push(String.fromCodePoint(...run)); run = []; }
  }
  parts.push(String.fromCodePoint(...run));
  return parts.join('');
}
const view = (b) => (b instanceof Uint8Array ? b : b instanceof ArrayBuffer ? new Uint8Array(b) : new Uint8Array(b.buffer, b.byteOffset, b.byteLength));
def('TextEncoder', class { encode(s = '') { return encodeUtf8(s); } });
def('TextDecoder', class { decode(b) { return b ? decodeUtf8(view(b)) : ''; } });
def('btoa', (s) => toBase64(Uint8Array.from(String(s), (c) => c.charCodeAt(0))));
def('atob', (s) => { const b = fromBase64(s); let o = ''; for (let i = 0; i < b.length; i += 4096) o += String.fromCharCode(...b.subarray(i, i + 4096)); return o; });

// ---- timers. The host only knows "tell me after n ms"
let timer = 0;
const alive = new Set();
def('setTimeout', (fn, ms = 0, ...args) => {
  const id = ++timer;
  alive.add(id);
  H.sleep(id, Math.max(0, Number(ms) || 0)).then(() => { if (alive.delete(id)) fn(...args); });
  return id;
});
def('clearTimeout', (id) => { if (alive.delete(id)) H.wake(id); });
def('setInterval', (fn, ms, ...args) => {
  const id = ++timer;
  alive.add(id);
  const again = () => H.sleep(id, Math.max(1, Number(ms) || 0)).then(() => { if (alive.has(id)) { fn(...args); again(); } });
  again();
  return id;
});
def('clearInterval', g.clearTimeout);
def('queueMicrotask', (fn) => { Promise.resolve().then(fn); });
def('performance', { now: () => Date.now() });
def('Intl', { DateTimeFormat: function () { return { resolvedOptions: () => ({ timeZone: H.zone(), locale: 'en-US' }) }; } });
def('structuredClone', (v) => JSON.parse(JSON.stringify(v)));
const print = (level) => (...a) => H.log(level, a.map((x) => (x instanceof Error ? `${x.message}` : typeof x === 'string' ? x : safe(x))).join(' ').split('\n')[0].slice(0, 300));
const safe = (x) => { try { return JSON.stringify(x) ?? String(x); } catch { return String(x); } };
g.console = { log: print('info'), info: print('info'), debug() {}, warn: print('warn'), error: print('error') };

// ---- events and aborting
def('Event', class { constructor(type) { this.type = type; } });
def('EventTarget', class {
  #l = new Map();
  addEventListener(t, f, o) { if (!this.#l.has(t)) this.#l.set(t, []); this.#l.get(t).push({ f, once: !!o?.once }); }
  removeEventListener(t, f) { this.#l.set(t, (this.#l.get(t) ?? []).filter((x) => x.f !== f)); }
  dispatchEvent(e) { for (const x of [...(this.#l.get(e.type) ?? [])]) { if (x.once) this.removeEventListener(e.type, x.f); x.f.call(this, e); } return true; }
});
def('CustomEvent', class extends g.Event { constructor(type, o) { super(type); this.detail = o?.detail ?? null; } });
class Signal extends g.EventTarget { aborted = false; reason = undefined; }
def('AbortSignal', Signal);
def('AbortController', class {
  signal = new Signal();
  abort(why) {
    if (this.signal.aborted) return;
    this.signal.aborted = true;
    this.signal.reason = why ?? Object.assign(new Error('Aborted'), { name: 'AbortError' });
    this.signal.dispatchEvent(new g.Event('abort'));
  }
});
def('File', class {});
def('FormData', class {});
def('ReadableStream', class {});
def('crypto', {
  getRandomValues(a) { const b = view(a); for (let i = 0; i < b.length; i++) b[i] = Math.floor(Math.random() * 256); return a; },
  randomUUID() { return H.uuid(); },
});

// ---- addresses
const enc = (s) => encodeURIComponent(s).replace(/%20/g, '+').replace(/[!'()~]/g, (c) => '%' + c.charCodeAt(0).toString(16).toUpperCase());
const dec = (s) => { const t = s.replace(/\+/g, ' '); try { return decodeURIComponent(t); } catch { return t; } };
class Params {
  #p = [];
  #changed;
  constructor(init, changed) {
    this.#changed = changed;
    if (init == null) return;
    if (typeof init === 'string') {
      for (const kv of init.replace(/^\?/, '').split('&')) {
        if (!kv) continue;
        const i = kv.indexOf('=');
        this.#p.push(i < 0 ? [dec(kv), ''] : [dec(kv.slice(0, i)), dec(kv.slice(i + 1))]);
      }
    } else for (const [k, v] of typeof init[Symbol.iterator] === 'function' ? init : Object.entries(init)) this.#p.push([String(k), String(v)]);
  }
  get(k) { return this.#p.find((x) => x[0] === k)?.[1] ?? null; }
  getAll(k) { return this.#p.filter((x) => x[0] === k).map((x) => x[1]); }
  has(k) { return this.#p.some((x) => x[0] === k); }
  set(k, v) {
    const i = this.#p.findIndex((x) => x[0] === k);
    if (i < 0) this.#p.push([k, String(v)]);
    else { this.#p[i] = [k, String(v)]; this.#p = this.#p.filter((x, j) => j <= i || x[0] !== k); }
    this.#changed?.();
  }
  append(k, v) { this.#p.push([k, String(v)]); this.#changed?.(); }
  delete(k) { this.#p = this.#p.filter((x) => x[0] !== k); this.#changed?.(); }
  forEach(f) { for (const [k, v] of this.#p) f(v, k, this); }
  keys() { return this.#p.map((x) => x[0])[Symbol.iterator](); }
  values() { return this.#p.map((x) => x[1])[Symbol.iterator](); }
  entries() { return this.#p.map((x) => [...x])[Symbol.iterator](); }
  [Symbol.iterator]() { return this.entries(); }
  toString() { return this.#p.map(([k, v]) => `${enc(k)}=${enc(v)}`).join('&'); }
}
def('URLSearchParams', Params);
def('URL', class URL {
  constructor(input, base) {
    let s = String(input).trim();
    if (!/^[a-z][a-z0-9+.-]*:/i.test(s)) {
      if (base === undefined) throw new TypeError(`Invalid URL: ${s.slice(0, 80)}`);
      const b = new URL(base);
      if (s.startsWith('//')) s = b.protocol + s;
      else if (s.startsWith('/')) s = b.origin + s;
      else if (s.startsWith('?')) s = b.origin + b.pathname + s;
      else s = b.origin + b.pathname.replace(/[^/]*$/, '') + s;
    }
    const m = /^([a-z][a-z0-9+.-]*:)\/\/([^/?#]*)([^?#]*)(\?[^#]*)?(#.*)?$/i.exec(s);
    if (!m) throw new TypeError(`Invalid URL: ${s.slice(0, 80)}`);
    this.protocol = m[1].toLowerCase();
    this.host = m[2].toLowerCase();
    this.pathname = m[3] || '/';
    this.hash = m[5] && m[5] !== '#' ? m[5] : '';
    this._q = m[4] && m[4] !== '?' ? m[4] : '';
  }
  get hostname() { return this.host.replace(/:\d+$/, ''); }
  get port() { return /:(\d+)$/.exec(this.host)?.[1] ?? ''; }
  get origin() { return `${this.protocol}//${this.host}`; }
  get search() { return this._q; }
  set search(v) { this._q = v ? (String(v).startsWith('?') ? String(v) : `?${v}`) : ''; this._p = undefined; }
  get searchParams() {
    // as in a browser: the text of the query stays untouched until something is changed
    return (this._p ??= new Params(this._q, () => { const t = this._p.toString(); this._q = t ? `?${t}` : ''; }));
  }
  get href() { return `${this.origin}${this.pathname}${this._q}${this.hash}`; }
  toString() { return this.href; }
  toJSON() { return this.href; }
});

// ---- requests
class Headers {
  #h = new Map();
  constructor(init) {
    if (!init) return;
    if (typeof init.forEach === 'function' && !Array.isArray(init)) init.forEach((v, k) => this.set(k, v));
    else for (const [k, v] of Array.isArray(init) ? init : Object.entries(init)) if (v !== undefined) this.set(k, v);
  }
  get(k) { return this.#h.get(String(k).toLowerCase()) ?? null; }
  set(k, v) { this.#h.set(String(k).toLowerCase(), String(v)); }
  append(k, v) { const o = this.get(k); this.set(k, o === null ? v : `${o}, ${v}`); }
  has(k) { return this.#h.has(String(k).toLowerCase()); }
  delete(k) { this.#h.delete(String(k).toLowerCase()); }
  forEach(f) { for (const [k, v] of this.#h) f(v, k, this); }
  entries() { return this.#h.entries(); }
  keys() { return this.#h.keys(); }
  values() { return this.#h.values(); }
  [Symbol.iterator]() { return this.#h.entries(); }
}
def('Headers', Headers);
def('Request', class Request {
  constructor(input, init = {}) {
    const from = input instanceof Request ? input : null;
    this.url = from ? from.url : String(input);
    this.method = (init.method ?? from?.method ?? 'GET').toUpperCase();
    this.headers = new Headers(init.headers ?? from?.headers);
    this.body = init.body ?? from?.body ?? null;
    this.signal = init.signal ?? from?.signal;
  }
});
def('Response', class {
  constructor(body, o = {}) {
    this._t = typeof body === 'string' ? body : null;
    this._b = body && typeof body !== 'string' ? view(body) : null;
    this.status = o.status ?? 200;
    this.statusText = o.statusText ?? '';
    this.headers = new Headers(o.headers);
    this.url = o.url ?? '';
  }
  get ok() { return this.status >= 200 && this.status < 300; }
  async text() { return this._t ?? (this._b ? decodeUtf8(this._b) : ''); }
  async json() { return JSON.parse(await this.text()); }
  async arrayBuffer() { const b = this._b ?? encodeUtf8(this._t ?? ''); return b.buffer.slice(b.byteOffset, b.byteOffset + b.byteLength); }
  clone() { return new g.Response(this._t ?? this._b, this); }
});
let call = 0;
g.fetch = async (input, init) => {
  const r = new g.Request(input, init);
  if (r.signal?.aborted) throw r.signal.reason;
  const headers = {};
  r.headers.forEach((v, k) => { headers[k] = v; });
  const text = r.body === null || typeof r.body === 'string';
  const id = ++call;
  const job = H.fetch(id, JSON.stringify({ url: r.url, method: r.method, headers, body: text ? r.body : toBase64(view(r.body)), binary: !text }));
  const stop = r.signal
    ? new Promise((_, no) => r.signal.addEventListener('abort', () => { H.cancel(id); no(r.signal.reason); }, { once: true }))
    : null;
  const raw = await (stop ? Promise.race([job, stop]) : job);
  // three lines of head, then the body: no escaping of a page of two million characters
  const cut = raw.indexOf('\n');
  const head = JSON.parse(raw.slice(0, cut));
  if (head.error) throw new TypeError(`Network request failed: ${head.error}`);
  const body = raw.slice(cut + 1);
  return new g.Response(head.binary ? fromBase64(body) : body, head);
};

export const note = (tag, msg) => H.log(tag, msg);
export const store = { get: (k) => H.get(k), set: (k, v) => H.set(k, v) };

// The analysed YouTube player, kept as a file by the app (Lab: src/music/ytCache.ts)
const REMOTE = 'https://raw.githubusercontent.com/henrywizzrd/zyx/player-cache';
export const LIBRARY = '18.3.0';
export class FileCache {
  cache_dir = 'youtubei';
  has(key) { return H.fileHas(key); }
  async fetchRemote(key) {
    if (!/^[0-9a-f]{8}$/i.test(key)) return false;
    try {
      const res = await fetch(`${REMOTE}/v${LIBRARY}/${key}`, { headers: { 'x-zyx-binary': '1' } });
      if (!res.ok) { note('music', `no ready-made player "${key}" (${res.status}) · js/src/host.js FileCache`); return false; }
      const buf = new Uint8Array(await res.arrayBuffer());
      if (buf.length < 1024) return false;
      H.fileSet(key, toBase64(buf));
      note('music', `downloaded ready-made player "${key}" (${Math.round(buf.length / 1024)} KB) · js/src/host.js FileCache`);
      return true;
    } catch (e) {
      note('music', `ready-made player "${key}" failed: ${e?.message ?? e} · js/src/host.js FileCache`);
      return false;
    }
  }
  async get(key) {
    if (!H.fileHas(key) && !(await this.fetchRemote(key))) return undefined;
    const t = H.fileGet(key);
    return t ? fromBase64(t).buffer : undefined;
  }
  async set(key, value) { H.fileSet(key, toBase64(new Uint8Array(value))); }
  async remove(key) { H.fileSet(key, ''); }
}
