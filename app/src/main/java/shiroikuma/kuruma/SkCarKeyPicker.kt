/*
 * 白い熊 車 (shiroikuma-kuruma): the picker of a car key's task — almost the whole screen, the
 * tasks of 白い熊 自由作業盤 as a tree of projects, groups and tasks (白い熊, 2026-12-22).
 */

package shiroikuma.kuruma

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import net.prototux.aare.R

/** The colours of the projects' icons, in turn: no two neighbours share one. */
private val PROJECT_ROLES = listOf(SkRole.SEC_REACH, SkRole.SEC_WORDS, SkRole.SEC_FRAME, SkRole.SEC_CONTROLS, SkRole.SEC_FLASH, SkRole.SEC_BASE)

/** How far a level of the tree stands in from the one above. */
private val INDENT = 24.dp

/** A row of the tree as the list draws it. */
private sealed class PickRow {
    class Head(val branch: SkTaskNode.Branch, val depth: Int, val role: SkRole, val first: Boolean) : PickRow()
    class Task(val task: SkKeyTask, val depth: Int) : PickRow()
}

/** The open part of the tree as rows, top to bottom. */
private fun rows(projects: List<SkTaskNode.Branch>, open: Set<String>): List<PickRow> {
    val out = ArrayList<PickRow>()
    fun walk(node: SkTaskNode, depth: Int, role: SkRole, first: Boolean) {
        when (node) {
            is SkTaskNode.Leaf -> out += PickRow.Task(node.task, depth)
            is SkTaskNode.Branch -> {
                out += PickRow.Head(node, depth, role, first)
                if (node.key in open) node.children.forEach { walk(it, depth + 1, role, false) }
            }
        }
    }
    projects.forEachIndexed { i, p -> walk(p, 0, PROJECT_ROLES[i % PROJECT_ROLES.size], i == 0) }
    return out
}

private fun isCurrent(t: SkKeyTask, current: SkKeyTask?) =
    current != null && t.task == current.task && (current.project.isEmpty() || t.project == current.project)

/**
 * The picker of a key's task. From the top: which slot it is for, the present task with “None”
 * to empty the slot, the search, the tree (projects and groups folded, but for the way to the
 * present task), a typed name folded away at the bottom, and “Cancel”. A tap on a task chooses it.
 */
