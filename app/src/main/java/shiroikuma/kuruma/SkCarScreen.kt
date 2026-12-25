/*
 * 白い熊 車 (shiroikuma-kuruma): what the drive with the Cadillac of 2026-12-25 asked for around the
 * car session — the whole screen of the car, and the voice button that comes over Bluetooth.
 */

package shiroikuma.kuruma

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import net.prototux.aare.DiagLog
import net.prototux.aare.car.ProjectionLayout

/** The number of “Voice button” among the car keys: no key code of Android's or of a car's. */
const val SK_VOICE_KEY = 1_000_000

/** Where the car UI goes: with [whole], the insets the car asks to keep free are used too. The margins stay, they are outside the car's window. Pure. */
fun skWholeScreen(layout: ProjectionLayout, whole: Boolean): ProjectionLayout =
    if (whole) layout.copy(insetLeft = 0, insetTop = 0, insetRight = 0, insetBottom = 0) else layout

/** The running car session, as far as the fork's settings and the voice button reach into it. */
object SkCarScreen {
    private class Session(val owner: Any, val relay: () -> Unit, val assistant: () -> Unit, val notice: (String, String) -> Unit)

    private val main = Handler(Looper.getMainLooper())
    @Volatile private var session: Session? = null

    /** [relay] lays the car screen out again, [assistant] is what a voice key does by itself, [notice] shows a notice in the car. */
    fun begin(owner: Any, relay: () -> Unit, assistant: () -> Unit, notice: (String, String) -> Unit) { session = Session(owner, relay, assistant, notice) }

    /** The session of [owner] ended; a newer one stays. */
    fun end(owner: Any) { if (session?.owner === owner) session = null }

    /** The hook of `CarSession.layoutOf`. */
    fun layout(context: Context, layout: ProjectionLayout): ProjectionLayout {
        SkUi.init(context)
        return skWholeScreen(layout, SkUi.wholeScreen)
    }

    /** One line for the connection log: the car's own figures, and whether its insets are kept free. */
    fun log(video: String, car: ProjectionLayout) {
        DiagLog.add("car screen: $video; the car asks for${car.describe().ifEmpty { " no margins or insets" }}; insets ${if (SkUi.wholeScreen) "used" else "kept free"}")
    }

    /** The switch “Use the whole screen” changed. */
    fun changed() { main.post { session?.relay?.invoke() } }

    /**
     * The car's voice button, sent over the Bluetooth hands-free link (白い熊, 2026-12-25: in the
     * Cadillac it does not come as a key). The key test shows it; its task runs; without one it
     * does what the voice key does. Without a car it does nothing. Main thread.
     */
    fun voice(context: Context) {
        SkUi.init(context)
        val s = session
        DiagLog.add("voice button over Bluetooth" + if (s == null) ": no car connected" else "")
        if (SkKeyTest.voice()) return
        if (s == null) return
        if (!SkCarKeys.voice(context, s.notice)) s.assistant()
    }
}

/**
 * Android's Bluetooth opens this for the voice button of a hands-free device (ACTION_VOICE_COMMAND).
 * It shows nothing and ends at once. Any app may send that intent: all it can do is what the button does.
 */
class SkVoiceCommandActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) SkCarScreen.voice(applicationContext)
        finish()
    }
}
