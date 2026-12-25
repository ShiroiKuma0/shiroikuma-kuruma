/*
 * 白い熊 車 (shiroikuma-kuruma): a car key runs a task of 白い熊 自由作業盤.
 * The contract: ~/git/shiroikuma-jiyusagyoban/docs/sister-app-contract-run-task.md, sections 1 and 2.
 */

package shiroikuma.kuruma

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.KeyEvent
import androidx.compose.runtime.mutableStateMapOf
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import net.prototux.aare.DiagLog
import net.prototux.aare.R
import org.json.JSONArray
import org.json.JSONObject

/**
 * A task of 白い熊 自由作業盤 by its name; [project] is empty when any project's task of that name will do.
 * [groups] are the groups it sits in, outermost first, as `list_tasks` gives them: for the picker
 * only, never stored and never sent.
 */
data class SkKeyTask(val task: String, val project: String = "", val groups: List<String> = emptyList())

/** A node of the picker's tree: a project or a group with what it holds, or a task. */
sealed class SkTaskNode {
    class Branch(val name: String, val key: String, val project: Boolean) : SkTaskNode() {
        val children = ArrayList<SkTaskNode>()
        /** The tasks below, at any depth. */
        var count = 0
    }
    class Leaf(val task: SkKeyTask) : SkTaskNode()
}

/**
 * The tree of a `list_tasks` answer: projects, in each its groups and tasks, all in the order
 * received (自由作業盤 sends its own grouped-list order). An answer without `groups` gives
 * projects with their tasks. Pure.
 */
fun skTaskTree(tasks: List<SkKeyTask>): List<SkTaskNode.Branch> {
    val projects = LinkedHashMap<String, SkTaskNode.Branch>()
    val groups = HashMap<String, SkTaskNode.Branch>()
    for (t in tasks) {
        var at = projects.getOrPut(t.project) { SkTaskNode.Branch(t.project, skProjectKey(t.project), true) }
        at.count++
        var key = at.key
        for (g in t.groups) {
            key = "$key\u0000$g"
            val parent = at
            at = groups.getOrPut(key) { SkTaskNode.Branch(g, key, false).also { parent.children += it } }
            at.count++
        }
        at.children += SkTaskNode.Leaf(t)
    }
    return projects.values.toList()
}

fun skProjectKey(project: String) = "p\u0000$project"

/** The keys of the branches that lead to [task]: its project and its groups. */
fun skTaskPath(task: SkKeyTask): Set<String> {
    val out = LinkedHashSet<String>()
    var key = skProjectKey(task.project)
    out += key
    for (g in task.groups) { key = "$key\u0000$g"; out += key }
    return out
}

/** The three kinds of press a task can be on. */
enum class SkKeySlot(val id: String) { PRESS("press"), HOLD("hold"), DOUBLE("double") }

/** What a car key runs: on a press, held, and pressed twice. An empty slot keeps the key's own behaviour for that kind of press. */
data class SkKeySlots(val press: SkKeyTask? = null, val hold: SkKeyTask? = null, val double: SkKeyTask? = null) {
    val empty get() = press == null && hold == null && double == null
    operator fun get(slot: SkKeySlot): SkKeyTask? = when (slot) { SkKeySlot.PRESS -> press; SkKeySlot.HOLD -> hold; SkKeySlot.DOUBLE -> double }
    fun with(slot: SkKeySlot, task: SkKeyTask?): SkKeySlots = when (slot) { SkKeySlot.PRESS -> copy(press = task); SkKeySlot.HOLD -> copy(hold = task); SkKeySlot.DOUBLE -> copy(double = task) }
}

/**
 * Which of a key's events are a press and which a hold, and which stay with the key's own
 * behaviour. Head units report a long press as a repeated down with the flag set and then an up,
 * or only as an up with the flag (upstream's `LongPressKey` knows both). Pure; one thread drives it.
 */
class SkKeyPress {
    enum class Result {
        /** Not ours: the key's own behaviour, upstream's assignment included. */
        PASS,
        /** Ours, and nothing to do: the down of a press, the repeats and the key-up of a hold. */
        SWALLOW,
        PRESS,
        HOLD,
        DOUBLE,
        /** The end of a press on a key with a task for the double press: a press only once [DOUBLE_MS] pass without a second one ([expired]). */
        WAIT,
        /** A short press of a key whose events were held back for a hold: they go to the key's own behaviour now. */
        REPLAY,
    }

