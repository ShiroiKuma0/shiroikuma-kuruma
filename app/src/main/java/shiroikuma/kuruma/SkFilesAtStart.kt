package shiroikuma.kuruma

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.view.Display
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import kotlinx.coroutines.delay
import net.prototux.aare.R

/**
 * The access to all files is asked for at every start by hand, as long as it is not given (白い熊, 2026-12-31, for all apps).
 * On the phone's screen only: [MainActivity][net.prototux.aare.ui.MainActivity] tells of its starts, and nothing else does —
 * no service, not the car's screen, not the automation.
 */
object SkFilesAtStart {
    /** A start whose question has not been put yet. */
    var due by mutableStateOf(false)
        private set
    private var begun = false
    private var others by mutableIntStateOf(0)

    /** Whether another question of the start stands on the screen: this one comes after it. */
    val waits: Boolean get() = others > 0

    /** The screen is made: [fresh] where it does not come back from a saved state, as it does after a turn of the phone. */
    fun created(fresh: Boolean) {
        if (fresh || !begun) due = true
        begun = true
    }

    /** The screen was there already and is opened again: a start when it comes from the launcher, not from the notification. */
    fun opened(intent: Intent) {
        if (intent.hasCategory(Intent.CATEGORY_LAUNCHER)) due = true
    }

    /** The question was put, or this start is not one for it. */
    fun done() { due = false }

    /** Stands in another question of the start, for as long as that one shows. */
    @Composable
    fun After() = DisposableEffect(Unit) { others++; onDispose { others-- } }
}

/** The question itself, over the first screen. Refused, Android's picker serves until the next start. */
@Composable
fun SkFilesQuestion() {
    if (!SkFiles.askable) return
    val context = LocalContext.current
    val view = LocalView.current
    var asking by rememberSaveable { mutableStateOf(false) }
    fun answer(given: Boolean) { asking = false; SkUi.storeFilesRefused(!given) }
    val page = rememberAccessPage(::answer)
    // The focus is elsewhere while any dialog, a system's question or the lock screen is over the app: then it waits.
    val free = LocalWindowInfo.current.isWindowFocused && !SkFilesAtStart.waits
    LaunchedEffect(SkFilesAtStart.due, free) {
        if (!SkFilesAtStart.due || !free) return@LaunchedEffect
        delay(300)
        SkFilesAtStart.done()
        val phone = view.display?.displayId == Display.DEFAULT_DISPLAY
        val calling = (context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.mode != AudioManager.MODE_NORMAL
        if (!SkFiles.allowed && phone && !calling) asking = true
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { if (asking && SkFiles.allowed) answer(true) }
    if (asking) SkDialog(
        onDismiss = { answer(false) }, wide = true,
        title = stringResource(R.string.sk_files_access), icon = Icons.Rounded.Folder, iconTint = SkUi.color(SkRole.FILE_DIRECTORY),
        buttons = {
            SkPill(stringResource(R.string.sk_files_access_later)) { answer(false) }
            SkPill(stringResource(R.string.sk_files_access_yes), main = true, opens = true) { asking = false; if (!page(context)) answer(false) }
        },
    ) { Text(stringResource(R.string.sk_files_access_start)) }
}
