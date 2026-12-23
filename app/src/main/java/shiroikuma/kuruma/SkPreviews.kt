package shiroikuma.kuruma

import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Message
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ToggleOn
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WebAsset
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import net.prototux.aare.R
import shiroikuma.kuruma.m3.Checkbox
import shiroikuma.kuruma.m3.FilterChip
import shiroikuma.kuruma.m3.RadioButton
import shiroikuma.kuruma.m3.Slider

// The previews of the UI page: each section opens with one, drawn from the same roles, measures
// and fonts as the real thing, so that a slider or a colour is seen changing as it is moved.

/** The frame around a preview: the page's ground inside a thin dim rule, so that a preview reads as a sample. */
@Composable
private fun PreviewFrame(padding: androidx.compose.ui.unit.Dp = 10.dp, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(Modifier.fillMaxWidth().clip(shape).background(SkUi.color(SkRole.GROUND)).border(1.dp, SkUi.color(SkRole.ROW_RULE), shape).padding(padding)) { content() }
}

@Composable
private fun phoneFamily(font: SkFont) = SkUi.fontRevision.let { r -> LocalContext.current.let { c -> remember(SkUi.font(font), r) { SkFonts.family(c, SkUi.font(font)) } } }

@Composable
internal fun FoundationPreview() = PreviewFrame {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(R.string.sk_pv_accent_on_ground), color = SkUi.color(SkRole.ACCENT), fontSize = labelSp(), fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.sk_pv_selected), color = SkUi.color(SkRole.SELECTED_TEXT), fontSize = labelSp(),
            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(SkUi.color(SkRole.SELECTED_GROUND)).padding(horizontal = 10.dp, vertical = 4.dp))
        Text(stringResource(R.string.sk_pv_warning), color = SkUi.color(SkRole.WARNING), fontSize = labelSp())
        Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(SkUi.color(SkRole.SELECTED_GROUND))) {
            Box(Modifier.fillMaxWidth(0.6f).fillMaxHeight().background(SkUi.color(SkRole.PROGRESS)))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ButtonsPreview() = PreviewFrame {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SkPill(stringResource(R.string.sk_pv_main), main = true) {}
        SkPill(stringResource(R.string.sk_pv_regular)) {}
        SkPill(stringResource(R.string.sk_pv_opens), opens = true, icon = Icons.Rounded.Settings, iconTint = SkUi.color(SkRole.ICON_VIEW)) {}
        SkPill(stringResource(R.string.sk_pv_delete), destructive = true, icon = Icons.Rounded.Delete) {}
        SkPill(stringResource(R.string.sk_pv_disabled), enabled = false) {}
        Icon(Icons.Rounded.Settings, null, tint = SkUi.color(SkRole.ICON_BUTTON), modifier = Modifier.size(28.dp))
    }
}

@Composable
internal fun TextPreview() = PreviewFrame {
    val scale = SkUi.size(SkSize.TEXT_SCALE) / 100f
    val text = phoneFamily(SkFont.PHONE_TEXT)
    val heading = phoneFamily(SkFont.PHONE_HEADING)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(R.string.sk_pv_heading), color = SkUi.color(SkRole.TEXT_HEADING), fontFamily = heading,
            fontSize = (SkUi.size(SkSize.HEADING_SIZE) * scale).sp, fontWeight = FontWeight(SkUi.size(SkSize.HEADING_WEIGHT)))
        Text(stringResource(R.string.sk_pv_body), color = SkUi.color(SkRole.TEXT_BODY), fontFamily = text,
            fontSize = (SkUi.size(SkSize.LABEL_SIZE) * scale).sp, fontWeight = FontWeight(SkUi.size(SkSize.TEXT_WEIGHT)))
        Text(stringResource(R.string.sk_pv_note), color = SkUi.color(SkRole.TEXT_NOTE), fontFamily = text, fontSize = (SkUi.size(SkSize.NOTE_SIZE) * scale).sp)
        Text(stringResource(R.string.sk_pv_unset), color = SkUi.color(SkRole.TEXT_UNSET), fontFamily = text, fontSize = (SkUi.size(SkSize.NOTE_SIZE) * scale).sp)
        val shape = RoundedCornerShape(6.dp)
        Text(stringResource(R.string.sk_pv_field), color = SkUi.color(SkRole.FIELD_TEXT), fontFamily = text, fontSize = (SkUi.size(SkSize.LABEL_SIZE) * scale).sp,
            modifier = Modifier.fillMaxWidth().border(1.25.dp, SkUi.color(SkRole.FIELD_FRAME), shape).padding(horizontal = 12.dp, vertical = 8.dp))
    }
}

