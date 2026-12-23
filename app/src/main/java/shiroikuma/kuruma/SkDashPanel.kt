package shiroikuma.kuruma

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.prototux.aare.R
import net.prototux.aare.faces.FaceStore
import net.prototux.aare.ui.car.DashCard
import net.prototux.aare.ui.car.FaceCard
import net.prototux.aare.ui.theme.forPhone
import net.prototux.aare.ui.theme.withAccent

// The section "Dashboard" of the UI page: the columns and their cards, the clock over the map, and
// a picture of the car screen that follows every change.

/** The car screen's room for the cards before a car was seen: the Cadillac's, about. */
private const val GUESS_WIDTH = 1150f
private const val GUESS_HEIGHT = 440f

private val CORNERS = intArrayOf(R.string.sk_dash_corner_tl, R.string.sk_dash_corner_tr, R.string.sk_dash_corner_bl, R.string.sk_dash_corner_br)

private fun cardLabel(card: DashCard): Int = when (card) {
    DashCard.MAP -> R.string.dash_card_map
    DashCard.MEDIA -> R.string.dash_card_media
    DashCard.CALENDAR -> R.string.dash_card_calendar
    DashCard.NOTIFICATION -> R.string.dash_card_notification
    DashCard.WEATHER -> R.string.dash_card_weather
    DashCard.HOME -> R.string.dash_card_home
    DashCard.CAR -> R.string.obd_dash_card
    DashCard.TRIP -> R.string.dash_card_trip
    DashCard.CLOCK -> R.string.dash_card_clock
    DashCard.PHONE -> R.string.dash_card_phone
    DashCard.SPEED -> R.string.dash_card_speed
    DashCard.VEHICLE -> R.string.dash_card_vehicle
    DashCard.QUEUE -> R.string.dash_card_queue
    DashCard.VISUALIZER -> R.string.dash_card_visualizer
}

/** A card's symbol and the role of its colour: what tells the cards apart at a glance, in the picker, the preview and the bar. */
internal fun cardIcon(id: String): Pair<ImageVector, SkRole> = when (DashCard.byId(id)) {
    DashCard.MAP -> Icons.Rounded.Map to SkRole.ICON_CALL
    DashCard.MEDIA -> Icons.Rounded.MusicNote to SkRole.ICON_SHARE
    DashCard.CALENDAR -> Icons.Rounded.Event to SkRole.ICON_CONTACT
    DashCard.NOTIFICATION -> Icons.Rounded.Notifications to SkRole.ICON_VIEW
    DashCard.WEATHER -> Icons.Rounded.Cloud to SkRole.ICON_CONTACT
    DashCard.HOME -> Icons.Rounded.Home to SkRole.ICON_CALL
    DashCard.CAR -> Icons.Rounded.DirectionsCar to SkRole.ICON_MESSAGE
    DashCard.TRIP -> Icons.Rounded.Navigation to SkRole.ICON_CONTACT
    DashCard.CLOCK -> Icons.Rounded.Schedule to SkRole.ICON_VIEW
    DashCard.PHONE -> Icons.Rounded.Phone to SkRole.ICON_CALL
    DashCard.SPEED -> Icons.Rounded.Speed to SkRole.ICON_BLOCK
    DashCard.VEHICLE -> Icons.Rounded.Build to SkRole.ICON_SHARE
    DashCard.QUEUE -> Icons.AutoMirrored.Rounded.QueueMusic to SkRole.ICON_SHARE
    DashCard.VISUALIZER -> Icons.Rounded.GraphicEq to SkRole.ICON_BLOCK
    null -> Icons.Rounded.Widgets to SkRole.ICON_VIEW
}

/** One line of a picker: what it stands for, its name, and its symbol in its colour. */
private class Choice(val id: String, val label: String, val icon: ImageVector? = null, val tint: SkRole = SkRole.ICON_VIEW)

/** The names of upstream's clock styles, by id. */
private val STOCK_CLOCKS = linkedMapOf(
    FaceStore.PLAIN_CLOCK to R.string.face_plain, "digital" to R.string.face_digital, "stacked" to R.string.face_stacked, "weather" to R.string.face_weather,
    "classic" to R.string.face_classic, "minimal" to R.string.face_minimal, "rings" to R.string.face_rings, "elegant" to R.string.face_elegant,
    "segments" to R.string.face_segments, "agenda" to R.string.face_agenda,
)

/** What the clock card shows: the kanji clock's form, or the name of upstream's style. */
@Composable
private fun clockCardName(stock: String): String =
    if (SkDash.edited.kanji) "${SkDash.edited.kanjiForm + 1} · " + stringResource(FORM_NAMES[SkDash.edited.kanjiForm]) else stringResource(STOCK_CLOCKS[stock] ?: R.string.face_plain)

/**
 * The clock picker: the kanji clock's forms as live pictures — the wide ones first, two in a row,
 * then the upright ones — and, where [stock] is given, upstream's styles under them. [form]: the
 * kanji form in use, or null while one of upstream's styles is.
 */
