// Live-Raum „Kaskade“, Probe. Ein Prozess: liefert die Seite aus, vergibt Gastkarten,
// nimmt Nachrichten an, unterschreibt sie und vermittelt die direkten Verbindungen.
// Stufe: Probe. TLS bringt der Hoster mit. Geheimnisse stehen nur in Umgebungsvariablen.
const http = require('http'), fs = require('fs'), path = require('path'), crypto = require('crypto');
const { WebSocketServer } = require('ws');

const PORT = +process.env.PORT || 8787;
const FANOUT = 3;                                        // höchstens drei Abnehmer je Träger
const ROOM_KEY = process.env.ROOM_KEY || '';             // Raumcode im Link, leer = offen
const ALLOWED_ORIGIN = process.env.ALLOWED_ORIGIN || ''; // Adresse der Oberfläche, z. B. https://name.github.io, leer = jede
const BOT_MS = +process.env.BOT_MS || 0;                 // >0: der Server schreibt selbst alle so viele Millisekunden
const WEB = path.join(__dirname, '..', 'docs', 'live');  // die Oberfläche, dieselben Dateien wie auf GitHub Pages
const MAX_TRIES = 3, ATTACH_TIMEOUT = 8000, MIN_GAP_MS = 400, MAX_TEXT = 300;

const SECRET = crypto.randomBytes(32);
const { publicKey, privateKey } = crypto.generateKeyPairSync('ed25519');
const PUB = publicKey.export({ type: 'spki', format: 'der' }).subarray(-32).toString('base64');

const b64u = b => Buffer.from(b).toString('base64url');
function makeToken(name) {
  const body = b64u(JSON.stringify({ sub: crypto.randomUUID().slice(0, 8), name, exp: Date.now() + 10 * 60 * 1000 }));
  return body + '.' + b64u(crypto.createHmac('sha256', SECRET).update(body).digest());
}
function readToken(tok) {
  const [body, mac] = String(tok || '').split('.');
  if (!body || !mac) return null;
  const want = b64u(crypto.createHmac('sha256', SECRET).update(body).digest());
  if (mac.length !== want.length || !crypto.timingSafeEqual(Buffer.from(mac), Buffer.from(want))) return null;
  const p = JSON.parse(Buffer.from(body, 'base64url'));
  return p.exp > Date.now() ? p : null;
}

const clients = new Map();   // id -> Zuschauer
const pool = [];             // Träger in der Reihenfolge, in der sie Plätze bekamen
const history = [];          // letzte Nachrichten zum Nachholen
let seq = 0, roots = 0;
const bytes = { feed: 0, takt: 0, signal: 0, pull: 0, other: 0, baseline: 0 };
const handover = [];         // Millisekunden vom Beitritt bis zur Übergabe
const counts = { attempts: 0, failed: 0, lost: 0 };
const attempts = [];         // je Versuch: wer mit wem, Ergebnis, Art der Verbindung
const gone = [];             // Kurzbericht der Zuschauer, die wieder gegangen sind

