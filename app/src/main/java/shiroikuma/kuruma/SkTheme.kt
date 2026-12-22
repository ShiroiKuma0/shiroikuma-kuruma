package shiroikuma.kuruma

import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.Dp
import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.layout
import kotlin.math.roundToInt
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import net.prototux.aare.R
import net.prototux.aare.ui.theme.CarColors
import net.prototux.aare.ui.theme.CarDimens
import net.prototux.aare.ui.theme.CarShapes
import net.prototux.aare.ui.theme.CarThemeSpec
import net.prototux.aare.ui.theme.CarTypography

// The mixed way, in its Compose form: upstream's screens keep reading MaterialTheme.colorScheme,
// and this file feeds that scheme from the roles. What the fork draws itself reads the roles.

private fun c(role: SkRole) = SkUi.color(role)

/** The phone's colour scheme, every slot from a role. */
private fun phoneScheme(): ColorScheme = darkColorScheme(
    primary = c(SkRole.ACCENT), onPrimary = c(SkRole.GROUND),
    primaryContainer = c(SkRole.SELECTED_GROUND), onPrimaryContainer = c(SkRole.SELECTED_TEXT),
    inversePrimary = c(SkRole.GROUND),
    secondary = c(SkRole.ACCENT), onSecondary = c(SkRole.GROUND),
    secondaryContainer = c(SkRole.SELECTED_GROUND), onSecondaryContainer = c(SkRole.SELECTED_TEXT),
    tertiary = c(SkRole.ACCENT), onTertiary = c(SkRole.GROUND),
    tertiaryContainer = c(SkRole.SELECTED_GROUND), onTertiaryContainer = c(SkRole.SELECTED_TEXT),
    background = c(SkRole.GROUND), onBackground = c(SkRole.TEXT_BODY),
    surface = c(SkRole.GROUND), onSurface = c(SkRole.TEXT_BODY),
    surfaceVariant = c(SkRole.CARD_GROUND), onSurfaceVariant = c(SkRole.TEXT_NOTE),
    surfaceTint = c(SkRole.ACCENT),
    inverseSurface = c(SkRole.ACCENT), inverseOnSurface = c(SkRole.GROUND),
    error = c(SkRole.WARNING), onError = c(SkRole.GROUND),
    errorContainer = c(SkRole.GROUND), onErrorContainer = c(SkRole.WARNING),
    outline = c(SkRole.FIELD_FRAME), outlineVariant = c(SkRole.LIST_DIVIDER),
    scrim = c(SkRole.GROUND),
    surfaceBright = c(SkRole.CARD_GROUND), surfaceDim = c(SkRole.GROUND),
    surfaceContainerLowest = c(SkRole.GROUND), surfaceContainerLow = c(SkRole.CARD_GROUND),
    surfaceContainer = c(SkRole.CARD_GROUND), surfaceContainerHigh = c(SkRole.CARD_GROUND),
    surfaceContainerHighest = c(SkRole.CARD_GROUND),
)

/** The car screen's colour scheme, every slot from a car role. One scheme for day and night. */
private fun carScheme(): ColorScheme = darkColorScheme(
    primary = c(SkRole.CAR_ACCENT), onPrimary = c(SkRole.CAR_GROUND),
    primaryContainer = c(SkRole.CAR_SELECTED_GROUND), onPrimaryContainer = c(SkRole.CAR_ACCENT),
    inversePrimary = c(SkRole.CAR_GROUND),
    secondary = c(SkRole.CAR_ACCENT), onSecondary = c(SkRole.CAR_GROUND),
    secondaryContainer = c(SkRole.CAR_SELECTED_GROUND), onSecondaryContainer = c(SkRole.CAR_TEXT),
    tertiary = c(SkRole.CAR_ACCENT), onTertiary = c(SkRole.CAR_GROUND),
    tertiaryContainer = c(SkRole.CAR_SELECTED_GROUND), onTertiaryContainer = c(SkRole.CAR_TEXT),
    background = c(SkRole.CAR_GROUND), onBackground = c(SkRole.CAR_TEXT),
    surface = c(SkRole.CAR_GROUND), onSurface = c(SkRole.CAR_TEXT),
    surfaceVariant = c(SkRole.CAR_CARD_GROUND), onSurfaceVariant = c(SkRole.CAR_NOTE),
    surfaceTint = c(SkRole.CAR_ACCENT),
    inverseSurface = c(SkRole.CAR_ACCENT), inverseOnSurface = c(SkRole.CAR_GROUND),
    error = c(SkRole.CAR_WARNING), onError = c(SkRole.CAR_GROUND),
    errorContainer = c(SkRole.CAR_GROUND), onErrorContainer = c(SkRole.CAR_WARNING),
    outline = c(SkRole.CAR_CARD_FRAME), outlineVariant = c(SkRole.CAR_DIVIDER),
    scrim = c(SkRole.CAR_GROUND),
    surfaceBright = c(SkRole.CAR_CARD_GROUND), surfaceDim = c(SkRole.CAR_GROUND),
    surfaceContainerLowest = c(SkRole.CAR_GROUND), surfaceContainerLow = c(SkRole.CAR_BAR_GROUND),
    surfaceContainer = c(SkRole.CAR_CARD_GROUND), surfaceContainerHigh = c(SkRole.CAR_BUTTON_GROUND),
    surfaceContainerHighest = c(SkRole.CAR_BUTTON_GROUND),
)

