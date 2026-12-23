/*
 * 白い熊 車 (shiroikuma-kuruma): the named layouts of the car's home screen (白い熊, 2026-12-23) — their
 * pictures, the list on the UI page, the pictures on the phone's main screen while a car is
 * connected, and the car's own view of them, the app “白い熊 車” of its app list.
 */

package shiroikuma.kuruma

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DriveFileRenameOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.HideImage
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.prototux.aare.R
import net.prototux.aare.faces.FaceStore
import net.prototux.aare.ui.car.DashCard
import net.prototux.aare.ui.car.carClickable
import net.prototux.aare.ui.theme.forPhone
import net.prototux.aare.ui.theme.withAccent
import shiroikuma.kuruma.m3.DropdownMenuItem

/** The screenshots of the layouts: our own copies, named by layout and time, so that a new one is never the old one from memory. */
object SkLayoutPictures {
    private const val WIDEST = 1600
    private val shown = object : LinkedHashMap<String, ImageBitmap>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ImageBitmap>) = size > 12
    }

    fun dir(context: Context): File = File(context.filesDir, "layouts").apply { mkdirs() }

    private fun file(context: Context, name: String): File? = name.takeIf { it.isNotEmpty() }?.let { File(dir(context), File(it).name) }

    private fun newName() = "p" + System.currentTimeMillis().toString(36) + ".jpg"

    /** Copies the picture [from] for a layout, no wider than [WIDEST]; the name of the copy, or null when it is no picture. Not on the main thread. */
    fun take(context: Context, from: Uri): String? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(from)!!.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0) return null
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= WIDEST) sample *= 2
        val read = context.contentResolver.openInputStream(from)!!.use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample }) } ?: return null
        val picture = if (read.width <= WIDEST) read else Bitmap.createScaledBitmap(read, WIDEST, (read.height * WIDEST / read.width).coerceAtLeast(1), true)
        val name = newName()
        val part = File(dir(context), "$name.part")
        try {
            part.outputStream().use { picture.compress(Bitmap.CompressFormat.JPEG, 92, it) }
            if (part.renameTo(File(dir(context), name))) name else null
        } finally { part.delete() }
    }.getOrNull()

    /** A copy of the screenshot [name] for a duplicated layout; empty when there is none. */
    fun copy(context: Context, name: String): String = runCatching {
        val from = file(context, name)?.takeIf { it.isFile } ?: return ""
        newName().also { from.copyTo(File(dir(context), it)) }
    }.getOrDefault("")

    fun delete(context: Context, name: String) { file(context, name)?.delete(); synchronized(shown) { shown.remove(name) } }

    fun ready(name: String): ImageBitmap? = synchronized(shown) { shown[name] }

    fun load(context: Context, name: String): ImageBitmap? = ready(name) ?: runCatching {
        val f = file(context, name) ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.path, bounds)
        BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = if (bounds.outWidth > 1200) 2 else 1 })?.asImageBitmap()
    }.getOrNull()?.also { synchronized(shown) { shown[name] = it } }
}

/** The shape of the car's home screen as last seen, width against height; the Cadillac's while none was. */
fun skHomeAspect(): Float =
    if (SkDash.screenWidth > 0f && SkDash.screenHeight > 0f) (SkDash.screenWidth / SkDash.screenHeight).coerceIn(0.4f, 5f) else 3f

