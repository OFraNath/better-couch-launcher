package app.couch.launcher.model

/** A launchable activity as reported by the package manager. */
data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isGameCategory: Boolean,
)

enum class EntryKind { GAME, SHORTCUT, LAUNCHER, APP }

data class LibraryEntry(
    val id: String,
    val title: String,
    val packageName: String,
    val kind: EntryKind,
    val activityName: String? = null,
    val shortcutId: String? = null,
    val lastPlayed: Long = 0,
    val favorite: Boolean = false,
    val hidden: Boolean = false,
) {
    val isPlayable: Boolean get() = kind != EntryKind.APP
}

data class Shelf(val title: String, val entries: List<LibraryEntry>)

enum class LibraryTab(val label: String) {
    GAMES("All games"),
    FAVORITES("Favorites"),
    LAUNCHERS("Emulators & hubs"),
    APPS("Apps"),
    HIDDEN("Hidden");

    fun next(): LibraryTab = entries[(ordinal + 1) % entries.size]
    fun previous(): LibraryTab = entries[(ordinal - 1 + entries.size) % entries.size]
}

/** A pinned shortcut owned by another app, e.g. a game added from GameNative. */
data class ShortcutRef(val packageName: String, val id: String, val label: String)

/** What the user has told the launcher: kept across restarts. */
data class UserState(
    val favorites: Set<String> = emptySet(),
    val hidden: Set<String> = emptySet(),
    val history: Map<String, Long> = emptyMap(),
    val overrides: Map<String, EntryKind> = emptyMap(),
)