private fun carColors() = CarColors(
    accept = c(SkRole.CAR_ACCEPT),
    decline = c(SkRole.CAR_DECLINE),
    onCall = c(SkRole.CAR_GROUND),
    red = Color(Sk.RED), green = Color(Sk.GREEN), blue = Color(Sk.LIGHT_BLUE), yellow = Color(Sk.YELLOW),
    inkOnLight = Color(Sk.BLACK),
)

private fun TextStyle.sk(family: FontFamily, weight: Int, scale: Float) = copy(
    fontFamily = family, fontWeight = FontWeight(weight.coerceIn(100, 900)),
    fontSize = fontSize * scale, lineHeight = lineHeight * scale,
)

private fun Typography.sk(text: FontFamily, heading: FontFamily, textWeight: Int, headingWeight: Int, scale: Float) = Typography(
    displayLarge = displayLarge.sk(heading, headingWeight, scale), displayMedium = displayMedium.sk(heading, headingWeight, scale),
    displaySmall = displaySmall.sk(heading, headingWeight, scale),
    headlineLarge = headlineLarge.sk(heading, headingWeight, scale), headlineMedium = headlineMedium.sk(heading, headingWeight, scale),
    headlineSmall = headlineSmall.sk(heading, headingWeight, scale),
    titleLarge = titleLarge.sk(heading, headingWeight, scale), titleMedium = titleMedium.sk(heading, headingWeight, scale),
    titleSmall = titleSmall.sk(heading, headingWeight, scale),
    bodyLarge = bodyLarge.sk(text, textWeight, scale), bodyMedium = bodyMedium.sk(text, textWeight, scale),
    bodySmall = bodySmall.sk(text, textWeight, scale),
    labelLarge = labelLarge.sk(text, textWeight, scale), labelMedium = labelMedium.sk(text, textWeight, scale),
    labelSmall = labelSmall.sk(text, textWeight, scale),
)

/** The phone UI in the roles: colours, type and the black-yellow widgets. */
@Composable
fun SkPhoneTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    SkUi.init(context)
    val revision = SkUi.revision
    val scheme = remember(revision) { phoneScheme() }
    val type = remember(revision) {
        Typography().sk(
            SkFonts.family(context, SkUi.font(SkFont.PHONE_TEXT)), SkFonts.family(context, SkUi.font(SkFont.PHONE_HEADING)),
            SkUi.size(SkSize.TEXT_WEIGHT), SkUi.size(SkSize.HEADING_WEIGHT), SkUi.size(SkSize.TEXT_SCALE) / 100f,
        )
    }
    MaterialTheme(colorScheme = scheme, typography = type) {
        CompositionLocalProvider(LocalSkActive provides true, LocalSkCar provides false, content = content)
    }
}

/**
 * The fork's car theme, built from the roles as they are now. [context] finds an imported font;
 * without one (the registry's entry, which only names the theme) the default family stands in.
 */
fun skCarTheme(context: Context? = null): CarThemeSpec {
    val scheme = carScheme()
    val colors = carColors()
    val family = context?.let { SkFonts.family(it, SkUi.font(SkFont.CAR_TEXT)) } ?: FontFamily.Default
    val weight = SkUi.size(SkSize.CAR_TEXT_WEIGHT)
    return CarThemeSpec(
        id = Sk.CAR_THEME_ID,
        name = "",
        nameRes = R.string.sk_car_theme_name,
        day = scheme,
        night = scheme,
        dayColors = colors,
        nightColors = colors,
        typography = CarTypography.sk(family, family, (weight - 100).coerceAtLeast(100), weight, SkUi.size(SkSize.CAR_TEXT_SCALE) / 100f),
        shapes = CarShapes,
        dimens = CarDimens(cardRadius = SkUi.dp(SkSize.CAR_CARD_RADIUS), gutter = SkUi.dp(SkSize.CAR_GUTTER), railWidth = SkUi.dp(SkSize.CAR_BAR_WIDTH)),
        cardBorder = SkUi.dp(SkSize.CAR_CARD_FRAME),
    )
}

