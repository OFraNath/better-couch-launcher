package app.couch.launcher.domain

import app.couch.launcher.model.EntryKind
import app.couch.launcher.model.LibraryEntry
import app.couch.launcher.model.LibraryTab
import app.couch.launcher.model.Shelf

object LibraryBuilder {
    private val byTitle = compareBy<LibraryEntry> { it.title.lowercase() }
    private val gameKinds = setOf(EntryKind.GAME, EntryKind.SHORTCUT)

    private fun visible(entries: List<LibraryEntry>) = entries.filterNot { it.hidden }

    fun recent(entries: List<LibraryEntry>, limit: Int = 12): List<LibraryEntry> =
        visible(entries)
            .filter { it.isPlayable && it.lastPlayed > 0 }
            .sortedByDescending { it.lastPlayed }
            .take(limit)

    /** The big first row on Home: recent games first, topped up with the rest of the games and hubs. */
    fun homeRow(entries: List<LibraryEntry>, limit: Int = 12): List<LibraryEntry> {
        val recent = recent(entries, limit)
        val rest = (tab(entries, LibraryTab.GAMES) + tab(entries, LibraryTab.LAUNCHERS)).filterNot { it in recent }
        return (recent + rest).take(limit)
    }

    fun hero(entries: List<LibraryEntry>): LibraryEntry? =
        recent(entries, 1).firstOrNull() ?: tab(entries, LibraryTab.GAMES).firstOrNull()

    fun tab(entries: List<LibraryEntry>, tab: LibraryTab): List<LibraryEntry> {
        val filtered = when (tab) {
            LibraryTab.GAMES -> visible(entries).filter { it.kind in gameKinds }
            LibraryTab.FAVORITES -> visible(entries).filter { it.favorite }
            LibraryTab.LAUNCHERS -> visible(entries).filter { it.kind == EntryKind.LAUNCHER }
            LibraryTab.APPS -> visible(entries).filter { it.kind == EntryKind.APP }
            LibraryTab.HIDDEN -> entries.filter { it.hidden }
        }
        return filtered.sortedWith(byTitle)
    }

    fun homeShelves(entries: List<LibraryEntry>): List<Shelf> = listOf(
        Shelf("Recent games", recent(entries)),
        Shelf("Favorites", tab(entries, LibraryTab.FAVORITES)),
        Shelf("Your games", tab(entries, LibraryTab.GAMES)),
        Shelf("Emulators & game hubs", tab(entries, LibraryTab.LAUNCHERS)),
        Shelf("Apps", tab(entries, LibraryTab.APPS)),
    ).filter { it.entries.isNotEmpty() }
}
