package shiroikuma.kuruma

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import net.prototux.aare.R
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt

/*
 * The one look of every list that is narrowed — the black-yellow skill, “Filters” (settled
 * 2026-12-15), ported from 白い熊 自由作業盤's FilterHead. First used on the Apps page's app list
 * (白い熊, 2026-12-17: “Go.”).
 *
 * From the top: [SkFilterSearchField] (the count “found / total” inside it, a small ✕ that clears
 * every filter while one is on); [SkFilterShareBar] (a tap chooses a state, a tap on the chosen one
 * goes back to “All”, held it shows the state's name and count); [SkFilterRow] (only what is on, as
 * tokens with ✕, or the pinned filters as thin chips; the fold button with the number of things that
 * are on); [SkFilterFoldUnder], in place under the row, one line per group, “All” / “Less”, “Clear”,
 * open until folded. Filtering is live: there is no Apply.
 *
 * Dragging ([SkFilterHeadState]): held and carried, a chip moves; held and let go, it says what it
 * does. In the fold-under a chip moves only within its own group, group lines move by their heading;
 * carried up into the row, a filter is pinned, carried back down, unpinned. Fixed: “All” first,
 * “Sort by” last. Order and pins per screen in the UI page's store ([SkFilterLayout]), so they travel
 * in its export. Measures and colours are the UI page's section “Filters”.
 */

/** One filter: a chip in the fold-under, a token in the row when it is on. */
data class SkFilterItem(
    val key: String,
    val label: String,
    val color: Color,
    val icon: ImageVector? = null,
    val count: Int? = null,
    val on: Boolean = false,
    /** “All”: stays first in its group, cannot be pinned. */
    val fixed: Boolean = false,
    /** What it does, in a sentence — said when it is held and let go. */
    val note: String? = null,
    val onToggle: () -> Unit,
)

/** One line of the fold-under: a heading in the group's colour, then its chips. */
data class SkFilterGroup(val key: String, val name: String, val color: Color, val icon: ImageVector, val items: List<SkFilterItem>)

/** One exclusive state, a segment of the share bar. */
data class SkFilterState(val key: String, val label: String, val color: Color, val icon: ImageVector, val count: Int)

/**
 * The order of a head's groups and chips, and its pins, per screen, in [SkUi.filterLayout]:
 * `{"<screen>": {"g": [group keys], "i": {"<group>": [item keys]}, "p": [pinned item keys]}}`.
 * Keys that no longer exist are ignored, new ones follow in their built-in order.
 */
object SkFilterLayout {
    /** The key of the group that always stays last. */
    const val LAST_GROUP = "sort"

    data class Screen(val groups: List<String> = emptyList(), val items: Map<String, List<String>> = emptyMap(), val pins: List<String> = emptyList())

    private fun list(a: JSONArray?): List<String> = if (a == null) emptyList() else List(a.length()) { a.optString(it) }.filter { it.isNotEmpty() }

    fun read(encoded: String, screen: String): Screen = runCatching {
        if (encoded.isBlank()) return Screen()
        val o = JSONObject(encoded).optJSONObject(screen) ?: return Screen()
        val i = o.optJSONObject("i")
        val items = i?.keys()?.asSequence()?.associateWith { list(i.optJSONArray(it)) }.orEmpty()
        Screen(list(o.optJSONArray("g")), items, list(o.optJSONArray("p")))
    }.getOrDefault(Screen())

    fun write(encoded: String, screen: String, layout: Screen): String {
        val root = runCatching { JSONObject(encoded) }.getOrDefault(JSONObject())
        val i = JSONObject().apply { layout.items.forEach { (k, v) -> put(k, JSONArray(v)) } }
        root.put(screen, JSONObject().put("g", JSONArray(layout.groups)).put("i", i).put("p", JSONArray(layout.pins)))
        return root.toString()
    }

