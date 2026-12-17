package shiroikuma.kuruma

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.prototux.aare.R

/** One row of the Apps page's app list, as the filter head counts and narrows it. */
data class SkAppEntry(val key: String, val label: String, val pkg: String?, val kind: String, val visible: Boolean)

/**
 * The filter look on the Apps page's list “In the car's app list” (白い熊, 2026-12-17: “Go. The apps
 * to also be searchable by app ID.”). States: in the car (switch on) / hidden (switch off); kinds:
 * navigation and car apps, media, messaging, 白い熊 車's own entries; 族: the sister apps, and
 * 白い熊 車's own entries with them; sort: the list's order or by name (within each kind — the
 * headings stay, and 白い熊 車's own entries keep their order, as settings hang under them).
 *
 * The search field, the share bar and the row stand above the list and stay there
 * ([SkAppsHead]); the fold-under is the list's first item and scrolls away with it
 * ([SkAppsFoldUnder]). Upstream's rows ask [shows] and [showsGroup]. What is chosen lasts while the
 * app runs; the fold-under's open state, its size, the order and the pins are kept.
 */
object SkAppsFilter {
    const val SCREEN = "apps"
    const val NAV = "nav"
    const val MEDIA = "media"
    const val MESSAGING = "msg"
    const val OWN = "own"
    private val KINDS = listOf(NAV, MEDIA, MESSAGING, OWN)

    var query by mutableStateOf("")
    /** "on" (in the car), "off" (hidden), or null for all. */
    var state by mutableStateOf<String?>(null)
    var kinds by mutableStateOf<Set<String>>(emptySet())
    var sister by mutableStateOf(false)
    var byName by mutableStateOf(false)
    var entries by mutableStateOf<List<SkAppEntry>>(emptyList())

    val head: SkFilterHeadState by lazy { SkFilterHeadState(SCREEN) }

    val anythingOn: Boolean get() = state != null || kinds.isNotEmpty() || sister || byName || query.isNotBlank()

    fun clear() { query = ""; state = null; kinds = emptySet(); sister = false; byName = false }

    /** A sister app: one of 白い熊's own (`shiroikuma.…`), and 白い熊 車's own entries. */
    private fun isSister(e: SkAppEntry) = e.kind == OWN || e.pkg?.startsWith("shiroikuma.") == true

    private fun passes(e: SkAppEntry): Boolean {
        val q = query.trim()
        return (q.isEmpty() || e.label.contains(q, ignoreCase = true) || e.pkg?.contains(q, ignoreCase = true) == true) &&
            (state == null || (state == "on") == e.visible) &&
            (kinds.isEmpty() || e.kind in kinds) &&
            (!sister || isSister(e))
    }

    private val shown: Set<String> get() = entries.filter(::passes).mapTo(HashSet()) { it.key }

    /** Whether the row of [key] is shown. A key the head does not know yet is shown. */
    fun shows(key: String): Boolean = entries.none { it.key == key } || key in shown

    /** Whether any row of [kind] is shown — its heading goes with its last row. */
    fun showsGroup(kind: String): Boolean = entries.none { it.kind == kind } || entries.any { it.kind == kind && passes(it) }

    /** Whether nothing narrows the list: upstream's “no navigation app” line stays for the list as it is. */
    val idle: Boolean get() = !anythingOn

    /** [list] in the chosen order: as it comes, or by name. */
    fun <T> sorted(list: List<T>, label: (T) -> String): List<T> = if (byName) list.sortedBy { label(it).lowercase() } else list

    internal fun toggleKind(kind: String) { kinds = if (kind in kinds) kinds - kind else kinds + kind }
    internal fun found() = entries.count(::passes)
    internal fun kindOrder() = KINDS
}

