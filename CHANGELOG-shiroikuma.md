# Changelog

This file carries both histories: what 白い熊 車 adds, and the notes of the AARE versions each
release is built on. Newest first.

## 1.6.0+2026-12-24.09-01.g9a82bb05+005 — 2027-01-01

### 白い熊 車

- `+005`: UI page, section “Car keys”: the switch “Look for the voice button on more channels”, off by default. It is a test for cars whose voice button never arrives: from the next connection on, the car’s other input channels and its “Hotword” channel are opened too, and what the car sends there is written into the connection log. A voice key that arrives there works at once.
- Known: the car’s voice button does not work in the Cadillac yet; this test is to find out which way it takes.

### Upstream AARE `9a82bb05`

- Nothing new: the same base as `1.6.0+2026-12-24.09-01.g9a82bb05+004`.

## 1.6.0+2026-12-24.09-01.g9a82bb05+004 — 2027-01-01

### 白い熊 車

- `+004`: The Japanese name of the access to all files is shorter, 「全ファイルへのアクセス」, so that it fits one line on a folded phone.
- `+003`: The access to all files is asked for when the app is opened on the phone, as long as it is not granted: “Grant” opens Android’s page for it, “Not now” leaves it until the next start. Never on the car’s screen, and never during a call.
- `+003`: A filter chip held with a quite still finger says what it does; it no longer switches its filter.
- `+002`: In Japanese on a folded phone, the file dialog shows the numbers of directories and files whole.
- `+001`: One file dialog, 白い熊’s own, for every file and directory chosen on the phone: the backup directory and the import of a backup, fonts, the wallpaper, the pictures of layouts and cards, certificates and keys, vehicle rules, the connection log and the developer log. It shows the list in five looks, the storages and the directories used last, takes a typed path, and searches names, tags and regular expressions in the open directory and below. A file that is already there is replaced only after a second question.
- `+001`: The dialog needs the access to all files. Where it is refused, Android’s picker is used as before.
- `+001`: UI page: the section “File dialog” with the access, the tag list that all of 白い熊’s apps share, and the dialog’s colours.
- Known: the car’s voice button over Bluetooth, added in `1.6.0+2026-12-22.04-46.gd5236144+009`, does not work in the Cadillac yet.

### Upstream AARE `9a82bb05`

- Nothing new: the same base as `1.6.0+2026-12-24.09-01.g9a82bb05+000`.

## 1.6.0+2026-12-24.09-01.g9a82bb05+000 — 2026-12-26

### 白い熊 車

- `+000`: Built on the newest AARE, `9a82bb05` of 2026-12-24. Everything 白い熊 車 adds is unchanged.

### Upstream AARE d5236144..9a82bb05

AARE’s own version is still 1.6.0; these changes came after that release.

- Driving limits also by speed: the keyboard, long lists, video and parked-only apps are limited whenever the car moves, also in a car that never says it is being driven. The phone’s GPS is used when the car gives no speed. The limits stay for 10 seconds after the last movement; passenger mode still lifts them.
- The picture goes on when the car stops confirming frames; it froze for good while the sound carried on.
- A player that is still buffering counts as playing: resuming at the start of a drive, after a call or with the Play key no longer pauses a stream that is about to start.
- Touch: the wrong reports of two kinds of head units are put right, where a tap became a drag or did nothing.
- The buttons of an app’s alert that have only an icon show it, and keep their colour; they all read “OK”.
- Messages can be answered and marked as read with the actions an app publishes only for cars.
- Distances in kilometres or miles keep their decimal: “0.4 mi” no longer reads “0 mi”.
- A double tap on the map of a hosted app zooms in. A single tap reaches the app about 0.3 seconds later.
- Android 10: navigation keeps the location with the phone locked.
- Desktop head unit: `--unrestricted`, a car that never says it is being driven.
- The Xposed module’s documentation has a step-by-step guide to adding an app that refuses AARE.

## 1.6.0+2026-12-22.04-46.gd5236144+011 — 2026-12-25

### 白い熊 車

- `+011`: In the section “Car keys” Media stands above Navigation.
- `+010`: The section “Car keys” is in blocks (白い熊, 2026-12-25): playback, voice, the knob with its four directions, and back, navigation and media; any other key stands at the end. F1, which came from a test on the PC, is gone, with the task stored on it.
- `+010`: Beside each car key stands whether a hold works on it, and a key without a hold no longer offers one. The keys measured in the Cadillac are known from the start; for the others the key test finds out.
- `+009`: The car screen fills the whole area the car shows (白い熊, 2026-12-25, measured in the Cadillac): the strip along the edges the car asks to keep free is no longer left black, which gives about 15 % more area there. The switch “Use the whole screen” in the section “Car screen” is on by default and works at once, also while connected.
- `+009`: Play and pause count as one button in the section “Car keys”, since a play/pause button may send the two in turn: a double press on it is recognised, and it has one set of tasks. Tasks stored under play or pause before are taken along.
- `+009`: Holding back runs its task once, without the short press after it, in a car that repeats the key while it is held. The four directions of the knob can have a task on the hold too; a short press then moves the selection as it is let go.
- `+009`: The car’s voice button is answered when the car sends it over the Bluetooth connection for calls: a row of its own under the car keys, with a task; without one it opens the voice assistant. The key test shows whether it arrives.
- `+009`: The phone’s main screen shows the size and margins of the car’s picture while connected; the line was missing. The connection log has one line with the car’s own figures.

## 1.6.0+2026-12-22.04-46.gd5236144+008 — 2026-12-23

### 白い熊 車

- `+008`: In the bar at the side of the car screen the house stands at the very bottom and the app list right above it (白い熊, 2026-12-23: “the home is too high, it should sit on the bottom”). Both are only as high as their symbols, with the bar’s gap between them, and the switched-off microphone leaves no gap under the house; the room goes to the apps above. The bar’s picture on the UI page shows the same.

## 1.6.0+2026-12-22.04-46.gd5236144+007 — 2026-12-23

### 白い熊 車

