package shiroikuma.kuruma

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.prototux.aare.R

// The few places where upstream's phone screens call into the fork. Each is one line there.

/** The frame of a card of the phone UI: the card-frame role at its set width; nothing at 0. */
fun Modifier.skCardFrame(shape: Shape): Modifier = composed {
    if (!LocalSkActive.current) return@composed this
    val width = SkUi.dp(SkSize.CARD_FRAME)
    if (width.value <= 0f) this else border(width, SkUi.color(SkRole.CARD_FRAME), shape)
}

/**
 * The colour of a settings category's icon in the home list, by what the category is about: a
 * column of icons all in one yellow is read by nobody.
 */
@Composable
fun skPageTint(page: String): Color = SkUi.color(
    when (page) {
        "CAR_SCREEN", "APPS" -> SkRole.SEC_FRAME
        "ASSISTANT", "MESSAGES" -> SkRole.ICON_MESSAGE
        "AUDIO", "CONNECTION" -> SkRole.ICON_CALL
        "CAR_DATA", "HOME_ACTIONS" -> SkRole.ICON_SHARE
        "ADVANCED" -> SkRole.SEC_WARN
        else -> SkRole.ICON_VIEW
    },
)

/**
 * The settings cog of the phone's main screen: a long press opens the 白い熊 車 UI page at once.
 * The main screen is itself the list of the app's settings, so a tap opens the page too.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SkUiCog(onOpen: () -> Unit) {
    Box(Modifier.clip(CircleShape).combinedClickable(onLongClick = onOpen, onLongClickLabel = stringResource(R.string.sk_ui_title), onClick = onOpen).padding(10.dp)) {
        Icon(Icons.Rounded.Settings, stringResource(R.string.sk_ui_title), tint = SkUi.color(SkRole.ICON_BUTTON), modifier = Modifier.size(28.dp))
    }
}

/** The entry of the page in the home list: the thick pill, as the main action of that screen. */
@Composable
fun SkUiEntry(onOpen: () -> Unit) {
    SkPill(stringResource(R.string.sk_ui_title), main = true, opens = true, icon = Icons.Rounded.Palette, iconTint = SkUi.color(SkRole.SEC_BASE), onClick = onOpen)
}

/** The frame around a drop-down menu: the menu-frame role at its set width; none at 0. */
@Composable
fun skMenuBorder(): androidx.compose.foundation.BorderStroke? {
    val width = SkUi.dp(SkSize.MENU_FRAME)
    return if (width.value <= 0f) null else androidx.compose.foundation.BorderStroke(width, SkUi.color(SkRole.MENU_FRAME))
}

/** Upstream's list of contributors on the About page: not shown in the fork (白い熊, 2026-12-04). The list of open-source components stays. */
const val SK_UPSTREAM_THANKS = false

/** Upstream's export and import of one JSON file under Advanced: not shown, the UI page has "Export / Import" (白い熊, 2026-12-04). */
const val SK_UPSTREAM_BACKUP_CARD = false

/**
 * A navigation app is for driving (白い熊, 2026-12-21): a phone app that is one is shown while driving
 * unless another rule was chosen for it, and a hosted one's parked-only buttons work while driving.
 */
const val SK_NAVIGATION_SHOWN_BY_DEFAULT = true

/** The clock of the car's bar in the fork's theme: its own colour, size, weight and font. */
@androidx.compose.runtime.Composable
fun SkCarClock(text: String) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val id = SkUi.font(SkFont.CAR_CLOCK)
    val family = androidx.compose.runtime.remember(id, SkUi.fontRevision) { SkFonts.family(context, id) }
    androidx.compose.material3.Text(
        text, color = SkUi.color(SkRole.CAR_CLOCK), fontFamily = family, maxLines = 1, softWrap = false,
        modifier = androidx.compose.ui.Modifier.skBarItem(SkBarKind.CLOCK),
        fontSize = androidx.compose.ui.unit.TextUnit(SkUi.size(SkSize.CAR_CLOCK_SIZE).toFloat(), androidx.compose.ui.unit.TextUnitType.Sp),
        fontWeight = androidx.compose.ui.text.font.FontWeight(SkUi.size(SkSize.CAR_CLOCK_WEIGHT)),
    )
}

/**
 * The places of the car screen that show a time of day, each with its own switch on the UI page,
 * “24-hour time” (白い熊, 2026-12-22: “These should all be settable separately.”). A switch that is
 * on gives 24-hour time there; off, the phone's 12/24-hour setting decides, as upstream does.
 */
enum class SkClockPlace {
    /** The clock of the bar (`Clock` in `CarShell.kt`). */
    BAR,
    /** The plain clock card of the home screen (`DashCards.kt`). */
    CARD,
    /** The arrival time on the navigation card (`DashCards.kt`). */
    ARRIVAL,
    /** The clock's styles and the custom cards (`clockData` in `FaceView.kt`); a card that names its own time pattern keeps it. */
    FACES,
}

const val SK_CLOCK_ALL = 0b1111

fun skClockHas(mask: Int, place: SkClockPlace): Boolean = mask and (1 shl place.ordinal) != 0

fun skClockSet(mask: Int, place: SkClockPlace, on: Boolean): Int =
    (if (on) mask or (1 shl place.ordinal) else mask and (1 shl place.ordinal).inv()) and SK_CLOCK_ALL

/** Whether [place] shows 24-hour time: its switch, or else the phone's setting. */
fun sk24Hour(context: android.content.Context, place: SkClockPlace): Boolean =
    SkUi.clock24(place) || android.text.format.DateFormat.is24HourFormat(context)

/** The arrival time as the navigation card writes it in full: "17:05" with its switch on, else the phone's own time format. */
fun skArrivalTime(context: android.content.Context, millis: Long): String =
    if (SkUi.clock24(SkClockPlace.ARRIVAL)) android.text.format.DateFormat.format("H:mm", millis).toString()
    else android.text.format.DateFormat.getTimeFormat(context).format(millis)
