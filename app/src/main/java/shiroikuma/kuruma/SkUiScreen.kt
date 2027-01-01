package shiroikuma.kuruma

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.VpnLock
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ImportExport
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SmartButton
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WebAsset
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.launch
import net.prototux.aare.BuildConfig
import net.prototux.aare.R
import shiroikuma.kuruma.automation.AutomationAuth

/**
 * A section of the page: its title, icon and colour sit together, so that a heading and its chip
 * cannot drift apart. The colour is one of the seven section-icon roles, by what the section is.
 */
private class PageSection(val key: String, val title: Int, val icon: ImageVector, val tint: SkRole, val preview: (@Composable () -> Unit)? = null, val content: @Composable () -> Unit)

/**
 * The sections in the stored order. One this build has gained goes to the end of a stored order,
 * except "App language", which goes first: nothing has dragged it anywhere yet.
 */
private fun ordered(sections: List<PageSection>, stored: List<String>): List<PageSection> {
    if (stored.isEmpty()) return sections
    val byKey = sections.associateBy { it.key }
    val known = stored.mapNotNull { byKey[it] }
    val (language, rest) = sections.filter { it !in known }.partition { it.key == "language" }
    return language + known + rest
}

/**
 * 白い熊 車 UI: the one page that holds every setting the fork adds. A folding accordion under a
 * draggable chip index; every section starts folded.
 */
