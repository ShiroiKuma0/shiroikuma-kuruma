package shiroikuma.kuruma

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import net.prototux.aare.faces.FaceStore
import net.prototux.aare.ui.car.DashCard
import net.prototux.aare.ui.car.DashNode
import net.prototux.aare.ui.car.SplitAxis
import org.json.JSONArray
import org.json.JSONObject

/**
 * The dashboard of the UI page (白い熊, 2026-12-23): the car's home screen as columns of any width,
 * each a stack of cards of any height, and the kanji clock laid over the map. It is one arrangement
 * for every car; while it is on, upstream's "Dashboard layout" and "Cards" are not shown.
 *
 * The sizes are per cent: a column's width of the screen, a card's height of its column. In each
 * list exactly one entry has size 0 — it takes the rest.
 */
data class SkDashCard(val card: String, val height: Int)

data class SkDashColumn(val width: Int, val cards: List<SkDashCard>)

/** Where the clock stands over the map: the corner, the distance from the edges and the box, in per cent of the map card. */
data class SkClockSpot(val corner: Int, val margin: Int, val width: Int, val height: Int)

/** A navigation app with its own spot. [app] is the car's id of the app, [label] its name when it was last seen. */
data class SkAppSpot(val app: String, val label: String, val spot: SkClockSpot)

data class SkDashboard(
    val on: Boolean = true,
    val columns: List<SkDashColumn> = listOf(
        SkDashColumn(SK_DASH_REST, listOf(SkDashCard(DashCard.MAP.id, SK_DASH_REST))),
        SkDashColumn(16, listOf(SkDashCard(DashCard.MEDIA.id, 60), SkDashCard(DashCard.CLOCK.id, SK_DASH_REST))),
    ),
    val clock: Boolean = false,
    /** The kanji clock's form over the map, one of `SK_KANJI_FORMS`: its own, apart from the card's. */
    val form: Int = SK_KANJI_WIDE_LINE,
    val look: Int = SK_LOOK_OUTLINE,
    val boxOpacity: Int = 70,
    val spot: SkClockSpot = SkClockSpot(SK_CORNER_TOP_LEFT, 2, 30, 34),
    val apps: List<SkAppSpot> = emptyList(),
    /** Whether the preview on the UI page is folded away: in the car the dashboard itself is the preview. */
    val folded: Boolean = false,
)

/** The size of the entry that takes the rest of its list. */
const val SK_DASH_REST = 0
const val SK_DASH_MIN = 5
const val SK_DASH_MAX = 90

const val SK_CORNER_TOP_LEFT = 0
const val SK_CORNER_TOP_RIGHT = 1
const val SK_CORNER_BOTTOM_LEFT = 2
const val SK_CORNER_BOTTOM_RIGHT = 3

const val SK_LOOK_OUTLINE = 0
const val SK_LOOK_BOX = 1

/** Sizes into their range, and exactly one entry that takes the rest: the first that says so, else the last. */
private fun <T> oneRest(list: List<T>, size: (T) -> Int, with: (T, Int) -> T): List<T> {
    val rest = list.indexOfFirst { size(it) == SK_DASH_REST }.let { if (it < 0) list.lastIndex else it }
    return list.mapIndexed { i, e -> with(e, if (i == rest) SK_DASH_REST else size(e).let { if (it == SK_DASH_REST) 20 else it }.coerceIn(SK_DASH_MIN, SK_DASH_MAX)) }
}

fun SkClockSpot.normalized() = SkClockSpot(corner.coerceIn(0, 3), margin.coerceIn(0, 20), width.coerceIn(10, 100), height.coerceIn(10, 100))

/** An arrangement that can be drawn: at least one column, no column without a card, the sizes and the rests in order. */
fun SkDashboard.normalized(): SkDashboard {
    val filled = columns.filter { it.cards.any { c -> c.card.isNotBlank() } }
        .map { col -> col.copy(cards = oneRest(col.cards.filter { it.card.isNotBlank() }, { it.height }) { c, h -> c.copy(height = h) }) }
    return copy(
        columns = oneRest(filled.ifEmpty { SkDashboard().columns }, { it.width }) { c, w -> c.copy(width = w) },
        form = form.coerceIn(0, SK_KANJI_FORMS - 1),
        look = if (look == SK_LOOK_BOX) SK_LOOK_BOX else SK_LOOK_OUTLINE,
        boxOpacity = boxOpacity.coerceIn(0, 100),
        spot = spot.normalized(),
        apps = apps.filter { it.app.isNotBlank() }.distinctBy { it.app }.map { it.copy(spot = it.spot.normalized()) },
    )
}

