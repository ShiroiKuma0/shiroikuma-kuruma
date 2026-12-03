---
name: publish-version
description: Publish the latest build of 白い熊 車 as a GitHub release of ShiroiKuma0/shiroikuma-kuruma — merge upstream’s release notes with our own changes into CHANGELOG.md, tag the versionName verbatim (no “v”), attach the signed APK, and publish the merged changelog as the release text. Use when 白い熊 says “/publish-version”, “publish a version”, “make a release” or “release the latest build”.
---

# Publish a release

The global **`publish-version`** skill is the procedure — the tag without “v”, every artifact of
the build attached, the fork README, the default branch on `custom`. This file adds what is
particular to this repository. Run it only when 白い熊 asks.

## The merged changelog

Upstream keeps no `CHANGELOG.md`; its notes are on its releases page. **Ours is `CHANGELOG.md` at
the repository root, and every release merges both sides into it:**

1. Find what upstream this build newly contains: the pin of the previous release’s tag against the
   pin of this one (`git merge-base <tag> master` for each).
2. **Upstream’s part.** For every upstream release inside that range take its notes verbatim:
   `gh release view <tag> -R prototux/AARE --json body --jq .body`. For upstream commits that are in
   the build but not yet in any upstream release, summarize the merged pull requests
   (`git log --first-parent --merges <old pin>..<new pin>`), under “Unreleased upstream”.
3. **Our part.** Everything built on top since our previous release: features, fixes, changed
   defaults, each in a sentence a user understands.
4. Write one new section at the top of `CHANGELOG.md`:

   ```markdown
   ## <versionName> — <yyyy-MM-dd>

   ### 白い熊 車
   - …

   ### Upstream AARE <versions or commit range>
   …upstream’s notes…
   ```
5. The release text on GitHub is that section, unchanged.

## Particulars

- Tag = the versionName verbatim, e.g. `1.6.0+2026-11-25.21-11.g04030d19+003`. Check it with
  `git check-ref-format refs/tags/<tag>`.
- Artifact: the one signed `shiroikuma-kuruma_<versionName>.apk` from `~/tmp`. Never an unsigned
  build, never a file that merely happens to be newest there.
- Nothing in a release, a README or the changelog carries a signing password or a path’s contents
  from `~/.android-keystores`.
