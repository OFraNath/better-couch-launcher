package app.couch.launcher.ui

import android.view.KeyEvent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.couch.launcher.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], qualifiers = "w900dp-h400dp-land")
class ShellUiTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun press(keyCode: Int) {
        rule.runOnUiThread {
            rule.activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            rule.activity.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        }
        rule.waitForIdle()
    }

    @Test fun startOpensMainMenuAndBCloses() {
        rule.waitForIdle()
        press(KeyEvent.KEYCODE_BUTTON_START)
        rule.onNodeWithTag("main-menu").assertIsDisplayed()
        press(KeyEvent.KEYCODE_BUTTON_B)
        rule.onNodeWithTag("main-menu").assertDoesNotExist()
    }

    @Test fun selectOpensQuickAccess() {
        rule.waitForIdle()
        press(KeyEvent.KEYCODE_BUTTON_SELECT)
        rule.onNodeWithTag("quick-access").assertIsDisplayed()
        rule.onNodeWithText("QUICK SETTINGS").assertIsDisplayed()
    }

    @Test fun libraryFromMenuThenShoulderSwitchesTab() {
        rule.waitForIdle()
        press(KeyEvent.KEYCODE_BUTTON_START)
        rule.onNodeWithText("Library").performClickCompat()
        rule.onNodeWithTag("library").assertIsDisplayed()
        press(KeyEvent.KEYCODE_BUTTON_R1)
        rule.onNodeWithText("Press Y on any game to add it to your favorites.").assertIsDisplayed()
        press(KeyEvent.KEYCODE_BUTTON_B)
        rule.onNodeWithTag("home").assertIsDisplayed()
    }
}
