package app.couch.launcher.domain

import app.couch.launcher.model.LibraryTab
import org.junit.Assert.assertEquals
import org.junit.Test

class ShellNavTest {
    private val home = NavState()

    @Test fun startTogglesMainMenuAndClosesQuickAccess() {
        val qa = ShellNav.reduce(home, ControllerAction.QUICK_ACCESS)
        assertEquals(Overlay.QUICK_ACCESS, qa.overlay)
        val menu = ShellNav.reduce(qa, ControllerAction.MAIN_MENU)
        assertEquals(Overlay.MAIN_MENU, menu.overlay)
        assertEquals(Overlay.NONE, ShellNav.reduce(menu, ControllerAction.MAIN_MENU).overlay)
    }

    @Test fun backClosesOverlayBeforeLeavingScreen() {
        val lib = ShellNav.open(home, Screen.Library(LibraryTab.GAMES))
        val withMenu = ShellNav.reduce(lib, ControllerAction.MAIN_MENU)
        val afterBack = ShellNav.reduce(withMenu, ControllerAction.BACK)
        assertEquals(Overlay.NONE, afterBack.overlay)
        assertEquals(Screen.Library(LibraryTab.GAMES), afterBack.screen)
    }

    @Test fun backWalksTheStackToHomeAndStops() {
        val detail = ShellNav.open(ShellNav.open(home, Screen.Library(LibraryTab.GAMES)), Screen.Detail("id"))
        val s1 = ShellNav.reduce(detail, ControllerAction.BACK)
        assertEquals(Screen.Library(LibraryTab.GAMES), s1.screen)
        val s2 = ShellNav.reduce(s1, ControllerAction.BACK)
        assertEquals(Screen.Home, s2.screen)
        assertEquals(Screen.Home, ShellNav.reduce(s2, ControllerAction.BACK).screen)
    }

    @Test fun shouldersCycleLibraryTabsOnly() {
        val lib = ShellNav.open(home, Screen.Library(LibraryTab.GAMES))
        assertEquals(Screen.Library(LibraryTab.FAVORITES), ShellNav.reduce(lib, ControllerAction.NEXT_TAB).screen)
        assertEquals(Screen.Library(LibraryTab.HIDDEN), ShellNav.reduce(lib, ControllerAction.PREVIOUS_TAB).screen)
        assertEquals(Screen.Home, ShellNav.reduce(home, ControllerAction.NEXT_TAB).screen)
    }

    @Test fun switchingTabDoesNotGrowBackStack() {
        val lib = ShellNav.open(home, Screen.Library(LibraryTab.GAMES))
        val twice = ShellNav.reduce(ShellNav.reduce(lib, ControllerAction.NEXT_TAB), ControllerAction.NEXT_TAB)
        assertEquals(Screen.Home, ShellNav.reduce(twice, ControllerAction.BACK).screen)
    }

    @Test fun goHomeClearsStackAndOverlay() {
        val deep = ShellNav.reduce(
            ShellNav.open(ShellNav.open(home, Screen.Library(LibraryTab.APPS)), Screen.Detail("x")),
            ControllerAction.MAIN_MENU,
        )
        val h = ShellNav.goTo(deep, Screen.Home)
        assertEquals(Screen.Home, h.screen)
        assertEquals(Overlay.NONE, h.overlay)
        assertEquals(emptyList<Screen>(), h.backStack)
    }

    @Test fun openingSameScreenIsNoOp() =
        assertEquals(home, ShellNav.open(home, Screen.Home))
}
