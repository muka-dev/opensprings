<a name="top"></a>
<p align="center">
  <img src="docs/img/banner.svg" alt="OpenSprings. Your people. Your spring." width="100%">
</p>

<p align="center">
  <a href="README.de.md"><b>Deutsch</b></a> ·
  <a href="#try">Try it</a> ·
  <a href="docs/erste-schritte.md">First steps</a> ·
  <a href="docs/brunnen-aufsetzen.md">Run a spring</a> ·
  <a href="docs/sicherheit.md">Security and limits</a> ·
  <a href="docs/fahrplan.md">Roadmap</a> ·
  <a href="#people">People</a>
</p>

<p align="center">
  <a href="LICENSE"><img alt="Licence: AGPL-3.0" src="https://img.shields.io/badge/licence-AGPL--3.0-12779A?style=flat-square"></a>
  <a href="app/README.md"><img alt="Android app 0.5.0" src="https://img.shields.io/badge/app-0.5.0-12779A?style=flat-square&logo=android&logoColor=white"></a>
  <a href="docs/fahrplan.md"><img alt="Status: early test version" src="https://img.shields.io/badge/status-early%20test%20version-F2994A?style=flat-square"></a>
  <a href="https://github.com/muka-dev/opensprings/commits/main"><img alt="Last commit" src="https://img.shields.io/github/last-commit/muka-dev/opensprings?style=flat-square&color=12779A"></a>
  <a href="https://github.com/muka-dev/opensprings/issues"><img alt="Open issues" src="https://img.shields.io/github/issues/muka-dev/opensprings?style=flat-square&color=12779A"></a>
  <a href="https://github.com/muka-dev/opensprings/stargazers"><img alt="GitHub stars" src="https://img.shields.io/github/stars/muka-dev/opensprings?style=flat-square&color=F2994A"></a>
</p>

<p align="center">
  <img alt="Feed: none" src="https://img.shields.io/badge/feed-none-0B2F45?style=flat-square">
  <img alt="Ads: none" src="https://img.shields.io/badge/ads-none-0B2F45?style=flat-square">
  <img alt="Algorithm: none" src="https://img.shields.io/badge/algorithm-none-0B2F45?style=flat-square">
  <img alt="Google services: none" src="https://img.shields.io/badge/Google%20services-none-0B2F45?style=flat-square">
  <img alt="Follower count: we do not count" src="https://img.shields.io/badge/follower%20count-we%20don't%20count-0B2F45?style=flat-square">
  <a href="docs/sicherheit.md"><img alt="Independent audit: not yet" src="https://img.shields.io/badge/independent%20audit-not%20yet-D9742B?style=flat-square"></a>
</p>

<h1 align="center">A small chat space that belongs to you<br>and the people around you</h1>

<p align="center">
  Your profile on the big platforms stays your stage.<br>
  A spring is the room behind it: no feed, no ads, no ranking. Just the people you invited.
</p>

<p align="center">
  <img src="docs/img/buehne-und-brunnen.svg" alt="Left: a stage with one sender and a large crowd. Right: a small circle of people around a spring, everyone connected to everyone." width="92%">
</p>

<table align="center">
  <tr>
    <td width="50%" valign="top" align="center"><b>The stage</b><br>One person sends, thousands watch.<br>Somebody else decides who sees what.</td>
    <td width="50%" valign="top" align="center"><b>The spring</b><br>8 to 150 people, and everybody talks.<br>It runs on a server you picked.</td>
  </tr>
</table>

<p align="center"><b>Keep the stage. Add the spring.</b></p>