@Composable
fun SkUiScreen(onBack: () -> Unit, onAppSettings: () -> Unit, onImported: () -> Unit = {}, onClockCards: () -> Unit = {}) {
    val context = LocalContext.current
    SkUi.init(context)
    BackHandler(onBack = onBack)
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val headerTops = remember { androidx.compose.runtime.mutableStateMapOf<String, Int>() }
    var listTop by remember { mutableStateOf(0) }

    // The default order: no two neighbours share a colour.
    val sections = listOf(
        PageSection("language", R.string.sk_ui_sec_language, Icons.Rounded.Language, SkRole.SEC_WORDS) { LanguageSection() },
        PageSection("foundation", R.string.sk_ui_sec_foundation, Icons.Rounded.Palette, SkRole.SEC_BASE, preview = { FoundationPreview() }) { GroupSection(SkGroup.FOUNDATION) },
        PageSection("buttons", R.string.sk_ui_sec_buttons, Icons.Rounded.SmartButton, SkRole.SEC_CONTROLS, preview = { ButtonsPreview() }) { GroupSection(SkGroup.BUTTONS) },
        PageSection("text", R.string.sk_ui_sec_text, Icons.Rounded.TextFields, SkRole.SEC_WORDS, preview = { TextPreview() }) {
            GroupSection(SkGroup.TEXT, listOf(SkFont.PHONE_TEXT, SkFont.PHONE_HEADING))
        },
        PageSection("switches", R.string.sk_ui_sec_switches, Icons.Rounded.ToggleOn, SkRole.SEC_CONTROLS, preview = { SwitchesPreview() }) { GroupSection(SkGroup.SWITCHES) },
        PageSection("dialogs", R.string.sk_ui_sec_dialogs, Icons.Rounded.WebAsset, SkRole.SEC_REACH, preview = { DialogPreview() }) { GroupSection(SkGroup.DIALOGS) },
        PageSection("lists", R.string.sk_ui_sec_lists, Icons.AutoMirrored.Rounded.ViewList, SkRole.SEC_FRAME, preview = { ListsPreview() }) { GroupSection(SkGroup.LISTS) },
        PageSection("menus", R.string.sk_ui_sec_menus, Icons.Rounded.Menu, SkRole.SEC_REACH, preview = { MenuPreview() }) { GroupSection(SkGroup.MENUS) },
        PageSection("filters", R.string.sk_ui_sec_filters, Icons.Rounded.FilterList, SkRole.SEC_CONTROLS, preview = { SkFiltersPreview() }) { GroupSection(SkGroup.FILTERS) },
        PageSection("files", R.string.sk_ui_sec_files, Icons.Rounded.Folder, SkRole.SEC_REACH) { FilesSection() },
        PageSection("car", R.string.sk_ui_sec_car, Icons.Rounded.DirectionsCar, SkRole.SEC_FRAME, preview = { CarPreview() }) {
            CarThemeRows(onClockCards)
            GroupSection(SkGroup.CAR, listOf(SkFont.CAR_TEXT, SkFont.CAR_CLOCK))
        },
        PageSection("dashboard", R.string.sk_ui_sec_dashboard, Icons.Rounded.Dashboard, SkRole.SEC_FRAME, preview = { SkDashPreview() }) { SkDashSection() },
        PageSection("car_keys", R.string.sk_ui_sec_car_keys, Icons.Rounded.TouchApp, SkRole.SEC_REACH) { SkCarKeysSection() },
        PageSection("section_icons", R.string.sk_ui_sec_section_icons, Icons.Rounded.Category, SkRole.SEC_BASE, preview = { SectionIconsPreview() }) { GroupSection(SkGroup.SECTION_ICONS) },
        // A finished export or import closes the page with its panel; an import has the app's cards read again.
        PageSection("backup", R.string.sk_ui_sec_backup, Icons.Rounded.ImportExport, SkRole.SEC_REACH) { BackupSection { imported -> if (imported) onImported(); onBack() } },
        PageSection("maintenance", R.string.sk_ui_sec_maintenance, Icons.Rounded.Build, SkRole.SEC_WARN) { MaintenanceSection() },
    )
    val inOrder = ordered(sections, SkUi.sectionOrder)

    Column(Modifier.fillMaxSize().background(SkUi.color(SkRole.GROUND)).systemBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.common_back), tint = SkUi.color(SkRole.ICON_BUTTON),
                modifier = Modifier.clip(CircleShape).clickable(onClick = onBack).padding(10.dp).size(24.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.sk_ui_title), color = SkUi.color(SkRole.TEXT_HEADING), fontSize = (SkUi.size(SkSize.HEADING_SIZE) + 2).sp,
                fontWeight = FontWeight(SkUi.size(SkSize.HEADING_WEIGHT)))
        }
        // The preview of the open section being worked in stays above the rows, so that every
        // drag of a slider is seen at once. The handle on the line under it sets how much of the screen it takes.
        val screen = with(LocalDensity.current) { androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp.roundToPx() }
        val shown = inOrder.filter { it.preview != null && it.key in SkUi.openSections && headerTops[it.key] != null }
        fun top(s: PageSection) = listTop + (headerTops[s.key] ?: 0) - scroll.value
        fun bottom(s: PageSection) = inOrder.getOrNull(inOrder.indexOf(s) + 1)?.let { n -> headerTops[n.key]?.let { listTop + it - scroll.value } } ?: Int.MAX_VALUE
        // While the handle is dragged: whose preview it is, and its height, px.
        var pulled by remember { mutableStateOf<Pair<String, Int>?>(null) }
        val pinned = pulled?.let { p -> shown.firstOrNull { it.key == p.first } } ?: shown.lastOrNull { top(it) <= screen / 3 && bottom(it) > 0 } ?: shown.firstOrNull { top(it) in 0..(screen * 3 / 4) }
        if (pinned != null) {
            // One pane and one handle for all sections, only what they show changes: keyed by the section, the
            // swap from one open section to another left a second handle and drew nothing of the rows (+005).
            val paneScroll = remember(pinned.key) { androidx.compose.foundation.ScrollState(0) }
            var paneHeight by remember { mutableStateOf(0) }
            val most = pulled?.second ?: (screen * (SkUi.previewHeights[pinned.key] ?: skPreviewDefault(pinned.key)) / 100)
            Column(Modifier.fillMaxWidth().heightIn(max = with(LocalDensity.current) { most.toDp() }).onSizeChanged { paneHeight = it.height }.verticalScroll(paneScroll)
                .padding(horizontal = SK_EDGE, vertical = 4.dp)) {
                // The dashboard's preview folds: in the car the dashboard itself is the preview. The heading carries the fold's mark.
                val folds = pinned.key == "dashboard"
                val folded = folds && SkDash.value.folded
                Row(
                    (if (folds) Modifier.clip(skPillShape()).clickable { SkDash.store(SkDash.value.copy(folded = !folded)) } else Modifier).padding(bottom = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (folds) Icon(if (folded) Icons.AutoMirrored.Rounded.KeyboardArrowRight else Icons.Rounded.KeyboardArrowDown,
                        stringResource(if (folded) R.string.sk_ui_section_folded else R.string.sk_ui_section_open), tint = SkUi.color(SkRole.TEXT_HEADING), modifier = Modifier.size(22.dp))
                    Text(stringResource(pinned.title) + (if (folds) ": “${SkDash.edited.name}”" else " — " + stringResource(R.string.sk_ui_sub_preview)), color = SkUi.color(if (folds) SkRole.TEXT_HEADING else SkRole.TEXT_NOTE),
                        fontSize = if (folds) labelSp() else noteSp(), fontWeight = if (folds) FontWeight.Bold else null)
                }
                if (!folded) pinned.preview?.invoke()
            }
            if (pinned.key == "dashboard" && SkDash.value.folded) SkDivider()
            else {
                val from = remember { intArrayOf(0) }
                SkSplitter(
                    onStart = { from[0] = paneHeight; pulled = pinned.key to paneHeight },
                    onDrag = { by ->
                        val content = paneHeight + paneScroll.maxValue
                        val top = minOf(content, screen * SK_PREVIEW_MAX / 100)
                        pulled = pinned.key to (from[0] + by.toInt()).coerceIn(minOf(top, screen * SK_PREVIEW_MIN / 100), top)
                    },
                    onEnd = {
                        // A touch that moved nothing changes nothing.
                        pulled?.let { (section, height) -> if (height != from[0]) SkUi.storePreviewHeight(section, skPreviewShare(height, paneHeight + paneScroll.maxValue, screen)) }
                        pulled = null
                    },
                )
            }
        }
        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            // The link to the app's own settings: the first element, the thick pill.
            Box(Modifier.padding(start = SK_EDGE, end = SK_EDGE, top = 2.dp, bottom = 4.dp)) {
                SkPill(stringResource(R.string.sk_ui_app_settings), main = true, opens = true, icon = Icons.Rounded.Settings, iconTint = SkUi.color(SkRole.ICON_VIEW), onClick = onAppSettings)
            }
            ChipIndex(
                sections = inOrder,
                onJump = { k ->
                    SkUi.setSectionOpen(k, true)
                    scope.launch { scroll.animateScrollTo(listTop + (headerTops[k] ?: 0)) }
                },
                onReorder = { SkUi.storeSectionOrder(it) },
            )
            SkDivider(Modifier.padding(top = 4.dp))
            AboutBlock()
            Column(Modifier.onGloballyPositioned { listTop = it.positionInParent().y.toInt() }) {
                inOrder.forEach { section ->
                    key(section.key) {
                        val open = section.key in SkUi.openSections
                        SectionHeader(
                            stringResource(section.title), section.icon, SkUi.color(section.tint), open,
                            Modifier.onGloballyPositioned { headerTops[section.key] = it.positionInParent().y.toInt() },
                        ) { SkUi.setSectionOpen(section.key, !open) }
                        if (open) section.content()
                    }
                }
            }
            Spacer(Modifier.height(SkUi.dp(SkSize.GROUP_SPACING) * 2 + 24.dp))
        }
    }
}