@Composable
internal fun SkCarKeyTaskDialog(slot: String, current: SkKeyTask?, onDismiss: () -> Unit, onChoose: (SkKeyTask?) -> Unit) {
    val context = LocalContext.current
    var tasks by remember { mutableStateOf<List<SkKeyTask>?>(null) }
    var failure by remember { mutableStateOf<String?>(null) }
    var query by remember { mutableStateOf("") }
    var open by remember { mutableStateOf(emptySet<String>()) }
    var byName by remember { mutableStateOf(false) }
    var typedTask by remember { mutableStateOf(current?.task.orEmpty()) }
    var typedProject by remember { mutableStateOf(current?.project.orEmpty()) }
    LaunchedEffect(Unit) {
        val result = withContext(Dispatchers.IO) { SkCarKeys.listTasks(context) }
        result.onSuccess { list ->
            // The way to the present task stands open; with one project only, that project.
            val at = list.firstOrNull { isCurrent(it, current) }
            open = when {
                at != null -> skTaskPath(at)
                list.map { it.project }.distinct().size == 1 -> setOf(skProjectKey(list.first().project))
                else -> emptySet()
            }
            tasks = list
        }.onFailure { failure = it.message.orEmpty(); byName = true }
    }
    val projects = remember(tasks) { tasks?.let(::skTaskTree) }
    val choose: (SkKeyTask) -> Unit = { onChoose(SkKeyTask(it.task, it.project)) }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val shape = RoundedCornerShape(SkUi.dp(SkSize.DIALOG_RADIUS))
        val frame = SkUi.dp(SkSize.DIALOG_FRAME)
        val edge = SkUi.color(SkRole.DIALOG_FRAME)
        Column(
            Modifier.imePadding().padding(horizontal = 12.dp).widthIn(max = 720.dp).fillMaxWidth().fillMaxHeight(0.94f)
                .clip(shape).background(SkUi.color(SkRole.DIALOG_GROUND))
                .then(if (frame.value > 0f) Modifier.border(frame, edge, shape) else Modifier),
        ) {
            // The head: what is being chosen, and for which key.
            Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val size = SkUi.size(SkSize.HEADING_SIZE).sp
                    Icon(Icons.Rounded.PlayArrow, null, tint = SkUi.color(SkRole.ICON_CALL), modifier = Modifier.size(skIconSize(size)))
                    Spacer(Modifier.width(10.dp))
                    Text(stringResource(R.string.sk_keys_pick_title), color = SkUi.color(SkRole.DIALOG_TITLE), fontSize = size,
                        fontWeight = FontWeight(SkUi.size(SkSize.HEADING_WEIGHT)), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Spacer(Modifier.height(2.dp))
                Text(slot, color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp())
                Spacer(Modifier.height(10.dp))
                PresentTask(current) { onChoose(null) }
                if (projects != null) {
                    Spacer(Modifier.height(10.dp))
                    SkField(query, stringResource(R.string.sk_keys_pick_search), search = true) { query = it }
                }
            }
            Rule(edge)
            // The middle: the tree, the hits of a search, or why there is neither.
            Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 12.dp)) {
                val list = tasks
                val q = query.trim()
                when {
                    failure != null -> Text(stringResource(R.string.sk_keys_pick_no_list, failure.orEmpty()), color = SkUi.color(SkRole.TEXT_UNSET),
                        fontSize = noteSp(), modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp))
                    list == null || projects == null -> Text(stringResource(R.string.sk_keys_pick_loading), color = SkUi.color(SkRole.TEXT_NOTE),
                        fontSize = noteSp(), modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp))
                    list.isEmpty() -> Text(stringResource(R.string.sk_keys_pick_no_tasks), color = SkUi.color(SkRole.TEXT_NOTE),
                        fontSize = noteSp(), modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp))
                    q.isNotEmpty() -> {
                        val found = list.filter { t -> t.task.contains(q, true) || t.project.contains(q, true) || t.groups.any { it.contains(q, true) } }
                        if (found.isEmpty()) Text(stringResource(R.string.sk_keys_pick_nothing), color = SkUi.color(SkRole.TEXT_NOTE),
                            fontSize = noteSp(), modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp))
                        else LazyColumn(Modifier.fillMaxWidth()) {
                            items(found.size) { i ->
                                val t = found[i]
                                val where = (listOf(t.project.ifEmpty { stringResource(R.string.sk_keys_pick_unfiled) }) + t.groups).joinToString(" › ")
                                TaskRow(t.task, where, 0, emptyList(), isCurrent(t, current)) { choose(t) }
                                if (i < found.lastIndex) SkDivider()
                            }
                        }
                    }
                    else -> {
                        val shown = rows(projects, open)
                        LazyColumn(Modifier.fillMaxWidth()) {
                            items(shown.size) { i ->
                                when (val row = shown[i]) {
                                    is PickRow.Head -> {
                                        if (row.depth == 0 && !row.first) SkDivider()
                                        val key = row.branch.key
                                        HeadRow(row, key in open) { open = if (key in open) open - key else open + key }
                                    }
                                    is PickRow.Task -> {
                                        TaskRow(row.task.task, null, row.depth, rules(shown, i), isCurrent(row.task, current)) { choose(row.task) }
                                        if (shown.getOrNull(i + 1) is PickRow.Task) SkDivider(Modifier.padding(start = INDENT * row.depth + 40.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Rule(edge)
            // The foot: a typed name, folded away, and the one way out.
            Column(Modifier.padding(horizontal = 12.dp)) {
                Row(
                    Modifier.fillMaxWidth().clickable { byName = !byName }.padding(horizontal = 6.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Edit, null, tint = SkUi.color(SkRole.ICON_CONTACT), modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.sk_keys_pick_typed), color = SkUi.color(SkRole.DIALOG_TEXT), fontSize = labelSp(), modifier = Modifier.weight(1f))
                    Chevron(byName)
                }
                if (byName) {
                    SkField(typedTask, stringResource(R.string.sk_keys_pick_task)) { typedTask = it }
                    Spacer(Modifier.height(6.dp))
                    SkField(typedProject, stringResource(R.string.sk_keys_pick_project)) { typedProject = it }
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth()) {
                        Spacer(Modifier.weight(1f))
                        SkPill(stringResource(R.string.sk_keys_pick_use), enabled = typedTask.isNotBlank()) { onChoose(SkKeyTask(typedTask.trim(), typedProject.trim())) }
                    }
                    Spacer(Modifier.height(4.dp))
                }
            }
            SkDivider()
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Spacer(Modifier.weight(1f))
                // The only button, and the safe one: the thick pill (白い熊, 2026-12-22).
                SkPill(stringResource(R.string.common_cancel), main = true, onClick = onDismiss)
            }
        }
    }
}

/** The task the slot has now, on the selected ground, with the pill that empties the slot. */
@Composable
private fun PresentTask(current: SkKeyTask?, onClear: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().clip(shape).background(SkUi.color(SkRole.SELECTED_GROUND)).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChoiceMark(current != null)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            if (current == null) {
                Text(stringResource(R.string.sk_keys_pick_now_none), color = SkUi.color(SkRole.TEXT_NOTE), fontSize = labelSp())
            } else {
                Text(current.task, color = SkUi.color(SkRole.SELECTED_TEXT), fontSize = labelSp(), fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    if (current.project.isEmpty()) stringResource(R.string.sk_keys_pick_now_any) else stringResource(R.string.sk_keys_pick_now_project, current.project),
                    color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp(), maxLines = 1, overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (current != null) {
            Spacer(Modifier.width(8.dp))
            SkPill(stringResource(R.string.sk_keys_pick_clear), icon = Icons.Rounded.Close, destructive = true, onClick = onClear)
        }
    }
}

/** A project or a group: its icon in the project's colour, the name, the number of tasks, and › folded or ⌄ open. */
@Composable
private fun HeadRow(row: PickRow.Head, open: Boolean, onToggle: () -> Unit) {
    val project = row.branch.project
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onToggle).padding(start = INDENT * row.depth + 6.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(if (project) Icons.Rounded.Layers else Icons.AutoMirrored.Rounded.FormatListBulleted, null, tint = SkUi.color(row.role), modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            if (project && row.branch.name.isEmpty()) stringResource(R.string.sk_keys_pick_unfiled) else row.branch.name,
            color = SkUi.color(SkRole.DIALOG_TEXT), fontSize = labelSp(), fontWeight = if (project) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
        )
        Text("${row.branch.count}", color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp(), fontFamily = FontFamily.Monospace, modifier = Modifier.padding(horizontal = 8.dp))
        Chevron(open)
    }
}

/**
 * A task: the run triangle and its name; the present one with the choice mark, bold, in a thick
 * frame. [where] says under a hit of the search which project and groups it is in. [rules] are the
 * levels above it that go on below this row, each drawn as a dim line at its left.
 */
@Composable
private fun TaskRow(name: String, where: String?, depth: Int, rules: List<Int>, selected: Boolean, onClick: () -> Unit) {
    val line = SkUi.color(SkRole.TEXT_NOTE)
    val pill = skPillShape()
    Box(Modifier.fillMaxWidth().drawBehind {
        rules.forEach { level ->
            val x = (INDENT * level + 17.dp).toPx()
            drawLine(line, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.5.dp.toPx())
        }
    }) {
        Row(
            Modifier.padding(start = INDENT * depth, top = 2.dp, bottom = 2.dp).fillMaxWidth().clip(pill)
                .then(if (selected) Modifier.background(SkUi.color(SkRole.SELECTED_GROUND)).skPillFrame(true, SkUi.color(SkRole.PILL_FRAME)) else Modifier)
                .clickable(onClick = onClick).padding(horizontal = 6.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(22.dp), contentAlignment = Alignment.Center) {
                if (selected) ChoiceMark(true) else Icon(Icons.Rounded.PlayArrow, null, tint = SkUi.color(SkRole.ICON_CALL), modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = SkUi.color(if (selected) SkRole.SELECTED_TEXT else SkRole.DIALOG_TEXT), fontSize = labelSp(),
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (where != null) Text(where, color = SkUi.color(SkRole.TEXT_NOTE), fontSize = noteSp(), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** The levels above the task at [index] whose branch is still open there: every one, as a task is always inside all of them. */
private fun rules(shown: List<PickRow>, index: Int): List<Int> {
    val depth = (shown[index] as? PickRow.Task)?.depth ?: return emptyList()
    return (0 until depth).toList()
}

@Composable
private fun Chevron(open: Boolean) {
    Icon(if (open) Icons.Rounded.ExpandMore else Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = SkUi.color(SkRole.ICON_BUTTON), modifier = Modifier.size(22.dp))
}

/** A line across the dialog in its frame's colour, between head, list and foot. */
@Composable
private fun Rule(color: Color) {
    Box(Modifier.fillMaxWidth().height(1.dp).background(color))
}

/** A one-line text field in the look of the fields: a thin frame, the hint dim while it is empty. */
@Composable
internal fun SkField(value: String, hint: String, search: Boolean = false, onChange: (String) -> Unit) {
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
        if (search && value.isNotEmpty()) {
            Icon(Icons.Rounded.Close, null, tint = SkUi.color(SkRole.FIELD_FRAME), modifier = Modifier.size(22.dp).clip(RoundedCornerShape(11.dp)).clickable { onChange("") })
        }
    }
}
