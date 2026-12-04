package shiroikuma.kuruma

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
fun skCarTheme(context: Context? = null, barWidth: Dp = skBarWidth()): CarThemeSpec {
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
        dimens = CarDimens(cardRadius = SkUi.dp(SkSize.CAR_CARD_RADIUS), railWidth = barWidth),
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
    // The bar is divided by the control scale here, because the theme's measures are multiplied by it.
    val bar = skBarWidthLive() / net.prototux.aare.ui.theme.LocalCarControlScale.current.coerceAtLeast(0.1f)
    return remember(revision, bar) { skCarTheme(context, bar) }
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
    // A button grows with its icon: the icon's size is never held back by the button's.
    val button = minOf(maxOf(SkUi.dp(SkSize.CAR_BAR_BUTTON) * scale, d.iconSize * skBarIconScale()), d.railWidth)
    CompositionLocalProvider(
        LocalSkBar provides true,
        // 0 % stands at the screen's edge, 100 % at the edge towards the content.
        LocalSkBarAlign provides ((SkUi.size(SkSize.CAR_BAR_ALIGN) - 50) / 50f).let { b ->
            if (horizontal) BiasAlignment(0f, -b) else BiasAlignment(if (onRight) -b else b, 0f)
        },
        net.prototux.aare.ui.theme.LocalCarDimens provides d.copy(touchTarget = button, iconSize = d.iconSize * skBarIconScale()),
        content = content,
    )
}

/** The bar's width: the set one, or the icon's size where that is larger. */
fun skBarWidth(): Dp = maxOf(SkUi.dp(SkSize.CAR_BAR_WIDTH), CarDimens().iconSize * (SkUi.size(SkSize.CAR_BAR_ICON) / 100f))

/**
 * The bar's width as it is drawn: [skBarWidth], or the clock's where the clock is wider, so that
 * the clock is never cut. The widest digit stands in for every digit of the time.
 */
@Composable
fun skBarWidthLive(): Dp {
    val context = LocalContext.current
    val measurer = androidx.compose.ui.text.rememberTextMeasurer()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val revision = SkUi.revision
    val fonts = SkUi.fontRevision
    val clock = remember(revision, fonts, density) {
        val style = TextStyle(
            fontFamily = SkFonts.family(context, SkUi.font(SkFont.CAR_CLOCK)),
            fontSize = androidx.compose.ui.unit.TextUnit(SkUi.size(SkSize.CAR_CLOCK_SIZE).toFloat(), androidx.compose.ui.unit.TextUnitType.Sp),
            fontWeight = FontWeight(SkUi.size(SkSize.CAR_CLOCK_WEIGHT)),
        )
        val px = (0..9).maxOf { d -> measurer.measure("$d$d:$d$d", style, maxLines = 1, softWrap = false).size.width }
        with(density) { px.toDp() } + 2.dp
    }
    return maxOf(skBarWidth(), clock)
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
