<div align="center">

# 白い熊 車

**Android Auto without Google — in black and yellow, in Japanese, with every colour yours to set.**

A fork of [AARE](https://github.com/prototux/AARE) with **major additions**: a black-and-yellow look for the phone and the car screen, a settings page where every colour, measure and font is settable, a home screen you arrange by touch and keep as named layouts, a configurable bar on the car screen, a full Japanese translation, and export and import of everything in one file.

Installs **side-by-side** with AARE (app id `shiroikuma.kuruma`).

**📥 Latest release: [`1.6.0+2026-12-24.09-01.g9a82bb05+005`](https://github.com/ShiroiKuma0/shiroikuma-kuruma/releases/latest)** — [all releases & APK downloads »](https://github.com/ShiroiKuma0/shiroikuma-kuruma/releases)

</div>

---

## 🟡 Black and yellow, everywhere
Black ground, pure yellow text and frames, on the phone and on the car screen. Buttons and switches are outlined pills; nothing is filled. The car gets a theme of its own, and AARE’s themes stay one tap away.

---

## 🎨 Every colour, measure and font is yours
The page “白い熊 車 UI” lists each item as a role of its own: texts, buttons, switches, dialogs, lists, menus, the car’s cards, bar and clock. Sliders set sizes, weights, frames and radii. Imported fonts go to the phone’s text, the car’s text and the car’s clock. A live preview stays pinned above the rows while you drag.

---

## 🧩 A home screen you arrange by touch
Columns of any width, cards of any height: tap, drag and carry them right in the preview on the phone. Keep as many arrangements as you like as named layouts, each with its picture, and switch between them from the phone’s main screen or in the car, also while driving. The bar can be off on the home screen, so that the map gets the whole width.

---

## 🕰️ The time in giant kanji
A clock that writes the time as Japanese does — 午後七時四十八分 — with the weekday, the date and the year of the era, in a brush font you import. Eighteen forms, from wide and low to a narrow strip, chosen from live pictures. It is a card of the home screen, or stands see-through over the map.

---

## 🎵 The full player for every app
An app that leaves its player to the car, such as [白い熊 音楽乙](https://github.com/ShiroiKuma0/shiroikuma-ongakuots), gets one: cover, title, seek bar, transport buttons and the app’s own buttons. The music card of the home screen carries the like, too.

---

## 🚗 A bar that fits your screen
A fixed width down to nothing, padding, button size, icon size up to 400 %, the gap between the items, and a position of its own for the clock, the status items and the apps — down to the very edge of the screen. Nothing is dropped on a low screen; the apps scroll. In a side bar the house stands at the very bottom with the app list right above it, so the apps get the room. No frames around the bar’s buttons unless you want them. The battery is a plain number with a bolt while charging, the network symbol says how the phone really reaches the internet — or that it does not — and one slider sizes battery, network and bell. Battery, weather and outside temperature shrink to a narrow bar instead of losing a digit at its edge. The app icons stand as close as the gap you set. The microphone button and the notification bell are optional, and the clock — like every other time on the car screen — can be 24-hour whatever the phone says. The gap around the cards and the width of the side cards are sliders too.

---

## 🖥️ The whole screen of the car
The picture fills everything the car shows, the strip along the edges that would otherwise stay black included — about 15 % more room in the Cadillac it was measured in. One switch turns it off.

## 🇯🇵 Japanese, in full
The whole app is translated into Japanese, AARE’s own strings included, and the app language is chosen inside the app from 26 languages. The car screen follows that choice.

---

## 🔎 Find any app, by name or app ID
The Apps page has the family’s filter look: a search field that finds an app by its name or its app ID, a share bar of the apps in the car and the hidden ones — tap a segment to see only those — 族 for the sister apps, and a fold-under with the state, the kind and the order. Chips are dragged into the order you like and pinned up into the row.

---

## 🔒 Inside the VPN, and still in the car
Android lets no app inside a strict VPN use the car’s Wi-Fi, so a wireless Android Auto app normally has to be excluded from the VPN — and then everything it sends goes around the tunnel. With [白い熊 考直](https://github.com/ShiroiKuma0/shiroikuma-kojiki) as the VPN, 白い熊 車 stays inside: 考直 joins the car’s Wi-Fi and carries the connection, which stays encrypted between 白い熊 車 and the car.

---

## 🎛️ The car’s keys run your tasks
A key of the steering wheel or the knob can run a task of [白い熊 自由作業盤](https://github.com/ShiroiKuma0/shiroikuma-jiyusagyoban) — one when it is pressed, another when it is held, a third on a double press. Start and end a voice memo without looking at a screen, or anything else a task can do. The tasks are picked from a tree of projects and groups, in colour and with a search, on the page “Car keys”. While a memo records, a red microphone stands over the map or in the car’s bar, and the music plays on after the last beep. The keys stand in blocks, each with a mark that says whether a hold works on it, and a key test shows which keys the car really sends.

---

## 📁 One file dialog for everything
Saving, opening and choosing a directory happen in one dialog of the app’s own, black and yellow like the rest: five looks from a plain list to picture tiles, the storages and the directories used last, a typed path, and a search by name, tag or regular expression that reaches into the directories below. Nothing is overwritten without a second question. It needs the access to all files; without it, Android’s own picker does the job.

---

## 📦 Export and import
One ZIP holds the look, the settings and the fonts, part by part. The sister apps can ask for an export on their own, behind a switch.

---

## Built on AARE
A fork of [AARE](https://github.com/prototux/AARE) by prototux and its contributors, which replaces the phone side of Android Auto with open-source software and no Google services. All of that work is theirs; the fork follows it commit by commit. The code remains under AARE’s licence, see [LICENSE](LICENSE). What each release adds is in [CHANGELOG-shiroikuma.md](CHANGELOG-shiroikuma.md).

## Building
```bash
git clone https://github.com/ShiroiKuma0/shiroikuma-kuruma.git && cd shiroikuma-kuruma
./build.sh :app:assembleRelease --console=plain
```
A release build needs a `keystore.properties` of your own; `./build.sh :app:assembleDebug` needs none.

---

*AARE’s own README follows, unchanged.*

# AARE

[<img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="54">](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/prototux/AARE)
[<img src="https://img.shields.io/badge/Discord-join%20the%20server-5865F2?logo=discord&logoColor=white&style=for-the-badge" alt="Join the Discord server" height="40">](https://discord.gg/FHVPUWHU6E)

**Android Auto, without Google.** AARE is an open-source replacement for the phone side of
Android Auto. Plug your phone into the car, or connect wirelessly, and get your navigation, music,
messages and voice assistant on the car's screen, with the apps *you* choose. No Google Play
Services, no account.

![The car screen: CoMaps guiding, the music, and the bar along the bottom](docs/screenshots/main.png)

## Highlights

**Your apps on the car screen**

- **Open navigation apps:** CoMaps, Organic Maps, OsmAnd and any app built with the AndroidX Car
  App Library, F-Droid builds included.
- **Any music app:** Tempus (Subsonic/Navidrome), podcasts, radio, local players: anything with a
  media library. Browse, search, see what's playing.
- **Messages, hands-free:** WhatsApp, Signal, SMS and other messaging apps, read aloud, marked as
  read, answered with the car keyboard when parked.
- **Your voice assistant:** the steering-wheel button opens the phone's assistant. Car-aware ones
  like [Lapin](https://github.com/prototux/lapin) answer over the map, hear the car's microphone
  and can drive the car screen: *"take me to the nearest charger"*, *"read my messages"*.
- **Google Maps and Waze directions:** their next turn shows on the dashboard and on the car's
  instrument cluster. On a rooted phone, an optional module even runs Google Maps, Waze, Spotify
  and the other apps Google locks to Android Auto.
- **Calls:** incoming calls over any screen, recent calls, favourites and a keypad, through the
  car's Bluetooth.
- **And more, when parked:** the phone's own screen in the car, a web browser, ordinary phone apps
  (with root or Shizuku), and the car's live data (speed, fuel, temperatures…).

**Looks the way you want**

- **Eight styles:** AARE, Android Auto, Android Auto (2019), CarPlay, Material You, High contrast,
  Night and Retro, with an accent colour of your choice ([see them below](https://github.com/prototux/AARE/wiki/Using-AARE#styles)).
- **Your dashboard:** map, music, next calendar event, latest notification and weather, shown,
  hidden and ordered as you like, over a wallpaper or your own photo.
- **Your own cards:** clocks and gauges drawn like smartwatch faces, from
  [JSON files](docs/custom-cards.md).
- **Every screen:** wide, ultra-wide (1920x720 and up) and portrait head units, day and night
  colours from the car, and video on the instrument cluster.

**Made for driving**

- Android Auto's driving restrictions, with a **passenger mode** to lift them.
- Touch, **rotary controllers** and the steering-wheel keys (voice, media, home, back).
- The **car's GPS** for your navigation apps, and Do Not Disturb with an automatic reply while
  you drive.

**Private and open**

- No Google services and no tracking. The only connections AARE makes itself: the weather
  ([Open-Meteo](https://open-meteo.com/), approximate position) and the update check (GitHub), both
  can be turned off, and the certificate download you ask for (or turn on to keep it up to date).
- GPL-3.0, in 20 languages.

## Documentation

The long guides are on the [wiki](https://github.com/prototux/AARE/wiki/Home):

- [Tested head units](https://github.com/prototux/AARE/wiki/Tested-head-units): the cars people tried AARE in, and how it went.
- [AA key extraction](https://github.com/prototux/AARE/wiki/AA-key-extraction): getting Android Auto's certificate for head units that need it.
- [Using AARE](https://github.com/prototux/AARE/wiki/Using-AARE): the car screen, the styles and the voice assistant.
- [Apps](https://github.com/prototux/AARE/wiki/Apps): which apps appear, the phone screen, the browser and car data, and apps Google locks.
- [Car audio](https://github.com/prototux/AARE/wiki/Car-audio): how the phone's sound gets to the car.
- [Troubleshooting](https://github.com/prototux/AARE/wiki/Troubleshooting): when something's off, VPNs, and living next to Google's Android Auto.
- [Developers](https://github.com/prototux/AARE/wiki/Developers): status, the desktop head unit, car tools, building and the code layout.

## Will it work in my car?

> [!NOTE]
> **AARE has been tried in 78 cars so far** ([the list](https://github.com/prototux/AARE/wiki/Tested-head-units)): 32 work, 24
> work with issues and 22 don't work yet. Most factory head units only accept Android Auto's
> own certificate: AARE downloads it with one tap ([AA key extraction](https://github.com/prototux/AARE/wiki/AA-key-extraction)).
> Every car is a bit different, so try it **parked** first, and please
> [report your car](https://github.com/prototux/AARE/issues/new/choose), whether it works or not.

**Contents:** [Getting started](#getting-started) · [Using AARE](#using-aare) ·
[Apps](#apps) · [Car audio](#car-audio) · [Compatibility](#compatibility) ·
[For developers](#for-developers) · [Thanks](#thanks)

## Getting started

### What you need

- A phone with **Android 7** or newer; some features need Android 8 or newer, and AARE shows a
  one-time notice of what's limited when it's running on Android 7.

  | Feature | Needs |
  |---|---|
  | Connection notifications in their own channel (so they can be muted separately) | Android 8 |
  | Car audio by screen capture | Android 10 (on Android 8 and 9: the privileged install, or the car's Bluetooth) |
  | Car audio through Shizuku | Android 12 |
  | Car audio through root (su) | Android 12 |
  | WPA3-only car Wi-Fi (wireless) | Android 10 (WPA2 and WPA2/WPA3 work from Android 8) |
  | Signal bars on the car screen | Android 9 |
  | Hanging up or declining from the car | Android 9 |

  Car audio by screen capture asks for Android's consent again after every restart or update.
  Optional: run `adb shell appops set net.prototux.aare PROJECT_MEDIA allow` once from a computer,
  and Android gives it without asking; AARE then takes it back by itself. The Car audio page shows
  the same tip until it's set.

  On Android 17, wireless head units and the head unit server's network mode also need the
  *Local network* permission (asked during setup): without it, Android silently drops the
  connection to the head unit.

- A car with Android Auto (USB or wireless), or a computer to run the
  [desktop head unit](https://github.com/prototux/AARE/wiki/Developers#testing-without-a-car-the-desktop-head-unit).

### Install

Download `aare-<version>.apk` from the [releases](https://github.com/prototux/AARE/releases) and
open it on the phone (or `adb install -r aare-<version>.apk`), or get it with
[Obtainium](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/prototux/AARE)
to stay up to date. AARE also tells you on its home screen when a new release is out. Each release
also has the Magisk module (rooted phones, see [Car audio](https://github.com/prototux/AARE/wiki/Car-audio); deprecated, removed in the
next release) and the desktop head unit.

Releases are signed with AARE's release key, SHA-256
`63:EF:0D:E1:DB:2C:09:BB:7F:B2:5C:E7:EA:4A:DC:35:38:AF:42:3B:88:52:78:B5:9D:F2:88:9C:7F:18:28:6F`.
Builds you make yourself are signed with your own debug key, so switching between the two needs
an uninstall first.

### Set up and connect

1. Open AARE and go through *Finish setting up*: permissions, notification access (for
   messages, directions from Google Maps and Waze, and what's playing) and
   [car audio](https://github.com/prototux/AARE/wiki/Car-audio).
2. Have a look at the settings pages (car screen, apps, voice assistant, messages, car audio,
   connection). They mirror Android Auto's.
3. Plug the phone into the car's Android Auto USB port. For wireless, pair it with the car over
   Bluetooth first. If Google's Android Auto is installed too, Android asks which app to use:
   choose AARE and *Always*.
4. The first time, AARE asks you to **Trust** the car's certificate (a notification, or AARE's
   home screen). Tap it and connect again.
5. To try it without a car, tap **Preview car screen**: it shows the car screen on the phone, with
   the same apps.

### AA key extraction

The steps are on the wiki: [AA key extraction](https://github.com/prototux/AARE/wiki/AA-key-extraction).

## Using AARE

The car screen, the styles and the voice assistant are on the wiki: [Using AARE](https://github.com/prototux/AARE/wiki/Using-AARE).

### The car screen

On the wiki: [Using AARE](https://github.com/prototux/AARE/wiki/Using-AARE#the-car-screen).

### Styles

On the wiki: [Using AARE](https://github.com/prototux/AARE/wiki/Using-AARE#styles).

### Voice assistant

On the wiki: [Using AARE](https://github.com/prototux/AARE/wiki/Using-AARE#voice-assistant).

## Apps

Which apps appear, the phone screen, the browser and car data are on the wiki: [Apps](https://github.com/prototux/AARE/wiki/Apps).

### Which apps appear

On the wiki: [Apps](https://github.com/prototux/AARE/wiki/Apps#which-apps-appear).

### Phone screen, browser, phone apps and car data

On the wiki: [Apps](https://github.com/prototux/AARE/wiki/Apps#phone-screen-browser-phone-apps-and-car-data).

### Running the apps Google locks to Android Auto (rooted phones)

On the wiki: [Apps](https://github.com/prototux/AARE/wiki/Apps#running-the-apps-google-locks-to-android-auto-rooted-phones).

## Car audio

How the phone's sound gets to the car is on the wiki: [Car audio](https://github.com/prototux/AARE/wiki/Car-audio).

## Compatibility

Cars and troubleshooting are on the wiki: [Tested head units](https://github.com/prototux/AARE/wiki/Tested-head-units) and [Troubleshooting](https://github.com/prototux/AARE/wiki/Troubleshooting).

### Tested on real head units

The list of cars people tried AARE in is on the wiki: [Tested head units](https://github.com/prototux/AARE/wiki/Tested-head-units).

### When something's off

On the wiki: [Troubleshooting](https://github.com/prototux/AARE/wiki/Troubleshooting#when-somethings-off).

### VPN

On the wiki: [Troubleshooting](https://github.com/prototux/AARE/wiki/Troubleshooting#vpn).

### Coexisting with Google's Android Auto

On the wiki: [Troubleshooting](https://github.com/prototux/AARE/wiki/Troubleshooting#coexisting-with-googles-android-auto).

## For developers

Status, the desktop head unit, car tools, building and the code layout are on the wiki: [Developers](https://github.com/prototux/AARE/wiki/Developers).

### Status

On the wiki: [Developers](https://github.com/prototux/AARE/wiki/Developers#status).

### Testing without a car: the desktop head unit

On the wiki: [Developers](https://github.com/prototux/AARE/wiki/Developers#testing-without-a-car-the-desktop-head-unit).

### Car tools for assistants

On the wiki: [Developers](https://github.com/prototux/AARE/wiki/Developers#car-tools-for-assistants).

### Car apps that only trust Google

On the wiki: [Developers](https://github.com/prototux/AARE/wiki/Developers#car-apps-that-only-trust-google).

### Building

On the wiki: [Developers](https://github.com/prototux/AARE/wiki/Developers#building).

### Layout

On the wiki: [Developers](https://github.com/prototux/AARE/wiki/Developers#layout).

### Contributing

Bug reports and pull requests are welcome; development is also discussed on the
[Discord server](https://discord.gg/FHVPUWHU6E). Reports from real cars are the most useful: say which
head unit (make, model, year, or the open-source software it runs), USB or wireless, and attach
AARE's connection log (*Advanced > Verbose protocol log*), or `adb logcat` output around the
connection (`adb logcat | grep -i aare`).

Without adb, turn on *Developer mode* in *Advanced*: AARE then copies what it logs to text
files in `Android/data/net.prototux.aare/files/debug` (Android 11 and later; on Android 8-10 in its
private storage), which *Save developer log* exports. *Hide personal data* (on by default) masks the
addresses, network and device names it recognises, but read the file before attaching it. Turning
developer mode off deletes the files.

Before sending a pull request, run `./build.sh :aap:test` and build the app.

Every car-screen control must be reachable, highlighted and usable by a knob or D-pad, not just by
touch (`Modifier.carClickable` in `ui/car/CarFocus.kt`); a gesture (drag, swipe) needs a key path
too, or stays touch-only with a reason in `CarScreenReachabilityCheckTest`'s allowlist.

## Thanks

### Most valuable contributors

[@dustfeather](https://github.com/dustfeather) did a security review of AARE and fixed what it found. They also made the first test of AARE in a real car.

- the protocol: the handshake order enforced, fragment reassembly capped;
- trust: new or changed head unit certificates need your approval, and the developer head unit server is reachable through adb only unless you open it to the network;
- car apps: the microphone, location and calls need the app's own permission or your action, and artwork and notification images only load from the app that supplied them;
- wireless: open Wi-Fi refused, and the local network permission Android 17 needs;
- the phone screen off by default and paused while the phone is locked;
- GitHub Actions pinned to commits, and Dependabot.

[@HyperCriSiS](https://github.com/HyperCriSiS) ported their fork into AARE and kept fixing it:

- 1.5.0: the fork's fixes: the certificate kept and the Trust button that stays after a dropped link, car apps' permission prompts, navigation apps out of the messaging list, the map card clear of its buttons, and white app icons that stay visible on light themes;
- 1.6.0: the fork's features: settings backup, the car rail's own apps and compact size, the calendar agenda, split screen, video from media apps, the assistant on the car screen and its car links;
- their own fixes: Shizuku audio priority, car keys in the connection log, Recents after a phone app, a fresh USB link replacing a stale retry, and the screen-capture consent kept.

[@JVKeller](https://github.com/JVKeller) brought many features and fixes, by area:

- dashboard: saved layouts per head unit with an editor on the car and on the phone, a gap, border, corner and colour per layout and per card, trip, clock, phone, speed, car health, music queue and visualizer cards, and a tabbed phone editor;
- knob and D-pad: focus areas, a cursor on touch-only screens, panning the map, the music app and its progress bar, the focus glow, the Mazda command-knob focus, and the knob/D-pad check (#320);
- car audio: a stalled Wi-Fi link delays the music instead of cutting it, music back after voice typing and after a recording, asking again when the car refuses the music, and the screen-capture consent that lasts;
- video and cars: the black screen after connecting, videos on the car screen without root, Jellyfin Live TV, a spectrum visualizer;
- calls, messages and voice: the call moves to hands-free at once, the wheel button answers, Mark as read, navigation voice without root;
- tip: the screen-capture appops grant.

### Code and docs

- [@s-ratashnyuk](https://github.com/s-ratashnyuk): zero-panel touch mapping, the map pinch gesture, standalone apps during screen sleep, hiding the car screen bar
- [@jameswynn](https://github.com/jameswynn): a copyable connection log, and the Ford Mustang Mach-E fixes: zero-omitting head units, two media and guidance channels, touch in visible pixels, the wireless Bluetooth wait
- [@pafolol](https://github.com/pafolol): the Samsung USB permission fix
- [@jooray](https://github.com/jooray): README docs for key extraction
- [@KrishnaX12](https://github.com/KrishnaX12): README and key-extraction docs
- [@freezed23](https://github.com/freezed23): the Samsung separate-app-sound write-up
- [@MattMaaaan](https://github.com/MattMaaaan): diagnosing and patching navigation location while the phone is locked, the reverse-camera video restart, car audio through Shizuku, the Ford SYNC 2.5 audio crackle and the home screen's map card
- [@l0rdg3x](https://github.com/l0rdg3x): head units on Google's receiver library, audio focus, pausing and resuming the music with the car, the home screen's music card, "Map always big", the desktop head unit's test options, the developer log and its privacy filter, and vehicles.json errors that say where without quoting it
- [@akanshu-sapra](https://github.com/akanshu-sapra): the black screen on Android 8
- [@filipeniquini](https://github.com/filipeniquini): navigation messages for protocol 1.5 head units, calls through the car on the VW Play, and the OBD2 adapter support with the Cockpit car app
- [@jhahvhi](https://github.com/jhahvhi): the bar that vanished behind a full-screen map, the margin under the map card, the calendar card's week ahead, clock styles and custom cards on the dashboard, wireless fixes for screens that rename their Wi-Fi, the Bluetooth LE knob for touch-only screens (#460)
- [@PCCV](https://github.com/PCCV): one frame per USB transfer, for head units that reset the link otherwise
- [@Charlie284](https://github.com/Charlie284): the Xposed module that actually loads
- [@nightlys](https://github.com/nightlys): touchscreen calibration, per head unit (#172)
- [@Pirrotto](https://github.com/Pirrotto): reply by voice from the car screen (#353)
- [@FedericoGritti](https://github.com/FedericoGritti): H.264 parameter sets sent as codec config, a fix for black screens (#553)
- [@poodle64](https://github.com/poodle64): phone apps on the car screen on Android 17 (#464)
- [@jdarowski](https://github.com/jdarowski): Mazda Connect: the video starts only once the car hands over its screen (#457)
- [@Mister-Link](https://github.com/Mister-Link): a software H.264 encoder option (#439)

### Head-unit reports

Thank you for trying AARE in your car. The cars are listed on the wiki: [Tested head units](https://github.com/prototux/AARE/wiki/Tested-head-units).

[@5A52](https://github.com/5A52), [@6600024d](https://github.com/6600024d), [@a-tse](https://github.com/a-tse), [@AlexDalas](https://github.com/AlexDalas), [@alkralor](https://github.com/alkralor), [@balkie31](https://github.com/balkie31), [@breversa](https://github.com/breversa), [@c1fr1](https://github.com/c1fr1), [@cadecomposer](https://github.com/cadecomposer), [@Captainyamez](https://github.com/Captainyamez), [@carelinus](https://github.com/carelinus), [@cfercl](https://github.com/cfercl), [@cinaeco](https://github.com/cinaeco), [@dani203](https://github.com/dani203), [@djshag01](https://github.com/djshag01), [@F4FXL](https://github.com/F4FXL), [@fazlee712](https://github.com/fazlee712), [@filipeniquini](https://github.com/filipeniquini), [@gguzzina](https://github.com/gguzzina), [@Gh61](https://github.com/Gh61), [@gitzone83](https://github.com/gitzone83), [@gogoSpace](https://github.com/gogoSpace), [@Guarmanda](https://github.com/Guarmanda), [@jackburton79](https://github.com/jackburton79), [@JackWeebguy](https://github.com/JackWeebguy), [@Jojo09092007](https://github.com/Jojo09092007), [@kusznier](https://github.com/kusznier), [@l0rdg3x](https://github.com/l0rdg3x), [@Lenrock67](https://github.com/Lenrock67), [@linuxdoggo](https://github.com/linuxdoggo), [@manugerahgunawan](https://github.com/manugerahgunawan), [@masterjuggler](https://github.com/masterjuggler), [@matthias-hoste](https://github.com/matthias-hoste), [@MattMaaaan](https://github.com/MattMaaaan), [@Mcheimech](https://github.com/Mcheimech), [@merdely](https://github.com/merdely), [@mirchisait](https://github.com/mirchisait), [@Murilesco](https://github.com/Murilesco), [@NitpickyPrick](https://github.com/NitpickyPrick), [@NorwegianGoat](https://github.com/NorwegianGoat), [@notsobadd](https://github.com/notsobadd), [@opalek84](https://github.com/opalek84), [@paulhiggs](https://github.com/paulhiggs), [@PCCV](https://github.com/PCCV), [@pgwipeout](https://github.com/pgwipeout), [@Pouch11](https://github.com/Pouch11), [@PuffinDro](https://github.com/PuffinDro), [@ranjowd](https://github.com/ranjowd), [@Reikaze](https://github.com/Reikaze), [@remyzerems](https://github.com/remyzerems), [@rgvxsthi](https://github.com/rgvxsthi), [@Rikardogonc](https://github.com/Rikardogonc), [@RogerAlbrecht](https://github.com/RogerAlbrecht), [@rogerngks](https://github.com/rogerngks), [@rtdtwo](https://github.com/rtdtwo), [@RuneFFF](https://github.com/RuneFFF), [@rutgerputter](https://github.com/rutgerputter), [@Shane11r](https://github.com/Shane11r), [@sheshuv](https://github.com/sheshuv), [@spasticmonkey55-glitch](https://github.com/spasticmonkey55-glitch), [@spawnedc](https://github.com/spawnedc), [@Stuart2423](https://github.com/Stuart2423), [@taage](https://github.com/taage), [@ThomasHawaii](https://github.com/ThomasHawaii), [@toas-koas](https://github.com/toas-koas), [@tylertneal](https://github.com/tylertneal), [@uberhalit](https://github.com/uberhalit), [@WamuuWasAwaken](https://github.com/WamuuWasAwaken), [@wisemonkey](https://github.com/wisemonkey), [@xaoc7](https://github.com/xaoc7)

### Reports and ideas

- [@sadorowo](https://github.com/sadorowo): a car that stops acknowledging audio (#82)
- [@henkv1](https://github.com/henkv1): connections from the phone itself (#131)
- [@kveld9](https://github.com/kveld9): the translations (#51)
- [@Ronsone](https://github.com/Ronsone): the Audi A3's authentication answer (#43)
- [@pollio2008](https://github.com/pollio2008): more navigation apps on the phone screen (discussion #150)
- [@Delgrey](https://github.com/Delgrey): Open Headunit (discussion #47)
- [@Pirrotto](https://github.com/Pirrotto): navigation with the phone locked (#329)
- [@burtshulman](https://github.com/burtshulman): Android 6 and 7 (discussion #314)
- [@Josvanhout](https://github.com/Josvanhout): TomTom GO and OsmAnd not resizing to full width after leaving the dashboard (#413)
- [@5kat3R](https://github.com/5kat3R): TomTom GO and OsmAnd not resizing to full width after leaving the dashboard (#413)
- [@wisemonkey](https://github.com/wisemonkey): a plaintext service discovery response dropped after TLS (#418)
- [@masterjuggler](https://github.com/masterjuggler): the steering-wheel voice button's long press with no key-up (#423)
- [@kevdpow](https://github.com/kevdpow): found the black screen on a Toyota head unit whose encoder sends no codec config (#572, fix #573)
- [@Lareddz](https://github.com/Lareddz): confirmed the codec config fix on an Audi Q3 with a Snapdragon phone (#573)

### Tips

- [@teccheck](https://github.com/teccheck): the `adb root` audio grant.

## License

GPL-3.0-or-later (see [LICENSE](LICENSE)). The protobuf definitions come from aasdk
(GPL-3.0-or-later, see [aap/src/main/proto/NOTICE.md](aap/src/main/proto/NOTICE.md)).
The Retro theme's clock uses the DSEG7 Classic font by keshikan (SIL Open Font License 1.1, see
[app/src/main/assets/licenses/DSEG-LICENSE.txt](app/src/main/assets/licenses/DSEG-LICENSE.txt)).

Not affiliated with or endorsed by Google or Apple. Android Auto is a trademark of Google LLC;
CarPlay is a trademark of Apple Inc.
