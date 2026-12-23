package shiroikuma.kuruma

import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.telephony.TelephonyManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import net.prototux.aare.R

// The status of the car's bar in the fork's theme (白い熊, 2026-12-21): the battery as a number,
// the network as what it really is, and one measure for the size of all of it.

/**
 * How the phone reaches the internet. A VPN is looked through: it always counts as working, and
 * the car's own Wi-Fi has no internet, so only a checked network below the VPN says "online".
 */
data class SkNet(
    /** A network with working internet is there. */
    val online: Boolean,
    /** That network is the mobile one (no Wi-Fi or cable with internet beside it). */
    val cellular: Boolean,
    /**
     * The mobile network is off: airplane mode, or no SIM that is ready. In airplane mode Android
     * still calls the SIM ready, with a signal of no bars, so the mode is asked by itself.
     */
    val mobileOff: Boolean,
) {
    companion object {
        @Suppress("DEPRECATION") // allNetworks: the active network alone is the VPN
        fun read(context: Context, cm: ConnectivityManager, tm: TelephonyManager): SkNet {
            val working = runCatching { cm.allNetworks.mapNotNull(cm::getNetworkCapabilities) }.getOrDefault(emptyList()).filter {
                !it.hasTransport(NetworkCapabilities.TRANSPORT_VPN) &&
                    it.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                    it.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            }
            val other = working.any { !it.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) }
            return SkNet(
                online = working.isNotEmpty(),
                cellular = working.isNotEmpty() && !other,
                mobileOff = runCatching { android.provider.Settings.Global.getInt(context.contentResolver, android.provider.Settings.Global.AIRPLANE_MODE_ON, 0) != 0 }.getOrDefault(false) ||
                    !runCatching { tm.simState == TelephonyManager.SIM_STATE_READY }.getOrDefault(false),
            )
        }
    }
}

/** The size of a status item: the bar's own measure inside the bar, [elsewhere] on a card. */
@Composable
fun skStatusSize(elsewhere: Dp): Dp = if (LocalSkActive.current && LocalSkBar.current) SkUi.dp(SkSize.CAR_BAR_STATUS) else elsewhere

/** The circle the bell is tapped in: it grows with the bell. */
@Composable
fun skStatusBox(upstream: Dp): Dp = if (LocalSkActive.current && LocalSkBar.current) maxOf(upstream, SkUi.dp(SkSize.CAR_BAR_STATUS) + 12.dp) else upstream

/** The battery as "78 %", with a bolt as high as the text while charging; red when nearly empty. */
@Composable
fun SkBarBattery(percent: Int, charging: Boolean) {
    val size = skStatusSize(16.dp)
    val ink = if (!charging && percent <= 15) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    val context = androidx.compose.ui.platform.LocalContext.current
    val id = SkUi.font(SkFont.CAR_CLOCK)
    val family = androidx.compose.runtime.remember(id, SkUi.fontRevision) { SkFonts.family(context, id) }
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.sk_bar_battery, percent), color = ink, fontFamily = family, maxLines = 1, softWrap = false,
            fontSize = with(LocalDensity.current) { (size * 0.82f).toSp() },
            fontWeight = androidx.compose.ui.text.font.FontWeight(SkUi.size(SkSize.CAR_CLOCK_WEIGHT)),
        )
        if (charging) Icon(Icons.Rounded.Bolt, stringResource(R.string.phone_status_charging), tint = ink, modifier = Modifier.size(size))
    }
}

/**
 * The network: the Wi-Fi symbol when the internet comes through Wi-Fi, the bars when through the
 * mobile network, and bars with a stroke across when there is no working internet connection.
 * Beside the Wi-Fi symbol the mobile network is always shown: its bars, or dim bars with a small
 * × in the corner when it is off or has no service (白い熊, 2026-12-21: dim bars alone mislead).
 */
