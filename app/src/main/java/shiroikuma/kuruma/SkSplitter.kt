package shiroikuma.kuruma

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import net.prototux.aare.R

/** The least and the most of the screen's height the pinned preview takes, per cent. */
internal const val SK_PREVIEW_MIN = 12
internal const val SK_PREVIEW_MAX = 80

/** Until its handle is dragged: half the screen, and more for the dashboard, whose preview has the editor's bar under it. */
internal fun skPreviewDefault(section: String): Int = if (section == "dashboard") 72 else 50

/**
 * The share of the [screen] to remember for a preview dragged to [height], whose whole content is
 * [content] high (all px). Dragged down to the end of the content it means "show all of it", also
 * when the content grows later, so that is remembered as the most there is.
 */
internal fun skPreviewShare(height: Int, content: Int, screen: Int): Int =
    if (height >= content || screen <= 0) SK_PREVIEW_MAX else (height * 100f / screen).roundToInt().coerceIn(SK_PREVIEW_MIN, SK_PREVIEW_MAX)

/** The stored heights, "section:percent" with commas between them; what cannot be read is left out. */
internal fun skPreviewHeights(stored: String): Map<String, Int> = stored.split(',').mapNotNull { e ->
    val percent = e.substringAfter(':', "").toIntOrNull() ?: return@mapNotNull null
    e.substringBefore(':').takeIf { it.isNotBlank() }?.let { it to percent.coerceIn(SK_PREVIEW_MIN, SK_PREVIEW_MAX) }
}.toMap()

/**
 * The line between the pinned preview and the rows, with a handle in its middle: dragged, it makes
 * the preview higher or lower. [onDrag] gets the distance from where the finger went down, px. The
 * finger is followed on the screen, not within the handle, which moves under it.
 */
@Composable
internal fun SkSplitter(onStart: () -> Unit, onDrag: (Float) -> Unit, onEnd: () -> Unit) {
    val start by rememberUpdatedState(onStart)
    val move by rememberUpdatedState(onDrag)
    val end by rememberUpdatedState(onEnd)
    val place = remember { arrayOfNulls<LayoutCoordinates>(1) }
    val label = stringResource(R.string.sk_ui_preview_handle)
    Box(
        Modifier.fillMaxWidth().height(30.dp).onGloballyPositioned { place[0] = it }.semantics { contentDescription = label }
            .pointerInput(Unit) {
                awaitEachGesture {
                    fun onScreen(p: androidx.compose.ui.geometry.Offset): Float? = place[0]?.takeIf { it.isAttached }?.localToRoot(p)?.y
                    val down = awaitFirstDown()
                    down.consume()
                    val from = onScreen(down.position) ?: return@awaitEachGesture
                    start()
                    try {
                        drag(down.id) { change -> change.consume(); onScreen(change.position)?.let { move(it - from) } }
                    } finally { end() }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        SkDivider()
        val accent = SkUi.color(SkRole.ACCENT)
        Box(
            Modifier.size(76.dp, 18.dp).background(SkUi.color(SkRole.GROUND), skPillShape()).border(2.dp, accent, skPillShape()),
            contentAlignment = Alignment.Center,
        ) { Box(Modifier.width(30.dp).height(3.dp).background(accent, skPillShape())) }
    }
}
