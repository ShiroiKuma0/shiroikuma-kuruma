package shiroikuma.kuruma

import android.content.Context

/**
 * Which Shizuku manager is installed. 白い熊's own fork of Shizuku installs as "shiroikuma.shizuku",
 * so asking for upstream's package alone reports "not installed" while its server is running.
 */
object SkShizuku {
    private val PACKAGES = listOf("shiroikuma.shizuku", "moe.shizuku.privileged.api")

    /** The installed manager's package, the fork's first; null when there is none. */
    fun managerPackage(context: Context): String? =
        PACKAGES.firstOrNull { runCatching { context.packageManager.getPackageInfo(it, 0) }.isSuccess }
}