// ---------------------------------------------------------------- the index

/**
 * The index: one small outlined chip per section, each as wide as its icon and label, wrapping.
 * A tap unfolds the section and scrolls to it. A long press lifts the chip into a drag: the chips
 * reorder live under the finger, and the sections follow on drop.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChipIndex(sections: List<PageSection>, onJump: (String) -> Unit, onReorder: (List<String>) -> Unit) {
    val incoming = sections.map { it.key }
    var order by remember { mutableStateOf(incoming) }
    var dragging by remember { mutableStateOf<String?>(null) }
    // All three in root coordinates: the finger, where in the chip it took hold, and the place
    // the lifted chip holds in the grid; the chip is drawn at the finger, away from that place.
    var pointer by remember { mutableStateOf(Offset.Zero) }
    var grab by remember { mutableStateOf(Offset.Zero) }
    var slot by remember { mutableStateOf(Offset.Zero) }
    val bounds = remember { HashMap<String, Rect>() }
    val byKey = sections.associateBy { it.key }
    LaunchedEffect(incoming) { if (dragging == null) order = incoming }

    val textSp = SkUi.size(SkSize.NOTE_SIZE)
    val iconSize = with(LocalDensity.current) { (textSp * 1.25f).sp.toDp() }

    FlowRow(
        Modifier.fillMaxWidth().padding(horizontal = SK_EDGE, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        order.forEach { k ->
            val section = byKey[k] ?: return@forEach
            key(k) {
                val lifted = dragging == k
                // The outer box is the chip's place in the grid and takes the touches; the chip
                // inside it is what floats.
                Box(
                    Modifier.zIndex(if (lifted) 1f else 0f)
                        .onGloballyPositioned {
                            val rect = it.boundsInRoot()
                            bounds[k] = rect
                            if (dragging == k) slot = rect.topLeft
                        }
                        .pointerInput(k) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val held = awaitLongPressOrCancellation(down.id)
                                if (held == null) {
                                    // Let go before the long press: a tap, unless the finger
                                    // wandered off (the page scrolled instead).
                                    val up = currentEvent.changes.firstOrNull { it.id == down.id }
                                    if (up != null && !up.pressed && (up.position - down.position).getDistance() < viewConfiguration.touchSlop) onJump(k)
                                } else {
                                    val place = bounds[k]?.topLeft ?: Offset.Zero
                                    slot = place
                                    grab = held.position
                                    pointer = place + held.position
                                    dragging = k
                                    drag(held.id) { change ->
                                        pointer += change.positionChange()
                                        change.consume()
                                        order = reordered(order, k, pointer, bounds)
                                    }
                                    dragging = null
                                    onReorder(order)
                                }
                            }
                        },
                ) {
                    Row(
                        Modifier.graphicsLayer {
                            if (lifted) {
                                translationX = pointer.x - grab.x - slot.x
                                translationY = pointer.y - grab.y - slot.y
                                scaleX = 1.12f
                                scaleY = 1.12f
                            }
                        }.clip(CircleShape).background(SkUi.color(SkRole.GROUND))
                            .border(if (lifted) 3.dp else 1.25.dp, SkUi.color(SkRole.CHIP_FRAME), CircleShape)
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(section.icon, null, tint = SkUi.color(section.tint), modifier = Modifier.size(iconSize))
                        Spacer(Modifier.width(iconSize / 3))
                        Text(stringResource(section.title), color = SkUi.color(SkRole.CHIP_TEXT), fontSize = textSp.sp, fontWeight = if (lifted) FontWeight.Bold else null, maxLines = 1)
                    }
                }
            }
        }
    }
}

/**
 * Where the dragged chip belongs once the finger is at [at]. It takes the place of the chip under
 * the finger only when the finger has passed that chip's middle or left the dragged chip's own
 * line: without that, two chips of unequal width swap back and forth under a resting finger.
 */