    /** [items] in the stored [order]: known ones first as stored, the rest in their own order. */
    fun <T> arrange(items: List<T>, order: List<String>, key: (T) -> String, fixedFirst: (T) -> Boolean = { false }, fixedLast: (T) -> Boolean = { false }): List<T> {
        val byKey = items.associateBy(key)
        val head = items.filter(fixedFirst)
        val tail = items.filter(fixedLast)
        val free = items.filter { !fixedFirst(it) && !fixedLast(it) }
        val stored = order.mapNotNull { byKey[it] }.filter { it in free }.distinct()
        return head + stored + free.filter { it !in stored } + tail
    }

    /** [list] with [key] moved to [index] (counted in the list without it). */
    fun moved(list: List<String>, key: String, index: Int): List<String> {
        val rest = list.filter { it != key }
        val at = index.coerceIn(0, rest.size)
        return rest.subList(0, at) + key + rest.subList(at, rest.size)
    }
}

/** The measures of the head, from the UI page. */
private class Measures {
    val thick: Dp = SkUi.dp(SkSize.FILTER_FRAME_ON)
    val thin: Dp = SkUi.dp(SkSize.FILTER_FRAME_OFF)
    val glow: Float = SkUi.size(SkSize.FILTER_GLOW) / 100f
    val bar: Dp = SkUi.dp(SkSize.FILTER_BAR)
    val barChosen: Dp = SkUi.dp(SkSize.FILTER_BAR_CHOSEN)
    val dim: Float = SkUi.size(SkSize.FILTER_DIM) / 100f
    val badge: Dp = SkUi.dp(SkSize.FILTER_BADGE)
    val chip: Dp = SkUi.dp(SkSize.FILTER_CHIP)
    val panel: Dp = SkUi.dp(SkSize.FILTER_PANEL_RADIUS)
}

@Composable
private fun measures(): Measures {
    val revision = SkUi.revision
    return remember(revision) { Measures() }
}

/** The soft light round something chosen: three strokes, fading outwards. */
private fun Modifier.glow(color: Color, on: Boolean, corner: Dp, strength: Float): Modifier = if (!on || strength <= 0f) this else drawBehind {
    val r = corner.toPx()
    for ((i, alpha) in listOf(0.30f, 0.16f, 0.07f).withIndex()) {
        val grow = (i + 1) * 2.5.dp.toPx()
        drawRoundRect(
            color = color.copy(alpha = (alpha * strength).coerceIn(0f, 1f)),
            topLeft = Offset(-grow, -grow),
            size = Size(size.width + 2 * grow, size.height + 2 * grow),
            cornerRadius = CornerRadius(r + grow, r + grow),
            style = Stroke(width = 2.5.dp.toPx()),
        )
    }
}

private fun dim(color: Color, factor: Float) = Color(color.red * factor, color.green * factor, color.blue * factor, color.alpha)

private const val ZONE_ROW = "\u0000row"
private const val ZONE_HEADING = "\u0000heading"

/** A head's state: the fold-under, the layout, and a drag in progress. */
class SkFilterHeadState internal constructor(val screen: String) {
    var open by mutableStateOf(SkUi.filterFlag("open", screen))
        private set
    var wide by mutableStateOf(SkUi.filterFlag("wide", screen))
        private set

    fun toggle() { open = !open; SkUi.storeFilterFlag("open", screen, open) }
    fun setWideTo(value: Boolean) { wide = value; SkUi.storeFilterFlag("wide", screen, value) }

    internal var layout by mutableStateOf(SkFilterLayout.read(SkUi.filterLayout, screen))

    internal var dragKey by mutableStateOf<String?>(null)
    internal var dragZone by mutableStateOf<String?>(null)
    internal var pointer by mutableStateOf(Offset.Zero)
    private var startPointer = Offset.Zero
    internal var ghost by mutableStateOf<SkFilterItem?>(null)
    internal var ghostHeading by mutableStateOf<SkFilterGroup?>(null)
    internal val bounds = mutableStateMapOf<String, Rect>()
    internal var rowBounds by mutableStateOf(Rect.Zero)
    internal var help by mutableStateOf<SkFilterItem?>(null)
    internal var helpHeading by mutableStateOf<SkFilterGroup?>(null)
    internal val shownItems = mutableMapOf<String, List<String>>()
    internal var shownGroups: List<String> = emptyList()
    internal val fixedKeys = mutableMapOf<String, Set<String>>()