- `+007`: The player page of a hosted app (白い熊, 2026-12-23): an app that leaves its player to the car, as 白い熊 音楽乙 does, gets the full player there — cover, title, seek bar, previous, play, next and the app’s own buttons — under the title and buttons it sends itself. With nothing loaded it says so. Before, the page showed only the app’s icon and “Playing from …”.
- `+007`: The car screen is in the language chosen for the app; until now it was in the phone’s own language.
- `+006`: On the UI page, opening a section with a preview while another one was open no longer leaves the page blank with a second handle under the preview (since `+004`). The heading of the dashboard’s preview gives the layout’s name in quotation marks.
- `+005`: Named layouts of the car’s home screen (白い熊, 2026-12-23). The section “Dashboard” begins with their list, each with a picture and its name, the one in use in a thick frame: a tap shows it in the car, a held row is carried to another place, and its menu has Edit, Rename, Duplicate, Add screenshot, Remove screenshot and Delete. A layout holds its columns and cards, the clock of its clock card, and its clock over the map with form, look and place. The arrangement of the builds before is the first layout, “一”. Without a screenshot the picture is drawn from the layout with a sample map and a sample cover. Layouts and screenshots travel in the export.
- `+005`: While a car screen is connected, the phone’s main screen shows the layouts under the UI pill; a tap switches the car at once.
- `+005`: “白い熊 車” is an app of the car’s own app list: it shows the layouts, three across, also while driving; a tap shows one and goes to the home screen. Holding the house in the bar opens it too.
- `+005`: The bar is not shown on the car’s home screen; the switch “Bar on the home screen” brings it back (off by default). A layout with neither the map nor the music keeps it. On every other screen the button of the app list stands above the house.
- `+005`: The microphone of a recording voice note stands over the map on the home screen, at its left edge, half way up, with a black outline and a size of its own; in apps it stays in the bar.
- `+005`: The music card shows all three buttons in every width, shrunk to fit, and a heart above the previous-track button when the playing app offers one: full when the track is liked, a tap changes it.
- `+005`: “Key test” in the section “Car keys”: while it is on, a key of the car only shows itself, on the phone and on the car screen — name, number, how long it was down, whether the car marked a hold. The results are saved as a text file in the app’s `diag` directory; the keys the car says it can send are listed.
- `+005`: A car key can have a third task, on a double press. A single press of such a key acts 0.4 seconds later.
- `+005`: The music plays again right after the last beep of a voice note, once 白い熊 自由作業盤 says so (`car_mark`, state `done`, from its version 1.5.1+001); before that, and for other apps, the wait of 5 seconds stays.
- `+005`: Six thin forms of the kanji clock, 13 to 18, for cards narrower than the form of `+015`: 午前 or 午後 at one end, the hour’s two kanji one above the other, the lines spread over the card’s height. The twelve forms before keep their numbers.
- `+005`: A weather or calendar card of a layout fetches its data also when upstream’s own card list does not have it.
- `+005`: The desktop head unit saves the car’s picture alone as a PNG in `~/tmp` with the key “s”.
- `+004`: The line between the pinned preview and the rows of the UI page has a handle (白い熊, 2026-12-23: “the Height below is cut-off. We need a handle on the horizontal splitter”): dragged, it makes the preview higher or lower, up to 80 % of the screen, and each section keeps its own height. Until it is dragged, the preview of the section “Dashboard” takes up to 72 % of the screen in place of half, so that the bar of the chosen card is whole.
- `+003`: The card picker of the section “Dashboard” shows every card with its symbol in its colour (白い熊, 2026-12-23: “this must be with icons, colors, in the spirit of black-yellow — beautiful”); the same symbols stand on the cards of the preview and on the chosen card’s pill.
- `+003`: Which clock a clock shows is chosen in the section itself, from live pictures: for the clock card the kanji clock’s twelve forms and upstream’s styles under them (the pill “Clock: …” of a chosen clock card), for the clock over the map its own form among the twelve — the two can differ.
- `+002`: The preview of the section “Dashboard” is the editor (白い熊, 2026-12-23: “we need some visual way to: tap the columns on the preview and then rearrange them”). A tap chooses a card, a column by the strip over it, or the clock’s box; a border between columns or cards is dragged to resize, with the size at the finger; a held card is carried to another place, into another column, or onto a gap to become a column of its own; a dragged strip moves its column; the “+” under a column adds a card, the “+” at the right edge a column. One bar under the preview holds what is chosen — its name, the single steps left, right, up and down, “Take the rest”, “Remove” and the slider for the exact size — in place of the list of rows of `+001`. The clock’s box is dragged to a corner of the map and resized by its handle.
- `+002`: The desktop head unit takes `--height-margin N` for a wide screen like the Cadillac’s, shows only that band in its window, and lays its window out again when its edge is dragged. Its touch panel covers that band only, so a click lands where it is made.
- `+001`: The section “Dashboard” of the UI page (白い熊, 2026-12-23: “I want basically full choice over the column width and then inside it individual cards’s heights”). The car’s home screen is columns from left to right, each of any width, and in each column cards from top to bottom, each of any height; in every list one entry takes the rest. Sizes are per cent, with the dp of the last car’s screen beside them. A card with nothing to show gives its height to the others, an empty column closes. The first arrangement is the map with Music above the Clock beside it. One arrangement for every car; while its switch is on, “Dashboard layout” and “Cards” of “Car screen” and the measure “side card width” are not shown.
- `+001`: The kanji clock over the map of the home screen: its own form, a corner, the distance from the edges, width and height in per cent of the map, see-through with a black outline or on a black box of a set opacity, and another position for a navigation app that is named. Touches pass through to the map.
- `+001`: The section’s preview draws the car’s screen from the same arrangement and folds by a tap on its heading, which carries the mark of the fold.
- Built on upstream `d5236144` (2026-12-22); nothing of ours changed in this sync. The reworded notice for old Android versions is rebranded, and upstream’s new string of the car browser has its Japanese.
- Before that, built on `64143255` (builds that were not released):
  - `+016`: Five wide forms of the kanji clock (白い熊, 2026-12-22: “all your cards are tall, while stock ones nicely wide and low”), for a clock card wider than high; the tall forms of `+015` were made after the narrow slot of the phone’s preview. On “Clock and custom cards” they stand first, in upstream’s wide box, two in a row: 8 — the time on one line, the weekday, the date and the year under it; 9 — the hour at the left, the minutes, the weekday and the date at the right; 10 — the hour over the minutes at the left, the weekday and the date written downward at the right; 11 — the same with the weekday, the month, the day and the year stacked at the right; 12 — the hour at the left, the minutes and the weekday at the right, the year and the date under them. The seven forms of `+015` follow, unchanged, with their numbers. All twelve are for trying in the car; one or two will stay.
  - `+015`: The kanji clock has seven forms, chosen from pictures (白い熊, 2026-12-22: “Why don’t we just pick from a preview list”). On upstream’s page “Clock and custom cards” the forms stand above upstream’s styles, each drawn live in the shape of the car’s narrow side card and numbered: 1 and 2 are the forms of `+014`; 3 — every part on its own line, with the year; 4 — the same without the year; 5 — the hour’s two kanji one above the other, each as wide as the card; 6 — the date and the weekday written downward in two columns; 7 — the date on one line and the year below. A tap chooses the form and switches the kanji clock on. The forms are for trying in the car; one or two will stay. The switch “Tall form” of `+014` is gone. The card’s scale is now taken from the longest words a day can bring, so it does not change from minute to minute.
  - `+014`: The kanji clock (白い熊, 2026-12-22: “make me a Clock card for us to use, that has this gigantic time in this format”): the clock card of the car’s home screen written as the Japanese clock widgets of 白い熊 自由作業盤 write the time on the launcher — the hour in huge kanji on a 12-hour clock (“四時”; “十一” alone for eleven), the minutes under it (“三十九分”, “丁度” on the hour, “半” at half past), then the date. Two forms, chosen with the switch “Tall form” and never changed by the card’s shape: low — one line “（火）令和八年十二月二十二日”; tall — “火曜日 十二月二十二日” and “令和八年” on its own line below. The whole is fitted to the card’s box. The time, the weekday and the year are in a brush font imported on the UI page (“Kanji clock font”; the file is not part of the app), the month and the day in the system’s serif; with no file chosen everything is in the serif. On the UI page, section “Car screen”, a group “Clock card”: “Kanji clock” (on by default), “Tall form”, the font, and a pill to upstream’s page “Clock and custom cards”. There the kanji clock is the first tile, above upstream’s styles; choosing one of those switches it off. A new colour, “Kanji clock”, yellow by default. Everything travels in the export.

### Upstream AARE `64143255`..`d5236144` (unreleased upstream, after 1.6.0)

