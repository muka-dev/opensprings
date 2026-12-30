// Prüft Emojis, Bilder, Reaktionen, Moderation, Einblendung, QR-Code und den Fehlergrund in echten Browserfenstern.
// Aufruf: npm test (braucht Playwright mit Chromium)
const { spawn } = require('child_process');
const assert = require('assert');
const { chromium } = require('playwright');

const PORT = 8788, URL0 = `http://localhost:${PORT}`;
const sleep = ms => new Promise(r => setTimeout(r, ms));

(async () => {
  const srv = spawn('node', ['server.js'], { cwd: __dirname, env: { ...process.env, PORT, ROOM_KEY: 'raum', MOD_KEY: 'chef', ALLOWED_ORIGIN: '', BOT_MS: '' }, stdio: 'ignore' });
  await sleep(700);
  const browser = await chromium.launch({ args: ['--disable-features=WebRtcHideLocalIpsWithMdns'] });
  const errors = [];
  const open = async (query, init) => {
    const p = await (await browser.newContext()).newPage();
    p.on('pageerror', e => errors.push(e.message));
    if (init) await p.addInitScript(init);
    await p.goto(`${URL0}/?k=raum&stun=0&server=${URL0}&${query}`);
    return p;
  };
  const last = p => p.locator('#log .m').last();
  const says = async (p, text) => { await sleep(450); await p.fill('#text', text); await p.press('#text', 'Enter'); };
  const has = (p, text) => p.locator('#log .m', { hasText: text }).waitFor({ timeout: 8000 });
  try {
    // Ein Browser, der keine Wege hergibt, wird nicht eingeplant
    const zu = await open('auto=1&name=zu&carry=1', () => { const R = RTCPeerConnection; window.RTCPeerConnection = function () { return new R({ iceTransportPolicy: 'relay' }); }; });
    await zu.locator('#status', { hasText: 'keine direkte Verbindung' }).waitFor({ timeout: 8000 });
    let text = await (await fetch(URL0 + '/bericht?k=raum')).text();
    assert.ok(text.includes('Browser sperrt direkte Wege') && text.includes('fehlt noch'), 'Sperre und fehlende Geräte stehen in der Auswertung');
    const mod = await open('auto=1&name=chef&mod=chef');
    const anna = await open('auto=1&name=anna&carry=1');
    const ben = await open('auto=1&name=ben&carry=1');
    await sleep(1500);
    // Ein Gerät ohne jeden direkten Weg: bleibt am Server, die Auswertung nennt den Grund
    const cara = await open('auto=1&name=cara&carry=1', () => { RTCPeerConnection.prototype.setRemoteDescription = () => new Promise(() => {}); });
    const obs = await open('overlay=1&qr=1');
    await sleep(500);

    await anna.click('#emo'); await anna.click('#wahl button >> text=🎉'); await says(anna, await anna.inputValue('#text') + ' hallo');
    for (const p of [mod, ben, cara, obs]) await has(p, '🎉 hallo');

    await has(ben, 'hallo'); await last(ben).click(); await ben.click('.leiste button >> text=❤️');
    await anna.locator('.zahlen', { hasText: '❤️ 1' }).waitFor({ timeout: 4000 });

    const png = await anna.evaluate(() => { const c = document.createElement('canvas'); c.width = 3000; c.height = 2000; const g = c.getContext('2d'); g.fillStyle = '#1387AD'; g.fillRect(0, 0, 3000, 2000); return c.toDataURL('image/png').split(',')[1]; });
    await sleep(450);
    await anna.setInputFiles('#datei', { name: 'a.png', mimeType: 'image/png', buffer: Buffer.from(png, 'base64') });
    for (const p of [mod, anna, ben, cara]) await p.locator('#log img').waitFor({ timeout: 8000 });
    assert.strictEqual(await ben.locator('#log img').evaluate(i => i.naturalWidth), 720, 'Bild wird verkleinert');
    await obs.locator('#log img').waitFor({ state: 'attached', timeout: 8000 });
    assert.strictEqual(await obs.locator('#log img').isVisible(), false, 'Einblendung zeigt Bild erst nach Freigabe');
    await mod.locator('#log .m:has(img)').click({ position: { x: 5, y: 5 } }); await mod.click('.leiste button >> text=Im Stream zeigen');
    await obs.locator('#log img').waitFor({ timeout: 4000 });
    assert.ok(await obs.locator('#qr img').isVisible(), 'QR-Code in der Einblendung');

    await sleep(450); await anna.setInputFiles('#datei', { name: 'a.png', mimeType: 'image/png', buffer: Buffer.from(png, 'base64') });
    await anna.locator('#status', { hasText: 'alle 10 Sekunden' }).waitFor({ timeout: 4000 });

    assert.strictEqual(await ben.locator('.leiste button >> text=Löschen').count(), 0);
    await says(ben, 'böses Wort'); await has(mod, 'böses Wort'); await has(anna, 'böses Wort');
    await last(mod).click(); await mod.click('.leiste button >> text=Sperren');
    for (const p of [anna, ben, cara, obs]) await p.locator('#log .m', { hasText: 'böses Wort' }).waitFor({ state: 'detached', timeout: 4000 });
    await says(ben, 'noch da?'); await sleep(1500);
    assert.strictEqual(await mod.locator('#log .m', { hasText: 'noch da?' }).count(), 0, 'Gesperrte schreiben nicht mehr');

    await anna.click('#einladen');
    assert.ok(await anna.locator('#qr img').isVisible());

    await sleep(8000);
    const bericht = await (await fetch(URL0 + '/bericht?k=raum')).text();
    assert.ok(/keine Antwort vom Geber: host/.test(bericht), 'Fehlergrund steht in der Auswertung');
    assert.strictEqual((await fetch(URL0 + '/token?k=raum&mod=falsch')).status, 403);
    assert.strictEqual(await cara.evaluate(() => window.__s.bad) + await ben.evaluate(() => window.__s.bad), 0);
    await mod.setViewportSize({ width: 390, height: 780 }); await anna.setViewportSize({ width: 390, height: 780 }); await anna.click('#qrzu');
    await mod.locator('#log .m:has(img)').click({ position: { x: 5, y: 5 } });
    await mod.screenshot({ path: process.env.SHOT || '/dev/null', type: 'png' });
    assert.deepStrictEqual(errors, []);
    console.log('alles bestanden');
  } finally { await browser.close(); srv.kill(); }
})().catch(e => { console.error(e.message); process.exit(1); });