/** The share an entry takes among [sizes]: its per cent, or for the one that takes the rest what the others leave. */
fun skDashShare(sizes: List<Int>, index: Int): Float =
    if (sizes[index] != SK_DASH_REST) sizes[index].toFloat() else (100 - sizes.sum()).coerceAtLeast(SK_DASH_MIN).toFloat()

/**
 * The sizes of a list after the border under entry [index] moved by [delta] per cent (down or to the
 * right when positive). An entry with a size of its own takes the change; the one that takes the
 * rest follows by itself. Neither side of the border falls under [SK_DASH_MIN].
 */
fun skDashResized(sizes: List<Int>, index: Int, delta: Int): List<Int> {
    if (index !in 0 until sizes.lastIndex) return sizes
    val low = (SK_DASH_MIN - skDashShare(sizes, index)).toInt().coerceAtMost(0)
    val high = (skDashShare(sizes, index + 1) - SK_DASH_MIN).toInt().coerceAtLeast(0)
    val d = delta.coerceIn(low, high)
    return sizes.mapIndexed { i, s ->
        when {
            s == SK_DASH_REST -> s
            i == index -> (s + d).coerceIn(SK_DASH_MIN, SK_DASH_MAX)
            i == index + 1 -> (s - d).coerceIn(SK_DASH_MIN, SK_DASH_MAX)
            else -> s
        }
    }
}

/** The entry whose size a drag of the border under [index] changes: the upper or left one, unless it takes the rest. */
fun skDashResizes(sizes: List<Int>, index: Int): Int = if (sizes[index] != SK_DASH_REST) index else index + 1

/** A place among [size] entries, counted before the entry [from] is taken out, as its place after. */
private fun placeAfter(from: Int, to: Int, size: Int): Int = (if (to > from) to - 1 else to).coerceIn(0, size - 1)

/** Column [from] moved to stand before the column that is at [to] now ([to] = the number of columns: at the end). */
fun SkDashboard.movedColumn(from: Int, to: Int): SkDashboard {
    if (from !in columns.indices) return this
    val list = columns.toMutableList()
    val column = list.removeAt(from)
    list.add(placeAfter(from, to, columns.size), column)
    return copy(columns = list).normalized()
}

/** Card [card] of column [column] moved into column [toColumn], before the card that is at [toIndex] there now. */
fun SkDashboard.movedCard(column: Int, card: Int, toColumn: Int, toIndex: Int): SkDashboard {
    val moved = columns.getOrNull(column)?.cards?.getOrNull(card) ?: return this
    if (toColumn !in columns.indices) return this
    val next = columns.mapIndexed { i, c ->
        val cards = c.cards.toMutableList()
        if (i == column) cards.removeAt(card)
        if (i == toColumn) {
            // In its own column the card keeps its height; in another it comes with a height of its own.
            if (i == column) cards.add(placeAfter(card, toIndex, c.cards.size), moved)
            else cards.add(toIndex.coerceIn(0, cards.size), if (moved.height == SK_DASH_REST) moved.copy(height = 30) else moved)
        }
        c.copy(cards = cards)
    }
    return copy(columns = next).normalized()
}

/** Card [card] of column [column] made a column of its own, before the column that is at [at] now. */
fun SkDashboard.cardToNewColumn(column: Int, card: Int, at: Int): SkDashboard {
    val moved = columns.getOrNull(column)?.cards?.getOrNull(card) ?: return this
    val next = ArrayList<SkDashColumn>()
    columns.forEachIndexed { i, c ->
        if (i == at) next.add(SkDashColumn(15, listOf(moved.copy(height = SK_DASH_REST))))
        next.add(if (i == column) c.copy(cards = c.cards.filterIndexed { n, _ -> n != card }) else c)
    }
    if (at >= columns.size) next.add(SkDashColumn(15, listOf(moved.copy(height = SK_DASH_REST))))
    return copy(columns = next).normalized()
}

