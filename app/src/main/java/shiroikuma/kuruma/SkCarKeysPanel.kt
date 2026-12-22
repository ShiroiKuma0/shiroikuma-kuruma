/*
 * 白い熊 車 (shiroikuma-kuruma): the section “Car keys” of the UI page and its task picker.
 */

package shiroikuma.kuruma

import android.view.KeyEvent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.prototux.aare.R
import net.prototux.aare.car.carKeyLabelRes

/**
 * “Car keys”: one block per key the car has ever sent (upstream records them for its “Car
 * buttons”), each with a pill for the press and one for the hold, opening the task picker.
 */
@Composable
internal fun SkCarKeysSection() {
    val context = LocalContext.current
    val seen = remember { net.prototux.aare.Settings(context).carKeysSeen }
    val map = SkCarKeys.map()
    var picking by remember { mutableStateOf<Pair<Int, Boolean>?>(null) }
    RowNote(stringResource(R.string.sk_keys_intro))
    // A key with a task stays listed even when this phone has not seen it (an imported page).
    val codes = (seen.keys + map.keys).distinct()
    if (codes.isEmpty()) RowNote(stringResource(R.string.sk_keys_empty))
    codes.map { code -> code to keyLabel(code, seen[code]) }.sortedBy { it.second }.forEach { (code, label) ->
        SubHeader(label)
        val slots = map[code]
        SlotRow(code, false, slots?.press, Icons.Rounded.PlayArrow) { picking = code to false }
        SlotRow(code, true, slots?.hold, Icons.Rounded.Timer) { picking = code to true }
        if (code == KeyEvent.KEYCODE_HOME) RowNote(stringResource(R.string.sk_keys_home_hold), level = 2)
    }
    picking?.let { (code, hold) ->
        val slots = map[code]
        SkCarKeyTaskDialog(
            current = if (hold) slots?.hold else slots?.press,
            onDismiss = { picking = null },
            onChoose = { SkCarKeys.set(code, hold, it); picking = null },
        )
    }
}

/** A readable name for the key [code], as upstream's “Car buttons” shows it. */
@Composable
private fun keyLabel(code: Int, stored: String?): String {
    val res = carKeyLabelRes(code)
    return when {
        res == null -> (stored ?: KeyEvent.keyCodeToString(code)).removePrefix("KEYCODE_")
        code in KeyEvent.KEYCODE_BUTTON_1..KeyEvent.KEYCODE_BUTTON_16 -> stringResource(res, code - KeyEvent.KEYCODE_BUTTON_1 + 1)
        else -> stringResource(res)
    }
}

@Composable
private fun SlotRow(code: Int, hold: Boolean, task: SkKeyTask?, icon: ImageVector, onClick: () -> Unit) {
    val error = SkCarKeys.errors[SkCarKeys.slotKey(code, hold)]
    val name = task?.task ?: stringResource(R.string.sk_keys_none)
    val description = when {
        task == null -> null
        error == null -> if (task.project.isEmpty()) stringResource(R.string.sk_keys_any_project) else stringResource(R.string.sk_keys_project, task.project)
        error.startsWith(SkCarKeys.NO_TASK) -> stringResource(R.string.sk_keys_row_no_task)
        else -> stringResource(R.string.sk_keys_row_failed, error.removePrefix("ERROR:"))
    }
    ActionRow(
        stringResource(if (hold) R.string.sk_keys_hold else R.string.sk_keys_press, name), icon, SkRole.ICON_CALL,
        description = description, descriptionWarns = task != null && error != null, level = 2, opens = true, onClick = onClick,
    )
}

/**
 * The picker of a key's task: the tasks 白い熊 自由作業盤 lists, by project, with a search; and a
 * typed name for when it gives no list. “None” empties the slot.
 */
