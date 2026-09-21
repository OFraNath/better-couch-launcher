package app.couch.launcher.data

import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.net.Uri
import android.os.Process
import android.provider.Settings
import app.couch.launcher.model.LibraryEntry

/** Starts games, apps and system screens. */
class Launcher(private val context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)

    fun launch(entry: LibraryEntry): Boolean = runCatching {
        val options = ActivityOptions.makeBasic().toBundle()
        when {
            entry.shortcutId != null ->
                launcherApps.startShortcut(entry.packageName, entry.shortcutId, null, options, Process.myUserHandle())
            entry.activityName != null ->
                launcherApps.startMainActivity(
                    ComponentName(entry.packageName, entry.activityName), Process.myUserHandle(), null, options,
                )
            else -> error("nothing to launch")
        }
        true
    }.getOrDefault(false)

    fun openAppInfo(packageName: String) = start(
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null)),
    )

    fun uninstall(packageName: String) = start(
        Intent(Intent.ACTION_DELETE, Uri.fromParts("package", packageName, null)),
    )

    fun openSettings() = start(Intent(Settings.ACTION_SETTINGS))
    fun openWifi() = start(Intent(Settings.Panel.ACTION_WIFI))
    fun openBluetooth() = start(Intent(Settings.ACTION_BLUETOOTH_SETTINGS))
    fun openDisplay() = start(Intent(Settings.ACTION_DISPLAY_SETTINGS))
    fun openHomeChooser() = start(Intent(Settings.ACTION_HOME_SETTINGS))
    fun requestWriteSettings() = start(
        Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.fromParts("package", context.packageName, null)),
    )

    private fun start(intent: Intent) = runCatching {
        context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.isSuccess
}
