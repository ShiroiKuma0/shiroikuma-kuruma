package shiroikuma.kuruma

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar
import kotlinx.coroutines.delay
import net.prototux.aare.R

/**
 * The kanji clock (白い熊, 2026-12-22): the clock card of the car's home screen as the Japanese
 * clock widgets of 白い熊 自由作業盤 write the time on the launcher — the hour in huge kanji, the
 * minutes under it, then the date. The rules of the words are those of its tasks "dt.calc.time",
 * "dt.calc.date" and "dt.numkanji"; only the bracketed weekday "（火）" is this card's own.
 */
object SkKanji {
    private const val DIGITS = "〇一二三四五六七八九"
    private const val WEEK = "月火水木金土日"

    /** 0–99: 〇, 一 … 九, 十, 十一, 二十, 二十一 — never 廿, never 一十. */
    fun numeral(n: Int): String {
        val v = n.coerceIn(0, 99)
        if (v < 10) return DIGITS[v].toString()
        val tens = v / 10
        val ones = v % 10
        return (if (tens > 1) DIGITS[tens].toString() else "") + "十" + (if (ones > 0) DIGITS[ones].toString() else "")
    }

    /** The big line, always two glyphs: 〇時 … 十時 on a 12-hour clock, and 十一 alone for eleven. */
    fun hour(hour24: Int): String = (hour24.mod(12)).let { h -> if (h == 11) "十一" else numeral(h) + "時" }

    /** 三十九分, 五分; 丁度 on the hour, 半 at half past. */
    fun minutes(minute: Int): String = when (minute) {
        0 -> "丁度"
        30 -> "半"
        else -> numeral(minute) + "分"
    }

    /** 令和八年; 令和元年 for 2019, and the plain year before the era. */
    fun year(year: Int): String = when {
        year < 2019 -> "${year}年"
        year == 2019 -> "令和元年"
        else -> "令和" + numeral(year - 2018) + "年"
    }

    /** 十二月二十二日. */
    fun date(month: Int, day: Int): String = numeral(month) + "月" + numeral(day) + "日"

    /** [isoDay] 1 = 月 … 7 = 日. */
    fun weekday(isoDay: Int): Char = WEEK[(isoDay - 1).mod(7)]
}

/** A part of the card. Sizes and gaps are in parts of the hour's size in the plain forms. */
sealed class SkKanjiNode

/** Words in the brush face ([brush]) or in the serif; [upright]: written downward, glyph under glyph. */
class SkKanjiWord(val text: String, val brush: Boolean, val size: Float, val upright: Boolean = false) : SkKanjiNode()

/** Room between two parts, along the way their parent lays them out. May be negative. */
class SkKanjiGap(val size: Float) : SkKanjiNode()

/** Parts side by side. [align]: where a lower part stands in the row's height — [SK_KANJI_BASELINE] for words on one line, 0.5 for blocks. */
class SkKanjiRow(val parts: List<SkKanjiNode>, val align: Float = SK_KANJI_BASELINE) : SkKanjiNode()

/** Parts one under the other, each centred. */
class SkKanjiStack(val parts: List<SkKanjiNode>) : SkKanjiNode()

/** Where a kanji's baseline lies in its square, from the top. */
const val SK_KANJI_BASELINE = 0.88f

/**
 * The forms of the card; the one chosen is drawn whatever the card's shape (白い熊, 2026-12-22: “they
 * don't change on their own, I select”). The numbers are stored and shown on the tiles: never renumber.
 * 0 and 1 and the wide ones are for a card wider than high, 2–6 for a narrow, tall one.
 */
const val SK_KANJI_LOW = 0
const val SK_KANJI_TALL = 1
const val SK_KANJI_LINES_YEAR = 2
const val SK_KANJI_LINES = 3
const val SK_KANJI_GIANT = 4
const val SK_KANJI_COLUMNS = 5
const val SK_KANJI_SHORT = 6
const val SK_KANJI_WIDE_LINE = 7
const val SK_KANJI_WIDE_RIGHT = 8
const val SK_KANJI_WIDE_UPRIGHT = 9
const val SK_KANJI_WIDE_STACK = 10
const val SK_KANJI_WIDE_UNDER = 11
const val SK_KANJI_FORMS = 12