@Composable
internal fun SwitchesPreview() = PreviewFrame {
    var on by remember { mutableStateOf(true) }
    var at by remember { mutableFloatStateOf(0.6f) }
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            SkSwitch(on, { on = it })
            SkSwitch(!on, { on = !it })
            Checkbox(checked = on, onCheckedChange = { on = it })
            Checkbox(checked = !on, onCheckedChange = { on = !it })
            RadioButton(selected = on, onClick = { on = true })
            RadioButton(selected = !on, onClick = { on = false })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = on, onClick = { on = true }, label = { Text(stringResource(R.string.sk_pv_chip_a)) })
            FilterChip(selected = !on, onClick = { on = false }, label = { Text(stringResource(R.string.sk_pv_chip_b)) })
        }
        Slider(value = at, onValueChange = { at = it }, modifier = Modifier.height(32.dp))
    }
}

@Composable
internal fun DialogPreview() = PreviewFrame {
    SkDialogPanel(
        title = stringResource(R.string.sk_pv_dialog_title), icon = Icons.Rounded.WebAsset,
        buttons = {
            SkPill(stringResource(R.string.common_cancel)) {}
            SkPill(stringResource(R.string.common_ok), main = true) {}
        },
    ) { Text(stringResource(R.string.sk_pv_dialog_text)) }
}

@Composable
private fun MenuLine(label: String, icon: ImageVector, tint: SkRole, destructive: Boolean = false, opens: Boolean = false) {
    val shape = skPillShape()
    val ink = SkUi.color(if (destructive) SkRole.ICON_DELETE else SkRole.MENU_LABEL)
    val frame = SkUi.dp(SkSize.MENU_FRAME)
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp).clip(shape)
            .then(if (frame.value > 0f) Modifier.border(frame, if (destructive) ink else SkUi.color(SkRole.MENU_FRAME), shape) else Modifier)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = SkUi.color(tint), modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = ink, fontSize = labelSp(), modifier = Modifier.weight(1f))
        if (opens) Text("›", color = ink, fontSize = labelSp())
    }
}

@Composable
internal fun MenuPreview() = PreviewFrame {
    var on by remember { mutableStateOf(true) }
    val shape = RoundedCornerShape(12.dp)
    Column(Modifier.fillMaxWidth().clip(shape).background(SkUi.color(SkRole.MENU_GROUND)).border(1.dp, SkUi.color(SkRole.MENU_FRAME), shape).padding(vertical = 5.dp)) {
        MenuLine(stringResource(R.string.sk_role_icon_view), Icons.Rounded.Visibility, SkRole.ICON_VIEW, opens = true)
        MenuLine(stringResource(R.string.sk_role_icon_call), Icons.Rounded.Call, SkRole.ICON_CALL)
        MenuLine(stringResource(R.string.sk_role_icon_message), Icons.AutoMirrored.Rounded.Message, SkRole.ICON_MESSAGE)
        MenuLine(stringResource(R.string.sk_role_icon_contact), Icons.Rounded.Person, SkRole.ICON_CONTACT)
        MenuLine(stringResource(R.string.sk_role_icon_share), Icons.Rounded.Share, SkRole.ICON_SHARE)
        MenuLine(stringResource(R.string.sk_role_icon_block), Icons.Rounded.Block, SkRole.ICON_BLOCK)
        Box(Modifier.padding(horizontal = 8.dp, vertical = 3.dp).fillMaxWidth().height(1.dp).background(SkUi.color(SkRole.MENU_DIVIDER)))
        Row(Modifier.fillMaxWidth().height(36.dp).padding(start = 22.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.ToggleOn, null, tint = SkUi.color(SkRole.ICON_VIEW), modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(12.dp))
            Text(stringResource(R.string.sk_pv_toggle), color = SkUi.color(SkRole.MENU_LABEL), fontSize = labelSp(), modifier = Modifier.weight(1f))
            SkSwitch(on, { on = it }, small = true)
        }
        Box(Modifier.padding(horizontal = 8.dp, vertical = 3.dp).fillMaxWidth().height(1.dp).background(SkUi.color(SkRole.MENU_DIVIDER)))
        MenuLine(stringResource(R.string.sk_role_icon_delete), Icons.Rounded.Delete, SkRole.ICON_DELETE, destructive = true)
    }
}