    private class State(var long: Boolean = false, var fired: Boolean = false, var second: Boolean = false)

    private val states = HashMap<Int, State>()
    /** When a press ended that may still become a double one. */
    private val waiting = HashMap<Int, Long>()

    /** The wait for a second press is over; false when there was none to end. */
    fun expired(code: Int): Boolean = waiting.remove(code) != null

    fun onKey(code: Int, hasPress: Boolean, hasHold: Boolean, down: Boolean, longPress: Boolean, hasDouble: Boolean = false, now: Long = 0, repeat: Boolean = false, holdBack: Boolean = false): Result {
        if (!hasPress && !hasHold && !hasDouble) { waiting.remove(code); states.remove(code); return Result.PASS }
        val going = code in states
        val s = states.getOrPut(code) { State() }
        // [holdBack]: a key that acts on its down (the knob's directions) waits until it is known not to be a hold.
        val ours = hasPress || hasDouble || hasHold && holdBack
        if (down) {
            if (!longPress) {
                // A down the car repeats while the key is held ([repeat]) starts no new press.
                if (repeat && going) return if (s.fired || !s.long && ours) Result.SWALLOW else Result.PASS
                s.long = false; s.fired = false
                if (hasDouble) waiting.remove(code)?.let { s.second = now - it <= DOUBLE_MS }
                return if (ours) Result.SWALLOW else Result.PASS
            }
            s.long = true
            if (!hasHold) return Result.PASS
            if (s.fired) return Result.SWALLOW
            s.fired = true
            return Result.HOLD
        }
        val long = longPress || s.long
        val fired = s.fired
        states.remove(code)
        return when {
            !long && s.second -> Result.DOUBLE
            !long && hasDouble -> { waiting[code] = now; Result.WAIT }
            !long -> if (hasPress) Result.PRESS else if (ours) Result.REPLAY else Result.PASS
            !hasHold -> Result.PASS
            fired -> Result.SWALLOW
            else -> Result.HOLD
        }
    }

    companion object { const val DOUBLE_MS = 400L }
}

/**
 * The key whose tasks the key [code] runs. A play/pause button may send play and pause in turn, as the
 * Cadillac's does (白い熊, 2026-12-25), so the three codes are one button. Pure.
 */
fun skKeyButton(code: Int): Int = when (code) {
    KeyEvent.KEYCODE_MEDIA_PLAY, KeyEvent.KEYCODE_MEDIA_PAUSE -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
    else -> code
}

/** The stored map by button: tasks stored under a code of its own before are taken along. Pure. */
fun skByButton(map: Map<Int, SkKeySlots>): Map<Int, SkKeySlots> {
    val out = HashMap<Int, SkKeySlots>()
    // The button's own entry first, then play before pause.
    map.entries.filter { it.key !in SK_KEYS_LEFT_OUT }.sortedWith(compareBy({ it.key != skKeyButton(it.key) }, { it.key })).forEach { (code, s) ->
        val b = skKeyButton(code)
        val o = out[b]
        out[b] = if (o == null) s else SkKeySlots(o.press ?: s.press, o.hold ?: s.hold, o.double ?: s.double)
    }
    return out
}

object SkCarKeys {
    private const val AUTHORITY = "shiroikuma.jiyusagyoban.automation"
    private const val PACKAGE = "shiroikuma.jiyusagyoban"
    /** 自由作業盤 answers `OK:running` after 6 s at the latest; a little over that, and no longer. */
    private const val WAIT_MS = 8_000L
    const val NO_TASK = "ERROR:no_task"

    private val press = SkKeyPress()
    private val calls = Executors.newCachedThreadPool { r -> Thread(r, "sk-car-key").apply { isDaemon = true } }
    private val main = Handler(Looper.getMainLooper())

    private var decodedFrom: String? = null
    private var decoded: Map<Int, SkKeySlots> = emptyMap()

    /** The last failure of a slot, by [slotKey], for its row on the UI page; gone with the next good run or a new choice. */
    val errors = mutableStateMapOf<String, String>()

