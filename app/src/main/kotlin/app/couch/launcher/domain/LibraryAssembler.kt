package app.couch.launcher.domain

import app.couch.launcher.model.AppInfo
import app.couch.launcher.model.EntryKind
import app.couch.launcher.model.LibraryEntry
import app.couch.launcher.model.ShortcutRef
import app.couch.launcher.model.UserState

object LibraryAssembler {
    fun appId(app: AppInfo) = "app:${app.packageName}/${app.activityName}"
    fun shortcutId(sc: ShortcutRef) = "sc:${sc.packageName}/${sc.id}"

    fun assemble(apps: List<AppInfo>, shortcuts: List<ShortcutRef>, state: UserState): List<LibraryEntry> {
        val fromApps = apps.filterNot(GameClassifier::isSelf).map { app ->
            val id = appId(app)
            LibraryEntry(
                id = id,
                title = app.label,
                packageName = app.packageName,
                kind = GameClassifier.kindOf(app, state.overrides),
                activityName = app.activityName,
                lastPlayed = state.history[id] ?: 0,
                favorite = id in state.favorites,
                hidden = id in state.hidden,
            )
        }
        val fromShortcuts = shortcuts.map { sc ->
            val id = shortcutId(sc)
            LibraryEntry(
                id = id,
                title = sc.label,
                packageName = sc.packageName,
                kind = EntryKind.SHORTCUT,
                shortcutId = sc.id,
                lastPlayed = state.history[id] ?: 0,
                favorite = id in state.favorites,
                hidden = id in state.hidden,
            )
        }
        return fromApps + fromShortcuts
    }
}
