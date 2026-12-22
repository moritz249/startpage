// Mono sync: a tiny store for encrypted blobs (Cloudflare Worker + KV).
// The server never sees the sync code or the tasks – only an ID (hash of the code) and unreadable ciphertext.
//
//   GET    /v1/<id>   → { rev, data }   (rev 0 = nothing stored yet)
//   PUT    /v1/<id>   ← { base, data }  stores only if base is the current rev, otherwise 409 with the current state
//   DELETE /v1/<id>   deletes the blob (“New code”)
//
// Planned notifications for the iPhone (Web Push): a web app sleeps in the background there, so the server has to wake it.
//   GET    /push/key  → { key }         public VAPID key (created by the worker itself on first use)
//   PUT    /push/<id> ← { endpoint, items: [{ at, data }] }  replaces everything planned for this device
//   DELETE /push/<id>                   forgets the device
// `data` is encrypted on the device for its own browser (RFC 8291). The server only learns the push address and the times,
// and forgets both as soon as nothing is planned any more.

import { DurableObject } from 'cloudflare:workers';

const ORIGINS = ['https://moritz249.github.io', 'http://localhost:8080', 'http://127.0.0.1:8080'];   // only these sites may access it
const MAX_BYTES = 512 * 1024;                                                // size limit per blob
const PUSH_HOSTS = /^([a-z0-9-]+\.)*(push\.apple\.com|fcm\.googleapis\.com|push\.services\.mozilla\.com|notify\.windows\.com)$/;   // real push services only
const PUSH_MAX = 60, PUSH_BYTES = 4096, PUSH_AHEAD = 15 * 864e5;               // planned messages per device, size of one, how far ahead
const TTL = 60 * 60 * 24 * 365;                                              // unused blobs expire after one year

export default {
  async fetch(req, env) {
    const origin = req.headers.get('Origin') || '';
    const cors = {
      'Access-Control-Allow-Origin': ORIGINS.includes(origin) ? origin : ORIGINS[0],
      'Access-Control-Allow-Methods': 'GET, PUT, DELETE, OPTIONS',
      'Access-Control-Allow-Headers': 'Content-Type',
      'Access-Control-Max-Age': '86400',
      'Vary': 'Origin'
    };
    const json = (body, status = 200) => new Response(JSON.stringify(body), {
      status, headers: { ...cors, 'Content-Type': 'application/json', 'Cache-Control': 'no-store' }
    });
    if (req.method === 'OPTIONS') return new Response(null, { status: 204, headers: cors });

    const path = new URL(req.url).pathname;
    if (path === '/push/key' && req.method === 'GET') return json({ key: await env.PUSH.get(env.PUSH.idFromName('vapid')).publicKey() });
    const dev = path.match(/^\/push\/([0-9a-f]{64})$/);
    if (dev) {
      if (req.method !== 'PUT' && req.method !== 'DELETE') return json({ error: 'method not allowed' }, 405);
      if (env.WRITES) {
        const { success } = await env.WRITES.limit({ key: 'push ' + (req.headers.get('CF-Connecting-IP') || 'unknown') });
        if (!success) return json({ error: 'too many requests' }, 429);
      }
      const stub = env.PUSH.get(env.PUSH.idFromName('dev ' + dev[1]));
      if (req.method === 'DELETE') { await stub.forget(); return new Response(null, { status: 204, headers: cors }); }
      const text = await req.text();
      if (text.length > MAX_BYTES) return json({ error: 'too large' }, 413);
      let plan; try { plan = pushPlan(JSON.parse(text)); } catch { plan = null; }
      if (!plan) return json({ error: 'bad request' }, 400);
      await stub.plan(plan.endpoint, plan.items);
      return json({ planned: plan.items.length });
    }

    const m = path.match(/^\/v1\/([0-9a-f]{64})$/);
    if (!m) return json({ error: 'not found' }, 404);
    const id = m[1];

    // Writes per IP are limited (binding WRITES in wrangler.toml): the free KV plan allows 1,000 writes a day,
    // a script without a limit could use them up and stop sync for everyone. Reads stay free.
    if ((req.method === 'PUT' || req.method === 'DELETE') && env.WRITES) {
      const { success } = await env.WRITES.limit({ key: req.headers.get('CF-Connecting-IP') || 'unknown' });
      if (!success) return json({ error: 'too many requests' }, 429);
    }

    if (req.method === 'GET') {
      const cur = await env.MONO.get(id, 'json');
      return json(cur || { rev: 0, data: null });
    }
    if (req.method === 'PUT') {
      const text = await req.text();
      if (text.length > MAX_BYTES) return json({ error: 'too large' }, 413);
      let body;
      try { body = JSON.parse(text); } catch { return json({ error: 'bad json' }, 400); }
      if (typeof body.data !== 'string' || !Number.isInteger(body.base)) return json({ error: 'bad request' }, 400);
      const cur = await env.MONO.get(id, 'json');
      const rev = cur ? cur.rev : 0;
      if (body.base !== rev) return json(cur || { rev: 0, data: null }, 409);   // someone was faster: fetch first, then retry
      const next = { rev: rev + 1, data: body.data };
      await env.MONO.put(id, JSON.stringify(next), { expirationTtl: TTL });
      return json({ rev: next.rev });
    }
    if (req.method === 'DELETE') {
      await env.MONO.delete(id);
      return new Response(null, { status: 204, headers: cors });
    }
    return json({ error: 'method not allowed' }, 405);
  }
};

