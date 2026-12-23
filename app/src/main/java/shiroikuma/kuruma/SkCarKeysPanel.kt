/*
 * 白い熊 車 (shiroikuma-kuruma): the section “Car keys” of the UI page and its task picker.
 */

package shiroikuma.kuruma

import android.view.KeyEvent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import net.prototux.aare.R
import net.prototux.aare.car.carKeyLabelRes

/**
 * “Car keys”: one block per key the car has ever sent (upstream records them for its “Car
 * buttons”), each with a pill for the press and one for the hold, opening the task picker.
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
    val codes = (seen.keys + map.keys).distinct()
    if (codes.isEmpty()) RowNote(stringResource(R.string.sk_keys_empty))
    codes.map { code -> code to keyLabel(code, seen[code]) }.sortedBy { it.second }.forEach { (code, label) ->
        SubHeader(label)
        val slots = map[code]
        SlotRow(code, SkKeySlot.PRESS, slots?.press, Icons.Rounded.PlayArrow) { picking = code to SkKeySlot.PRESS }
        SlotRow(code, SkKeySlot.DOUBLE, slots?.double, Icons.Rounded.FastForward) { picking = code to SkKeySlot.DOUBLE }
        SlotRow(code, SkKeySlot.HOLD, slots?.hold, Icons.Rounded.Timer) { picking = code to SkKeySlot.HOLD }
        if (code == KeyEvent.KEYCODE_HOME) RowNote(stringResource(R.string.sk_keys_home_hold), level = 2)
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

/** A readable name for the key [code], as upstream's “Car buttons” shows it. */
@Composable
internal fun keyLabel(code: Int, stored: String?): String {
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
        description = description, descriptionWarns = task != null && error != null, level = 2, opens = true, onClick = onClick,
    )
}