@Composable
private fun SkCarKeyTaskDialog(current: SkKeyTask?, onDismiss: () -> Unit, onChoose: (SkKeyTask?) -> Unit) {
    val context = LocalContext.current
    var tasks by remember { mutableStateOf<List<SkKeyTask>?>(null) }
    var failure by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var typedTask by remember { mutableStateOf(current?.task.orEmpty()) }
    var typedProject by remember { mutableStateOf(current?.project.orEmpty()) }
    LaunchedEffect(Unit) {
        val result = withContext(Dispatchers.IO) { SkCarKeys.listTasks(context) }
        result.onSuccess { tasks = it }.onFailure { failure = it.message.orEmpty() }
    }
    SkDialog(
        onDismiss = onDismiss,
        title = stringResource(R.string.sk_keys_pick_title),
        icon = Icons.Rounded.PlayArrow,
        iconTint = SkUi.color(SkRole.ICON_CALL),
        wide = true,
        buttons = {
            SkPill(stringResource(R.string.common_cancel), onClick = onDismiss)
            SkPill(stringResource(R.string.sk_keys_pick_clear)) { onChoose(null) }
            SkPill(stringResource(R.string.sk_keys_pick_use), main = true, enabled = typedTask.isNotBlank()) {
                onChoose(SkKeyTask(typedTask.trim(), typedProject.trim()))
            }
        },
    ) {
        val list = tasks
        when {
            failure != null -> Text(stringResource(R.string.sk_keys_pick_no_list, failure.orEmpty()), color = SkUi.color(SkRole.TEXT_UNSET), fontSize = noteSp())
            list == null -> Text(stringResource(R.string.sk_keys_pick_loading), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp())
            else -> {
                Field(query, stringResource(R.string.sk_keys_pick_search), search = true) { query = it }
                Spacer(Modifier.height(6.dp))
                val q = query.trim()
                val found = if (q.isEmpty()) list else list.filter { it.task.contains(q, ignoreCase = true) || it.project.contains(q, ignoreCase = true) }
                val shape = RoundedCornerShape(12.dp)
                if (found.isEmpty()) Text(stringResource(R.string.sk_keys_pick_nothing), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp())
                else LazyColumn(Modifier.fillMaxWidth().heightIn(max = 280.dp).clip(shape).border(1.25.dp, SkUi.color(SkRole.DIALOG_FRAME), shape).padding(6.dp)) {
                    items(found.size) { i ->
                        val t = found[i]
                        // The project heads its tasks: shown where it changes.
                        if (t.project.isNotEmpty() && (i == 0 || found[i - 1].project != t.project)) {
                            Text(t.project, color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp(), fontWeight = FontWeight.Bold, maxLines = 1,
                                modifier = Modifier.padding(start = 12.dp, top = if (i == 0) 2.dp else 8.dp, bottom = 2.dp))
                        }
                        val selected = current != null && t.task == current.task && (current.project.isEmpty() || t.project == current.project)
                        Row(
                            Modifier.fillMaxWidth().clip(skPillShape())
                                .then(if (selected) Modifier.skPillFrame(true, SkUi.color(SkRole.PILL_FRAME)) else Modifier)
                                .clickable { onChoose(t) }.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ChoiceMark(selected)
                            Spacer(Modifier.width(10.dp))
                            Text(t.task, color = SkUi.color(SkRole.DIALOG_TEXT), fontSize = labelSp(), fontWeight = if (selected) FontWeight.Bold else null)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(stringResource(R.string.sk_keys_pick_typed), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp(), modifier = Modifier.padding(bottom = 4.dp))
        Field(typedTask, stringResource(R.string.sk_keys_pick_task)) { typedTask = it }
        Spacer(Modifier.height(6.dp))
        Field(typedProject, stringResource(R.string.sk_keys_pick_project)) { typedProject = it }
    }
}

/** A one-line text field in the look of the fields: a thin frame, the hint dim while it is empty. */
@Composable
private fun Field(value: String, hint: String, search: Boolean = false, onChange: (String) -> Unit) {
    val style = TextStyle(color = SkUi.color(SkRole.FIELD_TEXT), fontSize = labelSp())
    val shape = RoundedCornerShape(24.dp)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 44.dp).background(SkUi.color(SkRole.DIALOG_GROUND), shape)
            .border(1.25.dp, SkUi.color(SkRole.FIELD_FRAME), shape).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (search) {
            Icon(Icons.Rounded.Search, null, tint = SkUi.color(SkRole.FIELD_FRAME), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Box(Modifier.weight(1f).padding(vertical = 10.dp)) {
            if (value.isEmpty()) Text(hint, style = style.copy(color = SkUi.color(SkRole.TEXT_NOTE)), maxLines = 1)
            BasicTextField(
                value = value, onValueChange = onChange, singleLine = true, textStyle = style,
                cursorBrush = SolidColor(SkUi.color(SkRole.FIELD_FRAME)), modifier = Modifier.fillMaxWidth().semantics { contentDescription = hint },
            )
        }
    }
}
