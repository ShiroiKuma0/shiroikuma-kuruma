package shiroikuma.kuruma

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.android.resources.Density
import com.android.resources.ScreenOrientation
import net.prototux.aare.ui.car.CarActions
import net.prototux.aare.ui.car.CarAppEntry
import net.prototux.aare.ui.car.CarAppKind
import net.prototux.aare.ui.car.CarScreen
import net.prototux.aare.ui.car.CarShell
import net.prototux.aare.ui.car.CarUiState
import net.prototux.aare.ui.car.NowPlaying
import net.prototux.aare.ui.theme.CarTheme
import net.prototux.aare.ui.theme.CarThemes
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** 白い熊: the fork's car screens at the Cadillac's proportions, to look at before a build: `-Pmockups :app:recordPaparazziDebug --tests '*SkCarMockups*'`. */
class SkCarMockups {
    @get:Rule
    val paparazzi = Paparazzi(
        deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidth = 1536, screenHeight = 512, xdpi = 160, ydpi = 160, density = Density.MEDIUM,
            orientation = ScreenOrientation.LANDSCAPE, softButtons = false),
        theme = "android:Theme.Material.NoActionBar",
    )

    private fun column(width: Int, vararg cards: String) = SkDashColumn(width, cards.map { SkDashCard(it, 0) })

    @Before fun layouts() {
        val one = SkDashboard(columns = listOf(column(0, "map"), column(11, "clock"), column(13, "media")), clock = false)
        SkDash.load(null, SkDash.encode(one), SkLayout("first", SK_FIRST_LAYOUT, kanjiForm = SK_KANJI_THIN_A), null, null)
        fun add(name: String, dash: SkDashboard, form: Int) { SkDash.copyOf(SkDash.active, name); SkDash.store(dash); SkDash.clockForm(SkDash.edited.id, form); Thread.sleep(3) }
        add("夜", SkDashboard(columns = listOf(column(0, "map"), column(26, "media")), clock = true), SK_KANJI_LOW)
        add("Clock left", SkDashboard(columns = listOf(column(12, "clock"), column(0, "map"))), SK_KANJI_THIN_DATE_B)
        add("Weather", SkDashboard(columns = listOf(column(0, "map"), SkDashColumn(30, listOf(SkDashCard("weather", 0), SkDashCard("media", 0))))), SK_KANJI_LOW)
        SkDash.noteScreen(1516f, 492f)
    }

    /** There is no app context here for upstream's clock setting. */
    private fun show(id: String) { runCatching { SkDash.use(id) } }

    private fun state(screen: CarScreen) = CarUiState().apply {
        night = true
        this.screen = screen
        theme = CarThemes.byId("shiroikuma")
        fun app(id: String, label: String, kind: CarAppKind) = CarAppEntry(id, "mock.$id", label, Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888).apply { eraseColor(id.hashCode() or 0xFF000000.toInt()) }, kind)
        apps += listOf(app("maps", "Maps", CarAppKind.NAVIGATION), app("music", "Music", CarAppKind.MEDIA), app("messages", "Messages", CarAppKind.MESSAGING), app(SK_LAYOUTS_APP, "白い熊 車", CarAppKind.LAYOUTS))
        activeNavAppId = "maps"; activeMediaAppId = "music"; recentAppIds += listOf("messages")
        nowPlaying = NowPlaying("music", "Night Drive", "The Synthwaves", Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888).apply { eraseColor(0xFF6A3093.toInt()) }, playing = true, positionMs = 95_000, durationMs = 240_000, updatedAtMs = 0)
        like = SkLike(true) {}
    }

    private fun shot(s: CarUiState) = paparazzi.snapshot {
        CarTheme(night = true, theme = s.theme) {
            CarShell(s, No, appContent = { a, m -> if (a.kind == CarAppKind.LAYOUTS) SkCarLayouts(m) {} else Map(m) }, navMap = { _, m -> Map(m) })
        }
    }

    @Test fun home() { SkCarMark.recording = true; try { shot(state(CarScreen.Dashboard)) } finally { SkCarMark.recording = false } }
    @Test fun homeSecond() { show(SkDash.layouts.first { it.name == "夜" }.id); shot(state(CarScreen.Dashboard).apply { like = SkLike(false) {} }) }
    @Test fun homeWithBar() { SkUi.storeBarOnHome(true); try { shot(state(CarScreen.Dashboard)) } finally { SkUi.storeBarOnHome(false) } }
    @Test fun homeWeather() { show(SkDash.layouts.first { it.name == "Weather" }.id); shot(state(CarScreen.Dashboard)) }
    @Test fun view() = shot(state(CarScreen.App(SK_LAYOUTS_APP)))
    @Test fun launcher() = shot(state(CarScreen.Launcher))
    @Test fun thin() = paparazzi.snapshot {
        Row(Modifier.fillMaxSize().background(Color.DarkGray).padding(6.dp)) {
            SK_KANJI_THIN.forEach { SkKanjiClock(Modifier.padding(6.dp).size((480 * skKanjiAspect(it)).dp, 480.dp).background(Color.Black), it, pad = 4.dp) }
        }
    }

    @androidx.compose.runtime.Composable
    private fun Map(m: Modifier) = Canvas(m.background(Color(0xFF1D2B33))) { drawCircle(Color(0xFF3FA9F5), 40f) }

    private object No : CarActions {
        override fun openApp(app: CarAppEntry) = Unit
        override fun goHome() = Unit
        override fun openLauncher() = Unit
        override fun assistant() = Unit
        override fun mediaPlayPause() = Unit
        override fun mediaNext() = Unit
        override fun mediaPrevious() = Unit
        override fun dismissNotice(notice: net.prototux.aare.ui.car.CarNotice) = Unit
        override fun answerCall() = Unit
        override fun endCall() = Unit
        override fun navigateTo(place: String) = Unit
        override fun openBeside(app: CarAppEntry) = Unit
        override fun closeSplit() = Unit
        override fun commitSplitRatio(raw: Float) = Unit
        override fun focusPane(pane: net.prototux.aare.ui.car.CarPane) = Unit
        override fun runHomeAction(id: String) = Unit
    }
}