    internal fun boundsKey(zone: String, key: String) = "$zone|$key"
    private fun isFixed(zone: String, key: String) = key in (fixedKeys[zone] ?: emptySet())

    internal fun start(zone: String, key: String, localOffset: Offset, item: SkFilterItem?, heading: SkFilterGroup?) {
        val b = bounds[boundsKey(zone, key)] ?: return
        dragZone = zone
        dragKey = key
        pointer = b.topLeft + localOffset
        startPointer = pointer
        ghost = item
        ghostHeading = heading
    }

    internal fun move(by: Offset) {
        val key = dragKey ?: return
        val zone = dragZone ?: return
        pointer += by
        when (zone) {
            ZONE_HEADING -> {
                val order = shownGroups.filter { it != SkFilterLayout.LAST_GROUP }
                val others = order.filter { it != key }
                val index = others.count { other -> (bounds[boundsKey(ZONE_HEADING, other)]?.center?.y ?: Float.MAX_VALUE) < pointer.y }
                val next = SkFilterLayout.moved(order, key, index)
                if (next != layout.groups) layout = layout.copy(groups = next)
            }
            ZONE_ROW -> {
                if (!rowBounds.inflate(24f).contains(pointer)) return
                val others = layout.pins.filter { it != key }
                val index = others.count { other -> (bounds[boundsKey(ZONE_ROW, other)]?.center?.x ?: Float.MAX_VALUE) < pointer.x }
                val next = SkFilterLayout.moved(layout.pins, key, index)
                if (next != layout.pins) layout = layout.copy(pins = next)
            }
            else -> {
                // Within its own group only: the others make room under the finger.
                if (rowBounds.contains(pointer)) return
                val order = shownItems[zone] ?: return
                val movable = order.filter { k -> k != key && bounds[boundsKey(zone, k)] != null && !isFixed(zone, k) }
                val index = movable.count { other ->
                    val c = bounds[boundsKey(zone, other)]!!
                    c.bottom < pointer.y || (c.top <= pointer.y && c.center.x < pointer.x)
                }
                val free = order.filter { !isFixed(zone, it) }
                val next = SkFilterLayout.moved(free, key, index)
                if (next != SkFilterLayout.arrange(free, layout.items[zone].orEmpty(), { it })) layout = layout.copy(items = layout.items + (zone to next))
            }
        }
    }

    internal fun end(density: Float) {
        val key = dragKey ?: return
        val zone = dragZone ?: return
        val moved = (pointer - startPointer).getDistance() > 12f * density
        if (!moved) {
            if (zone == ZONE_HEADING) helpHeading = ghostHeading else help = ghost
        } else when (zone) {
            ZONE_ROW -> if (!rowBounds.inflate(24f * density).contains(pointer)) layout = layout.copy(pins = layout.pins - key)
            ZONE_HEADING -> Unit
            else -> if (rowBounds.inflate(12f * density).contains(pointer) && ghost?.fixed != true) {
                val others = layout.pins.filter { it != key }
                val index = others.count { other -> (bounds[boundsKey(ZONE_ROW, other)]?.center?.x ?: Float.MAX_VALUE) < pointer.x }
                layout = layout.copy(pins = SkFilterLayout.moved(layout.pins, key, index))
            }
        }
        dragKey = null; dragZone = null; ghost = null; ghostHeading = null
        if (moved) SkUi.storeFilterLayout(SkFilterLayout.write(SkUi.filterLayout, screen, layout))
    }

    /** A tap on [item]. The chip sees the lifting finger before the drag does: one that was held and never moved says what it does. */
    internal fun tapped(item: SkFilterItem) {
        if (dragKey == null) item.onToggle() else { val held = ghost; cancel(); help = held }
    }