function send(c, obj, kind) {
  if (c.ws.readyState !== 1) return;
  const s = JSON.stringify(obj);
  c.ws.send(s);
  bytes[kind || 'other'] += s.length;
}
const live = c => c && clients.get(c.id) === c;
const eligible = c => live(c) && c.carry && (c.root || c.fed === 'mesh') && c.kids.size + c.reserved < FANOUT;
function inSubtree(cand, self) {
  for (let c = cand, i = 0; c; c = clients.get(c.parent), i++) { if (c === self || i > 64) return true; }
  return false;
}
function findParent(c) {                 // älteste freie Plätze zuerst, so bleibt der Baum flach
  while (pool.length && !live(pool[0])) pool.shift();
  for (const p of pool) if (eligible(p) && !inSubtree(p, c)) return p;
  return null;
}
function toServer(c) {                   // zurück auf die Leitung zum Server
  const p = clients.get(c.parent);
  if (p) p.kids.delete(c.id);
  c.parent = null; c.fed = 'server'; c.tries = 0; c.nextTry = Date.now() + 1000;
}
function endAttempt(c, ok, pair) {
  const p = clients.get(c.pending);
  attempts.push({ ok: !!(ok && live(p)), kind: c.dev.mobile ? 'Handy' : 'Rechner', net: c.dev.net, geber: p ? (p.dev.mobile ? 'Handy' : 'Rechner') : '?', pair: pair || '', ms: Date.now() - c.tryStart });
  if (attempts.length > 5000) attempts.shift();
  if (p) p.reserved = Math.max(0, p.reserved - 1);
  clearTimeout(c.timer); c.pending = null;
  if (ok && live(p)) {
    c.fed = 'mesh'; c.parent = p.id; p.kids.add(c.id);
    if (!c.handed) { c.handed = true; handover.push(Date.now() - c.joined); }
    if (!pool.includes(c)) pool.push(c);
  } else {
    counts.failed++; c.tries++; c.nextTry = Date.now() + 3000;
  }
}
function plan() {
  const now = Date.now(), want = Math.max(2, Math.round(Math.sqrt(clients.size)));
  for (const c of clients.values()) {
    if (!c.carry || c.fed !== 'server' || c.root || c.pending || c.tries >= MAX_TRIES || now < c.nextTry) continue;
    if (roots < want && c.kids.size === 0) { c.root = true; roots++; pool.push(c); continue; }
    const p = findParent(c);
    if (!p) continue;
    counts.attempts++; c.pending = p.id; p.reserved++; c.tryStart = Date.now();
    c.timer = setTimeout(() => endAttempt(c, false), ATTACH_TIMEOUT);
    send(c, { t: 'attach', parent: p.id }, 'signal');
  }
}
setInterval(plan, 500);
// Der Takt geht an alle. So fällt jedem Gerät auf, wenn ihm beim Wechsel der Versorgung etwas entgangen ist.
setInterval(() => { for (const c of clients.values()) send(c, { t: 'takt', seq }, 'takt'); }, 1000);

function say(c, text) {
  const now = Date.now();
  text = String(text || '').slice(0, MAX_TEXT).trim();
  if (!text || now - c.lastSay < MIN_GAP_MS) return;
  c.lastSay = now;
  publish(c.name, text);
}
function publish(from, text) {
  const now = Date.now();
  const m = { t: 'msg', seq: ++seq, from, text, ts: now };
  m.sig = crypto.sign(null, Buffer.from(`${m.seq}|${m.from}|${m.ts}|${m.text}`), privateKey).toString('base64');
  history.push(m); if (history.length > 2000) history.shift();
  const len = JSON.stringify(m).length;
  for (const k of clients.values()) { bytes.baseline += len; if (k.fed === 'server') send(k, m, 'feed'); }
}

if (BOT_MS) { let n = 0; setInterval(() => { if (clients.size) publish('Uhr', 'Tick ' + (++n)); }, BOT_MS); }

function stats() {
  const depth = c => { let d = 0; for (let p = clients.get(c.parent); p && d < 64; p = clients.get(p.parent)) d++; return d; };
  const list = [...clients.values()];
  return {
    attempts, gone, online: list.length, mesh: list.filter(c => c.fed === 'mesh').length, roots, seq, bytes, counts, handover,
    tree: list.map(c => ({ id: c.id, name: c.name, carry: c.carry, dev: c.dev, rep: c.rep, fed: c.fed, root: c.root, parent: c.parent, kids: c.kids.size, depth: depth(c) }))
  };
}

const TYPES = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8' };
const server = http.createServer((req, res) => {
  const u = new URL(req.url, 'http://x');
  res.setHeader('access-control-allow-origin', ALLOWED_ORIGIN || '*');
  const json = o => { res.writeHead(200, { 'content-type': 'application/json' }); res.end(JSON.stringify(o)); };
  if (u.pathname === '/health') return json({ ok: true });
  if (u.pathname === '/token' || u.pathname === '/stats' || u.pathname === '/bericht') {
    if (ROOM_KEY && u.searchParams.get('k') !== ROOM_KEY) { res.writeHead(403, { 'content-type': 'text/plain; charset=utf-8' }); return res.end('Raumcode fehlt oder ist falsch.'); }
    if (u.pathname === '/token') {
      const name = (u.searchParams.get('name') || 'gast').replace(/[^\p{L}\p{N}_. -]/gu, '').slice(0, 24) || 'gast';
      return json({ token: makeToken(name) });
    }
    if (u.pathname === '/stats') return json(stats());
    res.writeHead(200, { 'content-type': 'text/html; charset=utf-8' });
    return res.end(bericht());
  }
  const file = u.pathname === '/' ? 'index.html' : u.pathname === '/config.js' ? 'config.js' : null;
  if (!file) { res.writeHead(404); return res.end('nicht gefunden'); }
  res.writeHead(200, { 'content-type': TYPES[path.extname(file)] });
  fs.createReadStream(path.join(WEB, file)).pipe(res);
});

