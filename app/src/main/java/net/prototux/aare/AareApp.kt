package net.prototux.aare

import android.app.Application
import android.os.Build
import net.prototux.aare.devlog.DevLog

class AareApp : Application() {
    // 白い熊: the app in its own language (the first section of the UI page).
    override fun attachBaseContext(base: android.content.Context) = super.attachBaseContext(shiroikuma.kuruma.SkLanguage.wrap(base))

    override fun onCreate() {
        super.onCreate()
        instance = this
        shiroikuma.kuruma.SkUi.init(this)
        shiroikuma.kuruma.SkLanguage.reassert(this)
        // First, before anything writes a setting: it tells a new install from an update.
        Settings(this).settleDefaults()
        DiagLog.init(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && Settings(this).developerMode) DevLog.start(this)
    }

    companion object {
        lateinit var instance: AareApp
            private set
    }
}