/** The forms for a wide card, in the order of their tiles; the others follow in the order of their numbers. */
val SK_KANJI_WIDE = listOf(SK_KANJI_WIDE_LINE, SK_KANJI_WIDE_RIGHT, SK_KANJI_WIDE_UPRIGHT, SK_KANJI_WIDE_STACK, SK_KANJI_WIDE_UNDER)

/** The card in the form [layout], for the given day and time. */
fun skKanjiCard(layout: Int, year: Int, month: Int, day: Int, isoDay: Int, hour24: Int, minute: Int): SkKanjiNode {
    fun brush(text: String, size: Float) = SkKanjiWord(text, true, size)
    fun serif(text: String, size: Float) = SkKanjiWord(text, false, size)
    fun gap(size: Float) = SkKanjiGap(size)
    fun stack(vararg parts: SkKanjiNode) = SkKanjiStack(parts.toList())
    fun row(vararg parts: SkKanjiNode) = SkKanjiRow(parts.toList())
    fun blocks(vararg parts: SkKanjiNode) = SkKanjiRow(parts.toList(), 0.5f)
    val hour = SkKanji.hour(hour24)
    val minutes = SkKanji.minutes(minute)
    val week = SkKanji.weekday(isoDay)
    val weekday = "${week}曜日"
    val date = SkKanji.date(month, day)
    val monthOnly = SkKanji.numeral(month) + "月"
    val dayOnly = SkKanji.numeral(day) + "日"
    val era = SkKanji.year(year)
    val top = brush(hour, 1f)
    return when (layout) {
        SK_KANJI_TALL -> stack(top, gap(0.05f), brush(minutes, 0.43f), gap(0.17f), row(brush(weekday, 0.24f), gap(0.06f), serif(date, 0.205f)), gap(0.08f), brush(era, 0.24f))
        SK_KANJI_LINES_YEAR -> stack(top, gap(0.05f), brush(minutes, 0.5f), gap(0.16f), brush(weekday, 0.62f), gap(0.10f), serif(monthOnly, 0.6f),
            gap(0.04f), serif(dayOnly, 0.5f), gap(0.12f), brush(era, 0.46f))
        SK_KANJI_LINES -> stack(top, gap(0.05f), brush(minutes, 0.5f), gap(0.18f), brush(weekday, 0.66f), gap(0.12f), serif(monthOnly, 0.64f), gap(0.05f), serif(dayOnly, 0.5f))
        // The hour's two glyphs one above the other, each as wide as the card. 十一 has no 時 and stays two glyphs.
        SK_KANJI_GIANT -> stack(brush(hour.take(1), 2f), gap(-0.12f), brush(hour.drop(1), 2f), gap(0.02f), brush(minutes, 0.5f), gap(0.14f), brush(weekday, 0.62f),
            gap(0.08f), serif(date, 0.28f), gap(0.06f))
        SK_KANJI_COLUMNS -> stack(top, gap(0.05f), brush(minutes, 0.5f), gap(0.2f),
            blocks(SkKanjiWord(weekday, true, 0.9f, upright = true), gap(0.3f), SkKanjiWord(date, false, 0.42f, upright = true)))
        SK_KANJI_SHORT -> stack(top, gap(0.05f), brush(minutes, 0.5f), gap(0.16f), brush(weekday, 0.62f), gap(0.10f), serif(date, 0.28f), gap(0.12f), brush(era, 0.46f))
        SK_KANJI_WIDE_LINE -> stack(row(top, gap(0.08f), brush(minutes, 0.5f)), gap(0.12f), row(brush(weekday, 0.3f), gap(0.1f), serif(date, 0.27f), gap(0.1f), brush(era, 0.3f)))
        SK_KANJI_WIDE_RIGHT -> blocks(brush(hour, 1.75f), gap(0.15f), stack(brush(minutes, 0.6f), gap(0.08f), brush(weekday, 0.6f), gap(0.08f), serif(date, 0.34f)))
        SK_KANJI_WIDE_UPRIGHT -> blocks(stack(top, gap(0.05f), brush(minutes, 0.5f)), gap(0.2f), SkKanjiWord(weekday, true, 0.5f, upright = true), gap(0.2f),
            SkKanjiWord(date, false, 0.215f, upright = true))
        SK_KANJI_WIDE_STACK -> blocks(stack(top, gap(0.05f), brush(minutes, 0.5f)), gap(0.25f),
            stack(brush(weekday, 0.5f), gap(0.05f), serif(monthOnly, 0.5f), gap(0.05f), serif(dayOnly, 0.375f), gap(0.05f), brush(era, 0.375f)))
        SK_KANJI_WIDE_UNDER -> stack(blocks(top, gap(0.12f), stack(brush(minutes, 0.47f), gap(0.04f), brush(weekday, 0.47f))), gap(0.12f),
            row(brush(era, 0.33f), gap(0.08f), serif(date, 0.31f)))
        else -> stack(top, gap(0.05f), brush(minutes, 0.43f), gap(0.14f), row(brush("（$week）", 0.147f), gap(0.018f), brush(era, 0.147f), gap(0.018f), serif(date, 0.147f)))
    }
}

