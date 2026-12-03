# CLAUDE.md — guide for Claude Code in this repository

**shiroikuma-kuruma** — 白い熊’s fork of [AARE](https://github.com/prototux/AARE), an open-source
replacement for the phone side of Android Auto (Kotlin + Jetpack Compose; it speaks the Android Auto
protocol itself, hosts AndroidX Car App Library apps and draws its own car screen). Renamed to
`shiroikuma.kuruma` (“白い熊 車”) so that it installs beside upstream.

Before any work, read **`.claude/skills/build-apk/SKILL.md`** (the build and its delivery) and
**`.claude/skills/upstream-new-version/SKILL.md`** (upstream sync and rebase).

## Fork workflow

### Remotes and branches

- `origin` → `git@github.com:ShiroiKuma0/shiroikuma-kuruma.git` (push here).
- `upstream` → `https://github.com/prototux/AARE.git` (fetch only). Its development branch is `main`.
- `master` — mirrors `upstream/main`, **fast-forward only**, no fork work.
- `custom` — all our work; rebased onto `master` at each upstream sync. **All development happens here.**
- `origin/main` is the copy GitHub made when the fork was created. It is not used.

### Our customizations (install identity and build)

| What | Value | Where |
| --- | --- | --- |
| applicationId | `shiroikuma.kuruma` | `app/build.gradle.kts` → `defaultConfig` |
| namespace (the `R` / `BuildConfig` package) | `net.prototux.aare` — upstream’s, unchanged | `app/build.gradle.kts` |
| App label | `白い熊 車` | `app_name` in `app/src/main/res/values*/strings.xml` |
| UI settings page | **`白い熊 車 UI`** — the one page that holds every change and setting the fork adds | (to be built) |
| Version tail | `versionName = "<upstream>+<base date>.<HH-MM>.g<sha8>+NNN"`, `versionCode = <upstream code> * 10000 + N` | `app/build.gradle.kts`, fork blocks |
| Signing | gitignored `keystore.properties` → `~/.android-keystores/shiroikuma-kuruma.jks`, alias `kuruma` | `app/build.gradle.kts` |
| APK name | `shiroikuma-kuruma_<versionName>.apk` (universal — the app has no native code, so no ABI suffix) | `buildFork` task |
| Update check | off (`aare.updateCheck=false`) — upstream’s releases can never install over the fork | `gradle.properties` |

### Versioning and APK naming

- **Upstream tracking: `git`** — `custom` is rebased onto every upstream commit, so the fork
  versionName pins the upstream base:
  `<upstream>+<base date>.<HH-MM>.g<sha>+<BUILD_NUMBER, 3 digits>`.
  See the global **`git-versioning`** skill.
- Upstream’s own `versionCode = …` / `versionName = "…"` literals in `defaultConfig` stay
  **byte-identical**; the fork lines directly below them multiply and extend what upstream set.
  **Never hand-edit upstream’s two literals.** Upstream’s code is `major * 10000 + minor * 100 + patch`
  (`10600` for 1.6.0), so ours is e.g. `106000001`.
- The pin is `git merge-base HEAD master`, first 8 characters, with that commit’s committer time in
  UTC. It moves only on a sync.
- `BUILD_NUMBER` (in `gradle.properties`) is our per-build `N`. **Every build bumps it**; `buildFork`
  does so after each successful build. It runs **monotonically** and is reset to `1` **only when
  upstream’s own versionCode moves** — never merely because a sync moved the pin. `buildFork` records
  `LAST_BUILT_VERSION_CODE` and refuses to build a code that does not exceed it.
- `buildFork` also refuses to overwrite an APK already in `~/tmp` — a build number is never reused.

### Build

```bash
./build.sh :app:buildFork --console=plain < /dev/null     # signed release → ~/tmp, bumps BUILD_NUMBER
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
| `headunit` | the desktop head unit — a car screen on the PC for testing | upstream’s, untouched; our bench |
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

## House rules that bind this repository

- **Japanese**: every string the fork adds or rewords gets its Japanese translation in the same
  change, and upstream has **no** `values-ja` at all — the fork translates the whole app.
- **Black-yellow**: the global **`black-yellow-theme`** skill governs every button, switch, menu,
  dialog and settings page.
- Never write “folder” where a directory is meant — code, comments and strings included.
- No file written on the phone ends in “`.log`”.
- **Never commit or push unprompted**; wait for 白い熊’s explicit “Push”. No Claude attribution in
  commits. `custom` is rebased, so pushing it after a sync needs `--force-with-lease`.

## Changelog

Upstream keeps **no `CHANGELOG.md`**; its release notes live on its GitHub releases page. Ours is
`CHANGELOG.md` at the repository root: for each release, upstream’s notes for every upstream version
the build newly contains are merged with our own changes, and the merged text is what
`/publish-version` publishes. See `.claude/skills/publish-version/SKILL.md`.

## Our changes

The list of what the fork adds on top of upstream — each entry is checked after every sync
(`/upstream-new-version`, step 6). Add to it with every feature.

1. Install identity: application id, label, signing, version tail, APK name (table above).
2. Upstream’s update check is off.