    internal fun cancel() {
        dragKey = null; dragZone = null; ghost = null; ghostHeading = null
        layout = SkFilterLayout.read(SkUi.filterLayout, screen)
    }

    /** Pick up a reset or an import made elsewhere. */
    internal fun reload(encoded: String) {
        if (dragKey == null) layout = SkFilterLayout.read(encoded, screen)
    }

    /** The default pins of the screen, until 白い熊 pins something else. */
    internal var defaultPins: List<String> = emptyList()
    internal val pins: List<String> get() = if (layout == SkFilterLayout.Screen()) defaultPins else layout.pins
}

/** The head's state for [screen]: fold-under, order and pins, drag. [defaultPins]: the chips pinned until something else is. */
@Composable
fun rememberSkFilterHead(screen: String, defaultPins: List<String> = emptyList()): SkFilterHeadState {
    val head = remember(screen) { SkFilterHeadState(screen) }
    head.defaultPins = defaultPins
    val encoded = SkUi.filterLayout
    androidx.compose.runtime.LaunchedEffect(encoded) { head.reload(encoded) }
    return head
}

private fun Modifier.draggableFilter(
    head: SkFilterHeadState, zone: String, key: String, item: SkFilterItem?, heading: SkFilterGroup?, density: Float, onHold: () -> Unit,
): Modifier = this
    .onGloballyPositioned { head.bounds[head.boundsKey(zone, key)] = it.boundsInWindow() }
    .pointerInput(zone, key) {
        detectDragGesturesAfterLongPress(
            onDragStart = { offset ->
                // A row of default pins becomes the stored one as soon as one of them is carried.
                if (zone == ZONE_ROW && head.layout.pins.isEmpty()) head.layout = head.layout.copy(pins = head.pins)
                onHold(); head.start(zone, key, offset, item, heading)
            },
            onDrag = { change, amount -> change.consume(); head.move(amount) },
            onDragEnd = { head.end(density) },
            onDragCancel = { head.cancel() },
        )
    }
    .alpha(if (head.dragKey == key && head.dragZone == zone) 0.25f else 1f)

/**
 * The search field, always visible. Inside it at the right: the count (found bold, total dim), a
 * small ✕ that clears every filter while one is on, and the ⋮ of the screen's other actions when it
 * has any. Its own ✕ empties the text only.
 */
@Composable
fun SkFilterSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    hint: String,
    found: Int,
    total: Int?,
    anythingOn: Boolean,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
    onMore: (() -> Unit)? = null,
) {
    val m = measures()
    val accent = SkUi.color(SkRole.FILTER_ON)
    val text = SkUi.color(SkRole.LIST_PRIMARY)
    val quiet = SkUi.color(SkRole.LIST_SECONDARY)
    val style = TextStyle(color = text, fontSize = SkUi.size(SkSize.LABEL_SIZE).sp)
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp)
            .border(BorderStroke(m.thin, SkUi.color(SkRole.FILTER_OFF)), RoundedCornerShape(24.dp))
            .padding(start = 14.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Search, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f).padding(vertical = 12.dp)) {
            if (query.isEmpty()) Text(hint, style = style.copy(color = quiet), maxLines = 1)
            BasicTextField(
                value = query, onValueChange = onQueryChange, singleLine = true, textStyle = style,
                cursorBrush = SolidColor(accent), modifier = Modifier.fillMaxWidth().semantics { contentDescription = hint },
            )
        }
        if (query.isNotEmpty()) {
            Icon(Icons.Rounded.Close, stringResource(R.string.sk_flt_empty_search), tint = quiet,
                modifier = Modifier.size(32.dp).clip(CircleShape).clickable { onQueryChange("") }.padding(6.dp))
        }
        if (anythingOn) {
            Icon(Icons.Rounded.Close, stringResource(R.string.sk_flt_clear_all), tint = accent,
                modifier = Modifier.size(32.dp).clip(CircleShape).clickable(onClick = onClearAll).padding(7.dp))
        }
        Spacer(Modifier.width(4.dp))
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = SkUi.color(SkRole.FILTER_COUNT))) { append(found.toString()) }
                if (total != null) withStyle(SpanStyle(color = quiet)) { append(" / $total") }
            },
            fontSize = SkUi.size(SkSize.NOTE_SIZE).sp,
            modifier = Modifier.padding(end = if (onMore == null) 8.dp else 0.dp),
        )
        if (onMore != null) {
            Icon(Icons.Rounded.MoreVert, null, tint = accent, modifier = Modifier.size(40.dp).clip(CircleShape).clickable(onClick = onMore).padding(8.dp))
        }
    }
}