@Composable
fun SkBarNetwork(net: SkNet, signal: Int?) {
    val size = skStatusSize(16.dp)
    val fg = MaterialTheme.colorScheme.onSurface
    val dim = fg.copy(alpha = 0.3f)
    Row(horizontalArrangement = Arrangement.spacedBy(size / 4), verticalAlignment = Alignment.CenterVertically) {
        when {
            !net.online -> {
                val offline = stringResource(R.string.sk_bar_offline)
                SkBars(null, crossed = true, size, fg, dim, Modifier.semantics { contentDescription = offline })
            }
            net.cellular -> SkBars(signal ?: 0, crossed = false, size, fg, dim)
            else -> {
                Icon(Icons.Rounded.Wifi, stringResource(R.string.phone_status_wifi), tint = fg, modifier = Modifier.size(size))
                val none = net.mobileOff || signal == null || signal <= 0
                val off = stringResource(R.string.sk_bar_mobile_off)
                if (none) SkBars(null, crossed = false, size, fg, dim, Modifier.semantics { contentDescription = off }, off = true)
                else SkBars(signal, crossed = false, size, fg, dim)
            }
        }
    }
}

/** Four bars, [level] of them lit; [crossed]: all dim, with a stroke across them; [off]: all dim, with a small × in the corner. */
@Composable
private fun SkBars(level: Int?, crossed: Boolean, size: Dp, fg: Color, dim: Color, modifier: Modifier = Modifier, off: Boolean = false) {
    Canvas(modifier.size(size)) {
        val bar = this.size.width / 5.5f
        for (i in 0 until 4) {
            val h = this.size.height * (i + 1) / 4
            drawRoundRect(
                color = if (level != null && i < level) fg else dim,
                topLeft = Offset(i * bar * 1.45f, this.size.height - h),
                size = Size(bar, h),
                cornerRadius = CornerRadius(bar / 3),
            )
        }
        if (off) {
            val x = this.size.width * 0.42f
            val w = this.size.width * 0.1f
            drawLine(fg, Offset(0f, 0f), Offset(x, x), strokeWidth = w, cap = StrokeCap.Round)
            drawLine(fg, Offset(x, 0f), Offset(0f, x), strokeWidth = w, cap = StrokeCap.Round)
        }
        if (crossed) drawLine(fg, Offset(0f, 0f), Offset(this.size.width, this.size.height), strokeWidth = this.size.width / 7f, cap = StrokeCap.Round)
    }
}

/**
 * The box of an app in the bar: in the fork's theme exactly its icon, so that the bar's gap alone
 * decides how close the apps stand. [upstream]: the touch box upstream gives it.
 */
@Composable
fun skBarAppBox(upstream: Dp, icon: Dp): Dp = if (LocalSkActive.current && LocalSkBar.current) icon else upstream

/**
 * The height of a symbol's box in the upright bar — the app list and the house (白い熊, 2026-12-23: “the
 * home is too high, it should sit on the bottom”): in the fork's theme its icon, as with the apps, so that
 * the bar's gap alone spaces them. Its width stays the button's. In the bar along the bottom, [upstream].
 */
@Composable
fun skBarSymbolHeight(upstream: Dp, icon: Dp): Dp = if (LocalSkActive.current && LocalSkBarPlace.current?.horizontal == false) icon else upstream

/** The open app: with no ground left around its icon, a frame on the icon marks it. */
fun Modifier.skBarAppChosen(chosen: Boolean, shape: Shape): Modifier = composed {
    if (!chosen || !LocalSkActive.current || !LocalSkBar.current) this
    else border(2.dp, MaterialTheme.colorScheme.primary, shape)
}

/**
 * Whether the shell (adb's and Shizuku's identity) holds MODIFY_AUDIO_ROUTING on this phone. The
 * two "audio routing" capture methods register an audio policy as the shell, and Android refuses
 * that without the permission ("Can not capture audio without MODIFY_AUDIO_ROUTING", seen on
 * EMUI 14.2 / Android 12, 2026-12-21). Asked once: it changes only with a system update.
 */
object SkShellRouting {
    @Volatile private var known: Boolean? = null

    fun held(context: Context): Boolean = known ?: runCatching {
        context.packageManager.checkPermission("android.permission.MODIFY_AUDIO_ROUTING", "com.android.shell") == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(true).also { known = it }
}
