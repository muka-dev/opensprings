<p align="center">
  <img src="docs/img/banner.svg" alt="OpenSprings. Your people. Your spring." width="100%">
</p>

<p align="center">
  <a href="README.de.md">Deutsch</a> ·
  <a href="docs/erste-schritte.md">First steps</a> ·
  <a href="docs/brunnen-aufsetzen.md">Run a spring</a> ·
  <a href="docs/sicherheit.md">Security and limits</a> ·
  <a href="docs/fahrplan.md">Roadmap</a> ·
  <a href="docs/mitmachen.md">Contribute</a>
</p>

<p align="center">
  <img alt="Licence: AGPL-3.0" src="https://img.shields.io/badge/licence-AGPL--3.0-12779A">
  <img alt="Status: early test version" src="https://img.shields.io/badge/status-early%20test%20version-F2994A">
  <img alt="Android app 0.5.0" src="https://img.shields.io/badge/Android%20app-0.5.0-12779A">
  <img alt="Built on Matrix" src="https://img.shields.io/badge/built%20on-Matrix-0B2F45">
</p>

# OpenSprings

**A small chat space that belongs to you and the people around you.** Your profile on the big platforms stays your stage. A spring is the room behind it: no feed, no ads, no ranking, just the people you invited.

OpenSprings is two things in one repository:

- **a slim Android app** for reading and writing in such a room, and
- **the recipe for the server behind it**, which we call a spring (German: *Brunnen*). It is a plain [Matrix](https://matrix.org) server with careful defaults.

It is free software under the AGPL-3.0. It is also young. Please read [what works today](#what-works-today) before you rely on it.

<p align="center">
  <img src="docs/img/app-hell.png" alt="Four screens of the app: sign in, list of rooms, a conversation, invite by QR code" width="100%">
</p>

## Why

If you run a community on someone else's platform, you know the feeling. Reach goes down for reasons nobody explains. An account gets locked on a Friday evening. The list of your people is not yours to keep.

A spring does not fix the platform, and it does not ask you to leave it. It adds one quiet place where:

- your people can be reached even when an algorithm looks the other way,
- everybody can talk, not only the person with the profile,
- the conversations sit on a server you chose, and you can read every line of the software that runs there.

We do not promise reach or income. A spring is smaller than a profile, and that is the point. We think of 8 to 150 people per room. When it grows beyond that, open a second one.

## What works today

Version 0.5.0, December 2026. Version 0.4.0 runs on a real phone. What 0.5.0 adds (updates from inside the app, the stacked widget, reconnecting after a restart) has passed its tests but has not been checked on a device yet.

| | |
|---|---|
| **Sign in** | to any spring, with name and password |
| **Join a room** | by invitation, link or QR code. The app asks before it joins anything that came from outside |
| **Read and write** | end-to-end encrypted, text only |
| **Notifications without Google** | the app holds its own connection, no Firebase, no Play Services |
| **Home screen widget** | the latest messages, and a "quiet until tomorrow" switch |
| **Updates without a store** | if you switch it on, the app asks its own spring for a newer version and installs it. Off by default |
| **Looks** | Material 3, light and dark, system colours on Android 12 and later |
| **On the device** | encrypted database, key in the Android Keystore, password never stored |
| **Server** | one test spring is running: Synapse and Element behind Caddy, sign-up closed, no federation |

<p align="center">
  <img src="docs/img/widget.png" alt="The home screen widget with two recent messages and the switch Ruhe bis morgen" width="340">
</p>

## What does not work yet

We would rather you hear it from us.

- **The app does not verify devices.** Messages are end-to-end encrypted, but the app trusts every device the server reports. Whoever runs the spring, or takes over its server, could add a device to an account and read along from then on. Until this is built, privacy depends on trusting the operator. Details in [Security and limits](docs/sicherheit.md).
- **The operator sees metadata**: who is in which room, when, and the names of rooms. That is how Matrix works.
- **No key backup.** Sign out or reinstall, and older messages can no longer be read on that device.
- **No pictures, no creating rooms in the app, no iOS.** Rooms are created in the web interface for now.
- **Not in any app store.** You build it yourself, or you get a signed file from the operator of your spring.
- **Not audited.** The threat model was written by the people who wrote the code. Nobody independent has checked it.
- **No one-command server package in this repository yet.** The docs describe the running test setup. The package follows.

The interface is German for now. The name OpenSprings is a working name; a trademark check is still pending.

## Try it

**You were invited to a spring.** Open the link or scan the code. The invitation page leads into the room: with the app on Android, if the operator of your spring offers it, or in the browser without installing anything. Step by step: [First steps](docs/erste-schritte.md).

**You want to build the app.** You need Android Studio or a JDK 21 and the Android SDK (platform 36).

```bash
git clone https://github.com/muka-dev/opensprings.git
cd opensprings/app
./gradlew :androidApp:assembleDebug
```

The file lands in `androidApp/build/outputs/apk/debug/`. Signing, tests and the layout of the code are described in [`app/README.md`](app/README.md).

**You want to run a spring.** Read [Run a spring](docs/brunnen-aufsetzen.md). Today that means Docker, a domain and an hour or two on the command line.

## How it fits together

```mermaid
flowchart LR
    A["OpenSprings app<br/>(Android)"] -- "HTTPS, content encrypted" --> C
    B["Web interface<br/>(Element)"] -- "HTTPS, content encrypted" --> C
    C["Caddy<br/>certificate, locked paths"] --> D["Synapse<br/>Matrix server"]
    D --> E[("Messages,<br/>stored encrypted")]
    C --> F["Invitation page<br/>link and QR code"]
```

We did not invent a protocol and we did not write any cryptography. Matrix and its encryption come from [Trixnity](https://gitlab.com/connect2x/trixnity/trixnity) with vodozemac. The server is [Synapse](https://github.com/element-hq/synapse), the web interface is [Element](https://github.com/element-hq/element-web), the door is [Caddy](https://caddyserver.com). OpenSprings is the small app, the defaults and the explanation around them.

Because a spring is an ordinary Matrix server, you are not locked into our app. Any Matrix client can talk to it.

## Documentation

| | |
|---|---|
| [First steps](docs/erste-schritte.md) | You have an invitation. What now? |
| [Run a spring](docs/brunnen-aufsetzen.md) | The server: what you need, how the test spring is set up |
| [Security and limits](docs/sicherheit.md) | What is protected, what is not, in plain words |
| [Roadmap](docs/fahrplan.md) | What comes next and in which order |
| [Contribute](docs/mitmachen.md) | Reporting bugs, sending changes, house rules |

The docs are written in German. Translations are welcome.

## Licence

[AGPL-3.0](LICENSE). You may use, study, change and pass on the software. If you run a changed version as a service for others, you share your changes under the same licence.

Trixnity and sqlitenity are under Apache-2.0, ZXing under Apache-2.0. Synapse and Element have their own licences and are not part of this repository.
