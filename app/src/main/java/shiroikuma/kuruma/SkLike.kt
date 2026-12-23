/*
 * 白い熊 車 (shiroikuma-kuruma): the heart of the car's music card (白い熊, 2026-12-23) — the like
 * button the playing app publishes among its session's own actions.
 */

package shiroikuma.kuruma

import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import net.prototux.aare.R
import net.prototux.aare.media.CustomAction
import net.prototux.aare.ui.car.RoundIcon

/** The like button of the playing app: whether the track is liked, and the tap. */
class SkLike(val liked: Boolean, val toggle: () -> Unit)

private val LIKES = listOf("favorite", "favourite", "like", "heart", "thumb_up", "thumbs_up", "thumbup")
private val NOT_LIKES = listOf("dislike", "thumb_down", "thumbs_down")
private val EMPTY_ICON = listOf("border", "unfilled", "outline", "_off", "empty")
private val LIKED_LABEL = listOf("remove", "unlike", "unfav", "liked", "済", "解除", "削除", "外す")

/** Whether an action with the id [id] and the icon named [icon] is a like button. Pure. */
fun skIsLike(id: String, icon: String): Boolean {
    val all = "$id $icon".lowercase(Locale.ROOT)
    return LIKES.any { it in all } && NOT_LIKES.none { it in all }
}

/** Whether a like button says that the track is liked: by its icon's name, a full heart or an empty one, and failing that by its label. Pure. */
fun skIsLiked(label: String, icon: String): Boolean {
    val i = icon.lowercase(Locale.ROOT)
    if (EMPTY_ICON.any { it in i }) return false
    val l = label.lowercase(Locale.ROOT)
    if (LIKED_LABEL.any { it in l }) return true
    return "filled" in i
}

private val iconNames = ConcurrentHashMap<String, String>()

private fun iconName(context: Context, action: CustomAction): String {
    val icon = action.icon ?: return ""
    if (icon.resId == 0) return ""
    return iconNames.getOrPut("${icon.packageName}:${icon.resId}") {
        runCatching {
            (icon.packageName?.let { context.packageManager.getResourcesForApplication(it) } ?: context.resources).getResourceEntryName(icon.resId)
        }.getOrDefault("")
    }
}

internal fun skLikeOf(context: Context, actions: List<CustomAction>): SkLike? = actions.firstNotNullOfOrNull { a ->
    val icon = iconName(context, a)
    if (skIsLike(a.id, icon)) SkLike(skIsLiked(a.label, icon), a.run) else null
}

@Composable
internal fun SkHeart(like: SkLike, size: Dp) =
    RoundIcon(if (like.liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, stringResource(if (like.liked) R.string.sk_media_liked else R.string.sk_media_like), filled = false, size = size, onClick = like.toggle)
