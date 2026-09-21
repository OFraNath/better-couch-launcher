package app.couch.launcher.domain

import android.view.KeyEvent

enum class ControllerAction { BACK, MAIN_MENU, QUICK_ACCESS, PREVIOUS_TAB, NEXT_TAB, FAVORITE, DETAILS }

/** Maps controller buttons to shell actions; A and the D-pad stay with Compose focus handling. */
object ControllerKeys {
    fun actionFor(keyCode: Int): ControllerAction? = when (keyCode) {
        KeyEvent.KEYCODE_BUTTON_B, KeyEvent.KEYCODE_ESCAPE, KeyEvent.KEYCODE_BACK -> ControllerAction.BACK
        KeyEvent.KEYCODE_BUTTON_START, KeyEvent.KEYCODE_MENU, KeyEvent.KEYCODE_BUTTON_MODE -> ControllerAction.MAIN_MENU
        KeyEvent.KEYCODE_BUTTON_SELECT -> ControllerAction.QUICK_ACCESS
        KeyEvent.KEYCODE_BUTTON_L1, KeyEvent.KEYCODE_PAGE_UP -> ControllerAction.PREVIOUS_TAB
        KeyEvent.KEYCODE_BUTTON_R1, KeyEvent.KEYCODE_PAGE_DOWN -> ControllerAction.NEXT_TAB
        KeyEvent.KEYCODE_BUTTON_Y -> ControllerAction.FAVORITE
        KeyEvent.KEYCODE_BUTTON_X -> ControllerAction.DETAILS
        else -> null
    }
}
