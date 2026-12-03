---
name: upstream-new-version
description: Sync this fork onto the latest upstream AARE (prototux/AARE, branch main) — fetch, show 白い熊 a table of what upstream added and WAIT for “proceed”, then fast-forward master, rebase custom with all our patches, verify the customizations and build. Use when 白い熊 says a new upstream version is out, asks to update or sync to upstream, or to rebase custom onto the latest upstream.
---

# Sync shiroikuma-kuruma onto the latest upstream AARE

This fork is **git-tracking**: it follows upstream’s development branch commit by commit, not its
releases. `master` mirrors `upstream/main` (fast-forward only); `custom` carries our patches and is
rebased onto each new upstream tip.

| Branch | Role | Update mode |
| --- | --- | --- |
| `master` | mirrors `upstream/main`; no fork work | fast-forward only |
| `custom` | our patches; the working branch | rebased onto `master` at each sync |

`origin` = `git@github.com:ShiroiKuma0/shiroikuma-kuruma.git` (push). `upstream` =
`https://github.com/prototux/AARE.git` (fetch only).

## Steps

1. **Fetch and measure.**
   ```bash
   git fetch upstream --tags
   git rev-list --count master..upstream/main        # 0 → nothing to sync: say so and stop
   git show upstream/main:app/build.gradle.kts | grep -nE '^\s+version(Code|Name) = '
   ```

2. **THE GATE — tell 白い熊 what is new, then stop and wait.** Before `master` moves and before any
   rebase, present, in one reply:
   - the range (`master` sha → `upstream/main` sha), the number of commits, the dates, and whether
     upstream’s own version moved;
   - **a table, one row per new feature or notable change**: what it is, a plain description of what
     it does for the driver, where it lives (setting or screen), and whether it touches something of
     ours (a file we patch, a behaviour we changed, a string we translated). Group the rows:
     new features, changed behaviour, fixes, internal work. Descriptive, not a list of commit titles;
   - the expected conflict points (files both sides changed:
     `git diff --name-only master...upstream/main` against `git diff --name-only master...custom`).

   Sources: `git log --first-parent --merges master..upstream/main` (the merged pull requests and
   their bodies), `gh pr view <n> -R prototux/AARE` for the ones that matter, `gh release list -R
   prototux/AARE` and `gh release view <tag> -R prototux/AARE` for any release inside the range, and
   the diff itself where a title is unclear. Upstream keeps no `CHANGELOG.md`.

   **Then stop.** Go on only when 白い熊 says to proceed. The numbering rule applies: the table’s
   rows are numbered in the reply’s one hierarchy.

3. **Advance `master`** (the mirror):
   ```bash
   git checkout master && git merge --ff-only upstream/main && git push origin master
   ```

4. **Rebase `custom`:**
   ```bash
   git checkout custom && git rebase master
   ```
   Resolve conflicts so that **all** our customizations survive (table in step 6). Upstream’s new
   `versionCode` / `versionName` literals flow in by themselves — keep **upstream’s** values for
   those two lines; the fork lines below them are ours.

5. **The build counter is not reset** — unless upstream’s own versionCode moved, in which case
   `BUILD_NUMBER` goes back to `1` (the code then rises anyway). The pin needs no edit: it is derived
   from `git merge-base HEAD master`, which the rebase moves. See the global **`git-versioning`** skill.

6. **Verify our customizations after the rebase:**

   | What | Expected | Where |
   | --- | --- | --- |
   | Application id | `shiroikuma.kuruma` | `app/build.gradle.kts` → `defaultConfig.applicationId` |
   | Namespace | `net.prototux.aare` (upstream’s) | `app/build.gradle.kts` |
   | App label | `白い熊 車` in **every** `values*/strings.xml` that defines `app_name` | `app/src/main/res/` |
   | Fork version | the two fork lines under upstream’s literals, and the fork blocks above `android {` | `app/build.gradle.kts` |
   | Signing | the `keystore.properties` block in `signingConfigs` | `app/build.gradle.kts` |
   | Archive name and task | `archivesName = "shiroikuma-kuruma_…"`, the `buildFork` task | `app/build.gradle.kts` |
   | Build tail | `BUILD_NUMBER`, `LAST_BUILT_VERSION_CODE`, `aare.updateCheck=false` | `gradle.properties` |
   | Committed agent files | `CLAUDE.md`, `.claude/skills` tracked; `keystore.properties`, `*.pw` ignored | `.gitignore` |
   | Japanese | every key of `values/strings.xml` exists in `values-ja/strings.xml` — **upstream’s new strings included**: translate them in this sync | `app/src/main/res/values-ja/` |
   | Our features | each entry of the “Our changes” list in `CLAUDE.md` still works as described | see there |

   Then `./build.sh :app:testDebugUnitTest --console=plain`.

7. **Record the sync in `CHANGELOG.md`**: under the coming release, an “Upstream” part that carries
   what the table in step 2 said, with the range of commits.

8. **Build** through the **build-apk** skill and deliver through the global **`/after-build`**.

9. **Stop.** Let 白い熊 test. Commit and push only on an explicit “Push”; `custom` was rebased, so it
   needs `git push --force-with-lease origin custom`.

## Hard rules

- The gate in step 2 is never skipped, not even for a one-commit sync.
- Never commit or push unprompted. No Claude attribution in commits.
- Never rebase onto anything but `upstream/main` as fetched from `prototux/AARE`.
