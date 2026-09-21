package app.couch.launcher.data

import android.content.ComponentName
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.graphics.drawable.Drawable
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import app.couch.launcher.model.AppInfo
import app.couch.launcher.model.ShortcutRef
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/** Installed launchable apps and pinned shortcuts, read through LauncherApps. */
class AppSource(private val context: Context) {
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val user: UserHandle = Process.myUserHandle()

    fun apps(): List<AppInfo> = launcherApps.getActivityList(null, user).map { info ->
        val ai = info.applicationInfo
        AppInfo(
            packageName = info.componentName.packageName,
            activityName = info.componentName.className,
            label = info.label.toString(),
            isGameCategory = ai.category == ApplicationInfo.CATEGORY_GAME ||
                @Suppress("DEPRECATION") (ai.flags and ApplicationInfo.FLAG_IS_GAME != 0),
        )
    }

    /** Pinned shortcuts are only visible while this app is the default home. */
    fun shortcuts(): List<ShortcutRef> {
        if (!launcherApps.hasShortcutHostPermission()) return emptyList()
        val query = LauncherApps.ShortcutQuery().setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED)
        return runCatching { launcherApps.getShortcuts(query, user).orEmpty() }
            .getOrDefault(emptyList())
            .filter { it.isEnabled }
            .map { ShortcutRef(it.`package`, it.id, (it.longLabel ?: it.shortLabel ?: it.id).toString()) }
    }

    fun icon(packageName: String, activityName: String): Drawable? = runCatching {
        val cn = ComponentName(packageName, activityName)
        launcherApps.resolveActivity(android.content.Intent().setComponent(cn), user)
            ?.getIcon(context.resources.displayMetrics.densityDpi)
    }.getOrNull()

    /** TV banners (320x180) make good landscape art when an app ships one. */
    fun banner(packageName: String, activityName: String): Drawable? = runCatching {
        context.packageManager.getActivityBanner(ComponentName(packageName, activityName))
            ?: context.packageManager.getApplicationBanner(packageName)
    }.getOrNull()

    fun shortcutIcon(packageName: String, id: String): Drawable? = runCatching {
        val query = LauncherApps.ShortcutQuery()
            .setPackage(packageName)
            .setShortcutIds(listOf(id))
            .setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED)
        launcherApps.getShortcuts(query, user)?.firstOrNull()?.let { sc: ShortcutInfo ->
            launcherApps.getShortcutIconDrawable(sc, context.resources.displayMetrics.densityDpi)
        }
    }.getOrNull()

    /** Emits whenever apps are installed, removed or change their shortcuts. */
    fun changes(): Flow<Unit> = callbackFlow {
        val cb = object : LauncherApps.Callback() {
            override fun onPackageRemoved(p: String?, u: UserHandle?) { trySend(Unit) }
            override fun onPackageAdded(p: String?, u: UserHandle?) { trySend(Unit) }
            override fun onPackageChanged(p: String?, u: UserHandle?) { trySend(Unit) }
            override fun onPackagesAvailable(p: Array<out String>?, u: UserHandle?, r: Boolean) { trySend(Unit) }
            override fun onPackagesUnavailable(p: Array<out String>?, u: UserHandle?, r: Boolean) { trySend(Unit) }
            override fun onShortcutsChanged(p: String, s: MutableList<ShortcutInfo>, u: UserHandle) { trySend(Unit) }
        }
        // Callbacks need a looper; the collector may run on a pool thread without one.
        launcherApps.registerCallback(cb, Handler(Looper.getMainLooper()))
        trySend(Unit)
        awaitClose { launcherApps.unregisterCallback(cb) }
    }
}
