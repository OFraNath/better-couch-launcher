package app.couch.launcher.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.couch.launcher.data.AppSource
import app.couch.launcher.data.ArtRepository
import app.couch.launcher.model.EntryKind
import app.couch.launcher.model.LibraryEntry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w900dp-h400dp-land")
class HomeScreenTest {
    @get:Rule val rule = createComposeRule()

    private val entries = listOf(
        LibraryEntry("a", "Balatro", "com.balatro", EntryKind.GAME, activityName = "M", lastPlayed = 100),
        LibraryEntry("b", "Browser", "org.browser", EntryKind.APP, activityName = "M"),
        LibraryEntry("c", "RetroArch", "com.retroarch", EntryKind.LAUNCHER, activityName = "M"),
    )

    @Test fun showsFocusedGameTitleAndShelves() {
        val art = ArtRepository(AppSource(ApplicationProvider.getApplicationContext()))
        var opened: String? = null
        rule.setContent { CouchTheme { HomeScreen(entries, art, null, {}) { opened = it.id } } }
        rule.onAllNodesWithText("Balatro", useUnmergedTree = true).onFirst().assertExists()
        rule.onNodeWithTag("home").performScrollToNode(hasText("Emulators & game hubs"))
        rule.onNodeWithText("Emulators & game hubs").assertIsDisplayed()
        rule.onNodeWithTag("home").performScrollToNode(hasText("Apps"))
        rule.onNodeWithText("RetroArch", useUnmergedTree = true).performClick()
        assertEquals("c", opened)
    }
}
