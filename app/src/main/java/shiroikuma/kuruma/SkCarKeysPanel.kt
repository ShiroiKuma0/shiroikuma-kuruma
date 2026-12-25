/*
 * 白い熊 車 (shiroikuma-kuruma): the section “Car keys” of the UI page and its task picker.
 */

package shiroikuma.kuruma

import android.view.KeyEvent
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import net.prototux.aare.R
import net.prototux.aare.car.carKeyLabelRes

/**
 * “Car keys”: the keys the car has ever sent (upstream records them for its “Car buttons”) in the
 * blocks of [SkKeyBlock], each with a pill per kind of press, opening the task picker.
 */
@Composable
internal fun SkCarKeysSection() {
    val context = LocalContext.current
    val seen = remember(SkKeyTest.seen.size) { net.prototux.aare.Settings(context).carKeysSeen }
    val map = SkCarKeys.map()
    var picking by remember { mutableStateOf<Pair<Int, SkKeySlot>?>(null) }
    RowNote(stringResource(R.string.sk_keys_intro))
    SkKeyTestRows()
    // A key with a task stays listed even when this phone has not seen it (an imported page).
    val codes = (seen.keys.map(::skKeyButton) + map.keys).distinct() - SK_VOICE_KEY - SK_KEYS_LEFT_OUT
    if (codes.isEmpty()) RowNote(stringResource(R.string.sk_keys_empty))
    // The voice button that comes over Bluetooth is always there: one press, no hold and no double press.
    skKeyBlocks(codes + SK_VOICE_KEY).forEach { (block, keys) ->
        SubHeader(stringResource(block.label))
        keys.forEach { code ->
            val slots = map[code]
            val canHold = skCanHold(code, SkUi.carKeyHolds)
            val voice = code == SK_VOICE_KEY
            KeyHeader(keyLabel(code, seen[code]), canHold)
            SlotRow(code, SkKeySlot.PRESS, slots?.press, if (voice) Icons.Rounded.Mic else Icons.Rounded.PlayArrow) { picking = code to SkKeySlot.PRESS }
            if (!voice) SlotRow(code, SkKeySlot.DOUBLE, slots?.double, Icons.Rounded.FastForward) { picking = code to SkKeySlot.DOUBLE }
            // No pill where a hold cannot arrive; one with a task on it stays, so that the task can be taken off.
            if (!voice && (canHold != false || slots?.hold != null)) SlotRow(code, SkKeySlot.HOLD, slots?.hold, Icons.Rounded.Timer) { picking = code to SkKeySlot.HOLD }
            if (code == KeyEvent.KEYCODE_HOME) RowNote(stringResource(R.string.sk_keys_home_hold), level = 3)
            if (voice) RowNote(stringResource(R.string.sk_voice_note), level = 3)
        }
    }
    picking?.let { (code, slot) ->
        val slots = map[code]
        val key = keyLabel(code, seen[code])
        SkCarKeyTaskDialog(
            slot = stringResource(when (slot) { SkKeySlot.HOLD -> R.string.sk_keys_pick_slot_hold; SkKeySlot.DOUBLE -> R.string.sk_keys_pick_slot_double; SkKeySlot.PRESS -> R.string.sk_keys_pick_slot_press }, key),
            current = slots?.get(slot),
            onDismiss = { picking = null },
            onChoose = { SkCarKeys.set(code, slot, it); picking = null },
        )
    }
}

/** A key's name, and beside it whether the car tells a hold of it from a press ([skCanHold]). */
@Composable
private fun KeyHeader(name: String, canHold: Boolean?) {
    val ink = SkUi.color(when (canHold) { true -> SkRole.ICON_CALL; false -> SkRole.ICON_DELETE; null -> SkRole.TEXT_NOTE })
    Row(Modifier.padding(start = skIndent(2), end = SK_EDGE, top = 8.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(name, color = SkUi.color(SkRole.LIST_PRIMARY), fontSize = labelSp(), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f, fill = false))
        Spacer(Modifier.width(14.dp))
        Icon(if (canHold == false) Icons.Rounded.TimerOff else Icons.Rounded.Timer, null, tint = ink, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(5.dp))
        Text(stringResource(when (canHold) { true -> R.string.sk_keys_can_hold; false -> R.string.sk_keys_cannot_hold; null -> R.string.sk_keys_hold_unknown }), color = ink, fontSize = noteSp())
    }
}

/** A readable name for the key [code], as upstream's “Car buttons” shows it. */
@Composable
internal fun keyLabel(code: Int, stored: String?): String {
    if (code == SK_VOICE_KEY) return stringResource(R.string.sk_voice_key)
    val res = carKeyLabelRes(code)
    return when {
        res == null -> (stored ?: KeyEvent.keyCodeToString(code)).removePrefix("KEYCODE_")
        code in KeyEvent.KEYCODE_BUTTON_1..KeyEvent.KEYCODE_BUTTON_16 -> stringResource(res, code - KeyEvent.KEYCODE_BUTTON_1 + 1)
        else -> stringResource(res)
    }
}

@Composable
private fun SlotRow(code: Int, slot: SkKeySlot, task: SkKeyTask?, icon: ImageVector, onClick: () -> Unit) {
    val error = SkCarKeys.errors[SkCarKeys.slotKey(code, slot)]
    val name = task?.task ?: stringResource(R.string.sk_keys_none)
    val description = when {
        task == null -> null
        error == null -> if (task.project.isEmpty()) stringResource(R.string.sk_keys_any_project) else stringResource(R.string.sk_keys_project, task.project)
        error.startsWith(SkCarKeys.NO_TASK) -> stringResource(R.string.sk_keys_row_no_task)
        else -> stringResource(R.string.sk_keys_row_failed, error.removePrefix("ERROR:"))
    }
    ActionRow(
        stringResource(when (slot) { SkKeySlot.HOLD -> R.string.sk_keys_hold; SkKeySlot.DOUBLE -> R.string.sk_keys_double; SkKeySlot.PRESS -> R.string.sk_keys_press }, name), icon, SkRole.ICON_CALL,
        description = description, descriptionWarns = task != null && error != null, level = 3, opens = true, onClick = onClick,
    )
}
