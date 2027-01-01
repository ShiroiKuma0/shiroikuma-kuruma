# CLAUDE.md — guide for Claude Code in this repository

**shiroikuma-kuruma** — 白い熊’s fork of [AARE](https://github.com/prototux/AARE), an open-source
replacement for the phone side of Android Auto (Kotlin + Jetpack Compose; it speaks the Android Auto
protocol itself, hosts AndroidX Car App Library apps and draws its own car screen). Renamed to
`shiroikuma.kuruma` (“白い熊 車”) so that it installs beside upstream.

Sync, commit and release are the global skills “up”, “c” and “p”, with the sheet
`~/.claude/skills/up/repos/shiroikuma-kuruma.md`.

## Fork workflow

### Remotes and branches

- `origin` → `git@github.com:ShiroiKuma0/shiroikuma-kuruma.git` (push here).
- `upstream` → `https://github.com/prototux/AARE.git` (fetch only; push address `DISABLED`). Its development branch is `main`.
- `master` — mirrors `upstream/main`, **fast-forward only**, no fork work.
- `custom` — all our work; rebased onto `master` at each upstream sync. **All development happens here.**

### Our customizations (install identity and build)

| What | Value | Where |
| --- | --- | --- |
| applicationId | `shiroikuma.kuruma` | `app/build.gradle.kts` → `defaultConfig` |
| namespace (the `R` / `BuildConfig` package) | `net.prototux.aare` — upstream’s, unchanged | `app/build.gradle.kts` |
| App label | `白い熊 車` | `app_name` in `app/src/main/res/values*/strings.xml` |
| UI settings page | **`白い熊 車 UI`** — the one page that holds every change and setting the fork adds; on the phone only (白い熊, 2026-12-04), opened by the cog of the home screen (tap or long press) and by the pill under it | `app/src/main/java/shiroikuma/kuruma/SkUiScreen.kt` |
| Version tail | `versionName = "<upstream>+<base date>.<HH-MM>.g<sha8>+NNN"`, `versionCode = FORK_VERSION_CODE` | `app/build.gradle.kts`, fork blocks |
| Signing | gitignored `keystore.properties` → `~/.android-keystores/shiroikuma-kuruma.jks`, alias `kuruma` | `app/build.gradle.kts` |
| APK name | `shiroikuma-kuruma_<versionName>.apk` (universal — the app has no native code, so no ABI suffix) | `buildFork` task |
| Update check | off (`aare.updateCheck=false`) — upstream’s releases can never install over the fork | `gradle.properties` |

### Versioning and APK naming

- **Upstream tracking: `tip`** — `custom` is rebased onto every upstream commit, so the fork
  versionName pins the upstream base:
  `<upstream>+<base date>.<HH-MM>.g<sha>+<BUILD_NUMBER, 3 digits>`.
  See the global **`git-versioning`** skill.
- Upstream’s own `versionCode = …` / `versionName = "…"` literals in `defaultConfig` stay
  **byte-identical**; the fork lines directly below them replace the code and extend the name.
  **Never hand-edit upstream’s two literals.**
- The pin is `git merge-base HEAD master`, first 8 characters, with that commit’s committer time in
  UTC. It moves only on a sync.
- `BUILD_NUMBER` (in `gradle.properties`) is the `+NNN` of the next build; it starts again at `0` on
  every new pin. `FORK_VERSION_CODE` (same file) is the next build’s versionCode, a plain number, one
  higher with every build and never reset. `buildFork` raises both after each successful build.
- `buildFork` also refuses to overwrite an APK already in `~/tmp` — a build number is never reused.

### Build

```bash
./build.sh :app:buildFork --console=plain < /dev/null     # signed release → ~/tmp, raises BUILD_NUMBER and FORK_VERSION_CODE
./build.sh :app:assembleRelease --console=plain           # release APK only (no copy, no bump)
./build.sh :app:testDebugUnitTest --console=plain         # the app’s JVM tests
```

`build.sh` is upstream’s wrapper: it finds a JDK 17–21 by itself (the host’s default `java` is 11).
The Android SDK is at `~/android-sdk`; the gitignored `local.properties` holds `sdk.dir`.

### Signing — no password in a tracked file, ever

`keystore.properties` (gitignored) names the keystore, the alias and **files** that hold the
password (`storePasswordFile` / `keyPasswordFile` → `~/.android-keystores/shiroikuma-kuruma.pw`,
mode 600). The build reads the password from there. **Never write the password into `CLAUDE.md`, a
skill, a script, a commit message or a command line** — a signing command takes it as
`--ks-pass file:…` / `-storepass:file …`. The keystore and its password are recorded in
`~/〇/[666] 私資料/[666][27] 暗号/android-keystores.org`, with a copy of the `.jks` beside it.

## Modules

| Module | What | Fork state |
| --- | --- | --- |
| `app` | the phone app | **ours** — renamed, signed, built by `buildFork` |
| `aap` | the Android Auto protocol library (JVM) | upstream’s, untouched |
| `headunit` | the desktop head unit — a car screen on the PC for testing | upstream’s, with one addition of ours (lines marked “白い熊:” in `Main.kt` and `HeadUnit.kt`): `--height-margin N` for a wide screen, the window showing only that band and following a drag of its edge; our bench |
| `xposed` | the optional Xposed module for Google-locked apps (`net.prototux.aare.xposed`) | upstream’s, untouched, not built or shipped |

### The bench — a car screen on the PC

```bash
adb forward tcp:5277 localabstract:aare_hu
./build.sh :headunit:installDist --console=plain -q
JAVA_HOME=<a JDK 17+> headunit/build/install/aare-headunit/bin/aare-headunit --route <file> --script "park@3"
```

- The app’s “Head unit server” switch must be on (a release build cannot have it switched on from
  adb), and the head unit’s certificate must be trusted once in the app (“New head unit” → “Trust”).
- `--headless DIR` saves pictures instead of opening a window; `--script "tap:X,Y@S key:3@S"` sends
  input; `--route FILE` takes “lat,lon” lines (two points a few metres apart stand still).
- Only one head unit can be connected at a time. Disconnect wireless adb when the session ends.
- With `--height-margin` the touch panel is the visible band, as in a car: `tap:X,Y` counts Y from the band’s top (0–625 at the Cadillac’s proportions), while the `--headless` pictures are the whole 1080-row frame.
- The global skill “headunit” starts it at the Cadillac’s proportions (`--res 1920x1080 --height-margin 454 --dpi 163`, measured in the car on 2026-12-25), over `skhw:15555` with a keeper for the forward, and with `_JAVA_AWT_WM_NONREPARENTING=1`, without which the window does not follow a resize.

## House rules that bind this repository

- **Japanese**: every string the fork adds or rewords gets its Japanese translation in the same
  change, and upstream has **no** `values-ja` at all — the fork translates the whole app.
- **Black-yellow**: the global **`black-yellow-theme`** skill governs every button, switch, menu,
  dialog and settings page.
- Never write “folder” where a directory is meant — code, comments and strings included.
- No file written on the phone ends in “`.log`”.
- No Claude attribution in commits.

## Changelog

Upstream keeps no changelog file; its release notes live on its GitHub releases page. Ours is
`CHANGELOG-shiroikuma.md` at the repository root.

## Our changes

The list of what the fork adds on top of upstream — each entry is checked after every sync
(“up”). Add to it with every feature.

1. Install identity: application id, label, signing, version tail, APK name (table above).
2. Upstream’s update check is off.
3. The black-yellow theme, the **mixed way** in its Compose form (白い熊, 2026-12-04): upstream’s
   screens keep reading `MaterialTheme.colorScheme`, fed from the role table. Everything of the
   fork is in `app/src/main/java/shiroikuma/kuruma/` — `SkUi.kt` (roles `SkRole`, measures
   `SkSize`, fonts `SkFont`, the store in the preferences file `shiroikuma_ui`), `SkTheme.kt`
   (the phone scheme and the car theme `shiroikuma`, the default), `SkWidgets.kt`, `m3/SkM3.kt`
   (drop-ins under Material’s names), `SkUiScreen.kt`, `SkRows.kt`, `SkPickers.kt`,
   `SkPreviews.kt`, `SkFonts.kt`, `SkLanguage.kt`, `SkHooks.kt`.
4. Upstream’s files import the drop-ins: **run `tools/shiroikuma/apply_imports.py` after every
   sync** (`--check` must print “0 files”). The other hooks in upstream’s files are single lines
   marked “白い熊:” or calling `shiroikuma.kuruma.…` — `grep -rn 'shiroikuma.kuruma\|白い熊:' app/src/main/java/net`.
5. Upstream’s car themes stay selectable; the wallpaper default stays “none” (白い熊, 2026-12-04).
6. The fork’s strings live in `tools/shiroikuma/strings.py`, English and Japanese on one line;
   it writes `values/shiroikuma.xml` and `values-ja/shiroikuma.xml`. Never edit those two by hand.
7. App language: `res/xml/locales_config.xml` (26 languages, all at 89 % or more of upstream’s
   strings), flags in `res/drawable-nodpi/sk_flag_*.png`.
8. The settings export carries the UI page as the object `shiroikuma_ui`.
9. Export / Import (`SkBackup.kt`, `SkBackupPanel.kt`, the section “Export / Import” of the UI
   page): one ZIP `shiroikuma-kuruma_<yyyy-MM-dd_HH-mm-ss>.zip` in a backup directory chosen with
   the system’s directory picker (no storage permission), written as `.part` and renamed. Parts:
   `ui.json`, `settings.json` (upstream’s `SettingsBackup`, which decides key by key what may
   travel), `fonts/`. Every preference the fork adds to `Settings.kt` needs its decision in
   `SettingsBackup`; the fork’s own page travels as `ui.json`.
10. The backup automation contract v2 of the sister apps
   (`~/git/shiroikuma-jiyusagyoban/sister-app-contract-backup-automation-hand-off.md`), in
   `shiroikuma/kuruma/automation/`: `StateExportReceiver` (`shiroikuma.kuruma.action.EXPORT_STATE`,
   `LIST_CATEGORIES`, `CANCEL_EXPORT`) with `StateExportService`, the data door
   `AutomationProvider` (`shiroikuma.kuruma.automation`) with `AutomationDataService`, the gate
   `AutomationAuth` (switch on, token off, own preferences file `shiroikuma_automation`, never in a
   backup), the pinned callers `AutomationCallers`. Manifest: `MANAGE_EXTERNAL_STORAGE` (白い熊,
   2026-12-04: the batch’s directory is written with all files access), the two foreground
   service types, `<queries>` for both callers, three `shiroikuma.automation.*` meta-data. The
   rows are in the section “Export / Import” of the UI page.
11. The car audio page knows the Shizuku fork (`SkShizuku.kt`: `shiroikuma.shizuku` beside
   upstream’s package) and offers a method’s setup button on its row in “Tried in this order”.
12. The microphone button of the car’s bar is a setting of the UI page (`SkUi.micButton`, off by
   default, 白い熊 2026-12-04), asked at its three places: `CarShell.kt`, `ClassicShell.kt`,
   `DockShell.kt`. The steering wheel’s voice button does not pass through it.
13. The bar’s clock in the fork’s car theme is `SkCarClock` (`SkHooks.kt`): role `CAR_CLOCK`,
   measures `CAR_CLOCK_SIZE` and `CAR_CLOCK_WEIGHT`, font `SkFont.CAR_CLOCK`.
14. The car’s bar in the fork’s theme (`SkBar` in `SkTheme.kt`, wrapped around `RailContent` in
   `CarShell.kt`): the width is fixed at `CAR_BAR_WIDTH` (down to 0) and the bar cuts what does
   not fit (白い熊, 2026-12-04). Measures `CAR_BAR_PADDING`, `CAR_BAR_BUTTON`, `CAR_BAR_ICON`,
   `CAR_BAR_FRAME` (0 by default), role `CAR_BAR_FRAME`. Every item carries `Modifier.skBarItem(kind)`
   and stands at its kind’s own position: `CAR_BAR_CLOCK_ALIGN`, `CAR_BAR_STATUS_ALIGN`,
   `CAR_BAR_ALIGN` (apps), 0 % = the screen’s edge. Hooks: `CarShell.kt`, `RailWidgets.kt`,
   `NotificationsScreen.kt`; `skBarSymbol` moves a symbol outward by its rim.
   The gap around and between the car’s cards is `CAR_GUTTER` (upstream’s `gutter`); the width of
   the home screen’s side cards is `CAR_SIDE_WIDTH`, per cent of the big card — in upstream’s
   automatic layout only (`skSideScale`, passed from `CarShell.kt` as `sideScale` into
   `defaultDashLayout` of `DashLayout.kt`); a saved layout has its own sizes.
   In the fork’s theme the bar drops nothing by the screen’s size (`skBarKeepsAll`, replacing
   upstream’s `sideRailFit` and `tightBar`), and one measure, `CAR_BAR_GAP` (`skBarGap`), is the gap
   between all of its items — it replaces upstream’s “space between the apps” setting there
   (白い熊, 2026-12-04, after the first drive with the Cadillac: 476–560 dp high).
15. On the UI page the preview of the open section is pinned above the rows, so that it is seen during every
   drag of a slider (白い熊, 2026-12-04). The line under it carries a handle (`SkSplitter.kt`, 白い熊, 2026-12-23): each
   section’s height in `SkUi.previewHeights` (`preview_heights`, per cent of the screen, not exported;
   `SkSplitterTest`), before a drag half the screen, 72 % for the dashboard (`skPreviewDefault`).
16. Not shown (白い熊, 2026-12-04), each behind a constant in `SkHooks.kt`: upstream’s “Thanks” list
   on the About page (`SK_UPSTREAM_THANKS`) and upstream’s single-file settings export under
   Advanced (`SK_UPSTREAM_BACKUP_CARD`).
17. The filter look on the Apps page (black-yellow skill, “Filters”; 白い熊, 2026-12-17: “Go. The apps
   to also be searchable by app ID.”). `SkFilterHead.kt` (the shared parts, ported from 自由作業盤’s
   `FilterHead.kt`; layout `SkFilterLayout` in `SkUi.filterLayout`, flags `flt_open_*` / `flt_wide_*`,
   both in the export), `SkAppsFilter.kt` (the model: search by name or app ID, states in the car /
   hidden, kinds, 族 = `shiroikuma.*` and 白い熊 車’s own entries, sort by name within a kind).
   Hooks in `MainActivity.kt`: the head under the page title for `Page.APPS`, the fold-under as the
   list’s first item, and in `AppsCard` the rows ask `skF.shows` / `skF.showsGroup` / `skF.sorted`.
   UI page section “Filters” (`SkGroup.FILTERS`), Maintenance → “Reset filter order”.
18. The car link through 考直 (白い熊, 2026-12-19: “Let’s build 2.2. on both sides.”): 白い熊 車 stays
   inside 考直’s VPN, and 考直 (`shiroikuma.kojiki`, its side: `KojikiCarLink`) joins the car’s Wi-Fi
   and carries the Android Auto TCP connection. `SkCarLink.kt` holds the whole contract (provider
   `shiroikuma.kojiki.carlink` with `status` / `join` / `release`, the relay on `127.0.0.1` with one
   line `<session> <ip> <port>`, the pinned certificate of 考直). Hooks: `HeadUnitNetwork.kt` (`skLink`,
   the call at the start of `join`, the release), `WirelessConnector.kt` (the connection goes through
   `skLink` when set), `<queries>` in the manifest. The switch is `SkUi.carLink` (on by default),
   section “Car” of the UI page. Never log the car’s Wi-Fi password. A change of the contract is
   agreed with the Kōjiki chat first.
19. The bar’s status in the fork’s theme (`SkBarStatus.kt`; 白い熊, 2026-12-21): `SkBarBattery` (the number and a
   bolt, no gauge), `SkBarNetwork` with `SkNet` (Wi-Fi, bars, or bars with a stroke across with no working internet below a
   VPN; beside Wi-Fi, dim bars with a small × when the mobile network is off — airplane mode is asked by itself), one measure `CAR_BAR_STATUS` for battery, network and bell (`skStatusSize`,
   `skStatusBox`). Hooks: the first line of `BatteryWidget` (`RailWidgets.kt`), of `NetworkStatusIcons` and
   `PhoneStatusIcons`, the field `net` of `PhoneStatusInfo` (`PhoneStatus.kt`), the bell in `NotificationsScreen.kt`.
20. An app’s box in the bar is its icon (`skBarAppBox`, `skBarAppChosen` in `RailApp` of `CarShell.kt`), so
   `CAR_BAR_GAP` alone spaces the apps; `CAR_BAR_BUTTON` is the symbols’ box.
   In the upright bar a symbol’s box is only as high as its icon too (`skBarSymbolHeight` in `RailButton`; 白い熊, 2026-12-23), and
   without the microphone nothing stands under the house.
21. A navigation app is for driving (`SK_NAVIGATION_SHOWN_BY_DEFAULT` in `SkHooks.kt`): `effectiveDrivingRule`
   (`DrivingRules.kt`) gives a navigation app “Navigation” by default, and `parkedOnlyLifted` (`TemplateHost.kt`,
   `CarAppScreen.kt`, asked in `CommonUi.kt`) lets a hosted navigation app’s parked-only buttons work while
   driving. Two expectations in `DrivingRulesTest` and `StandaloneNavigationTest` are ours.
22. The helper policy capture methods need the shell to hold `MODIFY_AUDIO_ROUTING` (`SkShellRouting` in
   `SkBarStatus.kt`): `shellRouting` in `CaptureOrder.Env` and `CaptureStatus.Setup`, the reason
   `SHELL_NO_ROUTING`, filled in `PcmSources.kt`, shown in `AudioScreen.kt`.
23. The connection log is `connection.txt` (`DiagLog.kt`), the old `connection.log` renamed on start.
24. A car key runs a task of 白い熊 自由作業盤 (白い熊, 2026-12-22; contract
   `~/git/shiroikuma-jiyusagyoban/docs/sister-app-contract-run-task.md`, sections 1 and 2). `SkCarKeys.kt`: the
   map key code → press / hold (`SkUi.carKeyTasks`, JSON, in the export), `SkKeyPress` (which events are a press,
   a hold, or the key’s own; `SkKeyPressTest`), the calls `run_task` (with `source` = `car_key`) and `list_tasks`
   on `shiroikuma.jiyusagyoban.automation`. `SkCarKeysPanel.kt`: the section “Car keys” of the UI page.
   `SkCarKeyPicker.kt`: the picker, almost the whole screen — the tree projects → groups → tasks in the order
   `list_tasks` gives (`skTaskTree`, `SkTaskTreeTest`; `groups` per entry since 自由作業盤 1.4.2+001, without it
   projects → tasks), “Cancel” as the thick pill (白い熊, 2026-12-22). One hook: the line before `resolveCarKeyAction` in `CarSession.onKey`. A change of the contract is
   agreed with the Jiyūsagyōban chat first.
25. A mark in the bar that a sister app switches (白い熊, 2026-12-22; same contract file, `car_mark`). `SkCarMark.kt`:
   the method `car_mark` of `AutomationProvider` (`mark` = `recording`, `state` = `on` | `off`, `limit_s`; answers
   `OK:shown`, `OK:hidden`, `OK:no_car`; pinned caller and master switch, no token — handled before the token gate),
   kept in memory only, out after the limit (`skMarkLimit`, `SkCarMarkTest`), and `SkBarRecording`, the microphone in
   the role `CAR_BAR_RECORDING`. Hooks: `SkBarRecording()` before the bell at its two places in
   `CarShell.kt`, and `SkCarMark.car(true / false)` in `CarSession.start` and `teardown`. The mark’s size is
   `SK_RECORDING_SCALE` (2.6 × `CAR_BAR_STATUS`). A change of the contract is agreed with the
   Jiyūsagyōban chat first.
26. The notification bell of the car’s bar is a setting of the UI page (`SkUi.barBell`, on by default, 白い熊
   2026-12-22; in the export), asked at its three places: twice in `CarShell.kt`, once in `ClassicShell.kt`.
27. The outside temperature, the weather and the battery of the upright bar shrink to its width
   (`Modifier.skBarItemFit` and `skFitWidth` in `SkTheme.kt`, `skBarFitScale`, `SkBarFitTest`; 白い熊, 2026-12-22).
   Hooks: the `TEMPERATURE`, `BATTERY` and `WEATHER` lines of `RailWidgets.kt`, which carry `skBarItemFit` in place
   of `skBarItem`. The bar’s picture on the UI page (`CarPicture` in `SkPreviews.kt`) must follow every switch and
   fit of the real bar — it is drawn by its own code.
28. 24-hour time on the car screen, place by place (白い熊, 2026-12-22): `SkClockPlace` (`BAR`, `CARD`, `ARRIVAL`,
   `FACES`), `sk24Hour`, `skArrivalTime` in `SkHooks.kt`; the bits in `SkUi.clock24` (`clock_24`, in the export;
   `SkClockPlaceTest`); the group “24-hour time” at the end of the switches of “Car screen”. Hooks, each in place of
   upstream’s `DateFormat.is24HourFormat(context)`: `Clock` in `CarShell.kt`, three lines in `DashCards.kt` (the
   arrival time twice, the clock card), `clockData` in `FaceView.kt`. A new place upstream adds that asks
   `is24HourFormat` needs its own decision — `grep -rn is24HourFormat app/src/main/java/net` must print nothing.
29. The kanji clock (白い熊, 2026-12-22), the clock card as the Japanese clock widgets of 白い熊 自由作業盤 write the time.
   `SkKanjiClock.kt`: `SkKanji` (the words — the rules of 自由作業盤’s tasks `dt.calc.time`, `dt.calc.date`, `dt.numkanji`;
   `SkKanjiClockTest`), `skKanjiCard` (a tree of `SkKanjiNode`; the eighteen forms, `SK_KANJI_LOW` … `SK_KANJI_THIN_DATE_C`, the thin ones a `SkKanjiStack(spread)`, numbers stored
   and shown on the tiles — chosen, never changed by the
   card’s shape; 白い熊 tries them in the car and then keeps one or two), `SkKanjiClock` (drawn on a canvas and fitted
   whole to the box, the scale taken from the longest words), `SkKanjiClockTiles` (the forms as pictures). Settings:
   `SkUi.kanjiClock` (`kanji_clock`, on by default — it overrides upstream’s clock style), `SkUi.kanjiLayout`
   (`kanji_layout`), the font `SkFont.CAR_KANJI` (an imported file; the month and the day are always the system’s serif),
   the role `CAR_KANJI_CLOCK`; all in the export. The rows are the group “Clock card” of “Car screen”, with a pill to
   upstream’s page “Clock and custom cards” (`onClockCards` of `SkUiScreen`, set in `MainActivity.kt`). Hooks: the
   start of the `Card` line of `ClockCard` (`DashCards.kt`); in `FacesSettings.kt` the tiles before the grid, the first
   line of `pick`, and `&& !…kanjiClock` on the two `selected`. The brush font (Morisawa 勘亭流) is 白い熊’s licensed
   file: never in the repository or the APK.
30. The dashboard of the UI page (白い熊, 2026-12-23), section “Dashboard”. `SkDash.kt`: the arrangement `SkDashboard`
   (columns of any width, cards of any height, per cent, size 0 = takes the rest), kept per layout (31) in `SkDash`
   (`dashboard` is the old key, read once; `dash_screen` and `dash_apps` are this phone’s and stay out of it),
   `SkDashboard.tree` (upstream’s `DashNode` tree; a card with nothing to show and an empty column close; `SkDashTest`),
   the clock over the map `SkMapClock` (`SkClockSpot`: corner, distance, box in per cent of the map; look outline or
   black box; own form; `spotFor` a named navigation app), the moves `movedColumn`, `movedCard`, `cardToNewColumn` and
   the border `skDashResized`. `SkDashPanel.kt`: the rows, `SkDashMoved`, and the preview `SkDashPreview`, which is the
   editor (folds by its heading on the pinned preview of `SkUiScreen.kt`): `DashGeo` lays the preview out and says what
   a finger meets (`hit`) and where a held thing lands (`cardDrop`, `columnDrop`); one `pointerInput` handles tap, border
   drag, long press and carry; `DashBar` under it holds what is chosen. `cardIcon` gives every card its symbol and
   colour role (picker, preview, bar); `SkClockDialog` picks a clock from live pictures — for the clock card the kanji
   forms and upstream’s styles (`Settings.clockFace`, `STOCK_CLOCKS` names them: a style upstream adds needs its line
   there), for the clock over the map its own form. `SkKanjiClock(outline = true)` draws
   the black line. Hooks: in `Dashboard` of `CarShell.kt` the end of the `val saved` condition (`SkDash.on`),
   `skDashTree(…) ?:` in `val resolved`, and the `SkMapClock` line before `EditorOverlay`; in `CarScreenSettings` of
   `MainActivity.kt` the `if (SkDash.on) SkDashMoved() else {` … `} // 白い熊` around upstream’s “Dashboard layout” and
   “Cards”. While it is on, `CAR_SIDE_WIDTH` has no row. The clock stands on the home screen’s map card only.
31. Named layouts (白い熊, 2026-12-23): `SkLayout` / `SkLayouts` in `SkDash.kt` (`layouts`, one JSON text, in the export): name, screenshot,
   the clock card’s clock (`kanji`, `kanjiForm`, `face`) and the arrangement `dash`; `SkDash.active` is what the car shows,
   `SkDash.edited` what the UI page edits, `SkDash.value` / `store` the edited one’s arrangement. While `SkDash.on`,
   `SkUi.kanjiClock` / `kanjiLayout` answer for the active layout and `Settings.clockFace` follows it. `SkLayouts.kt`: the pictures
   (`filesDir/layouts`, in the backup under `layouts/`), the list, `SkMainLayouts` (phone’s main screen), `SkCarLayouts` (the car app
   `SK_LAYOUTS_APP`, `CarAppKind.LAYOUTS`), `skHomeWithoutBar` (`SkUi.barOnHome`, off by default), `skLayoutCards`. `SkLayoutsTest`.
   Hooks: `CarRuntime.kt` (clock face, `skFollowLayouts`, the like, the app entry, no recent app, the dispatch), `CarModel.kt`
   (`dashboardCardIds`, the kind, `like`), `CarShell.kt` (`skNoBar`, the app list above the house, its long press, `NavCard`’s tap),
   `FacesSettings.kt`, `MainActivity.kt` (the strip, `launcherCandidates`).
32. The music card (白い熊, 2026-12-23): `MediaCard` / `MediaButtons` in `CarShell.kt` size all three buttons to the card; the heart is `SkLike.kt`
   (the session’s own like action, told by id, icon name and label), carried by `MediaHub.like`.
33. The recording mark over the map: `SkMapRecording` in `SkCarMark.kt`, `CAR_MAP_RECORDING` per cent of the map; `SkBarRecording(home)`
   draws nothing on the home screen. `car_mark` has the state `done` (the note’s last beep has sounded): `SkCarMark.onDone` →
   `skNoteDone` in `CarSession.kt`, in place of the 5 s hold.
34. Car keys: the slot `DOUBLE` (`SkKeySlot`, `SkKeyPress.DOUBLE_MS`) and the key test `SkKeyTest.kt` (raw reports, the line in
   `onInput` of `CarSession.kt` before `keys.onKey`; file `Android/data/…/files/diag/car-keys_<stamp>.txt`). `SkKeyTestTest`.
35. Pictures of our screens without a phone: `app/src/mockups/java/shiroikuma/kuruma/` —
   `./build.sh :app:recordPaparazziDebug -Pmockups --no-configuration-cache --tests '*Sk*Mockups*'`, output `app/src/test/snapshots`
   (delete it afterwards). The bench’s key “s” (`savePicture` in `Main.kt`) is ours too.
36. The player page of a hosted app (`MediaPlaybackTemplate`; 白い熊, 2026-12-23): `SkHostedPlayer.kt` — `SkMediaPlayback`, the host
   service `media_playback` that takes the app’s session token, and `SkHostedPlayer`, upstream’s `NowPlayingView` over it. Hooks:
   `getHost` and `skMedia` in `CarAppConnection.kt`, `mediaPlayer` in `TemplateHost.kt` / `CarAppScreen.kt` / `Templates.kt`,
   `skSource` in `DefaultMediaHub.kt`.
37. The car screen in the app’s language: `SkLanguage.over` around the context of the `ComposeView` in `ProjectionDisplay.kt`
   (a display’s context takes the system’s language again).
38. The whole screen of the car (白い熊, 2026-12-25; the Cadillac: panel 2833 × 923, frame 1920 × 1080 at 163 dpi, margins top and bottom 227,
   insets l32 t35 r31 b29, all of 1920 × 626 visible but a few px at the top): `SkCarScreen.kt` — `skWholeScreen` drops the insets, `SkUi.wholeScreen`
   (`whole_screen`, on by default, in the export). Hooks in `CarSession.kt`: the end of `layoutOf`, `SkCarScreen.begin` / `end` / `log`, and
   `listener.onVideo` (the size line of the main screen, taken in `ProjectionService.kt`). `SkCarScreenTest`.
39. Car keys as the Cadillac sends them: `skKeyButton` / `skByButton` (play, pause and play/pause are one button), `repeat` and `holdBack` in
   `SkKeyPress.onKey` (repeated downs start no new press; a direction with a task on the hold waits, `REPLAY` gives a short press back), and
   `skHold` in `KeyInjector.kt` (a long press for a focus key only when its hold has a task). Previous, next, media and navigation
   arrive there as 0–1 ms presses: no hold is possible on them.
40. The voice button over Bluetooth hands-free: `SkVoiceCommandActivity` (`VOICE_COMMAND`, in the manifest) → `SkCarScreen.voice`, the pseudo key
   `SK_VOICE_KEY`; only with a car connected. `Assistants.phoneDefault` leaves our own package out. Does not work in the Cadillac (白い熊, 2027-01-01); the cause is open — the connection log has the line “voice button over Bluetooth” when the press reaches the app.
41. The section “Car keys” in blocks, and which keys can be held (白い熊, 2026-12-25): `SkKeyBlocks.kt` — `SkKeyBlock` (the keys and their order),
   `SK_KEYS_LEFT_OUT` (F1, from the bench: not listed, its task dropped in `skByButton`), `skCanHold` (the Cadillac’s keys as measured, else what the
   key test found, `SkUi.carKeyHolds`, `car_key_holds`, not in the export). `SkKeyBlocksTest`.
42. The house’s file dialog (白い熊, 2026-12-31; black-yellow skill, “File dialog — one for every disk operation”), on the phone only. **Nothing in the app
   opens a picker but `SkFileChoice.kt`**: `rememberFileChoice(kind, what)`, `rememberSaveChoice(what, mime)`, `rememberDirectoryChoice(what, start)`, which show
   `SkFileDialog` with the access to all files and Android’s picker without it (`SkUi.filesRefused`), and hand over a `file://` or `content://` address; a new
   kind of file is a line of `SkFileKind`. `SkFiles.kt` (addresses, lists, storages), `SkFilePictures.kt` (tiles), `SkFileSearch.kt` / `SkFileSearchUi.kt` (search),
   `SkTagStore.kt` (the tag list’s path) — ported from 白い熊 走査; `SkTagNames.kt` from 白い熊 書類管理, where its rules are changed first. What the dialog remembers is in
   the preferences file `shiroikuma_files` (`SkUi.FILES_PREFS`), in no export. `SkUi.exportDir` holds either form of address. UI page section “File dialog”
   (`SkGroup.FILES`). Hooks: `MainActivity.kt` (wallpaper, certificate and key, vehicle rules, both logs, the hidden settings card) and `DashLayoutPhoneEditor.kt`, marked
   “白い熊: the file dialog”; after a sync `grep -rnE 'OpenDocument|CreateDocument|GetContent|PickVisualMedia\(\)' app/src/main/java` must find `SkFileChoice.kt` alone
   (imports aside). `SkFilesTest`, `SkFileSearchTest`, pictures in `SkFileMockups`.
43. The access to all files is asked for at every start by hand while it is not granted (白い熊, 2026-12-31; black-yellow skill, “All files access is
   requested at the start”), on the phone’s screen only: `SkFilesAtStart.kt` — `SkFilesAtStart` (which openings of `MainActivity` are a start;
   `SkFilesAtStartTest`), `SkFilesQuestion` (the dialog; it waits for every other dialog, and is left out in a call and on another display).
   Hooks in `MainActivity.kt`: `created` in `onCreate`, `opened` in `onNewIntent`, `SkFilesQuestion()` after `CertificateQuestion(settings)`, `After()` in
   that question. A new question upstream puts at the start needs its own `After()`.
44. A test for the voice button (白い熊, 2027-01-01): `SkExtraChannels.kt` — with `SkUi.extraChannels` (`extra_channels`, off, in no export; row under the
   key test) the car's other inputs and Google's Hotword extension are opened too, what comes there goes into the connection log (“voice button test: …”), and a
   voice key from there is taken as one. Never `com.gm.vip`. Hook: one line in `onServiceDiscovery` of `CarSession.kt`. `SkExtraChannelsTest`. It goes once the
   button's way is known.