/** The words of a card in the order they are laid out: what a test reads. */
fun skKanjiWords(node: SkKanjiNode): List<String> = when (node) {
    is SkKanjiWord -> listOf(node.text)
    is SkKanjiGap -> emptyList()
    is SkKanjiRow -> node.parts.flatMap { skKanjiWords(it) }
    is SkKanjiStack -> node.parts.flatMap { skKanjiWords(it) }
}

/** Measured at a hundred pixels for the hour, then the whole is scaled to the box. */
private const val UNIT = 100f

/** Measures and draws a card with one paint; [px] is the size of the hour in the plain forms. */
private class KanjiPen(val paint: Paint, val brush: Typeface, val px: Float) {
    private fun use(word: SkKanjiWord) {
        paint.typeface = if (word.brush) brush else Typeface.SERIF
        paint.textSize = word.size * px
    }

    fun width(node: SkKanjiNode): Float = when (node) {
        is SkKanjiWord -> if (node.upright) node.size * px else { use(node); paint.measureText(node.text) }
        is SkKanjiGap -> 0f
        is SkKanjiRow -> node.parts.sumOf { (if (it is SkKanjiGap) it.size * px else width(it)).toDouble() }.toFloat()
        is SkKanjiStack -> node.parts.maxOfOrNull { width(it) } ?: 0f
    }

    fun height(node: SkKanjiNode): Float = when (node) {
        is SkKanjiWord -> if (node.upright) node.text.length * node.size * px else node.size * px
        is SkKanjiGap -> 0f
        is SkKanjiRow -> node.parts.maxOfOrNull { height(it) } ?: 0f
        is SkKanjiStack -> node.parts.sumOf { (if (it is SkKanjiGap) it.size * px else height(it)).toDouble() }.toFloat()
    }

    fun draw(canvas: android.graphics.Canvas, node: SkKanjiNode, left: Float, top: Float) {
        when (node) {
            is SkKanjiGap -> Unit
            is SkKanjiWord -> {
                use(node)
                val side = node.size * px
                if (node.upright) {
                    paint.textAlign = Paint.Align.CENTER
                    node.text.forEachIndexed { i, glyph -> canvas.drawText(glyph.toString(), left + side / 2f, top + side * (i + SK_KANJI_BASELINE), paint) }
                } else {
                    paint.textAlign = Paint.Align.LEFT
                    canvas.drawText(node.text, left, top + side * SK_KANJI_BASELINE, paint)
                }
            }
            is SkKanjiRow -> {
                val high = height(node)
                var x = left
                for (part in node.parts) {
                    if (part is SkKanjiGap) { x += part.size * px; continue }
                    draw(canvas, part, x, top + (high - height(part)) * node.align)
                    x += width(part)
                }
            }
            is SkKanjiStack -> {
                val wide = width(node)
                var y = top
                for (part in node.parts) {
                    if (part is SkKanjiGap) { y += part.size * px; continue }
                    draw(canvas, part, left + (wide - width(part)) / 2f, y)
                    y += height(part)
                }
            }
        }
    }
}

/**
 * The card: drawn on a canvas, fitted as a whole to its box — the font's own line heights and
 * paddings would leave the big hour smaller than the card allows. The scale is taken from the
 * longest words a day can bring (三十九分, 十二月二十二日), so that it does not change from minute to
 * minute. [layout]: a form other than the chosen one, for a tile that shows it.
 */