    fun slotKey(code: Int, slot: SkKeySlot) = "$code/${slot.id}"

    /** The stored map, decoded once per change. */
    fun map(): Map<Int, SkKeySlots> {
        val stored = SkUi.carKeyTasks
        if (stored != decodedFrom) { decoded = skByButton(decode(stored)); decodedFrom = stored }
        return decoded
    }

    fun set(code: Int, slot: SkKeySlot, task: SkKeyTask?) {
        val old = map()[code] ?: SkKeySlots()
        val next = old.with(slot, task)
        SkUi.storeCarKeyTasks(encode(if (next.empty) map() - code else map() + (code to next)))
        errors.remove(slotKey(code, slot))
    }

    fun encode(map: Map<Int, SkKeySlots>): String {
        if (map.isEmpty()) return ""
        fun slot(t: SkKeyTask) = JSONObject().put("task", t.task).apply { if (t.project.isNotEmpty()) put("project", t.project) }
        val o = JSONObject()
        map.toSortedMap().forEach { (code, s) ->
            if (s.empty) return@forEach
            o.put(code.toString(), JSONObject().apply {
                s.press?.let { put("press", slot(it)) }
                s.hold?.let { put("hold", slot(it)) }
                s.double?.let { put("double", slot(it)) }
            })
        }
        return o.toString()
    }

    /** A stored or imported map. Not trusted: what is not a key code with a named task is left out. */
    fun decode(stored: String): Map<Int, SkKeySlots> {
        if (stored.isBlank()) return emptyMap()
        val o = runCatching { JSONObject(stored) }.getOrNull() ?: return emptyMap()
        fun slot(v: JSONObject?): SkKeyTask? {
            val task = v?.optString("task").orEmpty().trim()
            if (task.isEmpty() || task.length > 300) return null
            return SkKeyTask(task, v?.optString("project").orEmpty().trim().take(300))
        }
        val out = HashMap<Int, SkKeySlots>()
        o.keys().forEach { k ->
            val code = k.toIntOrNull() ?: return@forEach
            val v = o.optJSONObject(k) ?: return@forEach
            val s = SkKeySlots(slot(v.optJSONObject("press")), slot(v.optJSONObject("hold")), slot(v.optJSONObject("double")))
            if (!s.empty) out[code] = s
        }
        return out
    }

    /**
     * The hook of `CarSession.onKey` (main thread): true when the event belongs to a task of the
     * key, which then wins over upstream's assignment and the key's own behaviour. [notice] puts
     * a short notice on the car screen. [again] gives the event back to the session: a key with a
     * task on the double press alone keeps its own behaviour for a single one, a moment later.
     */
    fun onKey(context: Context, key: Int, down: Boolean, longPress: Boolean, repeat: Boolean, again: () -> Unit, notice: (title: String, text: String) -> Unit): Boolean {
        if (replaying) return false
        SkUi.init(context)
        val code = skKeyButton(key)
        val slots = map()[code]
        val double = slots?.double != null
        val holdBack = slots?.hold != null && key in net.prototux.aare.car.KeyInjector.FOCUS_KEYS
        // The down and the up, without the car's repeats.
        if (double || holdBack) {
            if (!down) held[code]?.add(again) else if (!longPress && !(repeat && code in held)) held[code] = arrayListOf(again)
        }
        return when (press.onKey(code, slots?.press != null, slots?.hold != null, down, longPress, double, SystemClock.uptimeMillis(), repeat, holdBack)) {
            SkKeyPress.Result.DOUBLE -> { held.remove(code); slots?.double?.let { run(context, code, SkKeySlot.DOUBLE, it, notice) }; true }
            SkKeyPress.Result.WAIT -> {
                val events = held.remove(code).orEmpty()
                main.postDelayed({
                    if (press.expired(code)) {
                        val single = slots?.press
                        if (single != null) run(context, code, SkKeySlot.PRESS, single, notice)
                        else replay(events)
                    }
                }, SkKeyPress.DOUBLE_MS)
                true
            }
            SkKeyPress.Result.REPLAY -> { replay(held.remove(code).orEmpty()); true }
            SkKeyPress.Result.PASS -> false
            SkKeyPress.Result.SWALLOW -> true
            SkKeyPress.Result.PRESS -> { slots?.press?.let { run(context, code, SkKeySlot.PRESS, it, notice) }; true }
            SkKeyPress.Result.HOLD -> { slots?.hold?.let { run(context, code, SkKeySlot.HOLD, it, notice) }; true }
        }
    }