OpenSprings is two things in one repository: **a slim Android app** and **the recipe for the server behind it**, which we call a spring (German: *Brunnen*, the village well, where people met long before feeds). Under the hood it is a plain [Matrix](https://matrix.org) server with careful defaults.

It is free software. It is also young, and we say so: read [what does not work yet](#limits) before you rely on it.

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/img/app-dunkel.png">
    <img src="docs/img/app-hell.png" alt="Screens of the app: sign in, list of rooms, a conversation, invite by QR code" width="100%">
  </picture>
</p>

## <img src="docs/img/icons/drop.svg" width="28" align="top" alt=""> Why

If you run a community on someone else's platform, you know the feeling. Reach goes down for reasons nobody explains. An account gets locked on a Friday evening. The list of your people is not yours to keep.

A spring does not fix the platform, and it does not ask you to leave it. It adds one quiet place where:

- your people can be reached even when an algorithm looks the other way,
- everybody can talk, not only the person with the profile,
- the conversations sit on a server you chose, and you can read every line of the software that runs there.

We do not promise reach or income. A spring is smaller than a profile, and that is the point. When a room grows beyond 150 people, open a second one.

<details>
<summary><b>Stage or spring? The honest comparison</b></summary>
<br>

| | The stage (big platform) | The spring |
|---|---|---|
| Reach | Huge | None. On purpose |
| Who decides what people see | An algorithm | Nobody. Newest message at the bottom |
| Ads | Yes | No |
| People in the room | Thousands | 8 to 150 |
| Who talks | Mostly you | Everybody |
| Where it lives | Their servers | A server you picked |
| What it costs | Your attention | Someone has to run a small server |
| How polished it is | Many years of polish | Version 0.5. We are working on it |
| Our advice | Keep it | Add it |

</details>

## <img src="docs/img/icons/check.svg" width="28" align="top" alt=""> What works today

Version 0.5.0, December 2026. Version 0.4.0 runs on a real phone. What 0.5.0 adds (updates from inside the app, the stacked widget, reconnecting after a restart) has passed its tests but has not been checked on a device yet.

<table>
  <tr>
    <td width="50%" valign="top"><img src="docs/img/icons/key.svg" width="40" alt=""><br><b>Sign in</b><br>To any spring, with name and password.</td>
    <td width="50%" valign="top"><img src="docs/img/icons/qr.svg" width="40" alt=""><br><b>Join by link or QR code</b><br>The app asks before it joins anything that came from outside.</td>
  </tr>
  <tr>
    <td valign="top"><img src="docs/img/icons/lock.svg" width="40" alt=""><br><b>Read and write, encrypted</b><br>End to end, text only. The server stores ciphertext.</td>
    <td valign="top"><img src="docs/img/icons/bell.svg" width="40" alt=""><br><b>Notifications without Google</b><br>The app holds its own connection. No Firebase, no Play Services.</td>
  </tr>
  <tr>
    <td valign="top"><img src="docs/img/icons/widget.svg" width="40" alt=""><br><b>Home screen widget</b><br>The latest messages, and a switch called "quiet until tomorrow".</td>
    <td valign="top"><img src="docs/img/icons/update.svg" width="40" alt=""><br><b>Updates without a store</b><br>Switch it on and the app asks its own spring for a newer version. Off by default.</td>
  </tr>
  <tr>
    <td valign="top"><img src="docs/img/icons/looks.svg" width="40" alt=""><br><b>Looks like part of the phone</b><br>Material 3, light and dark, system colours on Android 12 and later.</td>
    <td valign="top"><img src="docs/img/icons/device.svg" width="40" alt=""><br><b>Careful on the device</b><br>Encrypted database, key in the Android Keystore, password never stored.</td>
  </tr>
  <tr>
    <td valign="top" colspan="2"><img src="docs/img/icons/server.svg" width="40" alt=""><br><b>One test spring is running</b><br>Synapse and Element behind Caddy. Sign-up is closed, accounts are created by the operator, and it does not talk to other Matrix servers.</td>
  </tr>
</table>

<p align="center">
  <img src="docs/img/widget.png" alt="The home screen widget with two recent messages and the switch Ruhe bis morgen" width="340">
</p>

### From a QR code to your first message

```mermaid
flowchart LR
    A(["Someone sends you<br/>a link or QR code"]) --> B["Invitation page<br/>of the spring"]
    B -->|Android| C["OpenSprings app"]
    B -->|"anything else"| D["Browser,<br/>nothing to install"]
    C --> E{"The app asks:<br/>join this room?"}
    E -->|yes| F(["You are in.<br/>Say hello."])
    D --> F
```

<a name="limits"></a>

## <img src="docs/img/icons/cone.svg" width="28" align="top" alt=""> What does not work yet

We would rather you hear it from us.

| How much it matters | What is missing | What that means for you |
|---|---|---|
| **Serious** | **The app does not verify devices** | Messages are end-to-end encrypted, but the app trusts every device the server reports. Whoever runs the spring, or takes over its server, could add a device to an account and read along from then on. Until this is built, privacy depends on trusting the operator. |
| Good to know | **The operator sees metadata** | Who is in which room, when, and the names of rooms. That is how Matrix works. |
| Good to know | **No key backup** | Sign out or reinstall, and older messages can no longer be read on that device. |
| Good to know | **Not audited** | The threat model was written by the people who wrote the code. Nobody independent has checked it. |
| Missing feature | **No pictures, no creating rooms in the app, no iOS** | Rooms are created in the web interface for now. |
| Missing feature | **Not in any app store** | You build it yourself, or you get a signed file from the operator of your spring. |
| New | **Server package in [`brunnen/`](brunnen/README.md)** (guide in German) | Fill in one file, run one command. Not yet tried on a real server. |
| Missing feature | **German interface only** | English comes first on the list. |

The name OpenSprings is a working name; a trademark check is still pending ([name and logo](MARKE.md)). Everything in detail: [Security and limits](docs/sicherheit.md).

### Who can read what

```mermaid
sequenceDiagram
    autonumber
    participant A as Anna's phone
    participant S as The spring (server)
    participant B as Ben's phone
    A->>S: Which devices are in this room?
    S-->>A: Ben's phone
    Note over A: encrypts "See you Wednesday"<br/>for exactly these devices
    A->>S: ciphertext
    Note over S: stores ciphertext,<br/>cannot read it
    S->>B: ciphertext
    Note over B: decrypts and shows<br/>"See you Wednesday"
    Note over A,S: The gap today: step 2 is not double-checked.<br/>The app believes the server's list of devices.
```

<a name="try"></a>

## <img src="docs/img/icons/play.svg" width="28" align="top" alt=""> Try it

<details open>
<summary><b>You were invited to a spring</b></summary>
<br>

Open the link or scan the code. The invitation page leads into the room: with the app on Android, if the operator of your spring offers it, or in the browser without installing anything. Step by step: [First steps](docs/erste-schritte.md).

</details>

<details>
<summary><b>You want to build the app</b></summary>
<br>

You need Android Studio, or a JDK 21 and the Android SDK (platform 36).

```bash
git clone https://github.com/muka-dev/opensprings.git
cd opensprings/app
./gradlew :androidApp:assembleDebug
```

The file lands in `androidApp/build/outputs/apk/debug/`. Signing, tests and the layout of the code are described in [`app/README.md`](app/README.md).

</details>

<details>
<summary><b>You want to run a spring</b></summary>
<br>

Use the package in [`brunnen/`](brunnen/README.md) (guide in German): clone, fill in address and name, `docker compose up -d`. You need a server with Docker and a domain. Hosting you can simply book does not exist yet.

</details>

## <img src="docs/img/icons/parts.svg" width="28" align="top" alt=""> How it fits together

```mermaid
flowchart LR
    A["OpenSprings app<br/>(Android)"] -- "HTTPS, content encrypted" --> C
    B["Web interface<br/>(Element)"] -- "HTTPS, content encrypted" --> C
    C["Caddy<br/>certificate, locked paths"] --> D["Synapse<br/>Matrix server"]
    D --> E[("Messages,<br/>stored encrypted")]
    C --> F["Invitation page<br/>link and QR code"]
```

We did not invent a protocol and we did not write any cryptography. OpenSprings is the small app, the defaults and the explanation around them. Because a spring is an ordinary Matrix server, you are not locked into our app: any Matrix client can talk to it.

<p align="center">
  <img alt="Kotlin Multiplatform" src="https://img.shields.io/badge/Kotlin%20Multiplatform-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white">
  <img alt="Jetpack Compose" src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white">
  <img alt="Material 3" src="https://img.shields.io/badge/Material%203-757575?style=for-the-badge&logo=materialdesign&logoColor=white">
  <img alt="Matrix" src="https://img.shields.io/badge/Matrix-000000?style=for-the-badge&logo=matrix&logoColor=white">
  <img alt="Docker" src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white">
  <img alt="Caddy" src="https://img.shields.io/badge/Caddy-1F88C0?style=for-the-badge&logo=caddy&logoColor=white">
</p>

## <img src="docs/img/icons/map.svg" width="28" align="top" alt=""> Where this is going

```mermaid
timeline
    title Roadmap, without dates on purpose
    section Done
        0.1 to 0.4 : Sign in, join, read, write : Notifications without Google : Widget, invitation by QR code
        0.5 : Updates from inside the app : Stacked widget : Licences in the app
        Spring : Server package, one folder, one command : Backup and restore scripts
    section Next
        Trust : Verify devices : Show whether a room is encrypted : Checksums for dependencies
        App : Key backup : Create rooms, send pictures : English interface
    section Later
        Open questions : iOS : Springs that talk to each other : Independent audit
```

No dates: very few people carry this project, and a date we miss helps nobody. The full list is in the [roadmap](docs/fahrplan.md).

<a name="people"></a>

## <img src="docs/img/icons/people.svg" width="28" align="top" alt=""> People

### Who builds this

<p>
  <a href="https://github.com/muka-dev/opensprings/graphs/contributors"><img src="https://contrib.rocks/image?repo=muka-dev/opensprings" alt="Everyone who has committed to this repository"></a>
</p>

That picture fills itself. Here is who does what:

| Who | What |
|---|---|
| [muka-dev](https://github.com/muka-dev) | The idea and the direction. Tests every version on a real phone, holds the signing key, runs the test spring, decides what goes in. |
| Claude, an AI model by Anthropic | Wrote most of the code, the tests and these pages, directed and checked by a human. We would rather say so than let you guess. |
| **You?** | The next row is free. |

### Whose shoulders we stand on

OpenSprings is a thin layer. The heavy lifting was done by people who have never heard of us:

| Project | What we get from it |
|---|---|
| [Matrix](https://matrix.org) | The open protocol everything here speaks |
| [Trixnity](https://gitlab.com/connect2x/trixnity/trixnity) and vodozemac | Matrix in Kotlin, and the encryption |
| [Synapse](https://github.com/element-hq/synapse) | The server |
| [Element](https://github.com/element-hq/element-web) | The web interface |
| [Caddy](https://caddyserver.com) | Certificates that renew themselves, and a door that stays shut |
| [ZXing](https://github.com/zxing/zxing) | QR codes |

Thank you. If you like OpenSprings, go and star them first.

### Four ways to help, three of them without code

<table>
  <tr>
    <td width="25%" valign="top" align="center"><img src="docs/img/icons/chat.svg" width="40" alt=""><br><b>Try it and tell us</b><br>"I expected X and got Y" is gold.</td>
    <td width="25%" valign="top" align="center"><img src="docs/img/icons/book.svg" width="40" alt=""><br><b>Fix our words</b><br>If you had to read it twice, that is our mistake.</td>
    <td width="25%" valign="top" align="center"><img src="docs/img/icons/server.svg" width="40" alt=""><br><b>Run a spring</b><br>And write down what the guide forgot.</td>
    <td width="25%" valign="top" align="center"><img src="docs/img/icons/key.svg" width="40" alt=""><br><b>Send code</b><br>Test first. No home-made cryptography.</td>
  </tr>
</table>

How exactly: [Contribute](docs/mitmachen.md). Found a security hole? Please not in a public issue with details; the way is described in [Security and limits](docs/sicherheit.md).

## <img src="docs/img/icons/chat.svg" width="28" align="top" alt=""> Questions people ask

<details>
<summary><b>Is this the next Instagram?</b></summary>
<br>
No. It is the room behind your profile. Nobody goes viral here, and that is the feature.
</details>

<details>
<summary><b>Can my 50,000 followers join?</b></summary>
<br>
Please don't. A room is meant for 8 to 150 people who actually talk. How many readers a small server can carry has not been measured yet, so we will not guess a number.
</details>

<details>
<summary><b>Is it secure?</b></summary>
<br>
Messages are end-to-end encrypted, with cryptography we did not write ourselves. But the app does not verify devices yet, so today you have to trust whoever runs your spring. For conversations where you cannot do that, this version is the wrong tool. The long answer: <a href="docs/sicherheit.md">Security and limits</a>.
</details>

<details>
<summary><b>Why is it not in the Play Store?</b></summary>
<br>
On purpose, for now. You get a signed file from the operator of your spring, or you build it yourself.
</details>

<details>
<summary><b>Do I have to use your app?</b></summary>
<br>
No. A spring is an ordinary Matrix server. Element and other Matrix apps work too.
</details>

<details>
<summary><b>Did an AI really write this?</b></summary>
<br>
Most of it, yes: code, tests and this page, with a human deciding what gets built and checking the result on a real phone. That is exactly why the list of limits above is so long. We wrote down everything we know is missing.
</details>

<details>
<summary><b>Why "spring"?</b></summary>
<br>
A spring is a source of water, a season, and a jump. The German word in the docs is <i>Brunnen</i>, the village well: the place where people met and talked, long before anyone invented a feed.
</details>

## <img src="docs/img/icons/book.svg" width="28" align="top" alt=""> Documentation

| | |
|---|---|
| [First steps](docs/erste-schritte.md) | You have an invitation. What now? |
| [Run a spring](docs/brunnen-aufsetzen.md) | The server: what you need, how the test spring is set up |
| [Security and limits](docs/sicherheit.md) | What is protected, what is not, in plain words |
| [Roadmap](docs/fahrplan.md) | What comes next and in which order |
| [Contribute](docs/mitmachen.md) | Reporting bugs, sending changes |
| [The app](app/README.md) | Building, signing, tests, layout of the code |

The docs are written in German. Translations are welcome.

## <img src="docs/img/icons/scale.svg" width="28" align="top" alt=""> Licence

[AGPL-3.0](LICENSE). You may use, study, change and pass on the software. If you run a changed version as a service for others, you share your changes under the same licence.

Trixnity, sqlitenity and ZXing are under Apache-2.0. Synapse, Element, Caddy and Matrix are projects and names of their respective owners; OpenSprings is not affiliated with them.

<p align="center">
  <br>
  <img src="docs/img/logo.svg" width="56" alt="">
  <br>
  <sub>Built by one human and one AI. Complaints to both.</sub>
  <br>
  <a href="#top"><sub>Back to top</sub></a>
</p>
