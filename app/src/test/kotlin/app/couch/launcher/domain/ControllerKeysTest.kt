package app.couch.launcher.domain

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ControllerKeysTest {
    @Test fun faceAndShoulderButtons() {
        assertEquals(ControllerAction.BACK, ControllerKeys.actionFor(KeyEvent.KEYCODE_BUTTON_B))
        assertEquals(ControllerAction.BACK, ControllerKeys.actionFor(KeyEvent.KEYCODE_ESCAPE))
        assertEquals(ControllerAction.MAIN_MENU, ControllerKeys.actionFor(KeyEvent.KEYCODE_BUTTON_START))
        assertEquals(ControllerAction.MAIN_MENU, ControllerKeys.actionFor(KeyEvent.KEYCODE_MENU))
        assertEquals(ControllerAction.QUICK_ACCESS, ControllerKeys.actionFor(KeyEvent.KEYCODE_BUTTON_SELECT))
        assertEquals(ControllerAction.PREVIOUS_TAB, ControllerKeys.actionFor(KeyEvent.KEYCODE_BUTTON_L1))
        assertEquals(ControllerAction.NEXT_TAB, ControllerKeys.actionFor(KeyEvent.KEYCODE_BUTTON_R1))
        assertEquals(ControllerAction.FAVORITE, ControllerKeys.actionFor(KeyEvent.KEYCODE_BUTTON_Y))
        assertEquals(ControllerAction.DETAILS, ControllerKeys.actionFor(KeyEvent.KEYCODE_BUTTON_X))
    }

    @Test fun dpadAndAAreLeftToFocusSystem() {
        assertNull(ControllerKeys.actionFor(KeyEvent.KEYCODE_BUTTON_A))
        assertNull(ControllerKeys.actionFor(KeyEvent.KEYCODE_DPAD_LEFT))
    }
}