@Composable
internal fun ListsPreview() = PreviewFrame {
    val shape = RoundedCornerShape(SkUi.dp(SkSize.CARD_RADIUS))
    val frame = SkUi.dp(SkSize.CARD_FRAME)
    Column {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(R.string.sk_ui_sec_buttons to SkRole.SEC_CONTROLS, R.string.sk_ui_sec_text to SkRole.SEC_WORDS).forEach { (label, tint) ->
                Row(Modifier.clip(CircleShape).border(1.25.dp, SkUi.color(SkRole.CHIP_FRAME), CircleShape).padding(horizontal = 9.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Palette, null, tint = SkUi.color(tint), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(stringResource(label), color = SkUi.color(SkRole.CHIP_TEXT), fontSize = noteSp(), maxLines = 1)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Column(
            Modifier.fillMaxWidth().clip(shape).background(SkUi.color(SkRole.CARD_GROUND))
                .then(if (frame.value > 0f) Modifier.border(frame, SkUi.color(SkRole.CARD_FRAME), shape) else Modifier).padding(14.dp),
        ) {
            Text(stringResource(R.string.sk_pv_list_primary), color = SkUi.color(SkRole.LIST_PRIMARY), fontSize = labelSp())
            Text(stringResource(R.string.sk_pv_list_secondary), color = SkUi.color(SkRole.LIST_SECONDARY), fontSize = noteSp())
            SkDivider(Modifier.padding(vertical = 6.dp))
            Row {
                Box(Modifier.width(2.dp).height(34.dp).background(SkUi.color(SkRole.ROW_RULE)))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(stringResource(R.string.sk_pv_list_primary), color = SkUi.color(SkRole.LIST_PRIMARY), fontSize = labelSp(), fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.sk_pv_list_secondary), color = SkUi.color(SkRole.LIST_SECONDARY), fontSize = noteSp())
                }
            }
        }
    }
}

/** A small car screen: the bar with its clock and buttons, and a card beside it, in the car's roles. */
@Composable
internal fun CarPreview() = PreviewFrame(padding = 1.dp) {
    // The car screen does not take the phone's font size setting: a text of the picture is
    // measured without it, or the clock and the cards would stand larger here than on the car.
    val phone = androidx.compose.ui.platform.LocalDensity.current
    androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalDensity provides androidx.compose.ui.unit.Density(phone.density, 1f),
    ) { CarPicture() }
}

/** An item of the pictured bar: its own size, at [bias] across the bar, cut where it does not fit. */
private fun Modifier.barAt(bias: Float): Modifier = fillMaxWidth().wrapContentWidth(androidx.compose.ui.BiasAlignment.Horizontal(bias), unbounded = true)

