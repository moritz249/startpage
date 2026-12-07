// Mono-Sync: ein winziger Speicher für verschlüsselte Datenblöcke (Cloudflare Worker + KV).
// Der Server sieht nie den Sync-Code und nie die Aufgaben – nur eine ID (Hash des Codes) und unlesbaren Datensalat.
//
//   GET    /v1/<id>   → { rev, data }   (rev 0 = noch nichts gespeichert)
//   PUT    /v1/<id>   ← { base, data }  speichert nur, wenn base die aktuelle rev ist, sonst 409 mit dem aktuellen Stand
//   DELETE /v1/<id>   löscht den Block („Neuer Code“)

const ORIGINS = ['https://moritz249.github.io', 'http://localhost:8080', 'http://127.0.0.1:8080'];   // nur diese Seiten dürfen zugreifen
const MAX_BYTES = 512 * 1024;                                                // Obergrenze pro Datenblock
const TTL = 60 * 60 * 24 * 365;                                              // unbenutzte Blöcke verschwinden nach einem Jahr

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

    const m = new URL(req.url).pathname.match(/^\/v1\/([0-9a-f]{64})$/);
    if (!m) return json({ error: 'not found' }, 404);
    const id = m[1];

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
      if (body.base !== rev) return json(cur || { rev: 0, data: null }, 409);   // jemand war schneller: erst holen, dann neu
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