private fun reordered(order: List<String>, key: String, at: Offset, bounds: Map<String, Rect>): List<String> {
    val own = bounds[key] ?: return order
    val target = order.firstOrNull { it != key && bounds[it]?.contains(at) == true } ?: return order
    val from = order.indexOf(key)
    val to = order.indexOf(target)
    val there = bounds.getValue(target)
    val passed = if (to > from) at.y > own.bottom || at.x >= there.center.x else at.y < own.top || at.x <= there.center.x
    if (!passed) return order
    return order.toMutableList().apply { removeAt(from); add(to, key) }
}

// ---------------------------------------------------------------- headings

/**
 * A section's heading: its icon in the section's colour, the title bold and underlined as wide as
 * its words, and › when folded or ⌄ when open. The divider above it stays, folded or open.
 */
@Composable
private fun SectionHeader(title: String, icon: ImageVector?, tint: androidx.compose.ui.graphics.Color, open: Boolean, modifier: Modifier = Modifier, leading: (@Composable () -> Unit)? = null, onClick: () -> Unit) {
    val state = stringResource(if (open) R.string.sk_ui_section_open else R.string.sk_ui_section_folded)
    val size = SkUi.size(SkSize.HEADING_SIZE)
    val ink = SkUi.color(SkRole.TEXT_HEADING)
    Column(modifier.fillMaxWidth()) {
        Spacer(Modifier.height(SkUi.dp(SkSize.GROUP_SPACING)))
        SkDivider()
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onClick).semantics { stateDescription = state }.padding(start = SK_EDGE, end = SK_EDGE, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) leading() else if (icon != null) RowIcon(icon, tint, size)
            // Max, not Min: with Min a Japanese title, which may break after every character, shrinks to one.
            Column(Modifier.width(IntrinsicSize.Max)) {
                Text(title, color = ink, fontSize = size.sp, fontWeight = FontWeight(SkUi.size(SkSize.HEADING_WEIGHT)), maxLines = 1, softWrap = false)
                Box(Modifier.fillMaxWidth().padding(top = 2.dp).height(2.5.dp).background(ink))
            }
            Spacer(Modifier.weight(1f))
            Text(if (open) "⌄" else "›", color = ink, fontSize = size.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ---------------------------------------------------------------- about this app

/**
 * What the app is: a folding block under the index, headed by the app's own icon in its own
 * colours. Not a section: no chip, no place in the order. Read from what is installed and running.
 */
@Composable
private fun AboutBlock() {
    val context = LocalContext.current
    val open = "about" in SkUi.openSections
    val pm = context.packageManager
    val info = remember { runCatching { pm.getPackageInfo(context.packageName, 0) }.getOrNull() }
    val icon = remember { runCatching { pm.getApplicationIcon(context.packageName).toBitmap(96, 96).asImageBitmap() }.getOrNull() }
    val size = SkUi.size(SkSize.HEADING_SIZE)
    val iconDp = with(LocalDensity.current) { maxOf((size * 1.25f).sp.toDp(), 18.dp) }
    SectionHeader(
        stringResource(R.string.app_name), null, SkUi.color(SkRole.TEXT_HEADING), open,
        leading = { if (icon != null) { Image(icon, null, Modifier.size(iconDp)); Spacer(Modifier.width(iconDp / 2)) } },
    ) { SkUi.setSectionOpen("about", !open) }
    if (!open) return

    val stamp = remember { SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT) }
    val versionName = info?.versionName.orEmpty()
    // "<upstream>+<date>.<HH-MM>.g<sha8>+<NNN>": the pin of the upstream commit, taken apart.
    val pin = remember(versionName) { Regex("^(.+?)\\+(\\d{4}-\\d{2}-\\d{2})\\.(\\d{2})-(\\d{2})\\.g([0-9a-f]+)\\+\\d+$").find(versionName) }
    val startedAt = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) System.currentTimeMillis() - (SystemClock.elapsedRealtime() - Process.getStartElapsedRealtime()) else 0L
    }
    val rows = buildList {
        add(R.string.sk_about_package to context.packageName)
        add(R.string.sk_about_version to versionName)
        if (info != null) add(R.string.sk_about_version_code to (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) info.longVersionCode else @Suppress("DEPRECATION") info.versionCode.toLong()).toString())
        add(R.string.sk_about_upstream_version to "AARE ${pin?.groupValues?.get(1) ?: versionName.substringBefore('+')}")
        if (pin != null) add(R.string.sk_about_upstream_commit to stringResource(R.string.sk_about_commit_of, pin.groupValues[5], pin.groupValues[2], "${pin.groupValues[3]}:${pin.groupValues[4]}"))
        add(R.string.sk_about_build to BuildConfig.BUILD_TYPE)
        if (info != null) {
            add(R.string.sk_about_first_installed to stamp.format(Date(info.firstInstallTime)))
            add(R.string.sk_about_this_installed to stamp.format(Date(info.lastUpdateTime)))
        }
        if (startedAt > 0L) {
            val minutes = (System.currentTimeMillis() - startedAt) / 60_000
            add(R.string.sk_about_running_since to stamp.format(Date(startedAt)) + " (" +
                stringResource(R.string.sk_about_running_for, (minutes / 1440).toInt(), ((minutes / 60) % 24).toInt(), (minutes % 60).toInt()) + ")")
        }
        add(R.string.sk_about_author to "白い熊")
        add(R.string.sk_about_based_on to stringResource(R.string.sk_about_based_on_value))
        add(R.string.sk_about_licence to "GPL-3.0-or-later")
    }
    Row(Modifier.padding(start = skIndent(1), end = SK_EDGE, top = 2.dp)) {
        // Two columns: the labels as wide as the widest of them, the values behind, selectable.
        Column(Modifier.width(IntrinsicSize.Max)) {
            rows.forEach { (label, _) -> Text(stringResource(label), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 13.sp, lineHeight = 20.sp, maxLines = 1, softWrap = false) }
        }
        Spacer(Modifier.width(12.dp))
        SelectionContainer {
            Column { rows.forEach { (_, value) -> Text(value, color = SkUi.color(SkRole.TEXT_BODY), fontSize = 14.sp, lineHeight = 20.sp, maxLines = 1, softWrap = false) } }
        }
    }
    val address = stringResource(R.string.sk_about_repository)
    val noBrowser = stringResource(R.string.sk_about_no_browser)
    ActionRow(stringResource(R.string.sk_about_source), Icons.AutoMirrored.Rounded.OpenInNew, description = address, opens = true) {
        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(address)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (_: ActivityNotFoundException) { Toast.makeText(context, noBrowser, Toast.LENGTH_LONG).show() }
    }
}