@Composable
private fun CarPicture() {
    val context = LocalContext.current
    val family = SkUi.fontRevision.let { r -> remember(SkUi.font(SkFont.CAR_TEXT), r) { SkFonts.family(context, SkUi.font(SkFont.CAR_TEXT)) } }
    val scale = SkUi.size(SkSize.CAR_TEXT_SCALE) / 100f
    val weight = FontWeight(SkUi.size(SkSize.CAR_TEXT_WEIGHT))
    val main = SkUi.dp(SkSize.CAR_MAIN_FRAME)
    val cardFrame = SkUi.dp(SkSize.CAR_CARD_FRAME)
    // Half size: a car screen is drawn large, and the page is narrow.
    val radius = SkUi.dp(SkSize.CAR_CARD_RADIUS) / 2
    Row(Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(9.dp)).background(SkUi.color(SkRole.CAR_GROUND))) {
        // The bar at half its size: its width, the padding at its ends, the buttons, their icons and frames.
        val barWidth = SkUi.dp(SkSize.CAR_BAR_WIDTH)
        val barIcon = 18.dp * (SkUi.size(SkSize.CAR_BAR_ICON) / 100f)
        val barButton = maxOf(SkUi.dp(SkSize.CAR_BAR_BUTTON) / 2, barIcon)
        val barGap = SkUi.dp(SkSize.CAR_BAR_GAP) / 2
        val barFrame = SkUi.dp(SkSize.CAR_BAR_FRAME)
        val barBias = (SkUi.size(SkSize.CAR_BAR_ALIGN) - 50) / 50f
        val clockBias = (SkUi.size(SkSize.CAR_BAR_CLOCK_ALIGN) - 50) / 50f
        val statusBias = (SkUi.size(SkSize.CAR_BAR_STATUS_ALIGN) - 50) / 50f
        val across = androidx.compose.ui.BiasAlignment.Horizontal(barBias)
        val ink = SkUi.color(SkRole.CAR_TEXT)
        // A button of the bar: a symbol, moved outward by its rim as on the car, or a built-in app's picture.
        val button: @Composable (ImageVector?, Int?, Boolean) -> Unit = { symbol, picture, selected ->
            val shape = RoundedCornerShape(6.dp)
            Box(
                Modifier.barAt(barBias).then(if (picture != null) Modifier.size(barIcon * 4 / 3) else Modifier.size(barButton, if (symbol == Icons.Rounded.Mic) barButton else barIcon)).clip(shape).background(SkUi.color(if (selected) SkRole.CAR_SELECTED_GROUND else SkRole.CAR_BAR_GROUND))
                    .then(if (barFrame.value > 0f) Modifier.border(barFrame / 2, SkUi.color(SkRole.CAR_BAR_FRAME), shape) else Modifier),
                contentAlignment = androidx.compose.ui.BiasAlignment(barBias, 0f),
            ) {
                if (symbol != null) Icon(symbol, null, tint = SkUi.color(SkRole.CAR_ACCENT), modifier = Modifier.size(barIcon).offset(x = barIcon / 8 * barBias))
                else if (picture != null) androidx.compose.foundation.Image(androidx.compose.ui.res.painterResource(picture), null, Modifier.size(barIcon * 4 / 3))
            }
        }
        Column(
            Modifier.width(barWidth / 2).fillMaxHeight().clipToBounds().background(SkUi.color(SkRole.CAR_BAR_GROUND)).padding(vertical = SkUi.dp(SkSize.CAR_BAR_PADDING) / 2),
            horizontalAlignment = across,
        ) {
            val clockFamily = SkUi.fontRevision.let { r -> remember(SkUi.font(SkFont.CAR_CLOCK), r) { SkFonts.family(context, SkUi.font(SkFont.CAR_CLOCK)) } }
            Text("12:34", color = SkUi.color(SkRole.CAR_CLOCK), fontFamily = clockFamily, fontSize = (SkUi.size(SkSize.CAR_CLOCK_SIZE) * 0.5f).sp,
                fontWeight = FontWeight(SkUi.size(SkSize.CAR_CLOCK_WEIGHT)), maxLines = 1, softWrap = false, modifier = Modifier.barAt(clockBias))
            // The status under the clock, at the car's sizes halved: battery, weather, network, bell.
            val status = SkUi.dp(SkSize.CAR_BAR_STATUS) / 2
            Spacer(Modifier.height(barGap))
            Row(Modifier.skFitWidth(statusBias, 1.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                // The battery as the car draws it: the number, and the bolt of a charging phone.
                Text("78 %", color = ink, fontFamily = clockFamily, fontSize = (status.value * 0.82f).sp, fontWeight = FontWeight(SkUi.size(SkSize.CAR_CLOCK_WEIGHT)), maxLines = 1, softWrap = false)
                Icon(Icons.Rounded.FlashOn, null, tint = ink, modifier = Modifier.size(status))
            }
            Spacer(Modifier.height(barGap))
            Row(Modifier.skFitWidth(statusBias, 1.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Cloud, null, tint = ink, modifier = Modifier.size(9.dp))
                Text("0°", color = ink, fontFamily = family, fontSize = 7.sp, lineHeight = 9.sp, maxLines = 1)
            }
            Spacer(Modifier.height(barGap))
            Row(Modifier.barAt(statusBias), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Wifi, null, tint = ink, modifier = Modifier.size(status))
                Icon(Icons.Rounded.SignalCellularAlt, null, tint = ink, modifier = Modifier.size(status))
            }
            if (SkUi.barBell) Box(Modifier.barAt(statusBias).size(maxOf(20.dp, status + 6.dp)), contentAlignment = androidx.compose.ui.BiasAlignment(statusBias, 0f)) {
                Icon(Icons.Rounded.Notifications, null, tint = ink, modifier = Modifier.size(status))
            }
            // The apps take what is left: as many as fit whole, in the middle; on the car the rest is reached by scrolling.
            // (Until +011 the last one was drawn cut in half when the microphone button took its room.)
            androidx.compose.ui.layout.Layout(
                content = {
                    button(Icons.Rounded.Map, null, true)
                    button(Icons.Rounded.MusicNote, null, false)
                    button(null, R.drawable.ic_car_phone, false)
                    button(null, R.drawable.ic_car_settings, false)
                },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { measurables, constraints ->
                val gap = barGap.roundToPx()
                val all = measurables.map { it.measure(androidx.compose.ui.unit.Constraints(maxWidth = constraints.maxWidth)) }
                var used = 0
                val shown = all.takeWhile { p -> (used + (if (used > 0) gap else 0) + p.height <= constraints.maxHeight).also { fits -> if (fits) used += (if (used > 0) gap else 0) + p.height } }
                layout(constraints.maxWidth, constraints.maxHeight) {
                    var y = (constraints.maxHeight - used) / 2
                    shown.forEach { p -> p.place(0, y); y += p.height + gap }
                }
            }
            // The app list and the house under it, at the bar's end, as on every screen with an open app.
            Spacer(Modifier.height(barGap))
            button(Icons.Rounded.Apps, null, false)
            Spacer(Modifier.height(barGap))
            button(Icons.Rounded.Home, null, false)
            if (SkUi.micButton) { Spacer(Modifier.height(barGap)); button(Icons.Rounded.Mic, null, false) }
        }
        Box(Modifier.width(1.dp).fillMaxHeight().background(SkUi.color(SkRole.CAR_DIVIDER)))
        Column(Modifier.weight(1f).fillMaxHeight().padding(SkUi.dp(SkSize.CAR_GUTTER) / 2), verticalArrangement = Arrangement.spacedBy(SkUi.dp(SkSize.CAR_GUTTER) / 2)) {
            val shape = RoundedCornerShape(radius)
            // The big card and one side card beside it, at the set width.
            Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(SkUi.dp(SkSize.CAR_GUTTER) / 2)) {
            Column(
                Modifier.weight(100f).fillMaxHeight().clip(shape).background(SkUi.color(SkRole.CAR_CARD_GROUND))
                    .then(if (cardFrame.value > 0f) Modifier.border(cardFrame / 2, SkUi.color(SkRole.CAR_CARD_FRAME), shape) else Modifier).padding(10.dp),
            ) {
                Text(stringResource(R.string.sk_pv_car_title), color = SkUi.color(SkRole.CAR_TEXT), fontFamily = family, fontSize = (15 * scale).sp, fontWeight = weight, maxLines = 1)
                Text(stringResource(R.string.sk_pv_car_note), color = SkUi.color(SkRole.CAR_NOTE), fontFamily = family, fontSize = (11 * scale).sp, maxLines = 1)
                Text(stringResource(R.string.sk_pv_warning), color = SkUi.color(SkRole.CAR_WARNING), fontFamily = family, fontSize = (11 * scale).sp, maxLines = 1)
            }
            Box(
                Modifier.weight(SkUi.size(SkSize.CAR_SIDE_WIDTH).toFloat()).fillMaxHeight().clip(shape).background(SkUi.color(SkRole.CAR_CARD_GROUND))
                    .then(if (cardFrame.value > 0f) Modifier.border(cardFrame / 2, SkUi.color(SkRole.CAR_CARD_FRAME), shape) else Modifier),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.MusicNote, null, tint = SkUi.color(SkRole.CAR_ACCENT), modifier = Modifier.size(18.dp)) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(30.dp).clip(CircleShape).background(SkUi.color(SkRole.CAR_BUTTON_GROUND))
                    .then(if (main.value > 0f) Modifier.border(main / 2, SkUi.color(SkRole.CAR_BUTTON_FRAME), CircleShape) else Modifier), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.DirectionsCar, null, tint = SkUi.color(SkRole.CAR_ACCENT), modifier = Modifier.size(16.dp))
                }
                Box(Modifier.size(30.dp).clip(CircleShape).background(SkUi.color(SkRole.CAR_ACCEPT)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Call, null, tint = SkUi.color(SkRole.CAR_GROUND), modifier = Modifier.size(16.dp))
                }
                Box(Modifier.size(30.dp).clip(CircleShape).background(SkUi.color(SkRole.CAR_DECLINE)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Call, null, tint = SkUi.color(SkRole.CAR_GROUND), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SectionIconsPreview() = PreviewFrame {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            Icons.Rounded.Palette to SkRole.SEC_BASE, Icons.Rounded.ToggleOn to SkRole.SEC_CONTROLS, Icons.Rounded.Language to SkRole.SEC_WORDS,
            Icons.Rounded.DirectionsCar to SkRole.SEC_FRAME, Icons.Rounded.Share to SkRole.SEC_REACH, Icons.Rounded.Build to SkRole.SEC_WARN,
            Icons.Rounded.FlashOn to SkRole.SEC_FLASH,
        ).forEach { (icon, role) -> Icon(icon, stringResource(role.label), tint = SkUi.color(role), modifier = Modifier.size(28.dp)) }
    }
}
