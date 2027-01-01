/*
 * 白い熊 車 (shiroikuma-kuruma): the key test (白い熊, 2026-12-23: “we need some way to investigate
 * while connected in the car, which keys are remappable”). While it is on, a key of the car does
 * nothing but show itself: its name, its number, how long it was down, and whether the car marked
 * the press as a hold — as the car reported it, before the app adds holds of its own.
 */

package shiroikuma.kuruma

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors
import net.prototux.aare.R
import net.prototux.aare.ui.car.carClickable

/** One press as the car reported it. [ms]: from down to up; [downs]: how many downs came before the up. */
data class SkKeySeen(val code: Int, val ms: Long, val hold: Boolean, val downs: Int, val count: Int = 1)

/** Pairs a key's downs with its up. Pure; one thread drives it. */
class SkKeyWatch {
    private class Down(val at: Long, var hold: Boolean, var downs: Int)
    private val down = HashMap<Int, Down>()

    fun isDown(code: Int) = code in down

    /** The finished press at an up, null at a down. */
    fun onKey(code: Int, isDown: Boolean, hold: Boolean, now: Long): SkKeySeen? {
        if (isDown) {
            down.getOrPut(code) { Down(now, false, 0) }.let { it.downs++; it.hold = it.hold || hold }
            return null
        }
        val d = down.remove(code) ?: return SkKeySeen(code, 0, hold, 0)
        return SkKeySeen(code, now - d.at, hold || d.hold, d.downs)
    }
}

/** The list with [press] first; pressed again, a key moves up and its count goes on. Pure. */
fun skKeysSeen(list: List<SkKeySeen>, press: SkKeySeen): List<SkKeySeen> =
    listOf(press.copy(count = (list.firstOrNull { it.code == press.code }?.count ?: 0) + 1)) + list.filter { it.code != press.code }

object SkKeyTest {
    /** Left on without a key pressed, the test ends itself: the keys would stay dead. */
    private const val IDLE_MS = 10 * 60_000L

    var on by mutableStateOf(false)
        private set
    var seen by mutableStateOf<List<SkKeySeen>>(emptyList())
        private set
    /** The file of the last test. */
    var file by mutableStateOf<String?>(null)
        private set

    private var watch = SkKeyWatch()
    /** Keys that were down as the test ended: their up is still the test's. */
    private val open = HashSet<Int>()
    private val main = Handler(Looper.getMainLooper())
    private val idle = Runnable { stop() }
    private val writer = Executors.newSingleThreadExecutor { r -> Thread(r, "sk-key-test").apply { isDaemon = true } }
    private var target: File? = null

    fun start(context: Context) {
        if (on) return
        SkUi.init(context)
        watch = SkKeyWatch(); open.clear(); seen = emptyList(); on = true
        val stamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.ROOT).format(Date())
        target = context.getExternalFilesDir("diag")?.let { File(it, "car-keys_$stamp.txt") }
        file = target?.path
        write("key test $stamp")
        write("the car says it can send: " + SkUi.carKeyCodes.joinToString(", ") { "${KeyEvent.keyCodeToString(it)} ($it)" }.ifEmpty { "not known" })
        again()
    }

    fun stop() {
        if (!on) return
        on = false
        main.removeCallbacks(idle)
        seen.map { it.code }.forEach { if (watch.isDown(it)) open += it }
        write("end")
    }

    private fun again() { main.removeCallbacks(idle); main.postDelayed(idle, IDLE_MS) }

    private fun write(line: String) {
        val f = target ?: return
        writer.execute { runCatching { f.parentFile?.mkdirs(); f.appendText(line + "\n") } }
    }

    /** The car's list of keys, as it connects (any thread). */
    fun supported(context: Context, codes: List<Int>) { main.post { SkUi.init(context); SkUi.storeCarKeyCodes(codes.distinct()) } }

    /** The voice button over Bluetooth (main thread); true while the test takes it. */
    fun voice(): Boolean {
        if (!on) return false
        again()
        seen = skKeysSeen(seen, SkKeySeen(SK_VOICE_KEY, 0, false, 1))
        write("${SimpleDateFormat("HH:mm:ss.SSS", Locale.ROOT).format(Date())}  voice button, over Bluetooth")
        return true
    }

    /** A key as the car reported it (main thread); true while the test takes it. */
    fun onKey(context: Context, code: Int, down: Boolean, hold: Boolean): Boolean {
        if (!on) return !down && open.remove(code)
        again()
        net.prototux.aare.Settings(context).rememberCarKey(code, KeyEvent.keyCodeToString(code))
        val press = watch.onKey(code, down, hold, SystemClock.uptimeMillis()) ?: return true
        seen = skKeysSeen(seen, press)
        SkUi.storeCarKeyHolds(skHoldTested(SkUi.carKeyHolds, press))
        write("${SimpleDateFormat("HH:mm:ss.SSS", Locale.ROOT).format(Date())}  ${KeyEvent.keyCodeToString(code)} ($code)  down ${press.ms} ms  marked as a hold by the car: ${if (press.hold) "yes" else "no"}  downs ${press.downs}")
        return true
    }
}