// ---------------------------------------------------------------- sections

@Composable
private fun LanguageSection() {
    val context = LocalContext.current
    var picking by remember { mutableStateOf(false) }
    val current = SkLanguage.currentName(context) ?: stringResource(R.string.sk_ui_lang_system)
    ActionRow(stringResource(R.string.sk_ui_lang_row, current), Icons.Rounded.Language, SkRole.SEC_WORDS,
        description = stringResource(R.string.sk_ui_lang_note), main = true, opens = true) { picking = true }
    if (picking) SkLanguageDialog { picking = false }
}

/**
 * The rows of one group: its preview first, so that every change below is seen at once, then its
 * fonts, its colours and its measures, each under a sub-heading and one step further in.
 */
@Composable
private fun GroupSection(group: SkGroup, fonts: List<SkFont> = emptyList()) {
    if (fonts.isNotEmpty()) {
        SubHeader(stringResource(R.string.sk_ui_sub_fonts))
        fonts.forEach { FontRow(it) }
    }
    val roles = SkRole.entries.filter { it.group == group }
    if (roles.isNotEmpty()) {
        SubHeader(stringResource(R.string.sk_ui_sub_colours))
        roles.forEach { ColorRow(it) }
    }
    val sizes = SkSize.entries.filter { it.group == group }
    if (sizes.isNotEmpty()) {
        SubHeader(stringResource(R.string.sk_ui_sub_measures))
        sizes.forEach { if (it != SkSize.CAR_SIDE_WIDTH || !SkDash.on) SliderRow(it) }
    }
}