/** The layout as a picture: its screenshot, or drawn — its real arrangement and clocks, a sample map and a sample cover. */
@Composable
fun SkLayoutPicture(layout: SkLayout, modifier: Modifier) {
    val context = LocalContext.current
    val picture by produceState(SkLayoutPictures.ready(layout.picture), layout.picture) {
        value = SkLayoutPictures.ready(layout.picture) ?: if (layout.picture.isEmpty()) null else withContext(Dispatchers.IO) { SkLayoutPictures.load(context, layout.picture) }
    }
    val shot = picture
    if (shot != null) { Image(shot, layout.name, modifier, contentScale = ContentScale.Crop); return }
    val d = layout.dash
    Row(modifier.background(Color.Black).padding(2.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        val widths = d.columns.map { it.width }
        d.columns.forEachIndexed { c, column ->
            Column(Modifier.weight(skDashShare(widths, c)).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                val heights = column.cards.map { it.height }
                column.cards.forEachIndexed { k, card -> SampleCard(layout, card.card, Modifier.weight(skDashShare(heights, k)).fillMaxWidth()) }
            }
        }
    }
}

@Composable
private fun SampleCard(layout: SkLayout, card: String, modifier: Modifier) {
    val shape = RoundedCornerShape(5.dp)
    Box(modifier.clip(shape).background(Color.Black).border(1.dp, SkUi.color(SkRole.CAR_CARD_FRAME).copy(alpha = 0.7f), shape), contentAlignment = Alignment.Center) {
        when (card) {
            DashCard.MAP.id -> BoxWithConstraints(Modifier.fillMaxSize()) {
                SampleMap(Modifier.fillMaxSize())
                if (layout.dash.clock) {
                    val b = layout.dash.spot.box(maxWidth.value, maxHeight.value)
                    if (b[2] > 4f && b[3] > 4f) SkMapClockBox(Modifier.offset(b[0].dp, b[1].dp).size(b[2].dp, b[3].dp), layout.dash, pad = 1.dp)
                }
            }
            DashCard.MEDIA.id -> SampleMusic(Modifier.fillMaxSize())
            DashCard.CLOCK.id -> if (layout.kanji) SkKanjiClock(Modifier.fillMaxSize(), layout.kanjiForm, pad = 3.dp) else SkStockClock(layout.face, Modifier.fillMaxSize())
            else -> cardIcon(card).let { (icon, tint) -> Icon(icon, null, tint = SkUi.color(tint), modifier = Modifier.size(18.dp)) }
        }
    }
}

/** One of upstream's clock styles, drawn at the size it is made for and shrunk to its box. */
@Composable
fun SkStockClock(face: String, modifier: Modifier) {
    val context = LocalContext.current
    val spec by produceState<net.prototux.aare.faces.FaceSpec?>(null, face) {
        value = if (face == FaceStore.PLAIN_CLOCK) null else withContext(Dispatchers.IO) { FaceStore.bundled(context).firstOrNull { it.id == face }?.spec }
    }
    val settings = remember { net.prototux.aare.Settings(context) }
    val theme = remember { net.prototux.aare.ui.theme.CarThemes.byId(settings.carThemeId).forPhone(context).withAccent(settings.carAccent, context) }
    net.prototux.aare.ui.theme.CarTheme(night = settings.carTheme != net.prototux.aare.Settings.THEME_LIGHT, theme = theme) {
        val own = spec
        val fit = modifier.shrunk(220.dp)
        if (own == null) net.prototux.aare.ui.car.PlainClock(fit) else net.prototux.aare.ui.car.FacePreview(own, fit)
    }
}

/** Lays the content out at least [width] wide, in the shape of its box, and draws it shrunk into the box. */
private fun Modifier.shrunk(width: Dp): Modifier = layout { measurable, c ->
    val w = c.maxWidth
    val h = c.maxHeight
    if (!c.hasBoundedWidth || !c.hasBoundedHeight || w == 0 || h == 0) return@layout measurable.measure(c).let { p -> layout(p.width, p.height) { p.place(0, 0) } }
    val scale = (w / width.toPx()).coerceAtMost(1f)
    val placeable = measurable.measure(Constraints.fixed((w / scale).roundToInt(), (h / scale).roundToInt()))
    layout(w, h) { placeable.placeWithLayer(0, 0) { scaleX = scale; scaleY = scale; transformOrigin = TransformOrigin(0f, 0f) } }
}

/** A made-up town: water, a park, streets, and a route with its arrow. */
@Composable
private fun SampleMap(modifier: Modifier) {
    Canvas(modifier.background(Color(0xFF20262B))) {
        val w = size.width
        val h = size.height
        val u = minOf(w, h)
        fun at(x: Float, y: Float) = Offset(w * x, h * y)
        fun line(vararg p: Pair<Float, Float>) = Path().apply { p.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(w * x, h * y) else lineTo(w * x, h * y) } }
        drawPath(line(0.62f to 0f, 0.70f to 0.35f, 0.88f to 0.5f, 1f to 0.52f, 1f to 0f).apply { close() }, Color(0xFF17405E))
        drawPath(line(0.05f to 0.62f, 0.22f to 0.58f, 0.26f to 0.85f, 0.08f to 0.92f).apply { close() }, Color(0xFF1F4A2C))
        val street = Color(0xFF4A535B)
        for (i in 1..7) drawLine(street, at(i / 8f, 0f), at(i / 8f - 0.05f, 1f), u * 0.012f)
        for (i in 1..4) drawLine(street, at(0f, i / 5f), at(0.68f + 0.05f * i, i / 5f + 0.06f), u * 0.012f)
        val road = Stroke(u * 0.045f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(line(0f to 0.30f, 0.3f to 0.36f, 0.55f to 0.62f, 1f to 0.74f), Color(0xFF8A7A3C), style = road)
        drawPath(line(0.42f to 1.02f, 0.45f to 0.72f, 0.56f to 0.6f, 0.60f to 0.3f, 0.57f to -0.02f), Color(0xFF3FA9F5), style = Stroke(u * 0.06f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        val c = at(0.45f, 0.75f)
        val a = u * 0.075f
        drawPath(Path().apply { moveTo(c.x, c.y - a); lineTo(c.x + a * 0.75f, c.y + a); lineTo(c.x, c.y + a * 0.55f); lineTo(c.x - a * 0.75f, c.y + a); close() }, Color.White)
    }
}

/** A made-up cover with the player's three buttons. */
@Composable
private fun SampleMusic(modifier: Modifier) {
    Box(modifier.background(Brush.linearGradient(listOf(Color(0xFF6A1B4D), Color(0xFFC4572B), Color(0xFFE8B23A)))), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val u = minOf(size.width, size.height)
            drawCircle(Color(0x55FFFFFF), u * 0.3f, Offset(size.width * 0.5f, size.height * 0.36f), style = Stroke(u * 0.03f))
            drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE6000000)), startY = size.height * 0.45f))
            val y = size.height * 0.84f
            val s = u * 0.07f
            fun triangle(x: Float, dir: Float) = drawPath(Path().apply { moveTo(x - s * dir, y - s); lineTo(x - s * dir, y + s); lineTo(x + s * dir, y); close() }, Color.White)
            triangle(size.width * 0.22f, -1f); triangle(size.width * 0.5f, 1f); triangle(size.width * 0.78f, 1f)
            drawLine(Color.White, Offset(size.width * 0.15f, size.height * 0.66f), Offset(size.width * 0.7f, size.height * 0.66f), u * 0.035f, StrokeCap.Round)
        }
        Icon(Icons.Rounded.MusicNote, null, tint = Color.White, modifier = Modifier.padding(bottom = 14.dp).size(14.dp))
    }
}

