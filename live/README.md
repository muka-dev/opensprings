# Live room (prototype)

A chat room a streamer can open for a whole audience at once. People follow a link, pick a nickname and are in.
For the first seconds the server feeds everyone. Then viewers pass messages on to each other, each to at most three
others, and the server only fills gaps. The working name of this model is "Kaskade".

**This is a prototype.** Read the limits first.

## Limits

- **Measured on one machine only.** 60 browser windows, 160 messages, five carriers switched off on purpose:
  nothing was lost in three runs. How often direct connections succeed across real routers and mobile networks
  is not measured yet. That is what this setup is for.
- **Viewers who carry see each other's IP address** (one giver, up to three takers). The join screen says so next to
  the switch. Whether a default of "on" is acceptable where you live is for you to check.
- **Some browsers allow no direct connection** (for example Vanadium on GrapheneOS by default, or Brave with strict
  WebRTC settings). The page notices this on joining and leaves such devices on the server.
- **Guests have no accounts.** There is a rate limit per guest and an optional room code.
  Moderation is simple: delete a message, or block its author until the server restarts. Blocking goes by IP address,
  so it can silence others behind the same mobile carrier, and someone who changes networks gets back in.
- **The STUN service sees IP addresses.** `config.js` names a public one. Run your own if that matters to you.
- **Pictures cost bandwidth.** A picture is up to 60 KB per device the server feeds itself. Render's current free
  workspace includes 5 GB of outbound traffic a month; check their pricing page.
- **Free hosting sleeps.** On a free plan the first visitor after a pause waits about a minute.
- The interface is German for now.

## What the room can do

- Text and emojis, pictures (stills only, shrunk in the browser, which also drops location data), no video.
- Reactions: tap a message.
- **Invite** shows a QR code with the room link.
- **Moderation:** open the link with `&mod=YOUR-MOD-KEY`. Tap a message to delete it or block its author.
- **OBS overlay:** add a browser source with `...&overlay=1` (messages only, transparent), plus `&qr=1` for a QR code
  in the corner. Pictures appear there only after a moderator taps "Im Stream zeigen".

## How it works

1. Everyone arrives at the server first: a short-lived guest token, then a WebSocket.
2. Writing always goes to the server. It limits the rate, numbers each message and signs it (Ed25519).
3. Whoever carries is given a place by the server and passes messages on over WebRTC to at most three devices.
4. The server sends everyone a beat once a second (the highest number). A device that misses something fetches it from the server.
5. A device that cannot connect directly simply stays on the WebSocket. There is no TURN relay.
6. Every device checks the signature before it shows or passes on a message.

## Run your own copy

You need a GitHub account and an account at a host that runs Node.js with WebSockets.

1. **Fork this repository.**
2. **Start the server.** With Render: open `https://render.com/deploy?repo=https://github.com/YOUR-NAME/opensprings`,
   and when asked set `ROOM_KEY` to a word of your choice and `ALLOWED_ORIGIN` to `https://YOUR-NAME.github.io`.
   Any other host works too: root folder `live`, build `npm ci --omit=dev`, start `node server.js`.
3. **Edit `docs/live/config.js`:** set `server` to the address your host gave you, and name and colours if you like.
4. **Switch on GitHub Pages:** Settings, Pages, branch `main`, folder `/docs`.
5. **Share the link:** `https://YOUR-NAME.github.io/opensprings/live/?k=YOUR-ROOM-KEY`

Without GitHub Pages it works as well: the server delivers the same page at its own address.

| Setting | Where | Meaning |
|---|---|---|
| `name`, `farben` | `docs/live/config.js` | title and colours |
| `server` | `docs/live/config.js` | address of your server, empty if the server delivers the page |
| `stun` | `docs/live/config.js` | STUN service, empty for the same network only |
| `mittragen` | `docs/live/config.js` | whether "carry" is on when people join |
| `ROOM_KEY` | host, environment | room code in the link, empty for an open room |
| `MOD_KEY` | host, environment | moderation key, empty switches moderation off |
| `ALLOWED_ORIGIN` | host, environment | the only page address allowed to connect, empty for any |
| `BOT_MS` | host, environment | for tests: the server writes a message every so many milliseconds |

Secrets belong in the host's environment, never in `config.js`.

## Test with real devices

Set `BOT_MS=2000` so messages flow without typing. Open the link on phones and computers, on Wi-Fi and mobile data.
Then open `https://YOUR-SERVER/bericht?k=YOUR-ROOM-KEY`. It shows how many direct connections succeeded by device and
network, how long the handover took and whether every device received every message.

## Run and measure locally

```bash
cd live
npm install
npm start          # http://localhost:8787
node probe.js 60 80   # 60 windows, 80 percent carry; needs Playwright with Chromium
```

`sim.js` is the model for large rooms:

```bash
node -e "console.log(require('./sim.js').run({viewers:10000,rush:30,carry:.8,msgRate:20},150))"
```
