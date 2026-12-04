# Hand-off — the UI work on 白い熊 車

Written on 2026-12-04 by the chat that set the fork up (it ran outside this repository). 白い熊 chose
to continue in a chat started here. **This file is the brief: read it, then start with step 1.**
Delete it when all five steps are done.

## Where things stand

- The fork is set up and build `1.6.0+2026-11-25.21-11.g04030d19+001` (106000001) is on the phone:
  rebranded, 車 icon, full Japanese translation, the certificate question at first start. Whether
  it connects to the Cadillac is not yet reported by 白い熊.
- `custom` is the default branch on GitHub; the stale `origin/main` is deleted.
- Rules of the repository: “`CLAUDE.md`”. Building: the `build-apk` skill.

## What 白い熊 asked for — verbatim

> And then bring the UI in line with our sister-repos, inspect shiroikuma-denwa, shiroikuma-messeji and such.
>
> For our UI settins page, a long-press on the Settings cog icon on the main screen should immediately open this page.
>
> The page itself should be constructed as in sister repos, with logical sectioning, deep indents of individual items to help orientation. Bring in to this page some apparent options for different attributes of the UI, colors, fonts, etc. Use the black-yellow skill for construction of the UI page fully. And apply the black-yellow skill everywhere in the app.
>
> All color selectors to be with 4 RGBA sliders with preview and above it one-click choice boxes with prior-selected colors prefilled.
>
> Bring in the possibility, like in sister repos, to use external fonts. Make font selections render the fonts in their glyphs - basically implement sister-repo functionality.
>
> Initialize our black-yellow UI as default, most everything - black background, yellow text, yellow border. Everything that's initialized immediately in the UI page - as settable - logically organized, grouped in appropriate categories.
>
> All size selectors like font size, weight, shape roundness etc. will be sliders - for borders etc. these go all the way to 0.
>
> Always everything with preview - so we immediately see how the text, icon, border thickness size, color, etc. change.
>
> Each category a Bold big underlined heading - items in it all significantly indented, to readily see they're in the category. Each sublevel further significantly indented - so orientation is instantaneous.
>
> Remove the massive paddings between the lines - all is tight, no significant padding - only between let's say top-level groups some padding to show they are separate.
>
> Further references here will be made to our sister-repos in ~/git/:
>
> The─no-backup-directory-set message on the UI page should be red, once it's set it should be yellow. In UI settings, when the export directory not set, it should show on the UI page also in red.
>
> It should display a black-yellow OK dialog on successful export. The Export or Import finished info dialog should have a yellow border. After export when we click OK on the info dialog, the underlying Export / Improt dialog should close automatically, and UI settings page should close. After a successful import, acknowledging the dialog (“Later” on the import variant, “Restart now” restarts the app as before) should close the whole chain automatically: the info dialog, the Export/Import panel beneath it, and the UI settings page itself. Failure messages (“Export failed…”, “No categories selected.”) should still leave the panel open.
>
> Then process the backup-automation hand-off in shiroikuma-jiyusagyoban repo.
>
> Then as first steps - remove the Voice Commander mic icon from the main bar, with a setting in UI - default is mic removed. Then add all custom settings for the clock color, size, font for the left-side bar

## The steps, in 白い熊’s order

1. **The 「白い熊 車 UI」 page and the black-yellow theme.** Long press on the Settings cog of the
   main screen opens the page. Build it as the sister apps do — inspect “`~/git/shiroikuma-denwa`”,
   “`~/git/shiroikuma-messeji`” and “`~/git/shiroikuma-oyokanri`”, and follow the global
   **black-yellow-theme** skill in full. Everything in the quotation above applies.
2. **Export / import behaviour and colours**, as quoted (red while a directory is not set, yellow
   once set; the dialogs; what closes after which acknowledgement).
3. **The backup-automation hand-off**:
   “`~/git/shiroikuma-jiyusagyoban/sister-app-contract-backup-automation-hand-off.md`”.
4. **The microphone button of the bar**: a setting on the UI page, default = removed.
5. **The clock of the left bar**: settings for colour, size and font.

## What the first chat found — saves the search

- **The app is Compose.** The phone UI is “`ui/MainActivity.kt`” (one large file: `Home()`, the
  pages, `Section`, `Pill`, `Toggle`); its theme is `PhoneTheme`. The car screen is drawn under
  “`ui/car/`” with its own themes in “`ui/theme/`” (`CarThemeSpec`, “`CarThemes.kt`”,
  “`HighContrastTheme.kt`”). These are two separate surfaces: the black-yellow default has to
  reach both.
- **Microphone button**: drawn unconditionally in “`ui/car/CarShell.kt`” (about lines 394 and 436),
  “`ui/car/ClassicShell.kt`” (about 95) and “`ui/car/DockShell.kt`” (about 110). Upstream’s
  branches `feat/voice-button-toggle` and `feat/voice-button-style` are merged, but they concern
  how the assistant is *stopped* (`assistant_stop` in “`Settings.kt`”), not whether the button
  shows. The steering-wheel voice button must keep working when the bar’s button is hidden.
- **Card border**: the theme’s `cardBorder` — 2 dp only in “High contrast” and “Retro”
  (“`ui/car/CarShell.kt`” about 618–623, “`ui/theme/HighContrastTheme.kt`” about 108).
- **Wallpaper**: a setting, with “ocean” among the choices — the blue background 白い熊 saw in the
  car was either that or the “High contrast” theme by day.
- **Settings backup** already exists upstream (“`SettingsBackup.kt`”, a list of preference keys).
  Every preference the fork adds must be entered there, or step 2 and 3 will not carry it. The
  fork’s first one, `certificate_question_answered`, is deliberately not exported.
- **No storage permission** is declared; the sister apps’ backup directory needs one decided.
- **Internal identifiers still say “AARE”** on purpose (name of the generated certificate, virtual
  display names, the car make reported to hosted apps, user agents) — not branding, and it keeps
  rebases clean.
- **The Xposed module** stays untouched and unbuilt (白い熊, 2026-12-04).

## Testing without the car

The desktop head unit of upstream is the bench. On the phone: Settings › Advanced › “Head unit
server” on (it cannot be switched on over adb in a release build), and the head unit trusted once
in the app.

```
adb forward tcp:5277 localabstract:aare_hu
JAVA_HOME=/home/shiroikuma/.gradle/jdks/eclipse_adoptium-17-amd64-linux.2 ./gradlew :headunit:run
```

- Check “`/proc/net/unix`” on the phone for `aare_hu` before a run; a run with the server off is
  void.
- The head unit takes `--headless DIR`, `--route FILE`, `--speed`, and
  `--script "park@3 tap:X,Y@S key:3@S"`. `xdotool` input does not reach its Wayland window;
  `import -window` captures it.
- When 白い熊 wants to look at it, open the window and leave it; chain the `adb disconnect` to its
  exit.

## Open questions to 白い熊

1. The About page still carries upstream’s “Thanks” list of contributors (each a link to a GitHub
   profile) and the list of open-source components. Kept as credits under GPL-3; 白い熊 has not yet
   said whether the Thanks list goes.