/**
 * The tree upstream's dashboard draws, from this arrangement. A card with nothing to show
 * ([shows]) gives its height to the others of its column, a column left empty its width to the
 * other columns. Null when it is off or nothing is left to show: upstream's own layout is drawn.
 */
internal fun SkDashboard.tree(shows: (String) -> Boolean): DashNode? {
    if (!on) return null
    val used = HashMap<String, Int>()
    // The first slot of a card carries the card's id, so that the map keeps its surface when the arrangement changes.
    fun leaf(card: String): DashNode.Leaf {
        val n = (used[card] ?: 0) + 1
        used[card] = n
        return DashNode.Leaf(id = if (n == 1) card else "$card#$n", cardId = card)
    }
    val built = columns.mapIndexedNotNull { i, column ->
        val heights = column.cards.map { it.height }
        val shown = column.cards.indices.filter { shows(column.cards[it].card) }
        val node: DashNode = when (shown.size) {
            0 -> return@mapIndexedNotNull null
            1 -> leaf(column.cards[shown[0]].card)
            else -> DashNode.Split(SplitAxis.VERTICAL, shown.map { leaf(column.cards[it].card) }, shown.map { skDashShare(heights, it) })
        }
        node to skDashShare(columns.map { it.width }, i)
    }
    return when (built.size) {
        0 -> null
        1 -> built[0].first
        else -> DashNode.Split(SplitAxis.HORIZONTAL, built.map { it.first }, built.map { it.second })
    }
}

/** The clock's box over a map card of [mapWidth] × [mapHeight]: left, top, width, height, in the map's own measure. */
fun SkClockSpot.box(mapWidth: Float, mapHeight: Float): FloatArray {
    val gap = minOf(mapWidth, mapHeight) * margin / 100f
    val w = (mapWidth * width / 100f).coerceAtMost(mapWidth - 2 * gap).coerceAtLeast(0f)
    val h = (mapHeight * height / 100f).coerceAtMost(mapHeight - 2 * gap).coerceAtLeast(0f)
    val right = corner == SK_CORNER_TOP_RIGHT || corner == SK_CORNER_BOTTOM_RIGHT
    val bottom = corner == SK_CORNER_BOTTOM_LEFT || corner == SK_CORNER_BOTTOM_RIGHT
    return floatArrayOf(if (right) mapWidth - gap - w else gap, if (bottom) mapHeight - gap - h else gap, w, h)
}

/** The spot for the navigation app [app]: its own when it has one, else the general one. */
fun SkDashboard.spotFor(app: String?): SkClockSpot = apps.firstOrNull { it.app == app }?.spot ?: spot

/**
 * A named layout of the car's home screen (白い熊, 2026-12-23): the arrangement with its clock over the
 * map, the clock of its clock card, and optionally a picture of the car's screen for the lists.
 * [dash]'s own `on` and `folded` are not read: both are the page's, one for all layouts.
 */
data class SkLayout(
    val id: String,
    val name: String,
    /** The file of its screenshot in [SkLayoutPictures.dir]; empty = drawn from the arrangement. */
    val picture: String = "",
    /** The clock card shows the kanji clock in [kanjiForm]; else upstream's style [face]. */
    val kanji: Boolean = true,
    val kanjiForm: Int = SK_KANJI_LOW,
    val face: String = FaceStore.PLAIN_CLOCK,
    val dash: SkDashboard = SkDashboard(),
)

/** The name of the first layout, which the arrangement of the builds before became. */
const val SK_FIRST_LAYOUT = "一"
const val SK_LAYOUTS_MAX = 60
const val SK_LAYOUT_NAME_MAX = 40

/** What is stored: the switch, the fold, the layout in use and the layouts in their order. */
data class SkLayouts(val on: Boolean, val folded: Boolean, val active: String, val items: List<SkLayout>)

/** The layouts in order: at least one, ids unique, the values in their ranges, the one in use among them. Pure. */
fun SkLayouts.normalized(): SkLayouts {
    val good = items.filter { SK_LAYOUT_ID.matches(it.id) }.distinctBy { it.id }.take(SK_LAYOUTS_MAX).map {
        it.copy(
            name = it.name.trim().take(SK_LAYOUT_NAME_MAX).ifEmpty { SK_FIRST_LAYOUT },
            picture = it.picture.takeIf { p -> SK_LAYOUT_PICTURE.matches(p) && ".." !in p }.orEmpty(),
            kanjiForm = it.kanjiForm.coerceIn(0, SK_KANJI_FORMS - 1),
            face = it.face.takeIf { f -> f.length in 1..80 } ?: FaceStore.PLAIN_CLOCK,
            dash = it.dash.normalized().copy(on = true, folded = false),
        )
    }.ifEmpty { listOf(SkLayout("first", SK_FIRST_LAYOUT)) }
    return copy(items = good, active = if (good.any { it.id == active }) active else good[0].id)
}

