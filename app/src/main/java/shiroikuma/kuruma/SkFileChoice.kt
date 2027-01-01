package shiroikuma.kuruma

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import net.prototux.aare.R
import java.io.File

// The three ways the app asks for a place on the disk: a file to save, a file to open, a directory. Each shows the app's own
// dialog ([SkFileDialog]) where the app may see all files, and Android's picker where that is refused. What is handed over is
// an address in the one or the other form ([SkFiles]); the content resolver reads and writes both. Nothing else in the app may
// open a picker.

/** The kinds of file the app opens; without [endings] every file can be taken. */
enum class SkFileKind(@StringRes val label: Int, private val endings: Set<String>, val mimes: Array<String>) {
    PICTURE(R.string.sk_files_kind_picture, SkFoundKind.PICTURES.endings - setOf("svg", "tif", "tiff"), arrayOf("image/*")),
    BACKUP(R.string.sk_files_kind_backup, setOf("zip"), arrayOf("application/zip", "application/octet-stream")),
    FONT(R.string.sk_files_kind_font, setOf("ttf", "otf", "ttc"), arrayOf("font/*", "application/x-font-ttf", "application/x-font-otf", "application/vnd.ms-opentype", "application/octet-stream", "*/*")),
    CERTIFICATE(R.string.sk_files_kind_certificate, emptySet(), arrayOf("*/*")),
    KEY(R.string.sk_files_kind_key, emptySet(), arrayOf("*/*")),
    RULES(R.string.sk_files_kind_rules, setOf("json", "txt"), arrayOf("application/json", "text/plain", "*/*")),
    SETTINGS(R.string.sk_files_kind_settings, setOf("json", "txt"), arrayOf("application/json", "text/plain", "*/*")),
    ORG(R.string.sk_files_kind_org, setOf("org"), arrayOf("*/*"));

    /** Whether only pictures are asked for: then the list begins with tiles. */
    val pictures: Boolean get() = this == PICTURE

    fun takes(name: String): Boolean = endings.isEmpty() || SkFiles.ending(name) in endings
}

/** Asks for a directory, from [start] on, else from where the dialog was used last; [what] says what it is for. */
@Composable
fun rememberDirectoryChoice(what: String, start: () -> Uri?, onPicked: (Uri) -> Unit): () -> Unit {
    var open by rememberSaveable { mutableStateOf(false) }
    val system = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { if (it != null) onPicked(it) }
    val ask = rememberAccess(own = { open = true }, system = { runCatching { system.launch(SkFiles.begin(start())) } })
    if (open) SkFileDialog(SkFileMode.DIRECTORY, SkFiles.directory(start()), what = what, onDismiss = { open = false }) { dir, _, _ -> open = false; onPicked(Uri.fromFile(dir)) }
    return ask
}

/**
 * Asks where a file is saved, from the name on that the launcher is called with; [what] says what it is. Handed over is the
 * address to write to. A file that is to be replaced, which was asked and agreed to, is emptied first: the content resolver
 * writes over the beginning of a file and leaves the rest of a longer one.
 */
@Composable
fun rememberSaveChoice(what: String, mime: String, onPicked: (Uri) -> Unit): (String) -> Unit {
    var open by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("") }
    val system = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mime)) { if (it != null) onPicked(it) }
    val ask = rememberAccess(own = { open = true }, system = { runCatching { system.launch(name) } })
    if (open) SkFileDialog(SkFileMode.SAVE, null, what = what, name = name, onDismiss = { open = false }) { dir, n, replace ->
        open = false
        val file = File(dir, n.first())
        if (replace) runCatching { file.outputStream().close() }
        onPicked(Uri.fromFile(file))
    }
    return { name = it; ask() }
}

/** Asks for one file of the [kind], from [start] on, else from where the dialog was used last; [what] says what it is for, where the kind does not. */
@Composable
fun rememberFileChoice(kind: SkFileKind, what: String = "", start: () -> Uri? = { null }, onPicked: (Uri) -> Unit): () -> Unit {
    var open by rememberSaveable { mutableStateOf(false) }
    val system = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { if (it != null) onPicked(it) }
    val ask = rememberAccess(own = { open = true }, system = { runCatching { system.launch(kind.mimes) } })
    if (open) SkFileDialog(SkFileMode.OPEN, SkFiles.directory(start()), what = what, kind = kind, onDismiss = { open = false }) { dir, n, _ -> open = false; onPicked(Uri.fromFile(File(dir, n.first()))) }
    return ask
}

/**
 * The way to the app's own dialog ([own]). Without the access to all files it is asked for, with a word why; where it is
 * refused — here, at the start ([SkFilesQuestion]), or on the system's page — Android's picker comes instead ([system]), now
 * and from then on, until the access is given at a later start or on the UI page.
 */
@Composable
private fun rememberAccess(own: () -> Unit, system: () -> Unit): () -> Unit {
    val context = LocalContext.current
    var asking by remember { mutableStateOf(false) }
    val toOwn by rememberUpdatedState(own); val toSystem by rememberUpdatedState(system)
    val back = rememberAccessPage { if (it) toOwn() else { SkUi.storeFilesRefused(true); toSystem() } }
    fun refuse() { asking = false; SkUi.storeFilesRefused(true); toSystem() }
    if (asking) SkDialog(
        onDismiss = { asking = false }, wide = true,
        title = stringResource(R.string.sk_files_access), icon = Icons.Rounded.Folder, iconTint = SkUi.color(SkRole.FILE_DIRECTORY),
        buttons = {
            SkPill(stringResource(R.string.sk_files_access_no)) { refuse() }
            SkPill(stringResource(R.string.sk_files_access_yes), main = true, opens = true) { asking = false; if (!back(context)) refuse() }
        },
    ) { Text(stringResource(R.string.sk_files_access_why)) }
    return {
        when {
            SkFiles.allowed -> toOwn()
            !SkFiles.askable || SkUi.filesRefused -> toSystem()
            else -> asking = true
        }
    }
}

/**
 * Opens the system's page of the access and tells, once the app is in front again, whether it was given. The page's own
 * answer is not waited for: it says nothing, and may come before the page is even seen.
 */
@Composable
internal fun rememberAccessPage(onBack: (Boolean) -> Unit): (Context) -> Boolean {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val tell by rememberUpdatedState(onBack)
    val away = remember { booleanArrayOf(false, false) } // the page was asked for; the app has left the front since
    DisposableEffect(lifecycle) {
        val watch = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE && away[0]) away[1] = true
            if (event == Lifecycle.Event.ON_RESUME && away[0] && away[1]) { away.fill(false); tell(SkFiles.allowed) }
        }
        lifecycle.addObserver(watch)
        onDispose { lifecycle.removeObserver(watch) }
    }
    return { context -> away[0] = true; away[1] = false; SkFiles.openSettings(context).also { if (!it) away.fill(false) } }
}