    /** The events of a press under way on a key with a task for the double press, to be given back; and that this is happening. */
    private val held = HashMap<Int, ArrayList<() -> Unit>>()
    private var replaying = false

    private fun replay(events: List<() -> Unit>) { replaying = true; try { events.forEach { it() } } finally { replaying = false } }

    /** Whether [key] has a task on the hold: only then does a direction of the knob get a long press (`KeyInjector`). */
    fun hasHold(key: Int): Boolean = map()[skKeyButton(key)]?.hold != null

    /** The voice button over Bluetooth: runs its task; false when it has none. */
    fun voice(context: Context, notice: (String, String) -> Unit): Boolean {
        val task = map()[SK_VOICE_KEY]?.press ?: return false
        run(context, SK_VOICE_KEY, SkKeySlot.PRESS, task, notice)
        return true
    }

    private fun run(context: Context, code: Int, slot: SkKeySlot, task: SkKeyTask, notice: (String, String) -> Unit) {
        val app = context.applicationContext
        calls.execute {
            val extras = Bundle().apply {
                putString("task", task.task)
                if (task.project.isNotEmpty()) putString("project", task.project)
                putString("source", "car_key")
            }
            val answer = call(app, "run_task", extras)?.getString("result") ?: lastFailure
            val ok = answer.startsWith("OK")
            DiagLog.add("car key task “${task.task}”${if (slot == SkKeySlot.PRESS) "" else ", ${slot.id}"}: $answer")
            main.post {
                val key = slotKey(code, slot)
                if (ok) { errors.remove(key); return@post }
                errors[key] = answer
                val text = when {
                    answer.startsWith(NO_TASK) -> app.getString(R.string.sk_keys_no_task, task.task)
                    else -> app.getString(R.string.sk_keys_failed, task.task, answer.removePrefix("ERROR:"))
                }
                notice(app.getString(R.string.sk_keys_notice_title), text)
            }
        }
    }

    /** The tasks 自由作業盤 lists, in its own order; or the reason there is no list. Not on the main thread. */
    fun listTasks(context: Context): Result<List<SkKeyTask>> {
        val answer = call(context.applicationContext, "list_tasks", null)
        val result = answer?.getString("result") ?: lastFailure
        if (answer == null || !result.startsWith("OK")) return Result.failure(IllegalStateException(result.removePrefix("ERROR:")))
        return runCatching {
            val array = JSONArray(answer.getString("tasks").orEmpty())
            (0 until array.length()).mapNotNull { i ->
                val o = array.optJSONObject(i) ?: return@mapNotNull null
                val task = o.optString("task").trim()
                // "groups" came with 自由作業盤 1.4.2+001; an older answer has none.
                val groups = o.optJSONArray("groups")?.let { g -> (0 until g.length()).map { g.optString(it).trim() }.filter { it.isNotEmpty() } }.orEmpty()
                if (task.isEmpty()) null else SkKeyTask(task, o.optString("project").trim(), groups)
            }
        }
    }

    /** Why the last [call] gave no answer at all. */
    @Volatile private var lastFailure = "ERROR:no answer"

    private fun call(app: Context, method: String, extras: Bundle?): Bundle? {
        if (runCatching { app.packageManager.getPackageInfo(PACKAGE, 0) }.isFailure) { lastFailure = "ERROR:not installed"; return null }
        val future = calls.submit(Callable { app.contentResolver.call(Uri.parse("content://$AUTHORITY"), method, null, extras) })
        return try {
            future.get(WAIT_MS, TimeUnit.MILLISECONDS) ?: run { lastFailure = "ERROR:no answer"; null }
        } catch (e: TimeoutException) {
            lastFailure = "ERROR:no answer in ${WAIT_MS / 1000} s"; null
        } catch (e: Exception) {
            val cause = e.cause ?: e
            lastFailure = "ERROR:${cause.javaClass.simpleName}: ${cause.message.orEmpty().take(120)}"; null
        }
    }
}
