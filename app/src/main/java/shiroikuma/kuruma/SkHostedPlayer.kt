/*
 * 白い熊 車 (shiroikuma-kuruma): the player page of a hosted app (白い熊, 2026-12-23). An app with a
 * MediaPlaybackTemplate (音楽乙) sends the page's header alone and hands its media session to the host,
 * which draws the player from it; upstream drew the app's icon and "Playing from …" there.
 */

package shiroikuma.kuruma

import android.media.session.MediaSession
import androidx.car.app.media.IMediaPlaybackHost
import androidx.car.app.serialization.Bundleable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import net.prototux.aare.DiagLog
import net.prototux.aare.media.DefaultMediaHub
import net.prototux.aare.media.MediaHub
import net.prototux.aare.media.MediaView
import net.prototux.aare.media.NowPlayingView
import net.prototux.aare.media.QueueView

/** The host service "media_playback" of one hosted app: keeps the session the app registers. Called on binder threads. */
class SkMediaPlayback(private val app: String) : IMediaPlaybackHost.Stub() {
    var token by mutableStateOf<MediaSession.Token?>(null)
        private set

    override fun getInterfaceVersion(): Int = IMediaPlaybackHost.VERSION

    override fun registerMediaSessionToken(token: Bundleable) {
        // The app's data: an unreadable one leaves the player to the app's session on the phone.
        val read = runCatching { (token.get() as android.support.v4.media.session.MediaSessionCompat.Token).token as MediaSession.Token }
        read.onSuccess { this.token = it }.onFailure { DiagLog.add("$app: its media session could not be read: $it") }
    }
}

/** The full player over the session of [app]; [back] leaves the page, to the app's library. */
@Composable
internal fun SkHostedPlayer(hub: MediaHub, app: String, token: MediaSession.Token?, driving: Boolean, modifier: Modifier, back: () -> Unit) {
    val media = hub as? DefaultMediaHub ?: return
    val source = media.skSource(app, token) ?: return
    val state by source.state.collectAsState()
    var queue by remember(source) { mutableStateOf(false) }
    androidx.activity.compose.BackHandler(enabled = queue) { queue = false }
    Box(modifier) {
        if (queue) QueueView(source, state) { queue = false }
        else NowPlayingView(media, source, state, driving) { view ->
            when (view) {
                MediaView.QUEUE -> queue = true
                MediaView.BROWSE -> back()
                else -> Unit
            }
        }
    }
}