@Composable
private fun SkClockDialog(title: String, form: Int?, stock: String?, onDismiss: () -> Unit, onStock: ((String) -> Unit)? = null, onForm: (Int) -> Unit) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(10.dp)
    val frame = SkUi.color(SkRole.PILL_FRAME)
    @Composable
    fun tile(label: String, selected: Boolean, aspect: Float, modifier: Modifier, onClick: () -> Unit, picture: @Composable () -> Unit) {
        Column(modifier.clip(shape).clickable(onClick = onClick)) {
            Box(Modifier.fillMaxWidth().aspectRatio(aspect).clip(shape).background(Color.Black).border(if (selected) 3.dp else 1.dp, if (selected) frame else frame.copy(alpha = 0.45f), shape)) { picture() }
            Text(label, color = SkUi.color(if (selected) SkRole.DIALOG_TITLE else SkRole.DIALOG_TEXT), fontSize = noteSp(), fontWeight = if (selected) FontWeight.Bold else null,
                maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 2.dp, top = 3.dp, bottom = 2.dp))
        }
    }
    @Composable
    fun <T> grid(items: List<T>, perRow: Int, one: @Composable (T, Modifier) -> Unit) {
        items.chunked(perRow).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                row.forEach { one(it, Modifier.weight(1f)) }
                repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    @Composable
    fun heading(text: String, icon: ImageVector, tint: SkRole) {
        Row(Modifier.padding(top = 4.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.Icon(icon, null, tint = SkUi.color(tint), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(text, color = SkUi.color(SkRole.DIALOG_TITLE), fontSize = labelSp(), fontWeight = FontWeight.Bold)
        }
    }
    @Composable
    fun kanji(f: Int, modifier: Modifier) =
        tile("${f + 1} · " + stringResource(FORM_NAMES[f]), f == form, skKanjiAspect(f), modifier, { onForm(f) }) { SkKanjiClock(Modifier.fillMaxSize(), f, pad = if (f in SK_KANJI_THIN) 4.dp else 10.dp) }
    SkDialog(onDismiss = onDismiss, title = title, icon = Icons.Rounded.Schedule, iconTint = SkUi.color(SkRole.ICON_VIEW), wide = true,
        buttons = { SkPill(stringResource(R.string.common_cancel), main = true, onClick = onDismiss) }) {
        Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
            heading(stringResource(R.string.sk_ui_kanji_clock), Icons.Rounded.Schedule, SkRole.ICON_VIEW)
            grid(SK_KANJI_WIDE, 2) { f, m -> kanji(f, m) }
            grid((0 until SK_KANJI_FORMS).filter { it !in SK_KANJI_WIDE && it !in SK_KANJI_THIN }, 4) { f, m -> kanji(f, m) }
            grid(SK_KANJI_THIN.toList(), 6) { f, m -> kanji(f, m) }
            if (onStock != null) {
                val bundled by androidx.compose.runtime.produceState(emptyList<net.prototux.aare.faces.Face>()) {
                    value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { FaceStore.bundled(context) }
                }
                val settings = remember { net.prototux.aare.Settings(context) }
                val theme = remember { net.prototux.aare.ui.theme.CarThemes.byId(settings.carThemeId).forPhone(context).withAccent(settings.carAccent, context) }
                heading(stringResource(R.string.sk_dash_clock_other), Icons.Rounded.Widgets, SkRole.ICON_CONTACT)
                grid(listOf<net.prototux.aare.faces.Face?>(null) + bundled, 2) { face, m ->
                    val id = face?.id ?: FaceStore.PLAIN_CLOCK
                    tile(stringResource(STOCK_CLOCKS[id] ?: R.string.face_plain), form == null && id == stock, 1.6f, m, { onStock(id) }) {
                        net.prototux.aare.ui.theme.CarTheme(night = settings.carTheme != net.prototux.aare.Settings.THEME_LIGHT, theme = theme) {
                            if (face == null) net.prototux.aare.ui.car.PlainClock(Modifier.fillMaxSize())
                            else face.spec?.let { net.prototux.aare.ui.car.FacePreview(it, Modifier.fillMaxSize()) }
                        }
                    }
                }
            }
        }
    }
}

/** A card's name: upstream's for its own cards, the file's for one of the user's. */
@Composable
private fun cardName(id: String, own: Map<String, String>): String =
    DashCard.byId(id)?.let { stringResource(cardLabel(it)) } ?: own[id] ?: stringResource(R.string.sk_dash_card_unknown)

/** The user's own cards, card id to name. */
@Composable
private fun ownCards(): Map<String, String> {
    val context = LocalContext.current
    LaunchedEffect(Unit) { FaceStore.load(context) }
    val faces by FaceStore.own.collectAsState()
    return remember(faces) { faces.mapNotNull { f -> f.spec?.let { FaceCard(f.id).id to it.name } }.toMap() }
}

private fun <T> List<T>.swapped(i: Int, j: Int): List<T> = if (i !in indices || j !in indices) this else toMutableList().also { val t = it[i]; it[i] = it[j]; it[j] = t }
private fun <T> List<T>.with(i: Int, e: T): List<T> = mapIndexed { n, old -> if (n == i) e else old }

/** "12 % · 134 dp", or the per cent alone while no car's screen is known. */
private fun sized(percent: Float, of: Float): String = "${Math.round(percent)} %" + if (of > 0f) " · ${Math.round(of * percent / 100f)} dp" else ""

/** The section's rows. */
@Composable
internal fun SkDashSection() {
    val d = SkDash.value
    var pickForm by remember { mutableStateOf(false) }
    var pickApp by remember { mutableStateOf(false) }
    var editApp by remember { mutableStateOf<String?>(null) }

    ToggleRow(stringResource(R.string.sk_dash_on), d.on, description = stringResource(R.string.sk_dash_on_note), icon = Icons.Rounded.Dashboard, tint = SkRole.SEC_FRAME) { SkDash.store(d.copy(on = it)) }

    SkLayoutList()
    SubHeader(stringResource(R.string.sk_layout_edited_head, SkDash.edited.name))
    RowNote(stringResource(R.string.sk_dash_edit_note))

    SubHeader(stringResource(R.string.sk_dash_clock))
    ToggleRow(stringResource(R.string.sk_dash_clock_on), d.clock, description = stringResource(R.string.sk_dash_clock_note), level = 2, icon = Icons.Rounded.Schedule, tint = SkRole.ICON_CONTACT) { SkDash.store(d.copy(clock = it)) }
    ActionRow(stringResource(R.string.sk_dash_form, d.form + 1, stringResource(FORM_NAMES[d.form])), Icons.Rounded.Schedule, SkRole.ICON_CONTACT, level = 2, opens = true) { pickForm = true }
    SpotRows(d.spot, level = 2) { SkDash.store(d.copy(spot = it)) }
    RowNote(stringResource(R.string.sk_dash_look), level = 2)
    PillRow(level = 2) {
        SmallPill(stringResource(R.string.sk_dash_look_outline), main = d.look == SK_LOOK_OUTLINE) { SkDash.store(d.copy(look = SK_LOOK_OUTLINE)) }
        SmallPill(stringResource(R.string.sk_dash_look_box), main = d.look == SK_LOOK_BOX) { SkDash.store(d.copy(look = SK_LOOK_BOX)) }
    }
    if (d.look == SK_LOOK_BOX) StepRow(stringResource(R.string.sk_dash_box_opacity), d.boxOpacity, "${d.boxOpacity} %", 0, 100, level = 2, icon = Icons.Rounded.Tune) { SkDash.store(d.copy(boxOpacity = it)) }

    SubHeader(stringResource(R.string.sk_dash_apps))
    RowNote(stringResource(R.string.sk_dash_apps_note), level = 2)
    d.apps.forEach { a ->
        val label = SkDash.seenApps[a.app] ?: a.label.ifBlank { a.app }
        ActionRow(stringResource(R.string.sk_dash_app_row, label, stringResource(CORNERS[a.spot.corner]), a.spot.width, a.spot.height), Icons.Rounded.Apps, SkRole.ICON_VIEW, level = 2, opens = true) { editApp = a.app }
    }
    ActionRow(stringResource(R.string.sk_dash_add_app), Icons.Rounded.Add, SkRole.ICON_SHARE, level = 2, opens = true) { pickApp = true }

    if (pickForm) SkClockDialog(stringResource(R.string.sk_dash_pick_form), d.form, null, onDismiss = { pickForm = false }) { pickForm = false; SkDash.store(d.copy(form = it)) }
    if (pickApp) {
        val offered = SkDash.seenApps.filterKeys { id -> d.apps.none { it.app == id } }.map { Choice(it.key, it.value, Icons.Rounded.Navigation, SkRole.ICON_CONTACT) }
        SkPickDialog(
            stringResource(R.string.sk_dash_pick_app), Icons.Rounded.Apps, offered, null, onDismiss = { pickApp = false },
            empty = stringResource(R.string.sk_dash_pick_app_none),
        ) { id ->
            pickApp = false
            SkDash.store(d.copy(apps = d.apps + SkAppSpot(id, SkDash.seenApps[id].orEmpty(), d.spot.copy(corner = SK_CORNER_TOP_RIGHT))))
            editApp = id
        }
    }
    editApp?.let { id ->
        val entry = d.apps.firstOrNull { it.app == id }
        if (entry == null) editApp = null
        else SkDialog(
            onDismiss = { editApp = null }, title = SkDash.seenApps[id] ?: entry.label.ifBlank { id }, icon = Icons.Rounded.Apps, wide = true,
            buttons = {
                SkPill(stringResource(R.string.sk_dash_remove), destructive = true) { editApp = null; SkDash.store(d.copy(apps = d.apps.filter { it.app != id })) }
                Spacer(Modifier.width(8.dp))
                SkPill(stringResource(R.string.common_close), main = true) { editApp = null }
            },
        ) {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                SpotRows(entry.spot, level = 0) { s -> SkDash.store(d.copy(apps = d.apps.map { if (it.app == id) it.copy(spot = s) else it })) }
            }
        }
    }
}