/** One press in words: its key, and what the car said of it. */
@Composable
internal fun skKeySeenText(s: SkKeySeen): Pair<String, String> {
    val name = keyLabel(s.code, null)
    if (s.code == SK_VOICE_KEY) return name to stringResource(R.string.sk_voice_seen, s.count)
    return "$name · ${s.code}" to stringResource(R.string.sk_keytest_line, String.format(Locale.ROOT, "%.2f", s.ms / 1000f), stringResource(if (s.hold) R.string.sk_keytest_hold else R.string.sk_keytest_no_hold), s.count)
}

/** The test on the car screen: the last presses, and its end. */
@Composable
fun SkKeyTestOverlay(modifier: Modifier) {
    if (!SkKeyTest.on) return
    val shape = RoundedCornerShape(16.dp)
    val ink = SkUi.color(SkRole.CAR_TEXT)
    Column(modifier.padding(12.dp).fillMaxWidth(0.62f).clip(shape).background(SkUi.color(SkRole.CAR_GROUND)).border(3.dp, SkUi.color(SkRole.CAR_BUTTON_FRAME), shape).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.sk_keytest_car_title), color = ink, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.sk_keytest_end), color = ink, fontSize = 20.sp,
                modifier = Modifier.clip(skPillShape()).skPillFrame(true, SkUi.color(SkRole.CAR_BUTTON_FRAME)).carClickable(skPillShape()) { SkKeyTest.stop() }.padding(horizontal = 22.dp, vertical = 14.dp))
        }
        if (SkKeyTest.seen.isEmpty()) Text(stringResource(R.string.sk_keytest_wait), color = SkUi.color(SkRole.CAR_NOTE), fontSize = 18.sp, modifier = Modifier.padding(top = 8.dp))
        SkKeyTest.seen.take(5).forEachIndexed { i, s ->
            val (key, what) = skKeySeenText(s)
            Text(key, color = ink, fontSize = if (i == 0) 24.sp else 18.sp, fontWeight = if (i == 0) FontWeight.Bold else null, modifier = Modifier.padding(top = 8.dp))
            Text(what, color = SkUi.color(SkRole.CAR_NOTE), fontSize = 16.sp)
        }
    }
}

/** The test's rows in the section “Car keys”. */
@Composable
internal fun SkKeyTestRows() {
    val context = LocalContext.current
    SubHeader(stringResource(R.string.sk_keytest))
    ToggleRow(stringResource(R.string.sk_keytest_on), SkKeyTest.on, description = stringResource(R.string.sk_keytest_note), level = 2) { if (it) SkKeyTest.start(context) else SkKeyTest.stop() }
    ToggleRow(stringResource(R.string.sk_extra_channels), SkUi.extraChannels, description = stringResource(R.string.sk_extra_channels_note), level = 2) { SkUi.storeExtraChannels(it) }
    SkKeyTest.seen.forEach { s ->
        val (key, what) = skKeySeenText(s)
        RowBox(2) { Column { Text(key, color = SkUi.color(SkRole.LIST_PRIMARY), fontSize = labelSp(), fontWeight = FontWeight.Bold); Text(what, color = SkUi.color(SkRole.LIST_SECONDARY), fontSize = noteSp()) } }
    }
    SkKeyTest.file?.let { RowNote(stringResource(R.string.sk_keytest_file, it), level = 2) }
    val codes = SkUi.carKeyCodes
    if (codes.isEmpty()) RowNote(stringResource(R.string.sk_keytest_codes_none), level = 2)
    else RowNote(stringResource(R.string.sk_keytest_codes, codes.size, codes.map { keyLabel(it, null) + " ($it)" }.joinToString(", ")), level = 2)
}
