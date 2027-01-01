package shiroikuma.kuruma

import android.content.Context
import android.content.ContextWrapper
import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import net.prototux.aare.R
import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import java.io.File
import java.nio.file.Files
import org.junit.Rule
import org.junit.Test

/** 白い熊: the file dialog, folded and unfolded, over a directory made for the picture. */
class SkFileMockups {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_5, theme = "android:Theme.Material.NoActionBar")

    private val root = Files.createTempDirectory("kuruma").toFile()

    private fun shot(wide: Boolean, look: String? = null, locale: String? = null, content: @Composable (File) -> Unit) {
        val size = if (wide) DeviceConfig.PIXEL_5.copy(screenWidth = 2048, screenHeight = 2232, softButtons = false) else DeviceConfig.PIXEL_5.copy(screenWidth = 1008, screenHeight = 2232, softButtons = false)
        paparazzi.unsafeUpdateConfig(deviceConfig = size.copy(locale = locale))
        SkUi.init(paparazzi.context)
        listOf("tmp", "Backups", "DCIM", "Documents", "Music").forEach { File(root, it).mkdirs() }
        listOf("Basho (Smith) -- [227] (2018~2020) 相撲 歴史.epub", "notes.txt", "aare-log.txt", "car.jpg", "home screen.png", "drive.mp4", "client.p12", "shiroikuma-kuruma_2026-12-31_20-00-00.zip", "rules.json", "kanteiryu.ttf", "song.flac")
            .forEachIndexed { i, n -> File(root, n).writeText("x".repeat(3000 * (i + 1))) }
        repeat(120) { File(root, "dir%03d".format(it)).mkdirs() }
        paparazzi.snapshot { Box(Modifier.fillMaxSize().background(Color.Black)) { CompositionLocalProvider(LocalContext provides Remembering(LocalContext.current, look)) { content(root) } } }
        root.deleteRecursively()
    }

    @Composable private fun save(at: File) = SkFileDialog(SkFileMode.SAVE, at, what = "The connection log", name = "aare-log.txt", mockup = listOf(SkFiles.Volume(root, "Internal storage")), onDismiss = {}) { _, _, _ -> }
    @Composable private fun directory(at: File) = SkFileDialog(SkFileMode.DIRECTORY, at, what = "このアプリの保存ファイルを置く場所", mockup = listOf(SkFiles.Volume(root, "Internal storage")), onDismiss = {}) { _, _, _ -> }
    @Composable private fun picture(at: File) = SkFileDialog(SkFileMode.OPEN, at, what = "Wallpaper of the car’s home screen", kind = SkFileKind.PICTURE, mockup = listOf(SkFiles.Volume(root, "Internal storage")), onDismiss = {}) { _, _, _ -> }

    @Test fun saveFolded() = shot(false) { save(it) }
    @Test fun saveUnfolded() = shot(true) { save(it) }
    @Test fun directoryFoldedJapanese() = shot(false, locale = "ja") { directory(it) }
    @Test fun picturesUnfolded() = shot(true) { picture(it) }
    /** The question at the start, as [SkFilesQuestion] puts it. */
    @Composable private fun access() = Box(Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
        SkDialogPanel(
            Modifier.padding(horizontal = androidx.compose.ui.unit.Dp(16f)).widthIn(max = androidx.compose.ui.unit.Dp(560f)),
            stringResource(R.string.sk_files_access), Icons.Rounded.Folder, SkUi.color(SkRole.FILE_DIRECTORY),
            buttons = { SkPill(stringResource(R.string.sk_files_access_later)) {}; SkPill(stringResource(R.string.sk_files_access_yes), main = true, opens = true) {} },
        ) { androidx.compose.material3.Text(stringResource(R.string.sk_files_access_start)) }
    }
    @Test fun accessFolded() = shot(false) { access() }
    @Test fun accessFoldedJapanese() = shot(false, locale = "ja") { access() }

    /** The search as it stands over the list, with its filters unfolded. */
    @Composable private fun search(at: File) {
        val s = androidx.compose.runtime.remember { SkSearchState().apply { go(SkSearchWay.TAGS); write("-- 相撲"); tags = setOf("歴史") } }
        val found = androidx.compose.runtime.remember { SkFileTree(at, false).apply { walk { true } }.Finder(SkSearchSpec("", false), emptyList(), SkFiles.Order.NAME).more { true }!! }
        val head = rememberSkFilterHead("files").apply { if (!open) toggle() }
        androidx.compose.foundation.layout.Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(androidx.compose.ui.unit.Dp(8f))) {
            SearchField(s, SkUi.color(SkRole.PILL_FRAME)) {}
            SearchPills(s)
            TagOffers(s, found.all, emptyList())
            SearchFilters(s, found, head, little = false, most = androidx.compose.ui.unit.Dp(400f))
        }
    }
    @Test fun searchFolded() = shot(false) { search(it) }
    @Test fun searchUnfolded() = shot(true) { search(it) }

    @Test fun compactFolded() = shot(false, "COMPACT") { save(it) }
}

/** The layout library keeps no preferences: these remember one [look] for every use, and else answer with the defaults. */
private class Remembering(base: Context, private val look: String?) : ContextWrapper(base) {
    override fun getSharedPreferences(name: String, mode: Int): SharedPreferences =
        java.lang.reflect.Proxy.newProxyInstance(javaClass.classLoader, arrayOf(SharedPreferences::class.java)) { _, _, args -> if ((args[0] as String).startsWith("files_look_")) look ?: args[1] else args[1] } as SharedPreferences
}