/** The file dialog: whether the app may see all files, which it needs for it, the tag list of its search, and its colours. */
@Composable
private fun FilesSection() {
    val context = LocalContext.current
    var allowed by remember { mutableStateOf(SkFiles.allowed) }
    val page = rememberAccessPage { allowed = it; if (it) SkUi.storeFilesRefused(false) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { allowed = SkFiles.allowed }
    if (SkFiles.askable) ActionRow(stringResource(R.string.sk_files_access), Icons.Rounded.Folder, SkRole.FILE_DIRECTORY,
        description = stringResource(if (allowed) R.string.sk_files_access_on else R.string.sk_files_access_off), descriptionWarns = !allowed, opens = true) { page(context) }
    // The tag list that all apps share: it lets the search find a tag by its other words.
    val list = SkTagStore.path
    val choose = rememberFileChoice(SkFileKind.ORG, start = { list.takeIf { it.isNotEmpty() }?.let { java.io.File(it).parentFile }?.let { Uri.fromFile(it) } }) { picked ->
        val file = SkFiles.directory(picked)
        if (file != null) SkTagStore.store(context, file.path) else Toast.makeText(context, R.string.sk_tag_list_not_here, Toast.LENGTH_LONG).show()
    }
    ActionRow(stringResource(R.string.sk_tag_list), Icons.Rounded.Sell, SkRole.SEARCH_TAGS, description = list.ifEmpty { stringResource(R.string.sk_tag_list_none) }, opens = true) { choose() }
    if (list.isNotEmpty()) ActionRow(stringResource(R.string.sk_tag_list_clear), Icons.Rounded.Close) { SkTagStore.store(context, "") }
    RowNote(stringResource(R.string.sk_tag_list_note))
    GroupSection(SkGroup.FILES)
}

/** Which theme the car screen is drawn in: the roles of the "Car screen" section apply to the fork's own only. */
@Composable
private fun CarThemeRows(onClockCards: () -> Unit) {
    val context = LocalContext.current
    val settings = remember { net.prototux.aare.Settings(context) }
    var themeId by remember { mutableStateOf(settings.carThemeId) }
    val ours = themeId == Sk.CAR_THEME_ID
    ToggleRow(
        stringResource(R.string.sk_ui_car_theme_toggle), ours,
        description = stringResource(if (ours) R.string.sk_ui_car_theme_on else R.string.sk_ui_car_theme_off),
        icon = Icons.Rounded.DirectionsCar,
    ) { on ->
        themeId = if (on) Sk.CAR_THEME_ID else "aare"
        settings.carThemeId = themeId
    }
    ToggleRow(
        stringResource(R.string.sk_ui_whole_screen), SkUi.wholeScreen,
        description = stringResource(R.string.sk_ui_whole_screen_note), icon = Icons.Rounded.Fullscreen, tint = SkRole.SEC_FRAME,
    ) { SkUi.storeWholeScreen(it) }
    ToggleRow(
        stringResource(R.string.sk_ui_car_mic), SkUi.micButton,
        description = stringResource(R.string.sk_ui_car_mic_note), icon = Icons.Rounded.Mic, tint = SkRole.ICON_CALL,
    ) { SkUi.storeMicButton(it) }
    ToggleRow(
        stringResource(R.string.sk_ui_car_bell), SkUi.barBell,
        description = stringResource(R.string.sk_ui_car_bell_note), icon = Icons.Rounded.Notifications, tint = SkRole.ICON_VIEW,
    ) { SkUi.storeBarBell(it) }
    ToggleRow(
        stringResource(R.string.sk_ui_bar_home), SkUi.barOnHome,
        description = stringResource(R.string.sk_ui_bar_home_note), icon = Icons.Rounded.Dashboard, tint = SkRole.SEC_FRAME,
    ) { SkUi.storeBarOnHome(it) }
    ToggleRow(
        stringResource(R.string.sk_ui_car_link), SkUi.carLink,
        description = stringResource(R.string.sk_ui_car_link_note), icon = Icons.Rounded.VpnLock, tint = SkRole.ICON_CALL,
    ) { SkUi.storeCarLink(it) }
    ActionRow(stringResource(R.string.setup_preview_car_screen), Icons.Rounded.DirectionsCar, description = stringResource(R.string.sk_ui_car_preview_note), opens = true) {
        context.startActivity(Intent(context, net.prototux.aare.ui.CarPreviewActivity::class.java))
    }
    // The clock card: the kanji clock and its font; its forms are chosen from pictures on upstream's page of the clock styles.
    SubHeader(stringResource(R.string.sk_ui_kanji))
    // With our layouts each has its own clock, chosen in the section “Dashboard”.
    if (SkDash.on) RowNote(stringResource(R.string.sk_ui_kanji_by_layout), level = 2)
    else ToggleRow(
        stringResource(R.string.sk_ui_kanji_clock), SkUi.kanjiClock, level = 2,
        description = stringResource(R.string.sk_ui_kanji_clock_note), icon = Icons.Rounded.Schedule, tint = SkRole.ICON_CONTACT,
    ) { SkUi.storeKanjiClock(it) }
    FontRow(SkFont.CAR_KANJI)
    RowNote(stringResource(R.string.sk_ui_kanji_font_note), level = 2)
    ActionRow(stringResource(R.string.faces_page_title), Icons.Rounded.Schedule, SkRole.ICON_CONTACT, description = stringResource(R.string.sk_ui_kanji_faces_note), level = 2, opens = true, onClick = onClockCards)
    // 24-hour time, place by place; off, the phone's setting decides.
    SubHeader(stringResource(R.string.sk_ui_clock24))
    RowNote(stringResource(R.string.sk_ui_clock24_note))
    listOf(
        SkClockPlace.BAR to R.string.sk_ui_clock24_bar, SkClockPlace.CARD to R.string.sk_ui_clock24_card,
        SkClockPlace.ARRIVAL to R.string.sk_ui_clock24_arrival, SkClockPlace.FACES to R.string.sk_ui_clock24_faces,
    ).forEach { (place, label) ->
        ToggleRow(stringResource(label), SkUi.clock24(place), level = 2, icon = Icons.Rounded.Schedule, tint = SkRole.ICON_CONTACT) { SkUi.storeClock24(place, it) }
    }
}

/**
 * The automation of the sister apps, under the rows of Export / Import: the master switch (on),
 * "Use authorization token?" (off), the token while it is asked for, and all files access, which
 * the batch's own directory needs, in the warning's red until it is granted.
 */
@Composable
private fun AutomationRows() {
    val context = LocalContext.current
    var enabled by remember { mutableStateOf(AutomationAuth.enabled(context)) }
    var useToken by remember { mutableStateOf(AutomationAuth.requireToken(context)) }
    var token by remember { mutableStateOf(if (useToken) AutomationAuth.token(context) else "") }
    var resumed by remember { mutableStateOf(0) }
    val owner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(owner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, e -> if (e == androidx.lifecycle.Lifecycle.Event.ON_RESUME) resumed++ }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    SubHeader(stringResource(R.string.sk_automation_title))
    ToggleRow(stringResource(R.string.sk_automation_enabled), enabled, description = stringResource(R.string.sk_automation_enabled_note), level = 2,
        icon = Icons.Rounded.Sync, tint = SkRole.ICON_CALL) { AutomationAuth.setEnabled(context, it); enabled = it }
    ToggleRow(stringResource(R.string.sk_automation_use_token), useToken,
        description = stringResource(if (useToken) R.string.sk_automation_use_token_on_note else R.string.sk_automation_use_token_off_note), level = 2,
        icon = Icons.Rounded.Key, tint = SkRole.ICON_CONTACT) {
        AutomationAuth.setRequireToken(context, it); useToken = it
        if (it) token = AutomationAuth.token(context)
    }
    if (useToken) {
        ActionRow(AutomationAuth.abbreviated(token), Icons.Rounded.ContentCopy, SkRole.ICON_SHARE, description = stringResource(R.string.sk_automation_token_note), level = 2) {
            context.getSystemService(android.content.ClipboardManager::class.java)?.setPrimaryClip(android.content.ClipData.newPlainText("token", token))
            Toast.makeText(context, R.string.sk_automation_token_copied, Toast.LENGTH_SHORT).show()
        }
        ActionRow(stringResource(R.string.sk_automation_token_regenerate), Icons.Rounded.RestartAlt, description = stringResource(R.string.sk_automation_token_regenerate_note), level = 2, destructive = true) {
            token = AutomationAuth.regenerate(context)
            Toast.makeText(context, R.string.sk_automation_token_regenerated, Toast.LENGTH_SHORT).show()
        }
    }
    if (Build.VERSION.SDK_INT >= 30) {
        val granted = remember(resumed) { android.os.Environment.isExternalStorageManager() }
        ActionRow(
            stringResource(R.string.sk_automation_storage), Icons.Rounded.CreateNewFolder, SkRole.ICON_VIEW,
            description = stringResource(if (granted) R.string.sk_automation_storage_granted else R.string.sk_automation_storage_missing),
            descriptionWarns = !granted, level = 2, opens = true,
        ) {
            val app = Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:" + context.packageName))
            try { context.startActivity(app) } catch (_: ActivityNotFoundException) {
                runCatching { context.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)) }
            }
        }
    }
}