/** A picture with its name under it; the one in use in the thick frame. */
@Composable
private fun LayoutTile(layout: SkLayout, used: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    val frame = SkUi.color(SkRole.PILL_FRAME)
    Column(modifier.clip(shape).clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        SkLayoutPicture(layout, Modifier.fillMaxWidth().aspectRatio(skHomeAspect()).clip(shape).border(if (used) 4.dp else 1.25.dp, frame.copy(alpha = if (used) 1f else 0.5f), shape))
        Text(layout.name, color = SkUi.color(SkRole.TEXT_BODY), fontSize = labelSp(), fontWeight = if (used) FontWeight.Bold else null, textAlign = TextAlign.Center,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 4.dp, vertical = 3.dp))
    }
}

/** The phone's main screen, under the UI pill: the layouts, two in a row, while a car screen is connected. A tap switches the car at once. */
@Composable
fun SkMainLayouts(connected: Boolean) {
    if (!connected || !SkDash.on) return
    val used = SkDash.active.id
    Column(Modifier.fillMaxWidth().padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SkDash.layouts.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { l -> key(l.id) { LayoutTile(l, l.id == used, Modifier.weight(1f)) { SkDash.use(l.id) } } }
                if (row.size < 2) Spacer(Modifier.weight(1f))
            }
        }
    }
}

// ---------------------------------------------------------------- the list on the UI page

private const val ROW_DP = 84

