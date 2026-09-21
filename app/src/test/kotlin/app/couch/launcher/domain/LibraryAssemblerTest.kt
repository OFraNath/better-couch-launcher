package app.couch.launcher.domain

import app.couch.launcher.model.AppInfo
import app.couch.launcher.model.EntryKind
import app.couch.launcher.model.ShortcutRef
import app.couch.launcher.model.UserState
import org.junit.Assert.assertEquals
import org.junit.Test

class LibraryAssemblerTest {
    private val apps = listOf(
        AppInfo("com.game", "com.game.Main", "A Game", isGameCategory = true),
        AppInfo("org.browser", "org.browser.Main", "Browser", isGameCategory = false),
        AppInfo("app.couch.launcher", "app.couch.launcher.MainActivity", "Couch", isGameCategory = false),
    )
    private val shortcuts = listOf(ShortcutRef("app.gamenative", "steam_413150", "Stardew Valley"))

    @Test fun buildsEntriesWithIdsAndKindsExcludingSelf() {
        val entries = LibraryAssembler.assemble(apps, shortcuts, UserState())
        assertEquals(
            listOf(
                "app:com.game/com.game.Main" to EntryKind.GAME,
                "app:org.browser/org.browser.Main" to EntryKind.APP,
                "sc:app.gamenative/steam_413150" to EntryKind.SHORTCUT,
            ),
            entries.map { it.id to it.kind },
        )
    }

    @Test fun appliesFavoritesHiddenHistoryAndOverrides() {
        val state = UserState(
            favorites = setOf("sc:app.gamenative/steam_413150"),
            hidden = setOf("app:com.game/com.game.Main"),
            history = mapOf("app:org.browser/org.browser.Main" to 42L),
            overrides = mapOf("org.browser" to EntryKind.GAME),
        )
        val byId = LibraryAssembler.assemble(apps, shortcuts, state).associateBy { it.id }
        assertEquals(true, byId.getValue("sc:app.gamenative/steam_413150").favorite)
        assertEquals(true, byId.getValue("app:com.game/com.game.Main").hidden)
        assertEquals(42L, byId.getValue("app:org.browser/org.browser.Main").lastPlayed)
        assertEquals(EntryKind.GAME, byId.getValue("app:org.browser/org.browser.Main").kind)
    }

    @Test fun shortcutCarriesItsIdForLaunching() {
        val sc = LibraryAssembler.assemble(emptyList(), shortcuts, UserState()).single()
        assertEquals("steam_413150", sc.shortcutId)
        assertEquals("Stardew Valley", sc.title)
    }

    @Test fun shortcutsFromNonGameAppsAreApps() {
        val chrome = AppInfo("com.android.chrome", "com.android.chrome.Main", "Chrome", isGameCategory = false)
        val hub = AppInfo("app.gamenative", "app.gamenative.Main", "GameNative", isGameCategory = false)
        val entries = LibraryAssembler.assemble(
            listOf(chrome, hub),
            listOf(ShortcutRef("com.android.chrome", "web1", "Example"), ShortcutRef("app.gamenative", "g1", "Hades")),
            UserState(),
        ).associateBy { it.id }
        assertEquals(EntryKind.APP, entries.getValue("sc:com.android.chrome/web1").kind)
        assertEquals(EntryKind.SHORTCUT, entries.getValue("sc:app.gamenative/g1").kind)
    }

    @Test fun shortcutFromUnknownPackageDefaultsToGame() =
        assertEquals(EntryKind.SHORTCUT, LibraryAssembler.assemble(emptyList(), shortcuts, UserState()).single().kind)
}