/** Hands the rows to the head; called from the Apps card each time its rows change. */
@Composable
fun SkAppsEntries(
    car: List<Pair<String, String>>,
    media: List<Pair<String, String>>,
    messaging: List<Pair<String, String>>,
    hidden: Set<String>,
    phoneId: String,
    notificationsId: String,
    phoneScreen: Boolean,
    browser: Boolean,
    videos: Boolean,
) {
    val own = listOf(
        SkAppEntry(phoneId, stringResource(R.string.setup_app_entry_phone), null, SkAppsFilter.OWN, phoneId !in hidden),
        SkAppEntry(notificationsId, stringResource(R.string.setup_app_entry_notifications), null, SkAppsFilter.OWN, notificationsId !in hidden),
        SkAppEntry("phone_screen", stringResource(R.string.phone_section_title), null, SkAppsFilter.OWN, phoneScreen),
        SkAppEntry("browser", stringResource(R.string.browser_app_label), null, SkAppsFilter.OWN, browser),
        SkAppEntry("videos", stringResource(R.string.videos_app_label), null, SkAppsFilter.OWN, videos),
    )
    fun of(list: List<Pair<String, String>>, kind: String) = list.map { (pkg, label) -> SkAppEntry(pkg, label, pkg, kind, pkg !in hidden) }
    val all = of(car, SkAppsFilter.NAV) + of(media, SkAppsFilter.MEDIA) + of(messaging, SkAppsFilter.MESSAGING) + own
    SideEffect { if (SkAppsFilter.entries != all) SkAppsFilter.entries = all }
}

private class Look(
    val states: List<SkFilterState>,
    val groups: List<SkFilterGroup>,
    val tokens: List<SkFilterItem>,
)

@Composable
private fun look(): Look {
    val f = SkAppsFilter
    val entries = f.entries
    val inCar = SkUi.color(SkRole.FILTER_IN_CAR)
    val hiddenColor = SkUi.color(SkRole.FILTER_HIDDEN)
    val base = SkUi.color(SkRole.FILTER_ON)
    val kindColor = SkUi.color(SkRole.FILTER_KIND)
    val onLabel = stringResource(R.string.sk_flt_apps_in_car)
    val offLabel = stringResource(R.string.sk_flt_apps_hidden)
    val states = listOf(
        SkFilterState("on", onLabel, inCar, Icons.Rounded.CheckCircle, entries.count { it.visible }),
        SkFilterState("off", offLabel, hiddenColor, Icons.Rounded.VisibilityOff, entries.count { !it.visible }),
    )
    val stateItems = listOf(
        SkFilterItem("all", stringResource(R.string.sk_flt_all), base, Icons.Rounded.GridView, entries.size, on = f.state == null, fixed = true,
            note = stringResource(R.string.sk_flt_apps_all_note)) { f.state = null },
        SkFilterItem("on", onLabel, inCar, Icons.Rounded.CheckCircle, states[0].count, on = f.state == "on",
            note = stringResource(R.string.sk_flt_apps_in_car_note)) { f.state = if (f.state == "on") null else "on" },
        SkFilterItem("off", offLabel, hiddenColor, Icons.Rounded.VisibilityOff, states[1].count, on = f.state == "off",
            note = stringResource(R.string.sk_flt_apps_hidden_note)) { f.state = if (f.state == "off") null else "off" },
    )
    val kindLabels = mapOf(
        SkAppsFilter.NAV to (stringResource(R.string.sk_flt_apps_kind_nav) to Icons.Rounded.Navigation),
        SkAppsFilter.MEDIA to (stringResource(R.string.setup_app_group_media) to Icons.Rounded.MusicNote),
        SkAppsFilter.MESSAGING to (stringResource(R.string.setup_app_group_messaging) to Icons.AutoMirrored.Rounded.Chat),
        SkAppsFilter.OWN to (stringResource(R.string.setup_app_group_aare) to Icons.Rounded.DirectionsCar),
    )
    val kindNote = stringResource(R.string.sk_flt_apps_kind_note)
    val kindItems = f.kindOrder().map { k ->
        val (label, icon) = kindLabels.getValue(k)
        SkFilterItem("kind_$k", label, kindColor, icon, entries.count { it.kind == k }, on = k in f.kinds, note = kindNote) { f.toggleKind(k) }
    }
    val sortOrder = SkFilterItem("sort_list", stringResource(R.string.sk_flt_sort_list), base, Icons.AutoMirrored.Rounded.Sort, on = !f.byName,
        note = stringResource(R.string.sk_flt_sort_list_note)) { f.byName = false }
    val sortName = SkFilterItem("sort_name", stringResource(R.string.sk_flt_sort_name), base, Icons.Rounded.SortByAlpha, on = f.byName,
        note = stringResource(R.string.sk_flt_sort_name_note)) { f.byName = !f.byName }
    val groups = listOf(
        SkFilterGroup("state", stringResource(R.string.sk_flt_state), base, Icons.Rounded.Apps, stateItems),
        SkFilterGroup("kind", stringResource(R.string.sk_flt_apps_kind), kindColor, Icons.Rounded.Category, kindItems),
        SkFilterGroup(SkFilterLayout.LAST_GROUP, stringResource(R.string.sk_flt_sort), base, Icons.AutoMirrored.Rounded.Sort, listOf(sortOrder, sortName)),
    )
    // Only what is on: the chosen state, the kinds, a sort order that is not the default.
    val tokens = buildList {
        stateItems.firstOrNull { it.on && !it.fixed }?.let { add(it.copy(onToggle = { f.state = null })) }
        kindItems.filter { it.on }.forEach { add(it) }
        if (f.byName) add(sortName.copy(onToggle = { f.byName = false }))
    }
    return Look(states, groups, tokens)
}