/** The list of the section “Dashboard”: tap = use, a held row is carried to another place, the menu at its end does the rest. */
@Composable
internal fun SkLayoutList() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val rowPx = with(LocalDensity.current) { ROW_DP.dp.toPx() }
    // While a row is carried: its id, how far it is from its place, and the order so far.
    var carried by remember { mutableStateOf<String?>(null) }
    var away by remember { mutableStateOf(0f) }
    var order by remember { mutableStateOf<List<String>>(emptyList()) }
    var naming by remember { mutableStateOf<Naming?>(null) }
    var deleting by remember { mutableStateOf<SkLayout?>(null) }
    // Saveable: the picker may end this process's screen while it is open.
    var pictureFor by rememberSaveable { mutableStateOf<String?>(null) }
    val noPicture = stringResource(R.string.sk_layout_no_picture)
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        val id = pictureFor
        pictureFor = null
        if (uri != null && id != null) scope.launch {
            val name = withContext(Dispatchers.IO) { SkLayoutPictures.take(context, uri) }
            val layout = SkDash.layouts.firstOrNull { it.id == id }
            if (name == null || layout == null) Toast.makeText(context, noPicture, Toast.LENGTH_LONG).show()
            else { SkDash.picture(id, name); SkLayoutPictures.delete(context, layout.picture) }
        }
    }
    SubHeader(stringResource(R.string.sk_layouts))
    RowNote(stringResource(R.string.sk_layouts_note), level = 2)
    val all = SkDash.layouts
    val shown = if (carried == null) all else order.mapNotNull { id -> all.firstOrNull { it.id == id } }
    val used = SkDash.active.id
    val edited = SkDash.edited.id
    shown.forEach { layout ->
        key(layout.id) {
            val held = carried == layout.id
            Row(
                Modifier.fillMaxWidth().padding(start = skIndent(2), end = 10.dp).height(ROW_DP.dp).zIndex(if (held) 1f else 0f)
                    .graphicsLayer { if (held) { translationY = away; scaleX = 1.03f; scaleY = 1.03f } }
                    .background(SkUi.color(SkRole.GROUND))
                    .clickable { SkDash.use(layout.id, andEdit = true) }
                    .pointerInput(layout.id) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { order = SkDash.layouts.map { it.id }; away = 0f; carried = layout.id },
                            onDrag = { change, by ->
                                change.consume()
                                away += by.y
                                val at = order.indexOf(layout.id)
                                val to = if (away > rowPx / 2) at + 1 else if (away < -rowPx / 2) at - 1 else at
                                if (to != at && to in order.indices) { order = order.toMutableList().also { it.add(to, it.removeAt(at)) }; away -= (to - at) * rowPx }
                            },
                            onDragEnd = { SkDash.move(SkDash.layouts.indexOfFirst { it.id == layout.id }, order.indexOf(layout.id)); carried = null },
                            onDragCancel = { carried = null },
                        )
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val shape = RoundedCornerShape(8.dp)
                val frame = SkUi.color(SkRole.PILL_FRAME)
                val high = ROW_DP - 14
                SkLayoutPicture(layout, Modifier.size((high * skHomeAspect()).coerceAtMost(150f).dp, minOf(high.toFloat(), 150f / skHomeAspect()).dp).clip(shape)
                    .border(if (layout.id == used) 4.dp else 1.25.dp, frame.copy(alpha = if (layout.id == used) 1f else 0.5f), shape))
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(layout.name, color = SkUi.color(SkRole.LIST_PRIMARY), fontSize = labelSp(), fontWeight = if (layout.id == used) FontWeight.Bold else null, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    val marks = listOfNotNull(R.string.sk_layout_used.takeIf { layout.id == used }, R.string.sk_layout_edited.takeIf { layout.id == edited })
                    if (marks.isNotEmpty()) Text(marks.map { stringResource(it) }.joinToString(" · "), color = SkUi.color(SkRole.LIST_SECONDARY), fontSize = noteSp())
                }
                LayoutMenu(
                    layout, last = all.size < 2,
                    onEdit = { SkDash.edit(layout.id) }, onRename = { naming = Naming(layout, false) }, onDuplicate = { naming = Naming(layout, true) },
                    onPicture = { pictureFor = layout.id; picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    onNoPicture = { SkDash.picture(layout.id, ""); SkLayoutPictures.delete(context, layout.picture) },
                    onDelete = { deleting = layout },
                )
            }
        }
    }
    if (all.size < SK_LAYOUTS_MAX) ActionRow(stringResource(R.string.sk_layout_new), Icons.Rounded.Add, SkRole.ICON_SHARE, description = stringResource(R.string.sk_layout_new_note), level = 2, opens = true) {
        naming = Naming(SkDash.active, copy = true, fresh = true)
    }
    naming?.let { n ->
        val start = if (n.fresh) "" else if (n.copy) stringResource(R.string.sk_layout_copy_name, n.layout.name) else n.layout.name
        LayoutNameDialog(stringResource(if (n.fresh) R.string.sk_layout_new else if (n.copy) R.string.sk_layout_duplicate else R.string.sk_layout_rename), start, onDismiss = { naming = null }) { name ->
            naming = null
            if (!n.copy) SkDash.rename(n.layout.id, name)
            // A new layout is drawn until it gets a screenshot of its own; a duplicate takes the picture along.
            else if (n.fresh) SkDash.copyOf(n.layout, name)
            else scope.launch { SkDash.copyOf(n.layout, name, withContext(Dispatchers.IO) { SkLayoutPictures.copy(context, n.layout.picture) }) }
        }
    }
    deleting?.let { l ->
        SkDialog(onDismiss = { deleting = null }, title = stringResource(R.string.sk_layout_delete_title, l.name), icon = Icons.Rounded.Delete, iconTint = SkUi.color(SkRole.ICON_DELETE), warns = true,
            buttons = {
                SkPill(stringResource(R.string.common_cancel), main = true) { deleting = null }
                Spacer(Modifier.width(8.dp))
                SkPill(stringResource(R.string.sk_layout_delete), destructive = true) { deleting = null; SkDash.delete(l.id); SkLayoutPictures.delete(context, l.picture) }
            }) { Text(stringResource(R.string.sk_layout_delete_text), color = SkUi.color(SkRole.DIALOG_TEXT), fontSize = labelSp()) }
    }
}

