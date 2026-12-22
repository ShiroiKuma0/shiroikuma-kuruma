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

/** How long a mark stands without news: [asked] seconds, 600 when not given, never more than 3600. Pure. */
fun skMarkLimit(asked: Int?): Int = if (asked == null || asked <= 0) SkCarMark.LIMIT_DEFAULT_S else asked.coerceAtMost(SkCarMark.LIMIT_MAX_S)

/**
 * The method `car_mark` of the automation door: `mark` = `recording`, `state` = `on` | `off`,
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
        private set

    @Volatile private var car = false
    private val main = Handler(Looper.getMainLooper())
    private val expire = Runnable {
        if (recording) DiagLog.add("car mark recording: off, no news within its time")
        recording = false
    }

    /** A car session began or ended (`CarSession.start`, `teardown`). */
    fun car(connected: Boolean) {
        car = connected
        if (!connected) main.post { main.removeCallbacks(expire); recording = false }
    }

    /** The call, from the provider's thread; the answer is its "result". */
    fun call(extras: Bundle?): String {
        val mark = extras?.getString("mark").orEmpty()
        if (mark != "recording") return "ERROR:unknown mark: ${mark.take(40)}"
        val on = when (extras?.getString("state")) {
            "on" -> true
            "off" -> false
            else -> return "ERROR:state is on or off"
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
 * in the role “Bar: recording”. Its glyph has a wider empty rim than the bell's, so it is drawn
 * at 1.3 times the measure of battery, network and bell to look as large as the bell beside it
 * (白い熊, 2026-12-22). Nothing while off, and nothing outside the fork's bar.
 */
@Composable
fun SkBarRecording() {
    if (!SkCarMark.recording || !LocalSkActive.current || !LocalSkBar.current) return
    Box(Modifier.skBarItem(SkBarKind.STATUS)) {
        Icon(Icons.Rounded.Mic, stringResource(R.string.sk_bar_recording), tint = SkUi.color(SkRole.CAR_BAR_RECORDING), modifier = Modifier.size(skStatusSize(16.dp) * 1.3f))
    }
}