/**
 * The share bar: one rounded segment per state, as wide as its share, at least wide enough to hit.
 * A tap chooses that state, a tap on the chosen one goes back to “All”; held, it shows the state's
 * name and count. The chosen segment is thicker and glows, the others dim.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SkFilterShareBar(states: List<SkFilterState>, chosen: String?, onChoose: (String?) -> Unit, modifier: Modifier = Modifier) {
    val m = measures()
    val shown = states.filter { it.count > 0 }
    if (shown.isEmpty()) return
    val total = shown.sumOf { it.count }.toFloat()
    var held by remember { mutableStateOf<String?>(null) }
    val chosenText = stringResource(R.string.sk_flt_chosen)
    Box(modifier.fillMaxWidth()) {
        Layout(
            content = {
                shown.forEach { state ->
                    val isChosen = state.key == chosen
                    val colour = if (chosen != null && !isChosen) dim(state.color, m.dim) else state.color
                    Box(
                        Modifier.height(maxOf(28.dp, m.barChosen + 12.dp))
                            .combinedClickable(
                                onClick = { held = null; onChoose(if (isChosen) null else state.key) },
                                onLongClick = { held = if (held == state.key) null else state.key },
                            )
                            .semantics { contentDescription = "${state.label} ${state.count}"; stateDescription = if (isChosen) chosenText else "" },
                        contentAlignment = Alignment.Center,
                    ) {
                        val h = if (isChosen) m.barChosen else m.bar
                        Box(Modifier.fillMaxWidth().height(h).glow(state.color, isChosen, h / 2, m.glow).clip(RoundedCornerShape(h / 2)).background(colour))
                    }
                }
            },
        ) { measurables, constraints ->
            val gap = 4.dp.roundToPx()
            val least = 18.dp.roundToPx()
            val free = (constraints.maxWidth - gap * (shown.size - 1)).coerceAtLeast(least * shown.size)
            val widths = shown.map { (free * it.count / total).toInt().coerceAtLeast(least) }.toMutableList()
            val over = widths.sum() - free
            if (over > 0) {
                val big = widths.indices.maxBy { widths[it] }
                widths[big] = (widths[big] - over).coerceAtLeast(least)
            }
            val placeables = measurables.mapIndexed { i, mm -> mm.measure(constraints.copy(minWidth = widths[i], maxWidth = widths[i])) }
            val height = placeables.maxOf { it.height }
            layout(constraints.maxWidth, height) {
                var x = 0
                placeables.forEach { p -> p.place(x, 0); x += p.width + gap }
            }
        }
        val heldState = shown.firstOrNull { it.key == held }
        if (heldState != null) {
            Row(
                Modifier.align(Alignment.TopEnd).offset(y = (-30).dp)
                    .background(SkUi.color(SkRole.GROUND), RoundedCornerShape(14.dp))
                    .border(BorderStroke(m.thin, heldState.color), RoundedCornerShape(14.dp))
                    .clickable { held = null }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(heldState.icon, null, tint = heldState.color, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("${heldState.label} ${heldState.count}", color = heldState.color, fontSize = SkUi.size(SkSize.NOTE_SIZE).sp)
            }
        }
    }
}

/** A filter chip, or a token in the row (with ✕). Outlined, never filled; on = thick, bold, glow. */
@Composable
fun SkFilterChip(
    label: String,
    color: Color,
    on: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    count: Int? = null,
    closable: Boolean = false,
) {
    val m = measures()
    val shape = RoundedCornerShape(50)
    val accent = SkUi.color(SkRole.FILTER_ON)
    val frame = when {
        on -> color
        color == accent -> SkUi.color(SkRole.FILTER_OFF)
        else -> dim(color, 0.75f)
    }
    val onText = stringResource(R.string.sk_flt_on)
    val offText = stringResource(R.string.sk_flt_off)
    Row(
        modifier.heightIn(min = m.chip)
            .glow(color, on, m.chip / 2, m.glow)
            .clip(shape)
            .background(SkUi.color(SkRole.GROUND))
            .border(BorderStroke(if (on) m.thick else m.thin, frame), shape)
            .clickable(onClick = onClick)
            .semantics { stateDescription = if (on) onText else offText }
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            label, color = if (on) color else SkUi.color(SkRole.LIST_PRIMARY),
            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
            fontSize = (SkUi.size(SkSize.LABEL_SIZE) - 2).sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 220.dp),
        )
        if (count != null) {
            Spacer(Modifier.width(8.dp))
            Box(Modifier.width(1.dp).height(14.dp).background(dim(color, 0.7f)))
            Spacer(Modifier.width(8.dp))
            Text(count.toString(), color = color, fontSize = SkUi.size(SkSize.NOTE_SIZE).sp)
        }
        if (closable) {
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Rounded.Close, stringResource(R.string.sk_flt_switch_off), tint = color, modifier = Modifier.size(14.dp))
        }
    }
}

