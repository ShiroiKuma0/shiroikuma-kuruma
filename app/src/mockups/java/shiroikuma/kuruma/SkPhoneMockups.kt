package shiroikuma.kuruma

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.app.ActivityOptionsCompat
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** 白い熊: the layouts and the key test on the phone. */
class SkPhoneMockups {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5, theme = "android:Theme.Material.NoActionBar")

    @Before fun layouts() = SkCarMockups().layouts()

    private fun shot(content: @androidx.compose.runtime.Composable () -> Unit) = paparazzi.snapshot {
        val owner = object : ActivityResultRegistryOwner {
            override val activityResultRegistry = object : ActivityResultRegistry() {
                override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) = Unit
            }
        }
        CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) { Column(Modifier.fillMaxSize().background(Color.Black)) { content() } }
    }

    /** The whole UI page as it opens the section “Dashboard” by its chip, on the unfolded phone; the layouts' list has to stand under the preview. */
    private fun page(vararg before: String) {
        paparazzi.unsafeUpdateConfig(deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidth = 2048, screenHeight = 2232, softButtons = false))
        SkUi.init(paparazzi.context); SkCarMockups().layouts()
        SkUi.openSections.toList().forEach { SkUi.setSectionOpen(it, false) }
        SkUi.storeSectionOrder(listOf("car", "dashboard", "text"))
        before.forEach { SkUi.setSectionOpen(it, true) }
        var view: android.view.View? = null
        view = androidx.compose.ui.platform.ComposeView(paparazzi.context).apply {
            setContent {
                androidx.compose.runtime.LaunchedEffect(Unit) { 
                    // Nothing else carries a change made outside a composition to it here.
                    var frame = 0
                    while (true) { androidx.compose.runtime.withFrameNanos {}; frame++
                        fun touch(action: Int) = view!!.dispatchTouchEvent(android.view.MotionEvent.obtain(0, if (action == 0) 0 else 40, action, 930f, if (before.isEmpty()) 330f else 1310f, 0))
                        if (frame == 4) touch(android.view.MotionEvent.ACTION_DOWN)
                        if (frame == 5) { touch(android.view.MotionEvent.ACTION_UP); check("dashboard" in SkUi.openSections) }; androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications() }
                }
                val owner = object : ActivityResultRegistryOwner {
                    override val activityResultRegistry = object : ActivityResultRegistry() {
                        override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) = Unit
                    }
                }
                CompositionLocalProvider(LocalActivityResultRegistryOwner provides owner) { SkUiScreen({}, {}) }
            }
        }
        paparazzi.gif(view, end = 2500, fps = 20)
    }

    @Test fun pageAlone() = page()
    @Test fun pageOpen() = page("dashboard")
    @Test fun pageAfterCar() = page("car")

    @Test fun list() = shot { SkLayoutList() }
    @Test fun main() = shot { SkMainLayouts(true) }
    @Test fun tiles() = shot { SkKanjiClockTiles {} }
    @Test fun keys() = shot { SkKeyTestRows() }
    /** The section “Car keys” with a task on each of [codes]: the keys a phone has seen are not there in this test. */
    private fun carKeys(vararg codes: Int) {
        paparazzi.unsafeUpdateConfig(deviceConfig = DeviceConfig.PIXEL_5.copy(screenWidth = 1848, screenHeight = 3400, softButtons = false))
        SkUi.init(paparazzi.context)
        SkUi.storeCarKeyTasks(SkCarKeys.encode(codes.associateWith { SkKeySlots(double = SkKeyTask("音声覚書 切替", "音声覚書")) }))
        shot { SkCarKeysSection() }
    }
    @Test fun carKeysPlaybackVoice() = carKeys(84, 87, 88, 126, 131)
    @Test fun carKeysKnobScreens() = carKeys(4, 19, 23, 65537, 65538)
}
