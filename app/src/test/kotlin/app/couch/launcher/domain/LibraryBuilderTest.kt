package app.couch.launcher.domain

import app.couch.launcher.model.EntryKind
import app.couch.launcher.model.LibraryEntry
import app.couch.launcher.model.LibraryTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LibraryBuilderTest {
    private fun e(
        title: String,
        kind: EntryKind = EntryKind.GAME,
        played: Long = 0,
        fav: Boolean = false,
        hidden: Boolean = false,
    ) = LibraryEntry(id = title, title = title, packageName = "p.$title", kind = kind,
        lastPlayed = played, favorite = fav, hidden = hidden)

    private val entries = listOf(
        e("zelda-like", played = 30),
        e("balatro", played = 50, fav = true),
        e("browser", kind = EntryKind.APP, played = 99),
        e("retroarch", kind = EntryKind.LAUNCHER, played = 10),
        e("Cult", kind = EntryKind.SHORTCUT),
        e("secret", hidden = true, played = 100),
    )

    @Test fun recentExcludesAppsAndHiddenNewestFirst() =
        assertEquals(listOf("balatro", "zelda-like", "retroarch"),
            LibraryBuilder.recent(entries).map { it.title })

    @Test fun heroIsMostRecentGame() =
        assertEquals("balatro", LibraryBuilder.hero(entries)?.title)

    @Test fun heroFallsBackToFirstGameAlphabetically() =
        assertEquals("balatro", LibraryBuilder.hero(entries.map { it.copy(lastPlayed = 0) })?.title)

    @Test fun heroIsNullWithoutGames() =
        assertNull(LibraryBuilder.hero(listOf(e("browser", kind = EntryKind.APP))))

    @Test fun gamesTabIncludesShortcutsSortedCaseInsensitive() =
        assertEquals(listOf("balatro", "Cult", "zelda-like"),
            LibraryBuilder.tab(entries, LibraryTab.GAMES).map { it.title })

    @Test fun favoritesTab() =
        assertEquals(listOf("balatro"), LibraryBuilder.tab(entries, LibraryTab.FAVORITES).map { it.title })

    @Test fun launchersTab() =
        assertEquals(listOf("retroarch"), LibraryBuilder.tab(entries, LibraryTab.LAUNCHERS).map { it.title })

    @Test fun appsTab() =
        assertEquals(listOf("browser"), LibraryBuilder.tab(entries, LibraryTab.APPS).map { it.title })

    @Test fun hiddenTabShowsOnlyHidden() =
        assertEquals(listOf("secret"), LibraryBuilder.tab(entries, LibraryTab.HIDDEN).map { it.title })

    @Test fun homeShelvesSkipEmptyOnes() {
        val shelves = LibraryBuilder.homeShelves(entries)
        assertEquals(listOf("Recent games", "Favorites", "Your games", "Emulators & game hubs", "Apps"),
            shelves.map { it.title })
        val noFavs = LibraryBuilder.homeShelves(entries.map { it.copy(favorite = false) })
        assertEquals(false, noFavs.any { it.title == "Favorites" })
    }

    @Test fun tabCycling() {
        assertEquals(LibraryTab.FAVORITES, LibraryTab.GAMES.next())
        assertEquals(LibraryTab.GAMES, LibraryTab.GAMES.next().previous())
        assertEquals(LibraryTab.values().last(), LibraryTab.GAMES.previous())
    }

    @Test fun homeRowIsRecentFirstThenUnplayedGames() =
        assertEquals(listOf("balatro", "zelda-like", "retroarch", "Cult"), LibraryBuilder.homeRow(entries).map { it.title })

    @Test fun homeRowFallsBackToGamesThenHubs() {
        val fresh = entries.map { it.copy(lastPlayed = 0) }
        assertEquals(listOf("balatro", "Cult", "zelda-like", "retroarch"), LibraryBuilder.homeRow(fresh).map { it.title })
    }

    @Test fun homeRowEmptyWithOnlyApps() =
        assertEquals(emptyList<String>(), LibraryBuilder.homeRow(listOf(e("browser", kind = EntryKind.APP))).map { it.title })
}
