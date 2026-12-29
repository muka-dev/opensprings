// Kaskade: Simulation eines Live-Raums. Läuft im Browser (window.Kaskade) und in Node (module.exports).
// Modell: Jeder kommt zuerst am Server an. Wer mitträgt, hängt sich an einen anderen Träger
// und reicht selbst an höchstens `fanout` Geräte weiter. Der Server schickt dann nur noch den Takt.
(function (g) {
  function rng(seed) {
    let s = seed >>> 0;
    return function () {
      s = (s + 0x6D2B79F5) >>> 0;
      let t = s;
      t = Math.imul(t ^ (t >>> 15), t | 1);
      t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
      return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
    };
  }

  const DEFAULTS = {
    viewers: 1000,      // Zuschauer am Ende des Ansturms
    rush: 20,           // Sekunden, in denen sie eintreffen
    msgRate: 8,         // Nachrichten je Sekunde im Raum
    msgBytes: 300,      // Bytes je Nachricht mit Unterschrift und Rahmen (Annahme)
    carry: 0.8,         // Anteil der Zuschauer, die mittragen
    p2pOk: 0.8,         // Chance je Versuch, dass die direkte Verbindung steht (Annahme)
    fanout: 3,          // höchstens so viele Abnehmer je Träger
    connectMin: 2,      // Sekunden bis zum ersten Verbindungsversuch
    connectMax: 5,
    maxTries: 3,
    churnPerMin: 0.03,  // Anteil, der je Minute geht und ersetzt wird
    taktBytes: 80,      // Bytes je Sekunde und getragenem Zuschauer für den Takt
    signalBytes: 8000,  // Bytes Vermittlung je Verbindungsversuch
    serverMs: 40,       // Laufzeit Server zum Zuschauer
    hopMs: 60,          // Laufzeit je Weitergabe
    detectS: 1.5,       // so lange dauert es, bis eine Lücke auffällt
    seed: 7
  };

  function createSim(opts) {
    const P = Object.assign({}, DEFAULTS, opts || {});
    const rand = rng(P.seed);
    const nodes = [];      // alle lebenden Zuschauer
    const pool = [];       // Träger mit laufender Versorgung (mögliche Eltern), wird träge bereinigt
    let t = 0, spawned = 0, nextId = 0, roots = 0, head = 0;
    let signalWindow = 0;  // Vermittlungs-Bytes der letzten Sekunde, geglättet
    const totals = { joined: 0, left: 0, attempts: 0, failed: 0, gaveUp: 0, repaired: 0 };

    function spawn() {
      const n = {
        id: nextId++, t0: t, alive: true,
        carrier: rand() < P.carry,
        fed: 'server', parent: null, kids: [], root: false,
        tryAt: t + P.connectMin + rand() * (P.connectMax - P.connectMin),
        tries: 0, blocked: false, late: 0, depth: 0,
        a: rand() * Math.PI * 2, off: 0, r: rand()
      };
      nodes.push(n);
      totals.joined++;
      return n;
    }

    function depthOf(n) {
      let d = 0;
      while (n.parent) { n = n.parent; d++; if (d > 64) break; }
      return d;
    }
    function inSubtree(candidate, self) {
      let c = candidate, i = 0;
      while (c) { if (c === self) return true; c = c.parent; if (++i > 64) return true; }
      return false;
    }
    function eligible(c) {
      return c.alive && c.carrier && (c.root || c.fed === 'mesh') && c.kids.length < P.fanout;
    }

    // Der Server füllt die ältesten freien Plätze zuerst. So bleibt der Baum flach.
    function findParent(n) {
      while (head < pool.length && !eligible(pool[head])) head++;
      if (head > 4096) { pool.splice(0, head); head = 0; }
      for (let i = head, seen = 0; i < pool.length && seen < 40; i++) {
        const c = pool[i];
        if (!eligible(c)) continue;
        seen++;
        if (!inSubtree(c, n)) return c;
      }
      return null;
    }

    function leave(n) {
      n.alive = false;
      totals.left++;
      if (n.root) roots--;
      if (n.parent) {
        const k = n.parent.kids; k.splice(k.indexOf(n), 1);
        if (eligible(n.parent)) pool.push(n.parent);
      }
      for (const k of n.kids) {     // Abnehmer fallen auf den Server zurück, ihr Ast bleibt an ihnen hängen
        k.parent = null; k.fed = 'server'; k.late = P.detectS;
        k.tryAt = t + P.detectS + 1 + rand() * 2; k.tries = 0;
        totals.repaired++;
      }
      n.kids = []; n.parent = null;
    }

    function step(dt) {
      t += dt;
      // Ankunft
      const due = Math.min(P.viewers, Math.floor(P.viewers * Math.min(1, t / Math.max(0.1, P.rush))));
      while (spawned < due) { spawn(); spawned++; }
      // Kommen und Gehen
      const pLeave = P.churnPerMin / 60 * dt;
      let gone = 0;
      for (let i = nodes.length - 1; i >= 0; i--) {
        const n = nodes[i];
        if (n.late > 0) n.late -= dt;
        if (t - n.t0 > 5 && rand() < pLeave) {
          leave(n); nodes[i] = nodes[nodes.length - 1]; nodes.pop(); gone++;
        }
      }
      for (let i = 0; i < gone; i++) spawn();
      // Verbindungsversuche
      const wantRoots = Math.max(8, Math.round(Math.sqrt(nodes.length)));
      let signal = 0;
      for (const n of nodes) {
        if (!n.carrier || n.fed !== 'server' || n.root || n.blocked || t < n.tryAt) continue;
        if (roots < wantRoots && n.kids.length === 0) { n.root = true; roots++; pool.push(n); continue; }
        const p = findParent(n);
        if (!p) { n.tryAt = t + 1; continue; }
        totals.attempts++; signal += P.signalBytes;
        if (rand() < P.p2pOk) {
          n.parent = p; p.kids.push(n); n.fed = 'mesh';
          n.off = (p.kids.length - 2) * 0.55 + (rand() - 0.5) * 0.2;
          pool.push(n);
        } else {
          totals.failed++; n.tries++;
          if (n.tries >= P.maxTries) { n.blocked = true; totals.gaveUp++; }
          else n.tryAt = t + 3 + rand() * 3;
        }
      }
      signalWindow += (signal / dt - signalWindow) * Math.min(1, dt);
    }

    // Tiefe aller getragenen Zuschauer neu bestimmen (Breitensuche von allen, die der Server versorgt)
    function layout() {
      const q = [];
      for (const n of nodes) if (n.fed === 'server') { n.depth = 0; if (n.kids.length) q.push(n); }
      for (let i = 0; i < q.length; i++) {
        const n = q[i];
        for (const k of n.kids) { k.depth = n.depth + 1; q.push(k); }
      }
    }

    function stats() {
      layout();
      let onServer = 0, onMesh = 0, late = 0, maxDepth = 0;
      const depths = [];
      for (const n of nodes) {
        if (n.fed === 'server') onServer++; else { onMesh++; depths.push(n.depth); if (n.depth > maxDepth) maxDepth = n.depth; }
        if (n.late > 0) late++;
      }
      depths.sort(function (a, b) { return a - b; });
      const p95d = depths.length ? depths[Math.min(depths.length - 1, Math.floor(depths.length * 0.95))] : 0;
      const perMsg = P.msgRate * P.msgBytes;
      const load = onServer * perMsg + onMesh * P.taktBytes + signalWindow;   // Bytes je Sekunde
      const base = nodes.length * perMsg;
      return {
        t: t, online: nodes.length, onServer: onServer, onMesh: onMesh, roots: roots, late: late,
        maxDepth: maxDepth, p95Ms: P.serverMs + p95d * P.hopMs,
        loadMbit: load * 8 / 1e6, baseMbit: base * 8 / 1e6,
        carrierUpKbit: P.fanout * perMsg * 8 / 1000, totals: totals
      };
    }

    function dropShare(share) {   // für den Knopf „Träger fallen aus“
      let k = 0;
      for (let i = nodes.length - 1; i >= 0; i--) {
        const n = nodes[i];
        if (n.carrier && n.kids.length && rand() < share) { leave(n); nodes[i] = nodes[nodes.length - 1]; nodes.pop(); k++; }
      }
      for (let i = 0; i < k; i++) spawn();
      return k;
    }

    return { P: P, nodes: nodes, step: step, stats: stats, layout: layout, dropShare: dropShare };
  }

  // Ein Lauf ohne Bild, für Tabellen: liefert Spitze und Dauerlast
  function run(opts, seconds) {
    const sim = createSim(opts);
    let peak = 0, peakBase = 0, s = null, steadySum = 0, steadyN = 0, lateMax = 0;
    const total = seconds || 120;
    for (let i = 0; i < total * 10; i++) {
      sim.step(0.1);
      if (i % 10 === 9) {
        s = sim.stats();
        if (s.loadMbit > peak) peak = s.loadMbit;
        if (s.baseMbit > peakBase) peakBase = s.baseMbit;
        if (s.late > lateMax) lateMax = s.late;
        if (s.t > total - 30) { steadySum += s.loadMbit; steadyN++; }
      }
    }
    return { peak: peak, base: peakBase, steady: steadySum / steadyN, share: s.onMesh / s.online,
             maxDepth: s.maxDepth, p95Ms: s.p95Ms, roots: s.roots, lateMax: lateMax, totals: s.totals, online: s.online };
  }

  const api = { createSim: createSim, run: run, DEFAULTS: DEFAULTS };
  if (typeof module !== 'undefined' && module.exports) module.exports = api; else g.Kaskade = api;
})(typeof window !== 'undefined' ? window : globalThis);