private val SK_LAYOUT_ID = Regex("[a-z0-9]{1,24}")
private val SK_LAYOUT_PICTURE = Regex("[A-Za-z0-9_.-]{1,80}")

/** Layout [from] moved to the place [to] of the list. Pure. */
fun SkLayouts.moved(from: Int, to: Int): SkLayouts =
    if (from !in items.indices || to !in items.indices || from == to) this else copy(items = items.toMutableList().also { it.add(to, it.removeAt(from)) })

/** Without the layout [id]; the last one stays. When it was in use, the next one takes over (the one before, at the end). Pure. */
fun SkLayouts.without(id: String): SkLayouts {
    val at = items.indexOfFirst { it.id == id }
    if (at < 0 || items.size < 2) return this
    val left = items.filter { it.id != id }
    return copy(items = left, active = if (active == id) left[at.coerceAtMost(left.lastIndex)].id else active)
}

/** The store of the layouts: one JSON text in the UI page's preferences, mirrored into Compose state. */
object SkDash {
    var all by mutableStateOf(SkLayouts(true, false, "", emptyList()).normalized())
        private set

    /** The layout the UI page's preview edits; null follows the one in use. */
    private var editing by mutableStateOf<String?>(null)

    val layouts: List<SkLayout> get() = all.items
    val on: Boolean get() = all.on
    /** The layout the car shows. */
    val active: SkLayout get() = all.items.firstOrNull { it.id == all.active } ?: all.items[0]
    /** The layout the UI page works on. */
    val edited: SkLayout get() = all.items.firstOrNull { it.id == editing } ?: active
    /** Upstream's style of the clock card in the layout in use; null while the arrangement is off. */
    val face: String? get() = if (on) active.face else null

    /** The arrangement being edited, with the page's switch and fold in it. */
    val value: SkDashboard get() = edited.dash.copy(on = all.on, folded = all.folded)

    /** The car screen's room for the cards when a car last showed the dashboard, in dp; 0 before the first. */
    var screenWidth by mutableStateOf(0f)
        private set
    var screenHeight by mutableStateOf(0f)
        private set

    /** The navigation apps the car has had, id to name: what "Other position for an app" offers. */
    var seenApps by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    /** [encoded]: the layouts; null in a store of the builds before them, whose one arrangement [old] becomes the first layout with the clock card of [first]. */
    fun load(encoded: String?, old: String?, first: SkLayout, screen: String?, apps: String?) {
        all = decodeLayouts(encoded) ?: decode(old).let { d -> SkLayouts(d.on, d.folded, first.id, listOf(first.copy(dash = d))).normalized() }
        editing = null
        val parts = screen.orEmpty().split('x').mapNotNull { it.toFloatOrNull() }
        screenWidth = parts.getOrNull(0) ?: 0f
        screenHeight = parts.getOrNull(1) ?: 0f
        seenApps = runCatching { JSONObject(apps.orEmpty()).let { o -> o.keys().asSequence().associateWith { o.optString(it) } } }.getOrDefault(emptyMap())
    }

    private fun put(next: SkLayouts) {
        all = next.normalized()
        SkUi.storeLayouts(encodeLayouts(all))
    }

    private fun change(id: String, with: (SkLayout) -> SkLayout) = put(all.copy(items = all.items.map { if (it.id == id) with(it) else it }))

    /** Stores the arrangement being edited, at once. */
    fun store(next: SkDashboard) {
        val id = edited.id
        put(all.copy(on = next.on, folded = next.folded, items = all.items.map { if (it.id == id) it.copy(dash = next) else it }))
    }

    /** Shows the layout [id] in the car. [andEdit]: the UI page goes on with it too; else only while it edited the one in use. */
    fun use(id: String, andEdit: Boolean = false) {
        if (all.items.none { it.id == id }) return
        if (andEdit || editing == active.id) editing = null
        put(all.copy(active = id))
        SkUi.stockClockChanged()
    }

