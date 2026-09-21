package app.couch.launcher.domain

import app.couch.launcher.model.AppInfo
import app.couch.launcher.model.EntryKind
import org.junit.Assert.assertEquals
import org.junit.Test

class GameClassifierTest {
    private fun app(pkg: String, game: Boolean = false) =
        AppInfo(packageName = pkg, activityName = "$pkg.Main", label = pkg, isGameCategory = game)

    @Test fun gameCategoryIsGame() =
        assertEquals(EntryKind.GAME, GameClassifier.kindOf(app("com.studio.puzzle", game = true)))

    @Test fun ordinaryAppIsApp() =
        assertEquals(EntryKind.APP, GameClassifier.kindOf(app("org.lineageos.jelly")))

    @Test fun knownHubsAndEmulatorsAreLaunchers() {
        listOf("app.gamenative", "gamehub.lite", "com.retroarch", "org.ppsspp.ppsspp").forEach {
            assertEquals(it, EntryKind.LAUNCHER, GameClassifier.kindOf(app(it)))
        }
    }

    @Test fun userOverrideWins() {
        val overrides = mapOf("org.lineageos.jelly" to EntryKind.GAME, "com.studio.puzzle" to EntryKind.APP)
        assertEquals(EntryKind.GAME, GameClassifier.kindOf(app("org.lineageos.jelly"), overrides))
        assertEquals(EntryKind.APP, GameClassifier.kindOf(app("com.studio.puzzle", game = true), overrides))
    }

    @Test fun ownPackageIsHidden() =
        assertEquals(true, GameClassifier.isSelf(app("app.couch.launcher")))
}
