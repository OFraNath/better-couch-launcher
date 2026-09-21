package app.couch.launcher

import android.app.Activity
import android.content.pm.LauncherApps
import android.os.Bundle

/** Accepts "Add to home screen" requests so games from GameNative, GameHub or emulators join the library. */
class PinShortcutActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val launcherApps = getSystemService(LauncherApps::class.java)
        runCatching { launcherApps.getPinItemRequest(intent)?.takeIf { it.isValid }?.accept() }
        finish()
    }
}