    fun edit(id: String) { editing = id }
    fun rename(id: String, name: String) = change(id) { it.copy(name = name) }
    fun move(from: Int, to: Int) = put(all.moved(from, to))
    fun picture(id: String, file: String) = change(id) { it.copy(picture = file) }

    /** The clock card's clock of the layout [id]: a kanji form, or upstream's style. */
    fun clockForm(id: String, form: Int) { change(id) { it.copy(kanji = true, kanjiForm = form) }; if (id == active.id) SkUi.stockClockChanged() }
    fun clockStock(id: String, face: String) { change(id) { it.copy(kanji = false, face = face) }; if (id == active.id) SkUi.stockClockChanged() }
    internal fun activeKanji(on: Boolean) = change(active.id) { it.copy(kanji = on) }

    /** Upstream's page "Clock and custom cards" chose the style [face]. */
    fun stockChosen(face: String) {
        SkUi.storeKanjiClock(false)
        if (on) change(active.id) { it.copy(face = face) }
    }

    /** A copy of [of] named [name], right after it, and edited from now on. [picture]: its own copy of the screenshot. */
    fun copyOf(of: SkLayout, name: String, picture: String = "") {
        if (all.items.size >= SK_LAYOUTS_MAX) return
        val id = "l" + System.currentTimeMillis().toString(36)
        val at = all.items.indexOfFirst { it.id == of.id } + 1
        put(all.copy(items = all.items.toMutableList().also { it.add(at, of.copy(id = id, name = name, picture = picture)) }))
        editing = id
    }

    fun delete(id: String) {
        val used = active.id
        if (editing == id) editing = null
        put(all.without(id))
        if (active.id != used) SkUi.stockClockChanged()
    }

    fun encodeLayouts(l: SkLayouts): String = JSONObject().apply {
        put("on", l.on); put("folded", l.folded); put("active", l.active)
        put("items", JSONArray(l.items.map {
            JSONObject().put("id", it.id).put("name", it.name).put("picture", it.picture).put("kanji", it.kanji).put("kanji_form", it.kanjiForm)
                .put("face", it.face).put("dash", JSONObject(encode(it.dash)))
        }))
    }.toString()

    /** Reads stored or imported layouts; null when there are none to read. A file is not trusted: every value passes [normalized]. */
    fun decodeLayouts(encoded: String?): SkLayouts? = runCatching {
        val o = JSONObject(encoded.orEmpty())
        val a = o.getJSONArray("items")
        val items = (0 until minOf(a.length(), SK_LAYOUTS_MAX)).mapNotNull { i ->
            val e = a.optJSONObject(i) ?: return@mapNotNull null
            SkLayout(e.optString("id"), e.optString("name"), e.optString("picture"), e.optBoolean("kanji", true), e.optInt("kanji_form", SK_KANJI_LOW),
                e.optString("face"), decode(e.optJSONObject("dash")?.toString()))
        }
        if (items.isEmpty()) null else SkLayouts(o.optBoolean("on", true), o.optBoolean("folded", false), o.optString("active"), items).normalized()
    }.getOrNull()

    /** Called by the car's dashboard with its room for the cards. */
    fun noteScreen(width: Float, height: Float) {
        if (kotlin.math.abs(width - screenWidth) < 1f && kotlin.math.abs(height - screenHeight) < 1f) return
        screenWidth = width
        screenHeight = height
        SkUi.storeDashScreen("${width.toInt()}x${height.toInt()}")
    }

    fun noteApp(id: String, label: String) {
        if (id.isBlank() || seenApps[id] == label) return
        seenApps = seenApps + (id to label)
        SkUi.storeDashApps(JSONObject(seenApps).toString())
    }

    private fun spot(o: JSONObject?, fallback: SkClockSpot) =
        if (o == null) fallback else SkClockSpot(o.optInt("corner", fallback.corner), o.optInt("margin", fallback.margin), o.optInt("width", fallback.width), o.optInt("height", fallback.height))

    private fun spot(s: SkClockSpot) = JSONObject().put("corner", s.corner).put("margin", s.margin).put("width", s.width).put("height", s.height)

