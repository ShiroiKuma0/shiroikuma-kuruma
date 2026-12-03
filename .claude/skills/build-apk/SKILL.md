---
name: build-apk
description: Build the signed release APK of 白い熊 車 with the buildFork Gradle task into ~/tmp, then hand over to the global /after-build for delivery. Always build first without asking for permission to build. Use whenever 白い熊 asks to build the app, build the APK, make a release build, or build and send to the phone — and after any functional code change in this repository.
---

# Build the release APK

This is **shiroikuma-kuruma** — 白い熊’s fork of [AARE](https://github.com/prototux/AARE), renamed to
`shiroikuma.kuruma` (“白い熊 車”). Kotlin and Compose, no native code, one universal APK.

> **Finishing a functional change IS the trigger.** Build at once and deliver through the global
> **`/after-build`** skill; do not stop at a compile check and do not offer to build. This does not
> commit or push — that waits for 白い熊’s explicit “Push”. Skip the build only for edits that
> change nothing on the phone (documentation, comments, skills).

## Steps

1. **Note the output name.**
   - `grep -nE '^\s+version(Code|Name) = ' app/build.gradle.kts` — upstream’s base (e.g. `10600` / `1.6.0`).
   - `grep -E '^BUILD_NUMBER' gradle.properties` — the `N` of THIS build, before the task bumps it.
   - The pin: `git merge-base HEAD master | cut -c1-8`, with that commit’s committer time in UTC.
   - The APK will be `shiroikuma-kuruma_<upstream>+<date>.<HH-MM>.g<sha8>+<NNN>.apk`; its versionCode
     is `<upstream code> * 10000 + N`. See the global **`git-versioning`** skill.

2. **Check the Japanese key set** before building anything that touched strings: every key in
   `app/src/main/res/values/strings.xml` (untranslatable ones excepted) must exist in
   `values-ja/strings.xml`. A gap means the build is not done.

3. **Build:**
   ```bash
   ./build.sh :app:buildFork --console=plain < /dev/null
   ```
   - `build.sh` finds a JDK 17–21 itself. `buildFork` runs `assembleRelease`, signed from the
     gitignored `keystore.properties`, copies the APK to `~/tmp/`, bumps `BUILD_NUMBER` and records
     `LAST_BUILT_VERSION_CODE`. It prints `>>> <path>` and `>>> versionCode <n>`.
   - It **refuses** to run without `keystore.properties` (an unsigned build is never a release), to
     build a versionCode at or below the last built one, and to overwrite an APK already in `~/tmp`.
   - `keystore.properties` missing? It holds four lines — `storeFile`, `keyAlias`,
     `storePasswordFile`, `keyPasswordFile` — pointing at `~/.android-keystores/shiroikuma-kuruma.jks`
     (alias `kuruma`) and `~/.android-keystores/shiroikuma-kuruma.pw`. **The password itself is never
     written into this skill, `CLAUDE.md`, a script or a command line.**
   - “SDK location not found”? Create the gitignored `local.properties` with
     `sdk.dir=/home/shiroikuma/android-sdk`.

4. **Deliver** through the global **`/after-build`** skill: one target, the signed APK of THIS
   repository only (`shiroikuma-kuruma_*.apk`), pushed to `/sdcard/tmp/`. Every `adb` call runs
   unsandboxed; disconnect wireless adb at the end of the batch. Never delete or overwrite an older
   APK, on the PC or on the phone.

5. **Announce** what landed and where, with the full version.

## Invariants

- Upstream’s `versionCode` / `versionName` literals are never edited; the fork lines below them do
  the arithmetic.
- `BUILD_NUMBER` only ever rises; reset it to `1` only when upstream’s own versionCode moves.
- Never commit or push on your own. `*.apk`, `keystore.properties` and `*.pw` are gitignored.
- The first install over stock AARE is not an update: the application id differs, so the fork
  installs beside it, with empty settings and no trusted head units. The Android Auto certificate
  has to be fetched again in the fork.