private class Naming(val layout: SkLayout, val copy: Boolean, val fresh: Boolean = false)

@Composable
private fun LayoutMenu(layout: SkLayout, last: Boolean, onEdit: () -> Unit, onRename: () -> Unit, onDuplicate: () -> Unit, onPicture: () -> Unit, onNoPicture: () -> Unit, onDelete: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        Icon(Icons.Rounded.MoreVert, stringResource(R.string.sk_layout_menu, layout.name), tint = SkUi.color(SkRole.ICON_BUTTON),
            modifier = Modifier.clip(CircleShape).clickable { open = true }.padding(12.dp).size(26.dp))
        androidx.compose.material3.DropdownMenu(open, { open = false }, containerColor = SkUi.color(SkRole.MENU_GROUND), border = skMenuBorder()) {
            @Composable
            fun entry(label: Int, icon: ImageVector, tint: SkRole, opens: Boolean = false, run: () -> Unit) = DropdownMenuItem(
                text = { Text(stringResource(label), color = SkUi.color(if (tint == SkRole.ICON_DELETE) SkRole.ICON_DELETE else SkRole.MENU_LABEL)) },
                leadingIcon = { Icon(icon, null, tint = SkUi.color(tint)) }, trailingIcon = if (opens) ({ Text("›", color = SkUi.color(SkRole.MENU_LABEL), fontSize = 18.sp) }) else null,
                onClick = { open = false; run() },
            )
            entry(R.string.sk_layout_edit, Icons.Rounded.Edit, SkRole.ICON_VIEW, run = onEdit)
            entry(R.string.sk_layout_rename, Icons.Rounded.DriveFileRenameOutline, SkRole.ICON_CONTACT, true, onRename)
            entry(R.string.sk_layout_duplicate, Icons.Rounded.ContentCopy, SkRole.ICON_SHARE, true, onDuplicate)
            entry(R.string.sk_layout_add_picture, Icons.Rounded.AddPhotoAlternate, SkRole.ICON_CALL, true, onPicture)
            if (layout.picture.isNotEmpty()) entry(R.string.sk_layout_remove_picture, Icons.Rounded.HideImage, SkRole.ICON_BLOCK, run = onNoPicture)
            if (!last) entry(R.string.sk_layout_delete, Icons.Rounded.Delete, SkRole.ICON_DELETE, true, onDelete)
        }
    }
}