@Composable
fun SkKanjiClock(modifier: Modifier = Modifier, layout: Int = SkUi.kanjiLayout) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(60_000 - now % 60_000 + 20)
        }
    }
    val context = LocalContext.current
    val id = SkUi.font(SkFont.CAR_KANJI)
    val revision = SkUi.fontRevision
    // With no font chosen, or its file gone, everything is in the serif.
    val brush = remember(id, revision) { (if (SkFonts.isImported(id)) SkFonts.typeface(context, id) else null) ?: Typeface.SERIF }
    val ink = SkUi.color(SkRole.CAR_KANJI_CLOCK).toArgb()
    val calendar = remember(now / 60_000) { Calendar.getInstance().apply { timeInMillis = now } }
    val card = remember(now / 60_000, layout) {
        skKanjiCard(
            layout, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1, calendar.get(Calendar.DAY_OF_MONTH),
            (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7 + 1, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE),
        )
    }
    val longest = remember(calendar.get(Calendar.YEAR), layout) { skKanjiCard(layout, calendar.get(Calendar.YEAR), 12, 22, 2, 16, 39) }
    Canvas(modifier.padding(8.dp)) {
        if (size.width <= 0f || size.height <= 0f) return@Canvas
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ink }
        val measure = KanjiPen(paint, brush, UNIT)
        val widest = measure.width(longest)
        val highest = measure.height(longest)
        if (widest <= 0f || highest <= 0f) return@Canvas
        val pen = KanjiPen(paint, brush, UNIT * minOf(size.width / widest, size.height / highest))
        drawIntoCanvas { pen.draw(it.nativeCanvas, card, (size.width - pen.width(card)) / 2f, (size.height - pen.height(card)) / 2f) }
    }
}

/** The names of the forms, by their numbers; each tile carries its number, to be named by it. */
private val FORM_NAMES = intArrayOf(
    R.string.sk_kanji_form_low, R.string.sk_kanji_form_tall, R.string.sk_kanji_form_lines_year, R.string.sk_kanji_form_lines,
    R.string.sk_kanji_form_giant, R.string.sk_kanji_form_columns, R.string.sk_kanji_form_short,
    R.string.sk_kanji_form_wide_line, R.string.sk_kanji_form_wide_right, R.string.sk_kanji_form_wide_upright,
    R.string.sk_kanji_form_wide_stack, R.string.sk_kanji_form_wide_under,
)

/**
 * The kanji clock's forms above the clock styles of upstream's page "Clock and custom cards", each
 * drawn live: first the wide forms in upstream's wide box, two in a row, then the others in the
 * shape of a narrow, tall side card. A tap chooses the form and switches the kanji clock on, and a
 * tap on one of upstream's styles switches it off.
 */
@Composable
fun SkKanjiClockTiles(onPicked: () -> Unit) {
    val scheme = androidx.compose.material3.MaterialTheme.colorScheme
    val shape = RoundedCornerShape(12.dp)
    @Composable
    fun tiles(forms: List<Int>, perRow: Int, aspect: Float, textSp: Int) {
        forms.chunked(perRow).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(if (perRow == 2) 12.dp else 8.dp)) {
                row.forEach { form ->
                    val selected = SkUi.kanjiClock && SkUi.kanjiLayout == form
                    Column(Modifier.weight(1f).clip(shape).clickable { SkUi.storeKanjiLayout(form); SkUi.storeKanjiClock(true); onPicked() }) {
                        Box(Modifier.fillMaxWidth().aspectRatio(aspect).clip(shape).background(Color.Black).border(if (selected) 3.dp else 1.dp, if (selected) scheme.primary else scheme.outlineVariant, shape)) {
                            SkKanjiClock(Modifier.fillMaxSize(), form)
                        }
                        Text("${form + 1} · " + stringResource(FORM_NAMES[form]), fontSize = textSp.sp, lineHeight = (textSp + 2).sp, maxLines = 3,
                            color = if (selected) scheme.primary else scheme.onSurface, modifier = Modifier.padding(start = 2.dp, top = 4.dp))
                    }
                }
                repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp), verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
        Text(stringResource(R.string.sk_ui_kanji_clock), fontSize = 14.sp, color = scheme.onSurfaceVariant)
        tiles(SK_KANJI_WIDE, 2, 1.6f, 13)
        tiles((0 until SK_KANJI_FORMS).filter { it !in SK_KANJI_WIDE }, 4, 0.42f, 11)
    }
}