/** The search field, the share bar and the filter row, above the Apps page's list. */
@Composable
fun SkAppsHead(onOpenUiPage: () -> Unit) {
    val f = SkAppsFilter
    val head = f.head
    head.defaultPins = listOf("kind_${SkAppsFilter.NAV}", "kind_${SkAppsFilter.MEDIA}", "kind_${SkAppsFilter.MESSAGING}")
    val encoded = SkUi.filterLayout
    LaunchedEffect(encoded) { head.reload(encoded) }
    val look = look()
    Column(
        Modifier.fillMaxWidth().background(SkUi.color(SkRole.GROUND)).padding(start = 20.dp, end = 20.dp, bottom = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        SkFilterSearchField(
            query = f.query, onQueryChange = { f.query = it }, hint = stringResource(R.string.sk_flt_apps_search),
            found = f.found(), total = f.entries.size, anythingOn = f.anythingOn, onClearAll = { f.clear() },
        )
        SkFilterShareBar(look.states, f.state, onChoose = { f.state = it })
        SkFilterRow(head, look.tokens, look.groups, sister = f.sister, onSister = { f.sister = !f.sister })
    }
    SkFilterDragLayer(head, onOpenUiPage)
}

/** The fold-under, the list's first item while it is open. */
@Composable
fun SkAppsFoldUnder() {
    SkFilterFoldUnder(SkAppsFilter.head, look().groups, onClear = { SkAppsFilter.clear() })
}

/** The preview of the UI page's section “Filters”: a share bar, a chosen chip, a chip that is off, a pinned kind. */
@Composable
fun SkFiltersPreview() {
    val inCar = SkUi.color(SkRole.FILTER_IN_CAR)
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SkFilterShareBar(
            listOf(
                SkFilterState("on", stringResource(R.string.sk_flt_apps_in_car), inCar, Icons.Rounded.CheckCircle, 8),
                SkFilterState("off", stringResource(R.string.sk_flt_apps_hidden), SkUi.color(SkRole.FILTER_HIDDEN), Icons.Rounded.VisibilityOff, 7),
            ),
            chosen = "on", onChoose = {},
        )
        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SkFilterChip(stringResource(R.string.sk_flt_apps_in_car), inCar, on = true, onClick = {}, icon = Icons.Rounded.CheckCircle, closable = true)
            SkFilterChip(stringResource(R.string.setup_app_group_media), SkUi.color(SkRole.FILTER_KIND), on = false, onClick = {}, icon = Icons.Rounded.MusicNote, count = 5)
        }
    }
}