/** The rows of a spot: the corner as four pills, the distance from the edges, and the box. */
@Composable
private fun SpotRows(spot: SkClockSpot, level: Int, onChange: (SkClockSpot) -> Unit) {
    RowNote(stringResource(R.string.sk_dash_corner), level = level)
    PillRow(level = level) {
        CORNERS.forEachIndexed { i, label -> SmallPill(stringResource(label), main = spot.corner == i) { onChange(spot.copy(corner = i)) } }
    }
    StepRow(stringResource(R.string.sk_dash_margin), spot.margin, "${spot.margin} %", 0, 20, level = level, icon = Icons.Rounded.Tune) { onChange(spot.copy(margin = it)) }
    StepRow(stringResource(R.string.sk_dash_clock_width), spot.width, stringResource(R.string.sk_dash_of_map, spot.width), 10, 100, level = level, icon = Icons.Rounded.Tune) { onChange(spot.copy(width = it)) }
    StepRow(stringResource(R.string.sk_dash_clock_height), spot.height, stringResource(R.string.sk_dash_of_map, spot.height), 10, 100, level = level, icon = Icons.Rounded.Height) { onChange(spot.copy(height = it)) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PillRow(level: Int, content: @Composable () -> Unit) {
    RowBox(level) {
        FlowRow(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) { content() }
    }
}

/** A pill of a row of choices or small actions; [main]: the chosen one, thick and bold. */
@Composable
private fun SmallPill(label: String, enabled: Boolean = true, main: Boolean = false, destructive: Boolean = false, onClick: () -> Unit) {
    SkPill(label, main = main, enabled = enabled, destructive = destructive, textSize = noteSp(), onClick = onClick)
}

/** A list to pick one entry from: the present one marked and framed; [empty] is said when there is nothing to pick. */
@Composable
private fun SkPickDialog(title: String, icon: ImageVector, entries: List<Choice>, current: String?, onDismiss: () -> Unit, empty: String? = null, onPick: (String) -> Unit) {
    SkDialog(onDismiss = onDismiss, title = title, icon = icon, iconTint = SkUi.color(SkRole.ICON_VIEW), wide = true, buttons = { SkPill(stringResource(R.string.common_cancel), main = true, onClick = onDismiss) }) {
        if (entries.isEmpty() && empty != null) Text(empty, color = SkUi.color(SkRole.DIALOG_TEXT), fontSize = labelSp())
        Column(Modifier.fillMaxWidth().heightIn(max = 440.dp).verticalScroll(rememberScrollState())) {
            entries.forEach { entry ->
                val id = entry.id
                val label = entry.label
                val selected = id == current
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(skPillShape()).skPillFrame(selected, SkUi.color(SkRole.PILL_FRAME))
                        .clickable { onPick(id) }.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ChoiceMark(selected)
                    Spacer(Modifier.width(10.dp))
                    entry.icon?.let {
                        androidx.compose.material3.Icon(it, null, tint = SkUi.color(entry.tint), modifier = Modifier.size(22.dp))
                        Spacer(Modifier.width(10.dp))
                    }
                    Text(label, color = SkUi.color(SkRole.DIALOG_TEXT), fontSize = labelSp(), fontWeight = if (selected) FontWeight.Bold else null, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

/** What is chosen on the preview: a card, a column, or the clock over the map. */
private sealed interface Chosen {
    data class Card(val column: Int, val card: Int) : Chosen
    data class Column(val column: Int) : Chosen
    data object Clock : Chosen
}

/** What a finger on the preview meets. */
private sealed interface Hit {
    data object ClockHandle : Hit
    data object ClockBox : Hit
    data class ColumnBorder(val column: Int) : Hit
    data class CardBorder(val column: Int, val card: Int) : Hit
    data class Strip(val column: Int) : Hit
    data class Plus(val column: Int) : Hit
    data object PlusColumn : Hit
    data class Card(val column: Int, val card: Int) : Hit
}

/** Where a held card or column would land. */
private sealed interface Drop {
    data class Into(val column: Int, val index: Int) : Drop
    data class Between(val at: Int) : Drop
}

/** What a drag shows while it lasts: the border's line with the size, or the held thing with the place it lands. */
private class Dragging(val x: Float, val y: Float, val label: String? = null, val lineX: Float? = null, val lineY: Float? = null,
    val held: String? = null, val drop: Drop? = null)

private const val STRIP = 18f
private const val FOOT = 26f
private const val SIDE = 30f
private const val GAP = 4f
private const val REACH = 10f

/**
 * The preview's measures, in dp from its top left: the cards' area [width] × [height] under the
 * columns' strips, each column and card at its share, as the car's dashboard lays them out.
 */
private class DashGeo(val d: SkDashboard, val width: Float, val height: Float) {
    val top = STRIP + 3f
    val availW = width - GAP * (d.columns.size - 1)
    /** Each column's left and width. */
    val columns: List<FloatArray>
    /** Each column's cards: top and height. */
    val cards: List<List<FloatArray>>

    init {
        val widths = d.columns.map { it.width }
        val shares = widths.indices.map { skDashShare(widths, it) }
        var x = 0f
        columns = shares.map { s -> floatArrayOf(x, availW * s / shares.sum()).also { x += it[1] + GAP } }
        cards = d.columns.map { c ->
            val heights = c.cards.map { it.height }
            val parts = heights.indices.map { skDashShare(heights, it) }
            val avail = height - GAP * (c.cards.size - 1)
            var y = top
            parts.map { s -> floatArrayOf(y, avail * s / parts.sum()).also { y += it[1] + GAP } }
        }
    }

    fun availH(column: Int) = height - GAP * (d.columns[column].cards.size - 1)

    /** The x of the gap before column [at] (the number of columns: the right edge). */
    fun gapX(at: Int): Float = when {
        at <= 0 -> 0f
        at >= columns.size -> width
        else -> columns[at][0] - GAP / 2
    }

    private fun columnAt(x: Float): Int? = columns.indexOfFirst { x >= it[0] && x <= it[0] + it[1] }.takeIf { it >= 0 }

    /** The map card: left, top, width, height. */
    fun map(): FloatArray? {
        d.columns.forEachIndexed { c, column ->
            val k = column.cards.indexOfFirst { it.card == DashCard.MAP.id }
            if (k >= 0) return floatArrayOf(columns[c][0], cards[c][k][0], columns[c][1], cards[c][k][1])
        }
        return null
    }

    /** The clock's box over the map: left, top, width, height. */
    fun clock(): FloatArray? = if (!d.clock) null else map()?.let { m -> d.spot.box(m[2], m[3]).let { floatArrayOf(m[0] + it[0], m[1] + it[1], it[2], it[3]) } }

    private val clockRight get() = d.spot.corner == SK_CORNER_TOP_RIGHT || d.spot.corner == SK_CORNER_BOTTOM_RIGHT
    private val clockBottom get() = d.spot.corner == SK_CORNER_BOTTOM_LEFT || d.spot.corner == SK_CORNER_BOTTOM_RIGHT

    /** The box's corner that looks into the map: its handle. */
    fun clockHandle(): FloatArray? = clock()?.let { b -> floatArrayOf(if (clockRight) b[0] else b[0] + b[2], if (clockBottom) b[1] else b[1] + b[3]) }

    /** The spot with the handle at ([x], [y]): the box grows from its corner of the map to the finger. */
    fun clockSized(x: Float, y: Float): SkClockSpot {
        val m = map() ?: return d.spot
        val edge = minOf(m[2], m[3]) * d.spot.margin / 100f
        val fromX = if (clockRight) m[0] + m[2] - edge else m[0] + edge
        val fromY = if (clockBottom) m[1] + m[3] - edge else m[1] + edge
        return d.spot.copy(width = Math.round(kotlin.math.abs(x - fromX) / m[2] * 100f), height = Math.round(kotlin.math.abs(y - fromY) / m[3] * 100f)).normalized()
    }

    /** The corner of the map nearest to ([x], [y]). */
    fun clockCorner(x: Float, y: Float): Int {
        val m = map() ?: return d.spot.corner
        val right = x > m[0] + m[2] / 2
        val bottom = y > m[1] + m[3] / 2
        return if (bottom) (if (right) SK_CORNER_BOTTOM_RIGHT else SK_CORNER_BOTTOM_LEFT) else (if (right) SK_CORNER_TOP_RIGHT else SK_CORNER_TOP_LEFT)
    }

    fun hit(x: Float, y: Float): Hit? {
        clockHandle()?.let { h -> if (kotlin.math.abs(x - h[0]) <= REACH + 4 && kotlin.math.abs(y - h[1]) <= REACH + 4) return Hit.ClockHandle }
        clock()?.let { b -> if (x >= b[0] && x <= b[0] + b[2] && y >= b[1] && y <= b[1] + b[3]) return Hit.ClockBox }
        if (x > width + 2f) return if (y >= top && y <= top + height) Hit.PlusColumn else null
        val inArea = y >= top && y <= top + height
        if (inArea) for (i in 1 until columns.size) if (kotlin.math.abs(x - gapX(i)) <= REACH) return Hit.ColumnBorder(i - 1)
        val c = columnAt(x) ?: return null
        if (y < top) return Hit.Strip(c)
        if (y > top + height) return Hit.Plus(c)
        for (k in 1 until cards[c].size) if (kotlin.math.abs(y - (cards[c][k][0] - GAP / 2)) <= REACH) return Hit.CardBorder(c, k - 1)
        val k = cards[c].indexOfFirst { y >= it[0] && y <= it[0] + it[1] }
        return if (k >= 0) Hit.Card(c, k) else null
    }

    /** Where a held card lands at ([x], [y]): a gap between columns or an edge makes a column, a column takes it among its cards. */
    fun cardDrop(x: Float, y: Float): Drop? {
        if (y < top - 40f || y > top + height + 40f || x < -30f || x > width + SIDE + 30f) return null
        for (at in 0..columns.size) if (kotlin.math.abs(x - gapX(at)) <= REACH || (at == 0 && x < 0f) || (at == columns.size && x > width)) return Drop.Between(at)
        val c = columnAt(x) ?: return null
        return Drop.Into(c, cards[c].count { it[0] + it[1] / 2 < y })
    }

    /** Where a held column lands at [x]: before the first column whose middle is right of the finger. */
    fun columnDrop(x: Float): Drop = Drop.Between(columns.count { it[0] + it[1] / 2 < x })

    /** The line that shows a landing place: x or y, with the span it covers. */
    fun dropLine(drop: Drop): FloatArray = when (drop) {
        is Drop.Between -> floatArrayOf(gapX(drop.at).coerceIn(1.5f, width - 1.5f), top, 0f, height)
        is Drop.Into -> {
            val list = cards[drop.column]
            val y = when {
                drop.index <= 0 -> top + 1.5f
                drop.index >= list.size -> top + height - 1.5f
                else -> list[drop.index][0] - GAP / 2
            }
            floatArrayOf(columns[drop.column][0], y, columns[drop.column][1], 0f)
        }
    }
}

private var chosen by mutableStateOf<Chosen?>(null)

/**
 * The preview of the car's home screen, which is the editor (白い熊, 2026-12-23): a tap chooses a
 * card, a column by its strip, or the clock's box; a border is dragged to resize; a held card
 * moves to another place or column, a dragged strip moves its column; the "+" add a card or a
 * column. The bar under it holds what is chosen, for exact values and single steps.
 */
@Composable
internal fun SkDashPreview() {
    val d = SkDash.value
    val own = ownCards()
    val w = SkDash.screenWidth.takeIf { it > 0f } ?: GUESS_WIDTH
    val h = SkDash.screenHeight.takeIf { it > 0f } ?: GUESS_HEIGHT
    val shape = RoundedCornerShape(6.dp)
    var dragging by remember { mutableStateOf<Dragging?>(null) }
    // A card to pick: for column (first) at place (second, -1: added at its end); column -1: a new column.
    var pick by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    // Another layout: what was chosen is not on it.
    LaunchedEffect(SkDash.edited.id) { chosen = null }
    val names = d.columns.map { c -> c.cards.map { cardName(it.card, own) } }
    Column {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val full = maxWidth.value
            val areaW = full - SIDE
            val areaH = areaW * h / w
            val geo = DashGeo(d, areaW, areaH)
            val now = androidx.compose.runtime.rememberUpdatedState(geo)
            val labels = androidx.compose.runtime.rememberUpdatedState(names)
            val screen = androidx.compose.runtime.rememberUpdatedState(w to h)
            Box(
                Modifier.fillMaxWidth().height((geo.top + areaH + 3f + FOOT).dp).pointerInput(Unit) {
                    val scale = density
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        val g = now.value
                        val start = g.d
                        val sx = down.position.x / scale
                        val sy = down.position.y / scale
                        when (val hit = g.hit(sx, sy)) {
                            null -> chosen = null
                            is Hit.ColumnBorder -> {
                                down.consume()
                                val sizes = start.columns.map { it.width }
                                drag(down.id) { change ->
                                    change.consume()
                                    val x = change.position.x / scale
                                    val next = skDashResized(sizes, hit.column, Math.round((x - sx) / g.availW * 100f))
                                    SkDash.store(start.copy(columns = start.columns.mapIndexed { i, c -> c.copy(width = next[i]) }))
                                    val shown = skDashResizes(next, hit.column)
                                    dragging = Dragging(x, change.position.y / scale, label = sized(skDashShare(next, shown), screen.value.first), lineX = now.value.gapX(hit.column + 1))
                                }
                                dragging = null
                            }
                            is Hit.CardBorder -> {
                                down.consume()
                                val column = start.columns[hit.column]
                                val sizes = column.cards.map { it.height }
                                drag(down.id) { change ->
                                    change.consume()
                                    val y = change.position.y / scale
                                    val next = skDashResized(sizes, hit.card, Math.round((y - sy) / g.availH(hit.column) * 100f))
                                    SkDash.store(start.copy(columns = start.columns.mapIndexed { i, c -> if (i == hit.column) c.copy(cards = c.cards.mapIndexed { k, card -> card.copy(height = next[k]) }) else c }))
                                    val shown = skDashResizes(next, hit.card)
                                    val line = now.value.cards.getOrNull(hit.column)?.getOrNull(hit.card + 1)?.let { it[0] - GAP / 2 }
                                    dragging = Dragging(change.position.x / scale, y, label = sized(skDashShare(next, shown), screen.value.second), lineY = line)
                                }
                                dragging = null
                            }
                            is Hit.ClockHandle -> {
                                down.consume()
                                chosen = Chosen.Clock
                                drag(down.id) { change ->
                                    change.consume()
                                    SkDash.store(SkDash.value.copy(spot = now.value.clockSized(change.position.x / scale, change.position.y / scale)))
                                }
                            }
                            is Hit.ClockBox -> {
                                chosen = Chosen.Clock
                                if (awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() } != null) drag(down.id) { change ->
                                    change.consume()
                                    val corner = now.value.clockCorner(change.position.x / scale, change.position.y / scale)
                                    if (corner != SkDash.value.spot.corner) SkDash.store(SkDash.value.copy(spot = SkDash.value.spot.copy(corner = corner)))
                                }
                            }
                            is Hit.Strip -> {
                                chosen = Chosen.Column(hit.column)
                                if (awaitTouchSlopOrCancellation(down.id) { change, _ -> change.consume() } != null) {
                                    var drop: Drop? = null
                                    drag(down.id) { change ->
                                        change.consume()
                                        val x = change.position.x / scale
                                        drop = now.value.columnDrop(x)
                                        dragging = Dragging(x, change.position.y / scale, held = "↔", drop = drop)
                                    }
                                    dragging = null
                                    (drop as? Drop.Between)?.let { SkDash.store(start.movedColumn(hit.column, it.at)); chosen = null }
                                }
                            }
                            is Hit.Plus -> if (waitForUpOrCancellation() != null) pick = hit.column to -1
                            is Hit.PlusColumn -> if (waitForUpOrCancellation() != null) pick = -1 to -1
                            is Hit.Card -> {
                                // A tap chooses the card; held for the long press's time, it is carried.
                                var held = false
                                var up: androidx.compose.ui.input.pointer.PointerInputChange? = null
                                try {
                                    withTimeout(viewConfiguration.longPressTimeoutMillis) { up = waitForUpOrCancellation() }
                                } catch (e: androidx.compose.ui.input.pointer.PointerEventTimeoutCancellationException) {
                                    held = true
                                }
                                if (!held) {
                                    if (up != null) chosen = Chosen.Card(hit.column, hit.card)
                                } else {
                                    chosen = Chosen.Card(hit.column, hit.card)
                                    val name = labels.value.getOrNull(hit.column)?.getOrNull(hit.card).orEmpty()
                                    var drop: Drop? = null
                                    dragging = Dragging(sx, sy, held = name)
                                    drag(down.id) { change ->
                                        change.consume()
                                        val x = change.position.x / scale
                                        val y = change.position.y / scale
                                        drop = now.value.cardDrop(x, y)
                                        dragging = Dragging(x, y, held = name, drop = drop)
                                    }
                                    dragging = null
                                    when (val to = drop) {
                                        is Drop.Into -> { SkDash.store(start.movedCard(hit.column, hit.card, to.column, to.index)); chosen = null }
                                        is Drop.Between -> { SkDash.store(start.cardToNewColumn(hit.column, hit.card, to.at)); chosen = null }
                                        null -> Unit
                                    }
                                }
                            }
                        }
                    }
                },
            ) {
                val accent = SkUi.color(SkRole.ACCENT)
                val add = SkUi.color(SkRole.ICON_SHARE)
                val mark = SkUi.color(SkRole.ICON_CONTACT)
                geo.columns.forEachIndexed { c, column ->
                    val whole = chosen == Chosen.Column(c)
                    Box(Modifier.offset(column[0].dp, 2.dp).size(column[1].dp, (STRIP - 4f).dp).clip(shape).background(if (whole) accent else accent.copy(alpha = 0.3f)))
                    geo.cards[c].forEachIndexed { k, card ->
                        val id = d.columns[c].cards[k].card
                        val picked = chosen == Chosen.Card(c, k)
                        Box(
                            Modifier.offset(column[0].dp, card[0].dp).size(column[1].dp, card[1].dp).clip(shape)
                                .background(if (id == DashCard.MAP.id) Color(0xFF16341A) else Color.Black)
                                .border(if (picked) 3.5.dp else 1.25.dp, SkUi.color(SkRole.CAR_CARD_FRAME), shape),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (id == DashCard.CLOCK.id && SkDash.edited.kanji) SkKanjiClock(Modifier.fillMaxSize(), SkDash.edited.kanjiForm, pad = 6.dp)
                            else if (id == DashCard.CLOCK.id) SkStockClock(SkDash.edited.face, Modifier.fillMaxSize())
                            else Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(2.dp)) {
                                val (symbol, tint) = cardIcon(id)
                                if (card[1] >= 44f) androidx.compose.material3.Icon(symbol, null, tint = SkUi.color(tint), modifier = Modifier.size(if (column[1] >= 90f && card[1] >= 70f) 26.dp else 18.dp))
                                Text(names[c][k], color = SkUi.color(SkRole.TEXT_NOTE), fontSize = 10.sp, lineHeight = 11.sp, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (whole) Box(Modifier.offset((column[0] - 2f).dp, 0.dp).size((column[1] + 4f).dp, (geo.top + areaH + 2f).dp).border(2.5.dp, accent, shape))
                    PlusBox(Modifier.offset(column[0].dp, (geo.top + areaH + 4f).dp).size(column[1].dp, (FOOT - 5f).dp), add, stringResource(R.string.sk_dash_add_card))
                }
                PlusBox(Modifier.offset((areaW + 5f).dp, geo.top.dp).size((SIDE - 5f).dp, areaH.dp), add, stringResource(R.string.sk_dash_add_column))
                geo.clock()?.let { b ->
                    SkMapClockBox(Modifier.offset(b[0].dp, b[1].dp).size(b[2].dp, b[3].dp).border(if (chosen == Chosen.Clock) 2.5.dp else 1.dp, mark), d)
                    geo.clockHandle()?.let { hnd -> Box(Modifier.offset((hnd[0] - 6f).dp, (hnd[1] - 6f).dp).size(12.dp).background(mark)) }
                }
                dragging?.let { g ->
                    g.lineX?.let { Box(Modifier.offset((it - 1.5f).dp, geo.top.dp).size(3.dp, areaH.dp).background(Color.White)) }
                    g.lineY?.let { y -> Box(Modifier.offset(0.dp, (y - 1.5f).dp).size(areaW.dp, 3.dp).background(Color.White)) }
                    g.drop?.let { drop ->
                        val line = geo.dropLine(drop)
                        if (line[2] == 0f) Box(Modifier.offset((line[0] - 2f).dp, line[1].dp).size(4.dp, line[3].dp).background(mark))
                        else Box(Modifier.offset(line[0].dp, (line[1] - 2f).dp).size(line[2].dp, 4.dp).background(mark))
                    }
                    (g.label ?: g.held)?.let { text ->
                        val boxW = if (g.label != null) 112f else 84f
                        Box(
                            Modifier.offset((g.x - boxW / 2).coerceIn(0f, (full - boxW).coerceAtLeast(0f)).dp, (g.y - 46f).coerceAtLeast(0f).dp).size(boxW.dp, 26.dp)
                                .clip(shape).background(Color.Black).border(1.5.dp, if (g.label != null) Color.White else accent, shape),
                            contentAlignment = Alignment.Center,
                        ) { Text(text, color = if (g.label != null) Color.White else accent, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                    }
                }
            }
        }
        DashBar(d, names)
        Text(
            stringResource(if (SkDash.screenWidth > 0f) R.string.sk_dash_preview_screen else R.string.sk_dash_preview_guess, Math.round(w), Math.round(h)),
            color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp(), modifier = Modifier.padding(top = 3.dp),
        )
    }
    pick?.let { (ci, ki) ->
        val column = d.columns.getOrNull(ci)
        SkPickDialog(
            stringResource(if (ci < 0) R.string.sk_dash_add_column else if (ki < 0) R.string.sk_dash_add_card else R.string.sk_dash_pick_card), Icons.Rounded.Widgets,
            (DashCard.entries.map { it.id to stringResource(cardLabel(it)) } + own.toList()).map { (id, label) -> cardIcon(id).let { Choice(id, label, it.first, it.second) } }, column?.cards?.getOrNull(ki)?.card,
            onDismiss = { pick = null },
        ) { id ->
            pick = null
            SkDash.store(when {
                column == null -> d.copy(columns = d.columns + SkDashColumn(15, listOf(SkDashCard(id, SK_DASH_REST))))
                ki < 0 -> d.copy(columns = d.columns.with(ci, column.copy(cards = column.cards + SkDashCard(id, 30))))
                else -> d.copy(columns = d.columns.with(ci, column.copy(cards = column.cards.with(ki, column.cards[ki].copy(card = id)))))
            })
            if (column == null) chosen = Chosen.Column(d.columns.size) else if (ki < 0) chosen = Chosen.Card(ci, column.cards.size)
        }
    }
    // The picker of the chosen card's kind is asked for by the bar.
    barPick?.let { barPick = null; pick = it }
}

private var barPick by mutableStateOf<Pair<Int, Int>?>(null)

@Composable
private fun PlusBox(modifier: Modifier, color: Color, description: String) {
    val shape = RoundedCornerShape(6.dp)
    Box(modifier.clip(shape).border(1.25.dp, color, shape), contentAlignment = Alignment.Center) {
        androidx.compose.material3.Icon(Icons.Rounded.Add, description, tint = color, modifier = Modifier.size(16.dp))
    }
}

/** The bar under the preview: what is chosen there, with its single steps and its exact size. */
@Composable
private fun DashBar(d: SkDashboard, names: List<List<String>>) {
    val layout = SkDash.edited
    val stock = layout.face
    var pickClock by remember { mutableStateOf(false) }
    var pickForm by remember { mutableStateOf(false) }
    // Which clock the clock card shows: a kanji form, or one of upstream's styles — chosen here, not on upstream's page.
    if (pickClock) SkClockDialog(stringResource(R.string.sk_dash_clock_pick), layout.kanjiForm.takeIf { layout.kanji }, stock, onDismiss = { pickClock = false },
        onStock = { pickClock = false; SkDash.clockStock(layout.id, it) }) { pickClock = false; SkDash.clockForm(layout.id, it) }
    if (pickForm) SkClockDialog(stringResource(R.string.sk_dash_pick_form), d.form, null, onDismiss = { pickForm = false }) { pickForm = false; SkDash.store(d.copy(form = it)) }
    val screenW = SkDash.screenWidth
    val screenH = SkDash.screenHeight
    fun columns(next: List<SkDashColumn>) = SkDash.store(d.copy(columns = next))
    when (val c = chosen) {
        is Chosen.Card -> {
            val column = d.columns.getOrNull(c.column)
            val card = column?.cards?.getOrNull(c.card)
            if (column == null || card == null) { chosen = null; return }
            fun cards(next: List<SkDashCard>) = columns(d.columns.with(c.column, column.copy(cards = next)))
            val heights = column.cards.map { it.height }
            PillRow(level = 0) {
                val (symbol, tint) = cardIcon(card.card)
                SkPill(names[c.column][c.card], main = true, opens = true, icon = symbol, iconTint = SkUi.color(tint), textSize = noteSp()) { barPick = c.column to c.card }
                if (card.card == DashCard.CLOCK.id) SkPill(stringResource(R.string.sk_dash_clock_kind, clockCardName(stock)), opens = true, icon = Icons.Rounded.Schedule,
                    iconTint = SkUi.color(SkRole.ICON_VIEW), textSize = noteSp()) { pickClock = true }
                SmallPill(stringResource(R.string.sk_dash_up), c.card > 0) { cards(column.cards.swapped(c.card, c.card - 1)); chosen = c.copy(card = c.card - 1) }
                SmallPill(stringResource(R.string.sk_dash_down), c.card < column.cards.lastIndex) { cards(column.cards.swapped(c.card, c.card + 1)); chosen = c.copy(card = c.card + 1) }
                if (card.height != SK_DASH_REST) SmallPill(stringResource(R.string.sk_dash_take_rest)) {
                    cards(column.cards.mapIndexed { n, e -> if (n == c.card) e.copy(height = SK_DASH_REST) else if (e.height == SK_DASH_REST) e.copy(height = Math.round(skDashShare(heights, n))) else e })
                }
                SmallPill(stringResource(R.string.sk_dash_remove), d.columns.sumOf { it.cards.size } > 1, destructive = true) { chosen = null; cards(column.cards.filterIndexed { n, _ -> n != c.card }) }
            }
            val part = skDashShare(heights, c.card)
            if (card.height == SK_DASH_REST) ValueRow(stringResource(R.string.sk_dash_height), stringResource(R.string.sk_dash_rest) + " · " + sized(part, screenH), level = 0, icon = Icons.Rounded.Height)
            else StepRow(stringResource(R.string.sk_dash_height), card.height, sized(part, screenH), SK_DASH_MIN, SK_DASH_MAX, level = 0, icon = Icons.Rounded.Height) {
                cards(column.cards.with(c.card, card.copy(height = it)))
            }
        }
        is Chosen.Column -> {
            val column = d.columns.getOrNull(c.column)
            if (column == null) { chosen = null; return }
            val widths = d.columns.map { it.width }
            PillRow(level = 0) {
                SmallPill(stringResource(R.string.sk_dash_left), c.column > 0) { columns(d.columns.swapped(c.column, c.column - 1)); chosen = Chosen.Column(c.column - 1) }
                SmallPill(stringResource(R.string.sk_dash_right), c.column < d.columns.lastIndex) { columns(d.columns.swapped(c.column, c.column + 1)); chosen = Chosen.Column(c.column + 1) }
                if (column.width != SK_DASH_REST) SmallPill(stringResource(R.string.sk_dash_take_rest)) {
                    columns(d.columns.mapIndexed { n, e -> if (n == c.column) e.copy(width = SK_DASH_REST) else if (e.width == SK_DASH_REST) e.copy(width = Math.round(skDashShare(widths, n))) else e })
                }
                SmallPill(stringResource(R.string.sk_dash_remove), d.columns.size > 1, destructive = true) { chosen = null; columns(d.columns.filterIndexed { n, _ -> n != c.column }) }
            }
            val share = skDashShare(widths, c.column)
            val title = stringResource(R.string.sk_dash_column, c.column + 1)
            if (column.width == SK_DASH_REST) ValueRow(title, stringResource(R.string.sk_dash_rest) + " · " + sized(share, screenW), level = 0, icon = Icons.Rounded.ViewColumn, tint = SkRole.ICON_CONTACT)
            else StepRow(title, column.width, sized(share, screenW), SK_DASH_MIN, SK_DASH_MAX, level = 0, icon = Icons.Rounded.ViewColumn, tint = SkRole.ICON_CONTACT) {
                columns(d.columns.with(c.column, column.copy(width = it)))
            }
        }
        Chosen.Clock -> {
            if (!d.clock) { chosen = null; return }
            PillRow(level = 0) {
                SkPill(stringResource(R.string.sk_dash_form, d.form + 1, stringResource(FORM_NAMES[d.form])), main = true, opens = true, icon = Icons.Rounded.Schedule,
                    iconTint = SkUi.color(SkRole.ICON_VIEW), textSize = noteSp()) { pickForm = true }
            }
            SpotRows(d.spot, level = 0) { SkDash.store(d.copy(spot = it)) }
        }
        null -> RowNote(stringResource(R.string.sk_dash_bar_hint), level = 0)
    }
}

/** In upstream's "Car screen" page, where its dashboard controls stood: where they are now. */
@Composable
fun SkDashMoved() {
    Text(stringResource(R.string.sk_dash_moved), style = androidx.compose.material3.MaterialTheme.typography.bodySmall, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
    Spacer(Modifier.height(12.dp))
}