**Changed**
- Android 7 is the oldest supported version (`minSdk` 24): no car session could start on Android 6. On Android 7 the car picture, the certificate download, the app list, the root check and dictation no longer crash, and the setup’s permission list finishes (#642)

**Fixed**
- Messages: a message that was already unread when the car connected is no longer announced, read aloud or answered with the driving reply as new (#641)
- Knob: opening another screen during a call no longer leaves the knob on “Hang up”, where the next press ended the call; “Answer” is offered only when the phone can answer. The question before a Home action takes the focus on “Cancel”, the covered buttons cannot take it, and Back cancels (#640)
- Home actions: an action the server did is no longer shown as failed, so a second press does not run it again. The connection log shows only a URL’s server — and the path when it is a Home Assistant entity or service —, so webhook secrets stay out of it (#639)
- Car apps: a screen with buttons but no title no longer ends the app, and shows its buttons once; an unusable answer of a car app is that app’s failure, not a crash (#638)
- A malformed extra sent by another app to the wireless receiver or the USB accessory activity no longer ends the app and the drive’s session (#638)
- Car browser: a page whose process dies no longer takes the app with it; the browser says “The page stopped working. Reload to open it again.” and makes a new page on reload (#638)

## 1.6.0+2026-12-16.07-33.g64143255+013 — 2026-12-22

### 白い熊 車

- The picker of a car key’s task is new (白い熊, 2026-12-22: “this dialog is terrible — it must be almost-fullscreen, with color and icons, and the task selection must be more logical/foldable”). It takes almost the whole screen. At the top it names the key and the slot, and shows the task the slot has now, with a red “None” pill that empties it. Under the search field the tasks of 白い熊 自由作業盤 stand as a tree in its own order: projects, in each its groups and their sub-groups, then the tasks — projects and groups folded, each with the number of its tasks, and only the way to the present task open. Every project has an icon in one of six colours of the UI page, its groups a list symbol in the same colour; the present task is marked and framed. A search shows the hits as one list, each with its project and groups. “Or by name” is folded away at the bottom and opens by itself when 自由作業盤 gave no list. “Cancel”, the only button, is the thick pill. Groups need 白い熊 自由作業盤 1.4.2+001 or later; with an older one the tree is projects and tasks.
- A mark in the car’s bar while 白い熊 自由作業盤 records a voice memo (白い熊, 2026-12-22): a steady microphone in the bar’s status group, before the bell, 2.6 times the measure of battery, network and bell, in a new colour of the UI page, section “Car screen” — “Bar: recording”, red by default. 自由作業盤 switches it on and off through 白い熊 車’s automation door (method `car_mark`; the pinned caller and the automation switch, no token). The mark goes out by itself when no news comes within its time — ten minutes unless the caller names another, an hour at most —, when the car disconnects, and with the app’s process. In the fork’s car theme only. It needs a build of 白い熊 自由作業盤 that sends it.
- The notification bell of the car’s bar has a switch (白い熊, 2026-12-22: “what’s the bell under it — I can’t find in settings where to set its display/hide”): on the UI page, section “Car screen”, “Notification bell in the bar”, on by default, in every theme; it travels in the export. With the bell off, the notifications are still in the car’s app list. The recording mark does not depend on the bell: it stands in its place in the bar whether the bell is shown or not.
- The outside temperature and the weather fit the bar (白い熊, 2026-12-22: in a bar about 56 dp wide the car’s “18°” lost its “°” at the edge). In the upright bar a line wider than the bar, less 2 dp at each side, is drawn smaller as a whole — symbol and number together — until it fits; a line that fits is drawn as before. So “-12°” and “104°” are read whole in any bar width, only smaller in a narrow one. In the bar along the top or bottom nothing changes.
- The battery line fits the bar like the outside temperature and the weather: in an upright bar narrower than the line it is drawn smaller as a whole, so “58 %” no longer loses its first digit.
- The picture of the bar on the UI page, section “Car screen” (白い熊, 2026-12-22): the switch “Notification bell in the bar” is seen in it — the bell was drawn there whatever the switch said; the battery and the weather are fitted to the bar’s width as on the car; and the apps are drawn only as far as they fit whole. Until now an app that did not fit was drawn cut in half — seen when “Microphone button on the bar” was switched on and the button took the room of the last app.
- 24-hour time on the car screen, place by place (白い熊, 2026-12-22: “I want the clock on the left bar in 24-hour mode” — and of the other times: “These should all be settable separately.”). On the UI page, section “Car screen”, a group “24-hour time” with four switches: “Clock in the bar”, “Clock card of the home screen”, “Arrival time on the navigation card”, “Clock styles and custom cards”. A switch that is on gives 24-hour time at its place; off — the default — the phone’s own 12/24-hour setting decides, as until now. A custom card that names its own time pattern keeps it. The switches travel in the export.
- Before that, `+006` to `+012` (builds that were not released) brought the above step by step: the picker (`+006`), the recording mark (`+007`; 1.3 times as large in `+008`, 2.6 times in `+009` — 白い熊: “Make it twice as big as now, it’s narrow.”), the bell’s switch (`+010`), the fitted temperature and weather (`+011`), the fitted battery and the repaired picture of the bar (`+012`).

## 1.6.0+2026-12-16.07-33.g64143255+005 — 2026-12-22

### 白い熊 車

- A car key runs a task of 白い熊 自由作業盤 (白い熊, 2026-12-22, for the voice memo 音声覚書). A new section on the UI page, “Car keys”, has one block per key the car has ever sent, each with two pills: “Press” and “Hold”. Each opens a picker with the tasks 白い熊 自由作業盤 lists, by project and with a search, and a typed name for when it gives no list; “None” empties the slot. An empty slot keeps what the key does anyway; a key with a task no longer does what “Car buttons” assigns to it; a hold fires once. The task is run with `source` = `car_key`. A failure goes into the connection log and as a short notice on the car screen, and a task that 自由作業盤 does not know shows “Task not found” on the key’s row. The assignments travel in the export with the UI page. It needs a build of 白い熊 自由作業盤 that knows 白い熊 車 as a caller.

## 1.6.0+2026-12-16.07-33.g64143255+004 — 2026-12-21

### 白い熊 車

- The car’s bar, after a drive (白い熊, 2026-12-21). The battery is the number — “78 %” — with a bolt as high as the text while the phone charges, red at 15 % or less; the tiny gauge is gone. The network symbol says how the phone reaches the internet: the Wi-Fi symbol, the bars of the mobile network, or bars with a stroke across when there is no working internet connection — a VPN and the car’s own Wi-Fi do not count as one. Beside the Wi-Fi symbol the mobile network is always shown, and when it is off — airplane mode, no SIM that is ready, or no service — as dim bars with a small × in the corner; until now four dimmed bars looked like a weak mobile network. One new measure on the UI page, section “Car screen”: “Bar: size of battery, network and bell”, 22 dp by default.
- The apps in the bar stand close together: the box of an app is exactly its icon, so “Bar: gap between items” alone decides the distance. The open app is marked by a frame on its icon. “Bar: button size” now applies to the symbols — home, apps, microphone.
- A navigation app is for driving. A phone app shown on the car screen that is a navigation app (Waze, or any app that declares itself a maps app) has the rule “Navigation” by default instead of “Parked only”, so it is shown while driving without any set-up; a rule chosen on the phone stays. In a navigation app’s own Android Auto app, buttons the app marks as parked-only work while driving instead of answering “Not available while driving”.
- Car audio: “Audio routing (Shizuku)” and “Audio routing (root)” are no longer tried on a phone whose Android gives the shell no `MODIFY_AUDIO_ROUTING` permission (EMUI 14.2 / Android 12), where the system refused them at every drive. The page shows “Not available” with the reason instead of a red “Refused last drive”.
- The connection log is kept as `connection.txt`; the old `connection.log` is renamed at the first start.
- Before that, `+003` (a build that was not released) had everything above except the × for a mobile network that is off: in airplane mode it still drew four dim bars, because Android goes on calling the SIM ready there.

## 1.6.0+2026-12-16.07-33.g64143255+002 — 2026-12-19

### 白い熊 車

- The car link through 白い熊 考直 (白い熊, 2026-12-19). Inside a VPN that lets no app use another network, Android refuses 白い熊 車 the car’s Wi-Fi, so until now it had to be excluded from 考直 — and everything it sent went around the tunnel. Now it can stay inside: 考直 joins the car’s Wi-Fi itself and carries the Android Auto connection, which stays encrypted between 白い熊 車 and the car, and everything else 白い熊 車 sends stays in the tunnel. It is used only while 白い熊 車 is inside 考直’s VPN and the app answering is the genuine 考直 (pinned signing certificate — the car’s Wi-Fi password goes to no one else); in every other case 白い熊 車 connects by itself as before. Android asks once to approve the car’s Wi-Fi for 考直. A switch on the UI page, section “Car”: “Car link through 白い熊 考直”, on by default. It needs 考直 0.5.8+121 or later.

## 1.6.0+2026-12-16.07-33.g64143255+001 — 2026-12-17

### 白い熊 車

- Rebased onto AARE’s main branch at `64143255` (2026-12-16); the build counter starts again at `+000`.
- The adb command that lets Android give the screen-capture consent by itself names the fork’s own package, `shiroikuma.kuruma` — upstream’s text named `net.prototux.aare`, which would have granted nothing to this app.
- The filter look on the Apps page (black-yellow skill, “Filters”): above “In the car’s app list” a search field — by name or by app ID — with “found / all” and a ✕ that clears every filter; a share bar of the apps in the car (green) and hidden (red), a tap on a segment choosing that state; a row with 族 (the sister apps, with 白い熊 車’s own entries), the filters that are on as tokens or the pinned kinds as thin chips, and the fold button with its badge. The fold-under, the list’s first item, holds State (with counts), Kind (navigation, media, messaging, 白い熊 車) and Sort by (the list’s order, or by name within each kind); “All” / “Less”, help and “Clear” at its foot. Chips and group lines are dragged — within their line, up into the row to pin, back down to unpin, with a short vibration when the drag starts; held and let go, a chip says what it does, with a way to the UI page. The UI page has a new section “Filters” with eight colours and nine measures, and Maintenance → “Reset filter order”; order, pins and the fold-under’s state travel in the export.
- Upstream’s new strings name 白い熊 車, in every language, and are translated into Japanese; the Bluetooth knob is a 「ダイヤル」 as everywhere else in the app, and the custom cards are 「自作カード」.

### Upstream AARE `56ffb522`..`64143255` (unreleased upstream, after 1.6.0)

**New**
- Dashboard: the clock card gets styles — Digital, Stacked, With weather, Classic, Minimal, Rings, Elegant, Segments and Agenda — picked on the phone under Car screen → Clock and custom cards; the plain clock stays the default. Custom cards, made as JSON files, can be imported and placed. Cards that do not fit take turns in the last slot, by swiping or on a timer (#588, #615)
- A Bluetooth LE knob for car screens that have none: a card on the Car screen page finds, pairs and forgets the knob; events are taken only from a paired knob over an encrypted link. The protocol and a template ESP32 firmware come with it (#460, #618)
- Car audio: after an update or a restart the screen-capture consent is taken back without asking, when Android allows it — after one adb `appops` command, shown with a copy button on the Car audio page (#566, #616)
- The knob in car apps: in a navigation app’s pan mode a tilt moves the map and a turn zooms; the focus moves onto a new screen; the browser bar becomes a pane (#582)
- A calendar card kept on screen shows the coming week’s next event, or “No events” (#506)

**Fixed**
- A black car screen on head units whose encoder sends no separate codec config (a Toyota GR86 with the DENSO unit): the parameter sets are taken from the key frame, for H.264 and now H.265, or from the encoder’s format (#553, #619)
- An app starting cold (Spotify) no longer crashes the app and drops the car’s connection with a loading tab template (#592, #616)
- Navigation prompts no longer go silent after the voice engine was updated or killed: the engine is bound again (#583)

**Look**
- The focus ring follows a card’s rounded corners; a whole card gets a thin 1 dp ring that fades to half after 10 s (#575)

**Internal**
- The credits are rewritten (#617); protobuf 4.36.2 → 4.37.0 (#596)

## 1.6.0+2026-12-10.23-19.g56ffb522+000 — 2026-12-11

### 白い熊 車

- Rebased onto AARE’s main branch at `56ffb522` (2026-12-10); the build counter starts again at `+000`.
- The new status line “… hasn’t shown 白い熊 車” names the app, and is translated into Japanese.

### Upstream AARE `ee3e36ff`..`56ffb522` (unreleased upstream, after 1.6.0)

**New**
- When the car never answers the requests to show the projection, the notification and the home screen say so — “[car] hasn’t shown 白い熊 車: switch to the car’s own screen and back”, which is what brings the picture on such cars; the car’s own “projected” answer puts “Projecting to” back (#581)

**Fixed**
- Car audio: a drive that started silent because the phone had no way to capture its sound gets sound as soon as Shizuku or root becomes available, “Car audio” is switched on, or the forced method is changed — without reconnecting. A stream that already plays is never swapped mid-drive (#579)

**Internal**
- No change in behaviour: the hosted car apps’ session rules (#574), what follows a failed wireless attempt (#578) and the video focus re-ask and stall check (#580) become pure, tested functions; new tests and entries in `docs/decisions.md`

## 1.6.0+2026-12-10.14-49.gee3e36ff+001 — 2026-12-10

### 白い熊 車

- Choice chips in black and yellow: upstream’s filter chips (the Car quirks page’s “Ask to be shown at connection”, and the layout editor’s side, colour and visualiser choices) are outlined pills, never filled — the chosen one with the thick frame and a bold label, the others with the thin frame in the dimmer yellow. Three new colour roles in “Switches and marks”: chosen, not chosen, ground; the section’s preview shows the chips.

### Upstream AARE `ee3e36ff`

- Nothing new: the same base as `1.6.0+2026-12-10.14-49.gee3e36ff+000`.

## 1.6.0+2026-12-10.14-49.gee3e36ff+000 — 2026-12-10

### 白い熊 車

- Rebased onto AARE’s main branch at `ee3e36ff` (2026-12-10); the build counter starts again at `+000`.
- Japanese: the three new strings of the car quirk “Ask to be shown at connection” are translated, and its description names 白い熊 車.

### Upstream AARE `2433830a`..`ee3e36ff` (unreleased upstream, after 1.6.0)

**New**
- Car quirks: “Ask to be shown at connection” — a car that stays black after connecting with its reverse camera up gets asked again every 5 s to show the projection, for 60, 90 or 120 s; chosen per head unit on the Car quirks page (Automatic / Off / 60 s / 90 s / 120 s) or as `askProjectionSeconds` in `vehicles.json`; it stops when the driver or the car asks for the car’s own screen (#507)

**Changed**
- Rotary knob: on a saved dashboard layout, a card glows for about a second when the knob moves into it; the next turn ends the glow. The automatic dashboard, touch screens and D-pad-only head units are unchanged (#490)

**Internal**
- `docs/vehicles.md` documents `askProjectionSeconds`; new tests `StartFocusAskTest` and `CardGlowTest`, and storage round trips for the new quirk (#490, #507)

## 1.6.0+2026-12-10.13-03.g2433830a+000 — 2026-12-10

### 白い熊 車

- Rebased onto AARE’s main branch at `2433830a` (2026-12-10); the build counter starts again at `+000`.

### Upstream AARE `c2baaae5`..`2433830a` (unreleased upstream, after 1.6.0)

**Fixed**
- Car mic for phone apps: when its Shizuku or root helper dies, it is bound again after 0.5, 1 or 2 s, up to 3 times a minute, instead of staying off for the rest of the drive; a helper that is already dead when it is bound counts as a death (#550)
- Launched apps: every app gets its own helper, so switching between two launched apps on the bar no longer stops the other one or says “can’t start: no root or Shizuku” (#547)
- Launched apps: the helper’s calls run off the main thread, on one queue per app — a slow or frozen helper no longer holds up the car screen, and closing and reopening the same app quickly happens in order; under load, the moves of a touch may be thinned (#549)

**Internal**
- The car app quirks are one table bounded by app version; OsmAnd and TomTom are restarted on a resize as before, now with one line in the connection log (#548)
- New tests and entries in `docs/decisions.md` (#547–#550)

## 1.6.0+2026-12-10.12-06.gc2baaae5+000 — 2026-12-10

### 白い熊 車

- Rebased onto AARE’s main branch at `c2baaae5` (2026-12-10); the build counter starts again at `+000`.
- Before that, built on `8e0e3f99` (a build that was not released):
  - Rebased onto AARE’s main branch at `8e0e3f99` (2026-12-10).
  - Japanese: the four new strings (a launched app that did not start, a destination the navigation app refused) are translated.

### Upstream AARE `7fdf604b`..`c2baaae5` (unreleased upstream, after 1.6.0)

**Fixed**
- Car audio: a capture method that dies after it worked — the Shizuku or root audio helper — is started again, up to 3 times a minute after 0.5, 1 and 2 s, before stepping down to the next method; the car no longer goes silent for the rest of the drive (#546)
- A certificate download started from the notification keeps the service running until it ends, so its “ready” or “failed” notice arrives (#545)
- After the second failed re-open of a USB car, the service and its “Not connected” notification go away after 3 s instead of staying (#545)
- Launched apps: a start that fails says so on the car (“<app> didn’t start”, no root or Shizuku, no display for it) instead of “Starting…” forever; parking again or reopening tries again (#544)
- A destination the navigation app did not open raises a notice instead of being dropped (#544)
- The car’s position on the phone: an old session that ends after a new one has started no longer removes the newer session’s mock location providers (#543)
- After a certificate download, only the last wireless session is redialled, and only with “Wireless” on — a head unit server session no longer leads to an old wireless address (#542)

**Internal**
- One value says what a session is (USB, wireless, head unit server); the wireless setting’s key has a name (#542)
- One tested rule for what keeps the service running (#545)
- New tests and entries in `docs/decisions.md` (#542–#546)

## 1.6.0+2026-12-10.10-44.g7fdf604b+000 — 2026-12-10

### 白い熊 車

- Rebased onto AARE’s main branch at `7fdf604b` (2026-12-10); the build counter starts again at `+000`.
- Japanese: the 228 new strings (dashboard layouts and cards, the visualizer, navigation voice, Live TV, hiding the bar, the new car quirks) are translated; the “Built-in car fixes” subtitle follows upstream’s new wording.
- The new strings say “白い熊 車” where upstream says “AARE”, in every language.
- The width of the side cards (“白い熊 車 UI”) now acts on upstream’s automatic dashboard layout; a saved layout of the new editor has its own sizes. The card gap still applies wherever a layout sets none of its own.
- The buttons of the new dashboard editor on the phone, the visualizer settings and the screen-capture details are our outlined pills.
- Car audio: a method’s setup button stays on its row in “Tried in this order”, beside upstream’s new details button.
- Before that, built on `19a4cb8b` (a build that was not released):
  - Japanese: upstream now ships a Japanese translation of its own; ours stays, in our wording. The 63 new strings (Videos, Jellyfin, units, the questions before forgetting a car) are translated, and the reworded “Car quirks” subtitle follows.
  - Languages: Greek, Indonesian, Korean, Turkish and Traditional Chinese join the picker of the UI page and the system’s per-app language screen, each with its flag — 26 languages.
  - The new strings and the five new translations say “白い熊 車” where upstream says “AARE”.
  - The two buttons of the new Jellyfin sign-in (“Sign in”, “Sign out”) are our outlined pills.
  - Car audio: the Shizuku fork is still found under its own package, now through upstream’s new state for Shizuku and root.

### Upstream AARE `19a4cb8b`..`7fdf604b` (unreleased upstream, after 1.6.0)

**New**
- Dashboard: saved layouts per head unit with an editor on the car and on the phone, “Add column” and “Add row”, switching layouts without the editor; new cards for trip, clock, phone, speed, car health and the music queue; card colours, pictures, padding and borders (#487, #488, #489, #491, #492, #532)
- An option to hide the car’s bar behind a movable button, when parked or in Passenger mode (#154)
- Navigation voice without root: the app as the phone’s voice engine, prompts on the car’s navigation channel (#289)
- Now playing: a spectrum visualizer of the sound the car plays, also full screen and on the dashboard (#443)
- Knob: focus areas, a cursor on touch-only screens, the music progress bar takes a press before scrubbing, a music app opens with the focus on play/pause (#483, #441, #526, #527)
- Screen-capture car audio: silence the phone, keep notifications, and a consent that lasts (#438)
- Videos: Jellyfin Live TV, with favourites, recent channels and search (#519)
- A software H.264 encoder option for cars that show the video as a slideshow (#439)
- Location for car apps when the app starts by itself, with Shizuku or root (#522, #424)

**Changed**
- Phone assistants run as a session like a car app’s: music paused, the car’s microphone, a bar with Stop (#524)
- Calls move to the car’s hands-free as soon as it is there (#525)
- Messages: Google Messages gets the app’s conversations screen; “Mark as read” clears the conversation from the car’s notification centre (#494, #509)
- Privileged helpers 3–6 of 6: commands that cannot hang, root that was taken away, only the app may call a helper, fixed commands, one registry of what Android must allow (#520, #521, #522, #523)

**Fixed**
- Phone apps on the car screen on Android 17 (#464)
- Wireless: aftermarket screens that rename their Wi-Fi each time, and no more reconnecting once such a screen is off (#456, #501)
- Mazda Connect: the video starts only once the car hands over its screen (#457)
- Car audio: a stalled Wi-Fi link delays the music instead of cutting it; ask again when the car refuses the music; a dead Shizuku audio helper is replaced (#444, #500, #536)
- Car GPS: “Use the car’s GPS” is honoured for car apps (#508)
- Car apps: a hosted map gets a fresh surface when it comes back on screen (#503)
- Standalone apps override hidden native entries (#158)
- Dashboard: leaving the phone editor keeps the pictures of newer layouts (#539)
- A session that ends late leaves the newer session’s state alone; answers from an ended session no longer reach the next one (#541, #535)

**Internal**
- The car screen’s launch decisions as a tested model, a capture’s end with its reason, steadier timing tests, follow-ups to merged pull requests (#534, #540, #533, #538)

### Upstream AARE `06b0e5fa`..`19a4cb8b` (unreleased upstream, after 1.6.0)

**New**
- Videos: a car app that plays the phone’s videos and the libraries of a Jellyfin server, its sound straight to the car. Off by default; the picture is hidden while driving and the sound carries on. Sound sync, picture size and zoom, and a highest quality above which the Jellyfin server re-encodes. Jellyfin is https by default; plain http only for a home-network address, by its own switch (#297)
- Translations: Japanese (#515); Korean, Turkish, Greek, Traditional Chinese and Indonesian (#516)
- Connection log: the car’s services and sensors, and every screen focus message (#504)

**Changed**
- “Your cars”: Forget asks first; forgetting a trusted head unit asks first; “Clear all” in the notifications can be undone for five seconds (#505, #511)
- Browser: plain http:// pages are not opened any more
- Car screens: labels and units come from the translations (#512)
- README: the long sections moved to the wiki (#514)

**Fixed**
- Wireless: the phone’s Wi-Fi stays out of power save on the head unit’s network (#502)
- Car audio: no music from the phone’s speaker after a recording ends (#499)
- Wireless: Shizuku is no longer asked for the Wi-Fi approval where Android refuses it (#510)
- The “Car quirks” subtitle and the gap under the titles of the car’s settings (#513)

**Internal**
- One state for Shizuku and root with each feature’s gate, followed live by the screens (#517); one way to bind a privileged helper, which reconnects and notices a helper’s death (#518)
- Media3 ExoPlayer and its HLS module, for the video player

## 1.6.0+2026-12-09.19-15.g06b0e5fa+000 — 2026-12-09

### 白い熊 車

- Rebased onto AARE’s main branch at `06b0e5fa` (2026-12-09); the build counter starts again at `+000`.
- Japanese for the 22 new names of the car’s keys on the “Car buttons” page.

### Upstream AARE `04030d19`..`06b0e5fa` (unreleased upstream, after 1.6.0)

**New**
- Calls: the wheel’s pick-up button answers. On cars that send Search instead of a Call key (Mazda) it answers a ringing call, does nothing during a call and opens the assistant otherwise; with a knob, focus lands on Answer and then on Hang up (#287)
- Car buttons: a drop-down for each key instead of eleven cut-off segments, and readable key names (“Back”, “Button 1”) instead of `KEYCODE_…` (#458)

**Changed**
- Status card: Disconnect goes below “Preview car screen” when both do not fit (#458)
- Settings backup: the developer log’s privacy filter (“Hide personal data”) stays out of files (#436)

**Fixed**
- Shizuku car audio: recording as the shell app, which Android 16 otherwise refuses — music and guidance stay on their own channels (#462)
- Car audio: music comes back after voice typing over Bluetooth, and waits 5 s for the microphone (#442)
- Car apps: nothing binds a car app after the car has left, so a navigation app no longer keeps its GPS on after a drive (#485)
- USB trust: a serial that changes at each connection is not part of the key, so such a head unit no longer asks for “Trust” every time (#497)
- Car apps: services only Android Auto may bind are skipped; the voice key opens the Assistant on the phone (#486)
- Developer log: web pages’ console messages are masked (#436)

**Internal**
- Session: the discovery response’s fields the protocol files do not know are logged (#440)
- Build: AGP 9.5.3, Kotlin 2.5.0 and Gradle 9.9.3; the Compose BOM is held at 2026.09.00 (#498)
- README: 17 new car reports from 1.6.0, and thanks to their reporters (#493)

## 1.6.0+2026-11-25.21-11.g04030d19+020 — 2026-12-08

### 白い熊 車

The app is unchanged since +019; this release brings the repository in line with the common rules of 白い熊’s forks.

- Version code: a plain number, `FORK_VERSION_CODE` in `gradle.properties`, one higher with every build and never reset (106000020 for this build). It is no longer computed as upstream’s code × 10000 + the build counter; the guard `LAST_BUILT_VERSION_CODE` is gone. The update installs over +019 as usual.
- Build counter: the `+NNN` of the name starts again at `+000` on every new upstream base (a new pinned commit).
- This changelog is now `CHANGELOG-shiroikuma.md`.
- The repository’s own assistant skills are removed; `.gitignore` keeps upstream’s `.claude/` line.
- On GitHub: the 175 copies of upstream’s branches and the 11 copies of upstream’s `v*` release tags made when the fork was created are deleted; upstream’s repository can no longer be pushed to from here.

### Upstream AARE

Nothing new: still AARE 1.6.0 and its main branch up to `04030d19` (2026-11-25).

## 1.6.0+2026-11-25.21-11.g04030d19+019 — 2026-12-04

Built on AARE 1.6.0 and the 52 commits of its main branch up to `04030d19` (2026-11-25), as +013; nothing new from upstream.

### 白い熊 車

**The car’s bar**
- The bar has a fixed width, set by a slider down to 0, and no longer widens to its icons or to the clock: what does not fit is cut.
- Three positions across the bar instead of one, each from the screen’s edge (0 %) to the far side: the clock, the status items (battery, weather, temperature, network, bell), the apps.
- New slider “Bar: gap between items”: one gap for all the bar’s items. In the fork’s theme it replaces upstream’s “space between the apps”.
- In the fork’s theme the bar drops nothing on a low or narrow screen: the status items, Phone, Settings and a recent app always stand in it, where upstream leaves them out below 614, 560 and 476 dp of height.

**The car’s cards**
- New slider “Cards: gap around and between” (0–40 dp).
- New slider “Cards: width of the side cards (% of the big card)”, 10–100 %, for the home screen’s wide layouts.

**The preview on the UI page**
- The car preview is drawn without the phone’s font scale, so clock and icons have the proportions of the car screen.
- It shows what the bar really holds — clock, battery, weather, network, bell, the built-in app pictures — and a side card beside the big one.

## 1.6.0+2026-11-25.21-11.g04030d19+013 — 2026-12-04

Built on AARE 1.6.0 and the 52 commits of its main branch up to `04030d19` (2026-11-25).

### 白い熊 車

The first release of the fork. Everything it adds on top of AARE:

**Identity and packaging**
- Application id `shiroikuma.kuruma`, name “白い熊 車”: it installs beside AARE and never over it.
- Own signing key; the version names the upstream commit the build stands on.
- Launcher icon: the kanji 車 as a yellow outline on black.
- Upstream’s update check is off, since upstream’s releases cannot install over the fork.
- At first start the app asks once whether to download the Android Auto certificate.

**Languages**
- A full Japanese translation of the whole app (upstream has none), and of everything the fork adds.
- “App language” on the phone: 21 languages with their flags, switched inside the app.

**The black-and-yellow look**
- Black ground, pure yellow text, frames and accents on the phone and on the car screen.
- Every button is an outlined pill, every switch an outlined pill with a dot; nothing is filled.
- A car theme of its own, the default. Upstream’s car themes stay selectable.

**The page “白い熊 車 UI”** (the cog of the home screen)
- Every colour is a role of its own and settable: ground, texts, buttons, switches, dialogs, lists, menus, the car screen, the section icons.
- Measures as sliders: text sizes and weights, frame widths, corner radii, roundness.
- Fonts: import a font file and assign it to the phone’s text, its headings, the car’s text and the car’s clock.
- Sections fold, reorder by dragging their chips, and remember both.
- The preview of the section in work stays pinned above the rows, so every drag of a slider is seen at once.
- Reset per colour and measure, and for everything.

**The car screen**
- The bar’s clock has its own colour, size, weight and font.
- The bar is settable: width, padding at its ends, button size, icon size up to 400 %, the position of the items across the bar down to the screen’s edge.
- The bar’s buttons have no frame by default; frame width and colour are settable separately from the other buttons.
- The bar widens to its icons and to the clock, so neither is cut.
- The microphone button of the bar is a setting, off by default. The steering wheel’s voice button is unaffected.

**Export / Import**
- One ZIP `shiroikuma-kuruma_<date>_<time>.zip` in a backup directory of your choice, with the parts chosen one by one: the UI page, the app’s settings, the imported fonts.
- Import reads the same file back and offers a restart.
- Automation for the sister apps: an export on request by broadcast and a data door, behind a switch and an optional token, open to two named callers only.

**Car audio**
- The Shizuku fork `shiroikuma.shizuku` is recognised beside the original.
- Each capture method offers its setup button right on its row in “Tried in this order”.

**Not shown**
- Upstream’s “Thanks” list on the About page and upstream’s single-file settings export; the code is kept.

### Upstream AARE 1.6.0

## Downloads

| File | What |
|---|---|
| `aare-1.6.0.apk` | the Android app (signed with AARE's release key): `adb install -r aare-1.6.0.apk` or open it on the phone |
| `aare-1.6.0-magisk.zip` | **deprecated**, removed in 2.0.0, but still needed in 1.6.0 (see below): installs AARE as a privileged app on rooted phones |
| `aare-headunit-1.6.0.zip` | the desktop head unit, to try AARE without a car (needs Java 17+, ffmpeg and adb) |
| `SHA256SUMS` | checksums |

See the [README](https://github.com/prototux/AARE#readme) for setup and compatibility.

> **Correction: keep the Magisk module for now.** An earlier version of this notice said that root alone replaces it. It doesn't in 1.6.0: root car audio fails to start (fixed after the release, for 2.0.0). The module is deprecated and will be removed in 2.0.0, where root alone takes over.
> If you already removed the module and lost car audio, reinstall `aare-1.6.0-magisk.zip` from your root manager and reboot, or use Shizuku.


## What's Changed
* README: users first, then developers, and an up-to-date picture of where it works by @prototux in https://github.com/prototux/AARE/pull/219
* Bump actions/setup-java from 6.2.0 to 6.3.0 in the actions group by @dependabot[bot] in https://github.com/prototux/AARE/pull/340
* Bump the gradle group across 1 directory with 2 updates by @dependabot[bot] in https://github.com/prototux/AARE/pull/341
* About: wrap the project links when they don't fit by @l0rdg3x in https://github.com/prototux/AARE/pull/250
* vehicles.json: say where it is malformed, without quoting it by @l0rdg3x in https://github.com/prototux/AARE/pull/258
* Desktop head unit: identity, fault and discovery options for testing by @l0rdg3x in https://github.com/prototux/AARE/pull/257
* Dashboard: a "Map always big" switch by @l0rdg3x in https://github.com/prototux/AARE/pull/299
* Bluetooth: calls go through the car again on a VW Play (address in upper case, announce once running) by @filipeniquini in https://github.com/prototux/AARE/pull/268
* Car audio: open an AAC-only music sink again, sending it PCM (#82) by @prototux in https://github.com/prototux/AARE/pull/282
* Touch at a lower resolution, and the side rail on 480 dp screens (#269) by @prototux in https://github.com/prototux/AARE/pull/283
* README: the Renault Zoe doesn't work (#76) by @prototux in https://github.com/prototux/AARE/pull/275
* Protos: add the newer protocol fields and messages by @prototux in https://github.com/prototux/AARE/pull/225
* Version: answer 6.2 to head units newer than 1.7 by @prototux in https://github.com/prototux/AARE/pull/224
* Sensors: one request at a time, energy model; signal strength always by @prototux in https://github.com/prototux/AARE/pull/240
* Media: drop-overflow streams, key frames, UI config updates and timestamps by @prototux in https://github.com/prototux/AARE/pull/235
* Media: ack accounting and audio format choice by @prototux in https://github.com/prototux/AARE/pull/236
* Nav status: maneuver types, legacy turn events, lanes and turn arrows by @prototux in https://github.com/prototux/AARE/pull/239
* Car screen: hide the clock, signal and battery the head unit draws itself by @prototux in https://github.com/prototux/AARE/pull/262
* Wireless and USB: bootstrap and accessory handling fixes by @prototux in https://github.com/prototux/AARE/pull/232
* Settings: a Car quirks page to override each vehicles.json quirk by @prototux in https://github.com/prototux/AARE/pull/261
* Car screen settings: drop-downs for the long lists, so the labels fit by @prototux in https://github.com/prototux/AARE/pull/215
* Updates: check when the app comes back, every 6 hours, and a "Check now" button by @prototux in https://github.com/prototux/AARE/pull/216
* Search in the car app list by @prototux in https://github.com/prototux/AARE/pull/218
* Car: send album art and caller photos as PNG, at most 256x256 by @prototux in https://github.com/prototux/AARE/pull/228
* Car launcher, media and messages: default media app, calendar icons, nav fallback, toast limit by @prototux in https://github.com/prototux/AARE/pull/260
* Car apps, messages and media: per-app workarounds by @prototux in https://github.com/prototux/AARE/pull/234
* Remap steering-wheel buttons by @prototux in https://github.com/prototux/AARE/pull/227
* Duck the music under AARE's own speech, don't pause it by @prototux in https://github.com/prototux/AARE/pull/249
* Media: show a media app's video on the car screen while parked by @prototux in https://github.com/prototux/AARE/pull/245, ported from [@HyperCriSiS](https://github.com/HyperCriSiS)'s fork
* Let an assistant's reply trigger car tools through an aare:// link by @prototux in https://github.com/prototux/AARE/pull/248, ported from [@HyperCriSiS](https://github.com/HyperCriSiS)'s fork
* Decode diagnostic trouble codes instead of showing raw hex by @prototux in https://github.com/prototux/AARE/pull/251
* Phone: call contacts through WhatsApp from the car by @prototux in https://github.com/prototux/AARE/pull/265
* Setup through Shizuku: grant AARE's permissions in one tap, and stop Android Auto taking the car by @prototux in https://github.com/prototux/AARE/pull/266
* Sensors, video and nav status: bring the merged changes to main by @prototux in https://github.com/prototux/AARE/pull/344
* Fix the bar disappears when opening the map in full-screen mode (bug) by @jhahvhi in https://github.com/prototux/AARE/pull/272
* Screen-capture consent given again is kept by @HyperCriSiS in https://github.com/prototux/AARE/pull/308
* Shizuku car audio: read the capture with audio priority and a bigger buffer, log lost sound by @HyperCriSiS in https://github.com/prototux/AARE/pull/277
* Xposed: make the module load and its hooks actually install by @Charlie284 in https://github.com/prototux/AARE/pull/335
* Framing: one AAP frame per USB transfer, frames capped at 16128 bytes by @PCCV in https://github.com/prototux/AARE/pull/342
* Recents keeps working after a phone app on the car screen by @HyperCriSiS in https://github.com/prototux/AARE/pull/306
* Car screen text size and control size by @prototux in https://github.com/prototux/AARE/pull/217
* Night mode from the phone's light sensor by @prototux in https://github.com/prototux/AARE/pull/223
* Wireless: handshake for aftermarket wireless adapters (Wireless compatibility setting) by @prototux in https://github.com/prototux/AARE/pull/252
* Verbose protocol log: what was sent, the video channel, no pings, and more room by @prototux in https://github.com/prototux/AARE/pull/259
* Car rail: let the user choose its apps, with a compact size by @prototux in https://github.com/prototux/AARE/pull/237, ported from [@HyperCriSiS](https://github.com/HyperCriSiS)'s fork
* Rail: configurable status widgets by @prototux in https://github.com/prototux/AARE/pull/241
* README: 16 more cars, the Baleno's later tries and Open Headunit 4.0.0 by @prototux in https://github.com/prototux/AARE/pull/350
* fix the 'Here We Go' icon above the speed indicator by @jhahvhi in https://github.com/prototux/AARE/pull/273
* Car keys in the connection log by @HyperCriSiS in https://github.com/prototux/AARE/pull/301
* Dashboard: a configurable calendar agenda by @prototux in https://github.com/prototux/AARE/pull/242, ported from [@HyperCriSiS](https://github.com/HyperCriSiS)'s fork
* Control channel and framing: errors, channel order, pings and bye-bye by @prototux in https://github.com/prototux/AARE/pull/226
* Hide Phone and Notifications from the car app list by @prototux in https://github.com/prototux/AARE/pull/220
* Wireless: reconnect by itself when the link drops mid-drive by @prototux in https://github.com/prototux/AARE/pull/253
* Wireless: one-tap wireless with companion device association (Android 13+) by @prototux in https://github.com/prototux/AARE/pull/254
* vehicles.json: year, head unit and protocol matching, with built-in per-car quirks by @prototux in https://github.com/prototux/AARE/pull/233
* Bluetooth: pairing method choice and passkey/PIN authentication by @prototux in https://github.com/prototux/AARE/pull/229
* Wireless: turning it off ends the wireless session with the right bye-bye reason by @prototux in https://github.com/prototux/AARE/pull/263
* Open a phone assistant without a car app on the car screen by @prototux in https://github.com/prototux/AARE/pull/247, ported from [@HyperCriSiS](https://github.com/HyperCriSiS)'s fork
* Car microphone for phone apps: voice typing and voice messages hear the car (Shizuku, opt-in) by @prototux in https://github.com/prototux/AARE/pull/256
* Car apps: app theme colours, default action countdown, map header refresh rule by @prototux in https://github.com/prototux/AARE/pull/264
* Home actions: smart-home buttons and values on the car screen (MQTT and HTTP) by @prototux in https://github.com/prototux/AARE/pull/267
* Car Bluetooth: optional automatic pairing for calls through Shizuku by @prototux in https://github.com/prototux/AARE/pull/255
* Input: touchpad navigation, input feedback, key metastate and long press by @prototux in https://github.com/prototux/AARE/pull/230
* Location: optional background location, for navigation with the phone locked by @prototux in https://github.com/prototux/AARE/pull/351
* Bluetooth: ask for the first listed pairing method again, even unavailable by @prototux in https://github.com/prototux/AARE/pull/352
* Standalone apps: choose per app what it may do while driving by @prototux in https://github.com/prototux/AARE/pull/246
* Export and import settings as a JSON file by @prototux in https://github.com/prototux/AARE/pull/222, ported from [@HyperCriSiS](https://github.com/HyperCriSiS)'s fork
* Split screen on the car screen by @prototux in https://github.com/prototux/AARE/pull/243, ported from [@HyperCriSiS](https://github.com/HyperCriSiS)'s fork
* Car screen: a check that every control works with the knob by @prototux in https://github.com/prototux/AARE/pull/345
* Translations: the 39 new strings in all 19 languages by @prototux in https://github.com/prototux/AARE/pull/354
* Credits: the 1.6.0 contributors and reporters by @prototux in https://github.com/prototux/AARE/pull/355
* Voice button: a second press stops the assistant by @prototux in https://github.com/prototux/AARE/pull/356
* Assistant bar: a big red stop button that really stops the assistant by @prototux in https://github.com/prototux/AARE/pull/357
* Assistant: the voice button turns into Stop while the assistant is on by @prototux in https://github.com/prototux/AARE/pull/358
* Car settings: long lists as a select, not a row of pills by @prototux in https://github.com/prototux/AARE/pull/359
* USB: a head unit's fresh link replaces a retry it already gave up by @HyperCriSiS in https://github.com/prototux/AARE/pull/276
* Android 6 and 7: minSdk 23, with a notice about what's limited by @prototux in https://github.com/prototux/AARE/pull/372
* Car audio: music and navigation voice apart with root alone by @prototux in https://github.com/prototux/AARE/pull/376
* Desktop head unit: fix the flaky bye-bye in the loopback test by @prototux in https://github.com/prototux/AARE/pull/373
* Touchpad navigation: follow a sensitivity update during the session by @prototux in https://github.com/prototux/AARE/pull/374
* Split screen: let the knob and D-pad move the divider (carAdjustable) by @prototux in https://github.com/prototux/AARE/pull/375
* Credits: #276 and the idea behind Android 6 and 7 support by @prototux in https://github.com/prototux/AARE/pull/377
* Translations: the 9 strings added for 1.6.0 by @prototux in https://github.com/prototux/AARE/pull/378
* Style lists: a dot in each style's colors by @HyperCriSiS in https://github.com/prototux/AARE/pull/361
* Rail: the space between its apps by @HyperCriSiS in https://github.com/prototux/AARE/pull/364

## New Contributors
* @jhahvhi made their first contribution in https://github.com/prototux/AARE/pull/272
* @HyperCriSiS made their first contribution in https://github.com/prototux/AARE/pull/308
* @Charlie284 made their first contribution in https://github.com/prototux/AARE/pull/335
* @PCCV made their first contribution in https://github.com/prototux/AARE/pull/342

**Full Changelog**: https://github.com/prototux/AARE/compare/v1.5.0...v1.6.0

## Thanks

Thanks to [@HyperCriSiS](https://github.com/HyperCriSiS): #222, #237, #242, #243, #245, #247 and #248 port features from his fork (settings backup, the rail's own apps and compact size, the calendar agenda, split screen, video from media apps, the assistant on the car screen and its car links), along with his own #276, #277, #301, #306, #308, #361 and #364.

Thanks to [@l0rdg3x](https://github.com/l0rdg3x), [@filipeniquini](https://github.com/filipeniquini), [@jhahvhi](https://github.com/jhahvhi), [@PCCV](https://github.com/PCCV) and [@Charlie284](https://github.com/Charlie284) for their fixes, to [@Pirrotto](https://github.com/Pirrotto) (navigation with the phone locked, #329), [@JVKeller](https://github.com/JVKeller) (the knob/D-pad check, #320) and [@burtshulman](https://github.com/burtshulman) (Android 6 and 7, #314) for the ideas, and to everyone who reported their car: 16 more cars are in the [compatibility list](https://github.com/prototux/AARE#tested-on-real-head-units).

### Unreleased upstream (after 1.6.0, up to `04030d19`)

- README: the 2019 Ford F-150 from discussion #333 (#435)
- README: eight more cars, and the 1.7.0 credits so far (#431)
- Steadier car apps: a crash-retry limit, the map surface handed back, photo tiles (#305)
- Wireless: throttle SDP refreshes, and take the answer in the manifest receiver (#288)
- Car apps: restart OsmAnd's and TomTom's session when the map changes size (#430)
- Car keys: a hold the car opens as a long press ends without an up (#429)
- Session: take a service discovery response sent in the clear after TLS (#428)
- Settings backup: every setting needs a backup decision (#419)
- Location: off after the car also when it was on before, as an option (#416)
- Messages: no driving auto-reply from an app muted for the car (#417)
- Car audio: the new page, the new defaults and the car's screen-capture notice (#412)
- Car audio: the session publishes each method's state, and refusals are remembered (#411)
- Car audio: root before Shizuku, and a method can be forced (#410)
- Car microphone for phone apps: through root as well as Shizuku (#409)
- Root: one permission for the whole app, with its own switch (#408)
- Root car audio: the helper serves the same binder as Shizuku's (#403)
- Root helpers: hand the binder back behind a one-time token (#402)
- README: the Discord server (#405)
- F-Droid: store listing, the version in the build file, notes for the submitter (#404)
- Build: no built-in phone certificate, and a switch for the update check (#401)
- Car audio: the car's audio focus in its own class (#400)
- Car audio: tests for the pump that feeds the car (#399)
- Car audio: one capture order for the session and the settings screen (#398)
- Docs: plan for the car audio overhaul, Magisk module deprecated (#397)
- Wireless: end the attempt when the head unit restarts its setup mid-dial (#395)
- Wireless: say when the phone's VPN keeps AARE off the car's Wi-Fi (#394)
- Root audio helper: prepare a main Looper before building the system context (#393)
- Touchscreen calibration (#172)
- Cockpit: a car app for the OBD2 adapter (dashboard, trip, history, track) and a Car card (#328)
- Car data: read an OBD2 adapter (ELM327 over Bluetooth), opt-in and read only (#327)
- Switch the phone's location with the car (#307)
- Car themes: Frosted glass and Dark glass (#362)
- Developer mode: keep AARE's log in files, with a privacy filter (#184)
- Messages: which apps' messages show in the car (#309)
- Car audio: full volume to the car, as a setting (off by default) (#390)
- Car audio: pause while an app records, as a setting (off by default) (#389)
- Car audio: music back after a call, as a setting (off by default) (#388)
- Phone microphone: a read error ends the loop (#387)
- Voice reply: two comments still said "only on Send" (#391)
- README: four more cars, and the RAV4 and Polo updates (#386)
- Notifications: a tap on a message opens its app (#367)
- Split screen: car apps in the second pane (#360)
- Quirks: send the video headers only once (#385)
- Reply by voice from the car screen (opt-in) (#353)
- Phone apps through Shizuku: start, take touches and show their keyboard (#363)
- Apps: the rail and the app order are sorted by dragging (#284)
- Car rail: launched phone apps can be put on it (#304)
- Settings backup: add the 1.6.0 settings to the export list (#370)
- Launched apps: an empty display shows nothing, not the phone's screen (#369)
- Media video: Back returns to the player (#368)
- Verbose log: how the car takes the video (#366)
- Connection log: less private data (#365)