    /** Reads an arrangement; anything unreadable gives the default one. A file is not trusted: every value passes [normalized]. */
    fun decode(encoded: String?): SkDashboard = runCatching {
        val o = JSONObject(encoded.orEmpty())
        val d = SkDashboard()
        val columns = o.optJSONArray("columns")?.let { a ->
            (0 until minOf(a.length(), 8)).mapNotNull { i ->
                val c = a.optJSONObject(i) ?: return@mapNotNull null
                val cards = c.optJSONArray("cards") ?: return@mapNotNull null
                SkDashColumn(c.optInt("width", SK_DASH_REST), (0 until minOf(cards.length(), 8)).mapNotNull { j ->
                    cards.optJSONObject(j)?.let { SkDashCard(it.optString("card").take(80), it.optInt("height", SK_DASH_REST)) }
                })
            }
        }
        val apps = o.optJSONArray("apps")?.let { a ->
            (0 until minOf(a.length(), 16)).mapNotNull { i ->
                a.optJSONObject(i)?.let { SkAppSpot(it.optString("app").take(200), it.optString("label").take(80), spot(it.optJSONObject("spot"), d.spot)) }
            }
        }
        SkDashboard(
            on = o.optBoolean("on", d.on), columns = columns ?: d.columns, clock = o.optBoolean("clock", d.clock), form = o.optInt("form", d.form),
            look = o.optInt("look", d.look), boxOpacity = o.optInt("box_opacity", d.boxOpacity), spot = spot(o.optJSONObject("spot"), d.spot),
            apps = apps ?: emptyList(), folded = o.optBoolean("folded", d.folded),
        ).normalized()
    }.getOrDefault(SkDashboard())

    fun encode(d: SkDashboard): String = JSONObject().apply {
        put("on", d.on)
        put("columns", JSONArray(d.columns.map { c -> JSONObject().put("width", c.width).put("cards", JSONArray(c.cards.map { JSONObject().put("card", it.card).put("height", it.height) })) }))
        put("clock", d.clock)
        put("form", d.form)
        put("look", d.look)
        put("box_opacity", d.boxOpacity)
        put("spot", spot(d.spot))
        put("apps", JSONArray(d.apps.map { JSONObject().put("app", it.app).put("label", it.label).put("spot", spot(it.spot)) }))
        put("folded", d.folded)
    }.toString()
}

/**
 * The hook of the car's dashboard: the tree to draw in place of upstream's layouts, or null while
 * the arrangement is off. [width] × [height] is the room for the cards, remembered for the preview
 * when [car] says that a car shows it.
 */
internal fun skDashTree(width: Float, height: Float, car: Boolean, shows: (String) -> Boolean): DashNode? {
    val dashboard = SkDash.active.dash.copy(on = SkDash.on)
    // Only a car's screen is remembered, never the phone's preview of one.
    if (car && width > 0f && height > 0f) SkDash.noteScreen(width, height)
    return dashboard.tree(shows)
}

/**
 * The kanji clock over the map card, drawn after the cards: [left], [top], [width] and [height] are
 * the map card's place in the dashboard, in dp. It takes no touches, so they reach the map.
 */
@Composable
fun SkMapClock(left: Float, top: Float, width: Float, height: Float, appId: String?, appLabel: String?) {
    val dashboard = SkDash.active.dash
    if (appId != null && appLabel != null) LaunchedEffect(appId, appLabel) { SkDash.noteApp(appId, appLabel) }
    if (!SkDash.on || !dashboard.clock) return
    val box = dashboard.spotFor(appId).box(width, height)
    if (box[2] < 8f || box[3] < 8f) return
    SkMapClockBox(Modifier.offset((left + box[0]).dp, (top + box[1]).dp).size(box[2].dp, box[3].dp), dashboard)
}

/** The clock in its box, in the chosen look: the characters with a black outline, or on a black box. */
@Composable
fun SkMapClockBox(modifier: Modifier, dashboard: SkDashboard, pad: androidx.compose.ui.unit.Dp = 8.dp) {
    if (dashboard.look == SK_LOOK_BOX) {
        Box(modifier.clip(RoundedCornerShape(10.dp)).background(Color.Black.copy(alpha = dashboard.boxOpacity / 100f))) {
            SkKanjiClock(Modifier.fillMaxSize(), dashboard.form, pad = pad)
        }
    } else SkKanjiClock(modifier, dashboard.form, outline = true, pad = pad)
}
