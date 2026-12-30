// Probe: startet den Server, lässt N echte Browserfenster beitreten, schreibt Nachrichten,
// schaltet Träger ab und prüft, ob jede Nachricht bei jedem ankommt.
// Aufruf: node probe.js [Fenster=60] [Anteil Mittragende in Prozent=80]
const { spawn } = require('child_process');
const { chromium } = require('playwright');

const N = +process.argv[2] || 60, CARRY = (+process.argv[3] || 80) / 100, PORT = 8787, URL0 = `http://localhost:${PORT}`;
const sleep = ms => new Promise(r => setTimeout(r, ms));
const pct = (a, p) => a.length ? a.slice().sort((x, y) => x - y)[Math.min(a.length - 1, Math.floor(a.length * p))] : 0;
const stats = async () => (await fetch(URL0 + '/stats')).json();

(async () => {
  const srv = spawn('node', ['server.js'], { cwd: __dirname, env: { ...process.env, PORT, ROOM_KEY: '', ALLOWED_ORIGIN: '', BOT_MS: '' }, stdio: 'ignore' });
  await sleep(700);
  // Ohne diese Angabe versteckt Chromium lokale Adressen hinter .local-Namen, die im Container niemand auflöst.
  const browser = await chromium.launch({ args: ['--disable-features=WebRtcHideLocalIpsWithMdns'] });
  const ctx = await browser.newContext();
  const pages = [];
  const t0 = Date.now();
  for (let i = 0; i < N; i++) {   // die ersten zehn schreiben nur und tragen nicht mit
    const p = await ctx.newPage();
    p.goto(`${URL0}/?auto=1&stun=0&server=${URL0}&name=z${i}&carry=${i >= 10 && i - 10 < N * CARRY ? 1 : 0}`).catch(() => {});
    pages.push(p);
    if (i % 10 === 9) await sleep(150);
  }
  console.log(`${N} Fenster geöffnet in ${((Date.now() - t0) / 1000).toFixed(1)} s`);
  let s;
  for (let i = 0; i < 40; i++) { await sleep(1000); s = await stats(); if (s.online === N && s.mesh >= Math.floor(N * CARRY * 0.9) - s.roots) break; }
  s = await stats();
  console.log(`Nach ${((Date.now() - t0) / 1000).toFixed(0)} s: ${s.online} im Raum, ${s.mesh} vom Chat getragen, ${s.roots} direkt am Server als erste Träger, Versuche ${s.counts.attempts}, gescheitert ${s.counts.failed}`);

  const sendRound = async (count, label) => {
    for (let i = 0; i < count; i++) {
      const p = pages[i % 10];
      if (!p.isClosed()) await p.evaluate(t => window.__say(t), `${label} ${i + 1}`);
      await sleep(200);
    }
  };
  const before = (await stats()).bytes;
  await sendRound(100, 'Runde 1');
  await sleep(2500);
  const mid = await stats();

  // Fünf Träger mit Abnehmern fallen aus
  const victims = mid.tree.filter(c => c.kids > 0 && !/^z\d$/.test(c.name)).slice(0, 5);
  for (const v of victims) await pages[+v.name.slice(1)].close();
  console.log(`Abgeschaltet: ${victims.length} Träger mit zusammen ${victims.reduce((a, v) => a + v.kids, 0)} Abnehmern`);
  await sendRound(60, 'Runde 2');
  await sleep(5000);
  const end = await stats();

  let complete = 0, open = 0, bad = 0; const via = { server: 0, peer: 0, pull: 0 }, lat = { server: [], peer: [], pull: [] }; let worst = null;
  for (const p of pages) {
    if (p.isClosed()) continue;
    const r = await p.evaluate(() => window.__s);
    open++; bad += r.bad;
    if (r.got === end.seq - r.first) complete++; else if (!worst || r.got < worst.got) worst = { got: r.got, want: end.seq - r.first };
    for (const k in via) via[k] += r.via[k];
    for (const [k, ms] of r.lat) lat[k].push(ms);
  }
  const depths = end.tree.filter(c => c.fed === 'mesh').map(c => c.depth);
  const out = {
    fenster: N, anteilMittragende: CARRY, offenAmEnde: open, nachrichten: end.seq,
    vollstaendig: `${complete} von ${open}`, schlechtesterFall: worst, falscheUnterschriften: bad,
    getragenVorAusfall: `${mid.mesh} von ${mid.online}`, getragenAmEnde: `${end.mesh} von ${end.online}`,
    laengsteKette: Math.max(0, ...depths),
    uebergabeSekunden: { median: pct(mid.handover, .5) / 1000, p95: pct(mid.handover, .95) / 1000 },
    zustellung: via,
    laufzeitMs: { server: [pct(lat.server, .5), pct(lat.server, .95)], peer: [pct(lat.peer, .5), pct(lat.peer, .95)], nachgeholt: [pct(lat.pull, .5), pct(lat.pull, .95)] },
    verbindungsversuche: end.counts,
    serverBytesRunde1: { nachrichten: mid.bytes.feed - before.feed, takt: mid.bytes.takt - before.takt, nachgeholt: mid.bytes.pull - before.pull, ohneKaskade: mid.bytes.baseline - before.baseline }
  };
  out.ersparnisRunde1 = 1 - (out.serverBytesRunde1.nachrichten + out.serverBytesRunde1.takt + out.serverBytesRunde1.nachgeholt) / out.serverBytesRunde1.ohneKaskade;
  console.log(JSON.stringify(out, null, 1));
  await browser.close(); srv.kill();
  process.exit(complete === open && bad === 0 ? 0 : 1);
})().catch(e => { console.error(e); process.exit(2); });
