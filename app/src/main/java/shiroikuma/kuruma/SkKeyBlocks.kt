/*
 * 白い熊 車 (shiroikuma-kuruma): the order of the section “Car keys” and which keys can be held
 * (白い熊, 2026-12-25).
 */

package shiroikuma.kuruma

import android.view.KeyEvent
import androidx.annotation.StringRes
import net.prototux.aare.R
import net.prototux.aare.car.CarSession

/** The blocks of the section “Car keys”, each with its keys in the order shown. A key in none of them stands under [OTHER]. */
enum class SkKeyBlock(@StringRes val label: Int, val codes: List<Int>) {
    PLAYBACK(R.string.sk_keys_block_playback, listOf(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_PREVIOUS, KeyEvent.KEYCODE_MEDIA_NEXT)),
    VOICE(R.string.sk_keys_block_voice, listOf(KeyEvent.KEYCODE_SEARCH, KeyEvent.KEYCODE_VOICE_ASSIST, SK_VOICE_KEY)),
    KNOB(R.string.sk_keys_block_knob, listOf(KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN)),
    SCREENS(R.string.sk_keys_block_screens, listOf(KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_HOME, CarSession.KEYCODE_MEDIA, KeyEvent.KEYCODE_MUSIC, CarSession.KEYCODE_NAVIGATION, CarSession.KEYCODE_RADIO, CarSession.KEYCODE_TEL)),
    OTHER(R.string.sk_keys_block_other, emptyList()),
}

/** Not a key of a car: F1 came from a test on the PC. Neither listed nor does a task stored on it run. */
val SK_KEYS_LEFT_OUT = setOf(KeyEvent.KEYCODE_F1)

/** [codes] in their blocks, blocks without a key left out; the keys of [SkKeyBlock.OTHER] by number. Pure. */
fun skKeyBlocks(codes: Collection<Int>): List<Pair<SkKeyBlock, List<Int>>> {
    val left = (codes.toSet() - SK_KEYS_LEFT_OUT).toMutableSet()
    return SkKeyBlock.entries.map { b ->
        b to if (b == SkKeyBlock.OTHER) left.sorted() else b.codes.filter { left.remove(it) }
    }.filter { it.second.isNotEmpty() }
}

/** As measured in the Cadillac on 2026-12-25: these report how long they are down… */
private val HOLDS = setOf(
    KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_DPAD_CENTER,
    KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT, KeyEvent.KEYCODE_DPAD_UP, KeyEvent.KEYCODE_DPAD_DOWN,
)

/** …and these send a press of 0–1 ms however long they are held. The voice button over Bluetooth is one signal. */
private val NO_HOLD = setOf(
    KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_PREVIOUS, KeyEvent.KEYCODE_MEDIA_NEXT,
    CarSession.KEYCODE_MEDIA, CarSession.KEYCODE_NAVIGATION, SK_VOICE_KEY,
)

/** No finger is this quick: a shorter press is a car that does not tell how long the key was down. */
private const val FINGER_MS = 20L

/** Whether [press] shows that the car tells a hold of its key from a press. */
fun skShowsHold(press: SkKeySeen): Boolean = press.hold || press.ms >= FINGER_MS

/**
 * Whether the button [code] can have a task on the hold; null = not known yet. [tested]: what the key test
 * found. One press with a real length proves it for good; a short one says nothing against an earlier proof. Pure.
 */
fun skCanHold(code: Int, tested: Map<Int, Boolean>): Boolean? = when {
    code in HOLDS || tested[code] == true -> true
    code in NO_HOLD || tested[code] == false -> false
    else -> null
}

/** [tested] after [press]. Pure. */
fun skHoldTested(tested: Map<Int, Boolean>, press: SkKeySeen): Map<Int, Boolean> {
    val b = skKeyButton(press.code)
    return tested + (b to (tested[b] == true || skShowsHold(press)))
}
