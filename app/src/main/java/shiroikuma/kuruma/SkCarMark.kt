/*
 * 白い熊 車 (shiroikuma-kuruma): a mark in the car's bar that a sister app switches on and off —
 * the microphone while 白い熊 自由作業盤 records a voice memo (白い熊, 2026-12-22).
 * The contract: ~/git/shiroikuma-jiyusagyoban/docs/sister-app-contract-run-task.md.
 */

package shiroikuma.kuruma

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import net.prototux.aare.DiagLog
import net.prototux.aare.R

/**
 * The microphone against the measure of the bar's status symbols. 1.3 made it as high as the bell
 * (its glyph has a wide empty rim); 白い熊, 2026-12-22: “Make it twice as big as now, it's narrow.”
 * The glyph is about 0.58 of its box wide, so at 22 dp it is some 33 dp wide and fits a bar of
 * 34 dp or more; the bar cuts only the box's empty rim.
 */
const val SK_RECORDING_SCALE = 2.6f

/** How long a mark stands without news: [asked] seconds, 600 when not given, never more than 3600. Pure. */
fun skMarkLimit(asked: Int?): Int = if (asked == null || asked <= 0) SkCarMark.LIMIT_DEFAULT_S else asked.coerceAtMost(SkCarMark.LIMIT_MAX_S)

/**
 * The method `car_mark` of the automation door: `mark` = `recording`, `state` = `on` | `off` | `done`,
 * `limit_s` (optional). The mark is kept in memory only: it goes out with `off`, by itself after
 * the limit (a repeated `on` starts the time again), when the car session ends, and with the
 * process. With no car connected nothing is kept.
 */
object SkCarMark {
    const val LIMIT_DEFAULT_S = 600
    const val LIMIT_MAX_S = 3600
    const val SHOWN = "OK:shown"
    const val HIDDEN = "OK:hidden"
    const val NO_CAR = "OK:no_car"

    /** Read by the bar. */
    var recording by mutableStateOf(false)
        internal set

    const val DONE = "OK:done"

    /** Called on the main thread with `done`: the note is over and its last beep has sounded, the music may play again (`CarSession`). */
    var onDone: (() -> Unit)? = null

    @Volatile private var car = false
    private val main = Handler(Looper.getMainLooper())
    private val expire = Runnable {
        if (recording) DiagLog.add("car mark recording: off, no news within its time")
        recording = false
    }

    /** A car session began or ended (`CarSession.start`, `teardown`). */
    fun car(connected: Boolean) {
        car = connected
        if (!connected) onDone = null
        if (!connected) main.post { main.removeCallbacks(expire); recording = false }
    }

    /** The call, from the provider's thread; the answer is its "result". */
    fun call(extras: Bundle?): String {
        val mark = extras?.getString("mark").orEmpty()
        if (mark != "recording") return "ERROR:unknown mark: ${mark.take(40)}"
        val on = when (extras?.getString("state")) {
            "on" -> true
            "off" -> false
            "done" -> {
                if (!car) return NO_CAR
                main.post {
                    main.removeCallbacks(expire)
                    recording = false
                    DiagLog.add("car mark recording: done, the last beep has sounded")
                    onDone?.invoke()
                }
                return DONE
            }
            else -> return "ERROR:state is on, off or done"
        }
        if (!car) return NO_CAR
        @Suppress("DEPRECATION")
        val limit = skMarkLimit((extras?.get("limit_s") as? Number)?.toInt())
        main.post {
            main.removeCallbacks(expire)
            if (on != recording) DiagLog.add("car mark recording: ${if (on) "on, at most $limit s" else "off"}")
            recording = on && car
            if (recording) main.postDelayed(expire, limit * 1000L)
        }
        return if (on) SHOWN else HIDDEN
    }
}

/**
 * The mark in the fork's bar, an item of its status group before the bell: a steady microphone
 * in the role “Bar: recording”, drawn at [SK_RECORDING_SCALE] times the measure of battery,
 * network and bell. Nothing while off, and nothing outside the fork's bar.
 */
@Composable
fun SkBarRecording(home: Boolean) {
    // On the home screen the mark stands over the map (SkMapRecording), never twice.
    if (home || !SkCarMark.recording || !LocalSkActive.current || !LocalSkBar.current) return
    Box(Modifier.skBarItem(SkBarKind.STATUS)) {
        Icon(Icons.Rounded.Mic, stringResource(R.string.sk_bar_recording), tint = SkUi.color(SkRole.CAR_BAR_RECORDING), modifier = Modifier.size(skStatusSize(16.dp) * SK_RECORDING_SCALE))
    }
}

/**
 * The mark over the map of the home screen (白い熊, 2026-12-23): at the map's left edge, in the middle
 * of its height, `CAR_MAP_RECORDING` per cent of it high, with a black line around it. [left],
 * [top] and [height]: the map card's place, or the whole screen's where no map is, dp. It takes no touches.
 */
@Composable
fun SkMapRecording(left: Float, top: Float, height: Float) {
    if (!SkCarMark.recording) return
    // The glyph is 19 of its box's 24 parts high and begins 5 parts in.
    val box = height * SkUi.size(SkSize.CAR_MAP_RECORDING) / 100f * 24f / 19f
    val line = (box / 24f).coerceIn(1.5f, 6f)
    Box(Modifier.offset((left + 10f - box * 5f / 24f).dp, (top + (height - box) / 2f).dp).size(box.dp)) {
        for (x in -1..1) for (y in -1..1) if (x != 0 || y != 0)
            Icon(Icons.Rounded.Mic, null, tint = androidx.compose.ui.graphics.Color.Black, modifier = Modifier.offset((x * line).dp, (y * line).dp).size(box.dp))
        Icon(Icons.Rounded.Mic, stringResource(R.string.sk_bar_recording), tint = SkUi.color(SkRole.CAR_BAR_RECORDING), modifier = Modifier.size(box.dp))
    }
}