/** The pinned items of [groups], in the order they were pinned. */
fun skPinnedItems(head: SkFilterHeadState, groups: List<SkFilterGroup>): List<SkFilterItem> {
    val all = groups.flatMap { it.items }.associateBy { it.key }
    return head.pins.mapNotNull { all[it] }.filter { !it.fixed }
}

/**
 * The filter row: at the left 族 where the list holds apps; in the middle only what is on, as
 * tokens — or, when nothing is, the pinned filters as thin chips; at the right the fold button,
 * with the number of things that are on.
 */
@Composable
fun SkFilterRow(
    head: SkFilterHeadState,
    tokens: List<SkFilterItem>,
    groups: List<SkFilterGroup>,
    modifier: Modifier = Modifier,
    sister: Boolean? = null,
    onSister: () -> Unit = {},
    /** Found and total, for a head without the search field that shows them; with them comes the ✕ that clears every filter. */
    count: Pair<Int, Int>? = null,
    onClear: () -> Unit = {},
) {
    val density = LocalDensity.current.density
    val haptic = LocalHapticFeedback.current
    val pinned = skPinnedItems(head, groups)
    Row(modifier.fillMaxWidth().onGloballyPositioned { head.rowBounds = it.boundsInWindow() }, verticalAlignment = Alignment.CenterVertically) {
        if (sister != null) {
            RoundButton(sister, SkUi.color(SkRole.FILTER_ON), stringResource(R.string.sk_flt_sister), onSister) {
                Text("族", color = SkUi.color(SkRole.FILTER_ON), fontWeight = if (sister) FontWeight.Bold else FontWeight.Normal, fontSize = 18.sp)
            }
            Spacer(Modifier.width(8.dp))
        }
        Row(
            Modifier.weight(1f).horizontalScroll(rememberScrollState()).padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                tokens.isNotEmpty() -> tokens.forEach { key(it.key) { SkFilterChip(it.label, it.color, on = true, onClick = it.onToggle, icon = it.icon, closable = true) } }
                pinned.isNotEmpty() -> pinned.forEach { item ->
                    key(item.key) {
                        SkFilterChip(
                            item.label, item.color, on = false, onClick = { head.tapped(item) }, icon = item.icon, count = item.count,
                            modifier = Modifier.draggableFilter(head, ZONE_ROW, item.key, item, null, density) { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                        )
                    }
                }
                else -> Text(stringResource(R.string.sk_flt_none_on), color = SkUi.color(SkRole.FILTER_HELP), fontSize = SkUi.size(SkSize.NOTE_SIZE).sp)
            }
        }
        Spacer(Modifier.width(8.dp))
        if (count != null) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = SkUi.color(SkRole.FILTER_COUNT))) { append(count.first.toString()) }
                    withStyle(SpanStyle(color = SkUi.color(SkRole.LIST_SECONDARY))) { append(" / ${count.second}") }
                },
                fontSize = SkUi.size(SkSize.NOTE_SIZE).sp,
            )
            if (tokens.isNotEmpty()) Icon(Icons.Rounded.Close, stringResource(R.string.sk_flt_clear_all), tint = SkUi.color(SkRole.FILTER_ON),
                modifier = Modifier.size(32.dp).clip(CircleShape).clickable(onClick = onClear).padding(7.dp))
            Spacer(Modifier.width(8.dp))
        }
        val badge = tokens.size + if (sister == true) 1 else 0
        Box {
            RoundButton(head.open, SkUi.color(SkRole.FILTER_ON), stringResource(if (head.open) R.string.sk_flt_fold else R.string.sk_flt_unfold), { head.toggle() }) {
                Icon(if (head.open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null, tint = SkUi.color(SkRole.FILTER_ON))
            }
            if (badge > 0) {
                val m = measures()
                val badgeColor = SkUi.color(SkRole.FILTER_BADGE)
                Box(
                    Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp).size(m.badge).background(badgeColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        badge.toString(),
                        color = if (badgeColor.red * 0.299f + badgeColor.green * 0.587f + badgeColor.blue * 0.114f > 0.5f) Color.Black else Color.White,
                        fontSize = (m.badge.value * 0.6f).sp, fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

/** 族 and the fold button: round, a thin frame when off, a thick one with the glow when on. */
@Composable
private fun RoundButton(on: Boolean, color: Color, description: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    val m = measures()
    Box(
        Modifier.size(40.dp).glow(color, on, 20.dp, m.glow).clip(CircleShape)
            .border(BorderStroke(if (on) m.thick else m.thin, if (on) color else SkUi.color(SkRole.FILTER_OFF)), CircleShape)
            .clickable(onClick = onClick)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { content() }
}

/**
 * What the fold button opens, in place under the row: one line per group (sideways scrolling, or
 * wrapped when “All” is chosen at the foot), one dim line of help and “Clear”.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkFilterFoldUnder(head: SkFilterHeadState, groups: List<SkFilterGroup>, onClear: () -> Unit, modifier: Modifier = Modifier) {
    val m = measures()
    val accent = SkUi.color(SkRole.FILTER_ON)
    val density = LocalDensity.current.density
    val haptic = LocalHapticFeedback.current
    val wide = head.wide
    val arranged = SkFilterLayout.arrange(groups, head.layout.groups, { it.key }, fixedLast = { it.key == SkFilterLayout.LAST_GROUP })
    head.shownGroups = arranged.map { it.key }
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(m.panel)).background(SkUi.color(SkRole.GROUND))
            .border(BorderStroke(m.thin, SkUi.color(SkRole.FILTER_OFF)), RoundedCornerShape(m.panel))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        arranged.forEach { group ->
            key(group.key) {
                val items = SkFilterLayout.arrange(group.items, head.layout.items[group.key].orEmpty(), { it.key }, fixedFirst = { it.fixed })
                head.shownItems[group.key] = items.map { it.key }
                head.fixedKeys[group.key] = items.filter { it.fixed }.map { it.key }.toSet()
                Row(verticalAlignment = if (wide) Alignment.Top else Alignment.CenterVertically) {
                    val headingFixed = group.key == SkFilterLayout.LAST_GROUP
                    Row(
                        Modifier.width(92.dp).padding(top = if (wide) 8.dp else 0.dp).let {
                            if (headingFixed) it.onGloballyPositioned { c -> head.bounds[head.boundsKey(ZONE_HEADING, group.key)] = c.boundsInWindow() }
                            else it.draggableFilter(head, ZONE_HEADING, group.key, null, group, density) { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
                        },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(group.icon, null, tint = group.color, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(group.name, color = group.color, fontWeight = FontWeight.Bold, fontSize = SkUi.size(SkSize.NOTE_SIZE).sp, maxLines = 2)
                    }
                    val chip: @Composable (SkFilterItem) -> Unit = { item ->
                        key(item.key) {
                            SkFilterChip(
                                item.label, item.color, item.on, { head.tapped(item) }, icon = item.icon, count = item.count,
                                modifier = if (item.fixed) Modifier.onGloballyPositioned { c -> head.bounds[head.boundsKey(group.key, item.key)] = c.boundsInWindow() }
                                else Modifier.draggableFilter(head, group.key, item.key, item, null, density) { haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                            )
                        }
                    }
                    if (wide) {
                        FlowRow(Modifier.weight(1f).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { items.forEach { chip(it) } }
                    } else {
                        Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { items.forEach { chip(it) } }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            SkFilterChip(stringResource(if (wide) R.string.sk_flt_less else R.string.sk_flt_all_lines), accent, on = false, onClick = { head.setWideTo(!wide) },
                icon = if (wide) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore)
            Text(
                stringResource(R.string.sk_flt_help), color = SkUi.color(SkRole.FILTER_HELP), fontSize = (SkUi.size(SkSize.NOTE_SIZE) - 1).sp,
                modifier = Modifier.weight(1f).padding(horizontal = 10.dp), maxLines = 3,
            )
            SkFilterChip(stringResource(R.string.sk_flt_clear), accent, on = false, onClick = onClear, icon = Icons.Rounded.Close)
        }
    }
}

/**
 * What floats under the finger while a chip or heading is carried (in a popup, so that it is drawn
 * above everything wherever the head stands), and the “what it does” dialog of one that was held and
 * let go, with its way to the UI page.
 */
@Composable
fun SkFilterDragLayer(head: SkFilterHeadState, onOpenUiPage: (() -> Unit)? = null) {
    val item = head.ghost
    val heading = head.ghostHeading
    if (head.dragKey != null && (item != null || heading != null)) {
        val density = LocalDensity.current
        val at = head.pointer
        val provider = remember(at) {
            object : PopupPositionProvider {
                override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize) =
                    IntOffset((at.x - with(density) { 40.dp.toPx() }).roundToInt(), (at.y - with(density) { 24.dp.toPx() }).roundToInt())
            }
        }
        Popup(popupPositionProvider = provider, properties = PopupProperties(focusable = false, clippingEnabled = false)) {
            if (item != null) SkFilterChip(item.label, item.color, on = true, onClick = {}, icon = item.icon, count = item.count)
            else if (heading != null) SkFilterChip(heading.name, heading.color, on = true, onClick = {}, icon = heading.icon)
        }
    }
    val help = head.help
    val helpHeading = head.helpHeading
    if (help != null || helpHeading != null) {
        val dismiss = { head.help = null; head.helpHeading = null }
        SkDialog(
            onDismiss = dismiss,
            title = help?.label ?: helpHeading!!.name,
            icon = help?.icon ?: helpHeading?.icon,
            iconTint = help?.color ?: helpHeading?.color,
            buttons = {
                if (onOpenUiPage != null) SkPill(stringResource(R.string.sk_flt_ui_page)) { dismiss(); onOpenUiPage() }
                SkPill(stringResource(R.string.sk_flt_ok), main = true) { dismiss() }
            },
        ) {
            Text(
                if (help != null) (help.note?.let { "$it\n\n" } ?: "") + stringResource(R.string.sk_flt_chip_note)
                else stringResource(R.string.sk_flt_heading_note),
                color = SkUi.color(SkRole.DIALOG_TEXT),
            )
        }
    }
}
