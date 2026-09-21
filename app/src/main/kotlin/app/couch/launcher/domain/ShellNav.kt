package app.couch.launcher.domain

import app.couch.launcher.model.LibraryTab

sealed interface Screen {
    data object Home : Screen
    data class Library(val tab: LibraryTab) : Screen
    data class Detail(val entryId: String) : Screen
}

enum class Overlay { NONE, MAIN_MENU, QUICK_ACCESS }

data class NavState(
    val screen: Screen = Screen.Home,
    val backStack: List<Screen> = emptyList(),
    val overlay: Overlay = Overlay.NONE,
)

/** Pure navigation rules, mirroring the console shell: overlays close first, then screens pop. */
object ShellNav {
    fun open(state: NavState, screen: Screen): NavState =
        if (screen == state.screen) state
        else state.copy(screen = screen, backStack = state.backStack + state.screen, overlay = Overlay.NONE)

    fun goTo(state: NavState, screen: Screen): NavState =
        NavState(screen = screen, backStack = if (screen == Screen.Home) emptyList() else listOf(Screen.Home))

    fun reduce(state: NavState, action: ControllerAction): NavState = when (action) {
        ControllerAction.MAIN_MENU -> state.copy(overlay = toggle(state.overlay, Overlay.MAIN_MENU))
        ControllerAction.QUICK_ACCESS -> state.copy(overlay = toggle(state.overlay, Overlay.QUICK_ACCESS))
        ControllerAction.BACK -> when {
            state.overlay != Overlay.NONE -> state.copy(overlay = Overlay.NONE)
            state.backStack.isNotEmpty() -> state.copy(screen = state.backStack.last(), backStack = state.backStack.dropLast(1))
            else -> state
        }
        ControllerAction.NEXT_TAB, ControllerAction.PREVIOUS_TAB -> {
            val lib = state.screen as? Screen.Library
            if (lib == null || state.overlay != Overlay.NONE) state
            else {
                val tab = if (action == ControllerAction.NEXT_TAB) lib.tab.next() else lib.tab.previous()
                state.copy(screen = Screen.Library(tab))
            }
        }
        ControllerAction.FAVORITE, ControllerAction.DETAILS -> state
    }

    private fun toggle(current: Overlay, target: Overlay) = if (current == target) Overlay.NONE else target
}