/** [theme], or the fork's theme rebuilt from the roles whenever one of them changes. */
@Composable
fun liveCarTheme(theme: CarThemeSpec): CarThemeSpec {
    if (theme.id != Sk.CAR_THEME_ID) return theme
    val context = LocalContext.current
    SkUi.init(context)
    val revision = SkUi.revision
    return remember(revision) { skCarTheme(context) }
}

/** The frame every button of the car screen gets in the fork's theme; nothing in upstream's themes. */
fun Modifier.skCarFrame(shape: Shape, main: Boolean = false): Modifier = composed {
    if (!LocalSkActive.current || !LocalSkCar.current) return@composed this
    val bar = LocalSkBar.current && !main
    val width = SkUi.dp(if (main) SkSize.CAR_MAIN_FRAME else if (bar) SkSize.CAR_BAR_FRAME else SkSize.CAR_BUTTON_FRAME)
    if (width.value <= 0f) this else border(width, SkUi.color(if (bar) SkRole.CAR_BAR_FRAME else SkRole.CAR_BUTTON_FRAME), shape)
}

/**
 * The car screen's bar in the fork's theme: its buttons take the bar's own size, icon size and
 * frame. In one of upstream's themes the bar is left as it is.
 */
@Composable
fun SkBar(horizontal: Boolean = false, onRight: Boolean = false, content: @Composable () -> Unit) {
    if (!LocalSkActive.current) { content(); return }
    val d = net.prototux.aare.ui.theme.LocalCarDimens.current
    val scale = net.prototux.aare.ui.theme.LocalCarControlScale.current
    val place = remember(horizontal, onRight) { SkBarPlace(horizontal, onRight) }
    // A button grows with its icon; the bar keeps its set width and cuts what does not fit.
    val button = maxOf(SkUi.dp(SkSize.CAR_BAR_BUTTON) * scale, d.iconSize * skBarIconScale())
    CompositionLocalProvider(
        LocalSkBar provides true,
        LocalSkBarPlace provides place,
        LocalSkBarAlign provides place.align(SkBarKind.APPS),
        net.prototux.aare.ui.theme.LocalCarDimens provides d.copy(touchTarget = button, iconSize = d.iconSize * skBarIconScale()),
        content = content,
    )
}

private fun SkBarPlace.align(kind: SkBarKind): Alignment = bias(kind).let { if (horizontal) BiasAlignment(0f, it) else BiasAlignment(it, 0f) }

/** Where an item of [kind] stands inside a box of its own, such as the bell in its circle. */
@Composable
fun skBarAlign(kind: SkBarKind): Alignment = LocalSkBarPlace.current?.align(kind) ?: Alignment.Center

/**
 * An item of the fork's bar: it keeps its own size whatever the bar's width, stands across the bar
 * at the position of its [kind], and is cut by the bar where it does not fit. Nothing elsewhere.
 */
fun Modifier.skBarItem(kind: SkBarKind): Modifier = composed {
    val place = LocalSkBarPlace.current ?: return@composed this
    val bias = place.bias(kind)
    if (place.horizontal) fillMaxHeight().wrapContentHeight(BiasAlignment.Vertical(bias), unbounded = true)
    else fillMaxWidth().wrapContentWidth(BiasAlignment.Horizontal(bias), unbounded = true)
}

/** How much an item [content] wide is shrunk to fit [available]: 1 when it fits, never enlarged. Pure. */
fun skBarFitScale(content: Int, available: Int): Float = if (content <= 0 || available <= 0 || content <= available) 1f else available.toFloat() / content

/**
 * [skBarItem] for a line that must be read whole — the outside temperature, the weather, the
 * battery (白い熊, 2026-12-22: “18°” lost its “°” at the edge of a narrow bar, “58 %” its first
 * digit). In the upright bar an item wider than the bar, less 2 dp at each side, is drawn smaller,
 * as a whole, until it fits; one that fits stands as with [skBarItem]. In the bar along the top
 * or bottom the width is not the limit, and it is [skBarItem].
 */