// Check a plan from outside; null = not acceptable
function pushPlan(body) {
  const u = new URL(body.endpoint);
  if (u.protocol !== 'https:' || u.port || !PUSH_HOSTS.test(u.hostname) || body.endpoint.length > 1000) return null;
  if (!Array.isArray(body.items) || body.items.length > PUSH_MAX) return null;
  const now = Date.now(), items = [];
  for (const { at, data } of body.items) {
    if (!Number.isFinite(at) || at > now + PUSH_AHEAD || typeof data !== 'string' || data.length > PUSH_BYTES * 4 / 3 + 4) return null;
    atob(data);   // throws on anything that isn't base64
    items.push({ at, data });
  }
  return { endpoint: u.href, items: items.sort((a, b) => a.at - b.at) };
}

const b64u = bytes => btoa(String.fromCharCode(...new Uint8Array(bytes))).replace(/\+/g, '-').replace(/\//g, '_').replace(/=+$/, '');
const text64 = obj => b64u(new TextEncoder().encode(JSON.stringify(obj)));

// One object per device (its plan and an alarm for the next message) and one named 'vapid' (the server's key pair)
export class Push extends DurableObject {
  // ---- device ----
  async plan(endpoint, items) {
    const old = await this.ctx.storage.get('items');
    if (!items.length) { if (old) await this.forget(); return; }
    await this.ctx.storage.put({ endpoint, items });
    await this.ctx.storage.setAlarm(items[0].at);
  }
  async forget() { await this.ctx.storage.deleteAlarm(); await this.ctx.storage.deleteAll(); }
  async alarm() {
    const endpoint = await this.ctx.storage.get('endpoint'), before = await this.ctx.storage.get('items');
    if (!endpoint || !before) return;
    const due = before.filter(x => x.at <= Date.now()), done = new Set();
    let again = 0;
    for (const x of due) {
      const s = await this.send(endpoint, x.data).catch(() => 0);
      if (s === 404 || s === 410) return this.forget();                        // app removed or permission withdrawn
      if ((s === 0 || s === 429 || s >= 500) && Date.now() - x.at < 120e3) { again = Date.now() + 15e3; continue; }   // try again for two minutes
      if (s >= 400) console.warn('push refused', s);
      done.add(x.data);
    }
    // the device may have sent a new plan while we were sending: work on what is stored now (every message is encrypted anew, so `data` is unique)
    const rest = ((await this.ctx.storage.get('items')) || []).filter(x => !done.has(x.data));
    if (!rest.length) return this.forget();
    await this.ctx.storage.put('items', rest);
    await this.ctx.storage.setAlarm(Math.max(rest[0].at, again));
  }
  async send(endpoint, data) {
    const auth = await this.env.PUSH.get(this.env.PUSH.idFromName('vapid')).authFor(new URL(endpoint).origin);
    const res = await fetch(endpoint, {
      method: 'POST', body: Uint8Array.from(atob(data), c => c.charCodeAt(0)),
      headers: { Authorization: auth, TTL: '900', Urgency: 'high', 'Content-Encoding': 'aes128gcm', 'Content-Type': 'application/octet-stream' }
    });
    await res.body?.cancel();
    return res.status;
  }

  // ---- 'vapid' ----
  async keys() {
    let k = await this.ctx.storage.get('keys');
    if (!k) {
      const pair = await crypto.subtle.generateKey({ name: 'ECDSA', namedCurve: 'P-256' }, true, ['sign', 'verify']);
      k = { pub: b64u(await crypto.subtle.exportKey('raw', pair.publicKey)), jwk: await crypto.subtle.exportKey('jwk', pair.privateKey) };
      const first = await this.ctx.storage.get('keys');                        // a request at the same moment may have been first
      if (first) k = first; else await this.ctx.storage.put('keys', k);
    }
    return k;
  }
  async publicKey() { return (await this.keys()).pub; }
  // Signed proof of who is sending, valid for 12 hours, reused for 6 (Apple wants at most one new one per hour)
  async authFor(aud) {
    this.jwts ||= new Map();
    const hit = this.jwts.get(aud) || await this.ctx.storage.get('jwt ' + aud);
    if (hit && hit.until > Date.now()) { this.jwts.set(aud, hit); return hit.auth; }
    const { pub, jwk } = await this.keys(), enc = new TextEncoder();
    const head = text64({ typ: 'JWT', alg: 'ES256' }) + '.' + text64({ aud, exp: Math.floor(Date.now() / 1000) + 12 * 3600, sub: 'https://moritz249.github.io/startpage/' });
    const key = await crypto.subtle.importKey('jwk', jwk, { name: 'ECDSA', namedCurve: 'P-256' }, false, ['sign']);
    const sig = await crypto.subtle.sign({ name: 'ECDSA', hash: 'SHA-256' }, key, enc.encode(head));
    const next = { auth: `vapid t=${head}.${b64u(sig)}, k=${pub}`, until: Date.now() + 6 * 3600e3 };
    this.jwts.set(aud, next); await this.ctx.storage.put('jwt ' + aud, next);
    return next.auth;
  }
}