@Composable
private fun LayoutNameDialog(title: String, start: String, onDismiss: () -> Unit, onName: (String) -> Unit) {
    var name by remember { mutableStateOf(start) }
    SkDialog(onDismiss = onDismiss, title = title, icon = Icons.Rounded.DriveFileRenameOutline, iconTint = SkUi.color(SkRole.ICON_CONTACT),
        buttons = {
            SkPill(stringResource(R.string.common_cancel), onClick = onDismiss)
            Spacer(Modifier.width(8.dp))
            SkPill(stringResource(R.string.sk_layout_save), main = true, enabled = name.isNotBlank()) { onName(name.trim()) }
        }) { SkField(name, stringResource(R.string.sk_layout_name)) { name = it.take(SK_LAYOUT_NAME_MAX) } }
}

// ---------------------------------------------------------------- in the car

/** The id of “白い熊 車” in the car's app list: the layouts, and nothing else. */
const val SK_LAYOUTS_APP = "sk-layouts"

/**
 * The car's view of the layouts: three across, and at least two rows whole on the screen. A tap
 * shows the layout and goes to the home screen; also while driving.
 */
@Composable
fun SkCarLayouts(modifier: Modifier, onHome: () -> Unit) {
    val used = SkDash.active.id
    val shape = RoundedCornerShape(12.dp)
    val frame = SkUi.color(SkRole.CAR_BUTTON_FRAME)
    BoxWithConstraints(modifier.background(SkUi.color(SkRole.CAR_GROUND))) {
        val across = if (maxWidth >= 480.dp) 3 else 2
        val wide = (maxWidth - 32.dp - 14.dp * (across - 1)) / across
        val high = minOf(wide / skHomeAspect(), (maxHeight - 32.dp - 14.dp) / 2 - 38.dp).coerceAtLeast(48.dp)
        LazyVerticalGrid(
            columns = GridCells.Fixed(across), modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            items(SkDash.layouts, key = { it.id }) { layout ->
                Column(Modifier.clip(shape).carClickable(shape) { SkDash.use(layout.id); onHome() }, horizontalAlignment = Alignment.CenterHorizontally) {
                    SkLayoutPicture(layout, Modifier.fillMaxWidth().height(high).clip(shape).border(if (layout.id == used) 5.dp else 1.5.dp, frame.copy(alpha = if (layout.id == used) 1f else 0.5f), shape))
                    Text(layout.name, color = SkUi.color(SkRole.CAR_TEXT), fontSize = 20.sp, lineHeight = 26.sp, fontWeight = if (layout.id == used) FontWeight.Bold else null,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.height(38.dp).padding(top = 5.dp))
                }
            }
        }
    }
}

/** The car screen follows the page: upstream's clock style of the layout in use, and the app list with the switch. */
fun skFollowLayouts(scope: CoroutineScope, context: Context, face: (String) -> Unit, apps: () -> Unit) {
    SkUi.init(context)
    scope.launch { androidx.compose.runtime.snapshotFlow { SkDash.face }.collect { it?.let(face) } }
    scope.launch { androidx.compose.runtime.snapshotFlow { SkDash.on }.collect { apps() } }
}

/** The cards of the layout in use, for what the car screen fetches (the weather, the calendar); none while it is off. */
fun skLayoutCards(): List<String> = if (SkDash.on) SkDash.active.dash.columns.flatMap { c -> c.cards.map { it.card } } else emptyList()

/**
 * The home screen without the bar (白い熊, 2026-12-23: “as a general default, disable showing the
 * left-hand bar in the car when on homescreen”): with our layouts, touch, and the map or the music
 * on it, whose cards lead to the other screens, where the bar is.
 */
internal fun skHomeWithoutBar(state: net.prototux.aare.ui.car.CarUiState): Boolean =
    state.screen == net.prototux.aare.ui.car.CarScreen.Dashboard && !state.editingLayout &&
        skBarLeavesHome(SkUi.barOnHome, SkDash.on, net.prototux.aare.ui.car.CarFocusVisibility.touchscreen, skLayoutCards())

internal fun skBarLeavesHome(wanted: Boolean, ours: Boolean, touch: Boolean, cards: List<String>): Boolean =
    !wanted && ours && touch && (DashCard.MAP.id in cards || DashCard.MEDIA.id in cards)