fun Modifier.skBarItemFit(kind: SkBarKind): Modifier = composed {
    val place = LocalSkBarPlace.current ?: return@composed this
    if (place.horizontal) skBarItem(kind) else skFitWidth(place.bias(kind), 2.dp)
}

/**
 * The item at its own size at [bias] across the width it is given (-1 the left edge, 0 the
 * middle, 1 the right), and shrunk as a whole when it is wider than that width less [margin] at
 * each side. Also used by the bar's picture on the UI page.
 */
fun Modifier.skFitWidth(bias: Float, margin: Dp): Modifier = layout { measurable, constraints ->
    val item = measurable.measure(androidx.compose.ui.unit.Constraints())
    if (!constraints.hasBoundedWidth) return@layout layout(item.width, item.height) { item.place(0, 0) }
    val bar = constraints.maxWidth
    val scale = skBarFitScale(item.width, bar - 2 * margin.roundToPx())
    val width = item.width * scale
    layout(bar, (item.height * scale).roundToInt()) {
        val x = ((bar - width) / 2f * (1f + bias)).roundToInt()
        item.placeWithLayer(x, 0) { scaleX = scale; scaleY = scale; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0f) }
    }
}

/**
 * A symbol of the bar carries an empty rim inside its own square, about one eighth of its size.
 * With the items at an edge, the symbol is moved outward by that rim, so that its drawing reaches
 * the edge too; in between, by the matching part of it.
 */
fun Modifier.skBarSymbol(size: Dp): Modifier = composed {
    val bias = LocalSkBarAlign.current as? BiasAlignment ?: return@composed this
    offset(x = size / 8 * bias.horizontalBias, y = size / 8 * bias.verticalBias)
}

/** The bar's items across a side bar. */
@Composable
fun skBarAcross(): Alignment.Horizontal = (LocalSkBarAlign.current as? BiasAlignment)?.let { BiasAlignment.Horizontal(it.horizontalBias) } ?: Alignment.CenterHorizontally

/** The bar's items across a bottom bar. */
@Composable
fun skBarUpright(): Alignment.Vertical = (LocalSkBarAlign.current as? BiasAlignment)?.let { BiasAlignment.Vertical(it.verticalBias) } ?: Alignment.CenterVertically

/** How much the bar's icons are scaled in the fork's theme; 1 in upstream's. */
@Composable
fun skBarIconScale(): Float = if (LocalSkActive.current) SkUi.size(SkSize.CAR_BAR_ICON) / 100f else 1f

/** The padding at the bar's two ends in the fork's theme; [upstream]'s own otherwise. */
@Composable
fun skBarPadding(upstream: Dp): Dp = if (LocalSkActive.current) SkUi.dp(SkSize.CAR_BAR_PADDING) else upstream

/**
 * The width of a side card of the home screen's automatic layout as a share of the big card's: in
 * the fork's theme `CAR_SIDE_WIDTH` per cent (a third card keeps upstream's proportion to the
 * second); null, upstream's own weights, otherwise. A saved layout has its own sizes.
 */
@Composable
fun skSideScale(): Float? = if (LocalSkActive.current) SkUi.size(SkSize.CAR_SIDE_WIDTH) / 100f else null

/** The gap between the bar's items in the fork's theme, one measure for all of them; [upstream]'s own otherwise. */
@Composable
fun skBarGap(upstream: Dp): Dp = if (LocalSkActive.current) SkUi.dp(SkSize.CAR_BAR_GAP) else upstream

/**
 * In the fork's theme the bar keeps every item whatever the screen's size: it has its own measures
 * and cuts what does not fit, so upstream's dropping of items on a low or narrow screen is not used.
 */
@Composable
fun skBarKeepsAll(): Boolean = LocalSkActive.current

/**
 * The ground of a button upstream fills with the accent. In the fork's theme nothing is filled:
 * the button keeps its ground and [skOnAccent] draws its content in the accent.
 */
@Composable
fun skAccentFill(): Color =
    if (!LocalSkActive.current) MaterialTheme.colorScheme.primary
    else SkUi.color(if (LocalSkCar.current) SkRole.CAR_BUTTON_GROUND else SkRole.PILL_GROUND)

/** The content colour that goes with [skAccentFill]. */
@Composable
fun skOnAccent(): Color =
    if (!LocalSkActive.current) MaterialTheme.colorScheme.onPrimary
    else SkUi.color(if (LocalSkCar.current) SkRole.CAR_ACCENT else SkRole.PILL_TEXT)