// Auswertung zum Mitlesen im Browser, lädt sich alle fünf Sekunden neu
function bericht() {
  const s = stats(), esc = t => String(t).replace(/[&<>]/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;' }[c]));
  const med = a => a.length ? a.slice().sort((x, y) => x - y)[Math.floor(a.length / 2)] : 0;
  const groups = {}, pairs = {};
  for (const a of s.attempts) { const k = a.kind + ' an ' + a.geber + (a.net ? ' (' + a.net + ')' : ''); (groups[k] = groups[k] || []).push(a); }
  for (const a of s.attempts) if (a.ok) pairs[a.pair || 'unbekannt'] = (pairs[a.pair || 'unbekannt'] || 0) + 1;
  const all = s.tree.map(c => ({ name: c.name, dev: c.dev, rep: c.rep, fed: c.fed, kids: c.kids, da: true })).concat(s.gone.map(g => ({ ...g, da: false })));
  const row = c => { const r = c.rep || {}, want = r.top != null ? r.top - r.first : 0;
    return `<tr><td>${esc(c.name)}</td><td>${c.dev.mobile ? 'Handy' : 'Rechner'} ${esc(c.dev.net || '')}</td><td>${c.da ? (c.fed === 'mesh' ? 'vom Chat getragen' : 'am Server') : 'gegangen'}</td><td>${c.kids || 0}</td><td>${r.got != null ? r.got + ' von ' + want : 'noch kein Bericht'}</td><td>${r.peer || 0}</td><td>${r.pull || 0}</td><td>${r.hidden || 0}</td></tr>`; };
  const ok = s.attempts.filter(a => a.ok).length;
  return `<!DOCTYPE html><html lang="de"><meta charset="utf-8"><meta http-equiv="refresh" content="5"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Live-Raum: Auswertung</title>
<style>body{font:15px/1.45 system-ui,sans-serif;margin:20px;color:#2A2B4A;background:#FFF8EC}h1,h2{color:#23255A}table{border-collapse:collapse;background:#fff;margin:8px 0 20px}td,th{border:1px solid #E9DFCC;padding:5px 10px;text-align:left}th{font-size:13px;color:#6A6C8C}.wide{overflow-x:auto}</style>
<h1>Live-Raum: Auswertung</h1>
<p><b>${s.online}</b> im Raum, davon <b>${s.mesh}</b> vom Chat getragen und <b>${s.roots}</b> erste Träger direkt am Server. Nachrichten bisher: <b>${s.seq}</b>.</p>
<p>Direkte Verbindungen: <b>${ok} von ${s.attempts.length}</b> Versuchen gelungen${s.attempts.length ? ' (' + Math.round(100 * ok / s.attempts.length) + ' %)' : ''}. Übergabe im Mittel nach <b>${(med(s.handover) / 1000).toFixed(1)} s</b>. Abgerissene Verbindungen: <b>${s.counts.lost}</b>.</p>
<p>Daten vom Server: Nachrichten ${s.bytes.feed} Bytes, Takt ${s.bytes.takt}, nachgeholt ${s.bytes.pull}, Vermittlung ${s.bytes.signal}. Ohne Kaskade wären es ${s.bytes.baseline} Bytes für Nachrichten gewesen.</p>
<h2>Versuche nach Gerät und Netz</h2><table><tr><th>Wer an wen</th><th>gelungen</th><th>Dauer im Mittel</th></tr>
${Object.entries(groups).map(([k, a]) => `<tr><td>${esc(k)}</td><td>${a.filter(x => x.ok).length} von ${a.length}</td><td>${(med(a.filter(x => x.ok).map(x => x.ms)) / 1000).toFixed(1)} s</td></tr>`).join('') || '<tr><td colspan="3">noch keine</td></tr>'}</table>
<h2>Art der gelungenen Verbindungen</h2><table><tr><th>eigene Seite / Gegenseite</th><th>Anzahl</th></tr>
${Object.entries(pairs).map(([k, n]) => `<tr><td>${esc(k)}</td><td>${n}</td></tr>`).join('') || '<tr><td colspan="2">noch keine</td></tr>'}</table>
<p>host = gleiches Netz, srflx oder prflx = durch den Router hindurch.</p>
<h2>Geräte</h2><div class="wide"><table><tr><th>Name</th><th>Gerät, Netz</th><th>Stand</th><th>trägt für</th><th>Nachrichten erhalten</th><th>über den Chat</th><th>nachgeholt</th><th>im Hintergrund</th></tr>
${all.map(row).join('')}</table></div></html>`;
}

const wss = new WebSocketServer({ noServer: true });
server.on('upgrade', (req, sock, head) => {
  const u = new URL(req.url, 'http://x'), who = u.pathname === '/ws' && readToken(u.searchParams.get('token'));
  const from = req.headers.origin || '', own = from.replace(/^https?:\/\//, '') === req.headers.host;
  if (!who || clients.has(who.sub) || (ALLOWED_ORIGIN && from !== ALLOWED_ORIGIN && !own)) return sock.destroy();
  wss.handleUpgrade(req, sock, head, ws => join(ws, who));
});

function join(ws, who) {
  const c = { id: who.sub, name: who.name, ws, carry: false, fed: 'server', parent: null, kids: new Set(), reserved: 0,
              dev: { mobile: false, net: '' }, rep: null, tryStart: 0, root: false, tries: 0, pending: null, timer: null, nextTry: Date.now() + 1000, joined: Date.now(), handed: false, lastSay: 0 };
  clients.set(c.id, c);
  send(c, { t: 'welcome', id: c.id, name: c.name, pub: PUB, seq, online: clients.size });
  ws.on('message', raw => {
    let m; try { m = JSON.parse(raw); } catch { return; }
    if (m.t === 'hello') { c.carry = !!m.carry; c.dev = { mobile: !!(m.dev && m.dev.mobile), net: String((m.dev && m.dev.net) || '').slice(0, 12) }; }
    else if (m.t === 'report') c.rep = { got: m.got | 0, first: m.first | 0, top: m.top | 0, peer: m.peer | 0, pull: m.pull | 0, hidden: m.hidden | 0 };
    else if (m.t === 'say') say(c, m.text);
    else if (m.t === 'sig') {            // Vermittlung nur zwischen einem Paar, das der Server zusammengeführt hat
      const o = clients.get(m.to);
      if (o && (c.pending === o.id || o.pending === c.id)) send(o, { t: 'sig', from: c.id, data: m.data }, 'signal');
    }
    else if (m.t === 'up') { if (c.pending) endAttempt(c, !!m.ok, String(m.pair || '').slice(0, 24)); }
    else if (m.t === 'lost') {
      if (c.fed === 'mesh') { counts.lost++; toServer(c); }
    }
    else if (m.t === 'need') {
      const want = new Set((m.seqs || []).slice(0, 200));
      for (const h of history) if (want.has(h.seq)) send(c, h, 'pull');
    }
  });
  ws.on('close', () => {
    if (clients.get(c.id) !== c) return;
    if (c.pending) endAttempt(c, false);
    const p = clients.get(c.parent); if (p) p.kids.delete(c.id);
    for (const id of c.kids) { const k = clients.get(id); if (k && k.parent === c.id) toServer(k); }
    if (c.root) roots--;
    gone.push({ name: c.name, dev: c.dev, rep: c.rep, fed: c.fed, kids: 0 }); if (gone.length > 500) gone.shift();
    clients.delete(c.id);
  });
}

server.listen(PORT, () => console.log(`Live-Raum läuft auf Port ${PORT}` + (ROOM_KEY ? ', mit Raumcode' : ', ohne Raumcode')));
