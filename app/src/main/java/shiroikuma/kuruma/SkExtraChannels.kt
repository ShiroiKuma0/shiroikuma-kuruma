/*
 * 白い熊 車 (shiroikuma-kuruma): a test for the car's voice button (白い熊, 2027-01-01: “Build 3.2. now.”).
 * The Cadillac announces a voice key and never sends it on the input channel the app listens to. It
 * lists further channels the app leaves closed: two more inputs and Google's “Hotword” extension.
 * With the switch on, these are opened at the next connection and what the car sends on them is
 * written to the connection log. Other vendors' extensions (com.gm.vip) stay closed: what they do is
 * not known.
 */

package shiroikuma.kuruma

import aap_protobuf.service.ServiceOuterClass.Service
import aap_protobuf.service.inputsource.message.InputReportOuterClass.InputReport
import aap_protobuf.service.media.sink.message.KeyBindingRequestOuterClass.KeyBindingRequest
import android.content.Context
import android.os.SystemClock
import android.view.KeyEvent
import net.prototux.aare.DiagLog
import net.prototux.aare.aap.AapMessage
import net.prototux.aare.aap.InputMsg
import net.prototux.aare.aap.ServiceChannel

/** Whether the test opens [s]: an input, or Google's Hotword extension. Pure. */
fun skExtraChannel(s: Service): Boolean =
    s.hasInputSourceService() || (s.hasVendorExtensionService() && s.vendorExtensionService.name.endsWith("HotwordVendorExtension"))

/** The keys that mean the voice button; only these go on from a further input to the app. */
val SK_VOICE_KEYS = setOf(KeyEvent.KEYCODE_SEARCH, KeyEvent.KEYCODE_ASSIST, KeyEvent.KEYCODE_VOICE_ASSIST)

/** Keeps a talkative channel from filling the log: of each [kind] one line a second, and [most] in a session. Pure. */
class SkLineLimit(private val most: Int = 200) {
    private class Kind(var last: Long, var held: Int = 0)
    private val kinds = HashMap<Any, Kind>()
    private var lines = 0

    /** How many lines of this kind were left out since the last one; null where this one is left out too. */
    fun pass(kind: Any, now: Long): Int? {
        val k = kinds[kind]
        if (lines >= most || (k != null && now - k.last < 1000)) { k?.let { it.held++ }; return null }
        lines++
        val held = k?.held ?: 0
        kinds[kind] = Kind(now)
        return held
    }
}

object SkExtraChannels {
    /** The hook of `CarSession.onServiceDiscovery`: the channels to open besides [open]. [onKey] takes a voice key: code, down, metastate, held. */
    fun of(context: Context, listed: List<Service>, open: List<ServiceChannel>, onKey: (Int, Boolean, Int, Boolean) -> Unit): List<ServiceChannel> {
        SkUi.init(context)
        if (!SkUi.extraChannels) return emptyList()
        return listed.filter { s -> skExtraChannel(s) && open.none { it.id == s.id } }.map { s ->
            DiagLog.add("voice button test: opening ${nameOf(s)}")
            SkExtraChannel(s, nameOf(s), onKey)
        }
    }

    private fun nameOf(s: Service) = if (s.hasInputSourceService()) "input#${s.id} (display ${s.inputSourceService.displayId})" else "Hotword#${s.id}"
}

/** One channel of the test. Everything here runs on the session's reader thread. */
private class SkExtraChannel(service: Service, name: String, private val onKey: (Int, Boolean, Int, Boolean) -> Unit) : ServiceChannel(service, name) {
    private val limit = SkLineLimit()

    private fun log(kind: Any, text: String) {
        val held = limit.pass(kind, SystemClock.elapsedRealtime()) ?: return
        DiagLog.add("voice button test: $name: $text" + if (held > 0) " ($held more like the last one)" else "")
    }

    override fun onOpened() {
        if (!service.hasInputSourceService()) return log("open", "open")
        val keys = service.inputSourceService.keycodesSupportedList
        log("open", "open; keys: " + keys.joinToString { KeyEvent.keyCodeToString(it) }.ifEmpty { "none" })
        // As on the main input: a car sends only the keys that were asked for.
        if (keys.isNotEmpty()) send(InputMsg.KEY_BINDING_REQUEST, KeyBindingRequest.newBuilder().addAllKeycodes(keys).build())
    }

    override fun onMessage(msg: AapMessage) {
        if (!service.hasInputSourceService() || msg.id != InputMsg.INPUT_REPORT) {
            // The beginning is enough to tell messages apart; it is no place for the sound of a microphone.
            val head = msg.bodyBytes().take(16).joinToString(" ") { "%02x".format(it) }
            return log(msg.id, "message 0x${msg.id.toString(16)}, ${msg.bodyLength} bytes: $head")
        }
        val report = InputReport.parseFrom(msg.bodyBytes())
        for (k in report.keyEvent.keysList) {
            log("key ${k.keycode} ${k.down}", "${KeyEvent.keyCodeToString(k.keycode)} (${k.keycode}) ${if (k.down) "down" else "up"}${if (k.longpress) ", held" else ""}")
            if (k.keycode in SK_VOICE_KEYS) onKey(k.keycode, k.down, k.metastate, k.longpress)
        }
        if (!report.hasKeyEvent()) log("other", "a touch or a turn")
    }

    override fun onClosed() = log("closed", "closed")
}