/**
 * Export / Import: the backup directory, in the warning's red until one is set, the newest backup
 * there, and the pill that opens the panel.
 */
@Composable
private fun BackupSection(onFinished: (imported: Boolean) -> Unit) {
    var panel by remember { mutableStateOf(false) }
    val pickDirectory = rememberDirectoryPicker()
    val newest = newestBackup(if (panel) 1 else 0)
    RowNote(stringResource(R.string.sk_backup_intro))
    DirectoryBox(Modifier.padding(start = skIndent(1), end = SK_EDGE, top = 2.dp, bottom = 2.dp), onPick = pickDirectory)
    NewestBackupNote(newest, Modifier.padding(start = skIndent(1), end = SK_EDGE, bottom = 2.dp))
    ActionRow(stringResource(R.string.sk_backup_open), Icons.Rounded.ImportExport, SkRole.ICON_SHARE, main = true, opens = true) { panel = true }
    AutomationRows()
    if (panel) SkBackupPanel(onDismiss = { panel = false }, onFinished = { imported -> panel = false; onFinished(imported) })
}

@Composable
private fun MaintenanceSection() {
    var confirm by remember { mutableStateOf(0) }
    ActionRow(stringResource(R.string.sk_ui_reset_order), Icons.Rounded.RestartAlt, SkRole.ICON_CALL, description = stringResource(R.string.sk_ui_reset_order_note)) { SkUi.resetSectionOrder() }
    ActionRow(stringResource(R.string.sk_ui_reset_filter_order), Icons.Rounded.RestartAlt, SkRole.ICON_CALL, description = stringResource(R.string.sk_ui_reset_filter_order_note)) { SkUi.resetFilterLayout() }
    ActionRow(stringResource(R.string.sk_ui_reset_colours), Icons.Rounded.RestartAlt, description = stringResource(R.string.sk_ui_reset_colours_note), destructive = true) { confirm = 1 }
    ActionRow(stringResource(R.string.sk_ui_reset_all), Icons.Rounded.DeleteForever, description = stringResource(R.string.sk_ui_reset_all_note), destructive = true) { confirm = 2 }
    if (confirm != 0) {
        val all = confirm == 2
        SkDialog(
            onDismiss = { confirm = 0 },
            title = stringResource(if (all) R.string.sk_ui_reset_all else R.string.sk_ui_reset_colours),
            icon = Icons.Rounded.RestartAlt, iconTint = SkUi.color(SkRole.PILL_DESTRUCTIVE),
            buttons = {
                SkPill(stringResource(R.string.common_cancel)) { confirm = 0 }
                SkPill(stringResource(R.string.sk_ui_reset_confirm), main = true, destructive = true) {
                    if (all) SkUi.resetEverything() else SkUi.resetAllColors()
                    confirm = 0
                }
            },
        ) { Text(stringResource(if (all) R.string.sk_ui_reset_all_ask else R.string.sk_ui_reset_colours_ask)) }
    }
}
